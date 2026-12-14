package id.attauhid.sholatku

import id.attauhid.sholatku.location.Mosque
import id.attauhid.sholatku.location.MosqueFinder
import id.attauhid.sholatku.location.MosqueSearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Aturan murni pencarian masjid (tanpa Android/jaringan) agar regresi
 * endpoint, parser, radius, dan pemilihan hasil dapat diuji deterministik.
 */
class MosqueFinderTest {
    private val jakartaLat = -6.2088
    private val jakartaLng = 106.8456

    @Test
    fun parser_overpass_menolak_html_dan_json_tanpa_elements() {
        // Halaman 502/at-capacity dari mirror bukan jawaban sah.
        assertNull(MosqueFinder.parseOverpassPayload("<html>502 Bad Gateway</html>", jakartaLat, jakartaLng))
        assertNull(
            MosqueFinder.parseOverpassPayload(
                """{"remark":"runtime error: database unavailable"}""",
                jakartaLat,
                jakartaLng,
            )
        )

        // JSON sah dengan elements kosong adalah “tidak ada masjid”, bukan error.
        val empty = MosqueFinder.parseOverpassPayload(
            """{"version":0.6,"elements":[]}""", jakartaLat, jakartaLng,
        )
        assertTrue(empty != null && empty.isEmpty())
    }

    @Test
    fun parser_overpass_menyaring_radius_dengan_toleransi_kecil() {
        // 0,0091° lintang ≈ 1.012 m (masih dalam toleransi around 50 m);
        // 0,0095° ≈ 1.056 m (di luar radius + toleransi).
        val json = """
            {
              "elements": [
                {"type":"node","lat":$jakartaLat,"lon":$jakartaLng,
                 "tags":{"amenity":"place_of_worship","religion":"muslim","name":"Masjid Dekat"}},
                {"type":"node","lat":${jakartaLat - 0.0091},"lon":$jakartaLng,
                 "tags":{"building":"mosque","name":"Masjid Batas"}},
                {"type":"node","lat":${jakartaLat - 0.0095},"lon":$jakartaLng,
                 "tags":{"building":"mosque","name":"Masjid Luar"}}
              ]
            }
        """.trimIndent()

        val mosques = MosqueFinder.parseOverpass(json, jakartaLat, jakartaLng)
        assertEquals(listOf("Masjid Dekat", "Masjid Batas"), mosques.map { it.name })
    }

    @Test
    fun parser_photon_menerima_masjid_dan_menolak_rumah_ibadah_lain() {
        val json = """
            {
              "type": "FeatureCollection",
              "features": [
                {
                  "properties": {"osm_key":"amenity","osm_value":"place_of_worship","name":"Masjid Al-Ikhlas"},
                  "geometry": {"type":"Point","coordinates":[106.8456,-6.2088]}
                },
                {
                  "properties": {"osm_key":"amenity","osm_value":"place_of_worship","name":"Musholla Al-Falah"},
                  "geometry": {"type":"Point","coordinates":[106.8460,-6.2090]}
                },
                {
                  "properties": {"osm_key":"building","osm_value":"mosque","name":"Bangunan Masjid"},
                  "geometry": {"type":"Point","coordinates":[106.8462,-6.2092]}
                },
                {
                  "properties": {"osm_key":"amenity","osm_value":"place_of_worship","name":"Gereja Santo Yusuf"},
                  "geometry": {"type":"Point","coordinates":[106.8464,-6.2094]}
                },
                {
                  "properties": {"osm_key":"building","osm_value":"yes","name":"Masjid Tanpa Tag"},
                  "geometry": {"type":"Point","coordinates":[106.8466,-6.2096]}
                }
              ]
            }
        """.trimIndent()

        val mosques = MosqueFinder.parsePhoton(json, jakartaLat, jakartaLng)
        assertEquals(
            listOf("Masjid Al-Ikhlas", "Musholla Al-Falah", "Bangunan Masjid"),
            mosques.map { it.name },
        )
        // Urut dari yang terdekat.
        assertTrue(mosques[0].distanceMeters <= mosques[1].distanceMeters)
        assertTrue(mosques[1].distanceMeters <= mosques[2].distanceMeters)
    }

    @Test
    fun parser_photon_memfilter_radius_satu_kilometer() {
        // Photon memakai radius ketat 1 km: 0,0089° ≈ 990 m diterima,
        // 0,0091° ≈ 1.012 m ditolak.
        val json = """
            {
              "features": [
                {
                  "properties": {"osm_key":"amenity","osm_value":"place_of_worship","name":"Masjid Dalam"},
                  "geometry": {"type":"Point","coordinates":[106.8456,${jakartaLat - 0.0089}]}
                },
                {
                  "properties": {"osm_key":"amenity","osm_value":"place_of_worship","name":"Masjid Luar"},
                  "geometry": {"type":"Point","coordinates":[106.8456,${jakartaLat - 0.0091}]}
                }
              ]
            }
        """.trimIndent()

        val mosques = MosqueFinder.parsePhoton(json, jakartaLat, jakartaLng)
        assertEquals(listOf("Masjid Dalam"), mosques.map { it.name })
    }

