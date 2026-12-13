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
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore

object AlarmScheduler {
    const val CHANNEL_ID = "waktu_sholat"

    /**
     * Channel khusus jalur rekaman adzan (hanya pengingat shalat wajib).
     * Suaranya adalah berkas adzan bawaan/kustom — hanya dipakai bila service
     * pengingat adzan gagal dimulai di latar belakang; bila service berjalan,
     * audio diputar MediaPlayer dan channel ini senyap berisi notifikasinya.
     */
    const val CHANNEL_ID_ADHAN = "waktu_sholat_adhan"
    const val ACTION_PRAYER = "id.attauhid.sholatku.PRAYER_TIME"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        // Hormati toggle suara/getar pengguna: bila berbeda dengan channel lama, buat ulang.
        val prefs = context.getSharedPreferences("pengingat_sholat", Context.MODE_PRIVATE)
        val soundOn = prefs.getBoolean("sound", true)
        val vibrateOn = prefs.getBoolean("vibrate", true)
        val desiredSound: Uri? = if (soundOn)
            android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION) else null
        val existing = nm.getNotificationChannel(CHANNEL_ID)
        val soundMatches = (existing?.sound == null && desiredSound == null) ||
            (existing?.sound != null && desiredSound != null)
        if (existing != null && (!soundMatches || existing.shouldVibrate() != vibrateOn)) {
            nm.deleteNotificationChannel(CHANNEL_ID)
        }
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Waktu Sholat & Sunnah", NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Pengingat masuk waktu shalat wajib dan sunnah"
                enableVibration(vibrateOn)
                if (desiredSound != null) {
                    setSound(desiredSound, android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                } else {
                    setSound(null, null)
                }
            }
            nm.createNotificationChannel(channel)
        }
    }

    /** URI suara channel adzan sesuai pengaturan: berkas kustom pengguna, atau rekaman bawaan aplikasi. */
    fun adhanSoundUri(context: Context): Uri {
        val prefs = context.getSharedPreferences("pengingat_sholat", Context.MODE_PRIVATE)
        val custom = prefs.getString("adhan_custom_uri", null)
        return if (!custom.isNullOrBlank()) {
            runCatching { Uri.parse(custom) }
                .getOrDefault(Uri.parse("android.resource://${context.packageName}/${R.raw.adhan}"))
        } else {
            Uri.parse("android.resource://${context.packageName}/${R.raw.adhan}")
        }
    }

    fun ensureAdhanChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        val prefs = context.getSharedPreferences("pengingat_sholat", Context.MODE_PRIVATE)
        val adhanOn = prefs.getBoolean("adhan", false)
        val soundOn = prefs.getBoolean("sound", true)
        val vibrateOn = prefs.getBoolean("vibrate", true)
        val desiredSound: Uri? = if (adhanOn && soundOn) adhanSoundUri(context) else null
        val existing = nm.getNotificationChannel(CHANNEL_ID_ADHAN)
        val soundMatches = existing?.sound?.toString() == desiredSound?.toString()
        if (existing != null && (!soundMatches || existing.shouldVibrate() != vibrateOn)) {
            nm.deleteNotificationChannel(CHANNEL_ID_ADHAN)
        }
        if (nm.getNotificationChannel(CHANNEL_ID_ADHAN) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID_ADHAN, "Pengingat Adzan Rekaman — Shalat Wajib", NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Rekaman adzan sebagai pengingat masuk waktu shalat wajib — bukan adzan syar'i masjid"
                enableVibration(vibrateOn)
                if (desiredSound != null) {
                    setSound(desiredSound, android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build())
                } else {
                    setSound(null, null)
                }
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun pendingIntent(context: Context, reminderId: String, title: String, body: String, note: String, trigger: Long, requestCode: Int, kind: String = ""): PendingIntent {
        val intent = Intent(context, PrayerReceiver::class.java).apply {
            action = ACTION_PRAYER
            data = Uri.parse("sholatku://reminder/$requestCode")
            putExtra("id", reminderId)
            putExtra("title", title)
            putExtra("body", body)
            putExtra("note", note)
            putExtra("trigger", trigger)
            putExtra("kind", kind)
        }
        return PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * Membatalkan semua alarm yang mungkin pernah terjadwal (7 hari ke depan,
     * semua kemungkinan pengingat), lalu menjadwalkan ulang sesuai pengaturan
     * terkini. Dipanggil saat aplikasi dibuka, pengaturan berubah,
     * notifikasi berbunyi, dan setelah perangkat reboot.
     */
    fun scheduleAll(context: Context, store: SettingsStore, daysAhead: Int = 7) {
        ensureChannel(context)
        ensureAdhanChannel(context)
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) am.canScheduleExactAlarms() else true

        // 1) Batalkan alarm lama untuk semua kemungkinan pengingat.
        // Request code stabil (dari ID) membuat pembatalan tetap menemukan
        // alarm lama meskipun jam pemicunya berubah; pending intent formula
        // lama ikut dibatalkan sekali saat migrasi.
        val baseDay = ScheduleBuilder.dayStartMillis(now, store)
        for (d in 0..daysAhead) {
            val day = ScheduleBuilder.addDaysMillis(baseDay, d, store.timeZone)
            val possible = ScheduleBuilder.buildForDay(store, day, forceIncludeAll = true)
            for (r in possible) {
                val pi = pendingIntent(context, r.id, r.title, r.body, r.note, r.triggerMillis, r.requestCode, r.kind.name)
                am.cancel(pi)
                pi.cancel()
                val legacyPi = pendingIntent(
                    context, r.legacyId, r.title, r.body, r.note, r.triggerMillis, r.legacyRequestCode,
                )
                am.cancel(legacyPi)
                legacyPi.cancel()
            }
        }

        // 2) Jadwalkan alarm baru (hanya yang masa depan & aktif).
        for (d in 0..daysAhead) {
            val day = ScheduleBuilder.addDaysMillis(baseDay, d, store.timeZone)
            val reminders = ScheduleBuilder.buildForDay(store, day)
            for (r in reminders) {
                if (r.triggerMillis <= now + 5000L) continue
                val pi = pendingIntent(context, r.id, r.title, r.body, r.note, r.triggerMillis, r.requestCode, r.kind.name)
                try {
                    if (canExact) {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, r.triggerMillis, pi)
                    } else {
                        val showIntent = PendingIntent.getActivity(
                            context, 0,
                            Intent(context, MainActivity::class.java),
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        am.setAlarmClock(AlarmManager.AlarmClockInfo(r.triggerMillis, showIntent), pi)
                    }
                } catch (_: SecurityException) {
                    // Fallback: alarm clock (tetap tepat waktu, tampil sebagai alarm sistem)
                    val showIntent = PendingIntent.getActivity(
                        context, 0,
                        Intent(context, MainActivity::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    am.setAlarmClock(AlarmManager.AlarmClockInfo(r.triggerMillis, showIntent), pi)
                }
            }
        }

        // Jendela Mode Khusyuk mengikuti pengaturan & jadwal yang sama.
        KhusyukManager.scheduleAll(context, store)
        // Ubin QS menampilkan shalat berikutnya dari jadwal yang sama.
        id.attauhid.sholatku.widget.PrayerTileService.requestUpdate(context)
    }

    /** Notifikasi tes langsung (memakai channel pengingat biasa, suara mengikuti Pengaturan sistem). */
    fun postTestNotification(context: Context) {
        ensureChannel(context)
        KhusyukManager.ensureChannel(context)
        val openIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle("Tes Pengingat Sholat")
            .setContentText("Notifikasi tes bekerja — suara mengikuti channel “Waktu Sholat & Sunnah”.")
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "Notifikasi tes bekerja. Bila ini tidak berbunyi, periksa Pusat Keandalan Alarm " +
                    "(izin notifikasi, suara channel, dan mode Jangan Ganggu)."
            ))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        context.getSystemService(NotificationManager::class.java)?.notify(TEST_NOTIFICATION_ID, notification)
    }

    /** Alarm tes ±10 detik ke PrayerReceiver (id khusus — tidak memicu adzan/deteksi masjid). */
    fun scheduleTestAlarm(context: Context, delayMs: Long = 10_000L) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val at = System.currentTimeMillis() + delayMs
        val pi = pendingIntent(
            context, "test_alarm",
            "Tes Pengingat Sholat",
            "Alarm tes berbunyi — jalur alarm tepat waktu bekerja.",
            "Ini hanya tes dari Pusat Keandalan Alarm, bukan pengingat shalat.",
            at, TEST_REQUEST_CODE, "SUNNAH",
        )
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) am.canScheduleExactAlarms() else true
        try {
            if (canExact) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                val showIntent = PendingIntent.getActivity(
                    context, 0,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                am.setAlarmClock(AlarmManager.AlarmClockInfo(at, showIntent), pi)
            }
        } catch (_: SecurityException) {
            runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi) }
        }
    }

    private const val TEST_NOTIFICATION_ID = 7110
    private const val TEST_REQUEST_CODE = 888001
}
