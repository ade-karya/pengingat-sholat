package id.attauhid.sholatku.location

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.alarm.AlarmScheduler
import id.attauhid.sholatku.alarm.PrayerReceiver
import id.attauhid.sholatku.data.ClockGuard
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ProgressRules
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.widget.PrayerWidgetProvider
import kotlinx.coroutines.delay
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

data class MosqueCheckResult(
    val atMosque: Boolean = false,
    val mosque: Mosque? = null,
    val nearest: Mosque? = null,
    val alreadyDone: Boolean = false,
    /** Tambahan XP dari pemeriksaan ini (termasuk bonus 5/5 bila baru lengkap). */
    val xpGained: Int = 0,
    /** Tambahan permata dari pemeriksaan ini (termasuk multiplier Jumat bila berlaku). */
    val gemsGained: Int = 0,
    val celebratedNow: Boolean = false,
    /** Sampel GPS sah yang sudah terkumpul untuk masjid ini (bila belum terverifikasi). */
    val pendingSamples: Int = 0,
    val verifiedSamples: Int = 0,
    val message: String,
)

/**
 * Deteksi “sedang berada di masjid” pada waktu shalat wajib — dengan
 * verifikasi berlapis (Fase 1 anti-info palsu):
 *
 * - Sampel individu harus fix asli: bukan mock GPS, berakurasi ≤100 m, dan
 *   tidak kedaluwarsa (last-known >2 menit ditolak untuk verifikasi).
 * - Pencatatan otomatis hanya terjadi setelah [MosqueVerification] melihat
 *   ≥2 sampel sah *berbeda waktu* pada masjid yang sama dalam rentang
 *   adzan → Ba'diyah. Satu titik melayang tidak lagi cukup.
 * - Tombol manual “Saya di masjid sekarang” mengambil sampai 3 sampel
 *   berjeda ±20 detik dan berhenti begitu terverifikasi.
 * - Sample tersimpan di prefs terpisah bersama bukti; setelah terverifikasi
 *   bukti level VERIFIED_MOSQUE masuk jurnal fardhu (ProgressStore).
 */
object MosqueCheck {
    const val ACTION = "id.attauhid.sholatku.MOSQUE_CHECK"
    const val EXTRA_KIND = "prayer_kind"
    const val EXTRA_DAY_START = "day_start"
    const val EXTRA_TRIGGER = "trigger"
    const val EXTRA_OFFSET_MINUTES = "offset_minutes"
    const val FOLLOW_UP_MINUTES = 10

    /**
     * Rentang pemeriksaan tiap shalat wajib: dari adzan sampai Ba'diyah
     * (bila ada) selesai. Perkiraan yang lapang dan tetap hemat:
     * Subuh (Qabliyah + Fardhu) 20 mnt, Dzuhur 35 mnt, Jumat 30 mnt,
     * Ashar (tanpa Ba'diyah) 25 mnt, Maghrib 20 mnt, Isya 30 mnt.
     */
    fun windowMinutes(kind: PrayerKind, isFriday: Boolean): Int = when (kind) {
        PrayerKind.FAJR -> 20
        PrayerKind.DHUHR -> if (isFriday) 30 else 35
        PrayerKind.ASR -> 25
        PrayerKind.MAGHRIB -> 20
        PrayerKind.ISHA -> 30
        else -> 20
    }

    /**
     * Menit-menit pemeriksaan dalam rentang itu: tepat adzan, 10 menit
     * sesudahnya (setelah iqamah), dan 3 menit sebelum rentang berakhir
     * (Ba'diyah lazimnya selesai menjelang titik ini).
     */
    fun checkOffsetsMinutes(kind: PrayerKind, isFriday: Boolean): List<Int> {
        val last = (windowMinutes(kind, isFriday) - 3).coerceAtLeast(FOLLOW_UP_MINUTES)
        return listOf(0, FOLLOW_UP_MINUTES, last).distinct().sorted()
    }

    fun windowEndMillis(kind: PrayerKind, isFriday: Boolean, triggerMillis: Long): Long =
        triggerMillis + windowMinutes(kind, isFriday) * 60_000L

