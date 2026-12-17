package id.attauhid.sholatku.location

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import id.attauhid.sholatku.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Mosque(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    /** Jarak dari titik acuan pencarian, dalam meter. */
    val distanceMeters: Float,
)

enum class MosqueUnavailableReason {
    /** API key Google Maps belum diisi atau ditolak (mis. restriction tidak cocok). */
    NOT_CONFIGURED,

    /** Batas gratis panggilan Google Maps bulan ini sudah habis (lokal atau dari server). */
    QUOTA_EXCEEDED,

    /** Layanan tidak terjangkau, error HTTP lain, atau jawaban tidak dikenali. */
    NETWORK,
}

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
        /** Cache lama dipakai karena layanan peta tidak terjangkau. */
        val staleCache: Boolean = false,
    ) : MosqueSearchResult

    /** Layanan menjawab dengan sah, tetapi tidak ada masjid terpetakan di radius. */
    data class NoneNearby(
        val radiusMeters: Int = MosqueFinder.SEARCH_RADIUS_METERS,
        val fromCache: Boolean = false,
    ) : MosqueSearchResult

    /** Layanan peta gagal dihubungi/dikonfigurasi dan tidak ada cache yang layak dipakai. */
    data class Unavailable(
        val reason: MosqueUnavailableReason = MosqueUnavailableReason.NETWORK,
    ) : MosqueSearchResult
}

/**
 * Pencari masjid terdekat dari **Google Maps Places API (New) — Nearby Search**.
 *
 * - Endpoint `places:searchNearby` dengan `includedTypes=["mosque"]`, radius
 *   1 km, `rankPreference=DISTANCE`, maksimal 20 hasil. Satu pemeriksaan =
 *   satu panggilan HTTP.
 * - Field mask sengaja dibatasi ke `places.id,places.displayName,
 *   places.location,places.types` (SKU **Nearby Search Pro**). Jangan menambah
 *   field telepon/website/rating/ulasan karena menaikkan ke SKU Enterprise
 *   (kuota gratis 1.000/bulan, bukan 5.000/bulan).
 * - Kuota gratis Google Maps Platform (sejak Maret 2025): 5.000 panggilan
 *   Nearby Search Pro per bulan per project Google Cloud. Karena API key
 *   dipakai bersama semua pemasangan, aplikasi membatasi diri
 *   [GOOGLE_MONTHLY_CALL_BUDGET] panggilan per perangkat per bulan (cache 30
 *   hari membuat pemakaian normal jauh di bawah itu). Batas ini hanya penjaga
 *   lokal; pantau juga pemakaian di Google Cloud Console.
 * - API key diisi lewat `local.properties` (`googleMapsApiKey=...`), env
 *   `GOOGLE_MAPS_API_KEY`, atau `-PgoogleMapsApiKey=...`; tidak di-commit.
 *   Batasi key di Google Cloud: Android app (package + SHA-1 rilis) dan API
 *   `Places API (New)` saja.
 * - Cache 30 hari (termasuk hasil kosong agar tidak memanggil API berulang).
 *   Bila jaringan gagal atau kuota habis, cache lama (meski kedaluwarsa) masih
 *   dipakai selama pengguna berada dekat titik cache; cache kosong yang
 *   kedaluwarsa tidak dipakai karena tidak dapat dipercaya sebagai “tidak ada
 *   masjid”.
 *
 * Hanya dipanggil pada pemeriksaan eksplisit: tombol “Saya di masjid sekarang”,
 * atau — bila pengguna mengaktifkan deteksi masjid — pada waktu shalat wajib.
 * Data Google Maps dapat berbeda dari kondisi lapangan; tampilkan atribusi
 * “Powered by Google” di layar yang menampilkan hasilnya.
 */
object MosqueFinder {
    /** Radius pencarian masjid di sekitar pengguna. */
    const val SEARCH_RADIUS_METERS = 1_000

    /** Pengguna dianggap “di masjid” bila berada dalam jarak ini dari titiknya. */
    const val AT_MOSQUE_RADIUS_METERS = 250f

    /** Atribusi wajib Google Maps Platform untuk data Places. */
    const val ATTRIBUTION = "Powered by Google"

    /**
     * Batas panggilan Google Places per perangkat per bulan. Kuota gratis
     * Nearby Search Pro adalah 5.000/bulan per project (dibagi semua
     * pengguna), jadi perangkat dibatasi jauh di bawahnya.
     */
    internal const val GOOGLE_MONTHLY_CALL_BUDGET = 200

    private const val CACHE_MAX_AGE_MS = 30L * 24 * 60 * 60_000L
    private const val CACHE_REUSE_DISTANCE_METERS = 500f

    /**
     * Hasil kosong hanya dipakai ulang bila pengguna hampir tidak berpindah.
     * Cache 1 km yang kosong bisa salah menyimpulkan “tidak ada masjid” bila
     * pengguna sudah bergeser ke tepi radius cache.
     */
    private const val CACHE_EMPTY_REUSE_DISTANCE_METERS = 150f
    private const val CACHE_PREFS = "pengingat_sholat_mosques"
    private const val QUOTA_MONTH_KEY = "google_quota_month"
    private const val QUOTA_COUNT_KEY = "google_quota_count"

