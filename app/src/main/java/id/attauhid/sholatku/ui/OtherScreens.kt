package id.attauhid.sholatku.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.window.core.layout.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.data.*
import kotlinx.coroutines.delay

private fun findDalilFor(info: SunnahInfo.Info): Dalil? {
    return when (info.id) {
        "qabliyah_subuh" -> DalilData.all.firstOrNull { it.title.startsWith("Dua rakaat sebelum Subuh") }
        "qabliyah_dhuhr", "badiyah_dhuhr", "badiyah_maghrib", "badiyah_isya" ->
            DalilData.all.firstOrNull { it.title.startsWith("12 rakaat") }
        "qabliyah_ashar" -> DalilData.all.firstOrNull { it.title.startsWith("Empat rakaat sebelum Ashar") }
        "qabliyah_maghrib" -> DalilData.all.firstOrNull { it.title.startsWith("Dua rakaat sebelum Maghrib") }
        "badiyah_jumat" -> DalilData.all.firstOrNull { it.title.startsWith("Shalat empat rakaat setelah Jumat") }
        "dhuha" -> DalilData.all.firstOrNull { it.title.startsWith("Dhuha:") }
        "tahajjud" -> DalilData.all.firstOrNull { it.title.startsWith("Qiyamul Lail") }
        "witir" -> DalilData.all.firstOrNull { it.title.startsWith("Witir itu") }
        "tarawih" -> DalilData.all.firstOrNull { it.title.startsWith("Tarawih") }
        "tahiyatul_masjid" -> DalilData.all.firstOrNull { it.title.startsWith("Tahiyatul") }
        "istikharah" -> DalilData.all.firstOrNull { it.title.startsWith("Istikharah") }
        "kusuf" -> DalilData.all.firstOrNull { it.title.startsWith("Shalat gerhana") }
        else -> null
    }
}

private fun tahajjudOffsetLabel(offset: Int): String = when (offset) {
    0 -> "Awal sepertiga malam"
    30 -> "30 menit sesudahnya"
    60 -> "1 jam sesudahnya"
    90 -> "1 jam 30 menit sesudahnya"
    else -> "$offset menit sesudahnya"
}

