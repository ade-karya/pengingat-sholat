package id.attauhid.sholatku

import id.attauhid.sholatku.data.EntryEvidence
import id.attauhid.sholatku.data.IntegrityLevel
import id.attauhid.sholatku.data.IntegrityRules
import id.attauhid.sholatku.data.ReceiptChain
import id.attauhid.sholatku.data.ReceiptFields
import id.attauhid.sholatku.data.SignedReport
import id.attauhid.sholatku.data.SignedReportCodec
import id.attauhid.sholatku.data.WitnessAttestation
import id.attauhid.sholatku.data.WitnessRules
import id.attauhid.sholatku.ui.QrCodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec

class SignedReportTest {

    private fun ecKeyPair() = KeyPairGenerator.getInstance("EC").apply {
        initialize(ECGenParameterSpec("secp256r1"))
    }.generateKeyPair()

    private fun draft() = SignedReport(
        generatedAtMs = 1_800_000_000_000L,
        startDayKey = "2026-12-07",
        endDayKey = "2026-12-13",
        totalPrayers = 20,
        verifiedMosque = 6,
        recorded = 10,
        witnessed = 2,
        qadha = 1,
        clockSuspect = 1,
        legacy = 0,
        amalanCount = 14,
        xpInPeriod = 260,
        streakNow = 5,
        bestStreak = 12,
        journalSize = 42,
        journalHead = "a".repeat(64),
        journalVerified = true,
        signatureB64 = "",
        publicKeyB64 = "",
    )

    @Test
    fun laporan_ditandatangani_dan_terverifikasi() {
        val signed = SignedReportCodec.sign(draft(), ecKeyPair())
        assertTrue(signed.signatureB64.isNotBlank())
        assertTrue(SignedReportCodec.verify(signed))

        // Ubah satu angka sesudah ditandatangani → tanda tangan tidak sah.
        val tampered = signed.copy(totalPrayers = 35)
        assertFalse(SignedReportCodec.verify(tampered))
        val tamperedHead = signed.copy(journalHead = HashChainGenesis())
        assertFalse(SignedReportCodec.verify(tamperedHead))
        // Kunci lain tidak memverifikasi laporan ini.
        val otherSigned = SignedReportCodec.sign(draft(), ecKeyPair())
        assertFalse(SignedReportCodec.verify(otherSigned.copy(signatureB64 = signed.signatureB64)))
    }

    private fun HashChainGenesis() = "0".repeat(64)

    @Test
    fun laporan_encode_decode_roundtrip() {
        val signed = SignedReportCodec.sign(draft(), ecKeyPair())
        val encoded = SignedReportCodec.encode(signed)
        assertTrue(encoded.contains(SignedReportCodec.BEGIN_MARKER))
        assertEquals(signed, SignedReportCodec.decode(encoded))
        // Teks di sekeliling blok (mis. diteruskan lewat chat) tetap terbaca.
        assertEquals(signed, SignedReportCodec.decode("halo\n$encoded\nterima kasih"))
        assertNull(SignedReportCodec.decode("bukan laporan"))
        assertNull(SignedReportCodec.decode(null))
        assertNull(SignedReportCodec.decode(""))
    }

    @Test
    fun hitung_per_level_dalam_rentang() {
        val entries = listOf(
            "2026-12-06" to IntegrityLevel.RECORDED, // sebelum rentang
            "2026-12-07" to IntegrityLevel.RECORDED,
            "2026-12-09" to IntegrityLevel.VERIFIED_MOSQUE,
            "2026-12-13" to IntegrityLevel.WITNESSED,
            "2026-12-13" to IntegrityLevel.QADHA,
            "2026-12-14" to IntegrityLevel.RECORDED, // sesudah rentang
            "tanggal-rusak" to IntegrityLevel.RECORDED,
        )
        val counts = IntegrityRules.countByLevel(entries, "2026-12-07", "2026-12-13")
        assertEquals(1, counts[IntegrityLevel.RECORDED])
        assertEquals(1, counts[IntegrityLevel.VERIFIED_MOSQUE])
        assertEquals(1, counts[IntegrityLevel.WITNESSED])
        assertEquals(1, counts[IntegrityLevel.QADHA])
        assertEquals(4, counts.values.sum())
        assertTrue(IntegrityRules.countByLevel(entries, "rusak", "2026-12-13").isEmpty())
    }

    @Test
    fun kode_masjid_deterministik_per_jendela() {
        val pub = java.util.Base64.getEncoder().encodeToString(ecKeyPair().public.encoded)
        val t0 = 1_800_000_000_000L
        val w0 = WitnessRules.windowStartSec(t0)
        assertEquals(0L, w0 % 60)
        val code = WitnessRules.codeFor(pub, "Masjid Agung", "FAJR", "2026-12-13", w0)
        assertEquals(6, code.length)
        assertTrue(code.all { it.isDigit() })
        // Deterministik, nama masjid dinormalisasi.
        assertEquals(code, WitnessRules.codeFor(pub, "  masjid agung ", "fajr", "2026-12-13", w0))
        // Berubah pada jendela/masjid/shalat/kunci yang berbeda.
        assertNotEquals(code, WitnessRules.codeFor(pub, "Masjid Agung", "FAJR", "2026-12-13", w0 + 60))
        assertNotEquals(code, WitnessRules.codeFor(pub, "Masjid Lain", "FAJR", "2026-12-13", w0))
        assertNotEquals(code, WitnessRules.codeFor(pub, "Masjid Agung", "DHUHR", "2026-12-13", w0))
    }

