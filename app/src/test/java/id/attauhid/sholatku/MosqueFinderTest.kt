package id.attauhid.sholatku

import id.attauhid.sholatku.location.Mosque
import id.attauhid.sholatku.location.MosqueFinder
import id.attauhid.sholatku.location.MosqueSearchResult
import id.attauhid.sholatku.location.MosqueUnavailableReason
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * Aturan murni pencarian masjid (tanpa Android/jaringan) agar regresi
 * parser Google Places, body permintaan, radius, kuota, dan pemilihan hasil
 * dapat diuji deterministik.
 */
class MosqueFinderTest {
    private val jakartaLat = -6.2088
    private val jakartaLng = 106.8456

    @Test
    fun parser_places_menolak_html_dan_error_tapi_kosong_sah() {
        assertNull(MosqueFinder.parsePlacesPayload("<html>502 Bad Gateway</html>", jakartaLat, jakartaLng))
        assertNull(
            MosqueFinder.parsePlacesPayload(
                """{"error":{"code":403,"status":"PERMISSION_DENIED","message":"API key not valid"}}""",
                jakartaLat,
                jakartaLng,
            ),
        )
        assertNull(MosqueFinder.parsePlacesPayload("""{"places":"bukan array"}""", jakartaLat, jakartaLng))

        // Jawaban sah tanpa masjid: Google mengembalikan {} atau {"places":[]}.
        val empty = MosqueFinder.parsePlacesPayload("""{"places":[]}""", jakartaLat, jakartaLng)
        assertTrue(empty != null && empty.isEmpty())
        val noPlacesField = MosqueFinder.parsePlacesPayload("{}", jakartaLat, jakartaLng)
        assertTrue(noPlacesField != null && noPlacesField.isEmpty())
        assertTrue(MosqueFinder.parsePlaces("bukan json", jakartaLat, jakartaLng).isEmpty())
    }

    @Test
    fun parser_places_menyaring_radius_tipe_dan_memberi_nama_cadangan() {
        // 0,0091° lintang ≈ 1.012 m (masih dalam toleransi radius 50 m);
        // 0,0095° ≈ 1.056 m (di luar radius + toleransi).
        val json = """
            {
              "places": [
                {
                  "displayName": {"text": "Masjid Dekat", "languageCode": "id"},
                  "location": {"latitude": $jakartaLat, "longitude": $jakartaLng},
                  "types": ["mosque", "place_of_worship"]
                },
                {
                  "displayName": {"text": "Masjid Batas"},
                  "location": {"latitude": ${jakartaLat - 0.0091}, "longitude": $jakartaLng},
                  "types": ["mosque"]
                },
                {
                  "displayName": {"text": "Masjid Luar"},
                  "location": {"latitude": ${jakartaLat - 0.0095}, "longitude": $jakartaLng},
                  "types": ["mosque"]
                },
                {
                  "displayName": {"text": "Gereja Dekat"},
                  "location": {"latitude": $jakartaLat, "longitude": $jakartaLng},
                  "types": ["church"]
                },
                {
                  "displayName": {"text": "   "},
                  "location": {"latitude": ${jakartaLat - 0.0005}, "longitude": $jakartaLng},
                  "types": ["mosque"]
                },
                {
                  "displayName": {"text": "Tanpa Lokasi"},
                  "types": ["mosque"]
                }
              ]
            }
        """.trimIndent()

        val mosques = MosqueFinder.parsePlaces(json, jakartaLat, jakartaLng)
        assertEquals(
            listOf("Masjid Dekat", "Masjid", "Masjid Batas"),
            mosques.map { it.name },
        )
        assertTrue(mosques[0].distanceMeters <= mosques[1].distanceMeters)
        assertTrue(mosques[1].distanceMeters <= mosques[2].distanceMeters)
    }

    @Test
    fun body_nearby_search_memakai_tipe_masjid_dan_radius_satu_kilometer() {
        val root = JSONObject(MosqueFinder.nearbySearchRequestBody(jakartaLat, jakartaLng))
        val types = root.getJSONArray("includedTypes")
        assertEquals(1, types.length())
        assertEquals("mosque", types.getString(0))
        assertEquals(20, root.getInt("maxResultCount"))
        assertEquals("DISTANCE", root.getString("rankPreference"))
        assertEquals("id", root.getString("languageCode"))
        val circle = root.getJSONObject("locationRestriction").getJSONObject("circle")
        assertEquals(1000.0, circle.getDouble("radius"), 0.001)
        val center = circle.getJSONObject("center")
        assertEquals(jakartaLat, center.getDouble("latitude"), 0.000001)
        assertEquals(jakartaLng, center.getDouble("longitude"), 0.000001)
    }

    @Test
    fun field_mask_tetap_sku_pro_tanpa_field_enterprise() {
        val mask = MosqueFinder.PLACE_FIELD_MASK
        assertTrue(mask.contains("places.displayName"))
        assertTrue(mask.contains("places.location"))
        assertTrue(mask.contains("places.types"))
        listOf(
            "nationalPhoneNumber", "internationalPhoneNumber", "websiteUri",
            "rating", "userRatingCount", "regularOpeningHours", "reviews",
        ).forEach { field ->
            assertFalse("Field $field menaikkan SKU ke Enterprise", mask.contains(field))
        }
    }

    @Test
    fun kuota_bulanan_lokal_dihitung_dan_direset_ganti_bulan() {
        val budget = MosqueFinder.GOOGLE_MONTHLY_CALL_BUDGET
        assertTrue(budget in 1..5000)

        val dec = Instant.parse("2026-12-17T12:00:00Z").toEpochMilli()
        val jan = Instant.parse("2027-01-02T00:00:01Z").toEpochMilli()
        assertEquals("2026-12", MosqueFinder.quotaMonthKey(dec))
        assertEquals("2027-01", MosqueFinder.quotaMonthKey(jan))

        assertTrue(MosqueFinder.canSpendMonthlyBudget("2026-12", null, 0))
        assertTrue(MosqueFinder.canSpendMonthlyBudget("2026-12", "2026-12", budget - 1))
        assertFalse(MosqueFinder.canSpendMonthlyBudget("2026-12", "2026-12", budget))
        assertTrue(MosqueFinder.canSpendMonthlyBudget("2027-01", "2026-12", budget))

        assertEquals(6, MosqueFinder.nextMonthlyUsage("2026-12", "2026-12", 5))
        assertEquals(1, MosqueFinder.nextMonthlyUsage("2027-01", "2026-12", budget))
    }

    @Test
    fun alasan_unavailable_dari_kode_http() {
        assertEquals(
            MosqueUnavailableReason.NOT_CONFIGURED,
            MosqueFinder.unavailableReasonForHttpCode(403),
        )
        assertEquals(
            MosqueUnavailableReason.NOT_CONFIGURED,
            MosqueFinder.unavailableReasonForHttpCode(401),
        )
        assertEquals(
            MosqueUnavailableReason.QUOTA_EXCEEDED,
            MosqueFinder.unavailableReasonForHttpCode(429),
        )
        assertEquals(
            MosqueUnavailableReason.NETWORK,
            MosqueFinder.unavailableReasonForHttpCode(500),
        )
        assertEquals(
            MosqueUnavailableReason.NETWORK,
            MosqueFinder.unavailableReasonForHttpCode(400),
        )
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
}