    private const val FIX_TIMEOUT_MS = 8_000L

    /** Untuk verifikasi, last-known hanya diterima bila ≤2 menit (bukan 30 menit). */
    private const val VERIFY_LAST_KNOWN_MAX_AGE_MS = 2 * 60_000L
    private const val MANUAL_SAMPLE_GAP_MS = 20_000L
    private const val MANUAL_MAX_ATTEMPTS = 3

    fun prayerKindFromReminderId(reminderId: String): PrayerKind? {
        if (!reminderId.startsWith("wajib_")) return null
        return when {
            reminderId.startsWith("wajib_fajr") -> PrayerKind.FAJR
            reminderId.startsWith("wajib_dhuhr") -> PrayerKind.DHUHR
            reminderId.startsWith("wajib_ashar") -> PrayerKind.ASR
            reminderId.startsWith("wajib_maghrib") -> PrayerKind.MAGHRIB
            reminderId.startsWith("wajib_isha") -> PrayerKind.ISHA
            else -> null
        }
    }

    /** Pemeriksaan otomatis dari alarm (memerlukan sakelar aktif): satu sampel per giliran. */
    suspend fun checkAtPrayer(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
    ): MosqueCheckResult {
        val store = SettingsStore(context)
        if (!store.mosqueCheckEnabled) {
            return MosqueCheckResult(message = "Deteksi masjid saat shalat nonaktif.")
        }
        // Jalur otomatis berjalan dari receiver di latar belakang, jadi izin
        // foreground saja tidak cukup: yang disyaratkan adalah izin “selalu”.
        if (!LocationAutoRefresh.hasBackgroundLocationPermission(context)) {
            return MosqueCheckResult(
                message = "Izin lokasi “selalu” untuk deteksi masjid belum diberikan. " +
                    "Buka Pengaturan → Masjid & Nilai lalu izinkan “Selalu”.",
            )
        }
        return sampleOnce(context, store, kind, dayStartMillis)
    }

    /**
     * Pemeriksaan dari tombol manual di Beranda (izin foreground cukup).
     * Mengambil sampel berulang berjeda sampai terverifikasi (2 sampel)
     * atau percobaan habis; hasil perantara (belum/salah tempat, GPS palsu,
     * akurasi buruk) langsung dikembalikan apa adanya.
     */
    suspend fun checkNow(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
    ): MosqueCheckResult {
        val store = SettingsStore(context)
        if (!LocationAutoRefresh.hasLocationPermission(context)) {
            return MosqueCheckResult(message = "Izinkan lokasi terlebih dahulu, lalu ketuk lagi.")
        }
        var last: MosqueCheckResult? = null
        for (attempt in 0 until MANUAL_MAX_ATTEMPTS) {
            val result = sampleOnce(context, store, kind, dayStartMillis)
            last = result
            if (result.atMosque || result.pendingSamples == 0) return result
            if (attempt < MANUAL_MAX_ATTEMPTS - 1) delay(MANUAL_SAMPLE_GAP_MS)
        }
        return last ?: MosqueCheckResult(message = "Lokasi belum tersedia.")
    }