    private fun attestation(
        keyPair: java.security.KeyPair = ecKeyPair(),
        mosque: String = "Masjid Agung",
        mintedAt: Long = 1_800_000_000_000L,
    ): WitnessAttestation {
        val window = WitnessRules.windowStartSec(mintedAt)
        val pubB64 = java.util.Base64.getEncoder().encodeToString(keyPair.public.encoded)
        val code = WitnessRules.codeFor(pubB64, mosque, "FAJR", "2026-12-13", window)
        // Kode penyaji diturunkan dari kunci penyaji; di tes ini kode diisi manual
        // lalu atestasi ditandatangani kunci saksi terpisah di bawah.
        return WitnessRules.createAttestation(
            code = code,
            windowSec = window,
            mosqueName = mosque,
            kind = "FAJR",
            dayKey = "2026-12-13",
            witnessName = "Ahmad",
            keyPair = keyPair,
            mintedAtMs = mintedAt,
        )
    }

    @Test
    fun atestasi_saksi_terverifikasi_dan_tahan_tamper() {
        val witnessKeys = ecKeyPair()
        val mintedAt = 1_800_000_000_000L
        val att = attestation(witnessKeys, mintedAt = mintedAt)
        assertTrue(WitnessRules.verify(att))
        assertFalse(WitnessRules.verify(att.copy(mosqueName = "Masjid Lain")))
        assertFalse(WitnessRules.verify(att.copy(code = "000000")))
        assertFalse(WitnessRules.verify(att.copy(witnessThumbprint = "0".repeat(16))))
        assertFalse(WitnessRules.verify(att.copy(signatureB64 = att.signatureB64.drop(4) + "AAAA")))

        // Encode/decode menjaga isi persis.
        assertEquals(att, WitnessRules.decode(WitnessRules.encode(att)))
        assertNull(WitnessRules.decode("bukan atestasi"))
        // Nama masjid dikosongkan → atestasi tidak lengkap, ditolak.
        assertNull(WitnessRules.decode(WitnessRules.encode(att).replace("Masjid Agung", "")))

        // Kesegaran: ≤60 menit diterima, 2 jam ditolak; jendela jauh dari terbit ditolak.
        assertTrue(WitnessRules.isFresh(att, mintedAt + 59 * 60_000L))
        assertFalse(WitnessRules.isFresh(att, mintedAt + 61 * 60_000L))
        assertFalse(WitnessRules.isFresh(att.copy(windowSec = att.windowSec + 3600), mintedAt))
        assertTrue(WitnessRules.isFresh(att.copy(windowSec = att.windowSec + 600), mintedAt))
    }

    @Test
    fun payload_qr_roundtrip_dan_ditolak_bila_rusak() {
        val payload = WitnessRules.qrPayload(
            code = "481516",
            windowSec = 1_800_000_000L,
            mosqueName = "Masjid Agung | Al-Azhar",
            kind = "fajr",
            dayKey = "2026-12-13",
        )
        val parsed = WitnessRules.parseQrPayload(payload)
        assertTrue(parsed != null)
        assertEquals("481516", parsed!!.code)
        assertEquals(1_800_000_000L, parsed.windowSec)
        assertEquals("Masjid Agung | Al-Azhar", parsed.mosqueName)
        assertEquals("FAJR", parsed.kind)
        assertEquals("2026-12-13", parsed.dayKey)

        assertNull(WitnessRules.parseQrPayload(null))
        assertNull(WitnessRules.parseQrPayload(""))
        assertNull(WitnessRules.parseQrPayload("halo dunia"))
        assertNull(WitnessRules.parseQrPayload(payload.replace("SHOLATKU1", "LAIN1")))
        assertNull(WitnessRules.parseQrPayload(payload.replace("481516", "123")))
        assertNull(WitnessRules.parseQrPayload(payload.replace("2026-12-13", "13-12-2026")))
        assertNull(WitnessRules.parseQrPayload(payload.replace("|FAJR|", "|FAJR1|")))
    }

    @Test
    fun zxing_menghasilkan_matriks_qr() {
        val payload = WitnessRules.qrPayload(
            code = "481516",
            windowSec = 1_800_000_000L,
            mosqueName = "Masjid Agung",
            kind = "FAJR",
            dayKey = "2026-12-13",
        )
        val matrix = QrCodes.matrix(payload, 200)
        assertEquals(200, matrix.width)
        assertEquals(200, matrix.height)
        var dark = 0
        for (x in 0 until matrix.width) {
            for (y in 0 until matrix.height) {
                if (matrix[x, y]) dark++
            }
        }
        assertTrue("QR harus punya modul gelap", dark > 200)
    }

