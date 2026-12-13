package id.attauhid.sholatku.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Tempat tersimpan pengguna: Rumah, Kantor, Masjid langganan, dst. (v1.7). */
data class SavedPlace(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val countryCode: String = "",
    val countryName: String = "",
    val province: String = "",
    val city: String = "",
    val district: String = "",
) {
    fun details(resolvedAt: Long = 0L): LocationDetails = LocationDetails(
        countryCode = countryCode,
        countryName = countryName,
        province = province,
        city = city,
        district = district,
        resolvedAt = resolvedAt,
    )

    fun areaLine(): String = details().areaLine().ifBlank { name }
}

/** Codec JSON tempat tersimpan — murni (org.json) agar dapat diuji di JVM. */
object SavedPlacesCodec {
    fun encode(places: List<SavedPlace>): String {
        val array = JSONArray()
        for (place in places) {
            array.put(
                JSONObject()
                    .put("name", place.name)
                    .put("lat", place.latitude)
                    .put("lng", place.longitude)
                    .put("tz", place.timeZoneId)
                    .put("countryCode", place.countryCode)
                    .put("countryName", place.countryName)
                    .put("province", place.province)
                    .put("city", place.city)
                    .put("district", place.district),
            )
        }
        return array.toString()
    }

    fun decode(json: String?): List<SavedPlace> {
        if (json.isNullOrBlank()) return emptyList()
        val array = runCatching { JSONArray(json) }.getOrNull() ?: return emptyList()
        val result = ArrayList<SavedPlace>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val name = obj.optString("name").trim()
            if (name.isBlank()) continue
            val lat = obj.optDouble("lat", Double.NaN)
            val lng = obj.optDouble("lng", Double.NaN)
            if (lat.isNaN() || lng.isNaN()) continue
            result += SavedPlace(
                name = name,
                latitude = lat,
                longitude = lng,
                timeZoneId = obj.optString("tz", "Asia/Jakarta").ifBlank { "Asia/Jakarta" },
                countryCode = obj.optString("countryCode"),
                countryName = obj.optString("countryName"),
                province = obj.optString("province"),
                city = obj.optString("city"),
                district = obj.optString("district"),
            )
        }
        return result
    }

    /** Simpan: nama yang sama (abaikan huruf besar/kecil) diganti, sisanya dipertahankan urutannya. */
    fun upsert(places: List<SavedPlace>, place: SavedPlace): List<SavedPlace> {
        val key = place.name.trim().lowercase()
        if (key.isBlank()) return places
        return places.filterNot { it.name.trim().lowercase() == key } + place.copy(name = place.name.trim())
    }

    fun remove(places: List<SavedPlace>, name: String): List<SavedPlace> {
        val key = name.trim().lowercase()
        return places.filterNot { it.name.trim().lowercase() == key }
    }
}

/** Penyimpanan tempat tersimpan di SharedPreferences khusus (JSON, tanpa akun). */
class SavedPlacesStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "pengingat_sholat_places", Context.MODE_PRIVATE,
    )

    fun list(): List<SavedPlace> = SavedPlacesCodec.decode(prefs.getString(KEY, null))

    fun save(place: SavedPlace): List<SavedPlace> {
        val next = SavedPlacesCodec.upsert(list(), place)
        prefs.edit().putString(KEY, SavedPlacesCodec.encode(next)).apply()
        return next
    }

    fun delete(name: String): List<SavedPlace> {
        val next = SavedPlacesCodec.remove(list(), name)
        prefs.edit().putString(KEY, SavedPlacesCodec.encode(next)).apply()
        return next
    }

    companion object {
        private const val KEY = "places_json"
    }
}
