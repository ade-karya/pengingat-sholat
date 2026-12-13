package id.attauhid.sholatku.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.prayerTimesFor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Mode Khusyuk: senyapkan gangguan di sekitar waktu shalat wajib.
 *
 * - Otomatis: alarm start/end dijadwalkan untuk tiap jendela shalat wajib
 *   ([KhusyukRules.windowsForDay]) selama 8 hari, mengikuti pengaturan menit
 *   sebelum/sesudah pengguna.
 * - Bila pengguna memberi akses kebijakan notifikasi (Pengaturan sistem),
 *   sesi mengaktifkan DND prioritas dan memulihkan filter interupsi semula
 *   saat sesi berakhir. Bila tidak, sesi hanya membisukan notifikasi
 *   bukan-wajib dari aplikasi ini sendiri (lihat PrayerReceiver) — tidak ada
 *   yang berubah pada aplikasi lain, dan tidak ada izin yang dipaksakan.
 * - Pengingat shalat wajib tidak pernah dibisukan oleh mode ini.
 */
object KhusyukManager {
    const val CHANNEL_ID = "mode_khusyuk"
    const val ACTION_START = "id.attauhid.sholatku.KHUSYUK_START"
    const val ACTION_END = "id.attauhid.sholatku.KHUSYUK_END"
    const val ACTION_STOP = "id.attauhid.sholatku.KHUSYUK_STOP"

    const val EXTRA_LABEL = "extra_label"
    const val EXTRA_UNTIL = "extra_until"
    const val EXTRA_PRAYER_AT = "extra_prayer_at"

    private const val NOTIFICATION_ID = 7209
    private const val SESSION_END_CODE = 7201
    private const val STOP_CODE = 7203
    private const val OPEN_CODE = 7204

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Mode Khusyuk", NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Status Mode Khusyuk — pengingat bukan-wajib dibisukan selama sesi aktif"
                setSound(null, null)
                enableVibration(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    /** (Batalkan ulang lalu) jadwalkan alarm start/end semua jendela bila diaktifkan. */
    fun scheduleAll(context: Context, store: SettingsStore) {
        ensureChannel(context)
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()

        for (d in 0..7) {
            val dayStart = ScheduleBuilder.dayStartMillis(now + d * 86_400_000L, store)
            val cal = Calendar.getInstance(store.timeZone).apply { timeInMillis = dayStart }
            val isFriday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val times = store.prayerTimesFor(dayStart)
            val windows = KhusyukRules.windowsForDay(
                times, store.khusyukMinutesBefore, store.khusyukMinutesAfter, isFriday,
            )
            for (w in windows) {
                val startPi = windowIntent(context, ACTION_START, w, true)
                val endPi = windowIntent(context, ACTION_END, w, false)
                am.cancel(startPi); am.cancel(endPi)
                if (!store.khusyukEnabled) continue
                if (w.start > now + 5_000L) setAlarm(am, canExact, w.start, startPi)
                if (w.end > now + 5_000L) setAlarm(am, canExact, w.end, endPi)
            }
        }
        if (!store.khusyukEnabled) {
            cancelSessionEnd(context, am)
            if (store.isKhusyukActive()) endSession(context)
        }
    }

    /** Mulai sesi hingga [until]. Filter interupsi semula disimpan hanya sekali. */
    fun startSession(context: Context, label: String, untilMillis: Long) {
        ensureChannel(context)
        val store = SettingsStore(context)
        val nm = context.getSystemService(NotificationManager::class.java)

        val policyGranted = runCatching { nm?.isNotificationPolicyAccessGranted() == true }
            .getOrDefault(false)
        var previous = store.khusyukPreviousFilter()
        if (policyGranted && nm != null) {
            if (previous == -1) {
                previous = runCatching { nm.currentInterruptionFilter }.getOrDefault(-1)
            }
            runCatching {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            }
        }
        store.setKhusyukSession(untilMillis, previous)
        scheduleSessionEnd(context, untilMillis)
        postOngoing(context, store, label, untilMillis, policyGranted)
    }

    /** Sesi manual dari tombol UI: hingga sesudah shalat wajib berikutnya. */
    fun startManualSession(context: Context): Long {
        val store = SettingsStore(context)
        val now = System.currentTimeMillis()
        val todayStart = ScheduleBuilder.dayStartMillis(now, store)
        val prayers = mutableListOf<Pair<String, Long>>()
        for (offset in listOf(0L, 86_400_000L)) {
            val dayStart = todayStart + offset
            val cal = Calendar.getInstance(store.timeZone).apply { timeInMillis = dayStart }
            val isFriday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val times = store.prayerTimesFor(dayStart)
            val dayPrayers: List<Pair<PrayerKind, Long>> = listOf(
                PrayerKind.FAJR to times.fajr,
                PrayerKind.DHUHR to times.dhuhr,
                PrayerKind.ASR to times.asr,
                PrayerKind.MAGHRIB to times.maghrib,
                PrayerKind.ISHA to times.isha,
            )
            for ((kind, at) in dayPrayers) {
                val label = if (kind == PrayerKind.DHUHR && isFriday) "Jumat" else kind.label
                prayers += label to at
            }
        }
        val (label, until) = KhusyukRules.manualSession(prayers, now, store.khusyukMinutesAfter)
            ?: ("Sesi manual" to now + 30 * 60_000L)
        startSession(context, label, until)
        return until
    }

    /** Akhiri sesi: pulihkan filter interupsi semula (bila pernah diubah), hapus notifikasi. */
    fun endSession(context: Context) {
        val store = SettingsStore(context)
        val nm = context.getSystemService(NotificationManager::class.java)
        val previous = store.khusyukPreviousFilter()
        val policyGranted = runCatching { nm?.isNotificationPolicyAccessGranted() == true }
            .getOrDefault(false)
        if (policyGranted && nm != null && previous != -1) {
            runCatching { nm.setInterruptionFilter(previous) }
        }
        store.clearKhusyukSession()
        nm?.cancel(NOTIFICATION_ID)
        val am = context.getSystemService(AlarmManager::class.java)
        if (am != null) cancelSessionEnd(context, am)
    }

    private fun postOngoing(
        context: Context,
        store: SettingsStore,
        label: String,
        untilMillis: Long,
        policyGranted: Boolean,
    ) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val fmt = SimpleDateFormat("HH:mm", Locale("id", "ID")).apply { timeZone = store.timeZone }
        val untilText = fmt.format(Date(untilMillis))
        val detail = if (policyGranted) {
            "DND prioritas aktif hingga $untilText"
        } else {
            "Hingga $untilText — DND sistem belum diizinkan, hanya notifikasi aplikasi ini yang dibisukan"
        }
        val openPi = PendingIntent.getActivity(
            context, OPEN_CODE,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopPi = PendingIntent.getBroadcast(
            context, STOP_CODE,
            Intent(context, KhusyukReceiver::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle("Mode Khusyuk aktif — $label")
            .setContentText(detail)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "$detail.\nPengingat shalat wajib tetap berbunyi. Ketuk untuk membuka aplikasi."
            ))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openPi)
            .addAction(0, "Akhiri sekarang", stopPi)
            .build()
        runCatching { nm.notify(NOTIFICATION_ID, notification) }
    }

