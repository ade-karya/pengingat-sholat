package id.attauhid.sholatku.alarm

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.AudioRules
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.ReminderKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.SnoozeRules
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.widget.PrayerWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

class PrayerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            MosqueCheck.ACTION -> {
                handleMosqueFollowUp(context, intent)
                return
            }
            ACTION_MARK_DONE -> {
                handleMarkDone(context, intent)
                return
            }
            ACTION_SNOOZE -> {
                handleSnooze(context, intent)
                return
            }
            ACTION_STOP_ADHAN -> {
                AdhanService.stop(context)
                return
            }
        }
        handleReminder(context, intent)
    }

    // ------------------------------------------------------------- mosque follow-up
    private fun handleMosqueFollowUp(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(MosqueCheck.EXTRA_KIND)?.let { name ->
            runCatching { PrayerKind.valueOf(name) }.getOrNull()
        } ?: return
        val dayStart = intent.getLongExtra(MosqueCheck.EXTRA_DAY_START, 0L)
        val trigger = intent.getLongExtra(MosqueCheck.EXTRA_TRIGGER, dayStart)
        val currentOffset = intent.getIntExtra(MosqueCheck.EXTRA_OFFSET_MINUTES, MosqueCheck.FOLLOW_UP_MINUTES)
        if (dayStart <= 0L) return
        val followStore = SettingsStore(context)
        val cal = java.util.Calendar.getInstance(followStore.timeZone).apply { timeInMillis = dayStart }
        val isFriday = cal.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.FRIDAY
        MosqueCheck.nextOffsetAfter(kind, isFriday, currentOffset)?.let { next ->
            MosqueCheck.scheduleCheck(context, kind, dayStart, trigger, next)
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val result = MosqueCheck.checkAtPrayer(context, kind, dayStart)
                if (result.atMosque && result.xpGained > 0) {
                    MosqueCheck.notifyDetected(context, kind, result)
                }
            } catch (_: Exception) {
                // Deteksi masjid tidak boleh menggagalkan pengingat shalat.
            } finally {
                pending.finish()
            }
        }
    }

    // ------------------------------------------------------------- notification actions
    private fun handleMarkDone(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra("id") ?: ""
        val dayKey = intent.getStringExtra(AlarmScheduler.EXTRA_DAY_KEY) ?: ""
        val kind = intent.getStringExtra(AlarmScheduler.EXTRA_PRAYER_KIND)?.let { name ->
            runCatching { PrayerKind.valueOf(name) }.getOrNull()
        }
        AdhanService.stop(context)
        cancelNotifications(context, reminderId)
        if (kind != null && dayKey.isNotBlank()) {
            val isFriday = runCatching { LocalDate.parse(dayKey).dayOfWeek == DayOfWeek.FRIDAY }
                .getOrDefault(false)
            ProgressStore(context).recordWajib(dayKey, kind, isFriday)
        }
        PrayerWidgetProvider.updateAll(context)
    }

    private fun handleSnooze(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra("id") ?: "snooze"
        val title = intent.getStringExtra("title") ?: "Waktu Sholat"
        val body = intent.getStringExtra("body") ?: ""
        val note = intent.getStringExtra("note") ?: ""
        val trigger = intent.getLongExtra("trigger", System.currentTimeMillis())
        val snoozeCount = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, 0)
        val prayerKindName = intent.getStringExtra(AlarmScheduler.EXTRA_PRAYER_KIND)
        val dayKey = intent.getStringExtra(AlarmScheduler.EXTRA_DAY_KEY) ?: ""
        val reminderKind = intent.getStringExtra(AlarmScheduler.EXTRA_REMINDER_KIND)
            ?.let { runCatching { ReminderKind.valueOf(it) }.getOrNull() } ?: ReminderKind.WAJIB
        val isTest = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_TEST, false)

        AdhanService.stop(context)
        cancelNotifications(context, reminderId)
        // Lepas sufiks tunda sebelumnya agar id dasar tetap stabil.
        val baseId = reminderId.substringBefore("_snooze")
        if (SnoozeRules.canSnooze(snoozeCount)) {
            AlarmScheduler.scheduleOneOff(
                context = context,
                reminderId = "${baseId}_snooze${snoozeCount + 1}",
                title = title,
                body = body,
                note = note,
                triggerMillis = SnoozeRules.nextTrigger(trigger, snoozeCount),
                reminderKind = reminderKind,
                prayerKindName = prayerKindName,
                dayKey = dayKey,
                isTest = isTest,
                snoozeCount = snoozeCount + 1,
            )
        }
    }

    private fun cancelNotifications(context: Context, reminderId: String) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.cancel(reminderId.hashCode())
        nm.cancel(AdhanService.NOTIFICATION_ID)
    }

    // ------------------------------------------------------------- main reminder
    private fun handleReminder(context: Context, intent: Intent?) {
        val title = intent?.getStringExtra("title") ?: "Waktu Sholat"
        val body = intent?.getStringExtra("body") ?: ""
        val note = intent?.getStringExtra("note") ?: ""
        val id = intent?.getStringExtra("id") ?: title
        val trigger = intent?.getLongExtra("trigger", System.currentTimeMillis()) ?: System.currentTimeMillis()
        val prayerKindName = intent?.getStringExtra(AlarmScheduler.EXTRA_PRAYER_KIND)
        val prayerKind = prayerKindName?.let { runCatching { PrayerKind.valueOf(it) }.getOrNull() }
        val dayKey = intent?.getStringExtra(AlarmScheduler.EXTRA_DAY_KEY) ?: ""
        val reminderKind = intent?.getStringExtra(AlarmScheduler.EXTRA_REMINDER_KIND)
            ?.let { runCatching { ReminderKind.valueOf(it) }.getOrNull() } ?: ReminderKind.WAJIB
        val isTest = intent?.getBooleanExtra(AlarmScheduler.EXTRA_IS_TEST, false) ?: false
        val snoozeCount = intent?.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, 0) ?: 0

        AlarmScheduler.ensureChannels(context)
        val store = SettingsStore(context)
        store.recordAlarmFired(if (isTest) "Tes alarm" else title)

        var postedViaService = false
        if (!isTest && reminderKind == ReminderKind.WAJIB && (store.soundEnabled || store.vibrateEnabled)) {
            val playsAdzan = AudioRules.playsAdzan(store.adzanMode, reminderKind, prayerKind)
            postedViaService = AdhanService.start(
                context = context,
                title = title,
                body = body,
                mode = if (playsAdzan) AdhanService.MODE_ADHAN else AdhanService.MODE_SHORT,
                prayerKindName = prayerKindName,
                dayKey = dayKey,
                reminderId = id,
                reminderKindName = reminderKind.name,
                snoozeCount = snoozeCount,
                triggerMillis = trigger,
            )
        }

        if (!postedViaService) {
            val useLegacyChannel = !isTest && reminderKind == ReminderKind.WAJIB && store.soundEnabled
            val channelId = when {
                useLegacyChannel -> AlarmScheduler.CHANNEL_WAJIB
                !isTest && reminderKind == ReminderKind.WAJIB -> AlarmScheduler.CHANNEL_ADZAN
                else -> AlarmScheduler.channelIdFor(reminderKind)
            }
            val soundUri: Uri? = if (useLegacyChannel) {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            } else {
                null
            }
            val notification = buildNotification(
                context = context,
                channelId = channelId,
                title = title,
                body = body,
                note = note,
                trigger = trigger,
                silent = channelId == AlarmScheduler.CHANNEL_ADZAN,
                soundUri = soundUri,
                vibrate = store.vibrateEnabled && reminderKind == ReminderKind.WAJIB && !isTest,
                reminderId = id,
                prayerKindName = prayerKindName,
                dayKey = dayKey,
                reminderKind = reminderKind,
                snoozeCount = snoozeCount,
                isTest = isTest,
            )
            val nm = context.getSystemService(NotificationManager::class.java)
            nm.notify(id.hashCode(), notification)
        }

        // Jadwalkan ulang 7 hari ke depan (rolling) dan perbarui widget.
        AlarmScheduler.scheduleAll(context, store)
        PrayerWidgetProvider.updateAll(context)

        // Deteksi masjid pada shalat wajib (hanya tembakan asli, bukan tunda/tes).
        if (!isTest && snoozeCount == 0) {
            val kind = MosqueCheck.prayerKindFromReminderId(id)
            if (kind != null && store.mosqueCheckEnabled) {
                val dayStart = ScheduleBuilder.dayStartMillis(trigger, store)
                MosqueCheck.scheduleFollowUp(context, kind, dayStart, trigger)
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val result = MosqueCheck.checkAtPrayer(context, kind, dayStart)
                        if (result.atMosque && result.xpGained > 0) {
                            MosqueCheck.notifyDetected(context, kind, result)
                        }
                    } catch (_: Exception) {
                        // Abaikan: pengingat utama sudah terkirim di atas.
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }

    private fun buildNotification(
        context: Context,
        channelId: String,
        title: String,
        body: String,
        note: String,
        trigger: Long,
        silent: Boolean,
        soundUri: Uri?,
        vibrate: Boolean,
        reminderId: String,
        prayerKindName: String?,
        dayKey: String,
        reminderKind: ReminderKind,
        snoozeCount: Int,
        isTest: Boolean,
    ): Notification {
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$body\n\n$note".trim()))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(context))
        if (silent) builder.setSilent(true)
        if (soundUri != null) builder.setSound(soundUri)
        if (vibrate) builder.setVibrate(longArrayOf(0, 250, 150, 250))

        if (!isTest) {
            if (reminderKind == ReminderKind.WAJIB && !prayerKindName.isNullOrBlank() && dayKey.isNotBlank()) {
                builder.addAction(
                    R.drawable.ic_stat_prayer, "Sudah shalat",
                    markDonePendingIntent(context, reminderId, prayerKindName, dayKey),
                )
            }
            if (SnoozeRules.canSnooze(snoozeCount)) {
                builder.addAction(
                    R.drawable.ic_stat_prayer, "Tunda 10 mnt",
                    snoozePendingIntent(
                        context, reminderId, title, body, note,
                        prayerKindName, dayKey, reminderKind, snoozeCount, isTest, trigger,
                    ),
                )
            }
        }
        return builder.build()
    }

    companion object {
        const val ACTION_MARK_DONE = "id.attauhid.sholatku.NOTIF_DONE"
        const val ACTION_SNOOZE = "id.attauhid.sholatku.NOTIF_SNOOZE"
        const val ACTION_STOP_ADHAN = "id.attauhid.sholatku.NOTIF_STOP_ADHAN"

        fun openAppIntent(context: Context): PendingIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        private fun actionIntent(
            context: Context,
            action: String,
            reminderId: String,
            title: String? = null,
            body: String? = null,
            note: String? = null,
            trigger: Long = 0L,
            prayerKindName: String? = null,
            dayKey: String = "",
            reminderKindName: String? = null,
            snoozeCount: Int = 0,
            isTest: Boolean = false,
            salt: Int = 0,
        ): PendingIntent {
            val requestCode = kotlin.math.abs(
                (reminderId.hashCode().toLong() * 31 + salt),
            ).toInt() % 1_000_000_000
            val intent = Intent(context, PrayerReceiver::class.java).apply {
                this.action = action
                data = Uri.parse("sholatku://notif/$action/$requestCode")
                putExtra("id", reminderId)
                if (title != null) putExtra("title", title)
                if (body != null) putExtra("body", body)
                if (note != null) putExtra("note", note)
                putExtra("trigger", trigger)
                putExtra(AlarmScheduler.EXTRA_PRAYER_KIND, prayerKindName)
                putExtra(AlarmScheduler.EXTRA_DAY_KEY, dayKey)
                putExtra(AlarmScheduler.EXTRA_REMINDER_KIND, reminderKindName)
                putExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, snoozeCount)
                putExtra(AlarmScheduler.EXTRA_IS_TEST, isTest)
            }
            return PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        fun markDonePendingIntent(
            context: Context,
            reminderId: String,
            prayerKindName: String,
            dayKey: String,
        ): PendingIntent = actionIntent(
            context, ACTION_MARK_DONE, reminderId,
            prayerKindName = prayerKindName, dayKey = dayKey, salt = 11,
        )

        fun snoozePendingIntent(
            context: Context,
            reminderId: String,
            title: String,
            body: String,
            note: String,
            prayerKindName: String?,
            dayKey: String,
            reminderKind: ReminderKind,
            snoozeCount: Int,
            isTest: Boolean,
            trigger: Long = System.currentTimeMillis(),
        ): PendingIntent = actionIntent(
            context, ACTION_SNOOZE, reminderId,
            title = title, body = body, note = note, trigger = trigger,
            prayerKindName = prayerKindName, dayKey = dayKey,
            reminderKindName = reminderKind.name, snoozeCount = snoozeCount,
            isTest = isTest, salt = 37,
        )
    }
}
