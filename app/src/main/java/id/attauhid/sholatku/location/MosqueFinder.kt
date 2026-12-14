package id.attauhid.sholatku.location

import android.content.Context
import id.attauhid.sholatku.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class Mosque(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    /** Jarak dari titik acuan pencarian, dalam meter. */
    val distanceMeters: Float,
)

/**
 * Hasil pencarian masjid terdekat. Tiga keadaan ini sengaja dibedakan agar
 * gangguan layanan peta tidak dilaporkan sebagai “tidak ada masjid”.
 */
sealed interface MosqueSearchResult {
    /** Ada masjid dalam radius pencarian. */
    data class Found(
        val mosque: Mosque,
        /** Berasal dari cache perangkat, bukan hasil jaringan pada panggilan ini. */
        val fromCache: Boolean = false,
        /** Cache lama dipakai karena seluruh layanan peta tidak terjangkau. */
        val staleCache: Boolean = false,
    ) : MosqueSearchResult

    /** Layanan menjawab dengan sah, tetapi tidak ada masjid terpetakan di radius. */
    data class NoneNearby(
        val radiusMeters: Int = MosqueFinder.SEARCH_RADIUS_METERS,
        val fromCache: Boolean = false,
    ) : MosqueSearchResult

    /** Seluruh layanan peta gagal dihubungi dan tidak ada cache yang layak dipakai. */
    data object Unavailable : MosqueSearchResult
}

/**
 * Pencari masjid terdekat dari OpenStreetMap.
 *
 * Sumber data:
 * - **Overpass API** dengan failover berurutan. Instance regional
 *   `ovp.dresel.systems` dipilih menurut perkiraan benua (data Geofabrik,
 *   cocok untuk Indonesia/Asia), lalu mirror global. Ini penting karena
 *   `overpass-api.de` sering membalas 502 “at capacity” dan tidak boleh
 *   menjadi satu-satunya pintu.
 * - **Photon** (`photon.komoot.io`) hanya dipakai bila semua endpoint
 *   Overpass gagal atau tidak menemukan apa pun. Photon adalah indeks OSM
 *   berbasis pencarian nama; kita memakai q=masjid/musholla/musala lalu
 *   menyaring radius ≤1 km serta hanya place_of_worship/building=mosque.
 *   Ini menutup masjid yang tidak diberi tag religion=muslim di OSM.
 *
 * Penggunaan wajar: User-Agent jelas, batas waktu total ±22 detik, cache
 * 30 hari (termasuk hasil kosong agar tidak memanggil API berulang), tanpa
 * polling. Bila jaringan gagal, cache lama (meski kedaluwarsa) masih dipakai
 * selama pengguna berada dekat titik cache; cache kosong yang kedaluwarsa
 * tidak dipakai karena tidak dapat dipercaya sebagai “tidak ada masjid”.
 *
 * Hanya dipanggil pada pemeriksaan eksplisit: tombol “Saya di masjid sekarang”,
 * atau — bila pengguna mengaktifkan deteksi masjid — pada waktu shalat wajib.
 * Data OSM bersifat sukarela masyarakat: ketepatan nama/koordinat dapat berbeda
 * dari data resmi.
 */
object MosqueFinder {
    /** Radius pencarian masjid di sekitar pengguna. */
    const val SEARCH_RADIUS_METERS = 1_000

    /** Pengguna dianggap “di masjid” bila berada dalam jarak ini dari titiknya. */
    const val AT_MOSQUE_RADIUS_METERS = 250f

    private const val CACHE_MAX_AGE_MS = 30L * 24 * 60 * 60_000L
    private const val CACHE_REUSE_DISTANCE_METERS = 500f

    /**
     * Hasil kosong hanya dipakai ulang bila pengguna hampir tidak berpindah.
     * Cache 1 km yang kosong bisa salah menyimpulkan “tidak ada masjid” bila
     * pengguna sudah bergeser ke tepi radius cache.
     */
    private const val CACHE_EMPTY_REUSE_DISTANCE_METERS = 150f
    private const val CACHE_PREFS = "pengingat_sholat_mosques"

    /** Toleransi kecil untuk pembulatan `around` Overpass. */
    private const val RADIUS_TOLERANCE_METERS = 50f

