package id.attauhid.sholatku.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.attauhid.sholatku.data.IslamicCalendar
import id.attauhid.sholatku.data.MonthlyRow
import id.attauhid.sholatku.data.MonthlySchedule
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.prayerTimesFor
import java.text.SimpleDateFormat
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

/**
 * Dialog jadwal sebulan (v1.6) dengan navigasi bulan, sorotan hari ini,
 * serta bagikan/salin sebagai teks. Waktu mengikuti metode, ikhtiyat,
 * offset, dan koreksi Hijriah yang berlaku.
 */
@Composable
fun MonthlyScheduleDialog(
    store: SettingsStore,
    initialMonth: YearMonth,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var month by remember(initialMonth) { mutableStateOf(initialMonth) }
    var copied by remember { mutableStateOf(false) }
    val tz = store.timeZone

    val rows = remember(
        month, store.cityName, store.method, store.madhab, store.ikhtiyatMinutes,
        store.hijriCorrectionDays, store.highLatitudeRule, store.latitude, store.longitude,
    ) {
        val cal = Calendar.getInstance(tz)
        (1..month.lengthOfMonth()).map { day ->
            cal.apply {
                set(Calendar.YEAR, month.year)
                set(Calendar.MONTH, month.monthValue - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            val dayStart = cal.timeInMillis
            val times = store.prayerTimesFor(dayStart)
            MonthlyRow(
                dayStart = dayStart,
                hijri = IslamicCalendar.fromGregorian(dayStart, tz, store.hijriCorrectionDays),
                imsak = times.imsak,
                fajr = times.fajr,
                sunrise = times.sunrise,
                dhuhr = times.dhuhr,
                asr = times.asr,
                maghrib = times.maghrib,
                isha = times.isha,
            )
        }
    }
    val title = month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("id", "ID")))
    val shareText = remember(rows, title) {
        MonthlySchedule.buildText("Jadwal Sholat $title", store.areaLine(), rows, tz)
    }
    val todayStart = ScheduleBuilder.dayStartMillis(System.currentTimeMillis(), store)
    val dateFmt = remember(tz) {
        SimpleDateFormat("EEEE, dd MMM", Locale("id", "ID")).apply { timeZone = tz }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { month = month.minusMonths(1); copied = false }) { Text("‹") }
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { month = month.plusMonths(1); copied = false }) { Text("›") }
            }
        },
        text = {
            Column {
                Text(
                    "${store.areaLine()} • ${rows.size} hari",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(rows, key = { it.dayStart }) { row ->
                        val isToday = row.dayStart == todayStart
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isToday) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    "${dateFmt.format(row.dayStart)} • ${row.hijri}" +
                                        if (isToday) " • hari ini" else "",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isToday) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    "Imsak ${Formatters.time(row.imsak, tz)} • Subuh ${Formatters.time(row.fajr, tz)} • " +
                                        "Syuruq ${Formatters.time(row.sunrise, tz)} • Dzuhur ${Formatters.time(row.dhuhr, tz)} • " +
                                        "Ashar ${Formatters.time(row.asr, tz)} • Maghrib ${Formatters.time(row.maghrib, tz)} • " +
                                        "Isya ${Formatters.time(row.isha, tz)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                if (copied) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Teks jadwal tersalin — tempel di mana saja.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(shareText))
                        copied = true
                    },
                ) { Text("Salin") }
                TextButton(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Jadwal Sholat $title")
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(send, "Bagikan jadwal"))
                        }
                    },
                ) { Text("Bagikan") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Tutup") } },
    )
}
