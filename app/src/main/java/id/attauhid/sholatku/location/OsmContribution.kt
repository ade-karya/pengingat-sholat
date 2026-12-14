package id.attauhid.sholatku.location

import id.attauhid.sholatku.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

/**
 * Kontribusi sukarela ke OpenStreetMap bila masjid di lokasi pengguna belum
 * terpetakan. Dua jalur, keduanya hanya berjalan atas aksi eksplisit pengguna
 * dari dialog Beranda (tidak ada pengiriman diam-diam):
 *
 * - **Catatan OSM** ([createNote]): `POST /api/0.6/notes` — catatan pada
 *   koordinat yang ditinjau mapper sukarelawan; tidak memerlukan akun.
 * - **Editor OSM** ([editorUrl]): membuka editor iD di browser pada titik
 *   yang sama agar pengguna dapat menambahkan titik masjidnya langsung
 *   (memerlukan akun OSM untuk menyimpan).
 */
object OsmContribution {
    private const val NOTES_URL = "https://www.openstreetmap.org/api/0.6/notes.json"
    private const val NOTE_MAX_LENGTH = 500

    private const val USER_AGENT =
        "PengingatSholat/${BuildConfig.VERSION_NAME} " +
            "(mosque-contribution; Android; +https://github.com/ade-karya/pengingat-sholat)"

    /** URL editor OSM yang berpusat pada titik masjid. */
    fun editorUrl(latitude: Double, longitude: Double): String =
        "https://www.openstreetmap.org/edit#map=19/%.6f/%.6f"
            .format(Locale.US, latitude, longitude)

    /**
     * URL Google Maps pada titik yang sama, sebagai alternatif kontribusi.
     * Berbeda dengan catatan OSM, Google Maps hanya bisa memuat tempat baru
     * dari dalam aplikasi Google Maps oleh pengguna yang masuk akun Google
     * (tidak ada API tulis gratis tanpa API key/penagihan), jadi tombol ini
     * hanya membuka peta pada koordinatnya — pengguna yang menambahkan.
     */
    fun googleMapsUrl(latitude: Double, longitude: Double): String =
        "https://www.google.com/maps/search/?api=1&query=%.6f,%.6f"
            .format(Locale.US, latitude, longitude)

    /** Teks catatan OSM untuk satu masjid yang belum terpetakan. */
    fun noteText(mosqueName: String?): String {
        val name = mosqueName?.trim().orEmpty().ifBlank { "Masjid (nama belum diketahui)" }
        val text = "Masjid belum terpetakan di OpenStreetMap: $name. Mohon ditambahkan " +
            "sebagai masjid (amenity=place_of_worship, religion=muslim) di titik ini. " +
            "Dikirim dari aplikasi Pengingat Sholat oleh pengguna yang sedang berada di lokasi."
        return text.take(NOTE_MAX_LENGTH)
    }

    /**
     * Kirim catatan ke OSM. Berhasil mengembalikan URL catatan publiknya.
     */
    suspend fun createNote(latitude: Double, longitude: Double, mosqueName: String?): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val body = listOf(
                    "lat" to "%.6f".format(Locale.US, latitude),
                    "lon" to "%.6f".format(Locale.US, longitude),
                    "text" to noteText(mosqueName),
                ).joinToString("&") { (k, v) ->
                    "${URLEncoder.encode(k, Charsets.UTF_8.name())}=" +
                        URLEncoder.encode(v, Charsets.UTF_8.name())
                }
                val connection = (URL(NOTES_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", USER_AGENT)
                }
                try {
                    connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                    val code = connection.responseCode
                    if (code !in 200..299) throw IOException("OSM Notes HTTP $code")
                    val text = connection.inputStream.bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                    parseNoteResponse(text)
                        ?: throw IOException("Respons OSM Notes tidak dikenali")
                } finally {
                    connection.disconnect()
                }
            }
        }

    /** Ekstrak URL catatan dari respons JSON OSM Notes (murni, untuk diuji). */
    internal fun parseNoteResponse(jsonText: String): String? {
        val root = runCatching { JSONObject(jsonText) }.getOrNull() ?: return null
        val url = root.optJSONObject("properties")?.optString("url").orEmpty()
        if (url.startsWith("https://")) return url
        val id = root.optLong("id", 0L)
        return if (id > 0L) "https://www.openstreetmap.org/note/$id" else null
    }
}