    /** Toleransi kecil untuk pembulatan radius permintaan Nearby Search. */
    private const val RADIUS_TOLERANCE_METERS = 50f

    private const val CONNECT_TIMEOUT_MS = 3_000
    private const val READ_TIMEOUT_MS = 8_000

    private const val PLACES_NEARBY_URL =
        "https://places.googleapis.com/v1/places:searchNearby"

    /**
     * Field mask SKU Pro (5.000 gratis/bulan). Jangan menambah field
     * Enterprise (nomor telepon, website, rating, jam buka, ulasan).
     */
    internal const val PLACE_FIELD_MASK =
        "places.id,places.displayName,places.location,places.types"

    private const val MAX_RESULT_COUNT = 20

    private const val USER_AGENT =
        "PengingatSholat/${BuildConfig.VERSION_NAME} " +
            "(mosque-check; Android; +https://github.com/ade-karya/pengingat-sholat)"

    /** API key tersedia saat build? Bila tidak, jangan panggil jaringan sama sekali. */
    val isConfigured: Boolean
        get() = BuildConfig.GOOGLE_MAPS_API_KEY.isNotBlank()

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

        when (val fetched = fetchFromNetwork(context, latitude, longitude)) {
            is FetchOutcome.Success -> {
                // Hasil kosong ikut disimpan: ini jawaban sah dari layanan dan
                // mencegah panggilan berulang di lokasi yang memang tidak ada
                // masjid terpetakan.
                saveCache(context, latitude, longitude, now, fetched.mosques)
                return@withContext resultFor(fetched.mosques, latitude, longitude)
            }
            is FetchOutcome.Failure -> {
                // Jaringan gagal/kuota habis: pakai cache lama bila ada masjid
                // dan pengguna masih dekat titik cache. Cache kosong kedaluwarsa
                // tidak cukup dipercaya.
                staleCache?.let { cached ->
                    return@withContext resultFor(
                        cached.mosques, latitude, longitude,
                        fromCache = true, staleCache = true,
                    )
                }
                return@withContext MosqueSearchResult.Unavailable(fetched.reason)
            }
        }
    }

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

    private sealed interface FetchOutcome {
        data class Success(val mosques: List<Mosque>) : FetchOutcome
        data class Failure(val reason: MosqueUnavailableReason) : FetchOutcome
    }

    private fun fetchFromNetwork(
        context: Context,
        latitude: Double,
        longitude: Double,
    ): FetchOutcome {
        if (!isConfigured) {
            return FetchOutcome.Failure(MosqueUnavailableReason.NOT_CONFIGURED)
        }
        // Hitung percobaan sebelum mengirim agar kegagalan berulang pun tidak
        // pernah melewati batas gratis.
        if (!consumeMonthlyBudget(context, System.currentTimeMillis())) {
            return FetchOutcome.Failure(MosqueUnavailableReason.QUOTA_EXCEEDED)
        }
        val body = nearbySearchRequestBody(latitude, longitude)
        return try {
            val text = postJson(
                url = PLACES_NEARBY_URL,
                body = body,
                apiKey = BuildConfig.GOOGLE_MAPS_API_KEY,
                androidPackage = context.packageName,
                androidCert = signingCertSha1(context),
            )
            val parsed = parsePlacesPayload(text, latitude, longitude)
            if (parsed != null) {
                FetchOutcome.Success(parsed)
            } else {
                FetchOutcome.Failure(MosqueUnavailableReason.NETWORK)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (http: PlacesHttpException) {
            FetchOutcome.Failure(unavailableReasonForHttpCode(http.code))
        } catch (_: Exception) {
            FetchOutcome.Failure(MosqueUnavailableReason.NETWORK)
        }
    }

    private fun postJson(
        url: String,
        body: String,
        apiKey: String,
        androidPackage: String,
        androidCert: String?,
    ): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("X-Goog-Api-Key", apiKey)
            setRequestProperty("X-Goog-FieldMask", PLACE_FIELD_MASK)
            setRequestProperty("User-Agent", USER_AGENT)
            // Restriksi API key Android (package + SHA-1) diverifikasi Google
            // dari dua header ini. Tanpa keduanya, Places membalas 403.
            setRequestProperty("X-Android-Package", androidPackage)
            if (!androidCert.isNullOrBlank()) {
                setRequestProperty("X-Android-Cert", androidCert)
            }
        }
        try {
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code !in 200..299) throw PlacesHttpException(code)
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private class PlacesHttpException(val code: Int) : IOException("Places HTTP $code")

    /**
     * SHA-1 sertifikat penanda tangan APK (huruf besar, tanpa titik dua),
     * format yang diharapkan header `X-Android-Cert`.
     */
    private fun signingCertSha1(context: Context): String? = runCatching {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES,
            )
            val signingInfo = info.signingInfo
            if (signingInfo == null) {
                null
            } else if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            }
        } else {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
        }
        val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return@runCatching null
        MessageDigest.getInstance("SHA-1")
            .digest(certBytes)
            .joinToString("") { "%02X".format(it) }
    }.getOrNull()

    internal fun unavailableReasonForHttpCode(code: Int): MosqueUnavailableReason = when (code) {
        401, 403 -> MosqueUnavailableReason.NOT_CONFIGURED
        429 -> MosqueUnavailableReason.QUOTA_EXCEEDED
        else -> MosqueUnavailableReason.NETWORK
    }

    /** Body Nearby Search (New); murni agar bisa diuji tanpa jaringan. */
    internal fun nearbySearchRequestBody(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int = SEARCH_RADIUS_METERS,
    ): String = JSONObject()
        .put("includedTypes", JSONArray().put("mosque"))
        .put("maxResultCount", MAX_RESULT_COUNT)
        .put("rankPreference", "DISTANCE")
        .put("languageCode", "id")
        .put(
            "locationRestriction",
            JSONObject().put(
                "circle",
                JSONObject()
                    .put(
                        "center",
                        JSONObject()
                            .put("latitude", latitude)
                            .put("longitude", longitude),
                    )
                    .put("radius", radiusMeters.toDouble()),
            ),
        )
        .toString()

    // ------------------------------------------------------------------ kuota

    internal fun quotaMonthKey(nowMillis: Long): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US)
        cal.timeInMillis = nowMillis
        return "%04d-%02d".format(
            Locale.US,
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
        )
    }

    internal fun canSpendMonthlyBudget(month: String, storedMonth: String?, used: Int): Boolean =
        storedMonth != month || used < GOOGLE_MONTHLY_CALL_BUDGET

    internal fun nextMonthlyUsage(month: String, storedMonth: String?, used: Int): Int =
        if (storedMonth == month) used.coerceAtLeast(0) + 1 else 1

    private fun consumeMonthlyBudget(context: Context, nowMillis: Long): Boolean {
        val prefs = context.applicationContext
            .getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
        val month = quotaMonthKey(nowMillis)
        val storedMonth = prefs.getString(QUOTA_MONTH_KEY, null)
        val used = prefs.getInt(QUOTA_COUNT_KEY, 0)
        if (!canSpendMonthlyBudget(month, storedMonth, used)) return false
        prefs.edit()
            .putString(QUOTA_MONTH_KEY, month)
            .putInt(QUOTA_COUNT_KEY, nextMonthlyUsage(month, storedMonth, used))
            .apply()
        return true
    }

    // ---------------------------------------------------------------- parser

    /** Parser murni (tanpa Android) agar bisa diuji di JVM. */
    internal fun parsePlaces(jsonText: String, centerLat: Double, centerLng: Double): List<Mosque> =
        parsePlacesPayload(jsonText, centerLat, centerLng) ?: emptyList()

    /**
     * Seperti [parsePlaces], tetapi null berarti respons bukan jawaban Places
     * yang sah (bukan JSON, halaman HTML, atau berisi objek `error`).
     * Respons `{}` atau `{"places":[]}` adalah jawaban sah “tidak ada masjid”.
     */
    internal fun parsePlacesPayload(
        jsonText: String,
        centerLat: Double,
        centerLng: Double,
    ): List<Mosque>? {
        val root = runCatching { JSONObject(jsonText) }.getOrNull() ?: return null
        if (root.has("error")) return null
        if (!root.has("places") || root.isNull("places")) return emptyList()
        val places = root.optJSONArray("places") ?: return null
        return runCatching { parsePlacesArray(places, centerLat, centerLng) }.getOrNull()
    }

    private fun parsePlacesArray(
        places: JSONArray,
        centerLat: Double,
        centerLng: Double,
    ): List<Mosque> {
        val result = ArrayList<Mosque>()
        for (i in 0 until places.length()) {
            val place = places.optJSONObject(i) ?: continue
            if (!hasMosqueType(place)) continue
            val location = place.optJSONObject("location") ?: continue
            val lat = location.optDouble("latitude", Double.NaN)
            val lng = location.optDouble("longitude", Double.NaN)
            if (lat.isNaN() || lng.isNaN() || (lat == 0.0 && lng == 0.0)) continue

            val distance = haversineMeters(centerLat, centerLng, lat, lng)
            if (distance > SEARCH_RADIUS_METERS + RADIUS_TOLERANCE_METERS) continue

            val name = place.optJSONObject("displayName")
                ?.optString("text")
                ?.trim()
                .orEmpty()
                .ifBlank { "Masjid" }
            result += Mosque(
                name = name,
                latitude = lat,
                longitude = lng,
                distanceMeters = distance,
            )
        }
        return sortedDistinct(result)
    }

    /** Bila field `types` ada, terima hanya tempat bertipe `mosque`. */
    private fun hasMosqueType(place: JSONObject): Boolean {
        val types = place.optJSONArray("types") ?: return true
        if (types.length() == 0) return true
        for (i in 0 until types.length()) {
            if (types.optString(i) == "mosque") return true
        }
        return false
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
