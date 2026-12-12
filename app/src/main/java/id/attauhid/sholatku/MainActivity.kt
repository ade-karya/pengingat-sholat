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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import id.attauhid.sholatku.alarm.AlarmScheduler
import id.attauhid.sholatku.data.*
import id.attauhid.sholatku.ui.*
import id.attauhid.sholatku.widget.PrayerWidgetProvider
import kotlinx.coroutines.delay
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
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
    BERANDA("Beranda", Icons.Filled.Home),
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
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.values().forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepGreen,
                            selectedTextColor = DeepGreen,
                            indicatorColor = SoftGreen
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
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
        store.latitude, store.longitude, store.tahajjudTime
    ) + PrayerKind.values().map { store.isWajibEnabled(it).toString() } +
        SunnahInfo.allScheduled.map { store.isSunnahEnabled(it.id).toString() }).joinToString()
    @Suppress("UNUSED_EXPRESSION") trigger

    val tz = store.timeZone
    val dayStart = ScheduleBuilder.dayStartMillis(now, store)
    val times = remember(trigger, dayStart) { store.prayerTimesFor(dayStart) }
    val reminders = remember(trigger, dayStart) { ScheduleBuilder.buildForDay(store, dayStart) }
    val tomorrowReminders = remember(trigger, dayStart) { ScheduleBuilder.buildForDay(store, dayStart + 86400000L) }
    val allTodayTomorrow = reminders + tomorrowReminders
    val nextWajib = allTodayTomorrow.firstOrNull { it.kind == ReminderKind.WAJIB && it.triggerMillis > now }
    val nextAny = allTodayTomorrow.firstOrNull { it.triggerMillis > now }
    val hijri = IslamicCalendar.fromGregorian(dayStart, tz)
    val isFriday = Calendar.getInstance(tz).apply { timeInMillis = dayStart }
        .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    val canExact = exactAlarmAllowed(context)
    var selected by remember { mutableStateOf<Reminder?>(null) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            // Kartu utama
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(DeepGreen, DeepGreenDark)))
                    .padding(20.dp)
            ) {
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                Formatters.dateLong(dayStart, tz),
                                color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                            )
                            Text("$hijri • ${store.cityName}", color = Color(0xFFCDEBDA), fontSize = 13.sp)
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Filled.Settings, "Pengaturan", tint = Color.White)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("SHOLAT BERIKUTNYA", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            nextWajib?.title?.removePrefix("Waktu Shalat ") ?: "—",
                            color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            nextWajib?.let { Formatters.time(it.triggerMillis, tz) } ?: "",
                            color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold
                        )
                    }
                    if (nextWajib != null) {
                        Text(
                            "dalam ${Formatters.countdown(nextWajib.triggerMillis, now)}",
                            color = Color(0xFFE8F5EE), fontSize = 14.sp
                        )
                    }
                    if (nextAny != null && nextAny != nextWajib && nextAny.kind == ReminderKind.SUNNAH) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Sunnah berikutnya: ${nextAny.title} • ${Formatters.time(nextAny.triggerMillis, tz)}",
                            color = Color(0xFFCDEBDA), fontSize = 13.sp
                        )
                    }
                    if (isFriday) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Hari Jumat — Dzuhur diganti shalat Jumat (2 rakaat). Ba'diyah Jumat: 4 rakaat (HR. Muslim 881).",
                            color = Color(0xFFCDEBDA), fontSize = 12.sp
                        )
                    }
                }
            }
        }

        if (!canExact) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            "Izin alarm tepat waktu belum aktif",
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            "Android membatasi alarm presisi. Aktifkan “Alarms & reminders” untuk aplikasi ini agar pengingat berbunyi tepat waktu.",
                            color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 13.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                context.startActivity(
                                    Intent(AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                        .setData(android.net.Uri.parse("package:${context.packageName}"))
                                )
                            }
                        }) { Text("Aktifkan izin alarm") }
                    }
                }
            }
        }

        item {
            Text(
                "Jadwal hari ini — ${store.method.label} • Ashar ${store.madhab.label}" +
                    if (store.ikhtiyatMinutes > 0) " • ikhtiyat +${store.ikhtiyatMinutes} menit" else "",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
            )
            Text(
                "Imsak ${Formatters.time(times.imsak, tz)} • Syuruq ${Formatters.time(times.sunrise, tz)} • " +
                    "Sepertiga malam terakhir mulai ${Formatters.time(ScheduleBuilder.lastThirdStartFor(store, dayStart + 86400000L), tz)} (menuju Subuh besok)",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(reminders, key = { it.id + it.triggerMillis }) { r ->
            val past = r.triggerMillis <= now
            val isNext = r == nextAny
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isNext) SoftGreen else MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth().alpha(if (past) 0.55f else 1f)
                    .clickable { selected = r }
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(64.dp)) {
                        Text(
                            Formatters.time(r.triggerMillis, tz),
                            fontWeight = FontWeight.Bold, fontSize = 18.sp,
                            color = if (r.kind == ReminderKind.WAJIB) DeepGreen else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            when (r.kind) {
                                ReminderKind.WAJIB -> "WAJIB"
                                ReminderKind.SUNNAH -> "SUNNAH"
                                ReminderKind.PRE_WAJIB -> "PERSIAPAN"
                            },
                            fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            color = if (r.kind == ReminderKind.WAJIB) Gold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(r.title, fontWeight = if (r.kind == ReminderKind.WAJIB) FontWeight.Bold else FontWeight.SemiBold)
                        Text(r.body, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isNext) {
                        Icon(Icons.Filled.NotificationsActive, "Berikutnya", tint = DeepGreen)
                    }
                }
            }
        }

        item {
            Text(
                "Ketuk kartu untuk melihat dalilnya. Waktu dihitung dari posisi matahari " +
                    "untuk ${store.cityName} (${"%.4f".format(store.latitude)}, ${"%.4f".format(store.longitude)}). " +
                    "Ikuti juga pengumuman masjid/otoritas setempat bila ada perbedaan.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
        }
    }

    selected?.let { r ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(r.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${r.body}\n${Formatters.time(r.triggerMillis, tz)}", fontWeight = FontWeight.SemiBold)
                    Text(r.note)
                }
            },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("Tutup") } }
        )
    }
}
