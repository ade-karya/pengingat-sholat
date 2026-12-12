package id.attauhid.sholatku

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import id.attauhid.sholatku.alarm.AlarmScheduler
import id.attauhid.sholatku.data.*
import id.attauhid.sholatku.ui.*
import id.attauhid.sholatku.widget.PrayerWidgetProvider
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val store = SettingsStore(this)
        AlarmScheduler.ensureChannel(this)
        setContent {
            PengingatSholatTheme {
                AppRoot(store)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Jadwalkan ulang setiap kali aplikasi dibuka: menjaga alarm tetap
        // terkini setelah reboot / perubahan zona waktu / tanggal berganti.
        val store = SettingsStore(this)
        AlarmScheduler.scheduleAll(this, store)
        PrayerWidgetProvider.updateAll(this)
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    BERANDA("Beranda", Icons.Filled.Mosque),
    SUNNAH("Sunnah", Icons.Filled.WbSunny),
    DALIL("Dalil", Icons.AutoMirrored.Filled.MenuBook),
    KIBLAT("Kiblat", Icons.Filled.Explore),
    ATUR("Atur", Icons.Filled.Settings),
}

@Composable
private fun AppRoot(store: SettingsStore) {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(Tab.BERANDA) }

    fun reschedule() {
        AlarmScheduler.scheduleAll(context, store)
        PrayerWidgetProvider.updateAll(context)
    }

    // Izin notifikasi (Android 13+)
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        reschedule()
    }

    // Izin & pengambilan lokasi GPS
    var gpsMessage by remember { mutableStateOf<String?>(null) }
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val loc = lastKnownLocation(context)
            if (loc != null) {
                store.setGpsLocation(loc.latitude, loc.longitude, java.util.TimeZone.getDefault())
                gpsMessage = "Lokasi diperbarui dari GPS."
                reschedule()
            } else {
                gpsMessage = "GPS aktif, tetapi lokasi belum tersedia. Pastikan GPS menyala lalu coba lagi."
            }
        } else {
            gpsMessage = "Izin lokasi ditolak. Pilih kota secara manual di Pengaturan."
        }
    }
    fun requestGps() {
        locationLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    Scaffold(
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    Tab.values().forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t },
                            icon = { Icon(t.icon, contentDescription = t.label) },
                            label = {
                                Text(
                                    t.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (tab == t) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (tab) {
                Tab.BERANDA -> HomeScreen(store, onOpenSettings = { tab = Tab.ATUR })
                Tab.SUNNAH -> SunnahScreen(store, onChanged = { reschedule() })
                Tab.DALIL -> DalilScreen()
                Tab.KIBLAT -> QiblaScreen(store)
                Tab.ATUR -> SettingsScreen(
                    store = store,
                    gpsMessage = gpsMessage,
                    onGpsClick = { requestGps() },
                    onChanged = { reschedule() },
                )
            }
        }
    }
}

private fun lastKnownLocation(context: android.content.Context): Location? {
    val lm = context.getSystemService(LocationManager::class.java) ?: return null
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
    var best: Location? = null
    for (p in providers) {
        try {
            val loc = lm.getLastKnownLocation(p)
            if (loc != null && (best == null || loc.time > best.time)) best = loc
        } catch (_: SecurityException) { }
    }
    return best
}

@Composable
private fun exactAlarmAllowed(context: android.content.Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val am = context.getSystemService(AlarmManager::class.java)
    return am?.canScheduleExactAlarms() ?: true
}

