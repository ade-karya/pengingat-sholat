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
import id.attauhid.sholatku.data.ReminderKind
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

    /** Nama channel wajib lama (alias CHANNEL_ID) — dipertahankan untuk pemanggil canyon. */
    const val CHANNEL_WAJIB = CHANNEL_ID

    /** Channel sunnah/persiapan terpisah (v1.7 canyon): pengguna dapat mengatur bunyinya sendiri di Pengaturan sistem. */
    const val CHANNEL_SUNNAH = "pengingat_sunnah"
    const val CHANNEL_PRE = "persiapan_sholat"

    /** Channel status deteksi masjid (hening) — dipakai MosqueCheck.notifyDetected. */
    const val CHANNEL_STATUS = "status_masjid"

    const val ACTION_PRAYER = "id.attauhid.sholatku.PRAYER_TIME"

    const val EXTRA_PRAYER_KIND = "prayerKind"
    const val EXTRA_DAY_KEY = "dayKey"
    const val EXTRA_REMINDER_KIND = "reminderKind"
    const val EXTRA_IS_TEST = "isTest"
    const val EXTRA_SNOOZE_COUNT = "snoozeCount"

    fun channelIdFor(kind: ReminderKind): String = when (kind) {
        ReminderKind.WAJIB -> CHANNEL_ID_ADHAN
        ReminderKind.SUNNAH -> CHANNEL_SUNNAH
        ReminderKind.PRE_WAJIB -> CHANNEL_PRE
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
        ensureExtraChannels(context)
    }

    /** Buat channel sunnah/persiapan/status bila belum ada — tidak pernah menghapus channel yang ada. */
    fun ensureExtraChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        fun create(id: String, name: String, importance: Int, sound: Uri?, vibrate: Boolean, desc: String) {
            if (nm.getNotificationChannel(id) != null) return
            val channel = NotificationChannel(id, name, importance).apply {
                description = desc
                enableVibration(vibrate)
                if (sound != null) {
                    setSound(
                        sound,
                        android.media.AudioAttributes.Builder()
                            .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                } else {
                    setSound(null, null)
                }
            }
            nm.createNotificationChannel(channel)
        }
        val notifSound = android.media.RingtoneManager.getDefaultUri(
            android.media.RingtoneManager.TYPE_NOTIFICATION
        )
        create(
            CHANNEL_SUNNAH, "Pengingat Shalat Sunnah", NotificationManager.IMPORTANCE_HIGH,
            notifSound, true, "Rawatib, Dhuha, Tahajjud, Witir, Tarawih",
        )
        create(
            CHANNEL_PRE, "Persiapan Shalat", NotificationManager.IMPORTANCE_DEFAULT,
            notifSound, true, "Pengingat beberapa menit sebelum masuk waktu wajib",
        )
        create(
            CHANNEL_STATUS, "Status Masjid", NotificationManager.IMPORTANCE_DEFAULT,
            null, false, "Kabar deteksi masjid (hening)",
        )
    }

    /** Semua channel aplikasi: utama (dikelola toggle suara/getar), adzan, sunnah, persiapan, status. */
    fun ensureChannels(context: Context) {
        ensureChannel(context)
        ensureAdhanChannel(context)
        ensureExtraChannels(context)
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

    private fun pendingIntent(
        context: Context,
        reminderId: String,
        title: String,
        body: String,
        note: String,
        trigger: Long,
        requestCode: Int,
        prayerKindName: String? = null,
        dayKey: String = "",
        reminderKindName: String = "",
        isTest: Boolean = false,
        snoozeCount: Int = 0,
    ): PendingIntent {
        val intent = Intent(context, PrayerReceiver::class.java).apply {
            action = ACTION_PRAYER
            data = Uri.parse("sholatku://reminder/$requestCode")
            putExtra("id", reminderId)
            putExtra("title", title)
            putExtra("body", body)
            putExtra("note", note)
            putExtra("trigger", trigger)
            // "kind" dibaca AdhanRules/KhusyukRules di receiver; EXTRA_* untuk
            // pencatatan bukti (receiver lain & pemeriksaan) yang membutuhkannya.
            putExtra("kind", reminderKindName)
            putExtra(EXTRA_PRAYER_KIND, prayerKindName)
            putExtra(EXTRA_DAY_KEY, dayKey)
            putExtra(EXTRA_REMINDER_KIND, reminderKindName)
            putExtra(EXTRA_IS_TEST, isTest)
            putExtra(EXTRA_SNOOZE_COUNT, snoozeCount)
        }
        return PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun setAlarm(context: Context, at: Long, pi: PendingIntent) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) am.canScheduleExactAlarms() else true
        try {
            if (canExact) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                setAlarmClock(am, context, at, pi)
            }
        } catch (_: SecurityException) {
            setAlarmClock(am, context, at, pi)
        }
    }

    private fun setAlarmClock(am: AlarmManager, context: Context, at: Long, pi: PendingIntent) {
        val showIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        am.setAlarmClock(AlarmManager.AlarmClockInfo(at, showIntent), pi)
    }

    /** Jadwalkan satu pengingat sekali jalan (dipakai tes alarm & tunda notifikasi). */
    fun scheduleOneOff(
        context: Context,
        reminderId: String,
        title: String,
        body: String,
        note: String,
        triggerMillis: Long,
        reminderKind: ReminderKind = ReminderKind.PRE_WAJIB,
        prayerKindName: String? = null,
        dayKey: String = "",
        isTest: Boolean = false,
        snoozeCount: Int = 0,
    ) {
        ensureChannels(context)
        val requestCode = kotlin.math.abs(
            (reminderId + "|" + triggerMillis).hashCode().toLong(),
        ).toInt() % 1_000_000_000
        val pi = pendingIntent(
            context, reminderId, title, body, note, triggerMillis, requestCode,
            prayerKindName, dayKey, reminderKind.name, isTest, snoozeCount,
        )
        setAlarm(context, triggerMillis, pi)
    }

    /** Tes 10 detik dari Pusat Kesehatan Pengingat. */
    fun scheduleTest(context: Context, delayMillis: Long = 10_000L) {
        val at = System.currentTimeMillis() + delayMillis
        scheduleOneOff(
            context = context,
            reminderId = "test_alarm",
            title = "Tes pengingat shalat",
            body = "Bila ini berbunyi, alarm aplikasi bekerja. Buka Pengaturan → Kesehatan Pengingat untuk diagnosis lengkap.",
            note = "Tes ini tidak mencatat shalat apa pun.",
            triggerMillis = at,
            reminderKind = ReminderKind.PRE_WAJIB,
            isTest = true,
        )
    }

    /**
     * Membatalkan semua alarm yang mungkin pernah terjadwal (7 hari ke depan,
     * semua kemungkinan pengingat), lalu menjadwalkan ulang sesuai pengaturan
     * terkini. Dipanggil saat aplikasi dibuka, pengaturan berubah,
     * notifikasi berbunyi, dan setelah perangkat reboot.
     */
    fun scheduleAll(context: Context, store: SettingsStore, daysAhead: Int = 7) {
        ensureChannels(context)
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
                val pi = pendingIntent(
                    context, r.id, r.title, r.body, r.note, r.triggerMillis, r.requestCode,
                    r.prayerKind?.name, r.dayKey, r.kind.name, r.isTest,
                )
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
                val pi = pendingIntent(
                    context, r.id, r.title, r.body, r.note, r.triggerMillis, r.requestCode,
                    r.prayerKind?.name, r.dayKey, r.kind.name, r.isTest,
                )
                setAlarm(context, r.triggerMillis, pi)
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
            at, TEST_REQUEST_CODE, null, "", "SUNNAH", true,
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
