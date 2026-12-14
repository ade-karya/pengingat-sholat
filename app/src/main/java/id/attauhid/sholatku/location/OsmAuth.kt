package id.attauhid.sholatku.location

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import id.attauhid.sholatku.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.Locale

/**
 * Login OpenStreetMap lewat OAuth 2.0 (Authorization Code + PKCE) di browser
 * resmi OSM — password pengguna tidak pernah masuk ke aplikasi ini.
 *
 * Prasyarat: aplikasi didaftarkan pengguna di
 * https://www.openstreetmap.org/settings sebagai public client dengan
 * redirect URI [REDIRECT_URI], lalu [CLIENT_ID] diisi. Token akses/refresh
 * disimpan terenkripsi (Android Keystore via EncryptedSharedPreferences);
 * fallback bila enkripsi tidak tersedia adalah penyimpanan privat aplikasi.
 * Dengan token ber-scope write_api, masjid dapat dibuat langsung sebagai
 * node lewat API ([createMosqueNode]) atas nama akun pengguna.
 */
object OsmAuth {
    /**
     * Client ID aplikasi OAuth OSM (public client). Kosong = login belum
     * dikonfigurasi; dialog kontribusi menyembunyikan tombol masuk.
     */
    const val CLIENT_ID = "0KOhT8P-WBVP_IrfPqJ_rZsW1YUIIig8G2XyZKi_6OY"

    const val REDIRECT_URI = "sholatku://osm-auth"
    private const val AUTHORIZE_URL = "https://www.openstreetmap.org/oauth2/authorize"
    private const val TOKEN_URL = "https://www.openstreetmap.org/oauth2/token"
    private const val API_BASE = "https://www.openstreetmap.org/api/0.6"
    private const val SCOPE = "write_api read_prefs"

    private const val PREFS_ENCRYPTED = "osm_auth_encrypted"
    private const val PREFS_FALLBACK = "osm_auth_private"
    private const val PREFS_PUBLIC = "osm_auth_public"

    private const val KEY_ACCESS = "access_token"
    private const val KEY_REFRESH = "refresh_token"
    private const val KEY_EXPIRES_AT = "expires_at_ms"
    private const val KEY_VERIFIER = "pending_verifier"
    private const val KEY_STATE = "pending_state"
    private const val KEY_USERNAME = "username"

    private const val USER_AGENT =
        "PengingatSholat/${BuildConfig.VERSION_NAME} " +
            "(osm-login; Android; +https://github.com/ade-karya/pengingat-sholat)"

    val isConfigured: Boolean get() = CLIENT_ID.isNotBlank()

