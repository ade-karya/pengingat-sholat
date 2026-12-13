package id.attauhid.sholatku.data

import android.content.Context
import android.os.SystemClock
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.time.LocalDate
import java.util.Base64
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs

/**
 * Integritas catatan di perangkat (Fase 1 anti-basi-info palsu).
 *
 * Prinsip: aplikasi tidak bisa *membuktikan* ibadah seseorang — catatan
 * dibuat di perangkat milik pengguna sendiri. Yang dilakukan di sini:
 * setiap catatan membawa [EntryEvidence] (sumber, waktu jam dinding +
 * mononik, drift jam, akurasi/mock GPS, jumlah sampel masjid), XP hanya
 * diberikan pada tingkat kepercayaan yang memadai, dan seluruh peristiwa
 * dicatat ke [JournalStore] berantai-HMAC yang urutannya tidak bisa
 * disisipi/dihapus/diubah diam-diam tanpa merusak rantai. Penyerang dengan
 * akses root tetap bisa memanggil ulang kode aplikasi; rantai ini menaikkan
 * biaya manipulasi dan membuat edit prefs biasa mudah terdeteksi — bukan
 * jaminan mutlak. Verifikasi dua sampel GPS ada di MosqueCheck.
 */

enum class EntrySource { MANUAL, MOSQUE_GPS, LEGACY }

/** Tingkat kepercayaan satu catatan. */
enum class IntegrityLevel {
    /** Terverifikasi di masjid: ≥2 sampel GPS asli dalam radius masjid. */
    VERIFIED_MOSQUE,

    /** Catatan manual pada hari yang sama, jam perangkat wajar. */
    RECORDED,

    /** Catatan manual yang disaksikan jamaah (atestasi saksi terlampir). */
    WITNESSED,

    /** Pencatatan susulan untuk kemarin (qadha) — tercatat tanpa XP/streak. */
    QADHA,

    /** Jam perangkat berubah tidak wajar sejak jangkar terakhir. */
    CLOCK_SUSPECT,

    /** Catatan lama sebelum metadata bukti ada. */
    LEGACY,
}

/** Bukti satu entri jurnal fardhu. Disimpan ter-encode di prefs progres. */
data class EntryEvidence(
    val source: EntrySource,
    /** Jam dinding (epoch ms) saat pencatatan. */
    val recordedAtMs: Long,
    /** Waktu mononik sejak boot — tidak bisa dimajukan lewat pengaturan jam. */
    val elapsedAtMs: Long,
    /** Selisih jam dinding vs mononik sejak jangkar jam terakhir (ms). */
    val clockDriftMs: Long,
    /** Kunci hari (yyyy-MM-dd) menurut zona waktu pengguna saat dicatat. */
    val recordedDayKey: String,
    val mosqueName: String? = null,
    val locationAccuracyM: Float? = null,
    val locationMock: Boolean = false,
    /** Jumlah sampel GPS terkonfirmasi untuk [EntrySource.MOSQUE_GPS]. */
    val sampleCount: Int = 0,
    val level: IntegrityLevel = IntegrityLevel.RECORDED,
    /** Sidik jari kunci publik saksi (bila dilampirkan bukti saksi jamaah). */
    val witnessThumbprint: String? = null,
    val witnessName: String? = null,
    /** Jendela menit kode masjid yang disaksikan (epoch detik, kelipatan 60). */
    val witnessWindowSec: Long = 0L,
) {
    fun encode(): String = listOf(
        "2",
        source.name,
        recordedAtMs.toString(),
        elapsedAtMs.toString(),
        clockDriftMs.toString(),
        recordedDayKey,
        mosqueName?.let { URLEncoder.encode(it, StandardCharsets.UTF_8.name()) } ?: "-",
        locationAccuracyM?.toString() ?: "-",
        if (locationMock) "1" else "0",
        sampleCount.toString(),
        level.name,
        witnessThumbprint ?: "-",
        witnessName?.let { URLEncoder.encode(it, StandardCharsets.UTF_8.name()) } ?: "-",
        witnessWindowSec.toString(),
    ).joinToString("|")

    companion object {
        /** Menerima format v1 (11 bagian, tanpa saksi) dan v2 (14 bagian). */
        fun decode(text: String?): EntryEvidence? {
            if (text.isNullOrBlank()) return null
            val p = text.split("|")
            if (p.size !in 11..14 || (p[0] != "1" && p[0] != "2")) return null
            if (p[0] == "2" && p.size != 14) return null
            return runCatching {
                EntryEvidence(
                    source = EntrySource.valueOf(p[1]),
                    recordedAtMs = p[2].toLong(),
                    elapsedAtMs = p[3].toLong(),
                    clockDriftMs = p[4].toLong(),
                    recordedDayKey = p[5],
                    mosqueName = p[6].takeIf { it != "-" }
                        ?.let { URLDecoder.decode(it, StandardCharsets.UTF_8.name()) },
                    locationAccuracyM = p[7].takeIf { it != "-" }?.toFloatOrNull(),
                    locationMock = p[8] == "1",
                    sampleCount = p[9].toIntOrNull() ?: 0,
                    level = runCatching { IntegrityLevel.valueOf(p[10]) }
                        .getOrDefault(IntegrityLevel.LEGACY),
                    witnessThumbprint = p.getOrNull(11)?.takeIf { it != "-" },
                    witnessName = p.getOrNull(12)?.takeIf { it != "-" }
                        ?.let { URLDecoder.decode(it, StandardCharsets.UTF_8.name()) },
                    witnessWindowSec = p.getOrNull(13)?.toLongOrNull() ?: 0L,
                )
            }.getOrNull()
        }
    }
}

