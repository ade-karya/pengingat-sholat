package id.attauhid.sholatku.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.data.*
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    store: SettingsStore,
    gpsMessage: String?,
    onGpsClick: () -> Unit,
    onChanged: () -> Unit,
) {
    var showCityDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                SettingRow(
                    title = "Kota / Lokasi",
                    value = "${store.cityName} (${"%.4f".format(store.latitude)}, ${"%.4f".format(store.longitude)}) • ${store.timeZoneId.replace('_', ' ')}",
                    onClick = { showCityDialog = true }
                )
                FilledTonalButton(onClick = onGpsClick, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.MyLocation, "GPS")
                    Spacer(Modifier.width(8.dp))
                    Text("Gunakan lokasi GPS saya")
                }
                if (gpsMessage != null) {
                    InfoNote(gpsMessage)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow(
                    title = "Metode perhitungan",
                    value = "${store.method.label} — ${store.method.description}",
                    onClick = { showMethodDialog = true }
                )
                SubLabel("Mazhab untuk waktu Ashar")
                Madhab.values().forEach { m ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { store.updateMadhab(m); onChanged() }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = store.madhab == m, onClick = { store.updateMadhab(m); onChanged() })
                        Column(Modifier.padding(start = 2.dp)) {
                            Text(m.label, style = MaterialTheme.typography.titleSmall)
                            Text(
                                m.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SubLabel("Ikhtiyat (menit pengaman sebelum waktu wajib)")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0, 1, 2).forEach { v ->
                        FilterChip(
                            selected = store.ikhtiyatMinutes == v,
                            onClick = { store.setIkhtiyat(v); onChanged() },
                            label = { Text(if (v == 0) "0" else "+$v menit") }
                        )
                    }
                }
                InfoNote(
                    "Kemenag menambahkan ikhtiyat ±2 menit. Jadwal Kemenag resmi juga dapat berbeda 1–2 menit " +
                        "karena ketinggian tempat & pembulatan — bila berbeda, dahulukan jadwal resmi setempat."
                )
                SubLabel("Pengingat awal sebelum waktu wajib")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0, 5, 10, 15).forEach { v ->
                        FilterChip(
                            selected = store.preReminderMinutes == v,
                            onClick = { store.setPreReminder(v); onChanged() },
                            label = { Text(if (v == 0) "Mati" else "$v menit") }
                        )
                    }
                }
            }
        }

        item {
            SectionCard("Notifikasi", icon = Icons.Filled.NotificationsActive) {
                SwitchRow("Bunyikan suara notifikasi", null, store.soundEnabled) { v ->
                    store.setSound(v); onChanged()
                }
                SwitchRow("Getarkan perangkat", null, store.vibrateEnabled) { v ->
                    store.setVibrate(v); onChanged()
                }
                InfoNote(
                    "Pastikan mode Jangan Ganggu (DND) tidak memblokir aplikasi, dan baterai tidak dibatasi " +
                        "secara agresif untuk aplikasi ini (Pengaturan baterai → Tanpa batasan), agar alarm tidak " +
                        "terlambat pada sebagian ponsel."
                )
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
                Text(
                    "Pengingat sunnah diatur di tab Sunnah. Qabliyah dijadwalkan setelah masuk waktu " +
                        "(setelah adzan, sebelum shalat fardhu).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SectionCard("Tentang Hisab & Kehati-hatian", icon = Icons.AutoMirrored.Filled.MenuBook) {
                SubLabel("Cara hisab")
                Text(
                    "Aplikasi menghitung waktu matahari (deklinasi & equation of time) untuk koordinat lokasi Anda. " +
                        "Batas Subuh/Isya ditentukan sudut matahari di bawah ufuk sesuai metode yang dipilih " +
                        "(Kemenag: Subuh −20°, Isya −18°). Ini adalah ijtihad hisab para ahli falak — bukan wahyu — " +
                        "sehingga perbedaan 1–3 menit antar lembaga adalah hal yang wajar.",
                    style = MaterialTheme.typography.bodySmall
                )
                SubLabel("Dasar syar'i")
                Text(
                    "QS. An-Nisa' [4]: 103, QS. Al-Isra' [17]: 78, dan hadits Jibril (HR. Muslim 612). Jika Anda ragu " +
                        "karena berada di perbatasan waktu, masjid terdekat, atau perjalanan jauh, ikuti jadwal resmi " +
                        "(Kemenag setempat) dan tanda-tanda alam/adzan yang terdengar.",
                    style = MaterialTheme.typography.bodySmall
                )
                SubLabel("Kalender Hijriah")
                Text(
                    "Tanggal Hijriah yang ditampilkan adalah kalender tabular. Awal Ramadhan/Syawal/Dzulhijjah " +
                        "mengikuti keputusan pemerintah melalui sidang isbat (rukyat/hisab), bukan angka tabular aplikasi ini.",
                    style = MaterialTheme.typography.bodySmall
                )
                SubLabel("Privasi")
                Text(
                    "Aplikasi bekerja sepenuhnya offline — tidak ada akun, tidak ada pelacakan lokasi, dan koordinat GPS " +
                        "hanya disimpan di perangkat Anda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Text(
                "Pengingat Sholat v1.2.0 • Dibangun dengan hisab matahari & dalil Al-Qur'an–Hadits sahih.\n" +
                    "Semoga bermanfaat — shalatlah tepat waktu berjamaah. 🤲",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showCityDialog) {
        var q by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("Pilih kota") },
            text = {
                Column {
                    OutlinedTextField(
                        value = q, onValueChange = { q = it },
                        label = { Text("Cari kota…") },
                        leadingIcon = { Icon(Icons.Filled.Search, "Cari") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    val filtered = Cities.all.filter {
                        q.isBlank() || it.name.contains(q, true) || it.province.contains(q, true)
                    }
                    if (filtered.isEmpty()) {
                        Text(
                            "Kota tidak ditemukan. Gunakan GPS atau cari nama lain.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        itemsIndexed(filtered) { index, city ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        store.setCity(city); showCityDialog = false; onChanged()
                                    }
                                    .padding(vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(city.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${city.province} • ${city.timeZoneId.replace('_', ' ')} • ${"%.2f".format(city.latitude)}, ${"%.2f".format(city.longitude)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (city.name == store.cityName && !store.isGps) {
                                    Icon(Icons.Filled.Check, "Terpilih", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            if (index != filtered.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    thickness = 0.5.dp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCityDialog = false }) { Text("Tutup") } }
        )
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text("Metode perhitungan") },
            text = {
                Column {
                    CalculationMethod.values().forEach { m ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    store.updateMethod(m); showMethodDialog = false; onChanged()
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = store.method == m,
                                onClick = { store.updateMethod(m); showMethodDialog = false; onChanged() }
                            )
                            Column(Modifier.padding(start = 2.dp)) {
                                Text(m.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    m.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showMethodDialog = false }) { Text("Tutup") } }
        )
    }
}

@Composable
private fun SubLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun InfoNote(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(Icons.Filled.ChevronRight, "Pilih", tint = MaterialTheme.colorScheme.onSurfaceVariant)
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
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            IconMedallion(
                icon,
                container = MaterialTheme.colorScheme.primaryContainer,
                tint = MaterialTheme.colorScheme.primary,
                size = 34.dp,
            )
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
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

// ---------------- Kiblat ----------------

@Composable
fun QiblaScreen(store: SettingsStore) {
    val context = LocalContext.current
    var azimuth by remember { mutableStateOf<Float?>(null) }

    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        var gravity: FloatArray? = null
        var geomagnetic: FloatArray? = null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) gravity = event.values.clone()
                if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) geomagnetic = event.values.clone()
                val g = gravity ?: return
                val m = geomagnetic ?: return
                val r = FloatArray(9)
                if (SensorManager.getRotationMatrix(r, null, g, m)) {
                    val orientation = FloatArray(3)
                    SensorManager.getOrientation(r, orientation)
                    val degrees = Math.toDegrees(orientation[0].toDouble())
                    azimuth = ((degrees + 360) % 360).toFloat()
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (accel != null && magnet != null) {
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME)
            sm.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_GAME)
        }
        onDispose { sm?.unregisterListener(listener) }
    }

    val bearing = remember(store.latitude, store.longitude) { Qibla.bearingDegrees(store.latitude, store.longitude) }
    val distanceKm = remember(store.latitude, store.longitude) {
        haversineKm(store.latitude, store.longitude, Qibla.KAABA_LAT, Qibla.KAABA_LNG)
    }
    val az = azimuth
    val relative = az?.let { ((bearing - it + 360) % 360).toDouble() }

    val dialContainer = MaterialTheme.colorScheme.primaryContainer
    val dialInk = MaterialTheme.colorScheme.onPrimaryContainer
    val accent = MaterialTheme.colorScheme.primary
    val scrollState = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader(
            eyebrow = "Arah Kiblat",
            title = "Kompas Kiblat",
            subtitle = "Dari ${store.cityName} ke Ka'bah (Makkah): ${"%.1f".format(bearing)}° dari utara " +
                "sejauh ±${"%,.0f".format(distanceKm).replace(',', '.')} km.",
        )

        Box(Modifier.size(280.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val radius = min(size.width, size.height) / 2f - 10f

                drawCircle(color = dialContainer, radius = radius, center = Offset(cx, cy))
                drawCircle(
                    color = accent.copy(alpha = 0.22f),
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3f),
                )

                // Tanda derajat setiap 5°; garis panjang tiap 90°.
                for (i in 0 until 72) {
                    val angleRad = Math.toRadians(i * 5.0 - 90.0)
                    val long = i % 18 == 0
                    val outer = radius - 7f
                    val inner = radius - if (long) 21f else 13f
                    drawLine(
                        color = accent.copy(alpha = if (long) 0.65f else 0.22f),
                        start = Offset(
                            cx + cos(angleRad).toFloat() * outer,
                            cy + sin(angleRad).toFloat() * outer,
                        ),
                        end = Offset(
                            cx + cos(angleRad).toFloat() * inner,
                            cy + sin(angleRad).toFloat() * inner,
                        ),
                        strokeWidth = if (long) 4f else 2f,
                        cap = StrokeCap.Round,
                    )
                }

                // Huruf mata angin ikut berputar melawan arah hadap perangkat (azimuth),
                // sehingga "U" selalu menunjukkan utara sebenarnya pada dial.
                val azRad = Math.toRadians((az ?: 0f).toDouble())
                val labels = listOf("U", "T", "S", "B")
                labels.forEach { label ->
                    val angleRad = (when (label) {
                        "U" -> -PI / 2; "T" -> 0.0; "S" -> PI / 2; else -> PI
                    }) - azRad
                    val lx = cx + (radius - 38f) * cos(angleRad).toFloat()
                    val ly = cy + (radius - 38f) * sin(angleRad).toFloat()
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = dialInk.toArgb()
                            textSize = 42f
                            isAntiAlias = true
                            textAlign = android.graphics.Paint.Align.CENTER
                            typeface = android.graphics.Typeface.SERIF
                        }
                        drawText(label, lx, ly + 14f, paint)
                    }
                }

                // Panah kiblat relatif terhadap arah hadap perangkat.
                val rot = relative ?: bearing
                rotate(rot.toFloat(), pivot = Offset(cx, cy)) {
                    drawLine(
                        accent,
                        Offset(cx, cy),
                        Offset(cx, cy - radius + 62f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round,
                    )
                    val tip = Offset(cx, cy - radius + 48f)
                    drawLine(
                        accent,
                        tip,
                        Offset(cx - 17f, cy - radius + 76f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        accent,
                        tip,
                        Offset(cx + 17f, cy - radius + 76f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(Gold, 9f, tip)
                }
                drawCircle(accent, 13f, Offset(cx, cy))
                drawCircle(dialContainer, 5f, Offset(cx, cy))
            }
        }

        if (relative != null) {
            val diff = if (relative > 180) relative - 360 else relative
            val aligned = kotlin.math.abs(diff) <= 5
            val instruction = when {
                aligned -> "Tepat menghadap kiblat. Allahu akbar."
                diff > 0 -> "Putar perangkat ${"%.0f".format(diff)}° ke kanan."
                else -> "Putar perangkat ${"%.0f".format(-diff)}° ke kiri."
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (aligned) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconMedallion(
                        Icons.Filled.Explore,
                        container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                        tint = if (aligned) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 38.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            instruction,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (aligned) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Arah hadap perangkat saat ini: ${"%.0f".format(az!!)}° dari utara",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (aligned) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconMedallion(
                        Icons.Filled.Explore,
                        container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 38.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Kompas belum aktif. Pegang ponsel mendatar dan jauhkan dari magnet, lalu arahkan " +
                            "ke ${"%.1f".format(bearing)}° dari utara.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(
                label = "Arah kiblat",
                value = "${"%.1f".format(bearing)}°",
                icon = Icons.Filled.Explore,
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "Jarak ke Ka'bah",
                value = "±${"%,.0f".format(distanceKm).replace(',', '.')} km",
                icon = Icons.Filled.LocationOn,
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            "Kalibrasi kompas dengan gerakan angka 8 bila arah tampak meleset. Kiblat dihitung sebagai " +
                "sudut awal great-circle ke Ka'bah (21,4225° U, 39,8262° T) — metode standar penentuan arah kiblat.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
    return 2 * r * asin(sqrt(a))
}