    private fun windowIntent(context: Context, action: String, w: KhusyukWindow, isStart: Boolean): PendingIntent {
        val tag = "khusyuk_${if (isStart) "start" else "end"}|${w.label}|${w.prayerAt}"
        val code = (tag.hashCode().toLong().let { kotlin.math.abs(it) } % 1_000_000_000L).toInt()
        val intent = Intent(context, KhusyukReceiver::class.java).apply {
            this.action = action
            data = Uri.parse("sholatku://khusyuk/$tag")
            putExtra(EXTRA_LABEL, w.label)
            putExtra(EXTRA_PRAYER_AT, w.prayerAt)
            putExtra(EXTRA_UNTIL, if (isStart) w.end else w.end)
        }
        return PendingIntent.getBroadcast(
            context, code, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun sessionEndIntent(context: Context, untilMillis: Long): PendingIntent {
        val intent = Intent(context, KhusyukReceiver::class.java).apply {
            action = ACTION_END
            data = Uri.parse("sholatku://khusyuk/session-end")
            putExtra(EXTRA_UNTIL, untilMillis)
        }
        return PendingIntent.getBroadcast(
            context, SESSION_END_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun scheduleSessionEnd(context: Context, untilMillis: Long) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
        if (untilMillis > System.currentTimeMillis() + 5_000L) {
            setAlarm(am, canExact, untilMillis, sessionEndIntent(context, untilMillis))
        }
    }

    private fun cancelSessionEnd(context: Context, am: AlarmManager) {
        runCatching { am.cancel(sessionEndIntent(context, 0L)) }
    }

    private fun setAlarm(am: AlarmManager, canExact: Boolean, at: Long, pi: PendingIntent) {
        try {
            if (canExact) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        } catch (_: SecurityException) {
            runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi) }
        }
    }
}