    private suspend fun sampleOnce(
        context: Context,
        store: SettingsStore,
        kind: PrayerKind,
        dayStartMillis: Long,
    ): MosqueCheckResult {
        val location = obtainVerificationLocation(context)
            ?: return MosqueCheckResult(
                message = "Lokasi belum tersedia. Pastikan GPS menyala lalu coba lagi.",
            )

        val label = kind.label
        if (location.isMockLocation()) {
            return MosqueCheckResult(
                message = "$label: lokasi terdeteksi sebagai GPS palsu (mock), sehingga tidak " +
                    "dapat diverifikasi. Catat shalat secara manual bila sudah menunaikannya.",
            )
        }
        val accuracy = if (location.hasAccuracy()) location.accuracy else Float.NaN
        if (accuracy.isNaN() || accuracy <= 0f || accuracy > MosqueVerification.MAX_ACCURACY_METERS) {
            val detail = if (accuracy.isNaN()) "tidak tersedia" else
                "${accuracy.toInt()} m"
            return MosqueCheckResult(
                message = "$label: akurasi GPS $detail terlalu rendah untuk verifikasi masjid " +
                    "(maks. ${MosqueVerification.MAX_ACCURACY_METERS.toInt()} m). Coba di tempat " +
                    "terbuka, atau catat shalat secara manual.",
            )
        }

        val nearest = MosqueFinder.nearest(context, location.latitude, location.longitude)
            .getOrNull()
            ?: return MosqueCheckResult(
                message = "Masjid terdekat tidak dapat dicari. Periksa internet, atau catat shalat secara manual.",
            )

        if (nearest.distanceMeters > MosqueFinder.AT_MOSQUE_RADIUS_METERS) {
            return MosqueCheckResult(
                nearest = nearest,
                message = "$label: masjid terdekat ${nearest.name} berjarak " +
                    "${MosqueFinder.formatDistance(nearest.distanceMeters)}. " +
                    "Catat shalat secara manual bila sudah menunaikannya.",
            )
        }


        val dayKey = ProgressStore.dayKey(dayStartMillis, store.timeZone)
        val sample = LocationSample(
            fixTimeMs = location.time,
            mosqueName = nearest.name,
            distanceMeters = nearest.distanceMeters,
            accuracyMeters = accuracy,
            isMock = false,
        )
        val samples = MosqueSampleStore.record(context, dayKey, kind, sample)
        val verifiedName = MosqueVerification.verifiedMosque(samples)
            ?: return MosqueCheckResult(
                mosque = nearest,
                nearest = nearest,
                pendingSamples = MosqueVerification.countFor(samples, nearest.name),
                message = "$label: satu sampel GPS terkonfirmasi di ${nearest.name}. Tetaplah di " +
                    "masjid — sampel kedua yang berbeda waktu akan memverifikasinya, atau catat manual.",
            )

        // Terverifikasi: ≥2 sampel sah pada masjid yang sama.
        val verifiedCount = MosqueVerification.countFor(samples, verifiedName)
        val verifiedMosque = if (MosqueVerification.normalizeMosqueName(verifiedName) ==
            MosqueVerification.normalizeMosqueName(nearest.name)
        ) {
            nearest
        } else {
            nearest.copy(name = verifiedName)
        }
        val progress = ProgressStore.get(context)
        val evidence = ClockGuard.mosqueEvidence(
            context = context,
            recordedDayKey = dayKey,
            mosqueName = verifiedName,
            accuracyM = accuracy,
            isMock = false,
            verifiedSamples = verifiedCount,
        )
        val alreadyDone = progress.isDone(dayKey, kind)
        if (!alreadyDone && !progress.markDone(dayKey, kind, evidence)) {
            MosqueSampleStore.clear(context, dayKey, kind)
            return MosqueCheckResult(
                mosque = verifiedMosque,
                nearest = nearest,
                verifiedSamples = verifiedCount,
                message = "$label: terverifikasi di $verifiedName, tetapi tanggal catatan di luar " +
                    "jendela pencatatan sehingga tidak disimpan.",
            )
        }
        var gained = progress.awardXp(dayKey, kind, ProgressStore.XP_MOSQUE, verifiedName)
        val gems = progress.syncGemsFromXp(
            dayKey, kind.name, progress.xpFor(dayKey, kind), ProgressRules.gemsMultiplierForDay(dayKey),
        )
        val dailyBefore = progress.gemsForKey(dayKey, "daily")
        val celebrated = progress.celebrateIfComplete(dayKey)
        if (celebrated) gained += ProgressStore.XP_DAILY_BONUS
        MosqueSampleStore.clear(context, dayKey, kind)
        PrayerWidgetProvider.updateAll(context)

        val rewardText = buildString {
            if (gained > 0) append("+$gained XP")
            if (gems > 0) {
                if (isNotEmpty()) append(", ")
                append("+$gems permata")
            }
        }
        val message = when {
            gained > 0 && celebrated ->
                "Masya Allah! $label di $verifiedName tercatat ($rewardText, termasuk bonus lengkap hari ini). Terverifikasi $verifiedCount sampel GPS."
            gained > 0 ->
                "Terdeteksi di $verifiedName. $label tercatat ($rewardText, terverifikasi $verifiedCount sampel GPS)."
            alreadyDone ->
                "Anda sudah tercatat di $verifiedName untuk $label. Barakallahu lakum."
            else ->
                "Anda berada di $verifiedName. $label tercatat (terverifikasi $verifiedCount sampel GPS)."
        }
        return MosqueCheckResult(
            atMosque = true,
            mosque = verifiedMosque,
            nearest = nearest,
            alreadyDone = alreadyDone,
            xpGained = gained,
            gemsGained = gems,
            celebratedNow = celebrated,
            verifiedSamples = verifiedCount,
            message = message,
        )
    }