@Composable
private fun TahajjudOptionRow(
    label: String,
    time: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            2.dp,
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.40f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    ) {
        Row(
            Modifier.padding(start = 4.dp, end = 12.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    time,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

private fun sunnahIcon(info: SunnahInfo.Info): ImageVector = when (info.id) {
    "qabliyah_subuh" -> Icons.Filled.WbTwilight
    "qabliyah_dhuhr", "badiyah_dhuhr", "dhuha" -> Icons.Filled.WbSunny
    "qabliyah_ashar" -> Icons.Filled.LightMode
    "qabliyah_maghrib", "badiyah_maghrib" -> Icons.Filled.WbTwilight
    "badiyah_isya", "witir", "tarawih" -> Icons.Filled.NightsStay
    "badiyah_jumat" -> Icons.Filled.Mosque
    "tahajjud" -> Icons.Filled.Bedtime
    else -> Icons.Filled.Mosque
}

private fun categoryIcon(category: SunnahCategory): ImageVector = when (category.id) {
    "rawatib" -> Icons.Filled.Mosque
    "malam" -> Icons.Filled.Bedtime
    "pagi" -> Icons.Filled.WbSunny
    else -> Icons.Filled.AutoAwesome
}

@Composable
fun SunnahScreen(store: SettingsStore, onChanged: () -> Unit) {
    var openPage by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedItem by rememberSaveable { mutableStateOf<String?>(null) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }
    val dayStart = ScheduleBuilder.dayStartMillis(now, store)
    val trigger = (listOf(
        store.cityName, store.method, store.madhab, store.ikhtiyatMinutes,
        store.tahajjudOffsetMinutes, store.latitude, store.longitude,
        store.hijriCorrectionDays.toString(),
    ) + PrayerKind.entries.map { "${store.prayerOffsetMinutes(it)}" } +
        SunnahInfo.allScheduled.map { store.isSunnahEnabled(it.id).toString() }).joinToString()
    @Suppress("UNUSED_EXPRESSION") trigger

    val times = remember(trigger, dayStart) { store.prayerTimesFor(dayStart) }
    val tomorrowStart = ScheduleBuilder.addDaysMillis(dayStart, 1, store.timeZone)
    val nextTodayTomorrow = remember(trigger, dayStart) {
        (ScheduleBuilder.buildForDay(store, dayStart, forceIncludeAll = true) +
            ScheduleBuilder.buildForDay(store, tomorrowStart, forceIncludeAll = true))
            .filter { it.kind == ReminderKind.SUNNAH }
    }
    val activeNext = remember(trigger, dayStart) {
        (ScheduleBuilder.buildForDay(store, dayStart) +
            ScheduleBuilder.buildForDay(store, tomorrowStart))
            .firstOrNull { it.kind == ReminderKind.SUNNAH && it.triggerMillis > now }
    }
    val enabledCount = SunnahInfo.allScheduled.count { store.isSunnahEnabled(it.id) }

    fun nextTimeFor(id: String): String? {
        val same = nextTodayTomorrow.firstOrNull {
            it.id.startsWith("sunnah_${id}_") && it.triggerMillis > now
        }
        return same?.let { Formatters.time(it.triggerMillis, store.timeZone) }
    }

    val referenceNightDay = if (now < times.fajr) dayStart else tomorrowStart
    val lastThirdStart = ScheduleBuilder.lastThirdStartFor(store, referenceNightDay)
    val nightFajr = remember(trigger, referenceNightDay, times.fajr) {
        if (referenceNightDay == dayStart) times.fajr
        else store.prayerTimesFor(referenceNightDay).fajr
    }
    val nightMaghrib = remember(trigger, referenceNightDay, times.maghrib) {
        if (referenceNightDay == dayStart) {
            store.prayerTimesFor(ScheduleBuilder.addDaysMillis(dayStart, -1, store.timeZone)).maghrib
        }
        else times.maghrib
    }
    val tahajjudOptions = remember(lastThirdStart, nightFajr) {
        TahajjudTiming.offsetOptionsMinutes.mapNotNull { offset ->
            TahajjudTiming.triggerMillis(lastThirdStart, nightFajr, offset)?.let { offset to it }
        }
    }
    // Tanggal Islam malam ini: yang dimulai sejak Maghrib hari ini (untuk Tarawih).
    val hijriTonight = IslamicCalendar.islamicDateOnNightOf(
        dayStart, store.timeZone, store.hijriCorrectionDays,
    )

    val openCategory = openPage?.let { SunnahCategories.byId(it) }

    when {
        openCategory != null -> SunnahCategoryPage(
            category = openCategory,
            store = store,
            onChanged = onChanged,
            nextTimeFor = { nextTimeFor(it) },
            expandedItem = expandedItem,
            onToggleItem = { id -> expandedItem = if (expandedItem == id) null else id },
            times = times,
            lastThirdStart = lastThirdStart,
            nightFajr = nightFajr,
            nightMaghrib = nightMaghrib,
            tahajjudOptions = tahajjudOptions,
            hijriTonight = hijriTonight,
            onBack = { openPage = null },
        )
        openPage == SUNNAH_CALENDAR_PAGE -> SunnahCalendarPage(
            store = store,
            dayStart = dayStart,
            onChanged = onChanged,
            onBack = { openPage = null },
        )
        else -> SunnahHub(
            store = store,
            activeNext = activeNext,
            enabledCount = enabledCount,
            now = now,
            onOpenPage = { openPage = it },
        )
    }
}

/** Halaman kalender bukan kategori, jadi memakai kunci khusus pada state navigasi. */
private const val SUNNAH_CALENDAR_PAGE = "__calendar"

/**
 * Judul halaman detail dengan tombol kembali. Sengaja tidak memanggil
 * BackHandler sendiri: komponen ini dipakai di dalam item LazyColumn, dan item
 * yang tergulir keluar komposisi akan melepas handler tersebut. Pemanggil
 * memasang BackHandler di tingkat halaman.
 */
@Composable
private fun DetailPageHeader(
    eyebrow: String,
    title: String,
    backLabel: String,
    subtitle: String? = null,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                tonalElevation = 0.dp,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = backLabel,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp).size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        if (subtitle != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SunnahHub(
    store: SettingsStore,
    activeNext: Reminder?,
    enabledCount: Int,
    now: Long,
    onOpenPage: (String) -> Unit,
) {
    val nextCategory = activeNext?.let { reminder ->
        SunnahCategories.all.firstOrNull { category ->
            category.infoIds.any { reminder.id.startsWith("sunnah_${it}_") }
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "Rawatib & Sunnah",
                title = "Shalat Sunnah",
                subtitle = "Dipilih per kategori agar mudah dipindai. Buka kategori untuk melihat waktu, " +
                    "dalil, dan cara para sahabat menjaganya.",
            )
        }

        item { SunnahSummaryCard(enabledCount) }

        item {
            NextSunnahHero(
                activeNext = activeNext,
                nextCategory = nextCategory,
                now = now,
                store = store,
                enabledCount = enabledCount,
                onOpenCategory = { onOpenPage(it) },
            )
        }

        item {
            // AreaListView template Fitness App: grid 2 kolom kartu putih
            // radius 8dp. Ketuk kartu untuk membuka halaman kategori.
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                SunnahCategories.all.chunked(2).forEach { rowCategories ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        rowCategories.forEach { category ->
                            SunnahCategoryGridCard(
                                category = category,
                                store = store,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenPage(category.id) },
                            )
                        }
                        if (rowCategories.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            ChunkyCard(
                contentPadding = PaddingValues(16.dp),
                onClick = { onOpenPage(SUNNAH_CALENDAR_PAGE) },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconMedallion(Icons.Filled.AutoAwesome, size = 46.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Kalender & amalan pendamping",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Kalender puasa sunnah 30 hari dan pelacak tadarus tahunan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Buka kalender & amalan",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        item {
            InfoNote(
                "Penggolongan mu'akkad/ghairu mu'akkad mengikuti pendapat jumhur ulama. " +
                    "Perbedaan furu'iyah adalah khazanah — pilih yang paling sesuai dengan keyakinan " +
                    "dan bimbingan guru Anda."
            )
        }
    }
}

@Composable
private fun SunnahSummaryCard(enabledCount: Int) {
    ChunkyCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(Icons.Filled.NotificationsActive, size = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "$enabledCount dari ${SunnahInfo.allScheduled.size} pengingat aktif",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Sakelar tiap shalat ada di halaman kategorinya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Tag(
                "$enabledCount aktif",
                container = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun SunnahCategoryGridCard(
    category: SunnahCategory,
    store: SettingsStore,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val infos = category.infoIds.mapNotNull { SunnahInfo.byId(it) }
    val activeCount = infos.count { it.scheduled && store.isSunnahEnabled(it.id) }
    val scheduledCount = infos.count { it.scheduled }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        tonalElevation = 0.dp,
        modifier = modifier,
    ) {
        Column(
            Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                categoryIcon(category),
                contentDescription = category.title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                category.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                if (scheduledCount > 0) "$activeCount dari $scheduledCount aktif"
                else "${infos.size} panduan",
                style = MaterialTheme.typography.labelSmall,
                color = if (activeCount > 0) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun NextSunnahHero(
    activeNext: Reminder?,
    nextCategory: SunnahCategory?,
    now: Long,
    store: SettingsStore,
    enabledCount: Int,
    onOpenCategory: (String) -> Unit,
) {
    // WorkoutView template Fitness App: kartu gradien biru tua
    // (#2633C5 -> #6F56E8) sudut kanan-atas 68dp, label kecil,
    // judul 20sp, lalu baris bawah berisi ikon timer + teks dan
    // tombol panah lingkaran putih. Isinya sunnah berikutnya;
    // panah membuka halaman kategori sunnah itu.
    val workoutShape = RoundedCornerShape(
        topStart = 8.dp,
        bottomStart = 8.dp,
        bottomEnd = 8.dp,
        topEnd = 68.dp,
    )
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(8.dp, workoutShape, clip = false, spotColor = Color(0xFF2633C5).copy(alpha = 0.4f))
            .clip(workoutShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF2633C5), Color(0xFF6F56E8)),
                    start = androidx.compose.ui.geometry.Offset.Zero,
                    end = androidx.compose.ui.geometry.Offset.Infinite,
                )
            )
            .padding(16.dp),
    ) {
        Column {
            Text(
                if (activeNext != null) "Sunnah berikutnya" else "Pengingat sunnah",
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = Color.White,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                activeNext?.title ?: "$enabledCount pengingat aktif",
                fontWeight = FontWeight.Normal,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                color = Color.White,
                minLines = 2,
            )
            Spacer(Modifier.height(32.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    if (activeNext != null) {
                        val diffSec = ((activeNext.triggerMillis - now).coerceAtLeast(0) / 1000L).toInt()
                        val h = diffSec / 3600
                        val m = (diffSec % 3600) / 60
                        val sec = diffSec % 60
                        val countdown = if (h > 0) {
                            String.format(java.util.Locale.US, "%02d:%02d:%02d", h, m, sec)
                        } else {
                            String.format(java.util.Locale.US, "%02d:%02d", m, sec)
                        }
                        "${Formatters.time(activeNext.triggerMillis, store.timeZone)} • dalam $countdown"
                    } else {
                        "dari ${SunnahInfo.allScheduled.size} shalat sunnah terjadwal"
                    },
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Color.White,
                    modifier = Modifier.padding(end = 4.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .size(44.dp)
                        .shadow(8.dp, CircleShape, clip = false, spotColor = Color.Black.copy(alpha = 0.4f))
                        .clip(CircleShape)
                        .background(Color(0xFFFAFAFA))
                        .clickable(enabled = nextCategory != null) {
                            nextCategory?.let { onOpenCategory(it.id) }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = if (nextCategory != null) "Buka kategori ${nextCategory.title}" else "Tidak ada sunnah berikutnya",
                        tint = Color(0xFF6F56E8),
                        modifier = Modifier.size(44.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SunnahCategoryPage(
    category: SunnahCategory,
    store: SettingsStore,
    onChanged: () -> Unit,
    nextTimeFor: (String) -> String?,
    expandedItem: String?,
    onToggleItem: (String) -> Unit,
    times: PrayerTimes,
    lastThirdStart: Long,
    nightFajr: Long,
    nightMaghrib: Long,
    tahajjudOptions: List<Pair<Int, Long>>,
    hijriTonight: HijriDate,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val infos = category.infoIds.mapNotNull { SunnahInfo.byId(it) }
    val activeCount = infos.count { it.scheduled && store.isSunnahEnabled(it.id) }
    val scheduledCount = infos.count { it.scheduled }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            DetailPageHeader(
                eyebrow = "Kategori sunnah",
                title = category.title,
                backLabel = "Kembali ke semua sunnah",
                subtitle = category.subtitle,
                onBack = onBack,
            )
        }
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Tag(
                    "$activeCount aktif",
                    container = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                if (scheduledCount > 0) {
                    Tag(
                        "$scheduledCount terjadwal",
                        container = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item { PracticeSection(category.practices) }
        item {
            SectionTitle(
                "Pengingat & detail",
                subtitle = "Sakelar mengatur alarm. Ketuk kartu untuk waktu, dalil, dan opsi tambahan.",
            )
        }
        items(infos, key = { it.id }) { info ->
            SunnahItem(
                info = info,
                enabled = runCatching { store.isSunnahEnabled(info.id) }.getOrDefault(false),
                onEnabledChange = { value ->
                    store.setSunnahEnabled(info.id, value)
                    onChanged()
                },
                expanded = expandedItem == info.id,
                onToggle = { onToggleItem(info.id) },
                nextTime = nextTimeFor(info.id),
                store = store,
                onChanged = onChanged,
                times = times,
                lastThirdStart = lastThirdStart,
                nightFajr = nightFajr,
                nightMaghrib = nightMaghrib,
                tahajjudOptions = tahajjudOptions,
                hijriTonight = hijriTonight,
            )
        }
    }
}

@Composable
private fun SunnahCalendarPage(
    store: SettingsStore,
    dayStart: Long,
    onChanged: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            DetailPageHeader(
                eyebrow = "Rawatib & Sunnah",
                title = "Kalender & amalan",
                backLabel = "Kembali ke shalat sunnah",
                subtitle = "Kalender puasa sunnah 30 hari ke depan dan pelacak tadarus tahunan.",
                onBack = onBack,
            )
        }
        item { FastingCalendarCard(store = store, todayStart = dayStart, onChanged = onChanged) }
        item { TadarusYearCard(store = store, todayStart = dayStart) }
    }
}

/**
 * Pelacak tadarus sepanjang tahun (v1.7): halaman hari ini dan total bulan
 * ini, memakai penyimpanan yang sama dengan kartu Ramadhan di Beranda.
 */
@Composable
private fun TadarusYearCard(store: SettingsStore, todayStart: Long) {
    val context = LocalContext.current
    val progress = remember(context) { ProgressStore(context) }
    val tz = store.timeZone
    val dayKey = ProgressStore.dayKey(todayStart, tz)
    val monthStartKey = remember(todayStart, tz) {
        val cal = java.util.Calendar.getInstance(tz).apply {
            timeInMillis = todayStart
            set(java.util.Calendar.DAY_OF_MONTH, 1)
        }
        ProgressStore.dayKey(cal.timeInMillis, tz)
    }
    val todayPages = progress.tadarusPages(dayKey)
    val monthPages = progress.tadarusPagesInRange(monthStartKey, dayKey)
    val goal = store.tadarusGoalPages

    ChunkyCard {
        SectionTitle(
            "Tadarus Al-Qur'an",
            subtitle = "Halaman hari ini $todayPages (target $goal) • bulan ini ±$monthPages halaman",
        )
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            val fraction = if (goal > 0) (todayPages.toFloat() / goal.toFloat()).coerceIn(0f, 1f) else 0f
            Box(
                Modifier.fillMaxWidth(fraction).height(10.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { progress.addTadarusPages(dayKey, 1) }) {
                Text("+1 halaman", fontWeight = FontWeight.ExtraBold)
            }
            TextButton(onClick = { progress.addTadarusPages(dayKey, -1) }) { Text("−1") }
            Spacer(Modifier.weight(1f))
            Text(
                "±${ProgressRules.juzFromPages(monthPages)} juz bulan ini",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            "Target harian diatur di Pengaturan → Ramadhan & Puasa. Hitungan halaman mengikuti mushaf ±604 halaman/30 juz.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Kalender puasa sunnah 30 hari ke depan (v1.6): menampilkan hari yang
 * dianjurkan (Ayyamul Bidh, Senin–Kamis, Tasu'a/Asyura, Arafah, 6 Syawal,
 * Ramadhan, dan Daud bila diaktifkan) beserta hari terlarang. Waktu imsak
 * dan Maghrib tiap hari ikut ditampilkan.
 */
@Composable
private fun FastingCalendarCard(store: SettingsStore, todayStart: Long, onChanged: () -> Unit) {
    val tz = store.timeZone
    val anchor = store.daudAnchorAt.takeIf { it > 0L }
    val entries = remember(
        todayStart, tz, store.hijriCorrectionDays, store.daudAnchorAt,
        store.method, store.madhab, store.ikhtiyatMinutes, store.highLatitudeRule,
        store.latitude, store.longitude,
    ) {
        FastingRules.nextDays(
            fromMillis = todayStart,
            timeZone = tz,
            correctionDays = store.hijriCorrectionDays,
            count = 30,
            daudAnchorMillis = anchor,
        ).filter { it.suggested || it.forbidden || it.dayStart == todayStart }
            .map { day -> day to store.prayerTimesFor(day.dayStart) }
    }

    ChunkyCard {
        SectionTitle(
            "Kalender Puasa Sunnah",
            subtitle = "30 hari ke depan • hari terlarang ditandai",
        )
        Spacer(Modifier.height(8.dp))
        if (anchor == null) {
            TextButton(
                onClick = {
                    store.updateDaudAnchorAt(todayStart)
                    onChanged()
                },
            ) { Text("Mulai puasa Daud — hari ini puasa", fontWeight = FontWeight.ExtraBold) }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Puasa Daud aktif (berselang sehari sejak ${Formatters.dateLong(anchor, tz)})",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = {
                        store.updateDaudAnchorAt(0L)
                        onChanged()
                    },
                ) { Text("Hentikan") }
            }
        }
        Spacer(Modifier.height(6.dp))
        entries.forEach { (day, times) ->
            val isToday = day.dayStart == todayStart
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isToday) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.5.dp,
                    if (day.forbidden) MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
            ) {
                Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(
                        "${Formatters.dateLong(day.dayStart, tz)} • ${day.hijri}" +
                            if (isToday) " • hari ini" else "",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        when {
                            day.forbidden -> "Hari terlarang berpuasa"
                            day.suggested -> day.reasons.joinToString(" • ") { it.label }
                            else -> "Tidak ada anjuran khusus"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (day.suggested || day.forbidden) FontWeight.Bold else FontWeight.Normal,
                        color = when {
                            day.forbidden -> MaterialTheme.colorScheme.error
                            day.suggested -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    Text(
                        "Imsak ${Formatters.time(times.imsak, tz)} • Maghrib ${Formatters.time(times.maghrib, tz)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        InfoNote("Puasa Arafah bagi yang tidak berhaji. Awal Ramadhan & Syawal mengikuti sidang isbat setempat; tanggal di sini memakai kalender tabular plus koreksi Hijriah Anda.")
    }
}

@Composable
private fun PracticeSection(practices: List<SahabatPractice>) {
    var showAll by rememberSaveable(practices.size) { mutableStateOf(false) }
    val visible = if (showAll) practices else practices.take(2)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        shadowElevation = 2.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Praktik para sahabat",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Spacer(Modifier.height(7.dp))
            visible.forEachIndexed { index, practice ->
                if (index > 0) {
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.12f))
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    practice.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    practice.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Verified,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        practice.source,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            if (practices.size > 2) {
                TextButton(
                    onClick = { showAll = !showAll },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp),
                ) {
                    Text(
                        if (showAll) "Ringkas praktik" else "Lihat ${practices.size - 2} praktik lain",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SunnahItem(
    info: SunnahInfo.Info,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    expanded: Boolean,
    onToggle: () -> Unit,
    nextTime: String?,
    store: SettingsStore,
    onChanged: () -> Unit,
    times: PrayerTimes,
    lastThirdStart: Long,
    nightFajr: Long,
    nightMaghrib: Long,
    tahajjudOptions: List<Pair<Int, Long>>,
    hijriTonight: HijriDate,
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(8.dp),
        color = if (expanded) MaterialTheme.colorScheme.surfaceVariant
        else MaterialTheme.colorScheme.surface,
        shadowElevation = if (expanded) 6.dp else 4.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().animateContentSize(),
    ) {
        Column(Modifier.padding(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconMedallion(
                    sunnahIcon(info),
                    container = if (enabled) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                    tint = if (enabled) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    size = 40.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        info.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        if (nextTime != null) {
                            TimePill(nextTime)
                        }
                        Text(
                            info.rakaatText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                if (info.scheduled) {
                    Switch(checked = enabled, onCheckedChange = onEnabledChange)
                } else {
                    Tag(
                        "Edukasi",
                        container = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    info.hukum,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Tutup detail" else "Buka detail",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Spacer(Modifier.height(2.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        "Waktu",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(info.windowText, style = MaterialTheme.typography.bodyMedium)

                    if (info.id == "dhuha") {
                        Text(
                            "Hari ini: Syuruq ${Formatters.time(times.sunrise, store.timeZone)}, " +
                                "pengingat Dhuha ${Formatters.time(times.sunrise + 20 * 60_000L, store.timeZone)}, " +
                                "berhenti ±10 menit sebelum Dzuhur " +
                                "(${Formatters.time(times.dhuhr - 10 * 60_000L, store.timeZone)}).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (info.id == "tahajjud") {
                        Text(
                            "Malam ini: Maghrib ${Formatters.time(nightMaghrib, store.timeZone)} → " +
                                "Subuh ${Formatters.time(nightFajr, store.timeZone)}. " +
                                "Awal sepertiga malam terakhir sekitar " +
                                "${Formatters.time(lastThirdStart, store.timeZone)}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Pilihan di bawah dihitung dari awal sepertiga malam tersebut — bukan jam tetap — " +
                                "sehingga ikut menyesuaikan lokasi dan panjang malam.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Jam pengingat Tahajjud:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Column(
                            modifier = Modifier.selectableGroup(),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            tahajjudOptions.forEach { (offset, at) ->
                                TahajjudOptionRow(
                                    label = tahajjudOffsetLabel(offset),
                                    time = Formatters.time(at, store.timeZone),
                                    selected = store.tahajjudOffsetMinutes == offset,
                                    onClick = {
                                        store.updateTahajjudOffset(offset)
                                        onChanged()
                                    },
                                )
                            }
                        }
                        if (tahajjudOptions.isEmpty()) {
                            Text(
                                "Malam ini jendela sepertiga malam terlalu pendek untuk pengingat. " +
                                    "Pengingat Tahajjud dilewati sampai malam berikutnya.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        } else if (tahajjudOptions.none { it.first == store.tahajjudOffsetMinutes }) {
                            Text(
                                "Pilihan tersimpan (+${store.tahajjudOffsetMinutes} menit) melewati batas Subuh " +
                                    "malam ini. Pilih salah satu waktu di atas agar pengingat tetap terjadwal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    if (info.id == "tarawih") {
                        Text(
                            if (hijriTonight.month == 9)
                                "Malam ini tanggal Islam ${hijriTonight} (sejak Maghrib) — pengingat Tarawih " +
                                    "aktif setelah Isya bila diaktifkan."
                            else
                                "Malam ini tanggal Islam ${hijriTonight} (sejak Maghrib). Pengingat Tarawih " +
                                    "hanya muncul pada malam bulan Ramadhan (tanggal tabular; awal Ramadhan " +
                                    "mengikuti sidang isbat pemerintah).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    QuoteBlock("Keutamaan: ${info.virtue}")

                    if (info.id == "istikharah") {
                        Text(
                            "Doa Istikharah (HR. Bukhari 6382)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        ArabicText(
                            "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ وَأَسْأَلُكَ مِنْ فَضْلِكَ " +
                                "الْعَظِيمِ فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ وَتَعْلَمُ وَلَا أَعْلَمُ وَأَنْتَ عَلَّامُ الْغُيُوبِ، " +
                                "اللَّهُمَّ إِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الْأَمْرَ خَيْرٌ لِي فِي دِينِي وَمَعَاشِي " +
                                "وَعَاقِبَةِ أَمْرِي فَاقْدُرْهُ لِي وَيَسِّرْهُ لِي ثُمَّ بَارِكْ لِي فِيهِ، وَإِنْ كُنْتَ " +
                                "تَعْلَمُ أَنَّ هَذَا الْأَمْرَ شَرٌّ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي " +
                                "فَاصْرِفْهُ عَنِّي وَاصْرِفْنِي عَنْهُ وَاقْدُرْ لِيَ الْخَيْرَ حَيْثُ كَانَ ثُمَّ أَرْضِنِي بِهِ",
                            fontSize = 19.sp,
                        )
                        QuoteBlock(
                            "Ya Allah, aku beristikharah kepada-Mu dengan ilmu-Mu dan memohon kekuatan dengan " +
                                "kekuasaan-Mu, dan aku memohon karunia-Mu yang agung. Sesungguhnya Engkau Maha Kuasa " +
                                "dan aku tidak kuasa; Engkau Maha Mengetahui dan aku tidak mengetahui; Engkau Maha " +
                                "Mengetahui yang gaib. Ya Allah, jika Engkau mengetahui bahwa urusan ini baik bagiku " +
                                "dalam agama, kehidupanku, dan akhir perkaraku, takdirkanlah untukku, mudahkanlah " +
                                "bagiku, lalu berkahilah aku padanya. Dan jika Engkau mengetahui bahwa urusan ini " +
                                "buruk bagiku dalam agama, kehidupanku, dan akhir perkaraku, jauhkanlah ia dariku dan " +
                                "jauhkan aku darinya, dan takdirkanlah kebaikan untukku di mana pun ia berada, " +
                                "kemudian jadikanlah aku ridha dengannya."
                        )
                        Text(
                            "Latin: “Allaahumma innii astakhiiruka bi‘ilmika wa astaqdiruka biqudratika wa as'aluka " +
                                "min fadhlikal ‘azhiim, fa innaka taqdiru wa laa aqdiru, wa ta‘lamu wa laa a‘lamu, " +
                                "wa anta ‘allaamul ghuyuub. Allaahumma in kunta ta‘lamu anna haadzaa al-amra khairun " +
                                "lii fii diinii wa ma‘aasyii wa ‘aaqibati amrii faqdurhu lii wa yassirhu lii tsumma " +
                                "baarik lii fiih, wa in kunta ta‘lamu anna haadzaa al-amra syarrun lii fii diinii " +
                                "wa ma‘aasyii wa ‘aaqibati amrii fashrifhu ‘annii wash-rifnii ‘anhu waqdur liyal " +
                                "khaira haitsu kaana tsumma ardhinii bih.”",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    findDalilFor(info)?.let { dalil ->
                        DalilBlock(dalil, showTitle = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun DalilBlock(d: Dalil, showTitle: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 2.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (showTitle) {
                Text(
                    d.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            ArabicText(d.arabic, fontSize = 19.sp)
            Text(
                d.translation,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    "${d.source} • ${d.grade}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun dalilGroupIcon(group: String): ImageVector = when (group) {
    "Subuh" -> Icons.Filled.WbTwilight
    "Dhuha" -> Icons.Filled.WbSunny
    "Ashar" -> Icons.Filled.LightMode
    "Maghrib" -> Icons.Filled.WbTwilight
    "Isya" -> Icons.Filled.NightsStay
    "Malam" -> Icons.Filled.Bedtime
    "Amalan Harian" -> Icons.Filled.AutoAwesome
    "Saat Dibutuhkan" -> Icons.Filled.AutoAwesome
    "Dzuhur & Jumat" -> Icons.Filled.Mosque
    else -> Icons.AutoMirrored.Filled.MenuBook
}

private fun dalilGroupSubtitle(group: String): String = when (group) {
    "Semua Shalat" -> "Fondasi waktu, bacaan umum, dan konsistensi"
    "Subuh" -> "Fajar, qabliyah Subuh, dan bacaan Subuh para shahabat"
    "Dhuha" -> "Selepas Syuruq hingga sebelum Dzuhur"
    "Dzuhur & Jumat" -> "Dzuhur, Jumat, qabliyah–badiyah Dzuhur dan Jumat"
    "Ashar" -> "Shalat wustha dan qabliyah Ashar"
    "Maghrib" -> "Permulaan malam dan qabliyah Maghrib"
    "Isya" -> "Isya, badiyahnya, dan atsar bacaan Isya"
    "Malam" -> "Tahajjud, Witir, dan Tarawih"
    "Amalan Harian" -> "Tilawah, dzikir, shalawat, sedekah, dan puasa"
    "Saat Dibutuhkan" -> "Tanpa jadwal: masjid, istikharah, dan gerhana"
    else -> ""
}

@Composable
private fun DalilGroupHeader(group: String, count: Int) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        shadowElevation = 3.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(
                dalilGroupIcon(group),
                container = MaterialTheme.colorScheme.surface.copy(alpha = 0.60f),
                tint = MaterialTheme.colorScheme.primary,
                size = 40.dp,
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    group,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    dalilGroupSubtitle(group),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.76f),
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
            ) {
                Text(
                    "$count dalil",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

/** Kontrol pencarian + filter dipakai hub dan halaman detail kelompok. */
@Composable
private fun DalilSearchControls(
    query: String,
    onQueryChange: (String) -> Unit,
    filter: String,
    onFilterChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Cari judul, lafal, atau sumber…") },
            leadingIcon = { Icon(Icons.Filled.Search, "Cari") },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Close, "Hapus pencarian")
                    }
                }
            },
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
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Semua", "Wajib", "Sunnah").forEach { item ->
                FilterChip(
                    selected = filter == item,
                    onClick = { onFilterChange(item) },
                    label = {
                        Text(
                            item,
                            fontWeight = if (filter == item) FontWeight.ExtraBold else FontWeight.Bold,
                        )
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = filter == item,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = MaterialTheme.colorScheme.primary,
                        borderWidth = 1.5.dp,
                        selectedBorderWidth = 1.5.dp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun DalilEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Filled.SearchOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text("Tidak ditemukan", style = MaterialTheme.typography.titleMedium)
        Text(
            "Coba kata kunci lain, misalnya “rawatib”, “dhuha”, atau “waktu”.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DalilGroupCard(
    group: String,
    matchedCount: Int,
    totalCount: Int,
    onClick: () -> Unit,
) {
    ChunkyCard(contentPadding = PaddingValues(16.dp), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(
                dalilGroupIcon(group),
                container = MaterialTheme.colorScheme.primaryContainer,
                tint = MaterialTheme.colorScheme.primary,
                size = 46.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    group,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    dalilGroupSubtitle(group),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    if (matchedCount == totalCount) "$totalCount dalil"
                    else "$matchedCount dari $totalCount dalil cocok",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Buka kelompok $group",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun DalilHubPage(
    grouped: List<Pair<String, List<Dalil>>>,
    totalByGroup: Map<String, Int>,
    shownCount: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    filter: String,
    onFilterChange: (String) -> Unit,
    onOpenGroup: (String) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp),
    ) {
        ScreenHeader(
            eyebrow = "Al-Qur'an & Hadits",
            title = "Dalil & Sumber",
            subtitle = "Disusun per shalat mengikuti perjalanan sehari — dasar waktu, bacaan, dan sunnah tiap waktu. " +
                "Nomor hadits mengikuti penomoran yang umum dipakai (Fathul Bari untuk Bukhari, " +
                "Syarh Muslim untuk Muslim).",
        )
        Spacer(Modifier.height(12.dp))
        DalilSearchControls(
            query = query,
            onQueryChange = onQueryChange,
            filter = filter,
            onFilterChange = onFilterChange,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "$shownCount dalil di ${grouped.size} kelompok" +
                if (query.isNotBlank()) " untuk “$query”" else "",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))

        if (grouped.isEmpty()) {
            DalilEmptyState(Modifier.weight(1f))
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(grouped, key = { it.first }) { (group, groupItems) ->
                    DalilGroupCard(
                        group = group,
                        matchedCount = groupItems.size,
                        totalCount = totalByGroup[group] ?: groupItems.size,
                        onClick = { onOpenGroup(group) },
                    )
                }
                item { DalilNote() }
            }
        }
    }
}

@Composable
private fun DalilGroupPage(
    group: String,
    items: List<Dalil>,
    totalCount: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    filter: String,
    onFilterChange: (String) -> Unit,
    twoPane: Boolean,
    expandedTitle: String?,
    onToggle: (String) -> Unit,
    selectedTitle: String?,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val selectedDalil = items.firstOrNull { it.title == selectedTitle } ?: items.firstOrNull()

    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp),
    ) {
        DetailPageHeader(
            eyebrow = "Dalil per kelompok",
            title = group,
            backLabel = "Kembali ke semua dalil",
            subtitle = dalilGroupSubtitle(group),
            onBack = onBack,
        )
        Spacer(Modifier.height(10.dp))
        DalilSearchControls(
            query = query,
            onQueryChange = onQueryChange,
            filter = filter,
            onFilterChange = onFilterChange,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            if (items.isEmpty()) {
                "Tidak ada dalil yang cocok di kelompok ini"
            } else {
                "${items.size} dari $totalCount dalil ditampilkan" +
                    if (query.isNotBlank()) " untuk “$query”" else ""
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))

        when {
            items.isEmpty() -> DalilEmptyState(Modifier.weight(1f))
            twoPane -> DalilTwoPane(
                grouped = listOf(group to items),
                selectedDalil = selectedDalil,
                onSelect = onSelect,
                showGroupHeaders = false,
                modifier = Modifier.weight(1f),
            )
            else -> DalilCompactList(
                grouped = listOf(group to items),
                expandedTitle = expandedTitle,
                onToggle = onToggle,
                showGroupHeaders = false,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun DalilScreen(windowAdaptiveInfo: WindowAdaptiveInfo) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("Semua") }
    var expandedTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var openGroup by rememberSaveable { mutableStateOf<String?>(null) }

    // Disusun per shalat mengikuti perjalanan sehari (Subuh → … → Malam),
    // dengan filter kategori dan pencarian yang tetap bekerja di dalamnya.
    val allGrouped = remember { DalilData.grouped() }
    val grouped: List<Pair<String, List<Dalil>>> = allGrouped.map { (group, items) ->
        group to items.filter { d ->
            (filter == "Semua" || d.category == filter) &&
                (query.isBlank() || d.title.contains(query, true) || d.translation.contains(query, true) ||
                    d.source.contains(query, true) || d.explanation.contains(query, true) ||
                    d.prayerGroup.contains(query, true))
        }
    }.filter { it.second.isNotEmpty() }
    val totalByGroup = remember(allGrouped) { allGrouped.associate { it.first to it.second.size } }
    val shownCount = grouped.sumOf { it.second.size }

    // Pola list–detail ala template nowinandroid: di layar Medium/Expanded
    // daftar dan detail berdampingan di dalam halaman kelompok; di ponsel
    // tetap satu kolom dapat diperluas.
    val twoPane = windowAdaptiveInfo.windowSizeClass.windowWidthSizeClass != WindowWidthSizeClass.COMPACT
    val groupPage = openGroup

    if (groupPage != null) {
        val groupItems = grouped.firstOrNull { it.first == groupPage }?.second
        DalilGroupPage(
            group = groupPage,
            items = groupItems ?: emptyList(),
            totalCount = totalByGroup[groupPage] ?: groupItems?.size ?: 0,
            query = query,
            onQueryChange = { query = it },
            filter = filter,
            onFilterChange = { filter = it },
            twoPane = twoPane,
            expandedTitle = expandedTitle,
            onToggle = { expandedTitle = if (expandedTitle == it) null else it },
            selectedTitle = selectedTitle,
            onSelect = { selectedTitle = it },
            onBack = { openGroup = null },
        )
    } else {
        DalilHubPage(
            grouped = grouped,
            totalByGroup = totalByGroup,
            shownCount = shownCount,
            query = query,
            onQueryChange = { query = it },
            filter = filter,
            onFilterChange = { filter = it },
            onOpenGroup = { openGroup = it },
        )
    }
}

@Composable
private fun DalilTags(d: Dalil) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Tag(
            d.category,
            container = if (d.category == "Wajib") MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondaryContainer,
            contentColor = if (d.category == "Wajib") MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Tag(
            d.grade.substringBefore(" ("),
            container = when {
                d.grade.startsWith("Al-Qur'an") -> MaterialTheme.colorScheme.primary
                d.grade.contains("Hasan") && !d.grade.startsWith("Sahih") ->
                    MaterialTheme.colorScheme.secondaryContainer
                d.grade.startsWith("Sahih") -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            },
            contentColor = when {
                d.grade.startsWith("Al-Qur'an") -> MaterialTheme.colorScheme.onPrimary
                d.grade.contains("Hasan") && !d.grade.startsWith("Sahih") ->
                    MaterialTheme.colorScheme.onSecondaryContainer
                d.grade.startsWith("Sahih") -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun DalilCardTexts(d: Dalil, modifier: Modifier = Modifier) {
    Column(modifier) {
        DalilTags(d)
        Spacer(Modifier.height(6.dp))
        Text(
            d.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            d.source,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DalilDetailBody(d: Dalil) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ArabicText(d.arabic, fontSize = 21.sp)
        Text(
            d.translation,
            style = MaterialTheme.typography.bodyLarge,
            fontStyle = FontStyle.Italic,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Verified,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                "${d.source} • ${d.grade}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            d.explanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DalilNote() {
    InfoNote(
        "Hadits dengan derajat hasan (mis. qabliyah Ashar, Isyraq) ditandai apa adanya pada kartu " +
            "masing-masing — tidak disamarkan sebagai sahih mutlak. Silakan verifikasi pada kitab " +
            "induk / syarahnya."
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DalilCompactList(
    grouped: List<Pair<String, List<Dalil>>>,
    expandedTitle: String?,
    onToggle: (String) -> Unit,
    showGroupHeaders: Boolean = true,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        grouped.forEach { (group, groupItems) ->
            if (showGroupHeaders) {
                stickyHeader(key = "dalil-header-$group") {
                    DalilGroupHeader(group = group, count = groupItems.size)
                }
            }
            items(groupItems, key = { it.title }) { d ->
                val expanded = expandedTitle == d.title
                ChunkyCard(
                    containerColor = if (expanded) MaterialTheme.colorScheme.surfaceVariant
                    else MaterialTheme.colorScheme.surface,
                    borderColor = if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                    else MaterialTheme.colorScheme.outlineVariant,
                    onClick = { onToggle(d.title) },
                    modifier = Modifier.animateContentSize(),
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        DalilCardTexts(d, Modifier.weight(1f))
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (expanded) "Tutup detail" else "Buka detail",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    AnimatedVisibility(
                        visible = expanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        DalilDetailBody(d)
                    }
                }
            }
        }
        item { DalilNote() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DalilTwoPane(
    grouped: List<Pair<String, List<Dalil>>>,
    selectedDalil: Dalil?,
    onSelect: (String) -> Unit,
    showGroupHeaders: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth()) {
        LazyColumn(
            Modifier
                .weight(0.42f)
                .fillMaxHeight(),
            contentPadding = PaddingValues(end = 14.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            grouped.forEach { (group, groupItems) ->
                if (showGroupHeaders) {
                    stickyHeader(key = "dalil-header-$group") {
                        DalilGroupHeader(group = group, count = groupItems.size)
                    }
                }
                items(groupItems, key = { it.title }) { d ->
                    val selected = d.title == selectedDalil?.title
                    ChunkyCard(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                        borderColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.outlineVariant,
                        onClick = { onSelect(d.title) },
                    ) {
                        DalilCardTexts(d)
                    }
                }
            }
            item { DalilNote() }
        }
        VerticalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.fillMaxHeight(),
        )
        Box(
            Modifier
                .weight(0.58f)
                .fillMaxHeight()
        ) {
            if (selectedDalil == null) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Pilih dalil di daftar untuk membaca detailnya.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 4.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DalilTags(selectedDalil)
                    Text(
                        selectedDalil.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        selectedDalil.source,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    DalilDetailBody(selectedDalil)
                }
            }
        }
    }
}
