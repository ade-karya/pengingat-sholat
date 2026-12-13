package id.attauhid.sholatku.widget

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.SettingsStore
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Ubin Quick Settings “Sholat Berikutnya”: menampilkan shalat wajib
 * berikutnya, jamnya, dan hitung mundurnya; ketuk membuka aplikasi.
 */
class PrayerTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pi = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            runCatching { startActivityAndCollapse(pi) }
        } else {
            @Suppress("DEPRECATION")
            runCatching { startActivityAndCollapse(intent) }
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val store = SettingsStore(this)
        val now = System.currentTimeMillis()
        val next = PrayerWidgetProvider.nextPrayer(store, now)
        val timeFmt = SimpleDateFormat("HH:mm", Locale("id", "ID")).apply { timeZone = store.timeZone }
        val timeText = timeFmt.format(next.atMillis)
        val countdown = PrayerWidgetProvider.countdownText(now, next.atMillis)

        tile.label = "Sholat Berikutnya"
        tile.state = Tile.STATE_ACTIVE
        tile.icon = Icon.createWithResource(this, R.drawable.ic_stat_prayer)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = "${next.label} $timeText • $countdown"
        }
        tile.contentDescription = "Shalat berikutnya ${next.label} pukul $timeText, $countdown. Ketuk untuk membuka aplikasi."
        tile.updateTile()
    }

    companion object {
        /** Minta sistem memanggil ulang onStartListening (dipakai setelah jadwal berubah). */
        fun requestUpdate(context: Context) {
            runCatching {
                requestListeningState(context, ComponentName(context, PrayerTileService::class.java))
            }
        }
    }
}
