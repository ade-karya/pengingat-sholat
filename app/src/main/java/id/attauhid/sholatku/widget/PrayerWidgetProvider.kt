package id.attauhid.sholatku.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import android.os.SystemClock
import id.attauhid.sholatku.data.IslamicCalendar
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.prayerTimesFor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class PrayerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) updateWidget(context, manager, id)
    }

    companion object {
        data class NextPrayer(val kind: PrayerKind, val atMillis: Long, val label: String)

        /** Shalat wajib berikutnya (dipakai widget & QS tile). */
        fun nextPrayer(store: SettingsStore, now: Long): NextPrayer {
            val today = store.prayerTimesFor(now)
            val tomorrow = store.prayerTimesFor(
                ScheduleBuilder.addDaysMillis(now, 1, store.timeZone)
            )
            val candidates = listOf(
                PrayerKind.FAJR to today.fajr,
                PrayerKind.DHUHR to today.dhuhr,
                PrayerKind.ASR to today.asr,
                PrayerKind.MAGHRIB to today.maghrib,
                PrayerKind.ISHA to today.isha,
                PrayerKind.FAJR to tomorrow.fajr,
            )
            val isFriday = Calendar.getInstance(store.timeZone).apply { timeInMillis = now }
                .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val next = candidates.firstOrNull { it.second > now } ?: (PrayerKind.FAJR to tomorrow.fajr)
            val label = if (next.first == PrayerKind.DHUHR && isFriday && next.second == today.dhuhr) "Jumat" else next.first.label
            return NextPrayer(next.first, next.second, label)
        }

        fun countdownText(now: Long, atMillis: Long): String {
            val diffMin = ((atMillis - now) / 60000L)
            return when {
                diffMin >= 60 -> "dalam ${diffMin / 60} jam ${diffMin % 60} menit"
                diffMin > 0 -> "dalam $diffMin menit"
                else -> ""
            }
        }

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PrayerWidgetProvider::class.java))
            for (id in ids) updateWidget(context, manager, id)
            // Widget jadwal hari ini memakai data & momentum pemutakhiran yang sama.
            PrayerScheduleWidgetProvider.updateAll(context)
        }

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val store = SettingsStore(context)
            val now = System.currentTimeMillis()
            val today = store.prayerTimesFor(
                id.attauhid.sholatku.data.ScheduleBuilder.dayStartMillis(now, store)
            )
            val nextP = nextPrayer(store, now)
            val next = nextP.kind to nextP.atMillis
            val label = nextP.label
            val timeFmt = SimpleDateFormat("HH:mm", Locale("id", "ID")).apply { timeZone = store.timeZone }
            val dateFmt = SimpleDateFormat("EEEE, d MMM yyyy", Locale("id", "ID")).apply { timeZone = store.timeZone }
            val countdown = countdownText(now, next.second)

            val views = RemoteViews(context.packageName, R.layout.widget_prayer).apply {
                setTextViewText(R.id.widget_next_name, label)
                setTextViewText(R.id.widget_next_time, "${timeFmt.format(next.second)} • ${dateFmt.format(next.second)}")
                setTextViewText(R.id.widget_countdown, countdown)
                setTextViewText(
                    R.id.widget_hijri,
                    IslamicCalendar.islamicDateAt(
                        now, store.timeZone, today.maghrib, store.hijriCorrectionDays,
                    ).toString(),
                )
                // Kronometer menghitung naik dari waktu berjalan; basis digeser
                // sebesar sisa waktu agar tampilannya adalah sisa menuju shalat.
                val remaining = (next.second - now).coerceAtLeast(0L)
                setChronometer(
                    R.id.widget_chrono,
                    SystemClock.elapsedRealtime() - remaining,
                    null,
                    true,
                )
                val dayTimes = listOf(
                    PrayerKind.FAJR to (R.id.widget_t_fajr to today.fajr),
                    PrayerKind.DHUHR to (R.id.widget_t_dhuhr to today.dhuhr),
                    PrayerKind.ASR to (R.id.widget_t_asr to today.asr),
                    PrayerKind.MAGHRIB to (R.id.widget_t_maghrib to today.maghrib),
                    PrayerKind.ISHA to (R.id.widget_t_isha to today.isha),
                )
                for ((kind, entry) in dayTimes) {
                    val (viewId, at) = entry
                    setTextViewText(viewId, timeFmt.format(at))
                    val isNext = kind == next.first && at == next.second
                    setInt(viewId, "setTextColor", if (isNext) 0xFFFFD166.toInt() else 0xFFE8F5EE.toInt())
                }
                val open = PendingIntent.getActivity(
                    context, widgetId,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_root, open)
            }
            manager.updateAppWidget(widgetId, views)
        }
    }
}
