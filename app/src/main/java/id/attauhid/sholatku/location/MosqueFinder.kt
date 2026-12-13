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
 * Pencari masjid terdekat dari OpenStreetMap (Overpass API).
 *
 * Hanya dipanggil pada pemeriksaan eksplisit: tombol “Saya di masjid sekarang”,
 * atau — bila pengguna mengaktifkan deteksi masjid — pada waktu shalat wajib.
 * Hasil disimpan di perangkat selama 30 hari (dan dipakai ulang selama pengguna
 * berada dalam 500 m dari titik pusat cache) agar tidak memanggil API berulang.
 *
 * Data OSM bersifat sukarela masyarakat: ketepatan nama/koordinat dapat berbeda
 * dari data resmi. Bila titik tidak ditemukan, cek manual tetap tersedia.
 */
object MosqueFinder {
    /** Radius pencarian masjid di sekitar pengguna. */
    const val SEARCH_RADIUS_METERS = 1_000

    /** Pengguna dianggap “di masjid” bila berada dalam jarak ini dari titiknya. */
    const val AT_MOSQUE_RADIUS_METERS = 250f

    private const val OVERPASS_URL = "https://overpass-api.de/api/interpreter"
    private const val CACHE_MAX_AGE_MS = 30L * 24 * 60 * 60_000L
    private const val CACHE_REUSE_DISTANCE_METERS = 500f
    private const val CACHE_PREFS = "pengingat_sholat_mosques"

    suspend fun nearest(context: Context, latitude: Double, longitude: Double): Result<Mosque?> =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val cache = readCache(context)
            val cacheUsable = cache != null &&
                now - cache.fetchedAt in 0..CACHE_MAX_AGE_MS &&
                haversineMeters(cache.centerLat, cache.centerLng, latitude, longitude) <=
                CACHE_REUSE_DISTANCE_METERS

            val mosques: List<Mosque> = if (cacheUsable) {
                cache.mosques
            } else {
                runCatching { fetch(latitude, longitude) }
                    .onSuccess { fetched ->
                        if (fetched.isNotEmpty()) saveCache(context, latitude, longitude, now, fetched)
                    }
                    .getOrElse { cache?.mosques.orEmpty() }
            }

            val nearest = mosques.minByOrNull { mosque ->
                haversineMeters(latitude, longitude, mosque.latitude, mosque.longitude)
            }?.let { mosque ->
                mosque.copy(
                    distanceMeters = haversineMeters(
                        latitude, longitude, mosque.latitude, mosque.longitude,
                    )
                )
            }
            Result.success(nearest)
        }

    private fun fetch(latitude: Double, longitude: Double): List<Mosque> {
        val around = "%d,%.6f,%.6f".format(Locale.US, SEARCH_RADIUS_METERS, latitude, longitude)
        val query = "[out:json][timeout:15];(" +
            "node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$around);" +
            "way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$around);" +
            "relation[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$around);" +
            "node[\"building\"=\"mosque\"](around:$around);" +
            "way[\"building\"=\"mosque\"](around:$around);" +
            ");out center tags;"
        val body = URLEncoder.encode("data=$query", Charsets.UTF_8.name())

        val connection = (URL(OVERPASS_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "PengingatSholat/${BuildConfig.VERSION_NAME} (mosque-check; Android)")
        }
        try {
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("Overpass HTTP $code")
            val text = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            return parseOverpass(text, latitude, longitude)
        } finally {
            connection.disconnect()
        }
    }

    /** Parser murni (tanpa Android) agar bisa diuji di JVM. */
    internal fun parseOverpass(jsonText: String, centerLat: Double, centerLng: Double): List<Mosque> {
        val elements = JSONObject(jsonText).optJSONArray("elements") ?: return emptyList()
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
            if (distance > SEARCH_RADIUS_METERS + 50f) continue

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
        return result
            .sortedBy { it.distanceMeters }
            .distinctBy { "${it.name.lowercase(Locale.US)}|${"%.4f".format(it.latitude)}|${"%.4f".format(it.longitude)}" }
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
            val array = root.optJSONArray("mosques") ?: JSONArray()
            val mosques = ArrayList<Mosque>(array.length())
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                mosques += Mosque(
                    name = item.optString("name", "Masjid"),
                    latitude = item.optDouble("lat"),
                    longitude = item.optDouble("lng"),
                    distanceMeters = 0f,
                )
            }
            MosqueCache(
                centerLat = root.optDouble("lat"),
                centerLng = root.optDouble("lng"),
                fetchedAt = root.optLong("at"),
                mosques = mosques,
            )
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
