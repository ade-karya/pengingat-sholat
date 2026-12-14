package id.attauhid.sholatku.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.widget.PrayerWidgetProvider

/**
 * Susun ulang semua alarm & widget setiap peristiwa yang dapat menggeser
 * jadwal: boot, pembaruan aplikasi, perubahan jam/tanggal manual,
 * pergantian zona waktu (perjalanan/DST), dan perubahan izin exact-alarm.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val handled = action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == ACTION_EXACT_ALARM_PERMISSION_CHANGED
        if (!handled) return

        val store = SettingsStore(context)
        if (action == Intent.ACTION_TIMEZONE_CHANGED && (store.isGps || store.autoLocation)) {
            // Lokasi otomatis mengikuti zona perangkat; kota manual dibiarkan.
            store.updateTimeZoneFromDevice()
        }
        AlarmScheduler.scheduleAll(context, store)
        // Alarm susulan deteksi masjid hilang saat reboot/perubahan waktu;
        // susun ulang sisa rentang shalat hari ini (idempoten per offset).
        MosqueCheck.rescheduleTodayFollowUps(context, store)
        PrayerWidgetProvider.updateAll(context)
    }

    companion object {
        const val ACTION_EXACT_ALARM_PERMISSION_CHANGED =
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
    }
}
