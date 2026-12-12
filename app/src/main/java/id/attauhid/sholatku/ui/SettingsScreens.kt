package id.attauhid.sholatku.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.data.*
import kotlin.math.*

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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Pengaturan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        item {
            SectionCard("Lokasi & Jadwal") {
                SettingRow(
                    title = "Kota / Lokasi",
                    value = "${store.cityName} (${"%.4f".format(store.latitude)}, ${"%.4f".format(store.longitude)}) • ${store.timeZoneId.replace('_', ' ')}",
                    onClick = { showCityDialog = true }
                )
                Button(onClick = onGpsClick, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.MyLocation, "GPS")
                    Spacer(Modifier.width(8.dp))
                    Text("Gunakan lokasi GPS saya")
                }
                if (gpsMessage != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(gpsMessage, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(10.dp))
                SettingRow(
                    title = "Metode perhitungan",
                    value = "${store.method.label} — ${store.method.description}",
                    onClick = { showMethodDialog = true }
                )
                Text("Mazhab untuk waktu Ashar:", fontWeight = FontWeight.SemiBold)
                Madhab.values().forEach { m ->
                    Row(
                        Modifier.fillMaxWidth().clickable { store.updateMadhab(m); onChanged() }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = store.madhab == m, onClick = { store.updateMadhab(m); onChanged() })
                        Column {
                            Text(m.label, fontWeight = FontWeight.SemiBold)
                            Text(m.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Ikhtiyat (menit pengaman sebelum waktu wajib):", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 1, 2).forEach { v ->
                        FilterChip(
                            selected = store.ikhtiyatMinutes == v,
                            onClick = { store.setIkhtiyat(v); onChanged() },
                            label = { Text(if (v == 0) "0" else "+$v menit") }
                        )
                    }
                }
                Text(
                    "Kemenag menambahkan ikhtiyat ±2 menit. Jadwal Kemenag resmi juga dapat berbeda 1–2 menit karena ketinggian tempat & pembulatan — bila berbeda, dahulukan jadwal resmi setempat.",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Text("Pengingat awal sebelum waktu wajib:", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            SectionCard("Notifikasi") {
                SwitchRow("Bunyikan suara notifikasi", store.soundEnabled) { v ->
                    store.setSound(v); onChanged()
                }
                SwitchRow("Getarkan perangkat", store.vibrateEnabled) { v ->
                    store.setVibrate(v); onChanged()
                }
                Text(
                    "Pastikan mode Jangan Ganggu (DND) tidak memblokir aplikasi, dan baterai tidak dibatasi " +
                        "secara agresif untuk aplikasi ini (Pengaturan baterai → Tanpa batasan), agar alarm tidak terlambat pada sebagian ponsel.",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SectionCard("Shalat Wajib yang Diingatkan") {
                listOf(PrayerKind.FAJR, PrayerKind.DHUHR, PrayerKind.ASR, PrayerKind.MAGHRIB, PrayerKind.ISHA).forEach { kind ->
                    SwitchRow(
                        title = if (kind == PrayerKind.DHUHR) "Dzuhur (Jumat diganti shalat Jumat)" else kind.label,
                        subtitle = "${kind.rakaat} rakaat • ${kind.arabic}",
                        checked = store.isWajibEnabled(kind)
                    ) { v -> store.setWajibEnabled(kind, v); onChanged() }
                }
                Text(
                    "Pengingat sunnah diatur di tab Sunnah.",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SectionCard("Tentang Hisab & Kehati-hatian") {
                Text(
                    "Aplikasi menghitung waktu matahari (deklinasi & equation of time) untuk koordinat lokasi Anda. " +
                        "Batas Subuh/Isya ditentukan sudut matahari di bawah ufuk sesuai metode yang dipilih " +
                        "(Kemenag: Subuh −20°, Isya −18°). Ini adalah ijtihad hisab para ahli falak — bukan wahyu — " +
                        "sehingga perbedaan 1–3 menit antar lembaga adalah hal yang wajar.",
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Dasar syar'i penentuan waktu: QS. An-Nisa' [4]: 103, QS. Al-Isra' [17]: 78, dan hadits Jibril " +
                        "(HR. Muslim 612). Jika Anda ragu karena berada di perbatasan waktu, masjid terdekat, atau " +
                        "perjalanan jauh, ikuti jadwal resmi (Kemenag setempat) dan tanda-tanda alam/adzan yang terdengar.",
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Tanggal Hijriah yang ditampilkan adalah kalender tabular. Awal Ramadhan/Syawal/Dzulhijjah " +
                        "mengikuti keputusan pemerintah melalui sidang isbat (rukyat/hisab), bukan angka tabular aplikasi ini.",
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Aplikasi bekerja sepenuhnya offline — tidak ada akun, tidak ada pelacakan lokasi, dan koordinat GPS hanya disimpan di perangkat Anda.",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Text(
                "Pengingat Sholat v1.0.0 • Dibangun dengan hisab matahari & dalil Al-Qur'an–Hadits sahih.\n" +
                    "Semoga bermanfaat — shalatlah tepat waktu berjamaah. 🤲",
                fontSize = 12.sp, textAlign = TextAlign.Center,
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
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    val filtered = Cities.all.filter {
                        q.isBlank() || it.name.contains(q, true) || it.province.contains(q, true)
                    }
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        items(filtered) { city ->
                            Row(
                                Modifier.fillMaxWidth().clickable {
                                    store.setCity(city); showCityDialog = false; onChanged()
                                }.padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(city.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${city.province} • ${city.timeZoneId.replace('_', ' ')} • ${"%.2f".format(city.latitude)}, ${"%.2f".format(city.longitude)}",
                                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (city.name == store.cityName && !store.isGps) {
                                    Icon(Icons.Filled.Check, "Terpilih", tint = DeepGreen)
                                }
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
                            Modifier.fillMaxWidth().clickable { store.updateMethod(m); showMethodDialog = false; onChanged() }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = store.method == m, onClick = { store.updateMethod(m); showMethodDialog = false; onChanged() })
                            Column {
                                Text(m.label, fontWeight = FontWeight.SemiBold)
                                Text(m.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepGreen)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Filled.ChevronRight, "Pilih")
    }
}

@Composable
private fun SwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) =
    SwitchRow(title, null, checked, onChange)

@Composable
private fun SwitchRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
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
    val distanceKm = remember(store.latitude, store.longitude) { haversineKm(store.latitude, store.longitude, Qibla.KAABA_LAT, Qibla.KAABA_LNG) }
    val relative = azimuth?.let { ((bearing - it + 360) % 360).toDouble() }

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Arah Kiblat", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Dari ${store.cityName} ke Ka'bah (Makkah): ${"%.1f".format(bearing)}° dari utara " +
                "sejauh ±${"%,.0f".format(distanceKm).replace(',', '.')} km.",
            textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2f; val cy = size.height / 2f
                val radius = min(size.width, size.height) / 2f - 8f
                drawCircle(color = Color(0xFFE3F2E9), radius = radius, center = Offset(cx, cy))
                // Tanda mata angin ikut berputar melawan arah hadap perangkat (azimuth),
                // sehingga "U" selalu menunjukkan utara sebenarnya pada dial.
                val azRad = Math.toRadians((azimuth ?: 0f).toDouble())
                val labels = listOf("U", "T", "S", "B")
                labels.forEach { label ->
                    val angleRad = (when (label) {
                        "U" -> -PI / 2; "T" -> 0.0; "S" -> PI / 2; else -> PI
                    }) - azRad
                    val lx = cx + (radius - 22f) * cos(angleRad).toFloat()
                    val ly = cy + (radius - 22f) * sin(angleRad).toFloat()
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.rgb(27, 94, 58)
                            textSize = 44f; isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                        drawText(label, lx, ly + 15f, paint)
                    }
                }
                // Panah kiblat relatif terhadap arah hadap perangkat
                val rot = relative ?: bearing
                rotate(rot.toFloat(), pivot = Offset(cx, cy)) {
                    // Panah ke atas (Utara)
                    drawLine(DeepGreen, Offset(cx, cy), Offset(cx, cy - radius + 36f), strokeWidth = 10f)
                    val tip = Offset(cx, cy - radius + 28f)
                    drawLine(DeepGreen, tip, Offset(cx - 20f, cy - radius + 58f), strokeWidth = 10f)
                    drawLine(DeepGreen, tip, Offset(cx + 20f, cy - radius + 58f), strokeWidth = 10f)
                }
                drawCircle(Gold, 14f, Offset(cx, cy))
            }
        }

        if (relative != null) {
            val diff = if (relative > 180) relative - 360 else relative
            val instruction = when {
                kotlin.math.abs(diff) <= 5 -> "Tepat menghadap kiblat. Allahu akbar."
                diff > 0 -> "Putar perangkat ${"%.0f".format(diff)}° ke kanan."
                else -> "Putar perangkat ${"%.0f".format(-diff)}° ke kiri."
            }
            Text(instruction, fontWeight = FontWeight.Bold, color = DeepGreen, fontSize = 17.sp, textAlign = TextAlign.Center)
            Text(
                "Arah hadap perangkat saat ini: ${"%.0f".format(azimuth!!)}° dari utara",
                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                "Kompas tidak tersedia / belum ada data sensor. Pegang ponsel mendatar dan jauhkan dari magnet, " +
                    "lalu arah kiblat dari lokasi Anda adalah ${"%.1f".format(bearing)}° dari utara (sejarum jam dari Utara).",
                textAlign = TextAlign.Center, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            "Kalibrasi kompas dengan gerakan angka 8 bila arah tampak meleset. Kiblat dihitung sebagai " +
                "sudut awal great-circle ke Ka'bah (21,4225° U, 39,8262° T) — metode standar penentuan arah kiblat.",
            fontSize = 12.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant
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
