package id.attauhid.sholatku.location

import java.util.Locale

/** Tautan peta yang dibuka di browser/aplikasi peta pengguna (tanpa API key). */
object MapLinks {
    /**
     * URL Google Maps pada titik koordinat. Untuk masjid yang belum terpetakan,
     * pengguna dapat mengetuk “Tambahkan tempat” di aplikasi Google Maps
     * (perlu akun Google); tidak ada API tulis Google Maps yang gratis.
     */
    fun googleMapsUrl(latitude: Double, longitude: Double): String =
        "https://www.google.com/maps/search/?api=1&query=%.6f,%.6f"
            .format(Locale.US, latitude, longitude)
}
