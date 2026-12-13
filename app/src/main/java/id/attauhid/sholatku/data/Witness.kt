package id.attauhid.sholatku.data

import org.json.JSONObject
import java.net.URLEncoder
import java.security.KeyPair
import java.security.MessageDigest
import java.security.Signature
import java.util.Base64
import java.util.Locale

/**
 * Kode masjid berputar + bukti saksi jamaah (Fase 2/3-lite, tanpa server).
 *
 * Alur jujur yang didukung:
 * 1. Penyaji (yang shalat) menampilkan **kode 6 digit** yang berganti tiap
 *    menit di masjid. Kode diturunkan dari kunci publik perangkat penyaji,
 *    nama masjid, shalat, dan jendela menit — lihat [WitnessRules.codeFor].
 * 2. Saksi yang benar-benar melihat kode itu mengetiknya di aplikasinya;
 *    aplikasi saksi menerbitkan *atestasi* bertanda tangan ECDSA berisi
 *    kode, masjid, shalat, waktu, dan sidik jari kunci saksi.
 * 3. Penyaji melampirkan atestasi: aplikasinya memverifikasi tanda
 *    tangan saksi, mencocokkan kode dengan kodenya sendiri pada jendela
 *    yang sama, menolak saksi-diri (kunci sama), dan menolak atestasi basi.
 *
 * Nilai bukti: atestasi membuktikan perangkat saksi menandatangani
 * pernyataan itu pada waktu tersebut — bukan klaim sepihak penyaji.
 * Screenshot kode yang dibagikan cepat masih mungkin disalahgunakan
 * dalam jendela menit yang sama; AI tetap tidak menilai sahnya ibadah.
 */
data class WitnessAttestation(
    val code: String,
    /** Awal jendela menit kode (epoch detik, kelipatan 60). */
    val windowSec: Long,
    val mosqueName: String,
    /** PrayerKind.name, mis. "FAJR". */
    val kind: String,
    val dayKey: String,
    val witnessName: String,
    val witnessThumbprint: String,
    val witnessPublicKeyB64: String,
    val mintedAtMs: Long,
    val signatureB64: String,
)

data class AttachOutcome(val success: Boolean, val message: String)

/** Isi QR kode masjid yang dipindai saksi (Fase 3). */
data class QrPayload(
    val code: String,
    val windowSec: Long,
    val mosqueName: String,
    val kind: String,
    val dayKey: String,
)

/** Aturan murni kode masjid & atestasi saksi (dapat diuji di JVM). */
object WitnessRules {
    /** Panjang jendela kode: 60 detik. */
    const val WINDOW_MS = 60_000L

    /** Atestasi diterima bila dibuat ≤60 menit sebelum dilampirkan. */
    const val MAX_ATTESTATION_AGE_MS = 60 * 60_000L

    fun windowStartSec(epochMs: Long): Long = (epochMs / WINDOW_MS) * 60L

    fun normalizeMosque(name: String): String = name.trim().lowercase(Locale.US)

    /** Kode 6 digit penyaji untuk satu jendela menit. */
    fun codeFor(
        presenterPublicKeyB64: String,
        mosqueName: String,
        kind: String,
        dayKey: String,
        windowSec: Long,
    ): String {
        val material = "$presenterPublicKeyB64|${normalizeMosque(mosqueName)}|" +
            "${kind.uppercase(Locale.US)}|$dayKey|$windowSec"
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(material.toByteArray(Charsets.UTF_8))
        var value = 0L
        for (i in 0..3) {
            value = (value shl 8) or (digest[i].toLong() and 0xFF)
        }
        return (100_000L + value % 900_000L).toString()
    }

    /**
     * Payload QR yang ditampilkan penyaji:
     * `SHOLATKU1|<kode>|<jendela>|<masjid ter-URL-encode>|<shalat>|<hari>`.
     * Ringkas agar QR tetap mudah dipindai; kode di dalamnya diturunkan
     * dari kunci penyaji ([codeFor]) sehingga lampiran tetap diverifikasi
     * persis seperti alur ketik manual.
     */
    fun qrPayload(
        code: String,
        windowSec: Long,
        mosqueName: String,
        kind: String,
        dayKey: String,
    ): String = listOf(
        "SHOLATKU1",
        code,
        windowSec.toString(),
        URLEncoder.encode(mosqueName.trim(), Charsets.UTF_8.name()),
        kind.uppercase(Locale.US),
        dayKey,
    ).joinToString("|")

    fun parseQrPayload(text: String?): QrPayload? {
        if (text.isNullOrBlank()) return null
        val p = text.trim().split("|")
        if (p.size != 6 || p[0] != "SHOLATKU1") return null
        val code = p[1]
        if (code.length != 6 || !code.all { it.isDigit() }) return null
        val window = p[2].toLongOrNull() ?: return null
        val mosque = runCatching {
            java.net.URLDecoder.decode(p[3], Charsets.UTF_8.name())
        }.getOrNull()?.trim().orEmpty()
        if (mosque.isBlank()) return null
        val kind = p[4].uppercase(Locale.US)
        if (kind.isEmpty() || !kind.all { it.isLetter() }) return null
        val day = p[5]
        if (day.length != 10 || day.count { it == '-' } != 2) return null
        runCatching { java.time.LocalDate.parse(day) }.getOrNull() ?: return null
        return QrPayload(code, window, mosque, kind, day)
    }

