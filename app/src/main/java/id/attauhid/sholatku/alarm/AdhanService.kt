package id.attauhid.sholatku.alarm

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.VibrationPatterns

/**
 * Memutar rekaman adzan sebagai pengingat masuk waktu shalat WAJIB.
 *
 * Rekaman ini hanya pengingat — bukan adzan syar'i dan tidak menggantikan
 * muadzin masjid. Sesuai fatwa Lajnah Daimah, adzan dari rekaman/kaset tidak
 * sah sebagai adzan shalat; yang wajib adalah muadzin mengumandangkan
 * langsung. Lihat [AdhanRules] untuk batasan kapan service ini dijalankan.
 */
class AdhanService : Service() {

    private var player: MediaPlayer? = null
    private var usingCustom = false
    private var currentTitle = "Waktu Sholat"
    private var currentBody = ""
    private val handler = Handler(Looper.getMainLooper())
    private val timeoutRunnable = Runnable { finishPlayback() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            finishPlayback()
            return START_NOT_STICKY
        }

        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "Waktu Sholat"
        val body = intent?.getStringExtra(EXTRA_BODY) ?: ""
        val note = intent?.getStringExtra(EXTRA_NOTE) ?: ""
        val reminderId = intent?.getStringExtra(EXTRA_ID) ?: title
        val trigger = intent?.getLongExtra(EXTRA_TRIGGER, System.currentTimeMillis())
            ?: System.currentTimeMillis()
        currentTitle = title
        currentBody = body

        AlarmScheduler.ensureChannel(this)
        AlarmScheduler.ensureAdhanChannel(this)
        val store = SettingsStore(this)

        // Notifikasi foreground: tetap tampil selama adzan rekaman diputar,
        // dengan intent layar penuh ke AdhanActivity dan aksi "Hentikan".
        val notification = buildForegroundNotification(title, body, note, reminderId, trigger, store)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (_: Exception) {
            // Gagal menjadi foreground (mis. izin notifikasi ditolak): audio
            // tetap dicoba; bila pemutar juga gagal, pengguna tetap menerima
            // pengingat biasa lewat finishPlayback -> fallback.
        }

        // Batas keamanan baterai: berkas kustom yang panjang berhenti sendiri
        // setelah 5 menit (rekaman bawaan ±85 detik, selesai lewat completion).
        handler.removeCallbacks(timeoutRunnable)
        handler.postDelayed(timeoutRunnable, MAX_PLAY_MS)

