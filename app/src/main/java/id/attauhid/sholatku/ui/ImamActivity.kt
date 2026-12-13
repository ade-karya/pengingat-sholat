package id.attauhid.sholatku.ui

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.prayerTimesFor
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * Layar Imam — papan jadwal shalat layar penuh untuk dipasang di masjid/
 * musala (mis. ponsel/tablet di meja imam atau monitor). Layar tetap menyala,
 * shalat berikutnya & hitung mundurnya besar dan terbaca dari jauh, jadwal
 * hari ini terpampang dengan baris berikutnya disorot.
 */
class ImamActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val store = SettingsStore(this)
        setContent {
            PengingatSholatTheme {
                ImamBoard(store = store, onExit = { finish() })
            }
        }
    }
}

@Composable
private fun ImamBoard(store: SettingsStore, onExit: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            now = System.currentTimeMillis()
        }
    }

    val tz = store.timeZone
    val dayStart = remember(now / 86_400_000L, store.latitude, store.longitude) {
        ScheduleBuilder.dayStartMillis(now, store)
    }
    val times = remember(dayStart, store.latitude, store.longitude, store.method, store.madhab, store.ikhtiyatMinutes) {
        store.prayerTimesFor(dayStart)
    }
    val tomorrowFajr = remember(dayStart + 86_400_000L, store.latitude, store.longitude, store.method, store.madhab, store.ikhtiyatMinutes) {
        store.prayerTimesFor(dayStart + 86_400_000L).fajr
    }
    val isFriday = remember(dayStart, tz) {
        Calendar.getInstance(tz).apply { timeInMillis = dayStart }
            .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    }

    val todayWajib = listOf(
        PrayerKind.FAJR to times.fajr,
        PrayerKind.DHUHR to times.dhuhr,
        PrayerKind.ASR to times.asr,
        PrayerKind.MAGHRIB to times.maghrib,
        PrayerKind.ISHA to times.isha,
    )
    fun labelFor(kind: PrayerKind, at: Long): String =
        if (kind == PrayerKind.DHUHR && isFriday && at == times.dhuhr) "Jumat" else kind.label

    val all = todayWajib + (PrayerKind.FAJR to tomorrowFajr)
    val next = all.firstOrNull { it.second > now }
    val current = todayWajib.lastOrNull { it.second <= now }
    val previousAt = current?.second ?: (times.fajr - 86_400_000L)
    val progress = if (next != null && next.second > previousAt) {
        ((now - previousAt).toFloat() / (next.second - previousAt)).coerceIn(0f, 1f)
    } else 0f

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "LAYAR IMAM • ${store.areaLine().uppercase()}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                Formatters.dateLong(now, tz),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))

            if (current != null) {
                Text(
                    "Sedang masuk waktu: ${labelFor(current.first, current.second)} (${Formatters.time(current.second, tz)})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
            }

            Text(
                "SHALAT BERIKUTNYA",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            if (next != null) {
                Text(
                    labelFor(next.first, next.second).uppercase(),
                    fontSize = 64.sp,
                    lineHeight = 68.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Text(
                    Formatters.time(next.second, tz),
                    fontSize = 44.sp,
                    lineHeight = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    Formatters.countdown(next.second, now),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(0.85f),
                )
            }

            Spacer(Modifier.height(28.dp))
            Column(
                Modifier.fillMaxWidth(0.9f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                todayWajib.forEach { (kind, at) ->
                    val isNext = next != null && kind == next.first && at == next.second
                    val passed = at <= now
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isNext) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (passed && !isNext) 0.45f else 1f),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                labelFor(kind, at),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                "${kind.arabic} • ${Formatters.time(at, tz)}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isNext) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Hisab matahari ${store.method.label} • mengikuti pengaturan aplikasi. " +
                    "Bila berbeda dengan jadwal resmi setempat, dahulukan jadwal resmi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onExit, shape = RoundedCornerShape(16.dp)) {
                Text("Keluar dari layar imam", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
