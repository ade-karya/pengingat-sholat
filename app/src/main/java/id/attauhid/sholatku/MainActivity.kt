package id.attauhid.sholatku

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import id.attauhid.sholatku.alarm.AlarmScheduler
import id.attauhid.sholatku.data.ClockGuard
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.location.LocationAutoRefresh
import id.attauhid.sholatku.security.AppLock
import id.attauhid.sholatku.ui.DalilScreen
import id.attauhid.sholatku.ui.HomeScreen
import id.attauhid.sholatku.ui.OnboardingScreen
import id.attauhid.sholatku.ui.PengingatSholatTheme
import id.attauhid.sholatku.ui.QiblaScreen
import id.attauhid.sholatku.ui.SettingsScreen
import id.attauhid.sholatku.ui.SunnahScreen
import id.attauhid.sholatku.widget.PrayerWidgetProvider
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var store: SettingsStore
    private lateinit var progress: ProgressStore
    private var appUnlocked = true
    private var lockPromptShown = false

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        store = SettingsStore(this)
        progress = ProgressStore.get(this)
        AlarmScheduler.ensureChannel(this)
        // Kunci biometrik (opt-in): hanya pada pembuatan baru yang belum
        // pernah terverifikasi; rotasi/rekreasi sesi yang sudah terbuka tidak
        // dikunci ulang. Bila perangkat tidak bisa mengautentikasi, jangan
        // kunci (sakelar di Pengaturan juga menolak diaktifkan pada kondisi itu).
        val restoredUnlocked = savedInstanceState?.getBoolean(STATE_UNLOCKED, false) == true
        appUnlocked = restoredUnlocked ||
            !store.biometricEnabled ||
            AppLock.availability(this) != AppLock.Availability.SUCCESS
        showContent()
    }

    private fun showContent() {
        setContent {
            val density = androidx.compose.ui.platform.LocalDensity.current
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(
                    density = density.density,
                    fontScale = density.fontScale * (store.textScalePercent / 100f),
                ),
            ) {
                // Ukuran teks & kontras tinggi dibaca sebagai snapshot state
                // agar perubahan di Pengaturan langsung berlaku tanpa restart;
                // gerbang kunci biometrik (bila aktif) membungkus AppRoot.
                PengingatSholatTheme(highContrast = store.highContrastEnabled) {
                    if (appUnlocked) {
                        AppRoot(store, progress)
                    } else {
                        LockScreen(onRetry = { promptLock() })
                    }
                }
            }
        }
    }
    private fun promptLock() {
        if (appUnlocked) return
        AppLock.prompt(
            activity = this,
            onSuccess = {
                appUnlocked = true
                lockPromptShown = false
                showContent()
            },
            onCancel = { finish() },
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_UNLOCKED, appUnlocked)
    }

    override fun onResume() {
        super.onResume()
        // Majukan jangkar jam bila wajar; lompatan jam tidak wajar terdeteksi
        // pada pencatatan berikutnya (lihat ClockGuard).
        ClockGuard.snapshot(this)
        if (!appUnlocked && !lockPromptShown) {
            lockPromptShown = true
            promptLock()
        }
        // Selalu segarkan jadwal saat aplikasi kembali terlihat.
        AlarmScheduler.scheduleAll(this, store)
        PrayerWidgetProvider.updateAll(this)
        // Lokasi otomatis: satu kali per pembukaan/foreground, dengan jeda agar
        // GPS tidak menyala terus-menerus dan boros baterai.
        lifecycleScope.launch {
            val locationChanged = LocationAutoRefresh.refreshIfNeeded(this@MainActivity, store)
            if (locationChanged) {
                AlarmScheduler.scheduleAll(this@MainActivity, store)
                PrayerWidgetProvider.updateAll(this@MainActivity)
            }
        }
    }
}

private const val STATE_UNLOCKED = "unlocked"

