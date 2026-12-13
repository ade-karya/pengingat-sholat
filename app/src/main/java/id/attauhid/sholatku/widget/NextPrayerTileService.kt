package id.attauhid.sholatku.widget

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.prayerTimesFor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Ubin Quick Settings “shalat berikutnya” (v1.6): menampilkan nama & jam
 * shalat wajib berikut dalam panel notifikasi; ketukan membuka aplikasi.
 */
class NextPrayerTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    // Overload Intent hanya dipakai di bawah API 34, tempat ia belum deprecated.
    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()
        updateTile()
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pi = PendingIntent.getActivity(
                    this, 7, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                startActivityAndCollapse(pi)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val store = SettingsStore(this)
        val now = System.currentTimeMillis()
        val today = store.prayerTimesFor(now)
        val tomorrow = store.prayerTimesFor(now + 86400000L)
        val candidates = listOf(
            PrayerKind.FAJR to today.fajr,
            PrayerKind.DHUHR to today.dhuhr,
            PrayerKind.ASR to today.asr,
            PrayerKind.MAGHRIB to today.maghrib,
            PrayerKind.ISHA to today.isha,
            PrayerKind.FAJR to tomorrow.fajr,
        )
        val next = candidates.firstOrNull { it.second > now } ?: (PrayerKind.FAJR to tomorrow.fajr)
        val isFriday = Calendar.getInstance(store.timeZone).apply { timeInMillis = now }
            .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
        val label = if (next.first == PrayerKind.DHUHR && isFriday && next.second == today.dhuhr) {
            "Jumat"
        } else {
            next.first.label
        }
        val timeFmt = SimpleDateFormat("HH:mm", Locale("id", "ID")).apply { timeZone = store.timeZone }
        val diffMin = ((next.second - now) / 60000L).coerceAtLeast(0L)
        val countdown = when {
            diffMin >= 60 -> "dalam ${diffMin / 60} jam ${diffMin % 60} mnt"
            diffMin > 0 -> "dalam $diffMin mnt"
            else -> "sekarang"
        }
        tile.label = "$label ${timeFmt.format(next.second)}"
        tile.state = Tile.STATE_ACTIVE
        tile.icon = Icon.createWithResource(this, R.drawable.ic_stat_prayer)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = countdown
        }
        tile.updateTile()
    }
}
