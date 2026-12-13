package id.attauhid.sholatku.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.VibrationPatterns
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.widget.PrayerWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        // Pemeriksaan tindak lanjut deteksi masjid dalam rentang
        // adzan → selesai Ba'diyah (berantai per offset menit).
        if (intent?.action == MosqueCheck.ACTION) {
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

        // Rekaman adzan HANYA untuk shalat wajib tepat waktu (opt-in) — lihat
        // AdhanRules. Bukan adzan syar'i dan tidak menggantikan adzan masjid.
        val wantsAdhan = AdhanRules.shouldPlayAdhan(
            kindExtra = intent?.getStringExtra("kind"),
            reminderId = id,
            adhanEnabled = store.adhanEnabled,
            soundEnabled = store.soundEnabled,
        )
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
                    AdhanService.playIntent(context, title, body, note, id, trigger),
                )
                adhanHandled = true
            } catch (_: Exception) {
                // Android menolak start foreground dari latar belakang pada
                // sebagian versi: jatuh ke notifikasi channel adzan di bawah.
                adhanHandled = false
            }
        }

        val openIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!adhanHandled) {
            // Fallback bila service adzan gagal dimulai: untuk shalat wajib
            // memakai channel adzan (suaranya berkas adzan); yang dibisukan
            // khusyuk memakai channel khusyuk yang senyap; lainnya biasa.
            val channelId = when {
                khusyukSuppress -> KhusyukManager.CHANNEL_ID
                wantsAdhan -> AlarmScheduler.CHANNEL_ID_ADHAN
                else -> AlarmScheduler.CHANNEL_ID
            }

            val soundUri: Uri? = if (store.soundEnabled && !wantsAdhan && !khusyukSuppress)
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) else null

            val notification = NotificationCompat.Builder(context, channelId)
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
                .setSilent(khusyukSuppress)
                .setVibrate(
                    if (store.vibrateEnabled && !khusyukSuppress) {
                        VibrationPatterns.patternFor(
                            store.vibrationLevel,
                            isWajib = intent?.getStringExtra("kind") == "WAJIB" || id.startsWith("wajib_"),
                        )
                    } else null
                )
                .build()

            val nm = context.getSystemService(NotificationManager::class.java)
            nm.notify(id.hashCode(), notification)
        }

        // Jadwalkan ulang 7 hari ke depan (rolling) dan perbarui widget.
        AlarmScheduler.scheduleAll(context, store)
        PrayerWidgetProvider.updateAll(context)

        // Deteksi masjid pada shalat wajib: periksa sekarang, lalu sekali lagi
        // 10 menit sesudah adzan (setelah iqamah) selama sakelarnya aktif.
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
