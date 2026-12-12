package id.attauhid.sholatku.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import id.attauhid.sholatku.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class AvailableUpdate(
    val versionName: String,
    val tagName: String,
    val apkUrl: String,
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
 * Pemeriksa rilis GitHub dan pemasang APK di dalam aplikasi.
 *
 * Keamanan: APK yang diunduh hanya dipasang jika nama paket sama, versi lebih
 * baru, dan sidik jari sertifikat penandatangan sama dengan aplikasi terpasang.
 * Dengan begitu tautan rilis yang dibajak tetap tidak bisa menyisipkan APK lain.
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

            val assets = json.optJSONArray("assets") ?: JSONArray()
            var apkName: String? = null
            var apkUrl: String? = null
            var apkSize = 0L
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkName = name
                    apkUrl = asset.optString("browser_download_url")
                    apkSize = asset.optLong("size")
                    break
                }
            }
            if (apkUrl.isNullOrBlank()) {
                return@withContext UpdateCheck.Failed("Rilis terbaru belum memiliki berkas APK.")
            }
            UpdateCheck.Available(
                AvailableUpdate(
                    versionName = remoteVersion,
                    tagName = tag,
                    apkUrl = apkUrl,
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

    suspend fun download(
        context: Context,
        update: AvailableUpdate,
        onProgress: (Int) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, "PengingatSholat-${update.versionName}.apk")
        if (target.isFile && target.length() > 0 &&
            (update.sizeBytes <= 0L || target.length() == update.sizeBytes)
        ) {
            onProgress(100)
            return@withContext Result.success(target)
        }
        val part = File(dir, "${target.name}.part")
        part.delete()
        val connection = runCatching { (URL(update.apkUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/octet-stream")
            setRequestProperty("User-Agent", USER_AGENT)
        } }.getOrElse {
            return@withContext Result.failure(IOException("Tidak dapat mengunduh. Periksa internet."))
        }

        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IOException("Unduhan gagal (HTTP $code)."))
            }
            val total = connection.contentLengthLong.takeIf { it > 0L } ?: update.sizeBytes
            var copied = 0L
            connection.inputStream.use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        copied += read
                        if (total > 0L) {
                            onProgress(((copied * 100L) / total).toInt().coerceIn(0, 100))
                        }
                    }
                    output.flush()
                }
            }
            if (copied <= 0L) {
                part.delete()
                return@withContext Result.failure(IOException("Berkas APK kosong."))
            }
            if (total > 0L && copied != total) {
                part.delete()
                return@withContext Result.failure(IOException("Unduhan terputus. Coba lagi."))
            }
            if (target.exists()) target.delete()
            if (!part.renameTo(target)) {
                part.copyTo(target, overwrite = true)
                part.delete()
            }
            onProgress(100)
            Result.success(target)
        } catch (e: Exception) {
            part.delete()
            Result.failure(IOException(e.message ?: "Unduhan gagal.", e))
        } finally {
            connection.disconnect()
        }
    }

    fun verify(context: Context, file: File): Result<Unit> {
        if (!file.isFile || file.length() <= 0L) {
            return Result.failure(IOException("Berkas APK tidak ditemukan."))
        }
        return runCatching {
            val pm = context.packageManager
            val flags = packageFlags()
            val archive = pm.getPackageArchiveInfo(file.absolutePath, flags)
                ?: error("APK tidak dapat dibaca.")
            if (archive.packageName != context.packageName) {
                error("Nama paket APK tidak cocok dengan aplikasi ini.")
            }
            val installed = pm.getPackageInfo(context.packageName, flags)
            val installedSigners = signerHashes(installed)
            val archiveSigners = signerHashes(archive)
            if (installedSigners.isEmpty() || archiveSigners.isEmpty()) {
                error("Sertifikat APK tidak dapat diverifikasi.")
            }
            if (installedSigners != archiveSigners) {
                error("Tanda tangan APK berbeda dari aplikasi terpasang. Demi keamanan, pembaruan dibatalkan.")
            }
            if (versionCode(archive) <= versionCode(installed)) {
                error("APK bukan versi yang lebih baru.")
            }
            Unit
        }
    }

    // minSdk 26 (Android 8.0): canRequestPackageInstalls selalu tersedia.
    fun canRequestInstall(context: Context): Boolean {
        return context.packageManager.canRequestPackageInstalls()
    }

    /** Null bila layar izin tidak tersedia di perangkat. */
    fun installPermissionIntent(context: Context): Intent? {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        )
        return if (intent.resolveActivity(context.packageManager) != null) intent else null
    }

    fun install(context: Context, file: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun packageFlags(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }
    }

    private fun signerHashes(info: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        }
        return signatures?.mapTo(mutableSetOf()) { signature ->
            MessageDigest.getInstance("SHA-256")
                .digest(signature.toByteArray())
                .joinToString("") { "%02x".format(it) }
        } ?: emptySet()
    }

    private fun versionCode(info: PackageInfo): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
    }
}
