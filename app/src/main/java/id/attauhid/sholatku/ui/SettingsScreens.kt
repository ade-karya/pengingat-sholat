package id.attauhid.sholatku.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import id.attauhid.sholatku.BuildConfig
import id.attauhid.sholatku.data.CalculationMethod
import id.attauhid.sholatku.data.Cities
import id.attauhid.sholatku.data.Madhab
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.Qibla
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.countryFlag
import id.attauhid.sholatku.location.LocationAutoRefresh
import id.attauhid.sholatku.location.MosqueFinder
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.update.AvailableUpdate
import id.attauhid.sholatku.update.UpdateCheck
import id.attauhid.sholatku.update.Updater
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// ------------------------------------------------------------------ Pengaturan

private enum class SettingsPage { Hub, Lokasi, Masjid, Hisab, Notifikasi, Tentang }

private data class SettingsCategory(
    val page: SettingsPage,
    val icon: ImageVector,
    val title: String,
    val summary: String,
)

@Composable
fun SettingsScreen(
    store: SettingsStore,
    gpsMessage: String?,
    onGpsClick: () -> Unit,
    onMosquePermissionClick: () -> Unit,
    onChanged: () -> Unit,
) {
    var showCityDialog by rememberSaveable { mutableStateOf(false) }
    var showMethodDialog by rememberSaveable { mutableStateOf(false) }
    var permissionTick by remember { mutableIntStateOf(0) }
    var pageName by rememberSaveable { mutableStateOf(SettingsPage.Hub.name) }
    val page = SettingsPage.entries.firstOrNull { it.name == pageName } ?: SettingsPage.Hub

    // Segarkan status izin tiap kali layar terlihat lagi (mis. sehabis dialog
    // izin / Pengaturan Android). Sakelar deteksi masjid TIDAK dimatikan
    // diam-diam bila izin "selalu" belum ada: teks status izin pada kartu
    // Masjid & Nilai sudah menjelaskan izin yang masih kurang.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun backToHub() {
        pageName = SettingsPage.Hub.name
    }

    when (page) {
        SettingsPage.Hub -> SettingsHubPage(
            store = store,
            onOpen = { pageName = it.name },
        )
        SettingsPage.Lokasi -> LocationSettingsPage(
            store = store,
            gpsMessage = gpsMessage,
            onGpsClick = onGpsClick,
            onChanged = onChanged,
            onCityClick = { showCityDialog = true },
            onBack = ::backToHub,
        )
        SettingsPage.Masjid -> MosqueSettingsPage(
            store = store,
            gpsMessage = gpsMessage,
            permissionTick = permissionTick,
            onMosquePermissionClick = onMosquePermissionClick,
            onChanged = onChanged,
            onBack = ::backToHub,
        )
        SettingsPage.Hisab -> HisabSettingsPage(
            store = store,
            onChanged = onChanged,
            onMethodClick = { showMethodDialog = true },
            onBack = ::backToHub,
        )
        SettingsPage.Notifikasi -> NotificationSettingsPage(
            store = store,
            onChanged = onChanged,
            onBack = ::backToHub,
        )
        SettingsPage.Tentang -> AboutSettingsPage(onBack = ::backToHub)
    }

    if (showCityDialog) {
        CityPickerDialog(store = store, onDismiss = { showCityDialog = false }) {
            showCityDialog = false
            onChanged()
        }
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Metode perhitungan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    CalculationMethod.entries.forEach { m ->
                        ChoiceRow(
                            title = m.label,
                            subtitle = m.description,
                            selected = store.method == m,
                        ) {
                            store.updateMethod(m)
                            showMethodDialog = false
                            onChanged()
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showMethodDialog = false }) { Text("Tutup") } },
        )
    }
}

