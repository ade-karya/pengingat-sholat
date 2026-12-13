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
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.widget.PrayerWidgetProvider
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
    val message: String,
)

/**
 * Deteksi “sedang berada di masjid” pada waktu shalat wajib.
 *
 * Alur: Alarm receiver memanggil [checkAtPrayer] tepat saat adzan, lalu
 * menjadwalkan pemeriksaan berantai pada menit-menit [checkOffsetsMinutes] —
 * dari masuk waktu wajib sampai shalat Badiyah selesai dilaksanakan.
 * Lokasi hanya dibaca satu kali per pemeriksaan:
 * last-known segar (< 10 menit) dipakai langsung, selain itu satu fix GPS
 * dengan batas 8 detik. Tidak ada pelacakan berkesinambungan dan tidak ada
 * lokasi yang disimpan selain nama masjid hasil deteksi pada jurnal harian.
 *
 * Pemeriksaan otomatis hanya bila pengguna mengaktifkan sakelar deteksi masjid
 * dan memberi izin lokasi latar belakang. Tombol manual “Saya di masjid
 * sekarang” memakai izin foreground yang sudah ada.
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
    private const val LAST_KNOWN_FRESH_MS = 10 * 60_000L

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

    /** Pemeriksaan otomatis dari alarm (memerlukan sakelar aktif). */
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
        return check(context, store, kind, dayStartMillis)
    }

    /** Pemeriksaan dari tombol manual di Beranda (izin foreground cukup). */
    suspend fun checkNow(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
    ): MosqueCheckResult {
        val store = SettingsStore(context)
        if (!LocationAutoRefresh.hasLocationPermission(context)) {
            return MosqueCheckResult(message = "Izinkan lokasi terlebih dahulu, lalu ketuk lagi.")
        }
        return check(context, store, kind, dayStartMillis)
    }

    private suspend fun check(
        context: Context,
        store: SettingsStore,
        kind: PrayerKind,
        dayStartMillis: Long,
    ): MosqueCheckResult {
        val location = obtainLocation(context)
            ?: return MosqueCheckResult(
                message = "Lokasi belum tersedia. Pastikan GPS menyala lalu coba lagi.",
            )

        val nearest = MosqueFinder.nearest(context, location.latitude, location.longitude)
            .getOrNull()
            ?: return MosqueCheckResult(
                message = "Masjid terdekat tidak dapat dicari. Periksa internet, atau catat shalat secara manual.",
            )

        val label = kind.label
        if (nearest.distanceMeters > MosqueFinder.AT_MOSQUE_RADIUS_METERS) {
            return MosqueCheckResult(
                nearest = nearest,
                message = "$label: masjid terdekat ${nearest.name} berjarak " +
                    "${MosqueFinder.formatDistance(nearest.distanceMeters)}. " +
                    "Catat shalat secara manual bila sudah menunaikannya.",
            )
        }

        // Instance bersama dengan UI: pencatatan dari latar belakang harus
        // langsung terlihat dan tidak tertimpa dari snapshot lama.
        val progress = ProgressStore.get(context)
        val dayKey = ProgressStore.dayKey(dayStartMillis, store.timeZone)
        val alreadyDone = progress.isDone(dayKey, kind)
        val reward = progress.recordPrayer(dayKey, kind, ProgressStore.XP_MOSQUE, nearest.name)
        val gained = reward.xpGained
        val gems = reward.gemsGained
        val celebrated = reward.celebratedNow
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
                "Masya Allah! $label di ${nearest.name} tercatat ($rewardText, termasuk bonus lengkap hari ini)."
            gained > 0 ->
                "Terdeteksi di ${nearest.name}. $label tercatat ($rewardText)."
            alreadyDone ->
                "Anda sudah tercatat di ${nearest.name} untuk $label. Barakallahu lakum."
            else ->
                "Anda berada di ${nearest.name}. $label tercatat."
        }
        return MosqueCheckResult(
            atMosque = true,
            mosque = nearest,
            nearest = nearest,
            alreadyDone = alreadyDone,
            xpGained = gained,
            gemsGained = gems,
            celebratedNow = celebrated,
            message = message,
        )
    }

    private suspend fun obtainLocation(context: Context): Location? {
        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val now = System.currentTimeMillis()
        // Hanya lokasi segar yang boleh menyatakan “sedang di masjid”. Hasil
        // lama (mis. posisi kemarin di masjid) tidak boleh dipakai sebagai
        // bukti keberadaan sekarang; bila tak ada fix segar, pemeriksaan
        // gagal dengan pesan yang jelas dan pengguna mencatat manual.
        val freshLastKnown = LocationAutoRefresh.bestLastKnown(manager)
            ?.takeIf { now - it.time in 0..LAST_KNOWN_FRESH_MS }
        if (freshLastKnown != null) return freshLastKnown
        return LocationAutoRefresh.getSingleFix(manager, FIX_TIMEOUT_MS)
    }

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
            append("${kind.label} tercatat di ${mosque.name}")
            if (result.xpGained > 0) append(" • +${result.xpGained} XP")
            if (result.gemsGained > 0) append(" • +${result.gemsGained} permata")
        }
        val notification = NotificationCompat.Builder(context, AlarmScheduler.CHANNEL_ID)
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
