package id.attauhid.sholatku

import id.attauhid.sholatku.data.DalilData
import id.attauhid.sholatku.data.LocationDetails
import id.attauhid.sholatku.data.ProgressRules
import id.attauhid.sholatku.data.XpRules
import id.attauhid.sholatku.data.countryFlag
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.location.MosqueFinder
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.update.Version
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureRulesTest {

    @Test
    fun streak_minimal_satu_shalat_per_hari() {
        val active = setOf("2026-12-10", "2026-12-11", "2026-12-12")
        assertEquals(3, ProgressRules.streak(active, "2026-12-12"))
        // Hari ini belum ada catatan: rangkaian kemarin masih dihitung.
        assertEquals(2, ProgressRules.streak(active - "2026-12-12", "2026-12-12"))
        // Putus sehari penuh: mulai lagi dari nol hari ini.
        assertEquals(0, ProgressRules.streak(setOf("2026-12-10"), "2026-12-12"))
        assertEquals(1, ProgressRules.streak(setOf("2026-12-12"), "2026-12-12"))
    }

    @Test
    fun xp_level_ambang_dan_progres() {
        val start = XpRules.levelFor(0)
        assertEquals(1, start.level)
        assertEquals(0f, start.progress, 0.0001f)

        val almost = XpRules.levelFor(99)
        assertEquals(1, almost.level)
        assertEquals(99, almost.xpIntoLevel)
        assertEquals(100, almost.xpForNext)

        val lvl2 = XpRules.levelFor(100)
        assertEquals(2, lvl2.level)
        assertEquals(0, lvl2.xpIntoLevel)

        val max = XpRules.levelFor(9_999)
        assertEquals(7, max.level)
        assertEquals(1f, max.progress, 0.0001f)
        assertEquals(0, max.xpForNext)
    }

    @Test
    fun versi_perbandingan_numerik() {
        assertTrue(Version.isNewer("1.10.0", "1.9.9"))
        assertTrue(Version.isNewer("v1.3.0", "1.2.0"))
        assertTrue(!Version.isNewer("1.3.0", "1.3.0"))
        assertTrue(!Version.isNewer("1.2.9", "1.3.0"))
        assertEquals(0, Version.compare("1.3", "1.3.0"))
    }

    @Test
    fun detail_wilayah_baris_dan_bendera() {
        val details = LocationDetails(
            countryCode = "id",
            countryName = "Indonesia",
            province = "Jawa Barat",
            city = "Kota Bandung",
            district = "Kec. Coblong",
        )
        assertEquals(
            "Kec. Coblong, Kota Bandung, Jawa Barat, Indonesia",
            details.areaLine(includeDistrict = true),
        )
        assertEquals("Kota Bandung, Jawa Barat, Indonesia", details.areaLine(includeDistrict = false))
        assertEquals("ID · Indonesia", details.countryLabel())

        val flag = countryFlag("ID")
        assertEquals(2, flag.codePointCount(0, flag.length))
        assertEquals("", countryFlag("x1"))
        assertEquals("", countryFlag(""))
    }

    @Test
    fun rentang_deteksi_masjid_adzan_sampai_badiyah() {
        assertEquals(listOf(0, 10, 17), MosqueCheck.checkOffsetsMinutes(PrayerKind.FAJR, false))
        assertEquals(listOf(0, 10, 32), MosqueCheck.checkOffsetsMinutes(PrayerKind.DHUHR, false))
        assertEquals(listOf(0, 10, 27), MosqueCheck.checkOffsetsMinutes(PrayerKind.DHUHR, true))
        assertEquals(listOf(0, 10, 22), MosqueCheck.checkOffsetsMinutes(PrayerKind.ASR, false))
        assertEquals(listOf(0, 10, 17), MosqueCheck.checkOffsetsMinutes(PrayerKind.MAGHRIB, false))
        assertEquals(listOf(0, 10, 27), MosqueCheck.checkOffsetsMinutes(PrayerKind.ISHA, false))

        assertEquals(10, MosqueCheck.nextOffsetAfter(PrayerKind.DHUHR, false, 0))
        assertEquals(32, MosqueCheck.nextOffsetAfter(PrayerKind.DHUHR, false, 10))
        assertEquals(null, MosqueCheck.nextOffsetAfter(PrayerKind.DHUHR, false, 32))
    }

    @Test
    fun parser_overpass_menyaring_dan_mengurutkan() {
        val json = """
            {
              "elements": [
                {
                  "type": "way",
                  "center": {"lat": -6.2150, "lon": 106.8500},
                  "tags": {"amenity": "place_of_worship", "religion": "muslim", "name": "Masjid Jauh"}
                },
                {
                  "type": "node",
                  "lat": -6.2080, "lon": 106.8460,
                  "tags": {"amenity": "place_of_worship", "religion": "muslim", "name": "Masjid Agung"}
                },
                {
                  "type": "node",
                  "lat": -6.2090, "lon": 106.8470,
                  "tags": {"amenity": "place_of_worship", "religion": "christian", "name": "Gereja"}
                },
                {
                  "type": "way",
                  "center": {"lat": -6.3000, "lon": 106.9000},
                  "tags": {"building": "mosque", "name": "Masjid Di Luar Radius"}
                }
              ]
            }
        """.trimIndent()

        val mosques = MosqueFinder.parseOverpass(json, -6.2088, 106.8456)
        assertEquals(2, mosques.size)
        assertEquals("Masjid Agung", mosques[0].name)
        assertTrue(mosques[0].distanceMeters < 200f)
        assertEquals("Masjid Jauh", mosques[1].name)
        assertTrue(mosques[1].distanceMeters > mosques[0].distanceMeters)
    }

    @Test
    fun dalil_terkelompok_per_shalat_urut_harian() {
        val grouped = DalilData.grouped()
        // Urutan tampil mengikuti perjalanan sehari.
        assertEquals(DalilData.groupsInDayOrder, grouped.map { it.first })
        // Semua dalil terpetakan ke tepat satu kelompok, tanpa yang hilang.
        assertEquals(DalilData.all.size, grouped.sumOf { it.second.size })
        assertTrue(grouped.all { it.second.isNotEmpty() })
        val byGroup = grouped.toMap()
        assertTrue(byGroup.getValue("Subuh").any { it.title.contains("Al-Baqarah") })
        assertTrue(byGroup.getValue("Isya").any { it.title.contains("Yusuf") })
        assertTrue(byGroup.getValue("Dzuhur & Jumat").any { it.title.contains("Jumat") })
    }

    @Test
    fun haversine_jakarta_bandung_wajar() {
        val meters = MosqueFinder.haversineMeters(-6.2088, 106.8456, -6.9175, 107.6191)
        // Jakarta–Bandung kurang lebih 116 km (jarak garis lurus antarpusat kota).
        assertTrue(meters in 110_000f..125_000f)
    }
}