    /**
     * Fix untuk verifikasi: fix baru diutamakan; last-known hanya bila
     * berumur ≤2 menit. Fix kedaluwarsa tidak dipakai menghitung sampel.
     */
    private suspend fun obtainVerificationLocation(context: Context): Location? {
        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val fresh = LocationAutoRefresh.getSingleFix(manager, FIX_TIMEOUT_MS)
        if (fresh != null) return fresh
        val now = System.currentTimeMillis()
        return LocationAutoRefresh.bestLastKnown(manager)
            ?.takeIf { now - it.time in 0..VERIFY_LAST_KNOWN_MAX_AGE_MS }
    }

    @Suppress("DEPRECATION")
    private fun Location.isMockLocation(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) isMock else isFromMockProvider

    // ---------------------------------------------------------- tindak lanjut

    /** Offset pemeriksaan berikutnya setelah [afterOffsetMinutes], atau null bila rentang selesai. */
    fun nextOffsetAfter(kind: PrayerKind, isFriday: Boolean, afterOffsetMinutes: Int): Int? =
        checkOffsetsMinutes(kind, isFriday).firstOrNull { it > afterOffsetMinutes }

    /** Jadwalkan pemeriksaan pertama sesudah adzan ([FOLLOW_UP_MINUTES] menit). */
    fun scheduleFollowUp(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
        triggerMillis: Long,
    ) {
        scheduleCheck(context, kind, dayStartMillis, triggerMillis, FOLLOW_UP_MINUTES)
    }

