package id.attauhid.sholatku.ui

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.app.AlarmManager
import android.content.pm.PackageManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings as AndroidSettings
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import id.attauhid.sholatku.BuildConfig
import id.attauhid.sholatku.alarm.AlarmHealth
import id.attauhid.sholatku.alarm.AlarmScheduler
import id.attauhid.sholatku.alarm.KhusyukManager
import id.attauhid.sholatku.data.CalculationMethod
import id.attauhid.sholatku.data.Cities
import id.attauhid.sholatku.data.ClockGuard
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.ThemeMode
import id.attauhid.sholatku.alarm.AdhanService
import id.attauhid.sholatku.data.AdzanMode
import id.attauhid.sholatku.data.BackupCodec
import id.attauhid.sholatku.data.BackupManager
import id.attauhid.sholatku.data.HighLatitudeRule
import id.attauhid.sholatku.data.IqamahTiming
import id.attauhid.sholatku.data.Madhab
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.Qibla
import id.attauhid.sholatku.data.SavedPlace
import id.attauhid.sholatku.data.SavedPlacesStore
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.countryFlag
import id.attauhid.sholatku.location.LocationAutoRefresh
import id.attauhid.sholatku.security.AppLock
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.update.AvailableUpdate
import id.attauhid.sholatku.update.UpdateCheck
import id.attauhid.sholatku.update.Updater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// ------------------------------------------------------------------ Pengaturan

/**
 * Status jangkar jam perangkat: bila jam dinding melompat tidak wajar
 * dibanding waktu mononik sejak pemeriksaan terakhir, catatan baru ditandai
 * meragukan dan tidak memperoleh XP sampai jam ditandai ulang di sini.
 * Penandaan ulang dicatat ke jurnal integritas perangkat.
 */