/** Logika murni integritas agar bisa diuji tanpa Android. */
object IntegrityRules {
    /** Toleransi drift jam dinding vs mononik sebelum dicurigai dimanipulasi. */
    const val CLOCK_TOLERANCE_MS = 5 * 60_000L

    fun computeDriftMs(wallDeltaMs: Long, elapsedDeltaMs: Long): Long =
        wallDeltaMs - elapsedDeltaMs

    fun isClockTrusted(driftMs: Long): Boolean = abs(driftMs) <= CLOCK_TOLERANCE_MS

    fun levelFor(
        source: EntrySource,
        clockDriftMs: Long,
        isQadha: Boolean,
        verifiedSamples: Int,
    ): IntegrityLevel = when {
        source == EntrySource.LEGACY -> IntegrityLevel.LEGACY
        source == EntrySource.MOSQUE_GPS && verifiedSamples >= 2 ->
            IntegrityLevel.VERIFIED_MOSQUE
        isQadha -> IntegrityLevel.QADHA
        !isClockTrusted(clockDriftMs) -> IntegrityLevel.CLOCK_SUSPECT
        else -> IntegrityLevel.RECORDED
    }

    /**
     * Jendela pencatatan: entri hari ini (0) atau kemarin sebagai qadha (1).
     * Hari yang lebih lama / masa depan ditolak agar memajukan jam perangkat
     * untuk mengisi hari lalu tidak menghasilkan XP/streak.
     */
    fun isWithinBackfillWindow(entryDayKey: String, recordedDayKey: String): Boolean {
        val entry = runCatching { LocalDate.parse(entryDayKey) }.getOrNull() ?: return false
        val recorded = runCatching { LocalDate.parse(recordedDayKey) }.getOrNull() ?: return false
        val diffDays = recorded.toEpochDay() - entry.toEpochDay()
        return diffDays in 0..1
    }

    fun isQadha(entryDayKey: String, recordedDayKey: String): Boolean =
        entryDayKey != recordedDayKey &&
            isWithinBackfillWindow(entryDayKey, recordedDayKey)

    /**
     * Hitung entri per tingkat integritas dalam rentang hari inklusif
     * ([startDayKey]..[endDayKey], format yyyy-MM-dd). Dipakai laporan.
     */
    fun countByLevel(
        entries: List<Pair<String, IntegrityLevel>>,
        startDayKey: String,
        endDayKey: String,
    ): Map<IntegrityLevel, Int> {
        val start = runCatching { LocalDate.parse(startDayKey) }.getOrNull() ?: return emptyMap()
        val end = runCatching { LocalDate.parse(endDayKey) }.getOrNull() ?: return emptyMap()
        val counts = mutableMapOf<IntegrityLevel, Int>()
        for ((day, level) in entries) {
            val date = runCatching { LocalDate.parse(day) }.getOrNull() ?: continue
            if (date in start..end) {
                counts[level] = (counts[level] ?: 0) + 1
            }
        }
        return counts
    }