    private const val CONNECT_TIMEOUT_MS = 3_000
    private const val OVERPASS_READ_TIMEOUT_MS = 6_500
    private const val PHOTON_READ_TIMEOUT_MS = 4_000
    private const val MIN_ENDPOINT_BUDGET_MS = 1_500

    /** Batas keseluruhan Overpass; sisanya disiapkan untuk cadangan Photon. */
    private const val OVERPASS_BUDGET_MS = 16_000L
    private const val PHOTON_BUDGET_MS = 6_000L
    private const val TOTAL_NETWORK_BUDGET_MS = 22_000L

    private const val DRESEL_BASE = "https://ovp.dresel.systems"
    private const val PHOTON_URL = "https://photon.komoot.io/api/"

    /**
     * Mirror global setelah endpoint regional. Urutan ini dipilih dari yang
     * paling sering tersedia saat diuji: mirror mail.ru/VK lebih jarang
     * membalas “at capacity” daripada overpass-api.de.
     */
    private val GLOBAL_OVERPASS_ENDPOINTS = listOf(
        "https://maps.mail.ru/osm/tools/overpass/api/interpreter",
        "https://overpass.private.coffee/api/interpreter",
        "https://overpass-api.de/api/interpreter",
    )

    /** Istilah pencarian Photon; dicoba berurutan dengan batas waktu bersama. */
    private val PHOTON_TERMS = listOf("masjid", "musholla", "musala")

    private val MOSQUE_NAME_HINTS = listOf(
        "masjid", "musholla", "mushola", "musholah", "mushala", "musala",
        "surau", "langgar", "islamic centre", "islamic center",
    )
    private val NON_MOSQUE_NAME_HINTS = listOf(
        "gereja", "church", "cathedral", "katedral", "chapel", "kapel",
        "pura", "vihara", "wihara", "klenteng", "temple", "kuil",
        "monastery", "biara", "synagogue", "sinagog",
    )

    private const val USER_AGENT =
        "PengingatSholat/${BuildConfig.VERSION_NAME} " +
            "(mosque-check; Android; +https://github.com/ade-karya/pengingat-sholat)"

    suspend fun nearest(
        context: Context,
        latitude: Double,
        longitude: Double,
    ): MosqueSearchResult = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val cache = readCache(context)
        var staleCache: MosqueCache? = null

        if (cache != null) {
            val centerDistance = haversineMeters(
                cache.centerLat, cache.centerLng, latitude, longitude,
            )
            when (cacheReuse(now - cache.fetchedAt, centerDistance, cache.mosques.size)) {
                CacheReuse.FRESH -> {
                    val cachedResult = resultFor(
                        cache.mosques, latitude, longitude, fromCache = true,
                    )
                    // Cache kosong (dan sangat dekat) boleh langsung dipercaya.
                    // Cache berisi tetapi semuanya kini di luar radius tidak
                    // cukup untuk menyimpulkan “tidak ada masjid”: coba jaringan.
                    if (cachedResult !is MosqueSearchResult.NoneNearby ||
                        cache.mosques.isEmpty()
                    ) {
                        return@withContext cachedResult
                    }
                }
                CacheReuse.STALE -> staleCache = cache
                CacheReuse.NONE -> Unit
            }
        }

        val fetched = fetchFromNetwork(latitude, longitude)
        if (fetched != null) {
            // Hasil kosong ikut disimpan: ini jawaban sah dari layanan dan
            // mencegah panggilan berulang di lokasi yang memang tidak ada
            // masjid terpetakan.
            saveCache(context, latitude, longitude, now, fetched)
            return@withContext resultFor(fetched, latitude, longitude)
        }

