package id.attauhid.sholatku

import id.attauhid.sholatku.location.MapLinks
import org.junit.Assert.assertEquals
import org.junit.Test

class MapLinksTest {
    @Test
    fun url_google_maps_berpusat_pada_titik() {
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=-6.208800,106.845600",
            MapLinks.googleMapsUrl(-6.2088, 106.8456),
        )
    }
}