    fun manualEvidence(
        recordedAtMs: Long,
        elapsedAtMs: Long,
        clockDriftMs: Long,
        recordedDayKey: String,
    ): EntryEvidence = EntryEvidence(
        source = EntrySource.MANUAL,
        recordedAtMs = recordedAtMs,
        elapsedAtMs = elapsedAtMs,
        clockDriftMs = clockDriftMs,
        recordedDayKey = recordedDayKey,
        level = levelFor(EntrySource.MANUAL, clockDriftMs, isQadha = false, verifiedSamples = 0),
    )

    fun mosqueEvidence(
        recordedAtMs: Long,
        elapsedAtMs: Long,
        clockDriftMs: Long,
        recordedDayKey: String,
        mosqueName: String,
        accuracyM: Float?,
        isMock: Boolean,
        verifiedSamples: Int,
    ): EntryEvidence = EntryEvidence(
        source = EntrySource.MOSQUE_GPS,
        recordedAtMs = recordedAtMs,
        elapsedAtMs = elapsedAtMs,
        clockDriftMs = clockDriftMs,
        recordedDayKey = recordedDayKey,
        mosqueName = mosqueName,
        locationAccuracyM = accuracyM,
        locationMock = isMock,
        sampleCount = verifiedSamples,
        level = levelFor(
            EntrySource.MOSQUE_GPS, clockDriftMs,
            isQadha = false, verifiedSamples = verifiedSamples,
        ),
    )
}

/**
 * Rantai HMAC-SHA256 murni: setiap baris mengikat hash baris sebelumnya,
 * sehingga penyisipan/penghapusan/perubahan isi merusak verifikasi.
 */
object HashChain {
    const val GENESIS = "0000000000000000000000000000000000000000000000000000000000000000"

    fun hmacHex(key: SecretKey, data: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(key)
        return mac.doFinal(data.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    fun entryHash(key: SecretKey, prevHash: String, payload: String): String =
        hmacHex(key, "$prevHash|$payload")

    /** [lines] berformat `payload|hash`. Urutan dan isi diverifikasi penuh. */
    fun verify(key: SecretKey, lines: List<String>): Boolean {
        var prev = GENESIS
        for (line in lines) {
            val idx = line.lastIndexOf('|')
            if (idx <= 0) return false
            val payload = line.substring(0, idx)
            val hash = line.substring(idx + 1)
            if (hash != entryHash(key, prev, payload)) return false
            prev = hash
        }
        return true
    }
}

/**
 * Jurnal peristiwa berantai (append-only) di prefs terpisah. Kunci HMAC
 * dibuat di Android Keystore bila tersedia; cadangan memakai rahasia acak
 * di file prefs terpisah (tidak memuat jurnal) — hanya untuk perangkat
 * yang Keystore-nya menolak pembuatan kunci.
 */
class JournalStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(
        "pengingat_sholat_journal", Context.MODE_PRIVATE,
    )
    private val secretPrefs = appContext.getSharedPreferences(
        "pengingat_sholat_journal_key", Context.MODE_PRIVATE,
    )
    private val key: SecretKey by lazy { journalKey() }

    @Synchronized
    fun append(event: String, subject: String, detail: String = "") {
        val lines = readLines().toMutableList()
        val prev = headHash(lines)
        val seq = lines.size + 1
        val payload = "$seq|$event|$subject|$detail|" +
            "${System.currentTimeMillis()}|${SystemClock.elapsedRealtime()}|$prev"
        lines += "$payload|${HashChain.entryHash(key, prev, payload)}"
        prefs.edit().putString(LINES_KEY, lines.joinToString("\n")).apply()
    }

    fun verify(): Boolean = HashChain.verify(key, readLines())

    fun size(): Int = readLines().size

    /** Hash baris terakhir (GENESIS bila jurnal masih kosong) untuk laporan. */
    fun headHash(): String = headHash(readLines())

    private fun readLines(): List<String> =
        prefs.getString(LINES_KEY, null)
            ?.lineSequence()?.filter { it.isNotBlank() }?.toList()
            ?: emptyList()

    private fun headHash(lines: List<String>): String =
        lines.lastOrNull()?.substringAfterLast('|') ?: HashChain.GENESIS

    private fun journalKey(): SecretKey {
        androidKeyStoreKey()?.let { return it }
        val stored = secretPrefs.getString(SECRET_KEY, null)
        val bytes = stored?.let { runCatching { Base64.getDecoder().decode(it) }.getOrNull() }
            ?: ByteArray(32).also { java.security.SecureRandom().nextBytes(it) }
        if (stored == null) {
            secretPrefs.edit()
                .putString(SECRET_KEY, Base64.getEncoder().encodeToString(bytes))
                .apply()
        }
        return SecretKeySpec(bytes, "HmacSHA256")
    }

    private fun androidKeyStoreKey(): SecretKey? = runCatching {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey) ?: run {
            val generator = KeyGenerator.getInstance(
                android.security.keystore.KeyProperties.KEY_ALGORITHM_HMAC_SHA256,
                "AndroidKeyStore",
            )
            val spec = android.security.keystore.KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                android.security.keystore.KeyProperties.PURPOSE_SIGN,
            ).build()
            generator.init(spec)
            generator.generateKey()
        }
    }.getOrNull()

    companion object {
        private const val LINES_KEY = "lines"
        private const val SECRET_KEY = "secret_b64"
        private const val KEY_ALIAS = "sholatku_journal_hmac"
    }
}