    /** Simpan verifier+state sementara, kembalikan URL authorize untuk browser. */
    fun beginLogin(context: Context): String {
        require(isConfigured) { "Client ID OSM belum diisi" }
        val verifier = randomToken(32)
        val state = randomToken(16)
        prefs(context).edit()
            .putString(KEY_VERIFIER, verifier)
            .putString(KEY_STATE, state)
            .apply()
        val challenge = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray()))
        val query = listOf(
            "response_type" to "code",
            "client_id" to CLIENT_ID,
            "redirect_uri" to REDIRECT_URI,
            "scope" to SCOPE,
            "state" to state,
            "code_challenge" to challenge,
            "code_challenge_method" to "S256",
        ).joinToString("&") { (k, v) ->
            "${URLEncoder.encode(k, Charsets.UTF_8.name())}=" +
                URLEncoder.encode(v, Charsets.UTF_8.name())
        }
        return "$AUTHORIZE_URL?$query"
    }

    /**
     * Tangani redirect `sholatku://osm-auth` dari browser: tukar code dengan
     * token, simpan terenkripsi, lalu ambil nama akun untuk ditampilkan.
     * Mengembalikan nama akun bila berhasil.
     */
    suspend fun handleRedirect(context: Context, data: Uri): Result<String?> =
        withContext(Dispatchers.IO) {
            runCatching {
                data.getQueryParameter("error")?.let { err ->
                    val desc = data.getQueryParameter("error_description").orEmpty()
                    error("OSM menolak otorisasi: $err" + if (desc.isNotBlank()) " — $desc" else "")
                }
                val code = data.getQueryParameter("code")
                    ?: error("Kode otorisasi tidak ditemukan")
                val state = data.getQueryParameter("state")
                val store = prefs(context)
                val expectedState = store.getString(KEY_STATE, null)
                val verifier = store.getString(KEY_VERIFIER, null)
                store.edit().remove(KEY_STATE).remove(KEY_VERIFIER).apply()
                require(verifier != null && expectedState != null && state == expectedState) {
                    "State OAuth tidak cocok; ulangi masuk dari aplikasi"
                }
                val body = formBody(
                    "grant_type" to "authorization_code",
                    "code" to code,
                    "redirect_uri" to REDIRECT_URI,
                    "client_id" to CLIENT_ID,
                    "code_verifier" to verifier,
                )
                val token = JSONObject(postForm(TOKEN_URL, body))
                saveTokens(store, token)
                fetchUsername(context)
            }
        }

    fun isLoggedIn(context: Context): Boolean =
        !prefs(context).getString(KEY_ACCESS, null).isNullOrBlank()

    /** Nama akun OSM yang terakhir diketahui (bukan rahasia), atau null. */
    fun username(context: Context): String? =
        context.applicationContext
            .getSharedPreferences(PREFS_PUBLIC, Context.MODE_PRIVATE)
            .getString(KEY_USERNAME, null)
            ?.takeIf { it.isNotBlank() }

    fun logout(context: Context) {
        prefs(context).edit().clear().apply()
        context.applicationContext
            .getSharedPreferences(PREFS_PUBLIC, Context.MODE_PRIVATE)
            .edit().clear().apply()
    }

    /**
     * Buat node masjid langsung di OSM atas akun yang masuk:
     * changeset -> node (amenity=place_of_worship, religion=muslim) -> tutup
     * changeset. Mengembalikan URL node publiknya.
     */
    suspend fun createMosqueNode(
        context: Context,
        latitude: Double,
        longitude: Double,
        mosqueName: String?,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val token = accessToken(context) ?: error("Belum masuk OpenStreetMap")
            val name = mosqueName?.trim().orEmpty().ifBlank { "Masjid" }
            val lat = "%.6f".format(Locale.US, latitude)
            val lon = "%.6f".format(Locale.US, longitude)
            val changesetXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<osm>\n" +
                "  <changeset>\n" +
                "    <tag k=\"comment\" v=\"Menambahkan masjid dari Pengingat Sholat: " +
                "${xmlEscape(name)}\"/>\n" +
                "    <tag k=\"created_by\" v=\"Pengingat Sholat/${BuildConfig.VERSION_NAME}\"/>\n" +
                "  </changeset>\n</osm>"
            val changesetId = parseXmlId(
                apiCall(
                    context, token, "PUT", "$API_BASE/changeset/create", changesetXml,
                ),
                "changeset",
            ) ?: error("Changeset OSM tidak berhasil dibuat")
            try {
                val nodeXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<osm>\n" +
                    "  <node lat=\"$lat\" lon=\"$lon\">\n" +
                    "    <tag k=\"amenity\" v=\"place_of_worship\"/>\n" +
                    "    <tag k=\"religion\" v=\"muslim\"/>\n" +
                    "    <tag k=\"name\" v=\"${xmlEscape(name)}\"/>\n" +
                    "  </node>\n</osm>"
                val nodeId = parseXmlId(
                    apiCall(context, token, "POST", "$API_BASE/node/create?changeset=$changesetId", nodeXml),
                    "node",
                ) ?: error("Node masjid tidak berhasil dibuat")
                "https://www.openstreetmap.org/node/$nodeId"
            } finally {
                runCatching {
                    apiCall(context, token, "PUT", "$API_BASE/changeset/$changesetId/close", null)
                }
            }
        }
    }

    // ------------------------------------------------------------ token

    private suspend fun accessToken(context: Context): String? {
        val store = prefs(context)
        val token = store.getString(KEY_ACCESS, null)?.takeIf { it.isNotBlank() } ?: return null
        val expiresAt = store.getLong(KEY_EXPIRES_AT, 0L)
        if (expiresAt > System.currentTimeMillis() + 60_000L) return token
        val refresh = store.getString(KEY_REFRESH, null)?.takeIf { it.isNotBlank() } ?: return token
        return runCatching {
            val body = formBody(
                "grant_type" to "refresh_token",
                "refresh_token" to refresh,
                "client_id" to CLIENT_ID,
            )
            val json = JSONObject(postForm(TOKEN_URL, body))
            saveTokens(store, json)
            store.getString(KEY_ACCESS, token)
        }.getOrDefault(token)
    }

    private fun saveTokens(store: SharedPreferences, token: JSONObject) {
        val access = token.optString("access_token")
        require(access.isNotBlank()) { "Token akses tidak ada pada respons OSM" }
        val expiresInSec = token.optLong("expires_in", 3600L)
        store.edit()
            .putString(KEY_ACCESS, access)
            .putString(KEY_REFRESH, token.optString("refresh_token").ifBlank { null })
            .putLong(KEY_EXPIRES_AT, System.currentTimeMillis() + expiresInSec * 1000L)
            .apply()
    }

    private suspend fun fetchUsername(context: Context): String? {
        val token = accessToken(context) ?: return null
        val name = runCatching {
            val connection = (URL("$API_BASE/user/details.json").openConnection()
                as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 15_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("User-Agent", USER_AGENT)
            }
            try {
                if (connection.responseCode !in 200..299) return@runCatching null
                val text = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                JSONObject(text).optJSONObject("user")?.optString("display_name")
            } finally {
                connection.disconnect()
            }
        }.getOrNull()?.takeIf { it.isNotBlank() }
        if (name != null) {
            context.applicationContext
                .getSharedPreferences(PREFS_PUBLIC, Context.MODE_PRIVATE)
                .edit().putString(KEY_USERNAME, name).apply()
        }
        return name
    }

    // ------------------------------------------------------------ http

    private fun apiCall(
        @Suppress("UNUSED_PARAMETER") context: Context,
        token: String,
        method: String,
        url: String,
        bodyXml: String?,
    ): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            readTimeout = 20_000
            if (bodyXml != null) doOutput = true
            setRequestProperty("Accept", "application/xml, application/json")
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("User-Agent", USER_AGENT)
            if (bodyXml != null) setRequestProperty("Content-Type", "text/xml; charset=UTF-8")
        }
        try {
            if (bodyXml != null) {
                connection.outputStream.use { it.write(bodyXml.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            if (code !in 200..299) throw httpError(connection, code)
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    /** Pesan error OAuth dari body JSON server (error + error_description), bila ada. */
    internal fun oauthErrorMessage(body: String): String {
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return body.take(300)
        val error = json.optString("error")
        val description = json.optString("error_description")
        return listOf(error, description).filter { it.isNotBlank() }
            .joinToString(": ").ifBlank { body.take(300) }
    }

    private fun httpError(connection: HttpURLConnection, code: Int): IOException {
        val body = runCatching {
            (connection.errorStream ?: connection.inputStream)
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrDefault("")
        return IOException("HTTP $code: ${oauthErrorMessage(body)}")
    }

    private fun postForm(url: String, body: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 20_000
            doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", USER_AGENT)
        }
        try {
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code !in 200..299) throw httpError(connection, code)
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun formBody(vararg pairs: Pair<String, String>): String =
        pairs.joinToString("&") { (k, v) ->
            "${URLEncoder.encode(k, Charsets.UTF_8.name())}=" +
                URLEncoder.encode(v, Charsets.UTF_8.name())
        }

    internal fun parseXmlId(xml: String, tag: String): String? =
        Regex("<$tag\\s[^>]*\\bid=\"(\\d+)\"").find(xml)?.groupValues?.get(1)

    private fun xmlEscape(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    private fun randomToken(byteCount: Int): String {
        val bytes = ByteArray(byteCount)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    // ------------------------------------------------------------ storage

    private fun prefs(context: Context): SharedPreferences {
        val appContext = context.applicationContext
        return try {
            EncryptedSharedPreferences.create(
                appContext,
                PREFS_ENCRYPTED,
                MasterKey.Builder(appContext)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build(),
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        } catch (_: Exception) {
            // Perangkat/emulator tanpa Keystore yang layak: tetap privat per aplikasi.
            appContext.getSharedPreferences(PREFS_FALLBACK, Context.MODE_PRIVATE)
        }
    }
}
