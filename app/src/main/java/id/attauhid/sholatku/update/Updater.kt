package id.attauhid.sholatku.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import id.attauhid.sholatku.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AvailableUpdate(
    val versionName: String,
    val tagName: String,
    /** Halaman rilis resmi di GitHub — unduhan dilakukan lewat browser pengguna. */
    val releaseUrl: String,
    val notes: String,
    val publishedAt: String,
    val sizeBytes: Long,
)

sealed interface UpdateCheck {
    data class Available(val update: AvailableUpdate) : UpdateCheck
    data object UpToDate : UpdateCheck
    data class Failed(val message: String) : UpdateCheck
}

/**
 * Pemeriksa rilis GitHub. Aplikasi **tidak** mengunduh dan memasang APK sendiri:
 *
 * - izin `REQUEST_INSTALL_PACKAGES` tidak dipakai sama sekali (Google melarang
 *   penggunaannya untuk self-update, dan pola “mengunduh lalu memasang APK” adalah
 *   ciri yang ditandai Play Protect sebagai hostile downloader);
 * - tombol pembaruan hanya membuka halaman rilis resmi GitHub di browser,
 *   sehingga unduhan & pemasangan sepenuhnya berada di tangan pengguna/browser.
 */
object Updater {
    private const val REPO = "ade-karya/pengingat-sholat"
    private const val API_URL = "https://api.github.com/repos/$REPO/releases/latest"
    private const val USER_AGENT = "PengingatSholat-Updater"

    suspend fun checkForUpdate(): UpdateCheck = withContext(Dispatchers.IO) {
        val connection = runCatching { (URL(API_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("User-Agent", USER_AGENT)
        } }.getOrElse {
            return@withContext UpdateCheck.Failed("Tidak dapat membuka koneksi. Periksa internet lalu coba lagi.")
        }

        try {
            val code = connection.responseCode
            if (code == 403 || code == 429) {
                return@withContext UpdateCheck.Failed("Batas pemeriksaan GitHub tercapai. Coba lagi beberapa saat.")
            }
            if (code != HttpURLConnection.HTTP_OK) {
                return@withContext UpdateCheck.Failed("GitHub membalas HTTP $code. Coba lagi nanti.")
            }
            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(body)
            if (json.optBoolean("draft") || json.optBoolean("prerelease")) {
                return@withContext UpdateCheck.UpToDate
            }
            val tag = json.optString("tag_name").trim()
            val remoteVersion = tag.removePrefix("v").removePrefix("V").ifBlank {
                json.optString("name").trim().removePrefix("v")
            }
            if (remoteVersion.isBlank() || !Version.isNewer(remoteVersion, BuildConfig.VERSION_NAME)) {
                return@withContext UpdateCheck.UpToDate
            }

            // Ukuran APK hanya untuk info tampilan; APK tidak diunduh aplikasi.
            val assets = json.optJSONArray("assets") ?: JSONArray()
            var apkSize = 0L
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                    apkSize = asset.optLong("size")
                    break
                }
            }

            val releaseUrl = json.optString("html_url").trim().ifBlank {
                if (tag.isNotBlank()) "https://github.com/$REPO/releases/tag/$tag" else ""
            }
            if (releaseUrl.isBlank()) {
                return@withContext UpdateCheck.Failed("Alamat halaman rilis tidak ditemukan.")
            }
            UpdateCheck.Available(
                AvailableUpdate(
                    versionName = remoteVersion,
                    tagName = tag,
                    releaseUrl = releaseUrl,
                    notes = json.optString("body").trim(),
                    publishedAt = json.optString("published_at"),
                    sizeBytes = apkSize,
                )
            )
        } catch (e: Exception) {
            UpdateCheck.Failed(e.message?.takeIf { it.isNotBlank() } ?: "Gagal memeriksa pembaruan.")
        } finally {
            connection.disconnect()
        }
    }

    /** Buka halaman rilis resmi di browser pengguna (bukan memasang dari dalam aplikasi). */
    fun openReleasePage(context: Context, update: AvailableUpdate): Result<Unit> = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(update.releaseUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
