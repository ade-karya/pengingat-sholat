package id.attauhid.sholatku.ui

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Display
import android.view.Surface
import android.hardware.display.DisplayManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.data.PrayerCalculator
import id.attauhid.sholatku.data.Qibla
import id.attauhid.sholatku.data.SettingsStore
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Kompas kiblat yang halus dan jujur soal akurasinya.
 *
 * Sumber arah mengikuti praktik terbaik Android:
 * 1. `TYPE_ROTATION_VECTOR` (fusion accelerometer+magnetometer+gyroscope di
 *    sistem) — paling stabil; cadangan `TYPE_GEOMAGNETIC_ROTATION_VECTOR`,
 *    terakhir accelerometer + magnetometer dengan low-pass filter.
 * 2. Heading diluruskan mengikuti rotasi layar (`remapCoordinateSystem`).
 * 3. Heading magnetik dikoreksi deklination (`GeomagneticField`, model WMM)
 *    menjadi utara sejati — kiblat dihitung dari koordinat geografis.
 * 4. Heading dihaluskan dengan filter sudut yang aman di batas 0°/360°
 *    (rata-rata vektor sin/cos), lalu jarum/dial dianimasikan dengan spring
 *    kritis (tanpa overshoot) — tidak bergetar dan tidak berputar balik.
 * 5. Akurasi sensor (`onAccuracyChanged` + estimasi `values[4]`) ditampilkan;
 *    bila rendah pengguna diajak mengkalibrasi gerakan-8.
 */
private enum class QiblaMode { COMPASS, SUN }

