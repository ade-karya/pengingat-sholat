package id.attauhid.sholatku.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.data.ReminderKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore

object AlarmScheduler {
    /** Channel lama (tetap dipakai sebagai fallback bunyi bila service adzan gagal jalan). */
    const val CHANNEL_WAJIB = "waktu_sholat"
    const val CHANNEL_ID = CHANNEL_WAJIB

    /** Adzan wajib berbunyi lewat AdhanService, jadi channel ini sengaja tanpa suara. */
    const val CHANNEL_ADZAN = "adzan_wajib"
    const val CHANNEL_SUNNAH = "pengingat_sunnah"
    const val CHANNEL_PRE = "persiapan_sholat"
    const val CHANNEL_STATUS = "status_masjid"

    const val ACTION_PRAYER = "id.attauhid.sholatku.PRAYER_TIME"
    const val EXTRA_PRAYER_KIND = "prayerKind"
    const val EXTRA_DAY_KEY = "dayKey"
    const val EXTRA_REMINDER_KIND = "reminderKind"
    const val EXTRA_IS_TEST = "isTest"
    const val EXTRA_SNOOZE_COUNT = "snoozeCount"

    fun channelIdFor(kind: ReminderKind): String = when (kind) {
        ReminderKind.WAJIB -> CHANNEL_ADZAN
        ReminderKind.SUNNAH -> CHANNEL_SUNNAH
        ReminderKind.PRE_WAJIB -> CHANNEL_PRE
    }

    /**
     * Buat channel yang belum ada — dan tidak pernah menghapus/membuat ulang
     * channel yang sudah ada. Menghapus channel (perilaku lama) membuang
     * pilihan suara/getar yang sudah diatur pengguna di Pengaturan sistem;
     * sakelar suara/getar di aplikasi kini mengatur bunyi yang diputar
     * AdhanService dan pola getar manual, bukan channel.
     */
    fun ensureChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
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
        create(
            CHANNEL_WAJIB, "Waktu Sholat", NotificationManager.IMPORTANCE_HIGH,
            defaultSound, true, "Cadangan pengingat masuk waktu shalat",
        )
        create(
            CHANNEL_ADZAN, "Adzan Shalat Wajib", NotificationManager.IMPORTANCE_HIGH,
            null, false, "Pengingat lima waktu wajib; bunyi adzan dimainkan layanan adzan",
        )
        create(
            CHANNEL_SUNNAH, "Pengingat Shalat Sunnah", NotificationManager.IMPORTANCE_HIGH,
            defaultSound, true, "Rawatib, Dhuha, Tahajjud, Witir, Tarawih",
        )
        create(
            CHANNEL_PRE, "Persiapan Shalat", NotificationManager.IMPORTANCE_DEFAULT,
            defaultSound, true, "Pengingat beberapa menit sebelum masuk waktu wajib",
        )
        create(
            CHANNEL_STATUS, "Status Masjid", NotificationManager.IMPORTANCE_DEFAULT,
            null, false, "Kabar deteksi masjid (hening)",
        )
    }

    /** Nama lama dipertahankan untuk pemanggil lama. */
    fun ensureChannel(context: Context) = ensureChannels(context)

    private fun reminderIntent(
        context: Context,
        reminderId: String,
        title: String,
        body: String,
        note: String,
        trigger: Long,
        requestCode: Int,
        prayerKindName: String?,
        dayKey: String,
        reminderKindName: String,
        isTest: Boolean,
        snoozeCount: Int,
    ): Intent = Intent(context, PrayerReceiver::class.java).apply {
        action = ACTION_PRAYER
        data = Uri.parse("sholatku://reminder/$requestCode")
        putExtra("id", reminderId)
        putExtra("title", title)
        putExtra("body", body)
        putExtra("note", note)
        putExtra("trigger", trigger)
        putExtra(EXTRA_PRAYER_KIND, prayerKindName)
        putExtra(EXTRA_DAY_KEY, dayKey)
        putExtra(EXTRA_REMINDER_KIND, reminderKindName)
        putExtra(EXTRA_IS_TEST, isTest)
        putExtra(EXTRA_SNOOZE_COUNT, snoozeCount)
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
        reminderKindName: String = ReminderKind.WAJIB.name,
        isTest: Boolean = false,
        snoozeCount: Int = 0,
    ): PendingIntent {
        val intent = reminderIntent(
            context, reminderId, title, body, note, trigger, requestCode,
            prayerKindName, dayKey, reminderKindName, isTest, snoozeCount,
        )
        return PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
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
     * notifikasi berbunyi, perubahan jam/zona waktu, dan setelah reboot.
     */
    fun scheduleAll(context: Context, store: SettingsStore, daysAhead: Int = 7) {
        ensureChannels(context)
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()

        // 1) Batalkan alarm lama untuk semua kemungkinan pengingat.
        for (d in 0..daysAhead) {
            val day = now + d * 86400000L
            val possible = ScheduleBuilder.buildForDay(store, day, forceIncludeAll = true)
            for (r in possible) {
                val pi = pendingIntent(
                    context, r.id, r.title, r.body, r.note, r.triggerMillis, r.requestCode,
                    r.prayerKind?.name, r.dayKey, r.kind.name, r.isTest,
                )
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
                val pi = pendingIntent(
                    context, r.id, r.title, r.body, r.note, r.triggerMillis, r.requestCode,
                    r.prayerKind?.name, r.dayKey, r.kind.name, r.isTest,
                )
                setAlarm(context, r.triggerMillis, pi)
            }
        }
    }
}