@Composable
private fun LockScreen(onRetry: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                "Aplikasi Terkunci",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Text(
                "Autentikasi dengan biometrik atau kredensial perangkat untuk membuka jadwal dan catatan Anda.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = onRetry) {
                Text("Buka kunci", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    BERANDA("Hari Ini", Icons.Filled.Home),
    SUNNAH("Sunnah", Icons.Filled.WbSunny),
    DALIL("Dalil", Icons.AutoMirrored.Filled.MenuBook),
    KIBLAT("Kiblat", Icons.Filled.Explore),
    ATUR("Atur", Icons.Filled.Settings),
}

@Composable
private fun AppRoot(store: SettingsStore, progress: ProgressStore) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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
        // Selama onboarding belum selesai, izin notifikasi diminta dari langkah
        // onboarding (dengan penjelasan) — bukan dialog mendadak di awal.
        if (store.onboardingDone &&
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        reschedule()
    }

    // Izin & pengambilan lokasi GPS.
    var gpsMessage by remember { mutableStateOf<String?>(null) }
    var pendingBackgroundAfterForeground by remember { mutableStateOf(false) }

    // Android 11+ tidak lagi menampilkan dialog permission untuk
    // ACCESS_BACKGROUND_LOCATION; satu-satunya jalur adalah Pengaturan aplikasi.
    fun openBackgroundLocationSettings() {
        gpsMessage = "Di Android 11 ke atas, izin lokasi “Selalu” hanya bisa diberikan di " +
            "Pengaturan aplikasi. Aktifkan “Izinkan selalu”, lalu kembali ke aplikasi."
        runCatching {
            context.startActivity(
                Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.parse("package:${context.packageName}"))
            )
        }
    }

    // Izin lokasi latar belakang (Android 10+): hanya diminta sesudah izin
    // foreground diberikan, untuk deteksi masjid pada waktu shalat wajib.
    val backgroundLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        gpsMessage = if (granted) {
            "Izin “selalu” diberikan. Deteksi masjid akan membaca lokasi pada rentang waktu shalat wajib hingga Ba'diyah selesai."
        } else if (store.mosqueCheckEnabled) {
            "Izin “selalu” belum diberikan. Deteksi masjid pada jam shalat memerlukan izin “Selalu” agar berjalan dari latar belakang."
        } else {
            "Izin lokasi latar belakang belum diberikan."
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            gpsMessage = "Mencari lokasi dan membaca wilayah…"
            scope.launch {
                gpsMessage = LocationAutoRefresh.refreshNow(context, store)
                reschedule()
            }
            if (pendingBackgroundAfterForeground &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                !LocationAutoRefresh.hasBackgroundLocationPermission(context)
            ) {
                pendingBackgroundAfterForeground = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    openBackgroundLocationSettings()
                } else {
                    backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                }
            } else {
                pendingBackgroundAfterForeground = false
            }
        } else {
            pendingBackgroundAfterForeground = false
            gpsMessage = "Izin lokasi ditolak. Pilih kota secara manual di Pengaturan."
        }
    }
    fun requestGps() {
        locationLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    fun requestMosqueLocationPermission() {
        when {
            LocationAutoRefresh.hasBackgroundLocationPermission(context) -> {
                gpsMessage = "Izin lokasi sudah lengkap. Deteksi masjid aktif pada rentang waktu shalat wajib."
            }
            !LocationAutoRefresh.hasLocationPermission(context) -> {
                pendingBackgroundAfterForeground = true
                requestGps()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                openBackgroundLocationSettings()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            }
            else -> {
                gpsMessage = "Deteksi masjid aktif."
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (store.onboardingDone) {
                AppBottomBar(
                    selected = tab,
                    onSelect = { tab = it },
                )
            }
        },
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
          if (!store.onboardingDone) {
            OnboardingScreen(
                store = store,
                onRequestGps = { requestGps() },
                onRequestNotifications = {
                    if (Build.VERSION.SDK_INT >= 33) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                onFinish = {
                    store.completeOnboarding()
                    reschedule()
                },
            )
          } else {
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    (fadeIn() + slideInHorizontally { if (forward) it / 8 else -it / 8 }) togetherWith
                        (fadeOut() + slideOutHorizontally { if (forward) -it / 8 else it / 8 })
                },
                label = "tabTransition",
            ) { current ->
                when (current) {
                    Tab.BERANDA -> HomeScreen(
                        store = store,
                        progress = progress,
                        onOpenSettings = { tab = Tab.ATUR },
                        onOpenSunnah = { tab = Tab.SUNNAH },
                        onOpenKiblat = { tab = Tab.KIBLAT },
                        onOpenDalil = { tab = Tab.DALIL },
                        onRequestGps = { requestGps() },
                    )
                    Tab.SUNNAH -> SunnahScreen(store, onChanged = { reschedule() })
                    Tab.DALIL -> DalilScreen()
                    Tab.KIBLAT -> QiblaScreen(store)
                    Tab.ATUR -> SettingsScreen(
                        store = store,
                        gpsMessage = gpsMessage,
                        onGpsClick = { requestGps() },
                        onMosquePermissionClick = { requestMosqueLocationPermission() },
                        onChanged = { reschedule() },
                        onDataRestored = {
                            // Store di memori masih memegang data lama: bangun ulang Activity.
                            (context as? ComponentActivity)?.recreate()
                        },
                    )
                }
            }
          }
        }
    }
}

@Composable
private fun AppBottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    // Bilah navigasi melayang: pil permukaan dengan garis rambut, jauh dari
    // tepi layar. Tab aktif ditandai latar zamrud lembut + titik kuningan
    // kecil di bawah label — diganti dari bar penuh selebar layar.
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
            ),
            shadowElevation = 10.dp,
            tonalElevation = 0.dp,
        ) {
            Row(
                Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tab.entries.forEach { item ->
                    val active = item == selected
                    val scale by animateFloatAsState(
                        targetValue = if (active) 1.06f else 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
                        label = "navScale-${item.name}",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onSelect(item) }
                            .padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .graphicsLayer { scaleX = scale; scaleY = scale }
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                item.icon,
                                contentDescription = item.label,
                                tint = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Spacer(Modifier.size(3.dp))
                        Text(
                            item.label,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.size(3.dp))
                        // Titik penanda tab aktif (selalu diruang agar layout stabil).
                        Box(
                            Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.secondary
                                    else Color.Transparent
                                )
                        )
                    }
                }
            }
        }
    }
}