        startPlayback(store)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(timeoutRunnable)
        releasePlayer()
        super.onDestroy()
    }

    private fun buildForegroundNotification(
        title: String,
        body: String,
        note: String,
        reminderId: String,
        trigger: Long,
        store: SettingsStore,
    ) = NotificationCompat.Builder(this, AlarmScheduler.CHANNEL_ID_ADHAN).apply {
        setSmallIcon(R.drawable.ic_stat_prayer)
        setContentTitle(title)
        setContentText(body)
        setStyle(
            NotificationCompat.BigTextStyle().bigText(
                "$body\n\n$note\n\nRekaman pengingat masuk waktu — bukan pengganti adzan masjid."
                    .trim()
            )
        )
        setPriority(NotificationCompat.PRIORITY_HIGH)
        setCategory(NotificationCompat.CATEGORY_ALARM)
        setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        setOngoing(true)
        setAutoCancel(false)
        setVibrate(
            if (store.vibrateEnabled) VibrationPatterns.patternFor(store.vibrationLevel, isWajib = true)
            else null
        )

        val fullScreenIntent = PendingIntent.getActivity(
            this@AdhanService, FULL_SCREEN_REQUEST_CODE,
            adhanActivityIntent(title, body, note, reminderId, trigger),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        setContentIntent(fullScreenIntent)
        setFullScreenIntent(fullScreenIntent, true)

        val stopIntent = PendingIntent.getService(
            this@AdhanService, STOP_REQUEST_CODE,
            Intent(this@AdhanService, AdhanService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        addAction(0, "Hentikan", stopIntent)
    }.build()

    private fun adhanActivityIntent(
        title: String, body: String, note: String, reminderId: String, trigger: Long,
    ): Intent = Intent(this, AdhanActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        putExtra(AdhanActivity.EXTRA_TITLE, title)
        putExtra(AdhanActivity.EXTRA_BODY, body)
        putExtra(AdhanActivity.EXTRA_NOTE, note)
        putExtra(AdhanActivity.EXTRA_ID, reminderId)
        putExtra(AdhanActivity.EXTRA_TRIGGER, trigger)
    }

    private fun startPlayback(store: SettingsStore) {
        releasePlayer()
        val customUri = store.adhanCustomUri?.takeIf { it.isNotBlank() }
        usingCustom = customUri != null
        val started = try {
            createPlayer(customUri)?.also { it.prepareAsync() }
            true
        } catch (_: Exception) {
            false
        }
        if (!started && usingCustom) {
            // Berkas kustom gagal dibaca (terhapus/izin SAF hilang): pakai bawaan.
            usingCustom = false
            try {
                createPlayer(null)?.also { it.prepareAsync() }
            } catch (_: Exception) {
                notifyFallback(store)
                finishPlayback()
            }
        } else if (!started) {
            notifyFallback(store)
            finishPlayback()
        }
    }

    private fun createPlayer(customUri: String?): MediaPlayer? {
        val mp = MediaPlayer()
        return try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            if (customUri != null) {
                mp.setDataSource(applicationContext, Uri.parse(customUri))
            } else {
                val afd = resources.openRawResourceFd(R.raw.adhan)
                try {
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                } finally {
                    afd.close()
                }
            }
            mp.setOnPreparedListener { it.start() }
            mp.setOnCompletionListener { finishPlayback() }
            mp.setOnErrorListener { _, _, _ ->
                if (usingCustom) {
                    usingCustom = false
                    releasePlayer()
                    try {
                        createPlayer(null)?.prepareAsync()
                    } catch (_: Exception) {
                        finishPlayback()
                    }
                } else {
                    finishPlayback()
                }
                true
            }
            player = mp
            mp
        } catch (_: Exception) {
            mp.release()
            null
        }
    }

    /** Pengingat biasa bila audio gagal total, agar waktu shalat tidak terlewat tanpa tanda. */
    private fun notifyFallback(store: SettingsStore) {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, AlarmScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle(currentTitle)
            .setContentText(
                currentBody.ifBlank {
                    "Pengingat adzan rekaman gagal diputar — silakan periksa berkas/suara Anda."
                }
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
        @Suppress("UNUSED_EXPRESSION") store
    }

    private fun finishPlayback() {
        handler.removeCallbacks(timeoutRunnable)
        releasePlayer()
        try {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } catch (_: Exception) {
        }
        stopSelf()
    }

    private fun releasePlayer() {
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        try {
            player?.release()
        } catch (_: Exception) {
        }
        player = null
    }

    companion object {
        const val ACTION_PLAY = "id.attauhid.sholatku.PLAY_ADHAN"
        const val ACTION_STOP = "id.attauhid.sholatku.STOP_ADHAN"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_NOTE = "extra_note"
        const val EXTRA_ID = "extra_id"
        const val EXTRA_TRIGGER = "extra_trigger"

        private const val NOTIFICATION_ID = 7101
        private const val FULL_SCREEN_REQUEST_CODE = 7102
        private const val STOP_REQUEST_CODE = 7103
        private const val MAX_PLAY_MS = 5 * 60 * 1000L

        fun playIntent(
            context: Context,
            title: String,
            body: String,
            note: String,
            reminderId: String,
            trigger: Long,
        ): Intent = Intent(context, AdhanService::class.java).apply {
            action = ACTION_PLAY
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTE, note)
            putExtra(EXTRA_ID, reminderId)
            putExtra(EXTRA_TRIGGER, trigger)
        }

        /** Tes bunyi adzan (±20 detik lalu berhenti otomatis) dari Pusat Kesehatan Pengingat. */
        fun startTest(context: Context): Boolean = runCatching {
            ContextCompat.startForegroundService(
                context,
                playIntent(
                    context,
                    "Tes adzan",
                    "Tes bunyi pengingat adzan.",
                    "Ini hanya tes bunyi, bukan adzan syar'i.",
                    "test_adhan",
                    System.currentTimeMillis(),
                ),
            )
            val am = context.getSystemService(AlarmManager::class.java)
            val stopIntent = Intent(context, AdhanService::class.java).setAction(ACTION_STOP)
            val pi = PendingIntent.getService(
                context, STOP_REQUEST_CODE + 77, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            am?.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 20_000L, pi)
            true
        }.getOrDefault(false)
    }
}
