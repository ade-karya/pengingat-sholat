package id.attauhid.sholatku.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

/** Data cadangan v1: isi dua berkas SharedPreferences utama aplikasi. */
data class BackupData(
    val settings: Map<String, Any>,
    val progress: Map<String, Any>,
    val exportedAt: String,
)

/**
 * Codec cadangan JSON (v1.5). Tiap nilai disimpan bersama tag tipenya
 * (`bool/int/long/float/double/string`) agar round-trip SharedPreferences
 * persis seperti aslinya — termasuk koordinat float GPS. Codec murni
 * (hanya org.json) sehingga dapat diuji di JVM.
 */
object BackupCodec {
    const val APP_ID = "PengingatSholat"
    const val SCHEMA = 1

    /** Batas ukuran berkas impor agar tidak memuat file sembarang. */
    const val MAX_IMPORT_CHARS = 5_000_000

    fun encode(
        settings: Map<String, *>,
        progress: Map<String, *>,
        exportedAt: String,
    ): String {
        val root = JSONObject()
            .put("app", APP_ID)
            .put("schema", SCHEMA)
            .put("exportedAt", exportedAt)
            .put("settings", encodeSection(settings))
            .put("progress", encodeSection(progress))
        return root.toString()
    }

    fun decode(json: String): BackupData {
        require(json.length <= MAX_IMPORT_CHARS) { "Berkas terlalu besar." }
        val root = JSONObject(json)
        require(root.optString("app") == APP_ID) { "Bukan berkas cadangan Pengingat Sholat." }
        val schema = root.optInt("schema", -1)
        require(schema in 1..SCHEMA) { "Versi cadangan ($schema) tidak dikenali aplikasi ini." }
        return BackupData(
            settings = decodeSection(root.optJSONObject("settings")),
            progress = decodeSection(root.optJSONObject("progress")),
            exportedAt = root.optString("exportedAt", ""),
        )
    }

    private fun encodeSection(section: Map<String, *>): JSONObject {
        val obj = JSONObject()
        for ((key, value) in section) {
            val entry = when (value) {
                is Boolean -> JSONObject().put("t", "bool").put("v", value)
                is Int -> JSONObject().put("t", "int").put("v", value)
                is Long -> JSONObject().put("t", "long").put("v", value)
                is Float -> JSONObject().put("t", "float").put("v", value.toDouble())
                is Double -> JSONObject().put("t", "double").put("v", value)
                is String -> JSONObject().put("t", "string").put("v", value)
                else -> null // Set<String> dsb. tidak dipakai aplikasi; lewati.
            } ?: continue
            obj.put(key, entry)
        }
        return obj
    }

    private fun decodeSection(section: JSONObject?): Map<String, Any> {
        if (section == null) return emptyMap()
        val result = LinkedHashMap<String, Any>()
        val keys = section.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val entry = section.optJSONObject(key) ?: continue
            val value: Any = when (entry.optString("t")) {
                "bool" -> entry.optBoolean("v", false)
                "int" -> entry.optInt("v", 0)
                "long" -> entry.optLong("v", 0L)
                "float" -> entry.optDouble("v", 0.0).toFloat()
                "double" -> entry.optDouble("v", 0.0)
                "string" -> entry.optString("v", "")
                else -> continue
            }
            result[key] = value
        }
        return result
    }
}

/** Baca/tulis kedua SharedPreferences aplikasi untuk ekspor-impor lewat SAF. */
object BackupManager {
    const val SETTINGS_PREFS = "pengingat_sholat"
    const val PROGRESS_PREFS = "pengingat_sholat_progress"

    fun prefs(context: Context, name: String): SharedPreferences =
        context.applicationContext.getSharedPreferences(name, Context.MODE_PRIVATE)

    fun exportJson(context: Context, exportedAt: String): String = BackupCodec.encode(
        settings = prefs(context, SETTINGS_PREFS).all,
        progress = prefs(context, PROGRESS_PREFS).all,
        exportedAt = exportedAt,
    )

    /**
     * Tulis data hasil impor (menimpa isi kedua berkas). Pemanggil wajib
     * menyegarkan store di memori sesudahnya (mis. recreate Activity) dan
     * menyusun ulang alarm.
     */
    fun restore(context: Context, data: BackupData) {
        writeSection(prefs(context, SETTINGS_PREFS), data.settings)
        writeSection(prefs(context, PROGRESS_PREFS), data.progress)
    }

    private fun writeSection(prefs: SharedPreferences, values: Map<String, Any>) {
        val editor = prefs.edit().clear()
        for ((key, value) in values) {
            when (value) {
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Double -> editor.putFloat(key, value.toFloat())
                is String -> editor.putString(key, value)
            }
        }
        editor.commit()
    }
}