    /** Jadwalkan satu pemeriksaan pada menit ke-[offsetMinutes] sejak adzan. */
    fun scheduleCheck(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
        triggerMillis: Long,
        offsetMinutes: Int,
    ) {
        val store = SettingsStore(context)
        if (!store.mosqueCheckEnabled) return
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        var at = triggerMillis + offsetMinutes * 60_000L
        val now = System.currentTimeMillis()
        if (at <= now + 5_000L) at = now + 60_000L

        val pi = followUpIntent(context, kind, dayStartMillis, triggerMillis, offsetMinutes)
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
            if (canExact) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        } catch (_: SecurityException) {
            runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi) }
        }
    }

    /** Batalkan semua tindak lanjut hari ini dan besok (dipanggil saat sakelar dimatikan). */
    fun cancelFollowUps(context: Context, store: SettingsStore) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        for (offsetDays in listOf(0, 1)) {
            val dayStart = ScheduleBuilder.dayStartMillis(
                ScheduleBuilder.addDaysMillis(now, offsetDays, store.timeZone), store,
            )
            val cal = java.util.Calendar.getInstance(store.timeZone).apply { timeInMillis = dayStart }
            val friday = cal.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.FRIDAY
            for (kind in ProgressStore.WAJIB) {
                for (offsetMin in checkOffsetsMinutes(kind, friday).filter { it > 0 }) {
                    val pi = followUpIntent(context, kind, dayStart, dayStart, offsetMin)
                    am.cancel(pi)
                }
            }
        }
        MosqueSampleStore.clearAll(context)
    }

    private fun followUpIntent(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
        triggerMillis: Long,
        offsetMinutes: Int,
    ): PendingIntent {
        val requestCode = (("mosque_" + kind.name + "|" + dayStartMillis + "|" + offsetMinutes).hashCode()
            .toLong().let { kotlin.math.abs(it) } % 1_000_000_000L).toInt()
        val intent = Intent(context, PrayerReceiver::class.java).apply {
            action = ACTION
            data = Uri.parse(
                "sholatku://mosque/${kind.name.lowercase(Locale.US)}/$dayStartMillis/$offsetMinutes"
            )
            putExtra(EXTRA_KIND, kind.name)
            putExtra(EXTRA_DAY_START, dayStartMillis)
            putExtra(EXTRA_TRIGGER, triggerMillis)
            putExtra(EXTRA_OFFSET_MINUTES, offsetMinutes)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /** Notifikasi hening: kabar “terdeteksi di masjid +XP” sebagai umpan balik instan. */
    fun notifyDetected(context: Context, kind: PrayerKind, result: MosqueCheckResult) {
        val mosque = result.mosque ?: return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        AlarmScheduler.ensureChannel(context)
        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val body = buildString {
            if (result.verifiedSamples > 0 || result.xpGained > 0) {
                append("${kind.label} terverifikasi di ${mosque.name}")
            } else {
                append("${kind.label} tercatat di ${mosque.name}")
            }
            if (result.xpGained > 0) append(" \u2022 +${result.xpGained} XP")
            if (result.gemsGained > 0) append(" \u2022 +${result.gemsGained} permata")
        }
        val notification = NotificationCompat.Builder(context, AlarmScheduler.CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle("Terdeteksi di masjid")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setSilent(true)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(mosque.name.hashCode(), notification)
        }
    }
}

/**
 * Penyimpanan sampel GPS per (hari, shalat) agar pemeriksaan otomatis
 * berantai (adzan, +10 mnt, akhir rentang) dan tombol manual dapat
 * menggabungkan sampelnya menjadi verifikasi dua-sampel. Sampel lama
 * dibuang saat terverifikasi atau sakelar deteksi dimatikan.
 */
internal object MosqueSampleStore {
    private const val PREFS = "pengingat_sholat_mosque_samples"
    private const val MAX_STORED = 6

    @Synchronized
    fun record(
        context: Context,
        dayKey: String,
        kind: PrayerKind,
        sample: LocationSample,
    ): List<LocationSample> {
        val prefs = prefs(context)
        val key = sampleKey(dayKey, kind)
        val existing = decode(prefs.getString(key, null))
        val combined = (existing + sample).takeLast(MAX_STORED)
        prefs.edit().putString(key, encode(combined)).apply()
        return combined
    }

    @Synchronized
    fun clear(context: Context, dayKey: String, kind: PrayerKind) {
        prefs(context).edit().remove(sampleKey(dayKey, kind)).apply()
    }

    @Synchronized
    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
    }

    private fun prefs(context: Context) = context.applicationContext
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun sampleKey(dayKey: String, kind: PrayerKind) = "$dayKey|${kind.name}"

    private fun encode(samples: List<LocationSample>): String =
        samples.joinToString("\n") { s ->
            listOf(
                s.fixTimeMs.toString(),
                s.distanceMeters.toString(),
                s.accuracyMeters.toString(),
                if (s.isMock) "1" else "0",
                URLEncoder.encode(s.mosqueName, StandardCharsets.UTF_8.name()),
            ).joinToString(";")
        }

    private fun decode(text: String?): List<LocationSample> {
        if (text.isNullOrBlank()) return emptyList()
        return text.lineSequence().mapNotNull { line ->
            val p = line.split(";")
            if (p.size != 5) return@mapNotNull null
            runCatching {
                LocationSample(
                    fixTimeMs = p[0].toLong(),
                    distanceMeters = p[1].toFloat(),
                    accuracyMeters = p[2].toFloatOrNull() ?: Float.NaN,
                    isMock = p[3] == "1",
                    mosqueName = URLDecoder.decode(p[4], StandardCharsets.UTF_8.name()),
                )
            }.getOrNull()
        }.toList()
    }
}