// ------------------------------------------------------------------ Hub kategori

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsHubPage(store: SettingsStore, onOpen: (SettingsPage) -> Unit) {
    val categories = listOf(
        SettingsCategory(
            page = SettingsPage.Lokasi,
            icon = Icons.Filled.LocationOn,
            title = "Lokasi & Jadwal",
            summary = store.areaLine(includeDistrict = true),
        ),
        SettingsCategory(
            page = SettingsPage.Masjid,
            icon = Icons.Filled.Mosque,
            title = "Masjid & Nilai",
            summary = if (store.mosqueCheckEnabled) {
                "Deteksi masjid aktif • shalat wajib yang diingatkan"
            } else {
                "Deteksi masjid nonaktif • shalat wajib yang diingatkan"
            },
        ),
        SettingsCategory(
            page = SettingsPage.Hisab,
            icon = Icons.Filled.Explore,
            title = "Hisab & Pengingat Awal",
            summary = "${store.method.label} • ${store.madhab.label}",
        ),
        SettingsCategory(
            page = SettingsPage.Notifikasi,
            icon = Icons.Filled.NotificationsActive,
            title = "Notifikasi",
            summary = when {
                store.soundEnabled && store.vibrateEnabled -> "Suara & getar aktif"
                store.soundEnabled -> "Suara aktif, getar mati"
                store.vibrateEnabled -> "Suara mati, getar aktif"
                else -> "Suara & getar mati"
            },
        ),
        SettingsCategory(
            page = SettingsPage.Tentang,
            icon = Icons.AutoMirrored.Filled.MenuBook,
            title = "Tentang & Pembaruan",
            summary = "Versi ${BuildConfig.VERSION_NAME} • tentang hisab, kredit & lisensi",
        ),
    )

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "Preferensi",
                title = "Pengaturan",
                subtitle = "Sesuaikan lokasi, metode hisab, dan pengingat. Semua data tersimpan di perangkat Anda.",
            )
        }
        item {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 600.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        categories.chunked(2).forEach { rowCategories ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowCategories.forEach { category ->
                                    SettingsCategoryCard(
                                        icon = category.icon,
                                        title = category.title,
                                        summary = category.summary,
                                        modifier = Modifier.weight(1f),
                                    ) { onOpen(category.page) }
                                }
                                if (rowCategories.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        categories.forEach { category ->
                            SettingsCategoryCard(
                                icon = category.icon,
                                title = category.title,
                                summary = category.summary,
                                modifier = Modifier.fillMaxWidth(),
                            ) { onOpen(category.page) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryCard(
    icon: ImageVector,
    title: String,
    summary: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    ChunkyCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(icon, size = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "Buka",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

// ------------------------------------------------------------------ Halaman detail

@Composable
private fun SettingsDetailHeader(
    eyebrow: String,
    title: String,
    subtitle: String,
    onBack: () -> Unit,
) {
    Column {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 0.dp,
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Kembali",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        ScreenHeader(eyebrow = eyebrow, title = title, subtitle = subtitle)
    }
}

@Composable
private fun SettingsDetailPage(
    eyebrow: String,
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    content: LazyListScope.() -> Unit,
) {
    BackHandler { onBack() }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SettingsDetailHeader(eyebrow = eyebrow, title = title, subtitle = subtitle, onBack = onBack)
        }
        content()
    }
}

@Composable
private fun GpsMessageNote(gpsMessage: String?) {
    AnimatedVisibility(
        visible = gpsMessage != null,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(140)),
    ) {
        Column {
            Spacer(Modifier.height(8.dp))
            InfoNote(gpsMessage ?: "")
            Spacer(Modifier.height(6.dp))
        }
    }
}

// ------------------------------------------------------------------ Lokasi & Jadwal

@Composable
private fun LocationSettingsPage(
    store: SettingsStore,
    gpsMessage: String?,
    onGpsClick: () -> Unit,
    onChanged: () -> Unit,
    onCityClick: () -> Unit,
    onBack: () -> Unit,
) {
    SettingsDetailPage(
        eyebrow = "Pengaturan",
        title = "Lokasi & Jadwal",
        subtitle = "Wilayah yang dipakai untuk menyusun jadwal shalat.",
        onBack = onBack,
    ) {
        item {
            LocationSettingsCard(
                store = store,
                gpsMessage = gpsMessage,
                onGpsClick = onGpsClick,
                onChanged = onChanged,
                onCityClick = onCityClick,
            )
        }
    }
}

@Composable
private fun LocationSettingsCard(
    store: SettingsStore,
    gpsMessage: String?,
    onGpsClick: () -> Unit,
    onChanged: () -> Unit,
    onCityClick: () -> Unit,
) {
    SectionCard("Lokasi & Jadwal", icon = Icons.Filled.LocationOn) {
        LocationSummary(store)
        Spacer(Modifier.height(8.dp))
        SwitchRow(
            title = "Lokasi otomatis saat dibuka",
            subtitle = "GPS disegarkan dengan jeda aman tiap aplikasi dibuka; memilih kota manual mematikannya.",
            checked = store.autoLocation,
            icon = Icons.Filled.MyLocation,
        ) { v -> store.updateAutoLocation(v); onChanged() }
        Spacer(Modifier.height(8.dp))
        ChunkyButton(
            text = "Perbarui lokasi sekarang",
            onClick = onGpsClick,
            icon = Icons.Filled.MyLocation,
        )
        GpsMessageNote(gpsMessage)
        InfoNote(
            "Saat dibuka: koordinat terakhir < 10 menit langsung dipakai tanpa GPS; fix baru paling cepat " +
                "sekali per 3 menit dan berhenti setelah 6 detik. Jadwal hanya disusun ulang bila berpindah " +
                "> 1 km atau zona waktu berubah. Nama negara/provinsi/kota dibaca sekali lalu disimpan 30 hari."
        )
        Spacer(Modifier.height(8.dp))
        SettingRow(
            title = "Pilih kota / wilayah manual",
            value = store.areaLine(includeDistrict = true),
            onClick = onCityClick,
        )
    }
}

// ------------------------------------------------------------------ Masjid & Nilai

@Composable
private fun MosqueSettingsPage(
    store: SettingsStore,
    gpsMessage: String?,
    permissionTick: Int,
    onMosquePermissionClick: () -> Unit,
    onChanged: () -> Unit,
    onBack: () -> Unit,
) {
    SettingsDetailPage(
        eyebrow = "Pengaturan",
        title = "Masjid & Nilai",
        subtitle = "Deteksi masjid, XP, dan shalat wajib yang diingatkan.",
        onBack = onBack,
    ) {
        item {
            MosqueSettingsCard(
                store = store,
                gpsMessage = gpsMessage,
                permissionTick = permissionTick,
                onMosquePermissionClick = onMosquePermissionClick,
                onChanged = onChanged,
            )
        }
        item {
            WajibPrayerSettingsCard(store = store, onChanged = onChanged)
        }
    }
}

@Composable
private fun MosqueSettingsCard(
    store: SettingsStore,
    gpsMessage: String?,
    permissionTick: Int,
    onMosquePermissionClick: () -> Unit,
    onChanged: () -> Unit,
) {
    val context = LocalContext.current
    SectionCard("Masjid & Nilai (XP)", icon = Icons.Filled.Mosque) {
        val permissionStatus = remember(permissionTick, store.mosqueCheckEnabled) {
            when {
                !store.mosqueCheckEnabled -> "Nonaktif — lokasi tidak dibaca pada jam shalat."
                LocationAutoRefresh.hasBackgroundLocationPermission(context) ->
                    "Izin “selalu” aktif: lokasi dibaca pada rentang shalat wajib."
                LocationAutoRefresh.hasLocationPermission(context) ->
                    "Baru izin “saat aplikasi dibuka”. Izinkan “selalu” agar deteksi berjalan pada jam shalat."
                else -> "Izin lokasi belum diberikan."
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(9.dp).clip(CircleShape)
                    .background(
                        when {
                            store.mosqueCheckEnabled &&
                                LocationAutoRefresh.hasBackgroundLocationPermission(context) ->
                                MaterialTheme.colorScheme.primary
                            store.mosqueCheckEnabled -> Color(0xFFB97A00)
                            else -> MaterialTheme.colorScheme.outline
                        }
                    )
            )
            Spacer(Modifier.width(8.dp))
            Text(
                permissionStatus,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(6.dp))
        SwitchRow(
            title = "Deteksi masjid pada jam shalat",
            subtitle = "Izinkan aplikasi membaca lokasi pada rentang tiap shalat wajib untuk mengetahui masjidnya.",
            checked = store.mosqueCheckEnabled,
            icon = Icons.Filled.Mosque,
        ) { enabled ->
            store.updateMosqueCheckEnabled(enabled)
            if (enabled) {
                onMosquePermissionClick()
            } else {
                MosqueCheck.cancelFollowUps(context, store)
            }
            onChanged()
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Rentang baca lokasi — mulai masuk waktu (adzan) sampai Ba'diyah selesai: " +
                "Subuh ±20 menit, Dzuhur ±35 menit, Jumat ±30 menit, Ashar ±25 menit " +
                "(tanpa Ba'diyah), Maghrib ±20 menit, Isya ±30 menit. Pemeriksaan dilakukan " +
                "saat adzan, 10 menit kemudian (setelah iqamah), dan 3 menit sebelum rentang berakhir. " +
                "Di rentang itu pula tombol “Saya di masjid sekarang” di Beranda dapat dipakai " +
                "(izin aplikasi dibuka sudah cukup untuk tombol ini).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        AnimatedVisibility(
            visible = store.mosqueCheckEnabled ||
                !LocationAutoRefresh.hasBackgroundLocationPermission(context),
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(120)),
        ) {
            Column {
                ChunkyButton(
                    text = "Izinkan lokasi selalu",
                    onClick = {
                        store.updateMosqueCheckEnabled(true)
                        onMosquePermissionClick()
                        onChanged()
                    },
                    icon = Icons.Filled.MyLocation,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                )
                Spacer(Modifier.height(8.dp))
            }
        }
        GpsMessageNote(gpsMessage)
        InfoNote(
            "Bila berada dalam ±250 m dari masjid (data Google Maps), shalat tercatat otomatis " +
                "bernama masjidnya: cek manual +10 XP, terdeteksi di masjid +25 XP, melengkapi 5/5 " +
                "bonus +20 XP. Koordinat hanya dikirim ke Google Maps (Places API) saat pemeriksaan " +
                "(atau saat menekan tombol masjid); tidak ada akun, peringkat, atau pelacakan " +
                "berkelanjutan. Pencarian memakai kuota gratis Google Maps yang dibatasi per " +
                "perangkat, jadi pemakaian normal tetap gratis. Bila data masjid tidak ditemukan / " +
                "internet mati, cek manual tetap berjalan. Bila masjid di lokasi Anda belum " +
                "terpetakan, tombol cek masjid di Beranda menawarkan untuk membuka Google Maps guna " +
                "menambahkan tempat di titik Anda. Data masjid: Google Maps (${MosqueFinder.ATTRIBUTION})."
        )
    }
}

@Composable
private fun WajibPrayerSettingsCard(store: SettingsStore, onChanged: () -> Unit) {
    SectionCard("Shalat Wajib yang Diingatkan", icon = Icons.Filled.Mosque) {
        listOf(PrayerKind.FAJR, PrayerKind.DHUHR, PrayerKind.ASR, PrayerKind.MAGHRIB, PrayerKind.ISHA).forEach { kind ->
            SwitchRow(
                title = if (kind == PrayerKind.DHUHR) "Dzuhur (Jumat diganti shalat Jumat)" else kind.label,
                subtitle = "${kind.rakaat} rakaat • ${kind.arabic}",
                checked = store.isWajibEnabled(kind),
                icon = wajibIcon(kind),
            ) { v -> store.setWajibEnabled(kind, v); onChanged() }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Pengingat sunnah diatur di tab Sunnah. Qabliyah dijadwalkan setelah masuk waktu " +
                "(setelah adzan, sebelum shalat fardhu).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// ------------------------------------------------------------------ Hisab & Pengingat Awal

@Composable
private fun HisabSettingsPage(
    store: SettingsStore,
    onChanged: () -> Unit,
    onMethodClick: () -> Unit,
    onBack: () -> Unit,
) {
    SettingsDetailPage(
        eyebrow = "Pengaturan",
        title = "Hisab & Pengingat Awal",
        subtitle = "Metode hisab, mazhab Ashar, dan pengingat awal.",
        onBack = onBack,
    ) {
        item {
            HisabSettingsCard(
                store = store,
                onChanged = onChanged,
                onMethodClick = onMethodClick,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HisabSettingsCard(
    store: SettingsStore,
    onChanged: () -> Unit,
    onMethodClick: () -> Unit,
) {
    SectionCard("Hisab & Pengingat Awal", icon = Icons.Filled.Explore) {
        SettingRow(
            title = "Metode perhitungan",
            value = "${store.method.label} — ${store.method.description}",
            onClick = onMethodClick,
        )
        Spacer(Modifier.height(12.dp))
        SubLabel("Mazhab untuk waktu Ashar")
        Spacer(Modifier.height(6.dp))
        Madhab.entries.forEach { m ->
            ChoiceRow(
                title = m.label,
                subtitle = m.description,
                selected = store.madhab == m,
            ) { store.updateMadhab(m); onChanged() }
            Spacer(Modifier.height(7.dp))
        }
        SubLabel("Ikhtiyat — menit pengaman sebelum waktu wajib")
        Spacer(Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(0, 1, 2).forEach { v ->
                ChoiceChip(
                    label = if (v == 0) "0 menit" else "+$v menit",
                    selected = store.ikhtiyatMinutes == v,
                ) { store.setIkhtiyat(v); onChanged() }
            }
        }
        Spacer(Modifier.height(8.dp))
        InfoNote(
            "Kemenag menambahkan ikhtiyat ±2 menit. Jadwal Kemenag resmi juga dapat berbeda 1–2 menit " +
                "karena ketinggian tempat & pembulatan — bila berbeda, dahulukan jadwal resmi setempat."
        )
        Spacer(Modifier.height(12.dp))
        SubLabel("Pengingat awal sebelum waktu wajib")
        Spacer(Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(0, 5, 10, 15).forEach { v ->
                ChoiceChip(
                    label = if (v == 0) "Mati" else "$v menit",
                    selected = store.preReminderMinutes == v,
                ) { store.setPreReminder(v); onChanged() }
            }
        }
    }
}

// ------------------------------------------------------------------ Notifikasi

@Composable
private fun NotificationSettingsPage(
    store: SettingsStore,
    onChanged: () -> Unit,
    onBack: () -> Unit,
) {
    SettingsDetailPage(
        eyebrow = "Pengaturan",
        title = "Notifikasi",
        subtitle = "Suara dan getaran pengingat shalat.",
        onBack = onBack,
    ) {
        item {
            NotificationSettingsCard(store = store, onChanged = onChanged)
        }
    }
}

@Composable
private fun NotificationSettingsCard(store: SettingsStore, onChanged: () -> Unit) {
    SectionCard("Notifikasi", icon = Icons.Filled.NotificationsActive) {
        SwitchRow("Bunyikan suara notifikasi", null, store.soundEnabled) { v ->
            store.setSound(v); onChanged()
        }
        SwitchRow("Getarkan perangkat", null, store.vibrateEnabled) { v ->
            store.setVibrate(v); onChanged()
        }
        Spacer(Modifier.height(6.dp))
        InfoNote(
            "Pastikan mode Jangan Ganggu (DND) tidak memblokir aplikasi, dan baterai tidak dibatasi " +
                "secara agresif untuk aplikasi ini (Pengaturan baterai → Tanpa batasan), agar alarm tidak " +
                "terlambat pada sebagian ponsel."
        )
    }
}

// ------------------------------------------------------------------ Tentang & Pembaruan

@Composable
private fun AboutSettingsPage(onBack: () -> Unit) {
    SettingsDetailPage(
        eyebrow = "Pengaturan",
        title = "Tentang & Pembaruan",
        subtitle = "Pembaruan aplikasi, cara hisab, dan kredit.",
        onBack = onBack,
    ) {
        item {
            UpdateSectionCard()
        }
        item {
            AboutHisabSettingsCard()
        }
        item {
            CreditsSettingsCard()
        }
        item {
            SettingsVersionFooter()
        }
    }
}

@Composable
private fun AboutHisabSettingsCard() {
    SectionCard("Tentang Hisab & Kehati-hatian", icon = Icons.AutoMirrored.Filled.MenuBook) {
        SubLabel("Cara hisab")
        Spacer(Modifier.height(3.dp))
        Text(
            "Aplikasi menghitung waktu matahari (deklinasi & equation of time) untuk koordinat lokasi Anda. " +
                "Batas Subuh/Isya ditentukan sudut matahari di bawah ufuk sesuai metode yang dipilih " +
                "(Kemenag: Subuh −20°, Isya −18°). Ini adalah ijtihad hisab para ahli falak — bukan wahyu — " +
                "sehingga perbedaan 1–3 menit antar lembaga adalah hal yang wajar.",
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(10.dp))
        SubLabel("Dasar syar'i")
        Spacer(Modifier.height(3.dp))
        Text(
            "QS. An-Nisa' [4]: 103, QS. Al-Isra' [17]: 78, dan hadits Jibril (HR. Muslim 612). Jika Anda ragu " +
                "karena berada di perbatasan waktu, masjid terdekat, atau perjalanan jauh, ikuti jadwal resmi " +
                "(Kemenag setempat) dan tanda-tanda alam/adzan yang terdengar.",
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(10.dp))
        SubLabel("Kalender Hijriah")
        Spacer(Modifier.height(3.dp))
        Text(
            "Tanggal Masehi berganti tengah malam, sedangkan tanggal Hijriah yang ditampilkan aplikasi " +
                "berganti saat Maghrib (matahari terbenam): sesudah Maghrib label Hijriah sudah memakai " +
                "tanggal Islam berikutnya, dan penentu malam Ramadhan/Tarawih mengikuti tanggal Islam " +
                "pada malam itu. Angka harinya adalah kalender tabular (dapat berbeda ±1 hari dari " +
                "hisab/rukyat setempat); awal Ramadhan/Syawal/Dzulhijjah mengikuti keputusan pemerintah " +
                "melalui sidang isbat, bukan angka tabular aplikasi ini.",
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(10.dp))
        SubLabel("Privasi")
        Spacer(Modifier.height(3.dp))
        Text(
            "Tidak ada akun dan tidak ada pelacakan. Koordinat dan nama wilayah hanya disimpan di perangkat; " +
                "internet hanya dipakai saat Anda menekan “Periksa pembaruan”, dan saat lokasi pertama " +
                "dibaca untuk menemukan negara/provinsi/kota Anda.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CreditsSettingsCard() {
    SectionCard("Kredit & lisensi") {
        Text(
            "Ilustrasi permainan: OpenMoji — proyek emoji sumber terbuka (CC BY-SA 4.0, " +
                "openmoji.org). Ukuran gambar disesuaikan untuk aplikasi ini. " +
                "Font Nunito: SIL Open Font License 1.1.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Data masjid: Google Maps (${MosqueFinder.ATTRIBUTION}). Nama masjid hanya diambil " +
                "saat pemeriksaan masjid dan tidak disimpan di server mana pun.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsVersionFooter() {
    Text(
        "Pengingat Sholat v${BuildConfig.VERSION_NAME} • Dibangun dengan hisab matahari & dalil Al-Qur'an–Hadits sahih.\n" +
            "Semoga bermanfaat — shalatlah tepat waktu berjamaah. 🤲",
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun LocationSummary(store: SettingsStore) {
    val flag = countryFlag(store.countryCode)
    val country = store.countryLabel()
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center,
            ) {
                if (flag.isNotBlank()) {
                    Text(flag, fontSize = 22.sp, lineHeight = 24.sp)
                } else {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    store.areaLine(includeDistrict = true),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    buildString {
                        if (country.isNotBlank()) append(country)
                        append(" • ")
                        append(store.timeZoneId.replace('_', ' '))
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "%.4f, %.4f".format(store.latitude, store.longitude) +
                        if (store.autoLocation) " • Otomatis" else " • Manual",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            if (store.isGps) {
                Tag(
                    "GPS",
                    container = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun CityPickerDialog(store: SettingsStore, onDismiss: () -> Unit, onPicked: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query) { Cities.search(query) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = { Text("Pilih kota / wilayah") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Cari kota, provinsi, negara, kode…") },
                    leadingIcon = { Icon(Icons.Filled.Search, "Cari") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Ketik “ID” untuk Indonesia, atau nama provinsi/negara. Di luar daftar ini, gunakan GPS agar wilayah Anda terbaca otomatis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                if (filtered.isEmpty()) {
                    Text(
                        "Kota tidak ditemukan. Gunakan GPS atau cari nama lain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
                LazyColumn(
                    Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    items(filtered, key = { "${it.countryCode}-${it.name}-${it.latitude}" }) { city ->
                        val selected = !store.isGps && city.name == store.cityName &&
                            city.countryCode == store.countryCode
                        val container by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            animationSpec = tween(180),
                            label = "cityRowColor",
                        )
                        Surface(
                            onClick = {
                                store.setCity(city)
                                onPicked()
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = container,
                            border = BorderStroke(
                                1.5.dp,
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            tonalElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    countryFlag(city.countryCode).ifBlank { "•" },
                                    fontSize = 19.sp,
                                    modifier = Modifier.width(30.dp),
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(city.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        "${city.province} • ${city.countryName} (${city.countryCode})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        "${city.timeZoneId.replace('_', ' ')} • %.2f, %.2f".format(city.latitude, city.longitude),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = "Terpilih",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } },
    )
}

// ------------------------------------------------------------------ Pembaruan

@Composable
private fun UpdateSectionCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var available by remember { mutableStateOf<AvailableUpdate?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var upToDate by remember { mutableStateOf(false) }

    fun check() {
        if (checking) return
        checking = true
        upToDate = false
        message = null
        scope.launch {
            when (val result = Updater.checkForUpdate()) {
                is UpdateCheck.Available -> available = result.update
                UpdateCheck.UpToDate -> upToDate = true
                is UpdateCheck.Failed -> message = result.message
            }
            checking = false
        }
    }

    SectionCard("Pembaruan aplikasi", icon = Icons.Filled.SystemUpdate) {
        Text(
            "Versi terpasang ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}). " +
                "Pemeriksaan hanya berjalan saat Anda menekan tombol. Aplikasi tidak mengunduh atau memasang APK sendiri; " +
                "bila ada versi baru, halaman rilis resmi dibuka di browser.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))

        AnimatedVisibility(visible = upToDate, enter = fadeIn(tween(200)), exit = fadeOut(tween(140))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    "Anda sudah memakai versi terbaru.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        val update = available
        AnimatedVisibility(
            visible = update != null,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(140)),
        ) {
            if (update != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "Versi ${update.versionName} tersedia",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            buildString {
                                if (update.sizeBytes > 0) {
                                    append("%.1f MB".format(update.sizeBytes / 1_000_000.0))
                                }
                                if (update.publishedAt.isNotBlank()) {
                                    if (isNotEmpty()) append(" • ")
                                    append(update.publishedAt.substringBefore('T'))
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.80f),
                        )
                        if (update.notes.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                update.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.90f),
                                maxLines = 8,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Unduh hanya dari halaman rilis resmi ini, lalu pasang lewat browser/pengelola berkas Anda.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        AnimatedVisibility(visible = message != null, enter = fadeIn(tween(180)), exit = fadeOut(tween(120))) {
            Column {
                message?.let { InfoNote(it) }
                Spacer(Modifier.height(8.dp))
            }
        }

        when {
            update != null -> {
                ChunkyButton(
                    text = "Buka halaman rilis & unduh",
                    onClick = {
                        Updater.openReleasePage(context, update).onFailure { error ->
                            message = error.message ?: "Tidak dapat membuka browser."
                        }
                    },
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Halaman rilis resmi di GitHub dibuka di browser Anda. Unduh APK di sana, lalu pasang lewat browser/pengelola berkas — aplikasi tidak memasang APK apa pun sendiri.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            else -> {
                ChunkyButton(
                    text = if (checking) "Memeriksa…" else "Periksa pembaruan",
                    onClick = { check() },
                    icon = Icons.Filled.Refresh,
                    enabled = !checking,
                )
            }
        }
    }
}

// ------------------------------------------------------------------ Komponen baris

@Composable
private fun SubLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.ExtraBold,
    )
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                label,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                maxLines = 1,
            )
        },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            containerColor = MaterialTheme.colorScheme.surface,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.primary,
            borderWidth = 1.5.dp,
            selectedBorderWidth = 1.5.dp,
        ),
    )
}

@Composable
private fun ChoiceRow(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    val container by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(180),
        label = "choiceRowColor",
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = container,
        border = BorderStroke(
            2.dp,
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    ) {
        Row(Modifier.padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null)
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (selected) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Terpilih",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
private fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(2.dp))
                Text(
                    value,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.ChevronRight, "Pilih", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    icon: ImageVector? = null,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            IconMedallion(
                icon,
                container = if (checked) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
                tint = if (checked) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                size = 36.dp,
            )
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private fun wajibIcon(kind: PrayerKind): ImageVector = when (kind) {
    PrayerKind.FAJR -> Icons.Filled.WbTwilight
    PrayerKind.DHUHR -> Icons.Filled.WbSunny
    PrayerKind.ASR -> Icons.Filled.LightMode
    PrayerKind.MAGHRIB -> Icons.Filled.WbTwilight
    PrayerKind.ISHA -> Icons.Filled.NightsStay
    else -> Icons.Filled.Mosque
}

