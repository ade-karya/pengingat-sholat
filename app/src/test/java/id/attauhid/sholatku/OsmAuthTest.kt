package id.attauhid.sholatku

import id.attauhid.sholatku.location.OsmAuth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Parser murni alur login/kontribusi OSM (tanpa jaringan/Android). */
class OsmAuthTest {
    @Test
    fun parse_id_changeset_dan_node() {
        assertEquals(
            "12345",
            OsmAuth.parseXmlId(
                "<?xml version=\"1.0\"?><osm><changeset id=\"12345\"/></osm>",
                "changeset",
            ),
        )
        assertEquals(
            "6789",
            OsmAuth.parseXmlId(
                "<osm><node id=\"6789\" lat=\"-6.2\" lon=\"106.8\"/></osm>",
                "node",
            ),
        )
        assertNull(OsmAuth.parseXmlId("<osm></osm>", "node"))
        assertNull(OsmAuth.parseXmlId("<html>502</html>", "changeset"))
    }

    @Test
    fun pesan_error_oauth_dari_server() {
        assertEquals(
            "invalid_client: Client authentication failed",
            OsmAuth.oauthErrorMessage(
                """{"error":"invalid_client","error_description":"Client authentication failed"}""",
            ),
        )
        assertEquals(
            "invalid_grant",
            OsmAuth.oauthErrorMessage("""{"error":"invalid_grant"}"""),
        )
        // Bukan JSON: potong apa adanya untuk ditampilkan.
        assertEquals("bukan json", OsmAuth.oauthErrorMessage("bukan json"))
    }
}
