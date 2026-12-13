package id.attauhid.sholatku.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.prayerTimesFor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Widget jadwal: lima shalat wajib hari ini. Baris berikutnya disorot biru
 * muda berawalan “▸”, baris yang sudah lewat diredupkan.
 */
class PrayerScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) updateWidget(context, manager, id)
    }

    companion object {
        private val NAME_IDS = intArrayOf(
            R.id.ws_name_0, R.id.ws_name_1, R.id.ws_name_2, R.id.ws_name_3, R.id.ws_name_4,
        )
        private val TIME_IDS = intArrayOf(
            R.id.ws_time_0, R.id.ws_time_1, R.id.ws_time_2, R.id.ws_time_3, R.id.ws_time_4,
        )
        private val COLOR_NEXT = Color.parseColor("#8FE3FF")
        private val COLOR_PAST = Color.parseColor("#A8C4DC")
        private val COLOR_NORMAL = Color.WHITE

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, PrayerScheduleWidgetProvider::class.java)
            )
            for (id in ids) updateWidget(context, manager, id)
        }

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val store = SettingsStore(context)
            val now = System.currentTimeMillis()
            val today = store.prayerTimesFor(now)
            val isFriday = Calendar.getInstance(store.timeZone).apply { timeInMillis = now }
                .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val rows: List<Pair<String, Long>> = listOf(
                PrayerKind.FAJR to today.fajr,
                PrayerKind.DHUHR to today.dhuhr,
                PrayerKind.ASR to today.asr,
                PrayerKind.MAGHRIB to today.maghrib,
                PrayerKind.ISHA to today.isha,
            ).map { (kind, at) ->
                val label = if (kind == PrayerKind.DHUHR && isFriday) "Jumat" else kind.label
                label to at
            }
            val nextIndex = rows.indexOfFirst { it.second > now }
            val timeFmt = SimpleDateFormat("HH:mm", Locale("id", "ID"))
                .apply { timeZone = store.timeZone }

            val views = RemoteViews(context.packageName, R.layout.widget_schedule).apply {
                rows.forEachIndexed { index, (label, at) ->
                    val isNext = index == nextIndex
                    val color = when {
                        isNext -> COLOR_NEXT
                        at <= now -> COLOR_PAST
                        else -> COLOR_NORMAL
                    }
                    setTextViewText(NAME_IDS[index], if (isNext) "▸ $label" else label)
                    setTextViewText(TIME_IDS[index], timeFmt.format(at))
                    setTextColor(NAME_IDS[index], color)
                    setTextColor(TIME_IDS[index], color)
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
