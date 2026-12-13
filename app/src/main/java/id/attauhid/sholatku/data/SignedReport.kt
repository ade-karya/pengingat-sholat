package id.attauhid.sholatku.data

import android.content.Context
import org.json.JSONObject
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.PublicKey
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

/**
 * Laporan progres bertanda tangan (Fase 2 untuk wali/guru/halaqah).
 *
 * Laporan berisi ringkasan hitungan per tingkat integritas pada satu
 * rentang hari beserta keadaan jurnal (ukuran, hash kepala, hasil
 * verifikasi di perangkat sumber saat dibuat). Isi ditandatangani dengan
 * kunci privat EC perangkat (Android Keystore, alias di [DeviceSigningKey]);
 * kunci publik ikut disertakan, sehingga siapa pun yang menerima teks
 * laporan dapat memverifikasi tanda tangan tanpa akun/server.
 *
 * Batasan jujur: tanda tangan membuktikan laporan dibuat oleh kunci
 * perangkat ini dan tidak diubah sesudah dibuat. Ia tidak membuktikan
 * catatan harian di dalamnya jujur — tingkat integritas per entri
 * (manual/terverifikasi masjid/disaksikan) tetap ditampilkan apa adanya
 * agar pembaca menilai sendiri.
 */
data class SignedReport(
    val generatedAtMs: Long,
    val startDayKey: String,
    val endDayKey: String,
    val totalPrayers: Int,
    val verifiedMosque: Int,
    val recorded: Int,
    val witnessed: Int,
    val qadha: Int,
    val clockSuspect: Int,
    val legacy: Int,
    val amalanCount: Int,
    val xpInPeriod: Int,
    val streakNow: Int,
    val bestStreak: Int,
    val journalSize: Int,
    val journalHead: String,
    val journalVerified: Boolean,
    val signatureB64: String,
    val publicKeyB64: String,
) {
    /** Sidik jari kunci penanda tangan (16 hex pertama SHA-256 kunci publik). */
    val thumbprint: String get() = SignedReportCodec.thumbprint(publicKeyB64)
}

/** Codec murni laporan: kanonikalisasi, tanda tangan ECDSA, encode/decode teks. */
object SignedReportCodec {
    const val BEGIN_MARKER = "-----BEGIN SHOLATKU REPORT-----"
    const val END_MARKER = "-----END SHOLATKU REPORT-----"

    fun canonical(report: SignedReport): String = listOf(
        "v1",
        report.generatedAtMs.toString(),
        report.startDayKey,
        report.endDayKey,
        report.totalPrayers.toString(),
        report.verifiedMosque.toString(),
        report.recorded.toString(),
        report.witnessed.toString(),
        report.qadha.toString(),
        report.clockSuspect.toString(),
        report.legacy.toString(),
        report.amalanCount.toString(),
        report.xpInPeriod.toString(),
        report.streakNow.toString(),
        report.bestStreak.toString(),
        report.journalSize.toString(),
        report.journalHead,
        if (report.journalVerified) "1" else "0",
    ).joinToString("|")

    /** Bangun laporan bertanda tangan dari kunci yang diberikan. */
    fun sign(
        draft: SignedReport,
        keyPair: KeyPair,
    ): SignedReport {
        val pubB64 = Base64.getEncoder().encodeToString(keyPair.public.encoded)
        val candidate = draft.copy(signatureB64 = "", publicKeyB64 = pubB64)
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(keyPair.private)
        signature.update(canonical(candidate).toByteArray(Charsets.UTF_8))
        val sigB64 = Base64.getEncoder().encodeToString(signature.sign())
        return candidate.copy(signatureB64 = sigB64)
    }

    fun verify(report: SignedReport): Boolean = runCatching {
        val publicKey = parsePublicKey(report.publicKeyB64) ?: return false
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initVerify(publicKey)
        signature.update(canonical(report).toByteArray(Charsets.UTF_8))
        signature.verify(Base64.getDecoder().decode(report.signatureB64))
    }.getOrDefault(false)

