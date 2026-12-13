package id.attauhid.sholatku

import id.attauhid.sholatku.data.EntrySource
import id.attauhid.sholatku.data.HashChain
import id.attauhid.sholatku.data.IntegrityLevel
import id.attauhid.sholatku.data.IntegrityRules
import id.attauhid.sholatku.location.LocationSample
import id.attauhid.sholatku.location.MosqueVerification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.spec.SecretKeySpec

class IntegrityRulesTest {

    @Test
    fun drift_jam_dinding_vs_mononik() {
        // Satu jam berlalu normal: jam dinding dan mononik sama-sama maju.
        assertEquals(0L, IntegrityRules.computeDriftMs(3_600_000L, 3_600_000L))
        // Jam dinding dimajukan 2 jam: drift +2 jam.
        assertEquals(
            7_200_000L,
            IntegrityRules.computeDriftMs(3_600_000L + 7_200_000L, 3_600_000L),
        )
        // Jam dinding dimundurkan 30 menit.
        assertEquals(
            -1_800_000L,
            IntegrityRules.computeDriftMs(3_600_000L - 1_800_000L, 3_600_000L),
        )
        // Toleransi 5 menit: koreksi NTP kecil masih dipercaya, lompatan jam ditandai.
        assertTrue(IntegrityRules.isClockTrusted(4 * 60_000L))
        assertTrue(IntegrityRules.isClockTrusted(-5 * 60_000L))
        assertFalse(IntegrityRules.isClockTrusted(6 * 60_000L))
        assertFalse(IntegrityRules.isClockTrusted(-3_600_000L))
    }

    @Test
    fun level_evidence_berdasarkan_sumber_sampel_dan_drift() {
        // Masjid terverifikasi hanya dengan ≥2 sampel.
        assertEquals(
            IntegrityLevel.VERIFIED_MOSQUE,
            IntegrityRules.levelFor(EntrySource.MOSQUE_GPS, 0L, false, 2),
        )
        assertEquals(
            IntegrityLevel.RECORDED,
            IntegrityRules.levelFor(EntrySource.MOSQUE_GPS, 0L, false, 1),
        )
        // Manual wajar → RECORDED; drift besar → CLOCK_SUSPECT.
        assertEquals(
            IntegrityLevel.RECORDED,
            IntegrityRules.levelFor(EntrySource.MANUAL, 60_000L, false, 0),
        )
        assertEquals(
            IntegrityLevel.CLOCK_SUSPECT,
            IntegrityRules.levelFor(EntrySource.MANUAL, 3_600_000L, false, 0),
        )
        // Qadha didahulukan atas drift biasa, tetapi verifikasi masjid tetap tertinggi.
        assertEquals(
            IntegrityLevel.QADHA,
            IntegrityRules.levelFor(EntrySource.MANUAL, 0L, true, 0),
        )
        assertEquals(
            IntegrityLevel.LEGACY,
            IntegrityRules.levelFor(EntrySource.LEGACY, 3_600_000L, true, 0),
        )
    }

    @Test
    fun jendela_backfill_hanya_hari_ini_dan_kemarin() {
        assertTrue(IntegrityRules.isWithinBackfillWindow("2026-12-13", "2026-12-13"))
        assertTrue(IntegrityRules.isWithinBackfillWindow("2026-12-12", "2026-12-13"))
        // Dua hari lalu / masa depan / tanggal rusak ditolak.
        assertFalse(IntegrityRules.isWithinBackfillWindow("2026-12-11", "2026-12-13"))
        assertFalse(IntegrityRules.isWithinBackfillWindow("2026-12-14", "2026-12-13"))
        assertFalse(IntegrityRules.isWithinBackfillWindow("bukan-tanggal", "2026-12-13"))
        assertFalse(IntegrityRules.isWithinBackfillWindow("2026-12-13", "bukan-tanggal"))
        // Lintasan bulan: 31 Des dicatat 1 Jan = qadha yang sah.
        assertTrue(IntegrityRules.isWithinBackfillWindow("2026-12-31", "2027-01-01"))
        assertTrue(IntegrityRules.isQadha("2026-12-31", "2027-01-01"))
        assertFalse(IntegrityRules.isQadha("2026-12-13", "2026-12-13"))
    }

    @Test
    fun evidence_encode_decode_roundtrip() {
        val evidence = IntegrityRules.mosqueEvidence(
            recordedAtMs = 1_800_000_000_000L,
            elapsedAtMs = 123_456L,
            clockDriftMs = 2_000L,
            recordedDayKey = "2026-12-13",
            mosqueName = "Masjid Agung Al-Azhar | Jakarta",
            accuracyM = 42.5f,
            isMock = false,
            verifiedSamples = 2,
        )
        assertEquals(IntegrityLevel.VERIFIED_MOSQUE, evidence.level)
        val decoded = id.attauhid.sholatku.data.EntryEvidence.decode(evidence.encode())
        assertEquals(evidence, decoded)

        val manual = IntegrityRules.manualEvidence(
            recordedAtMs = 1_800_000_000_000L,
            elapsedAtMs = 99L,
            clockDriftMs = 3_600_000L,
            recordedDayKey = "2026-12-13",
        )
        assertEquals(IntegrityLevel.CLOCK_SUSPECT, manual.level)
        assertEquals(manual, id.attauhid.sholatku.data.EntryEvidence.decode(manual.encode()))

        assertNull(id.attauhid.sholatku.data.EntryEvidence.decode(null))
        assertNull(id.attauhid.sholatku.data.EntryEvidence.decode("sampah"))
        assertNull(id.attauhid.sholatku.data.EntryEvidence.decode("1|MANUAL|bukan-angka"))
    }

