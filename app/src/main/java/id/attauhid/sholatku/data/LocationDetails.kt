package id.attauhid.sholatku.data

/**
 * Hasil pembacaan lokasi terbalik (reverse geocoding) dalam bentuk yang ringkas
 * dan netral bahasa. Nama negara/provinsi/kota mengikuti bahasa perangkat,
 * sedangkan kode negara selalu ISO 3166-1 alpha-2 (mis. ID, MY, SA).
 */
data class LocationDetails(
    val countryCode: String = "",
    val countryName: String = "",
    val province: String = "",
    val city: String = "",
    val district: String = "",
    val fullAddress: String = "",
    val resolvedAt: Long = 0L,
) {
    val hasArea: Boolean
        get() = countryName.isNotBlank() || province.isNotBlank() || city.isNotBlank()

    /** Contoh: "Kec. Coblong, Kota Bandung, Jawa Barat, Indonesia". */
    fun areaLine(includeDistrict: Boolean = true): String {
        val parts = buildList {
            if (includeDistrict) add(district)
            add(city)
            add(province)
            add(countryName)
        }
        return distinct(parts).joinToString(", ")
    }

    fun countryLabel(): String = when {
        countryCode.isBlank() -> countryName
        countryName.isBlank() -> countryCode.uppercase()
        else -> "${countryCode.uppercase()} · $countryName"
    }

    private fun distinct(values: List<String>): List<String> {
        val seen = HashSet<String>()
        return values.filter { value ->
            val trimmed = value.trim()
            trimmed.isNotEmpty() && seen.add(trimmed.lowercase())
        }
    }

    companion object {
        fun forCity(city: City, now: Long = System.currentTimeMillis()) = LocationDetails(
            countryCode = city.countryCode,
            countryName = city.countryName,
            province = city.province,
            city = city.name,
            resolvedAt = now,
        )
    }
}

/** Bendera dari kode ISO alpha-2; aman bila emoji tidak didukung font. */
fun countryFlag(code: String): String {
    val normalized = code.trim().uppercase()
    if (normalized.length != 2 || normalized.any { it !in 'A'..'Z' }) return ""
    val first = 0x1F1E6 + (normalized[0] - 'A')
    val second = 0x1F1E6 + (normalized[1] - 'A')
    return String(Character.toChars(first)) + String(Character.toChars(second))
}