@Composable
fun QiblaScreen(store: SettingsStore) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var qiblaMode by remember { mutableStateOf(QiblaMode.COMPASS) }
    var sunNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(qiblaMode) {
        if (qiblaMode == QiblaMode.SUN) {
            while (true) {
                delay(30_000)
                sunNow = System.currentTimeMillis()
            }
        }
    }

    var trueAzimuth by remember { mutableStateOf<Float?>(null) }
    var pitchDeg by remember { mutableFloatStateOf(0f) }
    var rollDeg by remember { mutableFloatStateOf(0f) }
    var accuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_UNRELIABLE) }
    var headingAccuracyDeg by remember { mutableStateOf<Float?>(null) }

    val bearing = remember(store.latitude, store.longitude) {
        Qibla.bearingDegrees(store.latitude, store.longitude)
    }
    val distanceKm = remember(store.latitude, store.longitude) {
        haversineKm(store.latitude, store.longitude, Qibla.KAABA_LAT, Qibla.KAABA_LNG)
    }
    // Deklination magnetik di lokasi pengguna (utara sejati = magnetik + ini).
    val declination = remember(store.latitude, store.longitude) {
        runCatching {
            GeomagneticField(
                store.latitude.toFloat(),
                store.longitude.toFloat(),
                0f,
                System.currentTimeMillis(),
            ).declination
        }.getOrDefault(0f)
    }

    // Sensor hanya berjalan saat layar terlihat; aplikasi yang ditekan Home
    // tidak boleh tetap membaca sensor di latar belakang.
    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isResumed = true
                Lifecycle.Event.ON_PAUSE -> isResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(store.latitude, store.longitude, declination, isResumed) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sm?.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR)
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        var gravity: FloatArray? = null
        var geomagnetic: FloatArray? = null

        // Filter sudut aman 0/360: rata-rata berjalan dari vektor (sin, cos).
        var sinAcc = 0f
        var cosAcc = 1f
        var headingInit = false
        var pitchSmooth = 0f
        var rollSmooth = 0f
        var attitudeInit = false

        fun displayRotation(): Int {
            val dm = context.getSystemService(DisplayManager::class.java)
            return dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
        }

        fun acceptOrientation(rotationMatrix: FloatArray) {
            val (xAxis, yAxis) = when (displayRotation()) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            val remapped = FloatArray(9)
            SensorManager.remapCoordinateSystem(rotationMatrix, xAxis, yAxis, remapped)
            val orientation = FloatArray(3)
            SensorManager.getOrientation(remapped, orientation)

            val rawDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360) % 360).toFloat()
            val rad = Math.toRadians(rawDeg.toDouble())
            val alpha = 0.22f
            if (!headingInit) {
                sinAcc = sin(rad).toFloat(); cosAcc = cos(rad).toFloat(); headingInit = true
            } else {
                sinAcc += alpha * (sin(rad).toFloat() - sinAcc)
                cosAcc += alpha * (cos(rad).toFloat() - cosAcc)
            }
            val magnetic = ((Math.toDegrees(atan2(sinAcc.toDouble(), cosAcc.toDouble())) + 360) % 360)
                .toFloat()
            trueAzimuth = ((magnetic + declination) % 360f + 360f) % 360f

            val pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
            val roll = Math.toDegrees(orientation[2].toDouble()).toFloat()
            if (!attitudeInit) {
                pitchSmooth = pitch; rollSmooth = roll; attitudeInit = true
            } else {
                pitchSmooth += 0.2f * (pitch - pitchSmooth)
                rollSmooth += 0.2f * (roll - rollSmooth)
            }
            pitchDeg = pitchSmooth
            rollDeg = rollSmooth
        }

        fun lowPass(input: FloatArray, output: FloatArray?): FloatArray {
            if (output == null) return input.clone()
            for (i in 0..2) output[i] += 0.15f * (input[i] - output[i])
            return output
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR,
                    Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                        val r = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(r, event.values)
                        acceptOrientation(r)
                        if (event.values.size >= 5) {
                            val est = event.values[4]
                            headingAccuracyDeg = if (est > 0f) {
                                Math.toDegrees(est.toDouble()).toFloat()
                            } else null
                        }
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        gravity = lowPass(event.values, gravity)
                        val g = gravity ?: return
                        val m = geomagnetic ?: return
                        val r = FloatArray(9)
                        if (SensorManager.getRotationMatrix(r, null, g, m)) acceptOrientation(r)
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        geomagnetic = lowPass(event.values, geomagnetic)
                        val g = gravity ?: return
                        val m = geomagnetic ?: return
                        val r = FloatArray(9)
                        if (SensorManager.getRotationMatrix(r, null, g, m)) acceptOrientation(r)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracyValue: Int) {
                if (sensor?.type == Sensor.TYPE_ROTATION_VECTOR ||
                    sensor?.type == Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR ||
                    sensor?.type == Sensor.TYPE_MAGNETIC_FIELD
                ) {
                    accuracy = accuracyValue
                }
            }
        }

        if (isResumed) {
            if (rotationSensor != null) {
                sm?.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_GAME)
            } else {
                if (accel != null) sm?.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME)
                if (magnet != null) sm?.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_GAME)
            }
        }
        onDispose { sm?.unregisterListener(listener) }
    }

    val az = trueAzimuth
    val relative = az?.let { ((bearing - it + 360) % 360).toDouble() }
    val diff = relative?.let { if (it > 180) it - 360 else it }
    val tiltDeg = sqrt(pitchDeg * pitchDeg + rollDeg * rollDeg)
    val flat = tiltDeg < 15f
    val aligned = diff != null && abs(diff) <= 5

    // Dial dianimasikan mengikuti heading (di-unwrap agar tidak berputar balik
    // melewati 0°/360°) dengan spring kritis: halus tanpa overshoot.
    var azimuthTarget by remember { mutableFloatStateOf(az?.toFloat() ?: bearing.toFloat()) }
    LaunchedEffect(az) {
        val raw = az ?: return@LaunchedEffect
        azimuthTarget = nearestEquivalent(azimuthTarget, raw)
    }
    val animatedAzimuth by animateFloatAsState(
        targetValue = azimuthTarget,
        animationSpec = spring(dampingRatio = 1f, stiffness = 240f),
        label = "qiblaDial",
    )

    LaunchedEffect(aligned, flat) {
        if (aligned && flat) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    val accent = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.onPrimaryContainer
    // Warna ditangkap di luar Canvas (DrawScope bukan konteks @Composable).
    val dialSurface = MaterialTheme.colorScheme.surface
    val dialContainerSoft = MaterialTheme.colorScheme.primaryContainer
    val ringColor by animateColorAsState(
        targetValue = if (aligned && flat) accent else accent.copy(alpha = 0.28f),
        animationSpec = tween(220),
        label = "qiblaRing",
    )

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "Arah Kiblat",
                title = "Kompas Kiblat",
                subtitle = "Dari ${store.areaLine(includeDistrict = true)} ke Ka'bah (Makkah): " +
                    "${"%.1f".format(bearing)}° dari utara sejauh ±${"%,.0f".format(distanceKm).replace(',', '.')} km. " +
                    "Putar ponsel sampai panah emas sejajar penanda atas.",
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = qiblaMode == QiblaMode.COMPASS,
                    onClick = { qiblaMode = QiblaMode.COMPASS },
                    label = { Text("Kompas") },
                    leadingIcon = {
                        androidx.compose.material3.Icon(
                            Icons.Filled.Explore, null,
                            modifier = Modifier.size(17.dp),
                        )
                    },
                )
                FilterChip(
                    selected = qiblaMode == QiblaMode.SUN,
                    onClick = { qiblaMode = QiblaMode.SUN },
                    label = { Text("Matahari") },
                    leadingIcon = {
                        androidx.compose.material3.Icon(
                            Icons.Filled.WbSunny, null,
                            modifier = Modifier.size(17.dp),
                        )
                    },
                )
            }
        }

        if (qiblaMode == QiblaMode.SUN) {
            item { SunQiblaCard(store = store, now = sunNow, bearing = bearing) }
        }

        if (qiblaMode == QiblaMode.COMPASS) item {
            ChunkyCard(contentPadding = PaddingValues(16.dp)) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(300.dp), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = min(size.width, size.height) / 2f - 12f
                            val rot = animatedAzimuth.toDouble()

                            fun pointAt(deg: Double, r: Float): Offset {
                                val a = Math.toRadians(deg - rot - 90.0)
                                return Offset(
                                    cx + (r * cos(a)).toFloat(),
                                    cy + (r * sin(a)).toFloat(),
                                )
                            }

                            // Latar dial lembut.
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        dialSurface,
                                        dialContainerSoft,
                                    ),
                                    center = Offset(cx, cy),
                                    radius = radius,
                                ),
                                radius = radius,
                                center = Offset(cx, cy),
                            )
                            drawCircle(
                                color = ringColor,
                                radius = radius,
                                center = Offset(cx, cy),
                                style = Stroke(width = if (aligned && flat) 6f else 3f),
                            )
                            drawCircle(
                                color = accent.copy(alpha = 0.16f),
                                radius = radius - 20.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.5f),
                            )

                            // Tanda derajat tiap 5°, angka tiap 30°.
                            val tickPaint = android.graphics.Paint().apply {
                                isAntiAlias = true
                                textAlign = android.graphics.Paint.Align.CENTER
                                typeface = android.graphics.Typeface.DEFAULT_BOLD
                                textSize = 13.dp.toPx()
                            }
                            for (deg in 0 until 360 step 5) {
                                val cardinal = deg % 90 == 0
                                val major = deg % 45 == 0
                                val outer = radius - 6.dp.toPx()
                                val inner = radius -
                                    (if (cardinal) 15.dp else if (major) 11.dp else 8.dp).toPx()
                                drawLine(
                                    color = accent.copy(alpha = if (cardinal) 0.75f else 0.28f),
                                    start = pointAt(deg.toDouble(), outer),
                                    end = pointAt(deg.toDouble(), inner),
                                    strokeWidth = if (cardinal) 4f else 2f,
                                    cap = StrokeCap.Round,
                                )
                                // Angka tiap 30° kecuali di mata angin (diisi huruf U/T/S/B).
                                if (deg % 30 == 0 && deg % 90 != 0) {
                                    val p = pointAt(deg.toDouble(), radius - 27.dp.toPx())
                                    tickPaint.color = ink.toArgb()
                                    drawContext.canvas.nativeCanvas.drawText(
                                        deg.toString(), p.x, p.y + 13.dp.toPx() * 0.35f, tickPaint,
                                    )
                                }
                            }

                            // Mata angin (U/T/S/B) ikut berputar bersama dial.
                            val labelPaint = android.graphics.Paint().apply {
                                isAntiAlias = true
                                textAlign = android.graphics.Paint.Align.CENTER
                                typeface = android.graphics.Typeface.SERIF
                                isFakeBoldText = true
                                textSize = 20.dp.toPx()
                            }
                            listOf("U" to 0.0, "T" to 90.0, "S" to 180.0, "B" to 270.0)
                                .forEach { (label, deg) ->
                                    val p = pointAt(deg, radius - 44.dp.toPx())
                                    labelPaint.color =
                                        if (label == "U") accent.toArgb() else ink.toArgb()
                                    drawContext.canvas.nativeCanvas.drawText(
                                        label, p.x, p.y + 20.dp.toPx() * 0.35f, labelPaint,
                                    )
                                }

                            // Panah kiblat: garis tebal menuju bearing + kepala panah emas.
                            val tip = pointAt(bearing, radius - 30.dp.toPx())
                            val tail = pointAt(bearing + 180.0, 24.dp.toPx())
                            drawLine(
                                color = accent.copy(alpha = 0.35f),
                                start = tail,
                                end = tip,
                                strokeWidth = 6.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawCircle(Gold, radius = 7.dp.toPx(), center = tip)
                            drawCircle(
                                color = dialSurface,
                                radius = 3.dp.toPx(),
                                center = tip,
                                style = Stroke(width = 1.5.dp.toPx()),
                            )
                            // Penanda hadap perangkat (tetap di atas).
                            val markerPath = Path().apply {
                                moveTo(cx - 8.dp.toPx(), cy - radius + 1f)
                                lineTo(cx + 8.dp.toPx(), cy - radius + 1f)
                                lineTo(cx, cy - radius + 13.dp.toPx())
                                close()
                            }
                            drawPath(markerPath, Gold)

                            // Pusat: target level + gelembung posisi datar.
                            drawCircle(
                                color = accent.copy(alpha = 0.35f),
                                radius = 14.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.5.dp.toPx()),
                            )
                            val bubbleMax = 10.dp.toPx()
                            val bx = cx + (sin(Math.toRadians(rollDeg.toDouble())) * bubbleMax)
                                .toFloat().coerceIn(-bubbleMax, bubbleMax)
                            val by = cy + (sin(Math.toRadians(pitchDeg.toDouble())) * bubbleMax)
                                .toFloat().coerceIn(-bubbleMax, bubbleMax)
                            drawCircle(
                                color = if (flat) accent else Mango,
                                radius = 5.5.dp.toPx(),
                                center = Offset(bx, by),
                            )
                            drawCircle(accent, radius = 3.dp.toPx(), center = Offset(cx, cy))
                        }
                    }
                }
            }
        }

        if (qiblaMode == QiblaMode.COMPASS) item {
            val deviceAzimuth = az
            if (deviceAzimuth != null && diff != null) {
                val instruction = when {
                    aligned && flat -> "Tepat menghadap kiblat. Allahu akbar."
                    aligned -> "Arah sudah tepat — ratakan ponsel agar bacaan stabil."
                    diff > 0 -> "Putar perangkat ${"%.0f".format(diff)}° ke kanan."
                    else -> "Putar perangkat ${"%.0f".format(-diff)}° ke kiri."
                }
                val container by animateColorAsState(
                    targetValue = if (aligned && flat) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                    animationSpec = tween(220),
                    label = "qiblaGuideColor",
                )
                ChunkyCard(
                    containerColor = container,
                    borderColor = if (aligned && flat) MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
                    else MaterialTheme.colorScheme.outlineVariant,
                    shadowColor = if (aligned && flat) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    else MaterialTheme.colorScheme.outlineVariant,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconMedallion(
                            Icons.Filled.Explore,
                            container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                            tint = if (aligned && flat) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 42.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = instruction,
                                transitionSpec = {
                                    (fadeIn(tween(180)) togetherWith fadeOut(tween(120)))
                                },
                                label = "qiblaInstruction",
                            ) { text ->
                                Text(
                                    text,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (aligned && flat) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                buildString {
                                    append(
                                        "Hadap perangkat ${"%.0f".format(deviceAzimuth)}° (utara sejati) • " +
                                            "Kiblat ${"%.1f".format(bearing)}°"
                                    )
                                    if (abs(declination) > 0.05f) {
                                        append(
                                            " • deklination ${"%+.1f".format(declination)}°"
                                        )
                                    }
                                    if (!flat) append(" • ponsel belum datar (${"%.0f".format(tiltDeg)}°)")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (aligned && flat) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            } else {
                ChunkyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconMedallion(Icons.Filled.Explore, size = 42.dp)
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
        }

        if (qiblaMode == QiblaMode.COMPASS && accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
            item {
                ChunkyCard(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
                    shadowColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f),
                ) {
                    Text(
                        "Akurasi sensor sedang rendah — kalibrasi dulu",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Gerakkan ponsel membentuk angka 8 beberapa kali sambil memutarnya ke segala arah, " +
                            "jauh dari logam, magnet, dan casing magnetik. ${headingAccuracyDeg?.let {
                                "Perkiraan galat arah sensor ±${"%.0f".format(it)}°."
                            } ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f),
                    )
                }
            }
        }

        item {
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
        }

        item {
            InfoNote(
                "Pegang ponsel mendatar sejauh dari logam/magnet saat membaca arah. Heading dikoreksi dari " +
                    "magnetik ke utara sejati dengan deklination lokal (model medan magnet bumi). Kiblat adalah " +
                    "sudut awal great-circle ke Ka'bah (21,4225° U, 39,8262° T) — metode standar penentuan arah kiblat. " +
                    "Bila ragu, cocokkan dengan mihrab masjid terdekat."
            )
        }
    }
}