        // Jaringan gagal: pakai cache lama bila ada masjid dan pengguna masih
        // dekat titik cache. Cache kosong kedaluwarsa tidak cukup dipercaya.
        staleCache?.let { cached ->
            return@withContext resultFor(
                cached.mosques, latitude, longitude, fromCache = true, staleCache = true,
            )
        }
        MosqueSearchResult.Unavailable
    }

    /**
     * Pilih endpoint Overpass menurut perkiraan wilayah. Ini heuristik kasar
     * (bukan batas negara): tujuannya memakai instance regional dresel yang
     * paling dekat, lalu jatuh ke mirror global bila koordinat tidak dikenali.
     */
    internal fun regionalEndpointFor(latitude: Double, longitude: Double): String? = when {
        // Asia Timur/Tenggara/Selatan (Indonesia, Malaysia, India, Jepang, dst.).
        latitude in -11.5..62.0 && longitude in 95.0..180.0 ->
            "$DRESEL_BASE/api-as/interpreter"
        latitude in 5.0..45.0 && longitude in 60.0..95.0 ->
            "$DRESEL_BASE/api-as/interpreter"
        // Oseania (Australia, Selandia Baru, Pasifik).
        latitude in -50.0..-11.5 && longitude in 110.0..180.0 ->
            "$DRESEL_BASE/api-oc/interpreter"
        // Eropa (termasuk sebagian Turki).
        latitude in 36.0..72.0 && longitude in -25.0..45.0 ->
            "$DRESEL_BASE/api/interpreter"
        // Afrika; Jazirah Arab (lat >12° LU dan timur 35° BT) bukan Afrika,
        // jadi dibiarkan jatuh ke mirror global agar tidak salah database.
        latitude in -35.0..37.0 && longitude in -20.0..52.0 &&
            !(latitude > 12.0 && longitude > 35.0) ->
            "$DRESEL_BASE/api-af/interpreter"
        // Amerika Tengah (bagian sempit; Meksiko utara masuk Amerika Utara).
        latitude in 7.0..18.0 && longitude in -92.0..-77.0 ->
            "$DRESEL_BASE/api-ca/interpreter"
        // Amerika Utara.
        latitude in 15.0..75.0 && longitude in -170.0..-50.0 ->
            "$DRESEL_BASE/api-na/interpreter"
        // Amerika Selatan.
        latitude in -56.0..13.0 && longitude in -82.0..-34.0 ->
            "$DRESEL_BASE/api-sa/interpreter"
        else -> null
    }

    internal fun overpassEndpoints(latitude: Double, longitude: Double): List<String> =
        buildList {
            regionalEndpointFor(latitude, longitude)?.let { add(it) }
            addAll(GLOBAL_OVERPASS_ENDPOINTS)
        }.distinct()

    /**
     * Status cache untuk titik pencarian saat ini.
     * - FRESH: boleh langsung dipakai tanpa jaringan.
     * - STALE: hanya dipakai bila jaringan gagal (masih ada masjid tersimpan).
     * - NONE: terlalu jauh atau kosong/kedaluwarsa.
     */
    internal fun cacheReuse(
        ageMs: Long,
        centerDistanceMeters: Float,
        mosqueCount: Int,
    ): CacheReuse {
        val maxDistance = if (mosqueCount > 0) {
            CACHE_REUSE_DISTANCE_METERS
        } else {
            CACHE_EMPTY_REUSE_DISTANCE_METERS
        }
        if (centerDistanceMeters > maxDistance) return CacheReuse.NONE
        if (ageMs in 0..CACHE_MAX_AGE_MS) return CacheReuse.FRESH
        return if (mosqueCount > 0) CacheReuse.STALE else CacheReuse.NONE
    }

    internal enum class CacheReuse { NONE, FRESH, STALE }

    /** Pilih masjid terdekat dari daftar; daftar kosong menjadi [MosqueSearchResult.NoneNearby]. */
    internal fun resultFor(
        mosques: List<Mosque>,
        centerLat: Double,
        centerLng: Double,
        fromCache: Boolean = false,
        staleCache: Boolean = false,
    ): MosqueSearchResult {
        val nearest = mosques
            .map { mosque ->
                mosque.copy(
                    distanceMeters = haversineMeters(
                        centerLat, centerLng, mosque.latitude, mosque.longitude,
                    )
                )
            }
            .filter { it.distanceMeters <= SEARCH_RADIUS_METERS + RADIUS_TOLERANCE_METERS }
            .minByOrNull { it.distanceMeters }
            ?: return MosqueSearchResult.NoneNearby(fromCache = fromCache)
        return MosqueSearchResult.Found(nearest, fromCache = fromCache, staleCache = staleCache)
    }

    // --------------------------------------------------------------- jaringan

    /**
     * @return daftar masjid (boleh kosong) bila ada layanan yang menjawab sah,
     *         atau null bila seluruh layanan gagal/limpas.
     */
    private fun fetchFromNetwork(latitude: Double, longitude: Double): List<Mosque>? {
        val started = System.currentTimeMillis()
        val overpass = fetchFromOverpass(latitude, longitude, started + OVERPASS_BUDGET_MS)
        if (!overpass.isNullOrEmpty()) return overpass

        // Overpass gagal atau kosong: coba indeks nama Photon, hanya sekali
        // per pemeriksaan (tanpa polling/retry berulang).
        val photonDeadline = minOf(
            started + TOTAL_NETWORK_BUDGET_MS,
            System.currentTimeMillis() + PHOTON_BUDGET_MS,
        )
        val photon = fetchFromPhoton(latitude, longitude, photonDeadline)

        return when {
            photon != null && photon.isNotEmpty() -> photon
            // Overpass menjawab sah (walau kosong): itu jawaban yang lebih
            // lengkap daripada Photon yang mungkin tidak sempat dihubungi.
            overpass != null -> overpass
            else -> photon
        }
    }

    private fun fetchFromOverpass(
        latitude: Double,
        longitude: Double,
        deadline: Long,
    ): List<Mosque>? {
        val around = "%d,%.6f,%.6f".format(Locale.US, SEARCH_RADIUS_METERS, latitude, longitude)
        val query = "[out:json][timeout:15];(" +
            "node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$around);" +
            "way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$around);" +
            "relation[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$around);" +
            "node[\"building\"=\"mosque\"](around:$around);" +
            "way[\"building\"=\"mosque\"](around:$around);" +
            "relation[\"building\"=\"mosque\"](around:$around);" +
            ");out center tags;"
        val body = "data=" + URLEncoder.encode(query, Charsets.UTF_8.name())

        for (endpoint in overpassEndpoints(latitude, longitude)) {
            val remaining = (deadline - System.currentTimeMillis()).toInt()
            if (remaining < MIN_ENDPOINT_BUDGET_MS) break
            val text = runCatching {
                postForm(
                    endpoint = endpoint,
                    body = body,
                    connectTimeoutMs = min(CONNECT_TIMEOUT_MS, remaining),
                    readTimeoutMs = min(OVERPASS_READ_TIMEOUT_MS, remaining),
                )
            }.getOrNull() ?: continue

            // Halaman HTML 502/at-capacity atau JSON tanpa “elements” bukan
            // jawaban sah: lanjut ke endpoint berikutnya.
            val parsed = parseOverpassPayload(text, latitude, longitude) ?: continue
            return parsed
        }
        return null
    }

    private fun fetchFromPhoton(
        latitude: Double,
        longitude: Double,
        deadline: Long,
    ): List<Mosque>? {
        val found = ArrayList<Mosque>()
        var attempted = 0
        var succeeded = 0

        for (term in PHOTON_TERMS) {
            val remaining = (deadline - System.currentTimeMillis()).toInt()
            if (remaining < MIN_ENDPOINT_BUDGET_MS) break
            attempted++
            val url = PHOTON_URL +
                "?q=" + URLEncoder.encode(term, Charsets.UTF_8.name()) +
                "&lat=%.6f&lon=%.6f&limit=20".format(Locale.US, latitude, longitude)
            val text = runCatching {
                getJson(
                    url = url,
                    connectTimeoutMs = min(CONNECT_TIMEOUT_MS, remaining),
                    readTimeoutMs = min(PHOTON_READ_TIMEOUT_MS, remaining),
                )
            }.getOrNull() ?: continue

            val parsed = parsePhotonPayload(text, latitude, longitude) ?: continue
            succeeded++
            found += parsed
        }

        if (found.isNotEmpty()) return found
        // “Tidak ada masjid” hanya boleh disimpulkan bila semua istilah
        // pencarian benar-benar dijawab; sebagian gagal = layanan bermasalah.
        return if (attempted == PHOTON_TERMS.size && succeeded == attempted) emptyList() else null
    }

    private fun postForm(
        endpoint: String,
        body: String,
        connectTimeoutMs: Int,
        readTimeoutMs: Int,
    ): String {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", USER_AGENT)
        }
        try {
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("Overpass HTTP $code")
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun getJson(url: String, connectTimeoutMs: Int, readTimeoutMs: Int): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", USER_AGENT)
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("Photon HTTP $code")
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    // ---------------------------------------------------------------- parser

    /** Parser murni (tanpa Android) agar bisa diuji di JVM. */
    internal fun parseOverpass(jsonText: String, centerLat: Double, centerLng: Double): List<Mosque> {
        val root = runCatching { JSONObject(jsonText) }.getOrNull() ?: return emptyList()
        val elements = root.optJSONArray("elements") ?: return emptyList()
        return parseOverpassElements(elements, centerLat, centerLng)
    }

    /**
     * Seperti [parseOverpass], tetapi null berarti respons bukan jawaban
     * Overpass yang sah (mis. halaman HTML 502 atau JSON tanpa elements).
     */
    internal fun parseOverpassPayload(
        jsonText: String,
        centerLat: Double,
        centerLng: Double,
    ): List<Mosque>? {
        val root = runCatching { JSONObject(jsonText) }.getOrNull() ?: return null
        val elements = root.optJSONArray("elements") ?: return null
        return runCatching { parseOverpassElements(elements, centerLat, centerLng) }.getOrNull()
    }

    private fun parseOverpassElements(
        elements: JSONArray,
        centerLat: Double,
        centerLng: Double,
    ): List<Mosque> {
        val result = ArrayList<Mosque>()
        for (i in 0 until elements.length()) {
            val element = elements.optJSONObject(i) ?: continue
            val lat = when {
                element.has("lat") -> element.optDouble("lat")
                element.has("center") -> element.optJSONObject("center")?.optDouble("lat") ?: continue
                else -> continue
            }
            val lng = when {
                element.has("lon") -> element.optDouble("lon")
                element.has("center") -> element.optJSONObject("center")?.optDouble("lon") ?: continue
                else -> continue
            }
            if (lat == 0.0 || lng == 0.0 || lat.isNaN() || lng.isNaN()) continue

            val tags = element.optJSONObject("tags") ?: JSONObject()
            val isMosque = tags.optString("building") == "mosque" ||
                (tags.optString("amenity") == "place_of_worship" &&
                    tags.optString("religion").let { it.isBlank() || it == "muslim" || it == "islam" })
            if (!isMosque) continue

            val distance = haversineMeters(centerLat, centerLng, lat, lng)
            if (distance > SEARCH_RADIUS_METERS + RADIUS_TOLERANCE_METERS) continue

            val name = tags.optString("name").trim().ifBlank {
                tags.optString("addr:street").trim().let { street ->
                    if (street.isNotBlank()) "Masjid di $street" else "Masjid"
                }
            }
            result += Mosque(
                name = name,
                latitude = lat,
                longitude = lng,
                distanceMeters = distance,
            )
        }
        return sortedDistinct(result)
    }

    /**
     * Parser murni untuk jawaban Photon. Photon hanya memberi osm_key/osm_value
     * tanpa tag religion, jadi place_of_worship diterima bila namanya jelas
     * masjid/musholla/musala dan bukan nama rumah ibadah lain. Bangunan dengan
     * building=mosque selalu diterima.
     */
    internal fun parsePhoton(jsonText: String, centerLat: Double, centerLng: Double): List<Mosque> {
        val root = runCatching { JSONObject(jsonText) }.getOrNull() ?: return emptyList()
        val features = root.optJSONArray("features") ?: return emptyList()
        return parsePhotonFeatures(features, centerLat, centerLng)
    }

    internal fun parsePhotonPayload(
        jsonText: String,
        centerLat: Double,
        centerLng: Double,
    ): List<Mosque>? {
        val root = runCatching { JSONObject(jsonText) }.getOrNull() ?: return null
        val features = root.optJSONArray("features") ?: return null
        return runCatching { parsePhotonFeatures(features, centerLat, centerLng) }.getOrNull()
    }

    private fun parsePhotonFeatures(
        features: JSONArray,
        centerLat: Double,
        centerLng: Double,
    ): List<Mosque> {
        val result = ArrayList<Mosque>()
        for (i in 0 until features.length()) {
            val feature = features.optJSONObject(i) ?: continue
            val properties = feature.optJSONObject("properties") ?: continue
            val name = properties.optString("name").trim()
            if (name.isBlank()) continue
            if (!isMosquePhoton(properties, name)) continue

            val geometry = feature.optJSONObject("geometry") ?: continue
            if (geometry.optString("type") != "Point") continue
            val coordinates = geometry.optJSONArray("coordinates") ?: continue
            if (coordinates.length() < 2) continue
            val lng = coordinates.optDouble(0)
            val lat = coordinates.optDouble(1)
            if (lat == 0.0 || lng == 0.0 || lat.isNaN() || lng.isNaN()) continue

            val distance = haversineMeters(centerLat, centerLng, lat, lng)
            if (distance > SEARCH_RADIUS_METERS) continue

            result += Mosque(
                name = name,
                latitude = lat,
                longitude = lng,
                distanceMeters = distance,
            )
        }
        return sortedDistinct(result)
    }

    private fun isMosquePhoton(properties: JSONObject, name: String): Boolean {
        val key = properties.optString("osm_key")
        val value = properties.optString("osm_value")
        if (key == "building" && value == "mosque") return true
        if (key != "amenity" || value != "place_of_worship") return false

        val normalized = name.lowercase(Locale.US)
        val looksLikeMosque = MOSQUE_NAME_HINTS.any { normalized.contains(it) }
        val looksLikeOther = NON_MOSQUE_NAME_HINTS.any { normalized.contains(it) }
        return looksLikeMosque && !looksLikeOther
    }

    private fun sortedDistinct(mosques: List<Mosque>): List<Mosque> = mosques
        .sortedBy { it.distanceMeters }
        .distinctBy {
            "${it.name.lowercase(Locale.US)}|" +
                "${"%.4f".format(Locale.US, it.latitude)}|" +
                "%.4f".format(Locale.US, it.longitude)
        }

    internal fun haversineMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Float {
        val earthRadiusMeters = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadiusMeters * c).toFloat()
    }

    // ------------------------------------------------------------------ cache

    private data class MosqueCache(
        val centerLat: Double,
        val centerLng: Double,
        val fetchedAt: Long,
        val mosques: List<Mosque>,
    )

    private fun readCache(context: Context): MosqueCache? {
        val prefs = context.applicationContext.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
        val text = prefs.getString("json", null) ?: return null
        return runCatching {
            val root = JSONObject(text)
            val centerLat = root.optDouble("lat")
            val centerLng = root.optDouble("lng")
            val fetchedAt = root.optLong("at")
            if (centerLat.isNaN() || centerLng.isNaN() || fetchedAt <= 0L) {
                null
            } else {
                val array = root.optJSONArray("mosques") ?: JSONArray()
                val mosques = ArrayList<Mosque>(array.length())
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val lat = item.optDouble("lat")
                    val lng = item.optDouble("lng")
                    if (lat.isNaN() || lng.isNaN() || (lat == 0.0 && lng == 0.0)) continue
                    mosques += Mosque(
                        name = item.optString("name", "Masjid"),
                        latitude = lat,
                        longitude = lng,
                        distanceMeters = 0f,
                    )
                }
                MosqueCache(
                    centerLat = centerLat,
                    centerLng = centerLng,
                    fetchedAt = fetchedAt,
                    mosques = mosques,
                )
            }
        }.getOrNull()
    }

    private fun saveCache(context: Context, lat: Double, lng: Double, at: Long, mosques: List<Mosque>) {
        val array = JSONArray()
        mosques.forEach { mosque ->
            array.put(
                JSONObject()
                    .put("name", mosque.name)
                    .put("lat", mosque.latitude)
                    .put("lng", mosque.longitude)
            )
        }
        val root = JSONObject()
            .put("lat", lat)
            .put("lng", lng)
            .put("at", at)
            .put("mosques", array)
        context.applicationContext
            .getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("json", root.toString())
            .apply()
    }

    /** Digunakan untuk menampilkan jarak secara manusiawi (m atau km). */
    fun formatDistance(meters: Float): String = when {
        meters < 950f -> "${meters.toInt()} m"
        else -> "%.1f km".format(Locale("id", "ID"), meters / 1_000f)
    }
}
