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
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.widget.PrayerWidgetProvider

class PrayerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val title = intent?.getStringExtra("title") ?: "Waktu Sholat"
        val body = intent?.getStringExtra("body") ?: ""
        val note = intent?.getStringExtra("note") ?: ""
        val id = intent?.getStringExtra("id") ?: title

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
    }
}