    @Test
    fun canonical_laporan_terkunci() {
        // Urutan & pemisah format laporan terkunci (dipakai semua verifikator).
        val expected = "v1|1800000000000|2026-12-07|2026-12-13|20|6|10|2|1|1|0|14|260|5|12|42|" +
            "a".repeat(64) + "|1"
        assertEquals(expected, SignedReportCodec.canonical(draft()))
    }

    @Test
    fun rantai_tanda_terima_firestore_utuh_dan_tahan_tamper() {
        fun fields(seq: Long, prev: String) = ReceiptFields(
            seq = seq,
            receivedAtMs = 1_800_000_000_000L + seq * 1_000L,
            thumbprint = "abcd1234ef567890",
            journalHead = "a".repeat(64),
            startDayKey = "2026-12-07",
            endDayKey = "2026-12-13",
            reportSha256 = "b".repeat(64),
            prevHash = prev,
        )
        val f1 = fields(1, ReceiptChain.GENESIS)
        val h1 = ReceiptChain.chainHash(f1)
        val f2 = fields(2, h1)
        val h2 = ReceiptChain.chainHash(f2)
        val f3 = fields(3, h2)
        val h3 = ReceiptChain.chainHash(f3)
        val good = listOf(f1 to h1, f2 to h2, f3 to h3)
        assertNull(ReceiptChain.firstBadSeq(good))
        assertNull(ReceiptChain.firstBadSeq(emptyList()))

        // Core terkunci: urutan field persis seperti aturan Firestore & dokumen ini.
        assertEquals(
            "1|1800000001000|abcd1234ef567890|${"a".repeat(64)}|2026-12-07|2026-12-13|" +
                "${"b".repeat(64)}|${ReceiptChain.GENESIS}",
            ReceiptChain.core(f1),
        )
        assertEquals(64, h1.length)

        // Isi diubah sesudah hash dibuat → rusak pada seq itu.
        val tampered = listOf(f1 to h1, f2.copy(journalHead = "e".repeat(64)) to h2, f3 to h3)
        assertEquals(2L, ReceiptChain.firstBadSeq(tampered))
        // Hash tercatat diubah → rusak.
        assertEquals(1L, ReceiptChain.firstBadSeq(listOf(f1 to "c".repeat(64), f2 to h2, f3 to h3)))
        // prevHash putus (rantai bercabang) → rusak di titik putus.
        val forked = listOf(f1 to h1, fields(2, "d".repeat(64)).let { it to ReceiptChain.chainHash(it) }, f3 to h3)
        assertEquals(2L, ReceiptChain.firstBadSeq(forked))
        // Urutan hilang satu baris → rusak.
        assertEquals(3L, ReceiptChain.firstBadSeq(listOf(f1 to h1, f3 to h3)))
    }

    @Test
    fun fixture_laporan_untuk_uji_luar() {
        // Ditulis ke build/ agar skrip uji luar (emulator/server) bisa
        // mengirim laporan Kotlin ini apa adanya.
        val signed = SignedReportCodec.sign(draft(), ecKeyPair())
        val out = java.nio.file.Paths.get("build", "server-fixture-report.txt")
        runCatching { java.nio.file.Files.createDirectories(out.parent) }
        java.nio.file.Files.write(
            out,
            SignedReportCodec.encode(signed).toByteArray(Charsets.UTF_8),
        )
        val reread = String(java.nio.file.Files.readAllBytes(out), Charsets.UTF_8)
        assertEquals(signed, SignedReportCodec.decode(reread))
    }

    @Test
    fun evidence_v1_tetap_terbaca() {
        // Format lama 11 bagian (tanpa saksi) dari v1.5.0.
        val v1 = "1|MANUAL|1730000000000|5000|0|2026-12-13|-|-|0|0|RECORDED"
        val decoded = EntryEvidence.decode(v1)
        assertTrue(decoded != null)
        assertEquals(IntegrityLevel.RECORDED, decoded!!.level)
        assertNull(decoded.witnessThumbprint)
        assertNull(decoded.witnessName)
        assertEquals(0L, decoded.witnessWindowSec)
        // Encode ulang menjadi v2 dan tetap setara.
        assertEquals(decoded, EntryEvidence.decode(decoded.encode()))
        // v2 dengan saksi round-trip.
        val witnessed = decoded.copy(
            level = IntegrityLevel.WITNESSED,
            witnessThumbprint = "abcd1234ef567890",
            witnessName = "Saksi | Tes",
            witnessWindowSec = 1_800_000_000L,
        )
        assertEquals(witnessed, EntryEvidence.decode(witnessed.encode()))
        // Bentuk rusak ditolak.
        assertNull(EntryEvidence.decode("2|MANUAL|1730000000000"))
        assertNull(EntryEvidence.decode("9|MANUAL|1|2|3|2026-12-13|-|-|0|0|RECORDED|-|-|0"))
    }
}