@Composable
private fun ClockIntegritySection() {
    val context = LocalContext.current
    val progress = remember { ProgressStore(context) }
    var clockTick by remember { mutableIntStateOf(0) }
    val snap = remember(clockTick) { ClockGuard.snapshot(context) }
    Column {
        SubLabel("Kejujuran waktu perangkat")
        Spacer(Modifier.height(4.dp))
        Text(
            if (snap.trusted) {
                "Jam perangkat wajar dibanding waktu internal sejak pemeriksaan terakhir."
            } else {
                "Jam perangkat terdeteksi berubah tidak wajar (selisih ±" +
                    "${kotlin.math.abs(snap.driftMs) / 60_000} menit). Catatan baru akan " +
                    "ditandai 'jam meragukan' dan tidak memperoleh XP sampai jam ditandai ulang."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (snap.trusted) MaterialTheme.colorScheme.onSurfaceVariant
            else Color(0xFFB97A00),
        )
        Spacer(Modifier.height(8.dp))
        ChunkyButton(
            text = "Jam sudah benar — tandai ulang",
            onClick = {
                progress.recordClockReanchor()
                clockTick++
            },
            icon = Icons.Filled.Schedule,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    store: SettingsStore,
    gpsMessage: String?,
    onGpsClick: () -> Unit,
    onMosquePermissionClick: () -> Unit,
    onChanged: () -> Unit,
    onDataRestored: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showCityDialog by rememberSaveable { mutableStateOf(false) }
    var showMethodDialog by rememberSaveable { mutableStateOf(false) }
    var permissionTick by remember { mutableIntStateOf(0) }
    var sessionTick by remember { mutableIntStateOf(0) }
    var actionMessage by remember { mutableStateOf<String?>(null) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    val placesStore = remember(context) { SavedPlacesStore(context) }
    var placesVersion by remember { mutableIntStateOf(0) }
    var showSavePlaceDialog by rememberSaveable { mutableStateOf(false) }
    var newPlaceName by rememberSaveable { mutableStateOf("") }

    // Ekspor cadangan JSON lewat SAF (tanpa izin penyimpanan).
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val result = runCatching {
                    val json = BackupManager.exportJson(
                        context,
                        java.time.Instant.now().toString(),
                    )
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Tidak dapat membuka berkas tujuan.")
                }
                withContext(Dispatchers.Main) {
                    actionMessage = result.fold(
                        onSuccess = { "Cadangan berhasil disimpan. Simpan baik-baik: berisi lokasi & jurnal shalat Anda." },
                        onFailure = { "Ekspor gagal: ${it.message ?: "kesalahan tidak diketahui"}" },
                    )
                }
            }
        }
    }

    // Impor: baca berkas, minta konfirmasi dulu sebelum menimpa semua data.
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?.toString(Charsets.UTF_8)
                }.getOrNull()
                withContext(Dispatchers.Main) {
                    if (text.isNullOrBlank()) {
                        actionMessage = "Impor gagal: berkas tidak dapat dibaca."
                    } else if (text.length > BackupCodec.MAX_IMPORT_CHARS) {
                        actionMessage = "Impor gagal: berkas terlalu besar."
                    } else {
                        pendingRestoreJson = text
                    }
                }
            }
        }
    }

    // Pemilih berkas audio adzan pengguna (SAF, izin baca persisten). Satu picker
    // mengisi kedua model preferensi (adhanCustomUri & adzanAudioUri) agar pilihan
    // pengguna konsisten di semua jalur pemutaran.
    val adhanPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            store.adhanCustomUri?.let { old ->
                runCatching {
                    context.contentResolver.releasePersistableUriPermission(
                        android.net.Uri.parse(old), Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }
            val name = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
            }.getOrNull()
            store.setCustomAdhan(uri.toString(), name)
            store.updateAdzanAudioUri(uri.toString())
            store.updateAdhanEnabled(true)
            actionMessage = "Berkas adzan tersimpan dan akan dipakai pada waktu wajib."
            onChanged()
        }
    }
    val adzanAudioLauncher = adhanPicker

    fun clearCustomAdhan() {
        store.adhanCustomUri?.let { old ->
            runCatching {
                context.contentResolver.releasePersistableUriPermission(
                    android.net.Uri.parse(old), Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
        store.setCustomAdhan(null, null)
        store.updateAdzanAudioUri(null)
        onChanged()
    }

    // Segarkan status izin tiap kali layar terlihat lagi (mis. sehabis dialog
    // izin / Pengaturan Android). Sakelar tidak dimatikan diam-diam: status di
    // bawah menampilkan izin yang kurang, dan deteksi otomatis tidak akan
    // berjalan bila izin “selalu” belum diberikan.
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

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "Preferensi",
                title = "Pengaturan",
                subtitle = "Sesuaikan lokasi, metode hisab, dan pengingat. Semua data tersimpan di perangkat Anda.",
            )
        }

        item {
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
                AnimatedVisibility(
                    visible = gpsMessage != null,
                    enter = fadeIn(tween(200)),
                    exit = fadeOut(tween(140)),
                ) {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        InfoNote(gpsMessage ?: "")
                    }
                }
                Spacer(Modifier.height(6.dp))
                InfoNote(
                    "Saat dibuka: koordinat terakhir < 10 menit langsung dipakai tanpa GPS; fix baru paling cepat " +
                        "sekali per 3 menit dan berhenti setelah 6 detik. Jadwal hanya disusun ulang bila berpindah " +
                        "> 1 km atau zona waktu berubah. Nama negara/provinsi/kota dibaca sekali lalu disimpan 30 hari."
                )
                Spacer(Modifier.height(8.dp))
                SettingRow(
                    title = "Pilih kota / wilayah manual",
                    value = store.areaLine(includeDistrict = true),
                    onClick = { showCityDialog = true },
                )
                Spacer(Modifier.height(6.dp))
                SettingRow(
                    title = "Metode perhitungan",
                    value = "${store.method.label} — ${store.method.description}",
                    onClick = { showMethodDialog = true },
                )
                Spacer(Modifier.height(14.dp))
                SubLabel("Tempat tersimpan")
                Spacer(Modifier.height(4.dp))
                Text(
                    "Simpan Rumah, Kantor, atau Masjid langganan untuk berpindah cepat tanpa GPS. " +
                        "Memakai tempat mematikan lokasi otomatis seperti memilih kota manual.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                val places = remember(placesVersion) { placesStore.list() }
                if (places.isEmpty()) {
                    Text(
                        "Belum ada tempat tersimpan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    places.forEach { place ->
                        val isActive = store.activePlaceName.equals(place.name, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isActive) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.5.dp,
                                if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        ) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        place.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        place.areaLine(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (isActive) {
                                    Text(
                                        "Dipakai",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                } else {
                                    TextButton(
                                        onClick = {
                                            store.applySavedPlace(place)
                                            onChanged()
                                            actionMessage = "Tempat “${place.name}” dipakai sebagai lokasi tetap."
                                        },
                                    ) { Text("Pakai", fontWeight = FontWeight.ExtraBold) }
                                }
                                TextButton(
                                    onClick = {
                                        placesStore.delete(place.name)
                                        placesVersion++
                                        if (isActive) store.clearActivePlace()
                                        actionMessage = "Tempat “${place.name}” dihapus."
                                    },
                                ) { Text("Hapus") }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                ChunkyButton(
                    text = "Simpan lokasi saat ini sebagai tempat…",
                    icon = Icons.Filled.LocationOn,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                    onClick = {
                        newPlaceName = store.activePlaceName.ifBlank { store.cityName }
                        showSavePlaceDialog = true
                    },
                )
            }
        }

        item {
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
                    visible = !LocationAutoRefresh.hasBackgroundLocationPermission(context),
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
                InfoNote(
                    "Bila berada dalam ±250 m dari masjid (data OpenStreetMap), shalat tercatat otomatis " +
                        "bernama masjidnya: cek manual +10 XP, terdeteksi di masjid +25 XP, melengkapi 5/5 " +
                        "bonus +20 XP. Verifikasi masjid memerlukan 2 sampel GPS asli berbeda waktu; GPS " +
                        "palsu (mock), akurasi >100 m, dan fix kedaluwarsa tidak dihitung untuk verifikasi " +
                        "(cek manual tetap bisa). Koordinat hanya dikirim ke OpenStreetMap saat pemeriksaan " +
                        "(atau saat menekan tombol masjid); tidak ada akun, peringkat, atau pelacakan " +
                        "berkelanjutan. Bila data masjid tidak ditemukan / internet mati, cek manual tetap berjalan."
                )
                Spacer(Modifier.height(10.dp))
                ClockIntegritySection()
                Spacer(Modifier.height(14.dp))
                IntegrityToolsSection(store)
            }
        }

        item {
            SectionCard("Hisab & Pengingat Awal", icon = Icons.Filled.Explore) {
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
                Spacer(Modifier.height(12.dp))
                SubLabel("Koreksi tanggal Hijriah (± hari dari hitungan tabular)")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(-2, -1, 0, 1, 2).forEach { v ->
                        ChoiceChip(
                            label = when (v) {
                                0 -> "0 (tabular)"
                                else -> if (v < 0) "$v hari" else "+$v hari"
                            },
                            selected = store.hijriCorrectionDays == v,
                        ) { store.updateHijriCorrectionDays(v); onChanged() }
                    }
                }
                Spacer(Modifier.height(6.dp))
                InfoNote(
                    "Sesuaikan bila penetapan resmi setempat (mis. sidang isbat) berbeda sehari-dua dari kalender " +
                        "tabular aplikasi. Koreksi ini berlaku konsisten: label Hijriah, Tarawih, dan puasa sunnah."
                )
                Spacer(Modifier.height(12.dp))
                SubLabel("Lintang tinggi — bila sudut Subuh/Isya tak tercapai")
                Spacer(Modifier.height(6.dp))
                HighLatitudeRule.entries.forEach { rule ->
                    ChoiceRow(
                        title = rule.label,
                        subtitle = rule.description,
                        selected = store.highLatitudeRule == rule,
                    ) { store.updateHighLatitudeRule(rule); onChanged() }
                    Spacer(Modifier.height(7.dp))
                }
                InfoNote("Hanya berdampak di lintang tinggi (kira-kira di atas 48°) pada musim panas, ketika fajar/isya astronomis tak pernah hilang. Di Indonesia pilihan ini tidak mengubah jadwal.")
            }
        }

        item {
            SectionCard("Offset Masjid & Iqamah", icon = Icons.Filled.Mosque) {
                Text(
                    "Geser waktu per shalat untuk mengikuti jadwal resmi masjid setempat, dan atur jeda iqamah. " +
                        "Berlaku pada tampilan, alarm, dan widget.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                listOf(PrayerKind.FAJR, PrayerKind.DHUHR, PrayerKind.ASR, PrayerKind.MAGHRIB, PrayerKind.ISHA)
                    .forEach { kind ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                kind.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    store.setPrayerOffset(kind, store.prayerOffsetMinutes(kind) - 1)
                                    onChanged()
                                },
                            ) { Text("−", fontSize = 20.sp, fontWeight = FontWeight.Black) }
                            Text(
                                formatOffset(store.prayerOffsetMinutes(kind)),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.width(64.dp),
                                textAlign = TextAlign.Center,
                            )
                            TextButton(
                                onClick = {
                                    store.setPrayerOffset(kind, store.prayerOffsetMinutes(kind) + 1)
                                    onChanged()
                                },
                            ) { Text("+", fontSize = 20.sp, fontWeight = FontWeight.Black) }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            IqamahTiming.OPTIONS.forEach { v ->
                                ChoiceChip(
                                    label = "Iqamah $v mnt",
                                    selected = store.iqamahMinutes(kind) == v,
                                ) { store.setIqamahMinutes(kind, v); onChanged() }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                InfoNote("Offset dibatasi ±15 menit. Syuruq & Imsak tidak digeser sendiri-sendiri; Imsak mengikuti Subuh.")
            }
        }

        item {
            SectionCard("Ramadhan & Puasa", icon = Icons.Filled.WbTwilight) {
                SwitchRow(
                    title = "Pengingat imsak Ramadhan",
                    subtitle = "Berbunyi tepat imsak pada hari-hari Ramadhan.",
                    checked = store.imsakRamadanReminderEnabled,
                ) { v -> store.setImsakRamadanReminder(v); onChanged() }
                SwitchRow(
                    title = "Pengingat berbuka (iftar)",
                    subtitle = "Berbunyi saat Maghrib pada hari Ramadhan.",
                    checked = store.iftarRamadanReminderEnabled,
                ) { v -> store.setIftarRamadanReminder(v); onChanged() }
                SwitchRow(
                    title = "Pengingat Lailatul Qadr",
                    subtitle = "Malam ganjil 10 malam terakhir Ramadhan, setelah Isya.",
                    checked = store.laylatulQadrReminderEnabled,
                ) { v -> store.setLaylatulQadrReminder(v); onChanged() }
                SwitchRow(
                    title = "Pengingat imsak puasa sunnah",
                    subtitle = "Hanya pada hari yang dianjurkan: Ayyamul Bidh, Senin–Kamis, Asyura, Arafah, Syawal, Daud.",
                    checked = store.fastingDayReminderEnabled,
                ) { v -> store.setFastingDayReminder(v); onChanged() }
                Spacer(Modifier.height(10.dp))
                SubLabel("Target tadarus Ramadhan (halaman per hari)")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(5, 10, 20, 30).forEach { v ->
                        ChoiceChip(
                            label = "$v hal/hari",
                            selected = store.tadarusGoalPages == v,
                        ) { store.updateTadarusGoalPages(v); onChanged() }
                    }
                }
                Spacer(Modifier.height(6.dp))
                InfoNote("Kalender puasa 30 hari dan kendali Puasa Daud ada di tab Sunnah. Semua tanggal Ramadhan mengikuti kalender tabular + koreksi Hijriah Anda; penetapan resmi (sidang isbat) tetap didahulukan.")
            }
        }

        item {
            SectionCard("Notifikasi & Adzan", icon = Icons.Filled.NotificationsActive) {
                SwitchRow("Bunyikan suara", null, store.soundEnabled) { v ->
                    store.setSound(v); onChanged()
                }
                SwitchRow("Getarkan perangkat", null, store.vibrateEnabled) { v ->
                    store.setVibrate(v); onChanged()
                }
                Spacer(Modifier.height(10.dp))
                SubLabel("Bunyi adzan panjang")
                Spacer(Modifier.height(6.dp))
                AdzanMode.entries.forEach { mode ->
                    ChoiceRow(
                        title = mode.label,
                        subtitle = mode.description,
                        selected = store.adzanMode == mode,
                    ) { store.updateAdzanMode(mode); onChanged() }
                    Spacer(Modifier.height(7.dp))
                }
                Text(
                    if (store.adzanAudioUri != null) {
                        "Memakai berkas adzan pilihan Anda."
                    } else {
                        "Belum memilih berkas adzan — memakai bunyi alarm bawaan perangkat."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                ChunkyButton(
                    text = "Pilih berkas adzan (MP3)",
                    onClick = { adzanAudioLauncher.launch(arrayOf("audio/*")) },
                    icon = Icons.Filled.MusicNote,
                )
                if (store.adzanAudioUri != null) {
                    Spacer(Modifier.height(6.dp))
                    ChunkyButton(
                        text = "Hapus berkas adzan",
                        onClick = {
                            runCatching {
                                store.adzanAudioUri?.let { saved ->
                                    context.contentResolver.releasePersistableUriPermission(
                                        Uri.parse(saved), Intent.FLAG_GRANT_READ_URI_PERMISSION,
                                    )
                                }
                            }
                            store.updateAdzanAudioUri(null)
                            actionMessage = "Berkas adzan dihapus; kembali memakai bunyi alarm perangkat."
                            onChanged()
                        },
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    )
                }
                Spacer(Modifier.height(6.dp))
                ChunkyButton(
                    text = "Tes adzan",
                    onClick = {
                        val started = AdhanService.startTest(context)
                        actionMessage = if (started) {
                            "Adzan tes berbunyi (maks. 20 detik). Ketuk “Hentikan adzan” pada notifikasi untuk berhenti."
                        } else {
                            "Sistem menolak memulai adzan tes. Periksa izin notifikasi di Kesehatan Pengingat."
                        }
                    },
                    icon = Icons.Filled.NotificationsActive,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                )
                AnimatedVisibility(visible = actionMessage != null) {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        InfoNote(actionMessage ?: "")
                    }
                }
                Spacer(Modifier.height(6.dp))
                InfoNote(
                    "Notifikasi shalat wajib kini punya tombol “Sudah shalat” (mencatat + XP manual), “Tunda 10 mnt” " +
                        "(maks. 3×), dan “Hentikan adzan”. Kanal notifikasi dipisah per jenis (adzan / sunnah / " +
                        "persiapan / status masjid) dan tidak dibuat ulang — atur suara kanal lewat Pengaturan " +
                        "sistem aplikasi bila perlu. Pastikan mode Jangan Ganggu tidak memblokir aplikasi."
                )
                if (store.vibrateEnabled) {
                    Spacer(Modifier.height(6.dp))
                    SubLabel("Pola getar")
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        id.attauhid.sholatku.data.VibrationLevel.entries.forEach { level ->
                            ChoiceChip(
                                label = level.label,
                                selected = store.vibrationLevel == level,
                            ) { store.updateVibrationLevel(level); onChanged() }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Pengingat shalat wajib minimal pola Standar agar terasa di saku; “Lembut” berlaku penuh untuk sunnah & persiapan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SwitchRow(
                    title = "Putar rekaman adzan sebagai pengingat",
                    subtitle = if (store.soundEnabled) {
                        "Hanya pada shalat wajib tepat waktu — bukan adzan syar'i masjid."
                    } else {
                        "Aktifkan “Bunyikan suara notifikasi” terlebih dahulu."
                    },
                    checked = store.adhanEnabled,
                    enabled = store.soundEnabled,
                ) { v ->
                    store.updateAdhanEnabled(v); onChanged()
                }
                if (store.adhanEnabled) {
                    Spacer(Modifier.height(8.dp))
                    SubLabel("Sumber suara pengingat")
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ChoiceChip(
                            label = "Rekaman bawaan",
                            selected = !store.hasCustomAdhan,
                        ) { clearCustomAdhan() }
                        ChoiceChip(
                            label = "Berkas saya",
                            selected = store.hasCustomAdhan,
                        ) { adhanPicker.launch(arrayOf("audio/*")) }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (store.hasCustomAdhan) {
                        Text(
                            store.adhanCustomName ?: "Berkas audio pilihan Anda",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "Berkas hanya dibaca dari perangkat Anda (tidak diunggah). " +
                                "Pemutaran berhenti sendiri setelah maksimal 5 menit.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { adhanPicker.launch(arrayOf("audio/*")) }) {
                                Text("Ganti berkas", fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = { clearCustomAdhan() }) {
                                Text("Pakai bawaan", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Text(
                            "Rekaman bawaan aplikasi (±85 detik). Berkas berhenti sendiri setelah selesai.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        TextButton(onClick = { adhanPicker.launch(arrayOf("audio/*")) }) {
                            Text("Pilih berkas audio saya…", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    InfoNote(
                        "Batasan syar'i: rekaman adzan adalah pengingat masuk waktu — BUKAN adzan syar'i. " +
                            "Fatwa Lajnah Daimah: adzan dari rekaman/kaset tidak sah sebagai adzan shalat; " +
                            "yang wajib muadzin mengumandangkan langsung pada waktunya. Karena itu rekaman ini " +
                            "hanya dipakai untuk shalat wajib tepat waktu, tidak dijawab seperti adzan hidup, " +
                            "dan tidak dipakai untuk sunnah, pengingat awal, atau nada dering telepon. " +
                            "Tetap dengarkan dan jawablah adzan masjid yang hidup di sekitar Anda."
                    )
                }
                Spacer(Modifier.height(6.dp))
                InfoNote(
                    "Pastikan mode Jangan Ganggu (DND) tidak memblokir aplikasi, dan baterai tidak dibatasi " +
                        "secara agresif untuk aplikasi ini (Pengaturan baterai → Tanpa batasan), agar alarm tidak " +
                        "terlambat pada sebagian ponsel. Status lengkapnya ada di kartu “Keandalan Alarm” di bawah."
                )
            }
        }

        item {
            SectionCard("Keandalan Alarm", icon = Icons.Filled.Alarm) {
                val snapshot = remember(permissionTick, store.adhanEnabled, store.soundEnabled) {
                    AlarmHealth.read(context, store)
                }
                val issues = AlarmHealth.issues(snapshot)
                var testMsg by remember { mutableStateOf<String?>(null) }
                if (issues.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CheckCircle, null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Semua pemeriksaan lolos — izin, channel, exact alarm, baterai, dan DND tidak menghalangi pengingat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    val critical = issues.count { it.severity == AlarmHealth.Severity.CRITICAL }
                    Text(
                        if (critical > 0) "$critical masalah penting perlu ditindaklanjuti agar pengingat tidak terlewat."
                        else "Tidak ada masalah penting. ${issues.size} catatan opsional:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    issues.forEach { issue ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (issue.severity == AlarmHealth.Severity.CRITICAL) Icons.Filled.Warning
                                else Icons.Filled.Info,
                                null,
                                tint = if (issue.severity == AlarmHealth.Severity.CRITICAL)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    issue.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    issue.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (issue.fix != AlarmHealth.Fix.NONE) {
                                Spacer(Modifier.width(6.dp))
                                TextButton(onClick = {
                                    AlarmHealth.fixIntent(context, issue.fix)?.let { intent ->
                                        runCatching { context.startActivity(intent) }
                                    }
                                }) {
                                    Text("Perbaiki", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        AlarmScheduler.postTestNotification(context)
                        testMsg = if (snapshot.notificationsGranted) {
                            "Notifikasi tes dikirim — periksa panel notifikasi sekarang."
                        } else {
                            "Izin notifikasi belum diberikan: tes tidak akan tampil. Perbaiki di atas."
                        }
                    }) {
                        Text("Tes notifikasi sekarang", fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = {
                        AlarmScheduler.scheduleTestAlarm(context)
                        testMsg = "Alarm tes dijadwalkan 10 detik lagi — dengarkan bunyinya."
                    }) {
                        Text("Tes alarm 10 detik", fontWeight = FontWeight.Bold)
                    }
                }
                if (testMsg != null) {
                    Text(
                        testMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                InfoNote(
                    "Pemeriksaan dibaca ulang tiap Pengaturan ini dibuka kembali. Sebagian ponsel membatasi " +
                        "alarm lewat pembatasan baterai bawaan produsen — bila tes di atas terlambat/tidak " +
                        "berbunyi, tetapkan baterai aplikasi ke “Tanpa batasan”."
                )
            }
        }

        item {
            SectionCard("Mode Khusyuk", icon = Icons.Filled.SelfImprovement) {
                SwitchRow(
                    title = "Otomatis di sekitar shalat wajib",
                    subtitle = "Senyapkan gangguan sebelum–sesudah waktu wajib; pengingat wajib tetap berbunyi.",
                    checked = store.khusyukEnabled,
                ) { v ->
                    store.updateKhusyukEnabled(v); sessionTick++; onChanged()
                }
                if (store.khusyukEnabled) {
                    Spacer(Modifier.height(8.dp))
                    SubLabel("Mulai sebelum shalat wajib")
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(0, 5, 10, 15, 30).forEach { v ->
                            ChoiceChip(
                                label = if (v == 0) "0 menit" else "$v menit",
                                selected = store.khusyukMinutesBefore == v,
                            ) {
                                store.setKhusyukWindow(v, store.khusyukMinutesAfter)
                                sessionTick++; onChanged()
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    SubLabel("Berakhir setelah shalat wajib")
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(0, 5, 10, 15, 30).forEach { v ->
                            ChoiceChip(
                                label = if (v == 0) "0 menit" else "$v menit",
                                selected = store.khusyukMinutesAfter == v,
                            ) {
                                store.setKhusyukWindow(store.khusyukMinutesBefore, v)
                                sessionTick++; onChanged()
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val until = store.khusyukActiveUntil()
                    val nowMs = System.currentTimeMillis()
                    if (until > nowMs) {
                        Text(
                            "Sedang aktif hingga ${Formatters.time(until, store.timeZone)}.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        TextButton(onClick = {
                            KhusyukManager.endSession(context); sessionTick++
                        }) {
                            Text("Akhiri sekarang", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        TextButton(onClick = {
                            KhusyukManager.startManualSession(context); sessionTick++
                        }) {
                            Text("Mulai sekarang (manual)", fontWeight = FontWeight.Bold)
                        }
                    }
                    val policyGranted = remember(permissionTick, sessionTick) {
                        runCatching {
                            context.getSystemService(NotificationManager::class.java)
                                ?.isNotificationPolicyAccessGranted() == true
                        }.getOrDefault(false)
                    }
                    Spacer(Modifier.height(4.dp))
                    if (policyGranted) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CheckCircle, null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                "Akses Jangan Ganggu diberikan — sesi khusyuk memakai DND prioritas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Text(
                            "Tanpa akses DND, sesi hanya membisukan notifikasi aplikasi ini (sunnah & persiapan).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                                )
                            }
                        }) {
                            Text("Izinkan akses Jangan Ganggu…", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    InfoNote(
                        "Selama khusyuk, pengingat shalat wajib tetap berbunyi seperti biasa. Bila memakai DND " +
                            "prioritas, pastikan kategori “Alarm” diizinkan di pengaturan DND Anda. Sesi pulih " +
                            "otomatis pada waktunya, atau akhiri kapan pun dari notifikasi persistennya."
                    )
                }
            }
        }

        item {
            SectionCard("Privasi & Keamanan", icon = Icons.Filled.Lock) {
                var lockMsg by remember { mutableStateOf<String?>(null) }
                val availability = remember(permissionTick) { AppLock.availability(context) }
                SwitchRow(
                    title = "Kunci aplikasi dengan biometrik",
                    subtitle = when (availability) {
                        AppLock.Availability.SUCCESS ->
                            "Buka kunci memakai sidik jari/wajah atau PIN/pola perangkat."
                        AppLock.Availability.UNSUPPORTED ->
                            "Tidak tersedia pada versi Android ini (butuh Android 9+)."
                        AppLock.Availability.NO_HARDWARE ->
                            "Perangkat ini tidak memiliki sensor biometrik."
                        AppLock.Availability.HW_UNAVAILABLE ->
                            "Sensor biometrik sedang tidak tersedia."
                        AppLock.Availability.NONE_ENROLLED ->
                            "Daftarkan sidik jari/wajah atau PIN perangkat di Pengaturan sistem dulu."
                    },
                    checked = store.biometricEnabled,
                ) { v ->
                    if (v) {
                        when (AppLock.availability(context)) {
                            AppLock.Availability.SUCCESS -> {
                                store.updateBiometricEnabled(true)
                                lockMsg = "Kunci biometrik aktif. Aplikasi akan meminta autentikasi saat dibuka berikutnya."
                                onChanged()
                            }
                            AppLock.Availability.UNSUPPORTED ->
                                lockMsg = "Kunci biometrik butuh Android 9 (API 28) atau lebih baru."
                            AppLock.Availability.NO_HARDWARE ->
                                lockMsg = "Perangkat tidak memiliki sensor biometrik."
                            AppLock.Availability.HW_UNAVAILABLE ->
                                lockMsg = "Sensor biometrik sedang tidak tersedia — coba lagi nanti."
                            AppLock.Availability.NONE_ENROLLED ->
                                lockMsg = "Belum ada biometrik/PIN terdaftar. Daftarkan dulu di Pengaturan sistem → Keamanan, lalu aktifkan."
                        }
                    } else {
                        store.updateBiometricEnabled(false)
                        lockMsg = null
                        onChanged()
                    }
                }
                if (lockMsg != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        lockMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                InfoNote(
                    "Kunci ini hanya berlaku saat Anda membuka aplikasi. Pengingat shalat, layar adzan, " +
                        "widget, dan ubin QS tetap berfungsi agar jadwal tidak terlewat — isinya hanya waktu " +
                        "shalat, tanpa data pribadi. Jangan aktifkan bila autentikasi perangkat Anda bermasalah."
                )
            }
        }

        item {
            ReminderHealthCard(store = store, tick = permissionTick, onMessage = { actionMessage = it })
        }

        item {
            SectionCard("Tampilan & Aksesibilitas", icon = Icons.Filled.WbSunny) {
                SubLabel("Mode tema")
                Spacer(Modifier.height(6.dp))
                ThemeMode.entries.forEach { mode ->
                    ChoiceRow(
                        title = mode.label,
                        subtitle = mode.description,
                        selected = store.themeMode == mode,
                    ) { store.updateThemeMode(mode); onChanged() }
                    Spacer(Modifier.height(7.dp))
                }
                SwitchRow(
                    title = "Mode fokus",
                    subtitle = "Sembunyikan misi XP, peti permata, dan peta akhirat dari Beranda.",
                    checked = store.focusMode,
                ) { v -> store.updateFocusMode(v); onChanged() }
                SwitchRow(
                    title = "Kurangi animasi",
                    subtitle = "Matikan confetti dan animasi permata terbang.",
                    checked = store.reduceMotion,
                ) { v -> store.updateReduceMotion(v); onChanged() }
                SwitchRow(
                    title = "Kontras tinggi",
                    subtitle = "Skema hitam-putih pekat untuk keterbacaan maksimal.",
                    checked = store.highContrastEnabled,
                ) { v -> store.setHighContrast(v); onChanged() }
                Spacer(Modifier.height(8.dp))
                SubLabel("Ukuran teks")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(90, 100, 115, 130).forEach { v ->
                        ChoiceChip(
                            label = "$v%",
                            selected = store.textScalePercent == v,
                        ) { store.updateTextScalePercent(v); onChanged() }
                    }
                }
                Spacer(Modifier.height(6.dp))
                InfoNote("Elemen interaktif utama (shalat, amalan, tombol) dapat dibaca TalkBack; ilustrasi dekoratif dilewati. Ukuran teks berlaku untuk seluruh aplikasi.")
            }
        }

        item {
            SectionCard("Cadangan & Pulihkan", icon = Icons.Filled.Refresh) {
                Text(
                    "Ekspor pengaturan dan jurnal shalat (XP, streak, qadha, amalan) ke satu berkas JSON di " +
                        "perangkat Anda, lalu impor lagi bila berganti ponsel atau memasang ulang. Berkas berisi " +
                        "koordinat dan catatan ibadah — simpan secara pribadi, jangan dibagikan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                ChunkyButton(
                    text = "Ekspor cadangan (JSON)",
                    onClick = { exportLauncher.launch("pengingat-sholat-backup.json") },
                    icon = Icons.Filled.Refresh,
                )
                Spacer(Modifier.height(6.dp))
                ChunkyButton(
                    text = "Impor cadangan…",
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "text/*")) },
                    icon = Icons.Filled.Refresh,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                )
                AnimatedVisibility(visible = actionMessage != null) {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        InfoNote(actionMessage ?: "")
                    }
                }
            }
        }

        item {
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

        item {
            UpdateSectionCard()
        }

        item {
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
                        "internet hanya dipakai saat Anda menekan “Periksa pembaruan”, saat lokasi pertama " +
                        "dibaca untuk menemukan negara/provinsi/kota Anda, dan — hanya bila deteksi masjid " +
                        "diaktifkan atau Anda menekan tombol masjid — untuk mencari masjid terdekat di OpenStreetMap.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            SectionCard("Kredit & lisensi") {
                Text(
                    "Ilustrasi permainan: OpenMoji — proyek emoji sumber terbuka (CC BY-SA 4.0, " +
                        "openmoji.org). Ukuran gambar disesuaikan untuk aplikasi ini. " +
                        "Font Nunito: SIL Open Font License 1.1. " +
                        "Rekaman adzan bawaan: “The Adhan — Muslim Call to Prayer” oleh Atcovi, " +
                        "CC0 1.0 (Wikimedia Commons), disunting menjadi mono ±85 detik.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Data masjid: kontributor OpenStreetMap (ODbL). Nama masjid hanya diambil saat " +
                        "pemeriksaan masjid dan tidak disimpan di server mana pun.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            Text(
                "Pengingat Sholat v${BuildConfig.VERSION_NAME} • Dibangun dengan hisab matahari & dalil Al-Qur'an–Hadits sahih.\n" +
                    "Semoga bermanfaat — shalatlah tepat waktu berjamaah. 🤲",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
        }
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
            shape = RoundedCornerShape(24.dp),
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

    if (showSavePlaceDialog) {
        AlertDialog(
            onDismissRequest = { showSavePlaceDialog = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Simpan tempat") },
            text = {
                Column {
                    Text(
                        "Nama untuk lokasi saat ini (${store.areaLine()}):",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newPlaceName,
                        onValueChange = { newPlaceName = it },
                        label = { Text("Nama tempat") },
                        placeholder = { Text("Rumah / Kantor / Masjid …") },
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
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val details = store.locationDetails()
                        val name = newPlaceName.trim().ifBlank { store.cityName }
                        placesStore.save(
                            SavedPlace(
                                name = name,
                                latitude = store.latitude,
                                longitude = store.longitude,
                                timeZoneId = store.timeZoneId,
                                countryCode = details.countryCode,
                                countryName = details.countryName,
                                province = details.province,
                                city = details.city,
                                district = details.district,
                            ),
                        )
                        placesVersion++
                        showSavePlaceDialog = false
                        actionMessage = "Tempat “$name” tersimpan."
                    },
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showSavePlaceDialog = false }) { Text("Batal") }
            },
        )
    }

    val pendingRestore = pendingRestoreJson
    if (pendingRestore != null) {
        val parsed = remember(pendingRestore) { runCatching { BackupCodec.decode(pendingRestore) } }
        AlertDialog(
            onDismissRequest = { pendingRestoreJson = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Pulihkan cadangan?") },
            text = {
                Text(
                    parsed.fold(
                        onSuccess = { data ->
                            val whenText = data.exportedAt.substringBefore('T').ifBlank { "tanpa tanggal" }
                            "Cadangan dibuat $whenText. Semua pengaturan dan jurnal saat ini akan " +
                                "diganti dengan isi berkas ini. Tindakan ini tidak dapat dibatalkan — " +
                                "pertimbangkan ekspor cadangan baru sebelum melanjutkan."
                        },
                        onFailure = { "Berkas ini tidak valid: ${it.message ?: "format tidak dikenali"}" },
                    ),
                )
            },
            confirmButton = {
                if (parsed.isSuccess) {
                    TextButton(
                        onClick = {
                            BackupManager.restore(context, parsed.getOrThrow())
                            pendingRestoreJson = null
                            onChanged()
                            onDataRestored()
                        },
                    ) { Text("Pulihkan semua") }
                } else {
                    TextButton(onClick = { pendingRestoreJson = null }) { Text("Tutup") }
                }
            },
            dismissButton = {
                if (parsed.isSuccess) {
                    TextButton(onClick = { pendingRestoreJson = null }) { Text("Batal") }
                }
            },
        )
    }
}

private fun formatOffset(minutes: Int): String = when {
    minutes == 0 -> "0 mnt"
    minutes > 0 -> "+$minutes mnt"
    else -> "$minutes mnt"
}

@Composable
private fun HealthRow(title: String, status: String, ok: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(9.dp).clip(CircleShape)
                .background(if (ok) MaterialTheme.colorScheme.primary else Color(0xFFB97A00)),
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                status,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Pusat diagnosis pengingat: izin, exact alarm, optimasi baterai, DND,
 * lokasi latar belakang, dan alarm terakhir yang benar-benar berbunyi.
 */
@Composable
private fun ReminderHealthCard(store: SettingsStore, tick: Int, onMessage: (String) -> Unit) {
    val context = LocalContext.current
    // tick dibaca agar status izin segar tiap layar dibuka kembali.
    @Suppress("UNUSED_EXPRESSION") tick
    val notifOk = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    val exactOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() ?: true
    } else {
        true
    }
    val batteryOk = context.getSystemService(PowerManager::class.java)
        ?.isIgnoringBatteryOptimizations(context.packageName) ?: true
    val dndActive = context.getSystemService(NotificationManager::class.java)
        ?.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
    val lastAlarmText = if (store.lastAlarmAt > 0L) {
        val fmt = SimpleDateFormat("EEEE, d MMM yyyy HH:mm", Locale("id", "ID"))
        fmt.format(Date(store.lastAlarmAt)) + " • " + store.lastAlarmLabel.ifBlank { "pengingat" }
    } else {
        "Belum ada pengingat berbunyi sejak pemasangan"
    }

    SectionCard("Kesehatan Pengingat", icon = Icons.Filled.NotificationsActive) {
        HealthRow("Notifikasi", if (notifOk) "Aktif" else "Belum diizinkan — pengingat tidak akan tampil", notifOk)
        HealthRow(
            "Alarm tepat waktu",
            if (exactOk) "Aktif (exact alarm)" else "Belum aktif — Android dapat menunda alarm",
            exactOk,
        )
        if (!exactOk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Spacer(Modifier.height(4.dp))
            ChunkyButton(
                text = "Izinkan alarm tepat waktu",
                icon = Icons.Filled.NotificationsActive,
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                .setData(Uri.parse("package:${context.packageName}")),
                        )
                    }
                },
            )
            Spacer(Modifier.height(4.dp))
        }
        HealthRow(
            "Baterai",
            if (batteryOk) "Tidak dibatasi" else "Dibatasi sistem — alarm dapat terlambat di sebagian ponsel",
            batteryOk,
        )
        HealthRow(
            "Jangan Ganggu (DND)",
            if (dndActive) "Aktif — pastikan kanal aplikasi diizinkan di pengaturan DND" else "Nonaktif",
            !dndActive,
        )
        if (store.mosqueCheckEnabled) {
            val bgOk = LocationAutoRefresh.hasBackgroundLocationPermission(context)
            HealthRow(
                "Lokasi selalu (deteksi masjid)",
                if (bgOk) "Aktif" else "Belum “selalu” — deteksi hanya saat aplikasi dibuka",
                bgOk,
            )
        }
        HealthRow("Alarm terakhir berbunyi", lastAlarmText, store.lastAlarmAt > 0L)
        Spacer(Modifier.height(10.dp))
        ChunkyButton(
            text = "Tes alarm 10 detik",
            icon = Icons.Filled.NotificationsActive,
            onClick = {
                AlarmScheduler.scheduleTest(context)
                onMessage("Tes dijadwalkan 10 detik lagi. Bila berbunyi, jalur alarm dasar sehat.")
            },
        )
        Spacer(Modifier.height(6.dp))
        ChunkyButton(
            text = "Tes adzan",
            icon = Icons.Filled.MusicNote,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            onClick = {
                val started = AdhanService.startTest(context)
                onMessage(
                    if (started) "Adzan tes berbunyi." else "Sistem menolak adzan tes — periksa izin notifikasi.",
                )
            },
        )
        Spacer(Modifier.height(6.dp))
        ChunkyButton(
            text = "Buka pengaturan baterai",
            icon = Icons.Filled.Refresh,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            onClick = {
                val opened = runCatching {
                    context.startActivity(
                        Intent(AndroidSettings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                            .setData(Uri.parse("package:${context.packageName}")),
                    )
                    true
                }.getOrDefault(false)
                if (!opened) {
                    runCatching {
                        context.startActivity(
                            Intent(AndroidSettings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
                        )
                    }
                }
            },
        )
        Spacer(Modifier.height(8.dp))
        InfoNote(
            "Di sebagian ponsel (Xiaomi, Samsung, Oppo/Vivo, dll.) pengingat juga tertahan bila aplikasi " +
                "dikunci dari daftar aplikasi terakhir, dibatasi di latar belakang, atau kanal notifikasi " +
                "aplikasi dimatikan suaranya di Pengaturan sistem. Matikan pembatasan baterai untuk " +
                "aplikasi ini dan jangan bersihkan aplikasi dari recent-apps."
        )
    }
}

@Composable
private fun LocationSummary(store: SettingsStore) {
    val flag = countryFlag(store.countryCode)
    val country = store.countryLabel()
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)),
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
        shape = RoundedCornerShape(24.dp),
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
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)),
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
internal fun SubLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.ExtraBold,
    )
}

@Composable
internal fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
    enabled: Boolean = true,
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
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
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

