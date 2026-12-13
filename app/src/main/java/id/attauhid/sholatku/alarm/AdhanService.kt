package id.attauhid.sholatku.alarm

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.ReminderKind
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.SnoozeRules

/**
 * Foreground service pemutar adzan (`mediaPlayback`).
 *
 * - Mode adzan: berkas audio pilihan pengguna dari SAF bila ada; bila tidak,
 *   bunyi alarm bawaan perangkat diulangi. Berhenti lewat tombol notifikasi,
 *   aksi “Sudah shalat”, penundaan, atau batas waktu pengaman.
 * - Mode singkat: satu bunyi notifikasi untuk waktu wajib bila mode adzan mati.
 *
 * Sengaja tidak memakai `USE_FULL_SCREEN_INTENT`: notifikasi biasa di kanal
 * adzan sudah cukup, dan aplikasi tidak meminta izin layar-penuh yang sensitif.
 */
class AdhanService : Service() {
    private var player: MediaPlayer? = null
    private var ringtone: Ringtone? = null
    private val handler = Handler(Looper.getMainLooper())
    private var timeout: Runnable? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        val store = SettingsStore(this)
        AlarmScheduler.ensureChannels(this)
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "Waktu Shalat"
        val body = intent?.getStringExtra(EXTRA_BODY) ?: "Saatnya shalat."
        val mode = intent?.getStringExtra(EXTRA_MODE) ?: MODE_SHORT
        val maxMillis = intent?.getLongExtra(EXTRA_MAX_MILLIS, defaultMaxFor(mode))
            ?: defaultMaxFor(mode)
        val prayerKindName = intent?.getStringExtra(AlarmScheduler.EXTRA_PRAYER_KIND)
        val dayKey = intent?.getStringExtra(AlarmScheduler.EXTRA_DAY_KEY) ?: ""
        val reminderId = intent?.getStringExtra(EXTRA_REMINDER_ID) ?: ""
        val reminderKindName = intent?.getStringExtra(AlarmScheduler.EXTRA_REMINDER_KIND)
        val snoozeCount = intent?.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, 0) ?: 0
        val trigger = intent?.getLongExtra(EXTRA_TRIGGER, System.currentTimeMillis()) ?: System.currentTimeMillis()

        startForegroundWithNotification(
            title, body, prayerKindName, dayKey, reminderId, reminderKindName, snoozeCount, trigger,
        )
        if (store.vibrateEnabled) vibrateNow()

        // Pengaman: tidak ada adzan yang berbunyi tanpa batas.
        timeout = Runnable { stopSelf() }
        handler.postDelayed(timeout!!, maxMillis)

        if (store.soundEnabled) playAudio(store, mode)
        return START_NOT_STICKY
    }

    private fun defaultMaxFor(mode: String): Long = when (mode) {
        MODE_TEST -> TEST_MAX_MILLIS
        MODE_ADHAN -> ADHAN_MAX_MILLIS
        else -> SHORT_MAX_MILLIS
    }

    private fun startForegroundWithNotification(
        title: String,
        body: String,
        prayerKindName: String?,
        dayKey: String,
        reminderId: String,
        reminderKindName: String?,
        snoozeCount: Int,
        trigger: Long,
    ) {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getService(
            this, 0,
            Intent(this, AdhanService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = NotificationCompat.Builder(this, AlarmScheduler.CHANNEL_ADZAN)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openIntent)
        val rk = reminderKindName?.let { runCatching { ReminderKind.valueOf(it) }.getOrNull() }
        if (rk == ReminderKind.WAJIB && !prayerKindName.isNullOrBlank() && dayKey.isNotBlank()) {
            builder.addAction(
                R.drawable.ic_stat_prayer, "Sudah shalat",
                PrayerReceiver.markDonePendingIntent(this, reminderId, prayerKindName, dayKey),
            )
        }
        if (rk != null && SnoozeRules.canSnooze(snoozeCount)) {
            builder.addAction(
                R.drawable.ic_stat_prayer, "Tunda 10 mnt",
                PrayerReceiver.snoozePendingIntent(
                    this, reminderId, title, body, "", prayerKindName, dayKey, rk,
                    snoozeCount, isTest = false, trigger = trigger,
                ),
            )
        }
        builder.addAction(R.drawable.ic_stat_prayer, "Hentikan adzan", stopIntent)
        val notification: Notification = builder.build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID, notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun vibrateNow() {
        runCatching {
            val vibrator = getSystemService(Vibrator::class.java) ?: return
            vibrator.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 300, 200, 300), -1),
            )
        }
    }

    private fun playAudio(store: SettingsStore, mode: String) {
        val longMode = mode == MODE_ADHAN || mode == MODE_TEST
        val customUri: Uri? = if (longMode) {
            store.adzanAudioUri?.let { runCatching { Uri.parse(it) }.getOrNull() }
        } else {
            null
        }
        val fallbackUri: Uri? = if (longMode) {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }
        val uri = customUri ?: fallbackUri ?: return
        try {
            val mp = MediaPlayer()
            mp.apply {
                setDataSource(this@AdhanService, uri)
                val attrs = if (customUri != null) {
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                } else {
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                }
                setAudioAttributes(attrs)
                isLooping = longMode
                setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                setOnErrorListener { _, _, _ ->
                    // Berkas pilihan rusak/tidak terbaca: jatuh ke bunyi perangkat.
                    runCatching { mp.release() }
                    if (player === mp) player = null
                    playFallbackRingtone(longMode)
                    true
                }
                if (!longMode) {
                    setOnCompletionListener { stopSelf() }
                }
                prepare()
                start()
            }
            player = mp
        } catch (_: Exception) {
            playFallbackRingtone(longMode)
        }
    }

    private fun playFallbackRingtone(loop: Boolean) {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(
                if (loop) RingtoneManager.TYPE_ALARM else RingtoneManager.TYPE_NOTIFICATION,
            ) ?: return
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            ringtone = RingtoneManager.getRingtone(applicationContext, uri).apply {
                audioAttributes = attrs
                // setLooping baru ada di API 28; di bawahnya bunyi diputar sekali.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) isLooping = loop
                play()
            }
        }.onFailure {
            stopSelf()
        }
    }

    override fun onDestroy() {
        timeout?.let { handler.removeCallbacks(it) }
        runCatching { player?.release() }
        player = null
        runCatching { ringtone?.stop() }
        ringtone = null
        runCatching { getSystemService(Vibrator::class.java)?.cancel() }
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "id.attauhid.sholatku.PLAY_ADHAN"
        const val ACTION_STOP = "id.attauhid.sholatku.STOP_ADHAN"
        const val EXTRA_TITLE = "adhanTitle"
        const val EXTRA_BODY = "adhanBody"
        const val EXTRA_MODE = "adhanMode"
        const val EXTRA_MAX_MILLIS = "adhanMaxMillis"
        const val EXTRA_REMINDER_ID = "adhanReminderId"
        const val EXTRA_TRIGGER = "adhanTrigger"

        const val MODE_ADHAN = "adhan"
        const val MODE_SHORT = "short"
        const val MODE_TEST = "test"

        const val ADHAN_MAX_MILLIS = 5 * 60_000L
        const val SHORT_MAX_MILLIS = 6_000L
        const val TEST_MAX_MILLIS = 20_000L
        const val NOTIFICATION_ID = 9001

        private fun playIntent(
            context: Context,
            title: String,
            body: String,
            mode: String,
            prayerKindName: String?,
            dayKey: String,
            reminderId: String,
            reminderKindName: String?,
            snoozeCount: Int,
            triggerMillis: Long,
        ): Intent = Intent(context, AdhanService::class.java).apply {
            action = ACTION_PLAY
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_MODE, mode)
            putExtra(AlarmScheduler.EXTRA_PRAYER_KIND, prayerKindName)
            putExtra(AlarmScheduler.EXTRA_DAY_KEY, dayKey)
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(AlarmScheduler.EXTRA_REMINDER_KIND, reminderKindName)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, snoozeCount)
            putExtra(EXTRA_TRIGGER, triggerMillis)
        }

        /**
         * Mulai service. Mengembalikan false bila sistem menolak (lalu
         * pemanggil memasang notifikasi cadangan bersuara pada kanal lama).
         */
        fun start(
            context: Context,
            title: String,
            body: String,
            mode: String,
            prayerKindName: String? = null,
            dayKey: String = "",
            reminderId: String = "",
            reminderKindName: String? = null,
            snoozeCount: Int = 0,
            triggerMillis: Long = System.currentTimeMillis(),
        ): Boolean = runCatching {
            ContextCompat.startForegroundService(
                context,
                playIntent(
                    context, title, body, mode,
                    prayerKindName, dayKey, reminderId, reminderKindName, snoozeCount, triggerMillis,
                ),
            )
            true
        }.getOrDefault(false)

        /** Tes adzan dari Pengaturan (berhenti otomatis 20 detik / tombol hentikan). */
        fun startTest(context: Context): Boolean =
            start(context, "Tes adzan", "Ini bunyi tes dari Pengaturan. Ketuk “Hentikan adzan” untuk berhenti.", MODE_TEST)

        fun stop(context: Context) {
            runCatching { context.applicationContext.stopService(Intent(context, AdhanService::class.java)) }
        }
    }
}
