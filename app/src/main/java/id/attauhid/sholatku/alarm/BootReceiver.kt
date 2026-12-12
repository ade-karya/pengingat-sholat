package id.attauhid.sholatku.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.widget.PrayerWidgetProvider

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val store = SettingsStore(context)
            AlarmScheduler.scheduleAll(context, store)
            PrayerWidgetProvider.updateAll(context)
        }
    }
}