    fun canonical(att: WitnessAttestation): String {
        fun enc(s: String) = URLEncoder.encode(s, Charsets.UTF_8.name())
        return listOf(
            "v1",
            att.code,
            att.windowSec.toString(),
            enc(att.mosqueName.trim()),
            att.kind.uppercase(Locale.US),
            att.dayKey,
            enc(att.witnessName.trim()),
            att.witnessThumbprint,
            att.mintedAtMs.toString(),
        ).joinToString("|")
    }

    /** Terbitkan atestasi saksi dengan pasangan kunci saksi. */
    fun createAttestation(
        code: String,
        windowSec: Long,
        mosqueName: String,
        kind: String,
        dayKey: String,
        witnessName: String,
        keyPair: KeyPair,
        mintedAtMs: Long,
    ): WitnessAttestation {
        val pubB64 = Base64.getEncoder().encodeToString(keyPair.public.encoded)
        val draft = WitnessAttestation(
            code = code.trim(),
            windowSec = windowSec,
            mosqueName = mosqueName.trim(),
            kind = kind.uppercase(Locale.US),
            dayKey = dayKey,
            witnessName = witnessName.trim().ifBlank { "Saksi jamaah" },
            witnessThumbprint = SignedReportCodec.thumbprint(pubB64),
            witnessPublicKeyB64 = pubB64,
            mintedAtMs = mintedAtMs,
            signatureB64 = "",
        )
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(keyPair.private)
        signature.update(canonical(draft).toByteArray(Charsets.UTF_8))
        return draft.copy(
            signatureB64 = Base64.getEncoder().encodeToString(signature.sign()),
        )
    }

    /** Verifikasi tanda tangan saksi atas isi atestasi. */
    fun verify(att: WitnessAttestation): Boolean = runCatching {
        val publicKey = SignedReportCodec.parsePublicKey(att.witnessPublicKeyB64)
            ?: return false
        // Sidik jari di dalam payload harus cocok dengan kunci publiknya.
        if (SignedReportCodec.thumbprint(att.witnessPublicKeyB64) != att.witnessThumbprint) {
            return false
        }
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initVerify(publicKey)
        signature.update(canonical(att).toByteArray(Charsets.UTF_8))
        signature.verify(Base64.getDecoder().decode(att.signatureB64))
    }.getOrDefault(false)

    /**
     * Kelayakan atestasi untuk dilampirkan [nowMs]: berusia ≤60 menit
     * (toleransi jam maju saksi 5 menit) dan jendela kode ≤10 menit dari
     * waktu terbitnya.
     */
    fun isFresh(att: WitnessAttestation, nowMs: Long): Boolean {
        val age = nowMs - att.mintedAtMs
        if (age < -5 * 60_000L || age > MAX_ATTESTATION_AGE_MS) return false
        val mintedWindow = windowStartSec(att.mintedAtMs)
        return kotlin.math.abs(att.windowSec - mintedWindow) <= 10 * 60L
    }

    fun encode(att: WitnessAttestation): String {
        val json = JSONObject()
            .put("v", 1)
            .put("code", att.code)
            .put("window", att.windowSec)
            .put("mosque", att.mosqueName)
            .put("kind", att.kind)
            .put("day", att.dayKey)
            .put("witnessName", att.witnessName)
            .put("witnessThumb", att.witnessThumbprint)
            .put("witnessPub", att.witnessPublicKeyB64)
            .put("mintedAt", att.mintedAtMs)
            .put("sig", att.signatureB64)
        return "-----BEGIN SHOLATKU WITNESS-----\n${json.toString()}\n-----END SHOLATKU WITNESS-----"
    }

    fun decode(text: String?): WitnessAttestation? {
        if (text.isNullOrBlank()) return null
        val body = text
            .substringAfter("-----BEGIN SHOLATKU WITNESS-----", text)
            .substringBefore("-----END SHOLATKU WITNESS-----")
        val json = runCatching { JSONObject(body.trim()) }.getOrNull() ?: return null
        if (json.optInt("v", 0) != 1) return null
        return runCatching {
            WitnessAttestation(
                code = json.optString("code"),
                windowSec = json.optLong("window"),
                mosqueName = json.optString("mosque"),
                kind = json.optString("kind"),
                dayKey = json.optString("day"),
                witnessName = json.optString("witnessName"),
                witnessThumbprint = json.optString("witnessThumb"),
                witnessPublicKeyB64 = json.optString("witnessPub"),
                mintedAtMs = json.optLong("mintedAt"),
                signatureB64 = json.optString("sig"),
            )
        }.getOrNull()?.takeIf {
            it.code.length == 6 && it.mosqueName.isNotBlank() &&
                it.kind.isNotBlank() && it.dayKey.isNotBlank() &&
                it.witnessPublicKeyB64.isNotBlank() && it.signatureB64.isNotBlank()
        }
    }
}
