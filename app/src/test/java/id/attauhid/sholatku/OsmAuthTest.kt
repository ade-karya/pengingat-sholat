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
}
