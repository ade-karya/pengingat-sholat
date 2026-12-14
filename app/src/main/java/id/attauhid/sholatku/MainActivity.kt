package id.attauhid.sholatku

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.adaptive.navigationsuite.ExperimentalMaterial3AdaptiveNavigationSuiteApi
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.window.core.layout.WindowWidthSizeClass
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.MaterialTheme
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
import id.attauhid.sholatku.data.prayerTimesFor
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.location.OsmAuth
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ThemeMode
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
        handleOsmRedirect(intent)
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOsmRedirect(intent)
    }

    /** Balik dari login OAuth OpenStreetMap di browser: tukar code -> token. */
    private fun handleOsmRedirect(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme != "sholatku" || data.host != "osm-auth") return
        lifecycleScope.launch {
            OsmAuth.handleRedirect(this@MainActivity, data).fold(
                onSuccess = { name ->
                    Toast.makeText(
                        this@MainActivity,
                        if (name != null) {
                            "Berhasil masuk OpenStreetMap sebagai $name"
                        } else {
                            "Berhasil masuk OpenStreetMap"
                        },
                        Toast.LENGTH_LONG,
                    ).show()
                },
                onFailure = { e ->
                    Toast.makeText(
                        this@MainActivity,
                        "Gagal masuk OpenStreetMap: ${e.message ?: "kesalahan tidak diketahui"}",
                        Toast.LENGTH_LONG,
                    ).show()
                },
            )
        }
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
                val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
                val darkTheme = when (store.themeMode) {
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                    ThemeMode.SYSTEM -> systemDark
                }
                PengingatSholatTheme(
                    darkTheme = darkTheme,
                    highContrast = store.highContrastEnabled,
                ) {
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

@OptIn(
    ExperimentalMaterial3AdaptiveNavigationSuiteApi::class,
    ExperimentalMaterial3AdaptiveApi::class,
)
@Composable
private fun AppRoot(store: SettingsStore, progress: ProgressStore) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(Tab.BERANDA) }

    // Notifikasi izin deteksi masjid membuka aplikasi langsung di Pengaturan.
    LaunchedEffect(Unit) {
        val activity = context as? ComponentActivity
        if (activity?.intent?.getBooleanExtra(MosqueCheck.EXTRA_OPEN_MOSQUE_SETTINGS, false) == true) {
            tab = Tab.ATUR
            activity.intent.removeExtra(MosqueCheck.EXTRA_OPEN_MOSQUE_SETTINGS)
        }
    }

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

    fun checkMosqueFromBar() {
        val nowMs = System.currentTimeMillis()
        val dayStart = ScheduleBuilder.dayStartMillis(nowMs, store)
        val times = store.prayerTimesFor(dayStart)
        val candidate = listOf(
            PrayerKind.FAJR to times.fajr,
            PrayerKind.DHUHR to times.dhuhr,
            PrayerKind.ASR to times.asr,
            PrayerKind.MAGHRIB to times.maghrib,
            PrayerKind.ISHA to times.isha,
        ).lastOrNull { it.second <= nowMs }
        if (candidate == null) {
            Toast.makeText(context, "Belum masuk waktu shalat hari ini.", Toast.LENGTH_SHORT).show()
            return
        }
        if (!LocationAutoRefresh.hasLocationPermission(context)) {
            Toast.makeText(context, "Izinkan lokasi dulu agar masjid terdekat dapat dicari.", Toast.LENGTH_SHORT).show()
            requestGps()
            return
        }
        val (kind, _) = candidate
        Toast.makeText(
            context,
            "Mencari lokasi dan masjid terdekat (bisa sampai ±30 detik)…",
            Toast.LENGTH_SHORT,
        ).show()
        scope.launch {
            val result = MosqueCheck.checkNow(context, kind, dayStart)
            val gemsText = if (result.gemsGained > 0) " +${result.gemsGained} permata." else ""
            Toast.makeText(context, result.message + gemsText, Toast.LENGTH_LONG).show()
        }
    }

    if (!store.onboardingDone) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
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
        }
    } else {
        // Tata letak adaptif pola nowinandroid: NavigationSuiteScaffold memilih
        // bilah bawah (ponsel), rel (tablet potret), atau drawer (layar lebar).
        // Di ponsel, bilah bawah memakai BottomBarView template Fitness App
        // (bar putih + tombol lingkaran tengah untuk cek masjid).
        val windowAdaptiveInfo = currentWindowAdaptiveInfo()

        @Composable
        fun tabsContent() {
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
                        Tab.DALIL -> DalilScreen(windowAdaptiveInfo)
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

        if (windowAdaptiveInfo.windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    FitnessBottomBar(
                        selected = tab,
                        onSelect = { tab = it },
                        onCenterClick = { checkMosqueFromBar() },
                    )
                },
            ) { padding ->
                Box(
                    Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    tabsContent()
                }
            }
        } else {
            NavigationSuiteScaffold(
                layoutType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(windowAdaptiveInfo),
                navigationSuiteItems = {
                    Tab.entries.forEach { item ->
                        item(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                },
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground,
                navigationSuiteColors = NavigationSuiteDefaults.colors(
                    navigationBarContainerColor = MaterialTheme.colorScheme.surface,
                    navigationRailContainerColor = MaterialTheme.colorScheme.surface,
                    navigationDrawerContainerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        Modifier
                            .then(
                                when (windowAdaptiveInfo.windowSizeClass.windowWidthSizeClass) {
                                    WindowWidthSizeClass.EXPANDED -> Modifier.widthIn(max = 840.dp)
                                    WindowWidthSizeClass.MEDIUM -> Modifier.widthIn(max = 720.dp)
                                    else -> Modifier
                                }
                            )
                            .fillMaxSize()
                    ) {
                        tabsContent()
                    }
                }
            }
        }
    }
}

