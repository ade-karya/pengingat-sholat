package id.attauhid.sholatku

import id.attauhid.sholatku.location.OsmContribution
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Aturan murni kontribusi OSM (tanpa jaringan/Android). */
class OsmContributionTest {
    @Test
    fun teks_catatan_memuat_nama_dan_batas_panjang() {
        val text = OsmContribution.noteText("Masjid Al-Ikhlas")
        assertTrue(text.contains("Masjid Al-Ikhlas"))
        assertTrue(text.contains("amenity=place_of_worship"))

        val fallback = OsmContribution.noteText("  ")
        assertTrue(fallback.contains("nama belum diketahui"))

        val longName = "Masjid " + "Sangat Panjang ".repeat(100)
        assertTrue(OsmContribution.noteText(longName).length <= 500)
    }

    @Test
    fun url_editor_dan_google_maps_berpusat_pada_titik() {
        assertEquals(
            "https://www.openstreetmap.org/edit#map=19/-6.208800/106.845600",
            OsmContribution.editorUrl(-6.2088, 106.8456),
        )
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=-6.208800,106.845600",
            OsmContribution.googleMapsUrl(-6.2088, 106.8456),
        )
    }

    @Test
    fun parser_respons_catatan_menerima_url_dan_id() {
        assertEquals(
            "https://www.openstreetmap.org/note/12345",
            OsmContribution.parseNoteResponse(
                """{"type":"Feature","id":12345,"properties":{"id":12345,"url":"https://www.openstreetmap.org/note/12345"}}""",
            ),
        )
        assertEquals(
            "https://www.openstreetmap.org/note/777",
            OsmContribution.parseNoteResponse("""{"id":777,"properties":{}}"""),
        )
        assertNull(OsmContribution.parseNoteResponse("<html>502</html>"))
        assertNull(OsmContribution.parseNoteResponse("""{"properties":{"url":""}}"""))
    }
}
