package id.attauhid.sholatku.ui

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import id.attauhid.sholatku.data.DayProgress
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.Reminder
import id.attauhid.sholatku.data.ReminderKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.LevelInfo
import id.attauhid.sholatku.data.SunnahInfo
import id.attauhid.sholatku.data.XpRules
import id.attauhid.sholatku.data.countryFlag
import id.attauhid.sholatku.data.prayerTimesFor
import id.attauhid.sholatku.location.MosqueCheck
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private data class Feedback(val message: String, val positive: Boolean = true)

@Composable
fun HomeScreen(
    store: SettingsStore,
    progress: ProgressStore,
    onOpenSettings: () -> Unit,
    onOpenSunnah: () -> Unit,
    onOpenKiblat: () -> Unit,
    onOpenDalil: () -> Unit,
    onRequestGps: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }

    // Baca state agar jadwal ikut berubah saat pengaturan diubah.
    val trigger = (listOf(
        store.cityName, store.countryCode, store.province, store.method, store.madhab,
        store.ikhtiyatMinutes, store.preReminderMinutes, store.latitude, store.longitude,
        store.tahajjudOffsetMinutes, store.autoLocation.toString(),
    ) + PrayerKind.entries.map { store.isWajibEnabled(it).toString() } +
        SunnahInfo.allScheduled.map { store.isSunnahEnabled(it.id).toString() }).joinToString()

    val tz = store.timeZone
    val dayStart = ScheduleBuilder.dayStartMillis(now, store)
    val dayKey = ProgressStore.dayKey(dayStart, tz)
    val times = remember(trigger, dayStart) { store.prayerTimesFor(dayStart) }
    val yesterdayIsha = remember(trigger, dayStart) { store.prayerTimesFor(dayStart - 86_400_000L).isha }
    val reminders = remember(trigger, dayStart) { ScheduleBuilder.buildForDay(store, dayStart) }
    val tomorrowReminders = remember(trigger, dayStart) {
        ScheduleBuilder.buildForDay(store, dayStart + 86_400_000L)
    }
    val allTodayTomorrow = reminders + tomorrowReminders
    val nextWajib = allTodayTomorrow.firstOrNull { it.kind == ReminderKind.WAJIB && it.triggerMillis > now }
    val nextAny = allTodayTomorrow.firstOrNull { it.triggerMillis > now }
    val nextSunnah = allTodayTomorrow.firstOrNull { it.kind == ReminderKind.SUNNAH && it.triggerMillis > now }
    // Tanggal Hijriah berganti saat Maghrib (bukan tengah malam): sesudah
    // Maghrib hari ini label sudah memakai tanggal Islam berikutnya.
    val hijri = id.attauhid.sholatku.data.IslamicCalendar.islamicDateAt(now, tz, times.maghrib)
    val isFriday = Calendar.getInstance(tz).apply { timeInMillis = dayStart }
        .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    val canExact = exactAlarmAllowed(context)
    val hasLocation = hasLocationPermission(context)
    val completedCount = progress.completedCount(dayKey)
    val doneKinds = ProgressStore.WAJIB.filter { progress.isDone(dayKey, it) }.toSet()
    val streak = progress.streak(dayKey)
    val week = progress.lastSevenDays(dayStart, tz)
    val totalXp = progress.totalXp()
    val levelInfo = XpRules.levelFor(totalXp)
    val mosqueNames = ProgressStore.WAJIB.associateWith { progress.mosqueNameFor(dayKey, it) }
    val xpByKind = ProgressStore.WAJIB.associateWith { progress.xpFor(dayKey, it) }

    var selected by remember { mutableStateOf<Reminder?>(null) }
    var showAllSchedule by rememberSaveable { mutableStateOf(false) }
    var showStreakInfo by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Feedback?>(null) }
    var celebrateKey by remember { mutableIntStateOf(0) }
    var mosqueChecking by remember { mutableStateOf(false) }

    val todayWajib = listOf(
        PrayerKind.FAJR to times.fajr,
        PrayerKind.DHUHR to times.dhuhr,
        PrayerKind.ASR to times.asr,
        PrayerKind.MAGHRIB to times.maghrib,
        PrayerKind.ISHA to times.isha,
    )
    val previousWajib = todayWajib.lastOrNull { it.second <= now }?.second ?: yesterdayIsha
    val nextAt = nextWajib?.triggerMillis
    val progressFraction = if (nextAt != null && nextAt > previousWajib) {
        ((now - previousWajib).toFloat() / (nextAt - previousWajib)).coerceIn(0f, 1f)
    } else 0f

    fun togglePrayer(kind: PrayerKind, at: Long) {
        if (now < at) return
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val wasComplete = progress.completedCount(dayKey)
        if (progress.isDone(dayKey, kind)) {
            progress.undoDone(dayKey, kind)
            feedback = Feedback("Catatan ${labelFor(kind, isFriday)} dibatalkan.", positive = false)
        } else {
            progress.markDone(dayKey, kind)
            val gained = progress.awardXp(dayKey, kind, ProgressStore.XP_MANUAL)
            val nowComplete = progress.completedCount(dayKey)
            if (nowComplete > wasComplete) {
                val celebrated = progress.celebrateIfComplete(dayKey)
                if (celebrated) celebrateKey++
                feedback = Feedback(
                    buildString {
                        append("Alhamdulillah, ${labelFor(kind, isFriday)} tercatat.")
                        if (gained > 0) append(" +$gained XP.")
                        if (celebrated) append(" Bonus lengkap +${ProgressStore.XP_DAILY_BONUS} XP!")
                    }
                )
            }
        }
    }

    fun checkMosqueNow() {
        if (mosqueChecking) return
        val candidate = todayWajib.lastOrNull { it.second <= now }
        if (candidate == null) {
            feedback = Feedback("Belum masuk waktu shalat hari ini.", positive = false)
            return
        }
        if (!hasLocationPermission(context)) {
            feedback = Feedback("Izinkan lokasi dulu agar masjid terdekat dapat dicari.", positive = false)
            onRequestGps()
            return
        }
        val (kind, _) = candidate
        mosqueChecking = true
        feedback = Feedback("Mencari lokasi dan masjid terdekat…")
        scope.launch {
            val result = MosqueCheck.checkNow(context, kind, dayStart)
            mosqueChecking = false
            if (result.celebratedNow) celebrateKey++
            feedback = Feedback(
                result.message,
                positive = result.atMosque || result.xpGained > 0,
            )
        }
    }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(3200)
            feedback = null
        }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                HomeTopBar(
                    dayStart = dayStart,
                    tz = tz,
                    hijri = hijri.toString(),
                    areaLine = store.areaLine(),
                    countryCode = store.countryCode,
                    countryLabel = store.countryLabel(),
                    autoLocation = store.autoLocation,
                    streak = streak,
                    xp = totalXp,
                    onStreakClick = { showStreakInfo = true },
                    onOpenSettings = onOpenSettings,
                )
            }

            if (store.autoLocation && !hasLocation) {
                item {
                    LocationBanner(onRequestGps = onRequestGps)
                }
            }

            item {
                NextPrayerHero(
                    nextWajib = nextWajib,
                    nextSunnah = nextSunnah,
                    nextAny = nextAny,
                    isFriday = isFriday,
                    now = now,
                    progress = progressFraction,
                    previousWajibMillis = previousWajib,
                    tz = tz,
                )
            }

            if (!canExact) {
                item {
                    ExactAlarmBanner(
                        onOpen = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                context.startActivity(
                                    Intent(AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                        .setData(Uri.parse("package:${context.packageName}"))
                                )
                            }
                        }
                    )
                }
            }

            item {
                Box {
                    DailyMissionCard(
                        completedCount = completedCount,
                        doneKinds = doneKinds,
                        totalXp = totalXp,
                        levelInfo = levelInfo,
                        mosqueNames = mosqueNames,
                        xpByKind = xpByKind,
                        mosqueChecking = mosqueChecking,
                        onMosqueCheck = { checkMosqueNow() },
                        week = week,
                        isFriday = isFriday,
                        now = now,
                        times = todayWajib,
                        tz = tz,
                        nextWajib = nextWajib,
                        onToggle = { kind, at -> togglePrayer(kind, at) },
                    )
                    if (celebrateKey > 0) {
                        ConfettiBurst(
                            trigger = celebrateKey,
                            modifier = Modifier.matchParentSize(),
                        )
                    }
                }
            }

            item {
                QuickActions(
                    onOpenSunnah = onOpenSunnah,
                    onOpenKiblat = onOpenKiblat,
                    onOpenDalil = onOpenDalil,
                )
            }

            item {
                ScheduleCard(
                    reminders = reminders,
                    times = todayWajib,
                    nextWajib = nextWajib,
                    nextSunnah = nextSunnah,
                    expanded = showAllSchedule,
                    onToggleExpand = { showAllSchedule = !showAllSchedule },
                    onReminderClick = { selected = it },
                    tz = tz,
                )
            }

            item {
                Text(
                    "Waktu dihitung dari posisi matahari untuk ${store.areaLine(includeDistrict = true)} " +
                        "(${"%.4f".format(store.latitude)}, ${"%.4f".format(store.longitude)}). " +
                        "Ikuti juga pengumuman masjid/otoritas setempat bila ada perbedaan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                )
            }
        }

        AnimatedVisibility(
            visible = feedback != null,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            val f = feedback
            if (f != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (f.positive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (f.positive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    shadowElevation = 8.dp,
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (f.positive) Icons.Filled.Check else Icons.Filled.Info,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(f.message, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showStreakInfo) {
        AlertDialog(
            onDismissRequest = { showStreakInfo = false },
            shape = RoundedCornerShape(28.dp),
            icon = {
                IconMedallion(
                    Icons.Filled.LocalFireDepartment,
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    tint = FlameOrange,
                    size = 50.dp,
                )
            },
            title = { Text("Rangkaian & nilai", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Rangkaian dihitung dari hari yang memiliki minimal satu shalat tercatat. " +
                            "Tujuannya menemani konsistensi, bukan menghakimi.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Total shalat tercatat: ${progress.totalCompleted()}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = Gold,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "$totalXp XP • Level ${levelInfo.level} — ${levelInfo.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Box(
                        Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            Modifier.fillMaxWidth(levelInfo.progress.coerceAtLeast(0.02f))
                                .height(10.dp).clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                    }
                    Text(
                        if (levelInfo.xpForNext > 0) {
                            "${levelInfo.xpIntoLevel}/${levelInfo.xpForNext} XP menuju level berikutnya"
                        } else {
                            "Level tertinggi sudah tercapai. Semoga istiqamah."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    InfoNote(
                        "Nilai: cek manual +${ProgressStore.XP_MANUAL} XP, terdeteksi di masjid " +
                            "+${ProgressStore.XP_MOSQUE} XP, melengkapi 5/5 bonus " +
                            "+${ProgressStore.XP_DAILY_BONUS} XP. Deteksi otomatis membaca lokasi pada " +
                            "rentang adzan sampai Ba'diyah selesai (Subuh ±20 mnt, Dzuhur ±35 mnt, " +
                            "Ashar ±25 mnt, Maghrib ±20 mnt, Isya ±30 mnt) hanya bila sakelar di " +
                            "Pengaturan diaktifkan beserta izin “selalu”."
                    )
                    InfoNote(
                        "Tidak ada leaderboard dan tidak ada akun. Nama masjid serta XP tersimpan " +
                        "hanya di perangkat; koordinat dikirim ke OpenStreetMap hanya saat pemeriksaan " +
                        "masjid. Jika rangkaian terputus, mulai lagi dari satu shalat—tidak ada hukuman."
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showStreakInfo = false }) { Text("Mengerti") }
            },
        )
    }

    selected?.let { reminder ->
        ReminderDialog(reminder = reminder, tz = tz, onDismiss = { selected = null })
    }
}

@Composable
private fun HomeTopBar(
    dayStart: Long,
    tz: TimeZone,
    hijri: String,
    areaLine: String,
    countryCode: String,
    countryLabel: String,
    autoLocation: Boolean,
    streak: Int,
    xp: Int,
    onStreakClick: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            Text(
                "Assalamu’alaikum",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                Formatters.dateLong(dayStart, tz),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.Top) {
                val flag = countryFlag(countryCode)
                if (flag.isNotBlank()) {
                    Text(flag, fontSize = 15.sp, lineHeight = 18.sp)
                    Spacer(Modifier.width(5.dp))
                } else {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            areaLine,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (autoLocation) {
                            Spacer(Modifier.width(6.dp))
                            Tag(
                                "AUTO",
                                container = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    if (countryLabel.isNotBlank()) {
                        Text(
                            countryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                hijri,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            StreakBadge(days = streak, onClick = onStreakClick)
            Spacer(Modifier.height(6.dp))
            XpBadge(xp = xp, onClick = onStreakClick)
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            onClick = onOpenSettings,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 0.dp,
        ) {
            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = "Pengaturan",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
    }
}

@Composable
private fun LocationBanner(onRequestGps: () -> Unit) {
    ChunkyCard(
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
        shadowColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(
                Icons.Filled.MyLocation,
                container = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                tint = MaterialTheme.colorScheme.tertiary,
                size = 42.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Lokasi otomatis menyala",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    "Izinkan lokasi agar waktu shalat diperbarui setiap aplikasi dibuka.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            SoftPill("Izinkan", onClick = onRequestGps)
        }
    }
}

@Composable
private fun NextPrayerHero(
    nextWajib: Reminder?,
    nextSunnah: Reminder?,
    nextAny: Reminder?,
    isFriday: Boolean,
    now: Long,
    progress: Float,
    previousWajibMillis: Long,
    tz: TimeZone,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "heroProgress",
    )
    ChunkyCard(
        containerColor = BrandGreen,
        borderColor = BrandGreenDark,
        shadowColor = BrandGreenDeep,
        contentPadding = PaddingValues(20.dp),
    ) {
        Box(Modifier.fillMaxWidth()) {
            androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.width * 0.55f,
                    center = androidx.compose.ui.geometry.Offset(size.width * 1.02f, size.height * 0.02f),
                )
                drawCircle(
                    color = GoldLight.copy(alpha = 0.12f),
                    radius = size.width * 0.20f,
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.92f, size.height * 0.94f),
                )
            }
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tag(
                        "SHOLAT BERIKUTNYA",
                        container = Color.White.copy(alpha = 0.14f),
                        contentColor = Color.White,
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.12f),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                if (isFriday) "Jumat" else "Hari ini",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    AnimatedContent(
                        targetState = nextWajib?.title?.removePrefix("Waktu Shalat ") ?: "—",
                        transitionSpec = {
                            (fadeIn(tween(260)) + slideInVertically { it / 4 }) togetherWith
                                (fadeOut(tween(180)) + slideOutVertically { -it / 4 })
                        },
                        label = "nextPrayerName",
                        modifier = Modifier.weight(1f),
                    ) { title ->
                        Text(
                            title,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 36.sp,
                            lineHeight = 40.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        nextWajib?.let { Formatters.time(it.triggerMillis, tz) } ?: "--:--",
                        color = GoldLight,
                        fontWeight = FontWeight.Black,
                        fontSize = 30.sp,
                        lineHeight = 34.sp,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.13f),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "dalam ${compactCountdown(nextWajib?.triggerMillis, now)}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    if (nextAny != null && nextAny.kind == ReminderKind.PRE_WAJIB) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Persiapan ${Formatters.time(nextAny.triggerMillis, tz)}",
                            color = Color(0xFFCDEBDA),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(12.dp)
                            .clip(CircleShape)
                            .background(GoldLight)
                    )
                }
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
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.10f),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                "Sunnah berikutnya • ${nextSunnah.title} ${Formatters.time(nextSunnah.triggerMillis, tz)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE8F5EE),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (isFriday) {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Jumat: Dzuhur diganti shalat Jumat 2 rakaat. Ba’diyah Jumat 4 rakaat (HR. Muslim 881).",
                        color = Color(0xFFCDEBDA),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelProgressBar(totalXp: Int, levelInfo: LevelInfo) {
    val animated by animateFloatAsState(
        targetValue = levelInfo.progress,
        animationSpec = tween(durationMillis = 700),
        label = "levelProgress",
    )
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = Gold,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                "Level ${levelInfo.level} • ${levelInfo.title}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "$totalXp XP",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(5.dp))
        Box(
            Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier.fillMaxWidth(animated.coerceAtLeast(0.02f))
                    .height(10.dp).clip(CircleShape)
                    .background(Mango)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            if (levelInfo.xpForNext > 0) {
                "${levelInfo.xpIntoLevel}/${levelInfo.xpForNext} XP menuju level ${levelInfo.level + 1}"
            } else {
                "Level tertinggi tercapai"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DailyMissionCard(
    completedCount: Int,
    doneKinds: Set<PrayerKind>,
    totalXp: Int,
    levelInfo: LevelInfo,
    mosqueNames: Map<PrayerKind, String?>,
    xpByKind: Map<PrayerKind, Int>,
    mosqueChecking: Boolean,
    onMosqueCheck: () -> Unit,
    week: List<DayProgress>,
    isFriday: Boolean,
    now: Long,
    times: List<Pair<PrayerKind, Long>>,
    tz: TimeZone,
    nextWajib: Reminder?,
    onToggle: (PrayerKind, Long) -> Unit,
) {
    val target = completedCount / 5f
    val message = when {
        completedCount >= 5 -> "Masya Allah, lengkap! Semoga istiqamah."
        completedCount >= 3 -> "Sudah lebih dari separuh. Sedikit lagi!"
        completedCount > 0 -> "Satu langkah sudah berarti. Lanjutkan pelan-pelan."
        else -> "Mulai dari satu shalat. Yang kecil, dijaga terus-menerus, lebih dicintai Allah."
    }
    ChunkyCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Misi hari ini",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "$completedCount dari 5 shalat fardhu",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ProgressRing(
                progress = target,
                size = 58.dp,
                strokeWidth = 7.dp,
            ) {
                Text(
                    "$completedCount/5",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        AnimatedContent(
            targetState = message,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
            label = "missionMessage",
        ) { text ->
            Text(
                text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(10.dp))
        LevelProgressBar(totalXp = totalXp, levelInfo = levelInfo)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            times.forEach { (kind, at) ->
                val done = kind in doneKinds
                PrayerMissionRow(
                    kind = kind,
                    at = at,
                    tz = tz,
                    isFriday = isFriday,
                    done = done,
                    mosqueName = mosqueNames[kind],
                    xp = xpByKind[kind] ?: 0,
                    available = now >= at,
                    isNext = nextWajib?.triggerMillis == at,
                    onClick = { onToggle(kind, at) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        ChunkyButton(
            text = if (mosqueChecking) "Mencari masjid…" else "Saya di masjid sekarang",
            onClick = onMosqueCheck,
            icon = Icons.Filled.MyLocation,
            enabled = !mosqueChecking,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            "Membaca lokasi sekali untuk shalat yang waktunya sudah masuk, lalu mencari masjid " +
                "(OpenStreetMap) dalam ±250 m. Paling pas ditekan pada rentang adzan sampai Ba'diyah.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(12.dp))
        WeekStrip(week = week)
        AnimatedVisibility(
            visible = completedCount >= 5,
            enter = fadeIn(tween(250)) + expandVertically(tween(250)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(150)),
        ) {
            Column {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)),
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MangoInk,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Misi selesai. Terima kasih sudah menjaga shalat hari ini.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerMissionRow(
    kind: PrayerKind,
    at: Long,
    tz: TimeZone,
    isFriday: Boolean,
    done: Boolean,
    mosqueName: String?,
    xp: Int,
    available: Boolean,
    isNext: Boolean,
    onClick: () -> Unit,
) {
    val label = labelFor(kind, isFriday)
    val accent = prayerAccent(kind)
    val container by animateColorAsState(
        targetValue = when {
            done -> MaterialTheme.colorScheme.primaryContainer
            isNext -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(220),
        label = "missionRowColor",
    )
    Surface(
        onClick = onClick,
        enabled = available || done,
        shape = RoundedCornerShape(18.dp),
        color = container,
        border = BorderStroke(
            2.dp,
            when {
                done -> MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
                isNext -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                else -> MaterialTheme.colorScheme.outlineVariant
            },
        ),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().animateContentSize(),
    ) {
        Row(
            Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconMedallion(
                prayerIcon(kind),
                container = accent.copy(alpha = if (done) 0.20f else 0.14f),
                tint = accent,
                size = 40.dp,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(6.dp))
                    if (isNext && !done) {
                        Tag(
                            "BERIKUTNYA",
                            container = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
                Spacer(Modifier.height(1.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        Formatters.time(at, tz),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        "  •  ${rakaatFor(kind, isFriday)} rakaat",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    when {
                        done && !mosqueName.isNullOrBlank() ->
                            "di $mosqueName • +$xp XP — ketuk untuk membatalkan"
                        done && xp > 0 -> "Tercatat • +$xp XP — ketuk untuk membatalkan"
                        done -> "Tercatat — ketuk untuk membatalkan"
                        available -> "Tandai setelah shalat • +10 XP"
                        else -> "Belum masuk waktu"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (done && !mosqueName.isNullOrBlank()) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (done) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            CheckCircle(
                checked = done,
                enabled = available || done,
                onClick = onClick,
                size = 46.dp,
            )
        }
    }
}

@Composable
private fun WeekStrip(week: List<DayProgress>) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = FlameOrange,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                "7 hari terakhir",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            week.forEach { day ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        day.label.take(3),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (day.isToday) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (day.isToday) FontWeight.Black else FontWeight.Bold,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    day.count >= 5 -> MaterialTheme.colorScheme.primary
                                    day.count > 0 -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                            .then(
                                if (day.isToday) {
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (day.count >= 5) "✓" else day.count.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = when {
                                day.count >= 5 -> MaterialTheme.colorScheme.onPrimary
                                day.count > 0 -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActions(
    onOpenSunnah: () -> Unit,
    onOpenKiblat: () -> Unit,
    onOpenDalil: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        QuickTile(
            modifier = Modifier.weight(1f),
            label = "Sunnah",
            caption = "Rawatib & malam",
            icon = Icons.Filled.WbSunny,
            container = MaterialTheme.colorScheme.primaryContainer,
            content = MaterialTheme.colorScheme.onPrimaryContainer,
            onClick = onOpenSunnah,
        )
        QuickTile(
            modifier = Modifier.weight(1f),
            label = "Kiblat",
            caption = "Arah Ka'bah",
            icon = Icons.Filled.Explore,
            container = MaterialTheme.colorScheme.tertiaryContainer,
            content = MaterialTheme.colorScheme.onTertiaryContainer,
            onClick = onOpenKiblat,
        )
        QuickTile(
            modifier = Modifier.weight(1f),
            label = "Dalil",
            caption = "Qur'an & hadits",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            container = MaterialTheme.colorScheme.secondaryContainer,
            content = MaterialTheme.colorScheme.onSecondaryContainer,
            onClick = onOpenDalil,
        )
    }
}

@Composable
private fun QuickTile(
    modifier: Modifier,
    label: String,
    caption: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    container: Color,
    content: Color,
    onClick: () -> Unit,
) {
    ChunkyCard(
        modifier = modifier,
        containerColor = container,
        borderColor = content.copy(alpha = 0.20f),
        shadowColor = content.copy(alpha = 0.18f),
        contentPadding = PaddingValues(11.dp),
        shape = RoundedCornerShape(20.dp),
        onClick = onClick,
    ) {
        IconMedallion(
            icon,
            container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
            tint = content,
            size = 36.dp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = content,
            maxLines = 1,
        )
        Text(
            caption,
            style = MaterialTheme.typography.labelSmall,
            color = content.copy(alpha = 0.75f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ScheduleCard(
    reminders: List<Reminder>,
    times: List<Pair<PrayerKind, Long>>,
    nextWajib: Reminder?,
    nextSunnah: Reminder?,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onReminderClick: (Reminder) -> Unit,
    tz: TimeZone,
) {
    val otherReminders = reminders.filter { it.kind != ReminderKind.WAJIB }
    ChunkyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(
                "Jadwal hari ini",
                subtitle = "5 waktu wajib • ${otherReminders.count { it.kind == ReminderKind.SUNNAH }} pengingat sunnah",
                modifier = Modifier.weight(1f),
            )
            SoftPill(
                text = if (expanded) "Tutup" else "Semua",
                icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                onClick = onToggleExpand,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            times.forEach { (kind, at) ->
                val isNext = nextWajib?.triggerMillis == at
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isNext) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent,
                ) {
                    Column(
                        Modifier.padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            kind.label,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (isNext) FontWeight.Black else FontWeight.Bold,
                            color = if (isNext) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            Formatters.time(at, tz),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isNext) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        if (!expanded && nextSunnah != null) {
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    "Sunnah berikutnya: ${nextSunnah.title} • ${Formatters.time(nextSunnah.triggerMillis, tz)}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(220)) + expandVertically(tween(220)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(140)),
        ) {
            Column {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(4.dp))
                if (otherReminders.isEmpty()) {
                    Text(
                        "Belum ada pengingat sunnah aktif hari ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                } else {
                    otherReminders.forEach { reminder ->
                        ReminderRow(reminder = reminder, tz = tz, onClick = { onReminderClick(reminder) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderRow(reminder: Reminder, tz: TimeZone, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                Formatters.time(reminder.triggerMillis, tz),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(43.dp),
            )
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    reminder.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    reminder.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(6.dp))
            Tag(
                if (reminder.kind == ReminderKind.SUNNAH) "Sunnah" else "Persiapan",
                container = if (reminder.kind == ReminderKind.SUNNAH) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (reminder.kind == ReminderKind.SUNNAH) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExactAlarmBanner(onOpen: () -> Unit) {
    ChunkyCard(
        containerColor = MaterialTheme.colorScheme.errorContainer,
        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
        shadowColor = MaterialTheme.colorScheme.error.copy(alpha = 0.22f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(
                Icons.Filled.AlarmOff,
                container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                tint = MaterialTheme.colorScheme.error,
                size = 40.dp,
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Alarm tepat waktu belum aktif",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    "Aktifkan “Alarms & reminders” agar pengingat tidak tertunda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Spacer(Modifier.width(8.dp))
            SoftPill(
                "Aktifkan",
                onClick = onOpen,
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                borderColor = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun ReminderDialog(reminder: Reminder, tz: TimeZone, onDismiss: () -> Unit) {
    val icon = when (reminder.kind) {
        ReminderKind.WAJIB -> Icons.Filled.Mosque
        ReminderKind.SUNNAH -> Icons.Filled.AutoAwesome
        ReminderKind.PRE_WAJIB -> Icons.Filled.Alarm
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        icon = {
            IconMedallion(
                icon,
                size = 50.dp,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        },
        title = { Text(reminder.title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TimePill(Formatters.time(reminder.triggerMillis, tz))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when (reminder.kind) {
                            ReminderKind.WAJIB -> "Waktu wajib"
                            ReminderKind.SUNNAH -> "Sunnah"
                            ReminderKind.PRE_WAJIB -> "Persiapan"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(reminder.body, style = MaterialTheme.typography.bodyMedium)
                if (reminder.note.isNotBlank()) {
                    QuoteBlock(reminder.note)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } },
    )
}

private fun exactAlarmAllowed(context: android.content.Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val am = context.getSystemService(AlarmManager::class.java)
    return am?.canScheduleExactAlarms() ?: true
}

private fun hasLocationPermission(context: android.content.Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
}

private fun labelFor(kind: PrayerKind, isFriday: Boolean): String =
    if (kind == PrayerKind.DHUHR && isFriday) "Jumat" else kind.label

private fun rakaatFor(kind: PrayerKind, isFriday: Boolean): Int =
    if (kind == PrayerKind.DHUHR && isFriday) 2 else kind.rakaat

private fun compactCountdown(target: Long?, now: Long): String {
    if (target == null) return "--:--"
    val diff = ((target - now).coerceAtLeast(0) / 1000L).toInt()
    val h = diff / 3600
    val m = (diff % 3600) / 60
    val s = diff % 60
    return if (h > 0) String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}

private fun prayerIcon(kind: PrayerKind) = when (kind) {
    PrayerKind.FAJR -> Icons.Filled.WbTwilight
    PrayerKind.DHUHR -> Icons.Filled.WbSunny
    PrayerKind.ASR -> Icons.Filled.LightMode
    PrayerKind.MAGHRIB -> Icons.Filled.WbTwilight
    PrayerKind.ISHA -> Icons.Filled.NightsStay
    else -> Icons.Filled.Mosque
}

private fun prayerAccent(kind: PrayerKind): Color = when (kind) {
    PrayerKind.FAJR -> Lavender
    PrayerKind.DHUHR -> Color(0xFFB97A00)
    PrayerKind.ASR -> Coral
    PrayerKind.MAGHRIB -> Color(0xFFE86A33)
    PrayerKind.ISHA -> BerryBlue
    else -> BrandGreen
}


