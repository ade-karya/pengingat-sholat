package id.attauhid.sholatku

import id.attauhid.sholatku.data.CircleRules
import id.attauhid.sholatku.data.ContextAction
import id.attauhid.sholatku.data.ContextualDalilRules
import id.attauhid.sholatku.data.DayPeriod
import id.attauhid.sholatku.data.FocusRules
import id.attauhid.sholatku.data.FollowUpRules
import id.attauhid.sholatku.data.DalilData
import id.attauhid.sholatku.data.AmalanInfo
import id.attauhid.sholatku.data.AmalanRules
import id.attauhid.sholatku.data.HijriDate
import id.attauhid.sholatku.data.LocationDetails
import id.attauhid.sholatku.data.MuhasabahRules
import id.attauhid.sholatku.data.NightIntention
import id.attauhid.sholatku.data.NiatRules
import id.attauhid.sholatku.data.PrayerTimes
import id.attauhid.sholatku.data.ProgressRules
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.SessionRules
import id.attauhid.sholatku.data.SurgaInfo
import id.attauhid.sholatku.data.TilawahSession
import id.attauhid.sholatku.data.XpRules
import id.attauhid.sholatku.data.countryFlag
import id.attauhid.sholatku.alarm.AdhanRules
import id.attauhid.sholatku.alarm.AlarmHealth
import id.attauhid.sholatku.alarm.KhusyukRules
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.location.MosqueFinder
import id.attauhid.sholatku.data.PrayerCalculator
import id.attauhid.sholatku.data.TasbihRules
import id.attauhid.sholatku.data.TasbihState
import id.attauhid.sholatku.data.VibrationLevel
import id.attauhid.sholatku.data.VibrationPatterns
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.Qibla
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

        val max = XpRules.levelFor(20_000)
        assertEquals(10, max.level)
        assertEquals(1f, max.progress, 0.0001f)
        assertEquals(0, max.xpForNext)
        assertEquals(10, XpRules.milestones.size)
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
        assertTrue(byGroup.getValue("Amalan Harian").any { it.title.contains("sedekah", ignoreCase = true) })
    }

    @Test
    fun haversine_jakarta_bandung_wajar() {
        val meters = MosqueFinder.haversineMeters(-6.2088, 106.8456, -6.9175, 107.6191)
        // Jakarta–Bandung kurang lebih 116 km (jarak garis lurus antarpusat kota).
        assertTrue(meters in 110_000f..125_000f)
    }

    @Test
    fun amalan_tersedia_mengikuti_waktu_shalat() {
        val times = PrayerTimes(
            fajr = 1_000L,
            sunrise = 2_000L,
            dhuhr = 3_000L,
            asr = 4_000L,
            maghrib = 5_000L,
            isha = 6_000L,
            imsak = 500L,
        )
        fun start(id: String) = AmalanInfo.startMillis(AmalanInfo.byId(id)!!, times, dayStart = 0L)

        assertEquals(1_000L, start("rawatib"))
        assertEquals(1_000L, start("dzikir_pagi"))
        assertEquals(2_000L + 20 * 60_000L, start("dhuha"))
        assertEquals(4_000L, start("dzikir_petang"))
        assertEquals(6_000L, start("witir"))
        assertEquals(6_000L, start("tahajjud"))
        assertEquals(0L, start("tilawah"))
        assertEquals(0L, start("puasa_sunnah"))
    }

    @Test
    fun amalan_ids_unik_dan_progres_gabungan_wajar() {
        assertEquals(AmalanInfo.all.size, AmalanInfo.all.map { it.id }.toSet().size)
        assertEquals(0.5f, AmalanRules.overallFraction(5, 5, 0, 5), 0.0001f)
        assertEquals(1f, AmalanRules.overallFraction(5, 5, 5, 5), 0.0001f)
        assertEquals(0f, AmalanRules.overallFraction(0, 0, 0, 0), 0.0001f)
    }

    @Test
    fun setiap_amalan_punya_janji_dan_sumber() {
        AmalanInfo.all.forEach { item ->
            assertTrue("${item.id}: janji kosong", item.promise.isNotBlank())
            assertTrue("${item.id}: sumber janji kosong", item.promiseSource.isNotBlank())
            assertTrue("${item.id}: sumber amalan kosong", item.source.isNotBlank())
            assertTrue("${item.id}: XP harus positif", item.xp > 0)
        }
    }

    @Test
    fun janji_akhirat_lengkap_dan_bersumber() {
        assertEquals(100, SurgaInfo.DEGREE_COUNT)
        assertTrue(SurgaInfo.DEGREE_PROMISE.isNotBlank())
        assertTrue(SurgaInfo.DEGREE_SOURCE.contains("Tirmidzi"))
        assertTrue(SurgaInfo.DEGREE_NOTE.contains("bukan", ignoreCase = true))
        assertTrue(SurgaInfo.XP_NOTE.contains("bukan pahala", ignoreCase = true))

        val principles = SurgaInfo.principles
        assertEquals(3, principles.size)
        assertEquals(principles.size, principles.map { it.id }.toSet().size)
        assertTrue(principles.any { it.id == "rahmat" && it.source.contains("5673") })
        assertTrue(principles.any { it.id == "derajat" && it.source.contains("Al-Ahqaf") })
        assertTrue(
            principles.any {
                it.id == "diterima" && it.value.contains("Ikhlas") && it.source.contains("Muslim")
            }
        )
        principles.forEach { principle ->
            assertTrue("${principle.id}: nilai kosong", principle.value.isNotBlank())
            assertTrue("${principle.id}: rincian kosong", principle.detail.isNotBlank())
            assertTrue("${principle.id}: sumber kosong", principle.source.isNotBlank())
        }

        assertEquals("Firdaus", SurgaInfo.firdaus.name)
        assertTrue(SurgaInfo.firdaus.promise.contains("tertinggi", ignoreCase = true))
        assertTrue(SurgaInfo.firdaus.source.contains("Tirmidzi"))

        val gardens = SurgaInfo.gardens
        assertEquals(gardens.size, gardens.map { it.id }.toSet().size)
        assertTrue(gardens.size >= 8)
        assertTrue(gardens.any { it.id == "adn" })
        assertTrue(gardens.any { it.id == "darul_qarar" })
        assertTrue(gardens.any { it.id == "maqam_amin" })

        val rewards = SurgaInfo.rewards
        assertEquals(rewards.size, rewards.map { it.id }.toSet().size)
        assertTrue(rewards.any { it.id == "ridha" })
        assertTrue(rewards.any { it.id == "tak_terbayangkan" })
        assertTrue(rewards.any { it.id == "penyambutan" })
        assertTrue(rewards.any { it.source.contains("Bukhari") && it.source.contains("Muslim") })

        (listOf(SurgaInfo.firdaus) + gardens).forEach { item ->
            assertTrue("${item.id}: janji kosong", item.promise.isNotBlank())
            assertTrue("${item.id}: sumber kosong", item.source.isNotBlank())
        }
        (listOf(SurgaInfo.seeingAllah) + rewards).forEach { item ->
            assertTrue("${item.id}: janji kosong", item.promise.isNotBlank())
            assertTrue("${item.id}: sumber kosong", item.source.isNotBlank())
        }
        assertTrue(SurgaInfo.seeingAllah.source.contains("Al-Qiyamah"))
        assertTrue(SurgaInfo.seeingAllah.source.contains("Muslim"))
    }

    @Test
    fun puasa_sunnah_tersembunyi_pada_hari_terlarang_dan_ramadhan() {
        assertTrue(AmalanRules.isVoluntaryFastingHidden(HijriDate(1447, 9, 5)))
        assertTrue(AmalanRules.isVoluntaryFastingHidden(HijriDate(1447, 10, 1)))
        assertTrue(AmalanRules.isVoluntaryFastingHidden(HijriDate(1447, 12, 10)))
        assertTrue(AmalanRules.isVoluntaryFastingHidden(HijriDate(1447, 12, 13)))
        assertTrue(AmalanRules.isVoluntaryFastingHidden(HijriDate(1447, 8, 30)))
        assertTrue(!AmalanRules.isVoluntaryFastingHidden(HijriDate(1447, 1, 15)))
        assertTrue(!AmalanRules.isVoluntaryFastingHidden(HijriDate(1447, 12, 9)))
    }

    @Test
    fun permata_dan_peti_harian() {
        // XP -> permata: manual 10 -> 2, masjid 25 -> 5, bonus harian 20 -> 4.
        assertEquals(2, ProgressRules.gemsForXp(10))
        assertEquals(5, ProgressRules.gemsForXp(25))
        assertEquals(4, ProgressRules.gemsForXp(20))
        assertEquals(0, ProgressRules.gemsForXp(0))
        assertEquals(0, ProgressRules.gemsForXp(-3))

        assertEquals(25, ProgressStore.CHEST_GEMS)
        assertEquals(10, ProgressStore.FREEZE_COST)
        assertTrue(ProgressRules.questsComplete(30, 5, true))
        assertTrue(!ProgressRules.questsComplete(29, 5, true))
        assertTrue(!ProgressRules.questsComplete(30, 4, true))
        assertTrue(!ProgressRules.questsComplete(30, 5, false))
        assertTrue(ProgressRules.canClaimChest(true, false))
        assertTrue(!ProgressRules.canClaimChest(false, false))
        assertTrue(!ProgressRules.canClaimChest(true, true))

        // Misi amalan harian deterministik dari kunci hari.
        val ids = listOf("dhuha", "tilawah", "sedekah")
        assertEquals(
            ProgressRules.dailyQuestAmalanId("2026-12-13", ids),
            ProgressRules.dailyQuestAmalanId("2026-12-13", ids),
        )
        assertTrue(ProgressRules.dailyQuestAmalanId("2026-12-13", ids) in ids)
        assertEquals(null, ProgressRules.dailyQuestAmalanId("2026-12-13", emptyList()))

        // Permata dan XP sama-sama hanya penanda aplikasi, bukan pahala.
        assertTrue(SurgaInfo.XP_NOTE.contains("permata", ignoreCase = true))
        assertTrue(SurgaInfo.XP_NOTE.contains("bukan pahala", ignoreCase = true))
    }

    @Test
    fun liga_beku_dan_kalender() {
        // Liga personal dari XP mingguan.
        assertEquals("Perunggu", ProgressRules.leagueFor(0).name)
        assertEquals("Perak", ProgressRules.leagueFor(100).name)
        assertEquals("Emas", ProgressRules.leagueFor(250).name)
        assertEquals("Platinum", ProgressRules.leagueFor(450).name)
        assertEquals("Berlian", ProgressRules.leagueFor(700).name)
        assertEquals("Obsidian", ProgressRules.leagueFor(1500).name)
        assertEquals(100, ProgressRules.leagueFor(0).xpToNext)
        assertEquals(null, ProgressRules.leagueFor(1500).nextName)

        // Pembekuan rangkaian: kemarin kosong, rangkaian hidup, permata cukup.
        assertTrue(ProgressRules.canFreeze(false, 3, 10))
        assertTrue(!ProgressRules.canFreeze(true, 3, 10))
        assertTrue(!ProgressRules.canFreeze(false, 0, 10))
        assertTrue(!ProgressRules.canFreeze(false, 3, 9))

        // Rangkaian terbaik dan sel kalender (1 Des 2026 = Selasa).
        assertEquals(3, ProgressRules.bestStreak(setOf("2026-12-10", "2026-12-11", "2026-12-12")))
        assertEquals(0, ProgressRules.bestStreak(emptySet()))
        val cells = ProgressRules.monthCells(2026, 12)
        assertEquals(0, cells.size % 7)
        assertTrue(cells.contains(java.time.LocalDate.of(2026, 12, 25)))
        assertTrue(cells.first() == null)

        // Lencana dari total catatan.
        val none = ProgressRules.achievements(0, 0, 0, 0)
        assertTrue(none.none { it.unlocked })
        val some = ProgressRules.achievements(35, 25, 1000, 7)
        assertTrue(some.filter { it.unlocked }.size >= 5)
    }

    @Test
    fun tindak_lanjut_adzan_maksimal_dua_tunda() {
        assertEquals(15, FollowUpRules.FOLLOW_UP_MINUTES)
        assertEquals(10, FollowUpRules.SNOOZE_MINUTES)
        assertTrue(FollowUpRules.canSnooze(0))
        assertTrue(FollowUpRules.canSnooze(1))
        assertTrue(!FollowUpRules.canSnooze(2))
        assertTrue(!FollowUpRules.canSnooze(5))
        assertTrue(FollowUpRules.shouldShowFollowUp(false))
        assertTrue(!FollowUpRules.shouldShowFollowUp(true))
    }

    @Test
    fun niat_malam_jadi_satu_kalimat() {
        assertEquals(
            "Subuh berjamaah di Masjid Al-Ikhlas, berangkat 04.35, bersama keluarga",
            NiatRules.summary(NightIntention("Masjid Al-Ikhlas", "04.35", "keluarga")),
        )
        assertEquals(
            "Subuh berjamaah di Rumah",
            NiatRules.summary(NightIntention(place = "di Rumah")),
        )
        assertEquals("Subuh berjamaah", NiatRules.summary(NightIntention()))
        assertTrue(NightIntention().isEmpty)
        assertTrue(!NightIntention(companion = "keluarga").isEmpty)
    }

    @Test
    fun sesi_amalan_target_dan_saran_sesudah_shalat() {
        assertEquals(33, SessionRules.targetFor("dzikir_pagi"))
        assertEquals(33, SessionRules.targetFor("dzikir_petang"))
        assertEquals(33, SessionRules.targetFor("shalawat"))
        assertEquals(TilawahSession.ayat.size, SessionRules.targetFor("tilawah"))
        assertEquals(null, SessionRules.targetFor("puasa_sunnah"))
        assertTrue(SessionRules.isComplete(33, 33))
        assertTrue(!SessionRules.isComplete(32, 33))

        // Setiap shalat fardhu punya amalan lanjutan yang valid.
        ProgressStore.WAJIB.forEach { kind ->
            val ids = SessionRules.suggestedAfterPrayer(kind)
            assertTrue("$kind: saran kosong", ids.isNotEmpty())
            ids.forEach { id -> assertTrue("$kind/$id tidak dikenal", AmalanInfo.byId(id) != null) }
        }
        assertEquals(listOf("witir"), SessionRules.suggestedAfterPrayer(PrayerKind.ISHA))

        // Versi 2 menit tersedia untuk setiap amalan.
        AmalanInfo.all.forEach { item ->
            assertTrue("${item.id}: versi 2 menit kosong", item.twoMinute.isNotBlank())
        }

        // Tilawah adalah satu surah utuh bernomor urut.
        assertEquals(listOf(1, 2, 3, 4), TilawahSession.ayat.map { it.number })
        TilawahSession.ayat.forEach { ayat ->
            assertTrue(ayat.arabic.isNotBlank() && ayat.latin.isNotBlank() && ayat.meaning.isNotBlank())
        }
    }

    @Test
    fun fokus_pekan_berlaku_satu_pekan() {
        // 13 Des 2026 = Minggu; Seninya 7 Des 2026.
        assertEquals("2026-12-07", FocusRules.weekKey(java.time.LocalDate.of(2026, 12, 13)))
        assertEquals("2026-12-07", FocusRules.weekKey(java.time.LocalDate.of(2026, 12, 7)))
        assertEquals(
            "dzikir_pagi",
            FocusRules.effectiveFocus("dzikir_pagi", "2026-12-07", java.time.LocalDate.of(2026, 12, 13)),
        )
        assertEquals(
            "",
            FocusRules.effectiveFocus("dzikir_pagi", "2026-11-30", java.time.LocalDate.of(2026, 12, 13)),
        )
        assertTrue(FocusRules.candidateIds.all { AmalanInfo.byId(it) != null })
    }

    @Test
    fun muhasabah_dan_comeback_tanpa_hukuman() {
        assertTrue(MuhasabahRules.shouldShow(isEvening = true, filledToday = false))
        assertTrue(!MuhasabahRules.shouldShow(isEvening = true, filledToday = true))
        assertTrue(!MuhasabahRules.shouldShow(isEvening = false, filledToday = false))

        // Aktif kemarin/hari ini: bukan keadaan comeback.
        assertTrue(!MuhasabahRules.comebackNeeded(setOf("2026-12-12"), "2026-12-13"))
        assertTrue(!MuhasabahRules.comebackNeeded(setOf("2026-12-13"), "2026-12-13"))
        // Terakhir aktif 4 hari lalu, tiga hari terakhir kosong: comeback.
        assertTrue(MuhasabahRules.comebackNeeded(setOf("2026-12-09"), "2026-12-13"))
        // Belum pernah aktif sama sekali: bukan comeback (pengguna baru).
        assertTrue(!MuhasabahRules.comebackNeeded(emptySet(), "2026-12-13"))
        assertTrue(MuhasabahRules.easyOptions.isNotEmpty() && MuhasabahRules.hindranceOptions.isNotEmpty())
    }

    @Test
    fun dalil_kontekstual_ada_untuk_tiap_periode() {
        assertEquals(DayPeriod.SEBELUM_SUBUH, ContextualDalilRules.periodForHour(3))
        assertEquals(DayPeriod.PAGI, ContextualDalilRules.periodForHour(6))
        assertEquals(DayPeriod.SIANG, ContextualDalilRules.periodForHour(13))
        assertEquals(DayPeriod.SORE, ContextualDalilRules.periodForHour(16))
        assertEquals(DayPeriod.MALAM, ContextualDalilRules.periodForHour(21))

        DayPeriod.entries.forEach { period ->
            assertTrue("$period: dalil tidak ditemukan", ContextualDalilRules.dalilFor(period) != null)
        }
        // Aksi sesi harus menunjuk amalan yang memang punya sesi.
        ContextualDalilRules.items.filter { it.action == ContextAction.START_SESSION }.forEach { item ->
            assertTrue(item.amalanId != null && SessionRules.isSessionAmalan(item.amalanId))
        }
    }

    @Test
    fun lingkaran_nama_pesan_dan_ringkasan() {
        assertEquals("A B C", CircleRules.sanitize("  A|B\nC  "))
        assertEquals(30, CircleRules.sanitize("x".repeat(50)).length)
        assertTrue(CircleRules.isValidNewMember("Ibu", listOf("Ayah")))
        assertTrue(!CircleRules.isValidNewMember("ayah", listOf("Ayah")))
        assertTrue(!CircleRules.isValidNewMember("   ", listOf("Ayah")))

        val message = CircleRules.reminderMessage("Ibu", "Maghrib")
        assertTrue(message.contains("Ibu") && message.contains("Maghrib"))

        val summary = CircleRules.weeklySummary(prayers = 17, activeDays = 5, streak = 3, reminded = 2)
        assertTrue(summary.contains("17 shalat"))
        assertTrue(summary.contains("aktif 5 hari"))
        assertTrue(summary.contains("rangkaian 3 hari"))
        assertTrue(summary.contains("2 kali"))
        // Tanpa rangkaian/pengingat: bagian itu tidak ditampilkan.
        val plain = CircleRules.weeklySummary(prayers = 0, activeDays = 0, streak = 0, reminded = 0)
        assertTrue(plain.contains("0 shalat"))
        assertTrue(!plain.contains("rangkaian"))

    @Test
    fun adzan_rekaman_hanya_untuk_shalat_wajib() {
        // Batasan fatwa Lajnah Daimah: rekaman hanya pengingat waktu wajib.
        assertTrue(AdhanRules.shouldPlayAdhan("WAJIB", "wajib_fajr_20700", adhanEnabled = true, soundEnabled = true))
        assertTrue(AdhanRules.shouldPlayAdhan(null, "wajib_maghrib_20700", adhanEnabled = true, soundEnabled = true))
        assertTrue(AdhanRules.shouldPlayAdhan("", "wajib_dhuhr_20700", adhanEnabled = true, soundEnabled = true))

        // Tidak untuk sunnah / pengingat awal, walau sakelar menyala.
        assertTrue(!AdhanRules.shouldPlayAdhan("SUNNAH", "sunnah_dhuha_20700", adhanEnabled = true, soundEnabled = true))
        assertTrue(!AdhanRules.shouldPlayAdhan("PRE_WAJIB", "pre_fajr_20700", adhanEnabled = true, soundEnabled = true))
        assertTrue(!AdhanRules.shouldPlayAdhan(null, "sunnah_witir_20700", adhanEnabled = true, soundEnabled = true))
        assertTrue(!AdhanRules.shouldPlayAdhan(null, "pre_isha_20700", adhanEnabled = true, soundEnabled = true))

        // Extra kind yang diketahui lebih dipercaya daripada awalan id.
        assertTrue(!AdhanRules.shouldPlayAdhan("SUNNAH", "wajib_fajr_20700", adhanEnabled = true, soundEnabled = true))

        // Opt-in & sakelar suara induk harus sama-sama aktif.
        assertTrue(!AdhanRules.shouldPlayAdhan("WAJIB", "wajib_fajr_20700", adhanEnabled = false, soundEnabled = true))
        assertTrue(!AdhanRules.shouldPlayAdhan("WAJIB", "wajib_fajr_20700", adhanEnabled = true, soundEnabled = false))
    }

    @Test
    fun khusyuk_jendela_dan_pembisuan() {
        val base = 1_700_000_000_000L
        val times = PrayerTimes(
            fajr = base, sunrise = base + 7_200_000L, dhuhr = base + 21_600_000L,
            asr = base + 32_400_000L, maghrib = base + 43_200_000L,
            isha = base + 50_400_000L, imsak = base - 600_000L,
        )
        val windows = KhusyukRules.windowsForDay(times, beforeMinutes = 10, afterMinutes = 15, isFriday = true)
        assertEquals(5, windows.size)
        assertEquals("Subuh", windows[0].label)
        assertEquals(base - 10 * 60_000L, windows[0].start)
        assertEquals(base + 15 * 60_000L, windows[0].end)
        // Jumat: Dzuhur berlabel Jumat.
        assertTrue(windows.any { it.label == "Jumat" && it.prayerAt == times.dhuhr })

        val inside = KhusyukRules.activeWindow(windows, base + 60_000L)
        assertEquals("Subuh", inside?.label)
        assertEquals(null, KhusyukRules.activeWindow(windows, base + 20 * 60_000L))

        // Sesi manual berakhir sesudah shalat wajib berikutnya.
        val manual = KhusyukRules.manualSession(
            listOf("Ashar" to base + 32_400_000L, "Maghrib" to base + 43_200_000L),
            now = base + 33_000_000L, afterMinutes = 10,
        )
        assertEquals("Maghrib", manual?.first)
        assertEquals(base + 43_200_000L + 10 * 60_000L, manual?.second)

        // Khusyuk tidak pernah membisukan wajib; hanya sunnah/persiapan saat aktif.
        assertTrue(!KhusyukRules.shouldSuppressReminder("WAJIB", "wajib_fajr_1", khusyukActive = true))
        assertTrue(KhusyukRules.shouldSuppressReminder("SUNNAH", "sunnah_dhuha_1", khusyukActive = true))
        assertTrue(KhusyukRules.shouldSuppressReminder("PRE_WAJIB", "pre_fajr_1", khusyukActive = true))
        assertTrue(!KhusyukRules.shouldSuppressReminder("SUNNAH", "sunnah_dhuha_1", khusyukActive = false))
        assertTrue(KhusyukRules.shouldSuppressReminder(null, "sunnah_witir_1", khusyukActive = true))
    }

    @Test
    fun keandalan_alarm_deteksi_masalah() {
        fun snapshot(
            notificationsEnabled: Boolean = true,
            notificationsGranted: Boolean = true,
            channelEnabled: Boolean = true,
            exactAllowed: Boolean = true,
            batteryUnrestricted: Boolean = true,
            zenFilter: Int = AlarmHealth.ZEN_ALL,
            fullScreenAllowed: Boolean = true,
            adhanEnabled: Boolean = false,
        ) = AlarmHealth.Snapshot(
            notificationsEnabled, notificationsGranted, channelEnabled, exactAllowed,
            batteryUnrestricted, zenFilter, fullScreenAllowed, adhanEnabled,
        )

        assertTrue(AlarmHealth.issues(snapshot()).isEmpty())
        assertEquals(0, AlarmHealth.criticalCount(snapshot()))

        // Masalah kritis yang menggagalkan pengingat.
        assertEquals(1, AlarmHealth.criticalCount(snapshot(notificationsEnabled = false)))
        assertEquals(1, AlarmHealth.criticalCount(snapshot(notificationsGranted = false)))
        assertEquals(1, AlarmHealth.criticalCount(snapshot(channelEnabled = false)))
        assertEquals(1, AlarmHealth.criticalCount(snapshot(exactAllowed = false)))

        // Baterai terbatas & DND total: peringatan, bukan kritis.
        val warned = AlarmHealth.issues(snapshot(batteryUnrestricted = false, zenFilter = AlarmHealth.ZEN_NONE))
        assertEquals(0, warned.count { it.severity == AlarmHealth.Severity.CRITICAL })
        assertEquals(2, warned.size)

        // Layar penuh hanya relevan bila rekaman adzan aktif, dan hanya WARNING.
        assertTrue(AlarmHealth.issues(snapshot(fullScreenAllowed = false, adhanEnabled = false)).isEmpty())
        val fs = snapshot(fullScreenAllowed = false, adhanEnabled = true)
        assertEquals(1, AlarmHealth.issues(fs).count { it.severity == AlarmHealth.Severity.WARNING })
        assertEquals(0, AlarmHealth.criticalCount(fs))
    }

    @Test
    fun posisi_matahari_untuk_kiblat() {
        val tz = java.util.TimeZone.getTimeZone("Asia/Jakarta")
        fun at(hour: Int): Long = java.util.Calendar.getInstance(tz).apply {
            set(2025, java.util.Calendar.MARCH, 1, hour, 0, 0); set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        // Jakarta (−6,21; 106,85): pagi matahari di timur, sore di barat.
        val morning = PrayerCalculator.sunPosition(at(9), -6.2088, 106.8456, tz)
        val afternoon = PrayerCalculator.sunPosition(at(15), -6.2088, 106.8456, tz)
        val night = PrayerCalculator.sunPosition(at(22), -6.2088, 106.8456, tz)
        assertTrue("azimut pagi ${morning.azimuthDegrees}", morning.azimuthDegrees in 60.0..130.0)
        assertTrue("azimut sore ${afternoon.azimuthDegrees}", afternoon.azimuthDegrees in 230.0..300.0)
        assertTrue(afternoon.azimuthDegrees > morning.azimuthDegrees)
        assertTrue("ketinggian pagi ${morning.altitudeDegrees}", morning.altitudeDegrees > 20.0)
        assertTrue("malam harus di bawah ufuk", night.altitudeDegrees < 0.0)

        // Relatif terhadap kiblat Jakarta (±295°): pagi kiblat jauh ke kanan
        // dari matahari; selisih dinormalisasi ke (−180, 180].
        val bearing = Qibla.bearingDegrees(-6.2088, 106.8456)
        assertTrue("bearing Jakarta $bearing", bearing in 290.0..300.0)
        assertEquals(170.0, Qibla.relativeToSunDegrees(10.0, 200.0), 0.0001) // −190 → +170
        assertEquals(-170.0, Qibla.relativeToSunDegrees(200.0, 10.0), 0.0001)
        assertEquals(0.0, Qibla.relativeToSunDegrees(180.0, 180.0), 0.0001)
        // Pukul 09.00 di Jakarta matahari hampir berlawanan arah kiblat (±180°).
        assertTrue(kotlin.math.abs(Qibla.relativeToSunDegrees(bearing, morning.azimuthDegrees)) > 150.0)
    }

    @Test
    fun pola_getar_dan_tasbih() {
        // Standar tidak berubah; Lembut hanya penuh untuk sunnah, wajib minimal Standar.
        assertTrue(VibrationPatterns.patternFor(VibrationLevel.STANDARD, isWajib = true)
            .contentEquals(longArrayOf(0, 250, 150, 250)))
        assertTrue(VibrationPatterns.patternFor(VibrationLevel.GENTLE, isWajib = false)
            .contentEquals(longArrayOf(0, 100, 250, 100)))
        assertTrue(VibrationPatterns.patternFor(VibrationLevel.GENTLE, isWajib = true)
            .contentEquals(longArrayOf(0, 250, 150, 250)))
        // Tegas selalu lebih panjang dari Standar.
        val strong = VibrationPatterns.patternFor(VibrationLevel.STRONG, isWajib = true)
        assertTrue(strong.sum() > VibrationPatterns.patternFor(VibrationLevel.STANDARD, true).sum())

        // Tasbih: ketuk menaikkan hitungan; mencapai target menyelesaikan putaran.
        val (s1, done1) = TasbihRules.tap(TasbihState(count = 0, rounds = 0), target = 33)
        assertEquals(1, s1.count); assertTrue(!done1)
        val (s2, done2) = TasbihRules.tap(TasbihState(count = 32, rounds = 1), target = 33)
        assertEquals(0, s2.count); assertEquals(2, s2.rounds); assertTrue(done2)
        // Target 0 diklem ke 1 (satu ketukan = selesai).
        val (s3, done3) = TasbihRules.tap(TasbihState(count = 0, rounds = 0), target = 0)
        assertTrue(done3); assertEquals(1, s3.rounds)
        // Kurangi tidak pernah negatif.
        assertEquals(0, TasbihRules.decrement(TasbihState(count = 0, rounds = 3)).count)
        assertEquals(4, TasbihRules.decrement(TasbihState(count = 5, rounds = 3)).count)
    }
}
