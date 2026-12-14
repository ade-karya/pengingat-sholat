package id.attauhid.sholatku.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore

object AlarmScheduler {
    const val CHANNEL_ID = "waktu_sholat"

    /** Kanal hening untuk kabar deteksi masjid & izin (bukan bunyi alarm). */
    const val CHANNEL_STATUS = "status_deteksi_masjid"

    const val ACTION_PRAYER = "id.attauhid.sholatku.PRAYER_TIME"

    fun ensureStatusChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL_STATUS) == null) {
            val channel = NotificationChannel(
                CHANNEL_STATUS, "Kabar deteksi masjid (hening)", NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Bukan pengingat shalat: hanya kabar deteksi masjid dan izin lokasi"
                setSound(null, null)
                enableVibration(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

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

    private fun pendingIntent(context: Context, reminderId: String, title: String, body: String, note: String, trigger: Long, requestCode: Int): PendingIntent {
        val intent = Intent(context, PrayerReceiver::class.java).apply {
            action = ACTION_PRAYER
            data = Uri.parse("sholatku://reminder/$requestCode")
            putExtra("id", reminderId)
            putExtra("title", title)
            putExtra("body", body)
            putExtra("note", note)
            putExtra("trigger", trigger)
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
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) am.canScheduleExactAlarms() else true

        // 1) Batalkan alarm lama untuk semua kemungkinan pengingat.
        for (d in 0..daysAhead) {
            val day = now + d * 86400000L
            val possible = ScheduleBuilder.buildForDay(store, day, forceIncludeAll = true)
            for (r in possible) {
                val pi = pendingIntent(context, r.id, r.title, r.body, r.note, r.triggerMillis, r.requestCode)
                am.cancel(pi)
                pi.cancel()
            }
        }

        // 2) Jadwalkan alarm baru (hanya yang masa depan & aktif).
        for (d in 0..daysAhead) {
            val day = now + d * 86400000L
            val reminders = ScheduleBuilder.buildForDay(store, day)
            for (r in reminders) {
                if (r.triggerMillis <= now + 5000L) continue
                val pi = pendingIntent(context, r.id, r.title, r.body, r.note, r.triggerMillis, r.requestCode)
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
    }
}
