package id.attauhid.sholatku.alarm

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
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.widget.PrayerWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        // Pemeriksaan tindak lanjut deteksi masjid dalam rentang
        // adzan → selesai Ba'diyah. Semua offset sudah dijadwalkan sekaligus
        // saat alarm utama; jangan menjadwalkan ulang di sini (tidak ada
        // alarm ganda, dan satu alarm yang terlewat tidak memutus rantai).
        if (intent?.action == MosqueCheck.ACTION) {
            val kind = intent.getStringExtra(MosqueCheck.EXTRA_KIND)?.let { name ->
                runCatching { PrayerKind.valueOf(name) }.getOrNull()
            } ?: return
            val dayStart = intent.getLongExtra(MosqueCheck.EXTRA_DAY_START, 0L)
            if (dayStart <= 0L) return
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
        val store = SettingsStore(context)

        val openIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri: Uri? = if (store.soundEnabled)
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) else null

        val notification = NotificationCompat.Builder(context, AlarmScheduler.CHANNEL_ID)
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
            .setVibrate(if (store.vibrateEnabled) longArrayOf(0, 250, 150, 250) else null)
            .build()

        val nm = context.getSystemService(NotificationManager::class.java)
        nm.notify(id.hashCode(), notification)

        // Jadwalkan ulang 7 hari ke depan (rolling) dan perbarui widget.
        AlarmScheduler.scheduleAll(context, store)
        PrayerWidgetProvider.updateAll(context)

        // Deteksi masjid pada shalat wajib: periksa sekarang, lalu jadwalkan
        // semua pemeriksaan susulan dalam rentang ini sekaligus (idempoten
        // per offset) selama sakelarnya aktif.
        val kind = MosqueCheck.prayerKindFromReminderId(id)
        if (kind != null && store.mosqueCheckEnabled) {
            val dayStart = ScheduleBuilder.dayStartMillis(trigger, store)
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
}
