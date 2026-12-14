package id.attauhid.sholatku.alarm

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.AmalanInfo
import id.attauhid.sholatku.data.AudioRules
import id.attauhid.sholatku.data.FollowUpRules
import id.attauhid.sholatku.data.NiatRules
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.ReminderKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SessionRules
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.VibrationPatterns
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.location.MosqueCheckResult
import id.attauhid.sholatku.widget.PrayerWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class PrayerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        // ---- Aksi notifikasi (#1): Sudah / Tunda / Saya di masjid ----
        when (action) {
            ACTION_MARK_DONE -> {
                handleMarkDone(context, intent)
                return
            }
            ACTION_SNOOZE -> {
                handleSnoozeTap(context, intent)
                return
            }
            ACTION_SNOOZE_FIRE -> {
                showFromIntent(context, intent, followUp = false)
                return
            }
            ACTION_FOLLOW_UP -> {
                handleFollowUp(context, intent)
                return
            }
            ACTION_AT_MOSQUE -> {
                handleAtMosque(context, intent)
                return
            }
        }

        // Pemeriksaan tindak lanjut deteksi masjid dalam rentang
        // adzan → selesai Ba'diyah (berantai per offset menit).
        if (action == MosqueCheck.ACTION) {
            val kind = intent?.getStringExtra(MosqueCheck.EXTRA_KIND)?.let { name ->
                runCatching { PrayerKind.valueOf(name) }.getOrNull()
            } ?: return
            val dayStart = intent.getLongExtra(MosqueCheck.EXTRA_DAY_START, 0L)
            if (dayStart <= 0L) return
            // Semua offset sudah dijadwalkan sekaligus saat alarm utama; jangan
            // menjadwalkan ulang di sini agar tidak ada alarm ganda.
            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val result = MosqueCheck.checkAtPrayer(context, kind, dayStart)
                    if (result.needsBackgroundPermission) {
                        MosqueCheck.notifyBackgroundPermissionNeeded(context)
                    }
                    if (result.atMosque && result.xpGained > 0) {
                        MosqueCheck.notifyDetected(context, kind, result)
                    }
                } catch (_: Exception) {
                    // Deteksi masjid tidak boleh menggagalkan pengingat shalat.
                } finally {
                    pending.finish()
                }
            }
            return
        }

        val title = intent?.getStringExtra("title") ?: "Waktu Sholat"
        val body = intent?.getStringExtra("body") ?: ""
        val note = intent?.getStringExtra("note") ?: ""
        val id = intent?.getStringExtra("id") ?: title
        val trigger = intent?.getLongExtra("trigger", System.currentTimeMillis()) ?: System.currentTimeMillis()

        AlarmScheduler.ensureChannel(context)
        AlarmScheduler.ensureAdhanChannel(context)
        KhusyukManager.ensureChannel(context)
        val store = SettingsStore(context)
        val kind = MosqueCheck.prayerKindFromReminderId(id)
        val dayStart = ScheduleBuilder.dayStartMillis(trigger, store)
        val dayKey = ProgressStore.dayKey(dayStart, store.timeZone)
        store.recordAlarmFired(if (id == "test_alarm") "Tes alarm" else title)

        // Alarm yatim dari pengaturan lama (kota/metode/ikhtiyat/pre-reminder
        // berubah, atau jadwal sebelum perbaikan pembatalan) tidak boleh
        // berbunyi: hanya tampilkan bila ID dan jam pemicunya masih persis
        // sama dengan jadwal yang dibangun dari pengaturan terkini.
        if (!isCurrentReminder(store, id, trigger)) {
            AlarmScheduler.scheduleAll(context, store)
            PrayerWidgetProvider.updateAll(context)
            return
        }

        // #2 Alarm Subuh membawa kalimat niat malam pengguna sendiri.
        val niatLine = if (kind == PrayerKind.FAJR) {
            store.intentionFor(dayKey)?.let { NiatRules.summary(it) }
        } else {
            null
        }
        val effectiveNote = if (niatLine.isNullOrBlank()) {
            note
        } else {
            "$note\nRencana Anda: $niatLine".trim()
        }

        // Rekaman adzan HANYA untuk shalat wajib tepat waktu (opt-in) — lihat
        // AdhanRules. Bukan adzan syar'i dan tidak menggantikan adzan masjid.
        val wantsAdhan = AdhanRules.shouldPlayAdhan(
            kindExtra = intent?.getStringExtra("kind"),
            reminderId = id,
            adhanEnabled = store.adhanEnabled,
            soundEnabled = store.soundEnabled,
        ) && AudioRules.playsAdzan(store.adzanMode, ReminderKind.WAJIB, kind)
        // Mode Khusyuk: selama sesi aktif, pengingat bukan-wajib dibisukan
        // (tampil senyap di channel khusyuk). Wajib tidak pernah dibisukan.
        val khusyukSuppress = KhusyukRules.shouldSuppressReminder(
            kindExtra = intent?.getStringExtra("kind"),
            reminderId = id,
            khusyukActive = store.isKhusyukActive(),
        )

        var adhanHandled = false
        if (wantsAdhan) {
            try {
                ContextCompat.startForegroundService(
                    context,
                    AdhanService.playIntent(context, title, body, effectiveNote, id, trigger),
                )
                adhanHandled = true
            } catch (_: Exception) {
                // Android menolak start foreground dari latar belakang pada
                // sebagian versi: jatuh ke notifikasi channel adzan di bawah.
                adhanHandled = false
            }
        }

        if (!adhanHandled) {
            showPrayerNotification(
                context = context, store = store, id = id, title = title, body = body,
                note = effectiveNote, kind = kind, dayKey = dayKey, dayStart = dayStart,
                trigger = trigger, snoozeCount = 0, followUp = false,
                channelId = when {
                    khusyukSuppress -> KhusyukManager.CHANNEL_ID
                    wantsAdhan -> AlarmScheduler.CHANNEL_ID_ADHAN
                    intent?.getStringExtra("kind") == "SUNNAH" -> AlarmScheduler.CHANNEL_SUNNAH
                    intent?.getStringExtra("kind") == "PRE_WAJIB" -> AlarmScheduler.CHANNEL_PRE
                    else -> AlarmScheduler.CHANNEL_ID
                },
                khusyukSilent = khusyukSuppress,
                adhanFallback = wantsAdhan,
            )
        }

        // #1 Tindak lanjut otomatis: 15 menit sesudah adzan, bila belum dicatat.
        if (kind != null) {
            scheduleFollowUpAlarm(
                context, kind, dayKey, dayStart, trigger, id, title, body, effectiveNote,
            )
        }

        // Jadwalkan ulang 7 hari ke depan (rolling) dan perbarui widget.
        AlarmScheduler.scheduleAll(context, store)
        PrayerWidgetProvider.updateAll(context)

        // Deteksi masjid pada shalat wajib: periksa sekarang, lalu sekali lagi
        // 10 menit sesudah adzan (setelah iqamah) selama sakelarnya aktif.
        if (kind != null && store.mosqueCheckEnabled) {
            // Jadwalkan semua offset susulan sekarang (idempoten, request code
            // per offset), lalu periksa sekali pada adzan.
            MosqueCheck.scheduleFollowUps(context, kind, dayStart, trigger)
            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val result = MosqueCheck.checkAtPrayer(context, kind, dayStart)
                    if (result.needsBackgroundPermission) {
                        MosqueCheck.notifyBackgroundPermissionNeeded(context)
                    }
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

    // ------------------------------------------------------------ notifikasi

    private fun showPrayerNotification(
        context: Context,
        store: SettingsStore,
        id: String,
        title: String,
        body: String,
        note: String,
        kind: PrayerKind?,
        dayKey: String,
        dayStart: Long,
        trigger: Long,
        snoozeCount: Int,
        followUp: Boolean,
        channelId: String = AlarmScheduler.CHANNEL_ID,
        khusyukSilent: Boolean = false,
        adhanFallback: Boolean = false,
    ) {
        val openIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Channel adzan membawa suara berkas adzan sendiri; khusyuk senyap total.
        val soundUri: Uri? = if (khusyukSilent || adhanFallback) {
            null
        } else if (store.soundEnabled) {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        } else {
            null
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$body\n\n$note".trim()))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .setSound(soundUri)
            .setSilent(khusyukSilent)
            .setVibrate(
                if (store.vibrateEnabled && !khusyukSilent) {
                    VibrationPatterns.patternFor(store.vibrationLevel, isWajib = kind != null)
                } else null
            )

        if (kind != null) {
            builder.addAction(
                R.drawable.ic_stat_prayer, "Sudah shalat",
                actionIntent(context, ACTION_MARK_DONE, id, title, body, note, kind, dayKey, dayStart, trigger, snoozeCount),
            )
            if (FollowUpRules.canSnooze(snoozeCount)) {
                builder.addAction(
                    R.drawable.ic_stat_prayer, "Tunda ${FollowUpRules.SNOOZE_MINUTES} mnt",
                    actionIntent(context, ACTION_SNOOZE, id, title, body, note, kind, dayKey, dayStart, trigger, snoozeCount),
                )
            }
            if (followUp) {
                builder.addAction(
                    R.drawable.ic_stat_prayer, "Saya di masjid",
                    actionIntent(context, ACTION_AT_MOSQUE, id, title, body, note, kind, dayKey, dayStart, trigger, snoozeCount),
                )
            }
        }

        val nm = context.getSystemService(NotificationManager::class.java)
        runCatching { nm?.notify(id.hashCode(), builder.build()) }
    }

    /** Tampilkan ulang pengingat dari intent tunda/tindak lanjut (extras sama). */
    private fun showFromIntent(context: Context, intent: Intent, followUp: Boolean) {
        val store = SettingsStore(context)
        val id = intent.getStringExtra(EXTRA_ID) ?: "waktu_sholat"
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Waktu Sholat"
        val body = intent.getStringExtra(EXTRA_BODY) ?: ""
        val note = intent.getStringExtra(EXTRA_NOTE) ?: ""
        val kind = intent.getStringExtra(EXTRA_KIND)?.let {
            runCatching { PrayerKind.valueOf(it) }.getOrNull()
        }
        val dayStart = intent.getLongExtra(EXTRA_DAY_START, 0L)
        val dayKey = intent.getStringExtra(EXTRA_DAY_KEY) ?: ""
        val trigger = intent.getLongExtra(EXTRA_TRIGGER, System.currentTimeMillis())
        val snoozeCount = intent.getIntExtra(EXTRA_SNOOZE_COUNT, 0)
        AlarmScheduler.ensureChannel(context)
        showPrayerNotification(
            context, store, id,
            title = if (followUp && kind != null) "Sudah shalat ${kind.label}?" else title,
            body = body, note = note, kind = kind, dayKey = dayKey, dayStart = dayStart,
            trigger = trigger, snoozeCount = snoozeCount, followUp = followUp,
        )
    }

    // -------------------------------------------------------------- aksi

    private fun handleMarkDone(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(EXTRA_KIND)?.let {
            runCatching { PrayerKind.valueOf(it) }.getOrNull()
        } ?: return
        val dayKey = intent.getStringExtra(EXTRA_DAY_KEY) ?: ""
        val dayStart = intent.getLongExtra(EXTRA_DAY_START, 0L)
        val id = intent.getStringExtra(EXTRA_ID) ?: ""
        if (dayKey.isBlank()) return

        val store = SettingsStore(context)
        val progress = ProgressStore(context)
        val gained = progress.recordManualPrayer(dayKey, kind)
        val isFriday = isFridayAt(store, dayStart)
        progress.syncGemsFromXp(dayKey, kind.name, progress.xpFor(dayKey, kind), if (isFriday) 2 else 1)

        cancelNotification(context, id)
        cancelFollowUpAlarm(context, kind, dayKey)
        PrayerWidgetProvider.updateAll(context)

        val suggestion = SessionRules.suggestedAfterPrayer(kind).firstOrNull()
            ?.let { AmalanInfo.byId(it)?.title }
        val text = buildString {
            append("${kind.label} tercatat. Alhamdulillah.")
            if (gained > 0) append(" +$gained XP.")
            if (suggestion != null) append(" Lanjutkan: $suggestion — buka Beranda untuk sesi 1 menit.")
        }
        showSilent(context, store, "done_$id", "Alhamdulillah", text)
    }

    private fun handleSnoozeTap(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(EXTRA_KIND)?.let {
            runCatching { PrayerKind.valueOf(it) }.getOrNull()
        }
        val dayKey = intent.getStringExtra(EXTRA_DAY_KEY) ?: ""
        val id = intent.getStringExtra(EXTRA_ID) ?: ""
        val snoozeCount = intent.getIntExtra(EXTRA_SNOOZE_COUNT, 0)

        if (!FollowUpRules.canSnooze(snoozeCount)) {
            // Tombol tunda seharusnya sudah disembunyikan; tampilkan tanpa tunda.
            showFromIntent(context, intent, followUp = false)
            return
        }
        val at = System.currentTimeMillis() + FollowUpRules.SNOOZE_MINUTES * 60_000L
        val fireIntent = Intent(context, PrayerReceiver::class.java).apply {
            this.action = ACTION_SNOOZE_FIRE
            data = Uri.parse("sholatku://snooze_fire/$id/${snoozeCount + 1}")
            putAllActionExtras(intent, snoozeCount + 1)
        }
        val pi = PendingIntent.getBroadcast(
            context, fireIntent.data.hashCode(), fireIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        scheduleOneShot(context, at, pi)

        if (kind != null && dayKey.isNotBlank()) cancelFollowUpAlarm(context, kind, dayKey)
        cancelNotification(context, id)
    }

    private fun handleFollowUp(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(EXTRA_KIND)?.let {
            runCatching { PrayerKind.valueOf(it) }.getOrNull()
        } ?: return
        val dayKey = intent.getStringExtra(EXTRA_DAY_KEY) ?: ""
        if (dayKey.isBlank()) return
        val progress = ProgressStore(context)
        if (!FollowUpRules.shouldShowFollowUp(progress.isDone(dayKey, kind))) return

        val store = SettingsStore(context)
        AlarmScheduler.ensureChannel(context)
        val id = intent.getStringExtra(EXTRA_ID) ?: ""
        val body = "${FollowUpRules.FOLLOW_UP_MINUTES} menit sejak adzan ${kind.label}. " +
            "Ketuk “Sudah shalat” bila sudah, atau “Saya di masjid” bila sedang di masjid."
        showPrayerNotification(
            context = context, store = store, id = id,
            title = "Sudah shalat ${kind.label}?",
            body = body,
            note = intent.getStringExtra(EXTRA_NOTE) ?: "",
            kind = kind, dayKey = dayKey,
            dayStart = intent.getLongExtra(EXTRA_DAY_START, 0L),
            trigger = intent.getLongExtra(EXTRA_TRIGGER, System.currentTimeMillis()),
            snoozeCount = 0, followUp = true,
        )
    }

    private fun handleAtMosque(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(EXTRA_KIND)?.let {
            runCatching { PrayerKind.valueOf(it) }.getOrNull()
        } ?: return
        val dayKey = intent.getStringExtra(EXTRA_DAY_KEY) ?: ""
        val dayStart = intent.getLongExtra(EXTRA_DAY_START, 0L)
        val id = intent.getStringExtra(EXTRA_ID) ?: ""
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = SettingsStore(context)
                val result: MosqueCheckResult = if (store.mosqueCheckEnabled) {
                    MosqueCheck.checkAtPrayer(context, kind, dayStart, manualLocation = true)
                } else {
                    MosqueCheckResult(
                        message = "Deteksi masjid nonaktif. Bila sudah shalat, ketuk “Sudah shalat”.",
                    )
                }
                if (result.atMosque) {
                    val progress = ProgressStore(context)
                    val isFriday = isFridayAt(store, dayStart)
                    if (dayKey.isNotBlank()) {
                        progress.syncGemsFromXp(
                            dayKey, kind.name, progress.xpFor(dayKey, kind), if (isFriday) 2 else 1,
                        )
                    }
                    cancelNotification(context, id)
                    if (dayKey.isNotBlank()) cancelFollowUpAlarm(context, kind, dayKey)
                    PrayerWidgetProvider.updateAll(context)
                    MosqueCheck.notifyDetected(context, kind, result)
                } else {
                    showSilent(
                        context, store, "mosque_$id", "Belum terdeteksi di masjid",
                        result.message.ifBlank {
                            "Bila sudah shalat, catat dengan tombol “Sudah shalat”."
                        },
                    )
                    // Tampilkan kembali pengingat susulan dengan tombol Sudah.
                    showFromIntent(context, intent, followUp = true)
                }
            } catch (_: Exception) {
                // Abaikan: pengguna tetap bisa mencatat manual dari Beranda.
            } finally {
                pending.finish()
            }
        }
    }

    // ---------------------------------------------------------- penjadwalan

    private fun scheduleFollowUpAlarm(
        context: Context,
        kind: PrayerKind,
        dayKey: String,
        dayStart: Long,
        trigger: Long,
        id: String,
        title: String,
        body: String,
        note: String,
    ) {
        val at = trigger + FollowUpRules.FOLLOW_UP_MINUTES * 60_000L
        val intent = Intent(context, PrayerReceiver::class.java).apply {
            action = ACTION_FOLLOW_UP
            data = followUpUri(kind, dayKey)
            putExtra(EXTRA_ID, id)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTE, note)
            putExtra(EXTRA_KIND, kind.name)
            putExtra(EXTRA_DAY_KEY, dayKey)
            putExtra(EXTRA_DAY_START, dayStart)
            putExtra(EXTRA_TRIGGER, trigger)
            putExtra(EXTRA_SNOOZE_COUNT, 0)
        }
        val pi = PendingIntent.getBroadcast(
            context, intent.data.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        scheduleOneShot(context, at, pi)
    }

    private fun cancelFollowUpAlarm(context: Context, kind: PrayerKind, dayKey: String) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, PrayerReceiver::class.java).apply {
            action = ACTION_FOLLOW_UP
            data = followUpUri(kind, dayKey)
        }
        val pi = PendingIntent.getBroadcast(
            context, intent.data.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        am.cancel(pi)
        pi.cancel()
    }

    private fun followUpUri(kind: PrayerKind, dayKey: String): Uri =
        Uri.parse("sholatku://followup/${kind.name.lowercase(Locale.US)}/$dayKey")

    private fun scheduleOneShot(context: Context, atMillis: Long, pi: PendingIntent) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val at = atMillis.coerceAtLeast(System.currentTimeMillis() + 5_000L)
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

    // -------------------------------------------------------------- pembantu

    private fun actionIntent(
        context: Context,
        action: String,
        id: String,
        title: String,
        body: String,
        note: String,
        kind: PrayerKind,
        dayKey: String,
        dayStart: Long,
        trigger: Long,
        snoozeCount: Int,
    ): PendingIntent {
        // Judul/body/note asli ikut agar notifikasi tunda berikutnya utuh.
        val intent = Intent(context, PrayerReceiver::class.java).apply {
            this.action = action
            data = Uri.parse("sholatku://$action/$id/$dayKey/${kind.name}")
            putExtra(EXTRA_ID, id)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTE, note)
            putExtra(EXTRA_KIND, kind.name)
            putExtra(EXTRA_DAY_KEY, dayKey)
            putExtra(EXTRA_DAY_START, dayStart)
            putExtra(EXTRA_TRIGGER, trigger)
            putExtra(EXTRA_SNOOZE_COUNT, snoozeCount)
        }
        return PendingIntent.getBroadcast(
            context, intent.data.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun Intent.putAllActionExtras(source: Intent, snoozeCount: Int) {
        listOf(EXTRA_ID, EXTRA_TITLE, EXTRA_BODY, EXTRA_NOTE, EXTRA_KIND, EXTRA_DAY_KEY)
            .forEach { key -> source.getStringExtra(key)?.let { putExtra(key, it) } }
        putExtra(EXTRA_DAY_START, source.getLongExtra(EXTRA_DAY_START, 0L))
        putExtra(EXTRA_TRIGGER, source.getLongExtra(EXTRA_TRIGGER, System.currentTimeMillis()))
        putExtra(EXTRA_SNOOZE_COUNT, snoozeCount)
    }

    private fun cancelNotification(context: Context, id: String) {
        if (id.isBlank()) return
        val nm = context.getSystemService(NotificationManager::class.java)
        runCatching { nm?.cancel(id.hashCode()) }
    }

    private fun showSilent(context: Context, store: SettingsStore, key: String, title: String, text: String) {
        AlarmScheduler.ensureChannel(context)
        val openIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, AlarmScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSilent(true)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        val nm = context.getSystemService(NotificationManager::class.java)
        runCatching { nm?.notify(key.hashCode(), notification) }
    }

    private fun isFridayAt(store: SettingsStore, dayStart: Long): Boolean =
        Calendar.getInstance(store.timeZone).apply { timeInMillis = dayStart }
            .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

    companion object {
        const val ACTION_MARK_DONE = "id.attauhid.sholatku.MARK_DONE"
        const val ACTION_SNOOZE = "id.attauhid.sholatku.SNOOZE"
        const val ACTION_SNOOZE_FIRE = "id.attauhid.sholatku.SNOOZE_FIRE"
        const val ACTION_FOLLOW_UP = "id.attauhid.sholatku.FOLLOW_UP"
        const val ACTION_AT_MOSQUE = "id.attauhid.sholatku.AT_MOSQUE"

        const val EXTRA_ID = "reminder_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_NOTE = "extra_note"
        const val EXTRA_KIND = "extra_kind"
        const val EXTRA_DAY_KEY = "extra_day_key"
        const val EXTRA_DAY_START = "extra_day_start"
        const val EXTRA_TRIGGER = "extra_trigger"
        const val EXTRA_SNOOZE_COUNT = "extra_snooze_count"
    }

    private fun isCurrentReminder(store: SettingsStore, id: String, trigger: Long): Boolean {
        val candidates = listOf(-1, 0, 1).flatMap { offset ->
            runCatching {
                ScheduleBuilder.buildForDay(
                    store,
                    ScheduleBuilder.addDaysMillis(trigger, offset, store.timeZone),
                )
            }.getOrDefault(emptyList())
        }
        return candidates.any { (it.id == id || it.legacyId == id) && it.triggerMillis == trigger }
    }
}