@Composable
private fun FitnessBottomBar(
    selected: Tab,
    onSelect: (Tab) -> Unit,
    onCenterClick: () -> Unit,
) {
    // BottomBarView template Fitness App: bar putih elevasi tinggi, tab di kiri-kanan,
    // dan tombol lingkaran bergradien biru (#2633C5 -> #6A88E5) menonjol di tengah.
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 16.dp,
        tonalElevation = 0.dp,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FitnessTabIcon(Tab.BERANDA, selected == Tab.BERANDA, onSelect)
                FitnessTabIcon(Tab.SUNNAH, selected == Tab.SUNNAH, onSelect)
                Spacer(Modifier.width(64.dp))
                FitnessTabIcon(Tab.DALIL, selected == Tab.DALIL, onSelect)
                FitnessTabIcon(Tab.KIBLAT, selected == Tab.KIBLAT, onSelect)
                FitnessTabIcon(Tab.ATUR, selected == Tab.ATUR, onSelect)
            }
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-38).dp)
                    .size(76.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    Modifier
                        .padding(8.dp)
                        .size(60.dp)
                        .shadow(
                            16.dp, CircleShape, clip = false,
                            spotColor = Color(0xFF2633C5).copy(alpha = 0.4f),
                            ambientColor = Color(0xFF2633C5).copy(alpha = 0.4f),
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF2633C5), Color(0xFF6A88E5))
                            )
                        )
                        .clickable(onClick = onCenterClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Mosque,
                        contentDescription = "Saya di masjid sekarang",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.FitnessTabIcon(
    item: Tab,
    selected: Boolean,
    onSelect: (Tab) -> Unit,
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary
    else Color(0xFF8A9BA8)
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable { onSelect(item) }
            .padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(item.icon, contentDescription = item.label, tint = tint, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(3.dp))
        Text(
            item.label,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = tint,
            maxLines = 1,
        )
    }
}