/**
 * Mode kiblat berbasis matahari: posisi matahari dihitung dari hisab yang
 * sama dengan jadwal shalat. Pengguna menghadap matahari, lalu berputar
 * sebesar selisih kiblat−matahari (penanda emas pada dial relatif).
 */
@Composable
private fun SunQiblaCard(store: SettingsStore, now: Long, bearing: Double) {
    val sun = remember(now, store.latitude, store.longitude) {
        PrayerCalculator.sunPosition(now, store.latitude, store.longitude, store.timeZone)
    }
    val delta = Qibla.relativeToSunDegrees(bearing, sun.azimuthDegrees)
    val sunUp = sun.altitudeDegrees > -0.5
    val overhead = sun.altitudeDegrees > 75.0

    val accent = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.onSurface

    ChunkyCard(contentPadding = PaddingValues(14.dp)) {
        Text(
            "Arah kiblat relatif terhadap matahari",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Azimut matahari ${"%.0f".format(sun.azimuthDegrees)}° • ketinggian ${"%.0f".format(sun.altitudeDegrees)}° • " +
                "kiblat ${"%.1f".format(bearing)}° (utara sejati)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(280.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val radius = min(size.width, size.height) / 2f - 10f

                fun relPoint(deg: Double, r: Float): Offset {
                    val a = Math.toRadians(deg - 90.0)
                    return Offset(
                        cx + (r * cos(a)).toFloat(),
                        cy + (r * sin(a)).toFloat(),
                    )
                }

                drawCircle(
                    color = accent.copy(alpha = 0.12f),
                    radius = radius,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = accent.copy(alpha = 0.45f),
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.5f),
                )
                for (rel in -180..180 step 15) {
                    val cardinal = rel % 90 == 0
                    val outer = radius - 4.dp.toPx()
                    val inner = radius - (if (cardinal) 14.dp else 8.dp).toPx()
                    drawLine(
                        color = accent.copy(alpha = if (cardinal) 0.7f else 0.3f),
                        start = relPoint(rel.toDouble(), outer),
                        end = relPoint(rel.toDouble(), inner),
                        strokeWidth = if (cardinal) 3.5f else 2f,
                        cap = StrokeCap.Round,
                    )
                }

                val labelPaint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    textSize = 12.dp.toPx()
                }
                listOf(
                    "Matahari" to 0.0,
                    "Kanan 90°" to 90.0,
                    "Belakang" to 180.0,
                    "Kiri 90°" to -90.0,
                ).forEach { (label, deg) ->
                    val p = relPoint(deg, radius - 30.dp.toPx())
                    labelPaint.color = if (deg == 0.0) Mango.toArgb() else ink.toArgb()
                    drawContext.canvas.nativeCanvas.drawText(
                        label, p.x, p.y + 12.dp.toPx() * 0.35f, labelPaint,
                    )
                }

                // Penanda kiblat (emas) pada sudut relatif terhadap matahari.
                val tip = relPoint(delta, radius - 22.dp.toPx())
                drawLine(
                    color = Gold.copy(alpha = 0.55f),
                    start = Offset(cx, cy),
                    end = tip,
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(Gold, radius = 7.dp.toPx(), center = tip)
                drawCircle(
                    color = accent, radius = 3.dp.toPx(), center = Offset(cx, cy),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                !sunUp -> "Matahari berada di bawah ufuk sekarang — mode ini hanya untuk siang hari. Gunakan mode Kompas."
                overhead -> "Matahari hampir tepat di atas kepala (ketinggian ${"%.0f".format(sun.altitudeDegrees)}°) — " +
                    "sudut relatifnya tidak stabil. Utamakan mode Kompas."
                abs(delta) <= 2.0 -> "Kiblat hampir sejajar dengan arah matahari. Hadaplah matahari — Anda sudah menghadap kiblat."
                delta > 0 -> "Hadaplah matahari, lalu berputar ${"%.0f".format(delta)}° ke kanan — ke arah penanda emas. Di sanalah kiblat."
                else -> "Hadaplah matahari, lalu berputar ${"%.0f".format(-delta)}° ke kiri — ke arah penanda emas. Di sanalah kiblat."
            },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Mode ini tidak memakai sensor — berguna bila kompas terganggu magnet/logam. " +
                "Bayangan tongkat tegak juga dapat dipakai sebagai petunjuk arah matahari yang sama.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun nearestEquivalent(previous: Float, raw: Float): Float {
    var candidate = raw
    while (candidate - previous > 180f) candidate -= 360f
    while (previous - candidate > 180f) candidate += 360f
    return candidate
}

private fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLng / 2).pow(2)
    return 2 * r * asin(sqrt(a))
}