@Composable
fun HomeScreen(store: SettingsStore, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }
    // Baca state agar UI ter-update saat pengaturan berubah
    val trigger = (listOf(
        store.cityName, store.method, store.madhab, store.ikhtiyatMinutes, store.preReminderMinutes,
        store.latitude, store.longitude, store.tahajjudOffsetMinutes
    ) + PrayerKind.values().map { store.isWajibEnabled(it).toString() } +
        SunnahInfo.allScheduled.map { store.isSunnahEnabled(it.id).toString() }).joinToString()
    @Suppress("UNUSED_EXPRESSION") trigger

    val tz = store.timeZone
    val dayStart = ScheduleBuilder.dayStartMillis(now, store)
    val times = remember(trigger, dayStart) { store.prayerTimesFor(dayStart) }
    val yesterdayIsha = remember(trigger, dayStart) { store.prayerTimesFor(dayStart - 86400000L).isha }
    val reminders = remember(trigger, dayStart) { ScheduleBuilder.buildForDay(store, dayStart) }
    val tomorrowReminders = remember(trigger, dayStart) { ScheduleBuilder.buildForDay(store, dayStart + 86400000L) }
    val allTodayTomorrow = reminders + tomorrowReminders
    val nextWajib = allTodayTomorrow.firstOrNull { it.kind == ReminderKind.WAJIB && it.triggerMillis > now }
    val nextAny = allTodayTomorrow.firstOrNull { it.triggerMillis > now }
    val nextSunnah = allTodayTomorrow.firstOrNull { it.kind == ReminderKind.SUNNAH && it.triggerMillis > now }
    val hijri = IslamicCalendar.fromGregorian(dayStart, tz)
    val isFriday = Calendar.getInstance(tz).apply { timeInMillis = dayStart }
        .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    val canExact = exactAlarmAllowed(context)
    var selected by remember { mutableStateOf<Reminder?>(null) }

    val todayWajib = listOf(times.fajr, times.dhuhr, times.asr, times.maghrib, times.isha)
    val previousWajib = todayWajib.lastOrNull { it <= now } ?: yesterdayIsha
    val nextAt = nextWajib?.triggerMillis
    val progress = if (nextAt != null && nextAt > previousWajib) {
        ((now - previousWajib).toFloat() / (nextAt - previousWajib)).coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomeHero(
                dayStart = dayStart,
                tz = tz,
                hijri = hijri.toString(),
                cityName = store.cityName,
                nextWajib = nextWajib,
                nextSunnah = nextSunnah,
                isFriday = isFriday,
                now = now,
                progress = progress,
                previousWajibMillis = previousWajib,
                onOpenSettings = onOpenSettings,
            )
        }

        if (!canExact) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconMedallion(
                                Icons.Filled.AlarmOff,
                                container = Color.White.copy(alpha = 0.35f),
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                size = 36.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Izin alarm tepat waktu belum aktif",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Android membatasi alarm presisi. Aktifkan “Alarms & reminders” untuk aplikasi ini agar pengingat berbunyi tepat waktu.",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    context.startActivity(
                                        Intent(AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                            .setData(android.net.Uri.parse("package:${context.packageName}"))
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.onErrorContainer,
                                contentColor = MaterialTheme.colorScheme.errorContainer,
                            )
                        ) { Text("Aktifkan izin alarm") }
                    }
                }
            }
        }

        item {
            Column {
                Text(
                    "Jadwal hari ini",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${store.method.label} • Ashar ${store.madhab.label}" +
                        if (store.ikhtiyatMinutes > 0) " • ikhtiyat +${store.ikhtiyatMinutes} menit" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Imsak ${Formatters.time(times.imsak, tz)} • Syuruq ${Formatters.time(times.sunrise, tz)} • " +
                        "Sepertiga malam terakhir mulai ${Formatters.time(ScheduleBuilder.lastThirdStartFor(store, dayStart + 86400000L), tz)} (menuju Subuh besok)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        items(reminders, key = { it.id + it.triggerMillis }) { r ->
            ReminderCard(
                reminder = r,
                isNext = r == nextAny,
                isPast = r.triggerMillis <= now,
                tz = tz,
                onClick = { selected = r },
            )
        }

        item {
            Text(
                "Ketuk kartu untuk melihat dalilnya. Waktu dihitung dari posisi matahari " +
                    "untuk ${store.cityName} (${"%.4f".format(store.latitude)}, ${"%.4f".format(store.longitude)}). " +
                    "Ikuti juga pengumuman masjid/otoritas setempat bila ada perbedaan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )
        }
    }

    selected?.let { r ->
        val icon = when (r.kind) {
            ReminderKind.WAJIB -> Icons.Filled.Mosque
            ReminderKind.SUNNAH -> Icons.Filled.AutoAwesome
            ReminderKind.PRE_WAJIB -> Icons.Filled.Alarm
        }
        AlertDialog(
            onDismissRequest = { selected = null },
            icon = {
                IconMedallion(
                    icon,
                    size = 44.dp,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            },
            title = { Text(r.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TimePill(Formatters.time(r.triggerMillis, tz))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            when (r.kind) {
                                ReminderKind.WAJIB -> "Waktu wajib"
                                ReminderKind.SUNNAH -> "Sunnah"
                                ReminderKind.PRE_WAJIB -> "Persiapan"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(r.body, style = MaterialTheme.typography.bodyMedium)
                    if (r.note.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                r.note,
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("Tutup") } }
        )
    }
}

@Composable
private fun HomeHero(
    dayStart: Long,
    tz: TimeZone,
    hijri: String,
    cityName: String,
    nextWajib: Reminder?,
    nextSunnah: Reminder?,
    isFriday: Boolean,
    now: Long,
    progress: Float,
    previousWajibMillis: Long,
    onOpenSettings: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(DeepGreen, DeepGreenDark)))
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.width * 0.52f,
                center = Offset(size.width * 1.02f, size.height * 0.02f),
            )
            drawCircle(
                color = GoldLight.copy(alpha = 0.10f),
                radius = size.width * 0.20f,
                center = Offset(size.width * 0.90f, size.height * 0.90f),
            )
        }
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        Formatters.dateLong(dayStart, tz),
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "$hijri • $cityName",
                        color = Color(0xFFCDEBDA),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            Icons.Filled.Settings,
                            "Pengaturan",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Mosque,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "SHOLAT BERIKUTNYA",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldLight,
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    nextWajib?.title?.removePrefix("Waktu Shalat ") ?: "—",
                    color = Color.White,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    nextWajib?.let { Formatters.time(it.triggerMillis, tz) } ?: "--:--",
                    color = GoldLight,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                )
            }
            if (nextWajib != null) {
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = Color(0xFFCDEBDA),
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "dalam ${Formatters.countdown(nextWajib.triggerMillis, now)}",
                        color = Color(0xFFE8F5EE),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = GoldLight,
                trackColor = Color.White.copy(alpha = 0.18f),
                strokeCap = StrokeCap.Round,
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    Formatters.time(previousWajibMillis, tz),
                    color = Color(0xFFCDEBDA),
                    style = MaterialTheme.typography.labelSmall,
                )
                Text(
                    nextWajib?.let { Formatters.time(it.triggerMillis, tz) } ?: "",
                    color = Color(0xFFCDEBDA),
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            if (nextSunnah != null) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.09f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Sunnah berikutnya",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight,
                            )
                            Text(
                                "${nextSunnah.title} • ${Formatters.time(nextSunnah.triggerMillis, tz)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE8F5EE),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (isFriday) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                Spacer(Modifier.height(10.dp))
                Text(
                    "Hari Jumat — Dzuhur diganti shalat Jumat (2 rakaat). Ba'diyah Jumat 4 rakaat (HR. Muslim 881).",
                    color = Color(0xFFCDEBDA),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun ReminderCard(
    reminder: Reminder,
    isNext: Boolean,
    isPast: Boolean,
    tz: TimeZone,
    onClick: () -> Unit,
) {
    val accent = when (reminder.kind) {
        ReminderKind.WAJIB -> MaterialTheme.colorScheme.primary
        ReminderKind.SUNNAH -> MaterialTheme.colorScheme.secondary
        ReminderKind.PRE_WAJIB -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().alpha(if (isPast) 0.55f else 1f),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isNext) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isNext) 2.dp else 0.dp),
        border = if (isNext) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.width(58.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    Formatters.time(reminder.triggerMillis, tz),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (reminder.kind == ReminderKind.WAJIB)
                        MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier.size(width = 22.dp, height = 3.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.55f))
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                KindTag(reminder.kind)
                Spacer(Modifier.height(4.dp))
                Text(
                    reminder.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    reminder.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isNext) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Filled.NotificationsActive,
                    contentDescription = "Berikutnya",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun KindTag(kind: ReminderKind) {
    val label: String
    val container: Color
    val content: Color
    when (kind) {
        ReminderKind.WAJIB -> {
            label = "Wajib"
            container = MaterialTheme.colorScheme.primary
            content = MaterialTheme.colorScheme.onPrimary
        }
        ReminderKind.SUNNAH -> {
            label = "Sunnah"
            container = MaterialTheme.colorScheme.secondaryContainer
            content = MaterialTheme.colorScheme.onSecondaryContainer
        }
        ReminderKind.PRE_WAJIB -> {
            label = "Persiapan"
            container = MaterialTheme.colorScheme.surfaceVariant
            content = MaterialTheme.colorScheme.onSurfaceVariant
        }
    }
    Tag(label, container, content)
}