    private fun sample(
        at: Long,
        name: String = "Masjid Agung",
        distance: Float = 120f,
        accuracy: Float = 50f,
        mock: Boolean = false,
    ) = LocationSample(
        fixTimeMs = at,
        mosqueName = name,
        distanceMeters = distance,
        accuracyMeters = accuracy,
        isMock = mock,
    )

    @Test
    fun sampel_masjid_memerlukan_dua_fix_berbeda_waktu() {
        // Satu sampel saja belum terverifikasi.
        assertNull(MosqueVerification.verifiedMosque(listOf(sample(1_000L))))
        // Dua fix berbeda waktu pada masjid sama → terverifikasi.
        assertEquals(
            "Masjid Agung",
            MosqueVerification.verifiedMosque(listOf(sample(1_000L), sample(61_000L))),
        )
        // Fix dengan timestamp sama dihitung sekali.
        assertNull(
            MosqueVerification.verifiedMosque(listOf(sample(1_000L), sample(1_000L)))
        )
        assertEquals(1, MosqueVerification.countFor(listOf(sample(1_000L), sample(1_000L)), "Masjid Agung"))
        // Dua masjid berbeda tidak saling menguatkan.
        assertNull(
            MosqueVerification.verifiedMosque(
                listOf(sample(1_000L), sample(61_000L, name = "Masjid Lain")),
            )
        )
        // Nama dinormalisasi (spasi/huruf besar).
        assertEquals(
            "Masjid Agung",
            MosqueVerification.verifiedMosque(
                listOf(sample(1_000L), sample(61_000L, name = "  masjid agung ")),
            )
        )
    }

    @Test
    fun sampel_mock_atau_akurasi_buruk_ditolak() {
        assertFalse(MosqueVerification.isUsable(sample(1L, mock = true)))
        assertFalse(MosqueVerification.isUsable(sample(1L, accuracy = 150f)))
        assertFalse(MosqueVerification.isUsable(sample(1L, accuracy = Float.NaN)))
        assertFalse(MosqueVerification.isUsable(sample(1L, accuracy = 0f)))
        assertFalse(MosqueVerification.isUsable(sample(1L, distance = 300f)))
        assertTrue(MosqueVerification.isUsable(sample(1L, accuracy = 100f, distance = 250f)))
        // Mock tidak bisa menguatkan verifier walau muncul dua kali.
        assertNull(
            MosqueVerification.verifiedMosque(
                listOf(sample(1_000L, mock = true), sample(61_000L, mock = true)),
            )
        )
        assertEquals(250f, MosqueVerification.RADIUS_METERS, 0.001f)
        assertEquals(
            id.attauhid.sholatku.location.MosqueFinder.AT_MOSQUE_RADIUS_METERS,
            MosqueVerification.RADIUS_METERS,
            0.001f,
        )
    }

    @Test
    fun rantai_journal_mendeteksi_tamper() {
        val key = SecretKeySpec(ByteArray(32) { 7 }, "HmacSHA256")
        fun build(payloads: List<String>): List<String> {
            var prev = HashChain.GENESIS
            return payloads.map { payload ->
                val hash = HashChain.entryHash(key, prev, payload)
                prev = hash
                "$payload|$hash"
            }
        }
        val payloads = listOf(
            "1|MARK_DONE|2026-12-13|FAJR|RECORDED|1000|100|${HashChain.GENESIS}",
            "2|MARK_DONE|2026-12-13|DHUHR|RECORDED|2000|200|prev",
            "3|UNDO_DONE|2026-12-13|DHUHR|RECORDED|3000|300|prev",
        )
        val lines = build(payloads)
        assertTrue(HashChain.verify(key, lines))
        assertTrue(HashChain.verify(key, emptyList()))

        // Ubah isi satu baris.
        val tampered = lines.toMutableList().also {
            it[1] = it[1].replace("DHUHR", "ISHA")
        }
        assertFalse(HashChain.verify(key, tampered))
        // Hapus baris tengah.
        assertFalse(HashChain.verify(key, listOf(lines[0], lines[2])))
        // Tukar urutan.
        assertFalse(HashChain.verify(key, listOf(lines[1], lines[0], lines[2])))
        // Kunci lain tidak memverifikasi.
        val otherKey = SecretKeySpec(ByteArray(32) { 9 }, "HmacSHA256")
        assertFalse(HashChain.verify(otherKey, lines))
        // Baris tanpa hash ditolak.
        assertFalse(HashChain.verify(key, listOf("tanpa-hash")))
    }
}