    fun parsePublicKey(publicKeyB64: String): PublicKey? = runCatching {
        val bytes = Base64.getDecoder().decode(publicKeyB64)
        java.security.KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(bytes))
    }.getOrNull()

    fun thumbprint(publicKeyB64: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(Base64.getDecoder().decode(publicKeyB64))
        return digest.joinToString("") { "%02x".format(it) }.take(16)
    }

    fun encode(report: SignedReport): String {
        val json = JSONObject()
            .put("v", 1)
            .put("generatedAt", report.generatedAtMs)
            .put("start", report.startDayKey)
            .put("end", report.endDayKey)
            .put("total", report.totalPrayers)
            .put("verifiedMosque", report.verifiedMosque)
            .put("recorded", report.recorded)
            .put("witnessed", report.witnessed)
            .put("qadha", report.qadha)
            .put("clockSuspect", report.clockSuspect)
            .put("legacy", report.legacy)
            .put("amalan", report.amalanCount)
            .put("xp", report.xpInPeriod)
            .put("streakNow", report.streakNow)
            .put("bestStreak", report.bestStreak)
            .put("journalSize", report.journalSize)
            .put("journalHead", report.journalHead)
            .put("journalVerified", if (report.journalVerified) 1 else 0)
            .put("sig", report.signatureB64)
            .put("pub", report.publicKeyB64)
        return "$BEGIN_MARKER\n${json.toString()}\n$END_MARKER"
    }

    /** Terima teks berisi blok laporan (marker boleh dikelilingi teks lain). */
    fun decode(text: String?): SignedReport? {
        if (text.isNullOrBlank()) return null
        val body = text.substringAfter(BEGIN_MARKER, text).substringBefore(END_MARKER)
        val json = runCatching { JSONObject(body.trim()) }.getOrNull() ?: return null
        if (json.optInt("v", 0) != 1) return null
        return runCatching {
            SignedReport(
                generatedAtMs = json.optLong("generatedAt"),
                startDayKey = json.optString("start"),
                endDayKey = json.optString("end"),
                totalPrayers = json.optInt("total"),
                verifiedMosque = json.optInt("verifiedMosque"),
                recorded = json.optInt("recorded"),
                witnessed = json.optInt("witnessed"),
                qadha = json.optInt("qadha"),
                clockSuspect = json.optInt("clockSuspect"),
                legacy = json.optInt("legacy"),
                amalanCount = json.optInt("amalan"),
                xpInPeriod = json.optInt("xp"),
                streakNow = json.optInt("streakNow"),
                bestStreak = json.optInt("bestStreak"),
                journalSize = json.optInt("journalSize"),
                journalHead = json.optString("journalHead"),
                journalVerified = json.optInt("journalVerified") == 1,
                signatureB64 = json.optString("sig"),
                publicKeyB64 = json.optString("pub"),
            )
        }.getOrNull()?.takeIf {
            it.signatureB64.isNotBlank() && it.publicKeyB64.isNotBlank() &&
                it.startDayKey.isNotBlank() && it.endDayKey.isNotBlank()
        }
    }
}

/**
 * Kunci penanda tangan perangkat: pasangan kunci EC P-256 di Android
 * Keystore (privat tidak bisa diekspor). Bila Keystore menolak (perangkat
 * tertentu), cadangan memakai pasangan kunci lunak yang disimpan PKCS#8
 * di prefs privat — lebih lemah, hanya jalan terakhir.
 */
object DeviceSigningKey {
    private const val KEYSTORE_ALIAS = "sholatku_report_ec"
    private const val FALLBACK_PREFS = "pengingat_sholat_signing_key"
    private const val FALLBACK_PRIVATE = "private_pkcs8_b64"
    private const val FALLBACK_PUBLIC = "public_x509_b64"

    @Synchronized
    fun keyPair(context: Context): KeyPair {
        keystoreKeyPair()?.let { return it }
        return softwareKeyPair(context.applicationContext)
    }

    fun publicKeyB64(context: Context): String =
        Base64.getEncoder().encodeToString(keyPair(context).public.encoded)

    fun thumbprint(context: Context): String =
        SignedReportCodec.thumbprint(publicKeyB64(context))

    /** Tanda tangani teks kanonik; mengembalikan (signatureB64, publicKeyB64). */
    fun signText(context: Context, canonical: String): Pair<String, String> {
        val pair = keyPair(context)
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(pair.private)
        signature.update(canonical.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(signature.sign()) to
            Base64.getEncoder().encodeToString(pair.public.encoded)
    }

    private fun keystoreKeyPair(): KeyPair? = runCatching {
        val keyStore = java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(KEYSTORE_ALIAS, null)
        if (existing != null) {
            val cert = keyStore.getCertificate(KEYSTORE_ALIAS)
            val pub = cert?.publicKey
            if (pub != null && existing is java.security.PrivateKey) {
                return@runCatching KeyPair(pub, existing)
            }
        }
        val generator = KeyPairGenerator.getInstance(
            android.security.keystore.KeyProperties.KEY_ALGORITHM_EC,
            "AndroidKeyStore",
        )
        val spec = android.security.keystore.KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            android.security.keystore.KeyProperties.PURPOSE_SIGN or
                android.security.keystore.KeyProperties.PURPOSE_VERIFY,
        )
            .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
            .setDigests(android.security.keystore.KeyProperties.DIGEST_SHA256)
            .build()
        generator.initialize(spec)
        generator.generateKeyPair()
    }.getOrNull()

    private fun softwareKeyPair(context: Context): KeyPair {
        val prefs = context.getSharedPreferences(FALLBACK_PREFS, Context.MODE_PRIVATE)
        val privateB64 = prefs.getString(FALLBACK_PRIVATE, null)
        val publicB64 = prefs.getString(FALLBACK_PUBLIC, null)
        if (privateB64 != null && publicB64 != null) {
            runCatching {
                val factory = java.security.KeyFactory.getInstance("EC")
                val privateKey = factory.generatePrivate(
                    java.security.spec.PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateB64)),
                )
                val publicKey = factory.generatePublic(
                    X509EncodedKeySpec(Base64.getDecoder().decode(publicB64)),
                )
                return KeyPair(publicKey, privateKey)
            }
        }
        val generated = KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp256r1"))
        }.generateKeyPair()
        prefs.edit()
            .putString(
                FALLBACK_PRIVATE,
                Base64.getEncoder().encodeToString(generated.private.encoded),
            )
            .putString(
                FALLBACK_PUBLIC,
                Base64.getEncoder().encodeToString(generated.public.encoded),
            )
            .apply()
        return generated
    }
}