    @Test
    fun parser_photon_menolak_html_dan_wajib_ada_features() {
        assertNull(MosqueFinder.parsePhotonPayload("<html>502</html>", jakartaLat, jakartaLng))
        assertNull(MosqueFinder.parsePhotonPayload("""{"type":"FeatureCollection"}""", jakartaLat, jakartaLng))

        val empty = MosqueFinder.parsePhotonPayload("""{"features":[]}""", jakartaLat, jakartaLng)
        assertTrue(empty != null && empty.isEmpty())
    }

    @Test
    fun pemilihan_hasil_membedakan_ada_tidak_ada_dan_cache() {
        val far = Mosque("Masjid Jauh", jakartaLat - 0.008, jakartaLng, 0f)
        val near = Mosque("Masjid Dekat", jakartaLat - 0.001, jakartaLng, 0f)

        val found = MosqueFinder.resultFor(listOf(far, near), jakartaLat, jakartaLng)
        assertTrue(found is MosqueSearchResult.Found)
        found as MosqueSearchResult.Found
        assertEquals("Masjid Dekat", found.mosque.name)
        assertEquals(false, found.fromCache)
        assertEquals(false, found.staleCache)

        val cached = MosqueFinder.resultFor(
            listOf(near), jakartaLat, jakartaLng, fromCache = true, staleCache = true,
        ) as MosqueSearchResult.Found
        assertTrue(cached.fromCache)
        assertTrue(cached.staleCache)

        val none = MosqueFinder.resultFor(emptyList(), jakartaLat, jakartaLng)
        assertTrue(none is MosqueSearchResult.NoneNearby)
        assertEquals(MosqueFinder.SEARCH_RADIUS_METERS, (none as MosqueSearchResult.NoneNearby).radiusMeters)

        val noneCached = MosqueFinder.resultFor(
            emptyList(), jakartaLat, jakartaLng, fromCache = true,
        ) as MosqueSearchResult.NoneNearby
        assertTrue(noneCached.fromCache)
    }

    @Test
    fun cache_dipakai_fresh_atau_lama_hanya_bila_masih_dekat() {
        val oneDay = 24L * 60 * 60_000L
        val fortyDays = 40L * oneDay

        assertEquals(
            MosqueFinder.CacheReuse.FRESH,
            MosqueFinder.cacheReuse(ageMs = oneDay, centerDistanceMeters = 100f, mosqueCount = 3),
        )
        // Hasil kosong hanya boleh dipakai sangat dekat dengan titik cache.
        assertEquals(
            MosqueFinder.CacheReuse.FRESH,
            MosqueFinder.cacheReuse(ageMs = 0L, centerDistanceMeters = 150f, mosqueCount = 0),
        )
        assertEquals(
            MosqueFinder.CacheReuse.NONE,
            MosqueFinder.cacheReuse(ageMs = 0L, centerDistanceMeters = 151f, mosqueCount = 0),
        )
        // Terlalu jauh: cache tidak boleh dipakai walau masih baru.
        assertEquals(
            MosqueFinder.CacheReuse.NONE,
            MosqueFinder.cacheReuse(ageMs = oneDay, centerDistanceMeters = 501f, mosqueCount = 3),
        )
        // Kedaluwarsa tetapi masih ada masjid: boleh dipakai saat jaringan gagal.
        assertEquals(
            MosqueFinder.CacheReuse.STALE,
            MosqueFinder.cacheReuse(ageMs = fortyDays, centerDistanceMeters = 100f, mosqueCount = 1),
        )
        // Cache kosong kedaluwarsa tidak dapat dipercaya sebagai “tidak ada masjid”.
        assertEquals(
            MosqueFinder.CacheReuse.NONE,
            MosqueFinder.cacheReuse(ageMs = fortyDays, centerDistanceMeters = 100f, mosqueCount = 0),
        )
    }

    @Test
    fun endpoint_regional_dipilih_sesuai_perkiraan_benua() {
        assertEquals(
            "https://ovp.dresel.systems/api-as/interpreter",
            MosqueFinder.regionalEndpointFor(-6.2088, 106.8456), // Jakarta
        )
        assertEquals(
            "https://ovp.dresel.systems/api/interpreter",
            MosqueFinder.regionalEndpointFor(48.8566, 2.3522), // Paris
        )
        assertEquals(
            "https://ovp.dresel.systems/api-na/interpreter",
            MosqueFinder.regionalEndpointFor(40.7128, -74.0060), // New York
        )
        assertEquals(
            "https://ovp.dresel.systems/api-oc/interpreter",
            MosqueFinder.regionalEndpointFor(-33.8688, 151.2093), // Sydney
        )
        assertEquals(
            "https://ovp.dresel.systems/api-sa/interpreter",
            MosqueFinder.regionalEndpointFor(-23.5505, -46.6333), // São Paulo
        )
        assertEquals(
            "https://ovp.dresel.systems/api-af/interpreter",
            MosqueFinder.regionalEndpointFor(-1.2864, 36.8172), // Nairobi
        )
        // Jazirah Arab tidak dipetakan ke database Afrika; pakai mirror global.
        assertNull(MosqueFinder.regionalEndpointFor(24.7136, 46.6753)) // Riyadh
        assertEquals(
            "https://ovp.dresel.systems/api-as/interpreter",
            MosqueFinder.overpassEndpoints(-6.2088, 106.8456).first(),
        )
    }
}