data class ClockSnapshot(val driftMs: Long, val trusted: Boolean)

/**
 * Jangkar anti-manipulasi jam: membandingkan kemajuan jam dinding dengan
 * [SystemClock.elapsedRealtime] (mononik, termasuk tidur, tidak berubah
 * saat jam perangkat digeser, tetapi reset saat reboot → jangkar dibuat
 * ulang). Bila drift wajar, jangkar maju; bila tidak, jangkar dipertahankan
 * agar catatan berikutnya tetap berstatus CLOCK_SUSPECT sampai pengguna
 * menandai ulang jam lewat Pengaturan (peristiwa ini masuk jurnal).
 */
object ClockGuard {
    private const val PREFS = "pengingat_sholat_clock"
    private const val WALL_KEY = "anchor_wall"
    private const val ELAPSED_KEY = "anchor_elapsed"

    @Synchronized
    fun snapshot(context: Context): ClockSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val nowWall = System.currentTimeMillis()
        val nowElapsed = SystemClock.elapsedRealtime()
        val anchorWall = prefs.getLong(WALL_KEY, 0L)
        val anchorElapsed = prefs.getLong(ELAPSED_KEY, 0L)
        if (anchorWall == 0L || anchorElapsed == 0L || nowElapsed < anchorElapsed) {
            seed(prefs, nowWall, nowElapsed)
            return ClockSnapshot(0L, trusted = true)
        }
        val drift = IntegrityRules.computeDriftMs(nowWall - anchorWall, nowElapsed - anchorElapsed)
        return if (IntegrityRules.isClockTrusted(drift)) {
            seed(prefs, nowWall, nowElapsed)
            ClockSnapshot(drift, trusted = true)
        } else {
            ClockSnapshot(drift, trusted = false)
        }
    }

    @Synchronized
    fun reanchor(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        seed(prefs, System.currentTimeMillis(), SystemClock.elapsedRealtime())
    }

    /** Bukti siap-pakai untuk pencatatan manual/masjid saat ini. */
    fun manualEvidence(context: Context, recordedDayKey: String): EntryEvidence {
        val snap = snapshot(context)
        return IntegrityRules.manualEvidence(
            recordedAtMs = System.currentTimeMillis(),
            elapsedAtMs = SystemClock.elapsedRealtime(),
            clockDriftMs = snap.driftMs,
            recordedDayKey = recordedDayKey,
        )
    }

    fun mosqueEvidence(
        context: Context,
        recordedDayKey: String,
        mosqueName: String,
        accuracyM: Float?,
        isMock: Boolean,
        verifiedSamples: Int,
    ): EntryEvidence {
        val snap = snapshot(context)
        return IntegrityRules.mosqueEvidence(
            recordedAtMs = System.currentTimeMillis(),
            elapsedAtMs = SystemClock.elapsedRealtime(),
            clockDriftMs = snap.driftMs,
            recordedDayKey = recordedDayKey,
            mosqueName = mosqueName,
            accuracyM = accuracyM,
            isMock = isMock,
            verifiedSamples = verifiedSamples,
        )
    }

    private fun seed(
        prefs: android.content.SharedPreferences,
        wallMs: Long,
        elapsedMs: Long,
    ) {
        prefs.edit().putLong(WALL_KEY, wallMs).putLong(ELAPSED_KEY, elapsedMs).apply()
    }
}
