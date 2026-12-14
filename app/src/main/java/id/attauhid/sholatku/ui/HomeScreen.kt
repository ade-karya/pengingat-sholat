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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.PI
import kotlin.math.sin
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.Amalan
import id.attauhid.sholatku.data.AmalanInfo
import id.attauhid.sholatku.data.AmalanPeriod
import id.attauhid.sholatku.data.AmalanRules
import id.attauhid.sholatku.data.DayProgress
import id.attauhid.sholatku.data.EntryEvidence
import id.attauhid.sholatku.data.IntegrityLevel
import id.attauhid.sholatku.data.IqamahTiming
import id.attauhid.sholatku.data.IslamicCalendar
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.PrayerTimes
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.ProgressRules
import id.attauhid.sholatku.data.Achievement
import id.attauhid.sholatku.data.CircleRules
import id.attauhid.sholatku.data.ContextAction
import id.attauhid.sholatku.data.ContextualDalil
import id.attauhid.sholatku.data.ContextualDalilRules
import id.attauhid.sholatku.data.Dalil
import id.attauhid.sholatku.data.DalilData
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.graphicsLayer
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import id.attauhid.sholatku.data.FocusRules
import id.attauhid.sholatku.data.MuhasabahRules
import id.attauhid.sholatku.data.NightIntention
import id.attauhid.sholatku.data.NiatRules
import id.attauhid.sholatku.data.Reminder
import id.attauhid.sholatku.data.ReminderKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SessionRules
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.LevelInfo
import id.attauhid.sholatku.data.SunnahInfo
import id.attauhid.sholatku.data.SurgaGarden
import id.attauhid.sholatku.data.SurgaInfo
import id.attauhid.sholatku.data.SurgaPrinciple
import id.attauhid.sholatku.data.SurgaReward
import id.attauhid.sholatku.data.ClockGuard
import id.attauhid.sholatku.data.XpRules
import id.attauhid.sholatku.data.countryFlag
import id.attauhid.sholatku.alarm.AlarmHealth
import id.attauhid.sholatku.alarm.KhusyukManager
import id.attauhid.sholatku.data.prayerTimesFor
import id.attauhid.sholatku.location.MosqueCheck
import id.attauhid.sholatku.location.OsmAuth
import id.attauhid.sholatku.location.OsmContribution
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

private data class Feedback(val message: String, val positive: Boolean = true)

/**
 * Halaman kartu pada Beranda. Pemilihnya menempel di bawah HomeTopBar agar
 * pengguna dapat berpindah halaman tanpa menggulir daftar yang panjang.
 */
private enum class HomePage(val label: String, val icon: ImageVector) {
    HARI_INI("Hari Ini", Icons.Filled.Schedule),
    PROGRES("Progres", Icons.Filled.AutoAwesome),
    AMALAN("Amalan", Icons.Filled.SelfImprovement),
    AKHIRAT("Akhirat", Icons.Filled.Mosque),
}

@OptIn(ExperimentalFoundationApi::class)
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
        store.hijriCorrectionDays.toString(), store.adzanMode.name,
        store.highLatitudeRule.name, store.tadarusGoalPages.toString(),
        store.daudAnchorAt.toString(),
        store.imsakRamadanReminderEnabled.toString(),
        store.iftarRamadanReminderEnabled.toString(),
        store.laylatulQadrReminderEnabled.toString(),
        store.fastingDayReminderEnabled.toString(),
    ) + PrayerKind.entries.map {
        "${store.isWajibEnabled(it)}|${store.prayerOffsetMinutes(it)}|${store.iqamahMinutes(it)}"
    } +
        SunnahInfo.allScheduled.map { store.isSunnahEnabled(it.id).toString() }).joinToString()

    val tz = store.timeZone
    val dayStart = ScheduleBuilder.dayStartMillis(now, store)
    val dayKey = ProgressStore.dayKey(dayStart, tz)
    val times = remember(trigger, dayStart) { store.prayerTimesFor(dayStart) }
    val yesterdayIsha = remember(trigger, dayStart) {
        store.prayerTimesFor(ScheduleBuilder.addDaysMillis(dayStart, -1, tz)).isha
    }
    val reminders = remember(trigger, dayStart) { ScheduleBuilder.buildForDay(store, dayStart) }
    val tomorrowReminders = remember(trigger, dayStart) {
        ScheduleBuilder.buildForDay(store, ScheduleBuilder.addDaysMillis(dayStart, 1, tz))
    }
    val allTodayTomorrow = reminders + tomorrowReminders
    val nextWajib = allTodayTomorrow.firstOrNull { it.kind == ReminderKind.WAJIB && it.triggerMillis > now }
    val nextAny = allTodayTomorrow.firstOrNull { it.triggerMillis > now }
    val nextSunnah = allTodayTomorrow.firstOrNull { it.kind == ReminderKind.SUNNAH && it.triggerMillis > now }
    // Tanggal Hijriah berganti saat Maghrib (bukan tengah malam): sesudah
    // Maghrib hari ini label sudah memakai tanggal Islam berikutnya.
    val hijri = id.attauhid.sholatku.data.IslamicCalendar.islamicDateAt(
        now, tz, times.maghrib, store.hijriCorrectionDays,
    )
    val isFriday = Calendar.getInstance(tz).apply { timeInMillis = dayStart }
        .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    val notificationsEnabled = notificationsEnabled(context)

    val hasLocation = hasLocationPermission(context)
    val completedCount = progress.completedCount(dayKey)
    val doneKinds = ProgressStore.WAJIB.filter { progress.isDone(dayKey, it) }.toSet()
    val streak = progress.streak(dayKey)
    val week = progress.lastSevenDays(dayStart, tz)
    val totalXp = progress.totalXp()
    val totalGems = progress.totalGems()
    val levelInfo = XpRules.levelFor(totalXp)
    val mosqueNames = ProgressStore.WAJIB.associateWith { progress.mosqueNameFor(dayKey, it) }
    val xpByKind = ProgressStore.WAJIB.associateWith { progress.xpFor(dayKey, it) }
    val evidenceByKind = ProgressStore.WAJIB.associateWith { progress.evidenceFor(dayKey, it) }
    val amalanToday = remember(dayStart, tz, store.hijriCorrectionDays) {
        AmalanInfo.visibleForDay(dayStart, tz, store.hijriCorrectionDays)
    }
    val todayXp = progress.todayXp(dayKey)
    val questAmalanId = ProgressRules.dailyQuestAmalanId(dayKey, amalanToday.map { it.id })
    val questAmalan = amalanToday.firstOrNull { it.id == questAmalanId }
    val questAmalanDone = questAmalanId != null && progress.isAmalanDone(dayKey, questAmalanId)
    val questsDone = ProgressRules.questsComplete(todayXp, completedCount, questAmalanDone)
    val dailyDalil = DalilData.all[dayKey.hashCode().mod(DalilData.all.size)]
    val amalanDone = amalanToday.count { progress.isAmalanDone(dayKey, it.id) }

    // ---- Perilaku v1.5.0: niat malam, fokus pekan, dalil kontekstual, comeback ----
    val todayDate = LocalDate.parse(dayKey)
    val tomorrowKey = todayDate.plusDays(1).toString()
    val tomorrowFajr = remember(trigger, dayStart) {
        store.prayerTimesFor(dayStart + 86_400_000L).fajr
    }
    val isEvening = now >= times.maghrib
    val focusId = FocusRules.effectiveFocus(store.weeklyFocusId, store.weeklyFocusWeek, todayDate)
    val focusItem = amalanToday.firstOrNull { it.id == focusId }
    val focusCandidates = FocusRules.candidateIds.mapNotNull { AmalanInfo.byId(it) }
        .filter { candidate -> amalanToday.any { it.id == candidate.id } }
    val hourNow = Calendar.getInstance(tz).apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)
    val contextual = ContextualDalilRules.forPeriod(ContextualDalilRules.periodForHour(hourNow))
    val contextualDalil = DalilData.all.firstOrNull {
        it.title.contains(contextual.dalilTitleKey, ignoreCase = true)
    }
    val comebackNeeded = MuhasabahRules.comebackNeeded(progress.activeDayKeys(), dayKey) &&
        store.comebackDismissedKey != dayKey
    val tonightIntention = store.intentionFor(tomorrowKey)

    var selected by remember { mutableStateOf<Reminder?>(null) }
    var showAllSchedule by rememberSaveable { mutableStateOf(false) }
    var showMonthlySchedule by rememberSaveable { mutableStateOf(false) }
    var showStreakInfo by remember { mutableStateOf(false) }
    var showAkhirat by rememberSaveable { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Feedback?>(null) }
    var flySeed by remember { mutableIntStateOf(0) }
    var flyAmount by remember { mutableIntStateOf(0) }
    var celebrateKey by remember { mutableIntStateOf(0) }
    var mosqueChecking by remember { mutableStateOf(false) }
    var osmPending by remember { mutableStateOf<OsmPendingMosque?>(null) }
    var osmAuthTick by remember { mutableIntStateOf(0) }
    val osmLifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(osmLifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) osmAuthTick++
        }
        osmLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { osmLifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val osmLoggedIn = remember(osmAuthTick) { OsmAuth.isLoggedIn(context) }
    val osmUsername = remember(osmAuthTick) { OsmAuth.username(context) }
    var sessionAmalan by remember { mutableStateOf<Amalan?>(null) }
    var postPrayerKind by remember { mutableStateOf<PrayerKind?>(null) }
    var showNiatCheck by remember { mutableStateOf(false) }
    var niatCheckKind by remember { mutableStateOf<PrayerKind?>(null) }

    // Halaman Beranda (Hari Ini/Progres/Amalan/Akhirat). State ini tetap di
    // HomeScreen agar semua state lain (feedback, dialog, sesi) tidak ikut
    // ter-reset saat berpindah halaman.
    var page by rememberSaveable { mutableStateOf(HomePage.HARI_INI) }
    val homeListState = rememberLazyListState()
    var lastPage by remember { mutableStateOf(page) }
    LaunchedEffect(page) {
        if (lastPage != page) {
            lastPage = page
            homeListState.scrollToItem(0)
        }
    }

    val todayWajib = listOf(
        PrayerKind.FAJR to times.fajr,
        PrayerKind.DHUHR to times.dhuhr,
        PrayerKind.ASR to times.asr,
        PrayerKind.MAGHRIB to times.maghrib,
        PrayerKind.ISHA to times.isha,
    )
    val previousWajib = todayWajib.lastOrNull { it.second <= now }?.second ?: yesterdayIsha
    val lastWajibKind = todayWajib.lastOrNull { it.second <= now }?.first ?: PrayerKind.FAJR
    val nextAt = nextWajib?.triggerMillis
    val progressFraction = if (nextAt != null && nextAt > previousWajib) {
        ((now - previousWajib).toFloat() / (nextAt - previousWajib)).coerceIn(0f, 1f)
    } else 0f

    // Qadha (v1.5): shalat hari ini yang sudah masuk waktu tapi belum dicatat,
    // plus semua shalat terlewat yang belum di-qadha dari hari-hari sebelumnya.
    val todayMissable = todayWajib.filter { (kind, at) ->
        at <= now && !progress.isDone(dayKey, kind) && !progress.isMissed(dayKey, kind)
    }
    val pendingQadha = progress.pendingQadhaEntries()
    val nextIqamahAt = nextWajib?.prayerKind?.let { kind ->
        IqamahTiming.nextIqamah(nextWajib.triggerMillis, store.iqamahMinutes(kind), now)
    }

    // Ramadhan (v1.6): tampil selama Ramadhan, hari Idul Fitri, dan sepekan sebelumnya.
    val hijriToday = IslamicCalendar.fromGregorian(dayStart, tz, store.hijriCorrectionDays)
    val inRamadan = hijriToday.month == 9
    val isEidFitr = hijriToday.month == 10 && hijriToday.day == 1
    val nextRamadanStart = remember(dayStart, tz, store.hijriCorrectionDays) {
        if (inRamadan) null
        else IslamicCalendar.nextRamadanStartMillis(dayStart, tz, store.hijriCorrectionDays)
    }
    val daysToRamadan: Int? = nextRamadanStart?.let { start ->
        (epochDayOf(start, tz) - epochDayOf(dayStart, tz)).toInt()
    }
    val showRamadanCard = inRamadan || isEidFitr || (daysToRamadan != null && daysToRamadan in 1..7)
    val ramadanStartMillis = remember(dayStart, tz, store.hijriCorrectionDays) {
        if (inRamadan) IslamicCalendar.ramadanStartOnOrBefore(dayStart, tz, store.hijriCorrectionDays)
        else null
    }
    val ramadanTotalPages = ramadanStartMillis?.let { start ->
        progress.tadarusPagesInRange(ProgressStore.dayKey(start, tz), dayKey)
    } ?: 0
    val todayTadarusPages = progress.tadarusPages(dayKey)
    val hijriTonight = IslamicCalendar.islamicDateOnNightOf(
        dayStart, tz, store.hijriCorrectionDays,
    )
    val isLaylatulNight = hijriTonight.month == 9 && hijriTonight.day >= 21 && hijriTonight.day % 2 == 1
    val inLastTenNights = hijriTonight.month == 9 && hijriTonight.day >= 21

    fun togglePrayer(kind: PrayerKind, at: Long) {
        if (now < at) return
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val wasComplete = progress.completedCount(dayKey)
        if (progress.isDone(dayKey, kind)) {
            progress.undoDone(dayKey, kind)
            feedback = Feedback(
                "Catatan ${labelFor(kind, isFriday)} dibatalkan. ${coachLine(progress.completedCount(dayKey))}",
                positive = false,
            )
        } else {
            val evidence = ClockGuard.manualEvidence(context, recordedDayKey = dayKey)
            if (!progress.markDone(dayKey, kind, evidence)) {
                feedback = Feedback(
                    "Catatan ditolak: tanggal berada di luar jendela pencatatan hari ini/kemarin.",
                    positive = false,
                )
                return
            }
            val clockSuspect = evidence.level == IntegrityLevel.CLOCK_SUSPECT
            val gained = if (clockSuspect) 0 else
                progress.awardXp(dayKey, kind, ProgressStore.XP_MANUAL)
            val gemsGained = if (clockSuspect) 0 else progress.syncGemsFromXp(
                dayKey, kind.name, progress.xpFor(dayKey, kind), if (isFriday) 2 else 1
            )
            if (gemsGained > 0 && !store.reduceMotion) {
                flyAmount = gemsGained
                flySeed++
            }
            val nowComplete = progress.completedCount(dayKey)
            if (nowComplete > wasComplete) {
                val celebrated = !clockSuspect && progress.celebrateIfComplete(dayKey)
                if (celebrated) celebrateKey++
                feedback = if (clockSuspect) {
                    Feedback(
                        "${labelFor(kind, isFriday)} tercatat, tetapi jam perangkat terdeteksi " +
                            "berubah tidak wajar sehingga XP tidak diberikan. Bila jam sudah benar, " +
                            "tandai ulang di Pengaturan → Masjid & Nilai.",
                        positive = false,
                    )
                } else {
                    Feedback(
                        buildString {
                            append("Alhamdulillah, ${labelFor(kind, isFriday)} tercatat.")
                            if (gained > 0) append(" +$gained XP.")
                            if (gemsGained > 0) append(" +$gemsGained permata.")
                            if (celebrated) append(" Bonus lengkap +${ProgressStore.XP_DAILY_BONUS} XP!")
                        }
                    )
                }
                // #2 Sesudah Subuh: evaluasi niat dulu; #3 lalu tawaran amalan lanjutan.
                // Alur susulan hanya untuk catatan yang jamnya terpercaya.
                if (!clockSuspect) {
                    if (kind == PrayerKind.FAJR && store.intentionFor(dayKey) != null &&
                        !store.isNiatChecked(dayKey)
                    ) {
                        niatCheckKind = kind
                        showNiatCheck = true
                    } else {
                        postPrayerKind = kind
                    }
                }
            }
        }
    }

    /** Catat satu amalan (centang manual atau selesai dari sesi) + XP/permata. */
    fun recordAmalan(item: Amalan) {
        progress.markAmalanDone(dayKey, item.id)
        val clockSuspect = !ClockGuard.snapshot(context).trusted
        val gained = if (clockSuspect) 0 else
            progress.awardAmalanXp(dayKey, item.id, item.xp)
        val gemsGained = if (clockSuspect) 0 else progress.syncGemsFromXp(
            dayKey, item.id, progress.xpForAmalan(dayKey, item.id), if (isFriday) 2 else 1
        )
        if (gemsGained > 0) {
            flyAmount = gemsGained
            flySeed++
        }
        val nowDone = amalanToday.count { progress.isAmalanDone(dayKey, it.id) }
        val allAmalan = amalanToday.isNotEmpty() && nowDone == amalanToday.size
        if (!clockSuspect && allAmalan && progress.completedCount(dayKey) >= ProgressStore.WAJIB.size) {
            celebrateKey++
        }
        feedback = if (clockSuspect) {
            Feedback(
                "${item.title} tercatat, tetapi jam perangkat terdeteksi berubah tidak wajar " +
                    "sehingga XP tidak diberikan.",
                positive = false,
            )
        } else {
            Feedback(
                buildString {
                    append("Alhamdulillah, ${item.title} tercatat.")
                    if (gained > 0) append(" +$gained XP.")
                    if (gemsGained > 0) append(" +$gemsGained permata.")
                    if (allAmalan) append(" Semua amalan hari ini lengkap.")
                }
            )
        }
    }

    fun toggleAmalan(item: Amalan) {
        val done = progress.isAmalanDone(dayKey, item.id)
        val startAt = AmalanInfo.startMillis(item, times, dayStart)
        if (!done && now < startAt) {
            feedback = Feedback("Amalan ini dimulai pukul ${Formatters.time(startAt, tz)}.", positive = false)
            return
        }
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (done) {
            progress.undoAmalanDone(dayKey, item.id)
            feedback = Feedback(
                "Catatan ${item.title} dibatalkan. ${coachLine(progress.completedAmalanCount(dayKey))}",
                positive = false,
            )
        } else {
            recordAmalan(item)
        }
    }

    /** Sesi selesai (#3): catat amalannya, tutup sesi & tawaran lanjutan. */
    fun completeSession(item: Amalan) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        sessionAmalan = null
        postPrayerKind = null
        if (!progress.isAmalanDone(dayKey, item.id)) {
            recordAmalan(item)
        } else {
            feedback = Feedback("Alhamdulillah, ${item.title} sudah tercatat hari ini.")
        }
    }

    /** Buka sesi hanya bila waktunya sudah mulai; selain itu beri tahu jam mulainya. */
    fun startSession(item: Amalan) {
        val startAt = AmalanInfo.startMillis(item, times, dayStart)
        if (now < startAt) {
            feedback = Feedback("Sesi ini dimulai pukul ${Formatters.time(startAt, tz)}.", positive = false)
            return
        }
        sessionAmalan = item
    }

    /** Bagikan teks lewat share sheet sistem (WhatsApp dsb.) — tanpa server/akun. */
    fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "Bagikan")) }
    }

    fun claimChest() {
        val gained = progress.claimChest(questsDone, dayKey)
        if (gained > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            flyAmount = gained
            flySeed++
            feedback = Feedback("Alhamdulillah, peti permata dibuka: +$gained permata.")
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
        feedback = Feedback("Mencari lokasi dan masjid terdekat — tetaplah di masjid hingga terverifikasi…")
        scope.launch {
            // MosqueCheck mencatat lewat instance ProgressStore yang sama dan
            // sudah menyertakan permata (termasuk multiplier Jumat) pada hasil.
            val result = MosqueCheck.checkNow(context, kind, dayStart)
            mosqueChecking = false
            if (result.celebratedNow) celebrateKey++
            if (result.gemsGained > 0) {
                flyAmount = result.gemsGained
                flySeed++
            }
            feedback = Feedback(
                result.message,
                positive = result.atMosque || result.xpGained > 0,
            )
            val lat = result.searchLatitude
            val lon = result.searchLongitude
            if (!result.atMosque && lat != null && lon != null) {
                osmPending = OsmPendingMosque(lat, lon, result.nearest?.name)
            }
        }
    }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(3200)
            feedback = null
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Pada layar lebar beberapa kartu kecil ditata dua kolom agar halaman
        // tidak memanjang; ponsel tetap satu kolom.
        val wide = maxWidth >= 600.dp

        // Beranda dipecah menjadi empat halaman kartu (Hari Ini/Progres/
        // Amalan/Akhirat). Satu LazyColumn dipakai untuk halaman aktif dan
        // pemilih halaman menempel di atas saat daftar digulir.
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 20.dp),
            state = homeListState,
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Box(Modifier.padding(top = 18.dp)) {
                    HomeTopBar(
                        dayStart = dayStart,
                        tz = tz,
                        hijri = hijri.toString(),
                        areaLine = store.areaLine(),
                        countryCode = store.countryCode,
                        autoLocation = store.autoLocation,
                        onOpenSettings = onOpenSettings,
                    )
                }
            }

            stickyHeader(key = "home-page-selector") {
                HomePageSelector(
                    selected = page,
                    onSelect = { page = it },
                )
            }

            when (page) {
                HomePage.HARI_INI -> {
                    item {
                        NextPrayerHero(
                            nextWajib = nextWajib,
                            nextSunnah = nextSunnah,
                            nextAny = nextAny,
                            now = now,
                            progress = progressFraction,
                            previousWajibMillis = previousWajib,
                            tz = tz,
                            iqamahMillis = nextIqamahAt,
                        )
                    }

                    item {
                        PrayerTimesStrip(
                            times = todayWajib,
                            nextWajib = nextWajib,
                            now = now,
                            tz = tz,
                            expanded = showAllSchedule,
                            onToggleExpand = { showAllSchedule = !showAllSchedule },
                        )
                    }

                    if (store.autoLocation && !hasLocation) {
                        item {
                            LocationBanner(onRequestGps = onRequestGps)
                        }
                    }

                    if (showRamadanCard) {
                        item {
                            RamadanCard(
                                inRamadan = inRamadan,
                                isEidFitr = isEidFitr,
                                daysToRamadan = daysToRamadan,
                                hijriToday = hijriToday,
                                imsakMillis = times.imsak,
                                maghribMillis = times.maghrib,
                                now = now,
                                inLastTenNights = inLastTenNights,
                                isLaylatulNight = isLaylatulNight,
                                todayPages = todayTadarusPages,
                                ramadanTotalPages = ramadanTotalPages,
                                goalPages = store.tadarusGoalPages,
                                tz = tz,
                                onAddPages = { delta -> progress.addTadarusPages(dayKey, delta) },
                            )
                        }
                    }

                    if (isFriday) {
                        item {
                            FridayCard(
                                dhuhrMillis = times.dhuhr,
                                now = now,
                                tz = tz,
                                kahfDone = progress.isAmalanDone(dayKey, "jumat_kahf"),
                                awalDone = progress.isAmalanDone(dayKey, "jumat_awal"),
                                shalawatDone = progress.isAmalanDone(dayKey, "shalawat"),
                                sedekahDone = progress.isAmalanDone(dayKey, "sedekah"),
                                onToggleKahf = {
                                    if (progress.isAmalanDone(dayKey, "jumat_kahf")) {
                                        progress.undoAmalanDone(dayKey, "jumat_kahf")
                                    } else {
                                        progress.markAmalanDone(dayKey, "jumat_kahf")
                                        feedback = Feedback("Alhamdulillah, membaca Al-Kahf dicatat.")
                                    }
                                },
                                onToggleAwal = {
                                    if (progress.isAmalanDone(dayKey, "jumat_awal")) {
                                        progress.undoAmalanDone(dayKey, "jumat_awal")
                                    } else {
                                        progress.markAmalanDone(dayKey, "jumat_awal")
                                        feedback = Feedback("Datang awal untuk Jumat dicatat.")
                                    }
                                },
                                onToggleShalawat = {
                                    AmalanInfo.byId("shalawat")?.let { toggleAmalan(it) }
                                },
                                onToggleSedekah = {
                                    AmalanInfo.byId("sedekah")?.let { toggleAmalan(it) }
                                },
                            )
                        }
                    }

                    val criticalIssues = AlarmHealth.issues(AlarmHealth.read(context, store))
                        .filter { it.severity == AlarmHealth.Severity.CRITICAL }
                    if (criticalIssues.isNotEmpty()) {
                        item {
                            AlarmReliabilityBanner(
                                title = criticalIssues.first().title,
                                onOpen = onOpenSettings,
                            )
                        }
                    }

                    if (!notificationsEnabled) {
                        item {
                            NotificationPermissionBanner(
                                onOpen = {
                                    context.startActivity(
                                        Intent(AndroidSettings.ACTION_APP_NOTIFICATION_SETTINGS)
                                            .putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName)
                                    )
                                }
                            )
                        }
                    }

                    // Kartu konteks: khusyuk, layar imam, dan tasbih. Di layar
                    // lebar dua kartu pertama berdampingan.
                    if (wide) {
                        item {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(Modifier.weight(1f)) {
                                    KhusyukHomeCard(
                                        store = store,
                                        now = now,
                                        onOpenSettings = onOpenSettings,
                                    )
                                }
                                Box(Modifier.weight(1f)) {
                                    ImamHomeCard()
                                }
                            }
                        }
                        item {
                            TasbihHomeCard()
                        }
                    } else {
                        item {
                            KhusyukHomeCard(store = store, now = now, onOpenSettings = onOpenSettings)
                        }
                        item {
                            ImamHomeCard()
                        }
                        item {
                            TasbihHomeCard()
                        }
                    }

                    item {
                        DailyMissionCard(
                            completedCount = completedCount,
                            amalanDone = amalanDone,
                            amalanTotal = amalanToday.size,
                            doneKinds = doneKinds,
                            mosqueNames = mosqueNames,
                            xpByKind = xpByKind,
                            evidenceByKind = evidenceByKind,
                            mosqueChecking = mosqueChecking,
                            onMosqueCheck = { checkMosqueNow() },
                            isFriday = isFriday,
                            now = now,
                            times = todayWajib,
                            tz = tz,
                            nextWajib = nextWajib,
                            onToggle = { kind, at -> togglePrayer(kind, at) },
                        )
                    }

                    if (todayMissable.isNotEmpty() || pendingQadha.isNotEmpty()) {
                        item {
                            QadhaCard(
                                todayMissable = todayMissable,
                                pending = pendingQadha,
                                isFriday = isFriday,
                                tz = tz,
                                onMarkDone = { kind, at -> togglePrayer(kind, at) },
                                onMarkMissed = { kind ->
                                    progress.markMissed(dayKey, kind)
                                    feedback = Feedback(
                                        "${labelFor(kind, isFriday)} ditandai terlewat — qadha kapan sempat, tanpa XP.",
                                        positive = false,
                                    )
                                },
                                onQadhaDone = { missedDay, kind ->
                                    if (progress.markQadhaDone(missedDay, kind)) {
                                        feedback = Feedback("Qadha ${kind.label} ($missedDay) dicatat. Semoga diterima.")
                                    }
                                },
                                onUndoMissed = { missedDay, kind ->
                                    progress.undoMissed(missedDay, kind)
                                    feedback = Feedback("Tanda terlewat ${kind.label} dibatalkan.", positive = false)
                                },
                            )
                        }
                    }

                    item {
                        ScheduleCard(
                            reminders = reminders,
                            nextSunnah = nextSunnah,
                            expanded = showAllSchedule,
                            onToggleExpand = { showAllSchedule = !showAllSchedule },
                            onReminderClick = { selected = it },
                            tz = tz,
                            imsakMillis = times.imsak,
                            syuruqMillis = times.sunrise,
                            onOpenMonthly = { showMonthlySchedule = true },
                        )
                    }

                    item {
                        QuickActions(
                            onOpenSunnah = onOpenSunnah,
                            onOpenKiblat = onOpenKiblat,
                            onOpenDalil = onOpenDalil,
                        )
                    }
                }

                HomePage.PROGRES -> {
                    item {
                        ProgressSection(
                            streak = streak,
                            xp = totalXp,
                            gems = totalGems,
                            levelInfo = levelInfo,
                            week = week,
                            onStreakClick = { showStreakInfo = true },
                        )
                    }

                    item {
                        WeeklyFocusCard(
                            focusItem = focusItem,
                            candidates = focusCandidates,
                            isDone = { progress.isAmalanDone(dayKey, it) },
                            onPick = { item ->
                                store.setWeeklyFocus(item.id, FocusRules.weekKey(todayDate))
                                feedback = Feedback("Fokus pekan ini: ${item.title}. Kecil, dijaga terus-menerus.")
                            },
                            onStartSession = { startSession(it) },
                            onToggle = { toggleAmalan(it) },
                        )
                    }

                    if (!store.focusMode) {
                        item {
                            DailyQuestCard(
                                todayXp = todayXp,
                                fardhuCount = completedCount,
                                questAmalanTitle = questAmalan?.title,
                                questAmalanDone = questAmalanDone,
                                chestClaimed = progress.chestClaimed(dayKey),
                                isFriday = isFriday,
                                onClaimChest = { claimChest() },
                            )
                        }
                    }

                    item {
                        CircleCard(
                            members = store.circleMembers,
                            isReminded = { progress.isReminded(dayKey, it) },
                            summaryText = CircleRules.weeklySummary(
                                prayers = week.sumOf { it.count },
                                activeDays = week.count { it.count > 0 },
                                streak = streak,
                                reminded = progress.remindedInLastDays(dayKey),
                            ),
                            onAdd = { name ->
                                store.addCircleMember(name)
                                feedback = Feedback(
                                    "${CircleRules.sanitize(name)} ditambahkan ke lingkaranku. " +
                                        "Ajak beliau berjamaah, bukan sekadar diingatkan."
                                )
                            },
                            onRemove = { name ->
                                store.removeCircleMember(name)
                                feedback = Feedback("$name dihapus dari lingkaranku.", positive = false)
                            },
                            onToggleReminded = { name ->
                                if (progress.isReminded(dayKey, name)) {
                                    progress.undoReminded(dayKey, name)
                                } else {
                                    progress.markReminded(dayKey, name)
                                    feedback = Feedback(
                                        "Alhamdulillah, $name sudah diingatkan hari ini. Semoga Allah mudahkan."
                                    )
                                }
                            },
                            onShare = { shareText(it) },
                            reminderTextFor = { name ->
                                CircleRules.reminderMessage(name, labelFor(lastWajibKind, isFriday))
                            },
                        )
                    }
                }

                HomePage.AMALAN -> {
                    if (comebackNeeded) {
                        item {
                            ComebackCard(
                                onStart = {
                                    store.setComebackDismissed(dayKey)
                                    feedback = Feedback(
                                        "Mulai dari satu shalat berikutnya — semoga Allah mudahkan."
                                    )
                                },
                                onDismiss = { store.setComebackDismissed(dayKey) },
                            )
                        }
                    }

                    item {
                        AmalanCard(
                            items = amalanToday,
                            now = now,
                            dayStart = dayStart,
                            times = times,
                            tz = tz,
                            isDone = { progress.isAmalanDone(dayKey, it) },
                            xpFor = { progress.xpForAmalan(dayKey, it) },
                            onToggle = { toggleAmalan(it) },
                            focusId = focusId,
                            onStartSession = { startSession(it) },
                        )
                    }

                    // Dalil kontekstual & dalil hari ini berdampingan di layar lebar.
                    val contextualAction = {
                        when (contextual.action) {
                            ContextAction.OPEN_DALIL -> onOpenDalil()
                            ContextAction.OPEN_SUNNAH -> onOpenSunnah()
                            ContextAction.START_SESSION -> {
                                val amalan = contextual.amalanId?.let { AmalanInfo.byId(it) }
                                if (amalan != null) startSession(amalan) else onOpenDalil()
                            }
                        }
                    }
                    if (wide) {
                        item {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(Modifier.weight(1f)) {
                                    ContextualDalilCard(
                                        item = contextual,
                                        dalil = contextualDalil,
                                        onAction = contextualAction,
                                    )
                                }
                                Box(Modifier.weight(1f)) {
                                    DalilHariIniCard(
                                        dalil = dailyDalil,
                                        onOpenDalil = onOpenDalil,
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            ContextualDalilCard(
                                item = contextual,
                                dalil = contextualDalil,
                                onAction = contextualAction,
                            )
                        }
                        item {
                            DalilHariIniCard(
                                dalil = dailyDalil,
                                onOpenDalil = onOpenDalil,
                            )
                        }
                    }

                    if (isEvening || tonightIntention != null) {
                        item {
                            NightIntentCard(
                                existing = tonightIntention,
                                tomorrowFajrLabel = Formatters.time(tomorrowFajr, tz),
                                departSuggestions = listOf(30L, 20L, 15L).map {
                                    Formatters.time(tomorrowFajr - it * 60_000L, tz)
                                },
                                onSave = { place, depart, companion ->
                                    store.setNightIntention(place, depart, companion, tomorrowKey)
                                    feedback = Feedback(
                                        "Rencana Subuh besok disimpan. Alarm pagi akan membawanya, insya Allah."
                                    )
                                },
                                onClear = {
                                    store.clearNightIntention()
                                    feedback = Feedback("Rencana malam dihapus.", positive = false)
                                },
                            )
                        }
                    }

                    if (isEvening || store.isMuhasabahFilled(dayKey)) {
                        item {
                            MuhasabahCard(
                                filledEasy = if (store.isMuhasabahFilled(dayKey)) store.muhasabahEasy else "",
                                filledHindrance = store.muhasabahHindrance,
                                onSave = { easy, hindrance ->
                                    store.setMuhasabah(dayKey, easy, hindrance)
                                    feedback = Feedback(
                                        "Muhasabah disimpan. Semoga besok Allah mudahkan langkah kita."
                                    )
                                },
                            )
                        }
                    }
                }

                HomePage.AKHIRAT -> {
                    if (!store.focusMode) {
                        item {
                            AkhiratCard(onOpen = { showAkhirat = true })
                        }
                    } else {
                        item {
                            InfoNote(
                                "Mode fokus aktif. Janji akhirat dan misi XP disembunyikan agar " +
                                    "Beranda lebih tenang; matikan di Pengaturan → Tampilan & Aksesibilitas."
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Hisab matahari untuk ${store.areaLine()} • ikuti jadwal masjid setempat.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                )
            }
        }

        // Confetti berada di lapisan atas agar perayaan tetap terlihat di
        // halaman mana pun saat misi harian selesai.
        if (celebrateKey > 0 && !store.reduceMotion) {
            ConfettiBurst(
                trigger = celebrateKey,
                modifier = Modifier.matchParentSize(),
            )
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
        if (!store.reduceMotion) {
            FlyGain(seed = flySeed, amount = flyAmount)
        }
    }


    if (showStreakInfo) {
        AlertDialog(
            onDismissRequest = { showStreakInfo = false },
            shape = RoundedCornerShape(24.dp),
            icon = {
                GameBadge(
                    resId = R.drawable.game_fire,
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                    size = 54.dp,
                    contentDescription = "Rangkaian ibadah",
                )
            },
            title = { Text("Rangkaian & progres", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        "Pemain: dirimu di dunia nyata. Rangkaian = hari dengan minimal satu shalat tercatat.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Shalat: ${progress.totalCompleted()} • Amalan: ${progress.totalAmalanCompleted()}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GameArt(
                            resId = R.drawable.game_gem,
                            modifier = Modifier.size(18.dp),
                            contentDescription = "XP progres",
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "$totalXp XP progres • Level ${levelInfo.level} — ${levelInfo.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Box(
                        Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            Modifier.fillMaxWidth(levelInfo.progress.coerceAtLeast(0.02f))
                                .height(6.dp).clip(CircleShape)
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
                    NextLevelPath(currentLevel = levelInfo.level)
                    LeagueRow(weeklyXp = progress.weeklyXp(dayKey))
                    MonthlyGoalRow(monthlyAmalan = progress.monthlyAmalanCount(dayKey))
                    StreakCalendar(
                        month = YearMonth.from(LocalDate.parse(dayKey)),
                        today = LocalDate.parse(dayKey),
                        isActive = { progress.dayActive(it.toString()) },
                        isFrozen = { progress.isFrozen(it.toString()) },
                    )
                    AchievementsRow(
                        achievements = ProgressRules.achievements(
                            totalPrayers = progress.totalCompleted(),
                            totalAmalan = progress.totalAmalanCompleted(),
                            totalXp = totalXp,
                            bestStreak = progress.bestStreak(),
                        )
                    )
                    val yesterdayKey = LocalDate.parse(dayKey).minusDays(1).toString()
                    if (ProgressRules.canFreeze(progress.dayActive(yesterdayKey), progress.streak(yesterdayKey), totalGems)) {
                        ChunkyButton(
                            text = "Bekukan kemarin • ${ProgressStore.FREEZE_COST} permata",
                            onClick = {
                                if (progress.freezeYesterday(dayKey)) {
                                    feedback = Feedback("Rangkaian dilindungi — kemarin dihitung beku.")
                                }
                            },
                            containerColor = MacawBlue,
                        )
                        Text(
                            "Kemarin dihitung aktif agar rangkaian tidak putus. Permata berkurang ${ProgressStore.FREEZE_COST} (progres aplikasi, bukan pahala).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    InfoNote(
                        "XP & permata hanya penanda progres aplikasi, bukan pahala. Masuk surga adalah " +
                            "rahmat Allah; derajatnya sesuai amal yang diterima."
                    )
                    InfoNote(
                        "Progres: manual +${ProgressStore.XP_MANUAL} XP, di masjid " +
                            "+${ProgressStore.XP_MOSQUE} XP, lengkap 5/5 +${ProgressStore.XP_DAILY_BONUS} XP. " +
                            "Tanpa akun dan tanpa peringkat."
                    )
                    InfoNote(
                        "XP, nama masjid, dan bukti pencatatan tersimpan di perangkat. Deteksi masjid " +
                            "hanya aktif bila sakelar di Pengaturan dinyalakan. Verifikasi masjid " +
                            "memerlukan 2 sampel GPS asli berbeda waktu dalam ±250 m; GPS palsu (mock), " +
                            "akurasi buruk, dan fix kedaluwarsa ditolak untuk verifikasi. " +
                            "Kejujuran tetap di hadapan Allah — aplikasi hanya menjaga agar data " +
                            "tidak mudah dimanipulasi."
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showStreakInfo = false }) { Text("Mengerti") }
            },
        )
    }

    if (showAkhirat) {
        AkhiratDialog(onDismiss = { showAkhirat = false })
    }

    if (showMonthlySchedule) {
        MonthlyScheduleDialog(
            store = store,
            initialMonth = Calendar.getInstance(tz).run {
                timeInMillis = dayStart
                java.time.YearMonth.of(get(Calendar.YEAR), get(Calendar.MONTH) + 1)
            },
            onDismiss = { showMonthlySchedule = false },
        )
    }

    selected?.let { reminder ->
        ReminderDialog(reminder = reminder, tz = tz, onDismiss = { selected = null })
    }

    osmPending?.let { pending ->
        OsmContributionDialog(
            pending = pending,
            isLoggedIn = osmLoggedIn,
            accountName = osmUsername,
            osmConfigured = OsmAuth.isConfigured,
            onDismiss = { osmPending = null },
            onFeedback = { msg, positive -> feedback = Feedback(msg, positive = positive) },
            onAuthChanged = { osmAuthTick++ },
        )
    }

    sessionAmalan?.let { item ->
        AmalanSessionDialog(
            item = item,
            onDismiss = { sessionAmalan = null },
            onComplete = { completeSession(item) },
        )
    }

    if (showNiatCheck) {
        NiatCheckDialog(
            summary = store.intentionFor(dayKey)?.let { NiatRules.summary(it) } ?: "",
            onAnswer = {
                store.setNiatChecked(dayKey)
                showNiatCheck = false
                postPrayerKind = niatCheckKind
                niatCheckKind = null
            },
        )
    }

    postPrayerKind?.let { kind ->
        val items = SessionRules.suggestedAfterPrayer(kind)
            .mapNotNull { AmalanInfo.byId(it) }
            .filter { item ->
                amalanToday.any { it.id == item.id } && !progress.isAmalanDone(dayKey, item.id)
            }
        if (items.isNotEmpty()) {
            PostPrayerDialog(
                kind = kind,
                items = items,
                isFriday = isFriday,
                onDismiss = { postPrayerKind = null },
                onStartSession = { startSession(it) },
                onRecord = {
                    toggleAmalan(it)
                    postPrayerKind = null
                },
            )
        }
    }
}

@Composable
internal fun AkhiratCard(onOpen: () -> Unit) {
    val content = MaterialTheme.colorScheme.onSecondaryContainer
    ChunkyCard(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        borderColor = Gold.copy(alpha = 0.45f),
        shadowColor = Gold.copy(alpha = 0.25f),
        contentPadding = PaddingValues(20.dp),
        onClick = onOpen,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = R.drawable.game_trophy,
                size = 52.dp,
                container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                borderColor = Gold.copy(alpha = 0.55f),
                contentDescription = "Janji akhirat",
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Janji akhirat",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = content,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Rahmat Allah & amal saleh",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = content.copy(alpha = 0.74f),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${SurgaInfo.DEGREE_COUNT}",
                    fontSize = 30.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = content,
                )
                Text(
                    "derajat",
                    style = MaterialTheme.typography.labelSmall,
                    color = content.copy(alpha = 0.72f),
                )
            }
        }
        Spacer(Modifier.height(11.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameArt(
                resId = R.drawable.game_star,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "Firdaus • derajat tertinggi",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.ExtraBold,
                color = content,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "Buka",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = content,
            )
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
internal fun AkhiratDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        AkhiratDialogContent(onDismiss = onDismiss)
    }
}

@Composable
internal fun AkhiratDialogContent(onDismiss: () -> Unit) {
        Box(
            Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 14.dp,
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GameBadge(
                            resId = R.drawable.game_trophy,
                            size = 46.dp,
                            container = MaterialTheme.colorScheme.secondaryContainer,
                            borderColor = Gold.copy(alpha = 0.55f),
                            contentDescription = "Janji akhirat",
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Janji akhirat",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                "Hadiah sejati dari Allah",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Tutup janji akhirat",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item { SurgaPrinciplesCard(SurgaInfo.principles) }
                        item { SurgaDegreeHero() }
                        item { FirdausRewardCard(SurgaInfo.firdaus) }
                        item { SeeingAllahCard(SurgaInfo.seeingAllah) }
                        item {
                            SectionTitle(
                                title = "Nama & sebutan surga",
                                subtitle = "Disebut Al-Qur'an; bukan urutan derajat",
                            )
                        }
                        item { SurgaGardenList(SurgaInfo.gardens) }
                        item {
                            SectionTitle(
                                title = "Kenikmatan yang dijanjikan",
                                subtitle = "Dari Al-Qur'an dan hadits sahih",
                            )
                        }
                        item { SurgaRewardList(SurgaInfo.rewards) }
                        item { InfoNote(SurgaInfo.XP_NOTE) }
                    }
                    Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)) {
                        ChunkyButton(text = "Tutup", onClick = onDismiss)
                    }
                }
            }
        }
}

@Composable
private fun SurgaPrinciplesCard(principles: List<SurgaPrinciple>) {
    val content = MaterialTheme.colorScheme.onPrimaryContainer
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                "Rahmat & amal",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = content,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "Masuk surga karena rahmat-Nya; derajat sesuai amal yang diterima.",
                style = MaterialTheme.typography.bodySmall,
                color = content.copy(alpha = 0.82f),
            )
            Spacer(Modifier.height(10.dp))
            principles.forEachIndexed { index, principle ->
                Row(verticalAlignment = Alignment.Top) {
                    GameBadge(
                        resId = surgaPrincipleArt(principle.id),
                        size = 34.dp,
                        container = MaterialTheme.colorScheme.surface.copy(alpha = 0.60f),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                        contentDescription = principle.title,
                    )
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            principle.title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            principle.value,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = content,
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            principle.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = content.copy(alpha = 0.88f),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            principle.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = content.copy(alpha = 0.70f),
                        )
                    }
                }
                if (index != principles.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 43.dp, top = 10.dp, bottom = 10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    )
                }
            }
        }
    }
}

private fun surgaPrincipleArt(id: String): Int = when (id) {
    "rahmat" -> R.drawable.game_dua
    "derajat" -> R.drawable.game_medal
    "diterima" -> R.drawable.game_target
    else -> R.drawable.game_star
}

@Composable
private fun SurgaDegreeHero() {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = BrandGreen,
        border = BorderStroke(1.dp, BrandGreenDark),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Tag(
                    text = "Derajat surga",
                    container = Color.White.copy(alpha = 0.14f),
                    contentColor = Color.White,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${SurgaInfo.DEGREE_COUNT}",
                        color = GoldLight,
                        fontSize = 42.sp,
                        lineHeight = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "derajat",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    SurgaInfo.DEGREE_PROMISE,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE8F5EE),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    SurgaInfo.DEGREE_NOTE,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldLight,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    SurgaInfo.DEGREE_SOURCE,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCDEBDA),
                )
            }
            Spacer(Modifier.width(10.dp))
            GameBadge(
                resId = R.drawable.game_trophy,
                size = 54.dp,
                container = Color.White.copy(alpha = 0.12f),
                borderColor = GoldLight.copy(alpha = 0.55f),
                contentDescription = "Piala surga",
            )
        }
    }
}

@Composable
internal fun FirdausRewardCard(garden: SurgaGarden) {
    val content = MaterialTheme.colorScheme.onSecondaryContainer
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shadowElevation = 4.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            GameBadge(
                resId = R.drawable.game_trophy,
                size = 44.dp,
                container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                borderColor = Gold.copy(alpha = 0.45f),
                contentDescription = "Firdaus",
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        garden.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = content,
                        modifier = Modifier.weight(1f),
                    )
                    Tag(
                        text = "Tertinggi",
                        container = Gold.copy(alpha = 0.22f),
                        contentColor = content,
                    )
                }
                Text(
                    garden.meaning,
                    style = MaterialTheme.typography.labelMedium,
                    color = content.copy(alpha = 0.78f),
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    garden.promise,
                    style = MaterialTheme.typography.bodySmall,
                    color = content,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    garden.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = content.copy(alpha = 0.72f),
                )
            }
        }
    }
}

@Composable
internal fun SeeingAllahCard(reward: SurgaReward) {
    val content = MaterialTheme.colorScheme.onTertiaryContainer
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shadowElevation = 4.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            GameBadge(
                resId = R.drawable.game_sun,
                size = 44.dp,
                container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                borderColor = Gold.copy(alpha = 0.45f),
                contentDescription = reward.title,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Puncak kenikmatan",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                Text(
                    reward.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = content,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    reward.promise,
                    style = MaterialTheme.typography.bodySmall,
                    color = content,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    reward.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = content.copy(alpha = 0.72f),
                )
            }
        }
    }
}

@Composable
internal fun SurgaGardenList(gardens: List<SurgaGarden>) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shadowElevation = 3.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            gardens.forEachIndexed { index, garden ->
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    GameBadge(
                        resId = R.drawable.game_star,
                        size = 32.dp,
                        container = MaterialTheme.colorScheme.secondaryContainer,
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.24f),
                        contentDescription = garden.name,
                    )
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                garden.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                garden.meaning,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(1.dp))
                        Text(
                            garden.promise,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            garden.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (index != gardens.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 53.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun SurgaRewardList(rewards: List<SurgaReward>) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            rewards.forEachIndexed { index, reward ->
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    GameBadge(
                        resId = surgaRewardArt(reward.id),
                        size = 34.dp,
                        container = MaterialTheme.colorScheme.secondaryContainer,
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.24f),
                        contentDescription = reward.title,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            reward.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            reward.promise,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            reward.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        )
                    }
                }
                if (index != rewards.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

private fun surgaRewardArt(id: String): Int = when (id) {
    "ridha" -> R.drawable.game_dua
    "ampunan" -> R.drawable.game_sparkles
    "kekal" -> R.drawable.game_clock
    "sungai" -> R.drawable.game_sunrise
    "istana" -> R.drawable.game_mosque
    "pakaian" -> R.drawable.game_gem
    "makanan" -> R.drawable.game_charity
    "pasangan" -> R.drawable.game_star
    "tenang" -> R.drawable.game_sunset
    "salam" -> R.drawable.game_dua
    "penyambutan" -> R.drawable.game_star
    "tak_terbayangkan" -> R.drawable.game_sparkles
    else -> R.drawable.game_star
}

/**
 * Bagian progres di bawah jadwal, disusun mengikuti dua kartu template
 * Fitness App: BodyMeasurementView (kartu putih sudut kanan-atas 68dp,
 * angka besar di kiri, info kecil di kanan, divider, tiga kolom nilai di
 * bawah) dan GlassView (kartu periwinkle #D7E0F9 dengan gambar menonjol
 * di kiri-atas) yang kini memuat grafik batang pekan ini. Semua angka
 * adalah penanda progres aplikasi, bukan pahala.
 */
@Composable
private fun ProgressSection(
    streak: Int,
    xp: Int,
    gems: Int,
    levelInfo: LevelInfo,
    week: List<DayProgress>,
    onStreakClick: () -> Unit,
) {
    val todayProgress = week.lastOrNull { it.isToday }
    val fardhuToday = todayProgress?.count ?: 0
    val amalanToday = todayProgress?.amalanCount ?: 0
    val fardhuWeek = week.sumOf { it.count }
    val amalanWeek = week.sumOf { it.amalanCount }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // BodyMeasurementView: fardhu hari ini sebagai "weight" besar.
        ChunkyCard(
            shape = RoundedCornerShape(
                topStart = 8.dp,
                bottomStart = 8.dp,
                bottomEnd = 8.dp,
                topEnd = 68.dp,
            ),
            containerColor = MaterialTheme.colorScheme.surface,
            contentPadding = PaddingValues(start = 20.dp, end = 24.dp, top = 16.dp, bottom = 16.dp),
        ) {
            Column {
                Text(
                    "Fardhu hari ini",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    letterSpacing = (-0.1).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp),
                )
                Row(
                    Modifier.fillMaxWidth().clickable(onClick = onStreakClick),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            fardhuToday.toString(),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 32.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 4.dp, bottom = 3.dp),
                        )
                        Text(
                            "/5",
                            fontWeight = FontWeight.Medium,
                            fontSize = 18.sp,
                            letterSpacing = (-0.2).sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (streak > 0) "Rangkaian $streak hari" else "Belum berangkaian",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Lv ${levelInfo.level} • $xp XP • $gems permata",
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.background)
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    MeasurementStat(
                        value = amalanToday.toString(),
                        label = "Amalan hari ini",
                        modifier = Modifier.weight(1f),
                        alignment = Alignment.Start,
                    )
                    MeasurementStat(
                        value = "$fardhuWeek/35",
                        label = "Fardhu pekan ini",
                        modifier = Modifier.weight(1f),
                        alignment = Alignment.CenterHorizontally,
                    )
                    MeasurementStat(
                        value = amalanWeek.toString(),
                        label = "Amalan pekan ini",
                        modifier = Modifier.weight(1f),
                        alignment = Alignment.End,
                    )
                }
                Spacer(Modifier.height(14.dp))
                LevelProgressBar(totalXp = xp, levelInfo = levelInfo)
            }
        }

        // GlassView: kartu periwinkle dengan gambar menonjol, berisi
        // grafik batang fardhu per hari pekan ini.
        WeeklyGlassCard(
            week = week,
            fardhuWeek = fardhuWeek,
            amalanWeek = amalanWeek,
            streak = streak,
        )
    }
}

@Composable
private fun MeasurementStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start,
) {
    Column(modifier, horizontalAlignment = alignment) {
        Text(
            value,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            letterSpacing = (-0.2).sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            maxLines = 1,
        )
    }
}

@Composable
private fun WeeklyGlassCard(
    week: List<DayProgress>,
    fardhuWeek: Int,
    amalanWeek: Int,
    streak: Int,
) {
    val lightBg = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val cardColor = if (lightBg) Color(0xFFD7E0F9) else MaterialTheme.colorScheme.tertiaryContainer
    val textColor = if (lightBg) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
    }
    Box(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(cardColor)
                .padding(start = 68.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        ) {
            Text(
                buildString {
                    append("$fardhuWeek dari 35 fardhu pekan ini")
                    if (amalanWeek > 0) append(" • $amalanWeek amalan")
                    append(if (streak > 0) " • rangkaian $streak hari." else ".")
                    append(" Penanda progres aplikasi, bukan pahala.")
                },
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = textColor,
            )
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth().height(64.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                week.forEach { day ->
                    val fraction = (day.count.coerceIn(0, 5) / 5f).coerceAtLeast(0.08f)
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(
                                when {
                                    day.isToday -> MaterialTheme.colorScheme.primary
                                    day.count >= 5 -> Color(0xFF87A0E5)
                                    day.count > 0 -> Color(0xFF87A0E5).copy(alpha = 0.55f)
                                    else -> Color(0xFF87A0E5).copy(alpha = 0.25f)
                                }
                            ),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                week.forEach { day ->
                    Text(
                        day.label.take(3),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontWeight = if (day.isToday) FontWeight.ExtraBold else FontWeight.Bold,
                        fontSize = 10.sp,
                        color = if (day.isToday) MaterialTheme.colorScheme.primary else textColor,
                        maxLines = 1,
                    )
                }
            }
        }
        GameArt(
            resId = R.drawable.game_medal,
            modifier = Modifier.padding(top = (-12).dp).size(80.dp),
            contentDescription = "Ringkasan pekan ini",
        )
    }
}

@Composable
private fun HomeTopBar(
    dayStart: Long,
    tz: TimeZone,
    hijri: String,
    areaLine: String,
    countryCode: String,
    autoLocation: Boolean,
    onOpenSettings: () -> Unit,
) {
    // App bar template Fitness App: kartu putih mengambang dengan radius
    // besar hanya di sudut bawah-kiri (32dp) dan bayangan lembut; tanggal
    // (Masehi + Hijriah) dan wilayah di kiri, tombol pengaturan di kanan.
    // Lencana progres dipindah ke ProgressSection di bagian bawah.
    Surface(
        shape = RoundedCornerShape(bottomStart = 32.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
    Row(
        Modifier.padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Assalamu’alaikum",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    "${Formatters.dateLong(dayStart, tz)} • $hijri",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                Text(
                    areaLine,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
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
        }
        Spacer(Modifier.width(12.dp))
        Surface(
            onClick = onOpenSettings,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            tonalElevation = 0.dp,
        ) {
            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = "Pengaturan",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
    }
}

/**
 * Pemilih halaman Beranda: empat tab kartu yang ramah jari, menempel di
 * bawah HomeTopBar saat daftar digulir. Warna mengikuti tema (aksen biru).
 */
private data class OsmPendingMosque(
    val latitude: Double,
    val longitude: Double,
    val nearestName: String?,
)

/**
 * Dialog kontribusi titik masjid yang belum terpetakan: kirim catatan OSM
 * (tanpa akun), buka editor OSM, atau tambahkan di Google Maps. Hanya
 * catatan OSM yang dikirim langsung oleh aplikasi; dua tombol lain hanya
 * membuka peta/editor di browser atau aplikasi peta pengguna.
 */
@Composable
private fun OsmContributionDialog(
    pending: OsmPendingMosque,
    isLoggedIn: Boolean,
    accountName: String?,
    osmConfigured: Boolean,
    onDismiss: () -> Unit,
    onFeedback: (String, Boolean) -> Unit,
    onAuthChanged: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember(pending) { mutableStateOf("") }
    var sending by remember(pending) { mutableStateOf(false) }
    var sentUrl by remember(pending) { mutableStateOf<String?>(null) }
    var errorMessage by remember(pending) { mutableStateOf<String?>(null) }
    var successMessage by remember(pending) { mutableStateOf<String?>(null) }

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            errorMessage = "Tidak dapat membuka browser/peta. Periksa internet lalu coba lagi."
        }
    }

    AlertDialog(
        onDismissRequest = { if (!sending) onDismiss() },
        shape = RoundedCornerShape(28.dp),
        title = { Text("Tambahkan ke peta") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Di titik Anda (" +
                        "%.4f, %.4f".format(pending.latitude, pending.longitude) +
                        ") belum ada masjid terpetakan dalam radius 1 km. " +
                        "Bantu agar masjid ini ditemukan aplikasi lain dengan mengirim " +
                        "catatan ke OpenStreetMap, menggambar titiknya di editor OSM, " +
                        "atau menambahkannya di Google Maps (perlu masuk akun Google " +
                        "di aplikasi Maps). Koordinat dan nama hanya dikirim ke OSM " +
                        "saat Anda menekan tombol kirim.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (isLoggedIn) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Masuk sebagai ${accountName ?: "akun OpenStreetMap"}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = {
                                OsmAuth.logout(context)
                                onAuthChanged()
                                onFeedback("Anda sudah keluar dari OpenStreetMap di aplikasi.", true)
                            },
                        ) { Text("Keluar") }
                    }
                } else if (osmConfigured) {
                    ChunkyButton(
                        text = "Masuk dengan OpenStreetMap",
                        onClick = {
                            runCatching { OsmAuth.beginLogin(context) }
                                .onSuccess { url ->
                                    openUrl(url)
                                    onFeedback(
                                        "Selesaikan login di browser OpenStreetMap. " +
                                            "Setelah berhasil, aplikasi kembali otomatis.",
                                        true,
                                    )
                                    onDismiss()
                                }
                                .onFailure {
                                    errorMessage = "Login OSM belum dapat dimulai: " +
                                        (it.message ?: "kesalahan tidak diketahui")
                                }
                        },
                        icon = Icons.Filled.LocationOn,
                    )
                    Text(
                        "Login dibuka di browser resmi OpenStreetMap (OAuth). " +
                            "Password Anda tidak pernah masuk ke aplikasi ini; " +
                            "token sesi disimpan terenkripsi di perangkat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        "Login akun OpenStreetMap belum dikonfigurasi di aplikasi ini. " +
                            "Anda tetap dapat memakai editor OSM atau Google Maps di bawah.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama masjid di lokasi ini") },
                    placeholder = { Text(pending.nearestName ?: "mis. Masjid Al-Ikhlas") },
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
                if (sentUrl != null) {
                    Text(
                        successMessage ?: "Terkirim ke OpenStreetMap. Syukran.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                errorMessage?.let { msg ->
                    Text(
                        msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (sentUrl == null) {
                    if (isLoggedIn) {
                        ChunkyButton(
                            text = if (sending) "Menambahkan titik\u2026" else "Tambahkan titik masjid (akun saya)",
                            onClick = {
                                if (sending) return@ChunkyButton
                                sending = true
                                errorMessage = null
                                scope.launch {
                                    OsmAuth.createMosqueNode(
                                        context, pending.latitude, pending.longitude,
                                        name.ifBlank { null },
                                    ).fold(
                                        onSuccess = { url ->
                                            sentUrl = url
                                            successMessage = "Titik masjid ditambahkan ke " +
                                                "OpenStreetMap atas nama akun Anda dan langsung " +
                                                "menjadi data publik OSM (tampilan peta dapat " +
                                                "menyesuaikan beberapa menit). Syukran."
                                        },
                                        onFailure = { e ->
                                            errorMessage = "Gagal menambahkan titik" +
                                                (e.message?.let { ": $it" } ?: ".") +
                                                " Coba lagi atau gunakan editor di bawah."
                                        },
                                    )
                                    sending = false
                                }
                            },
                            icon = Icons.Filled.LocationOn,
                            enabled = !sending,
                        )
                    }
                    ChunkyButton(
                        text = if (sending) "Mengirim catatan\u2026" else "Kirim catatan ke OpenStreetMap",
                        onClick = {
                            if (sending) return@ChunkyButton
                            sending = true
                            errorMessage = null
                            scope.launch {
                                OsmContribution.createNote(
                                    pending.latitude, pending.longitude, name.ifBlank { null },
                                ).fold(
                                    onSuccess = { url ->
                                        sentUrl = url
                                        successMessage = "Catatan terkirim ke OpenStreetMap. " +
                                            "Mapper akan meninjaunya lalu menambahkannya ke peta. Syukran."
                                    },
                                    onFailure = { e ->
                                        errorMessage = "Gagal mengirim catatan" +
                                            (e.message?.let { ": $it" } ?: ".") +
                                            " Periksa internet, atau gunakan editor di bawah."
                                    },
                                )
                                sending = false
                            }
                        },
                        icon = Icons.Filled.LocationOn,
                        enabled = !sending,
                    )
                    ChunkyButton(
                        text = "Buka editor OpenStreetMap",
                        onClick = {
                            openUrl(OsmContribution.editorUrl(pending.latitude, pending.longitude))
                            onFeedback(
                                "Di editor OSM: tambahkan titik masjid di lokasi Anda, " +
                                    "beri nama, lalu unggah. Perlu akun OpenStreetMap untuk menyimpan.",
                                true,
                            )
                            onDismiss()
                        },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ChunkyButton(
                        text = "Tambahkan di Google Maps",
                        onClick = {
                            openUrl(OsmContribution.googleMapsUrl(pending.latitude, pending.longitude))
                            onFeedback(
                                "Di Google Maps: ketuk Tambahkan tempat bila Anda masuk " +
                                    "akun Google. Aplikasi ini tidak mengirim data apa pun ke Google.",
                                true,
                            )
                            onDismiss()
                        },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val url = sentUrl
                    if (url != null) {
                        ChunkyButton(
                            text = "Lihat catatan di OSM",
                            onClick = { openUrl(url) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (!sending) onDismiss() }) {
                Text(if (sentUrl != null) "Selesai" else "Tutup")
            }
        },
    )
}

@Composable
private fun HomePageSelector(
    selected: HomePage,
    onSelect: (HomePage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HomePage.entries.forEach { item ->
                    val active = selected == item
                    val container by animateColorAsState(
                        targetValue = if (active) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface,
                        label = "homePageContainer",
                    )
                    val content by animateColorAsState(
                        targetValue = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "homePageContent",
                    )
                    Surface(
                        onClick = { onSelect(item) },
                        modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = container,
                        contentColor = content,
                        shadowElevation = if (active) 4.dp else 0.dp,
                        tonalElevation = 0.dp,
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                item.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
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
    now: Long,
    progress: Float,
    previousWajibMillis: Long,
    tz: TimeZone,
    iqamahMillis: Long? = null,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "heroProgress",
    )
    val nextKind = PrayerKind.entries.firstOrNull { kind ->
        nextWajib?.id?.contains(kind.name.lowercase()) == true
    } ?: PrayerKind.FAJR
    val prepReminder = nextAny?.takeIf { it.kind == ReminderKind.PRE_WAJIB }
    val secondRow = nextSunnah ?: prepReminder
    val remainingText = nextWajib?.let { reminder ->
        val diffMin = ((reminder.triggerMillis - now).coerceAtLeast(0) / 60000L).toInt()
        String.format(java.util.Locale.US, "%d:%02d", diffMin / 60, diffMin % 60)
    } ?: "--:--"
    // MediterraneanDietView template Fitness App: kartu putih sudut
    // kanan-atas 68dp; kolom kiri berisi dua baris berbilah warna
    // (#87A0E5 dan #F56E98, 2x48dp), kanan adalah ring progres 108dp
    // (busur #2633C5 di atas #8A98E8, total sapuan 220 derajat dari
    // 140 derajat) mengelilingi lingkaran 100dp berisi sisa waktu.
    // Baris 1 = shalat wajib berikutnya, baris 2 = sunnah/persiapan.
    ChunkyCard(
        shape = RoundedCornerShape(
            topStart = 8.dp,
            bottomStart = 8.dp,
            bottomEnd = 8.dp,
            topEnd = 68.dp,
        ),
        containerColor = MaterialTheme.colorScheme.surface,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .width(2.dp)
                            .height(48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF87A0E5).copy(alpha = 0.5f))
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Shalat berikutnya",
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            letterSpacing = (-0.1).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            GameArt(resId = prayerArt(nextKind), modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(4.dp))
                            AnimatedContent(
                                targetState = nextWajib?.title?.removePrefix("Waktu Shalat ") ?: "—",
                                transitionSpec = {
                                    (fadeIn(tween(260)) + slideInVertically { it / 4 }) togetherWith
                                        (fadeOut(tween(180)) + slideOutVertically { -it / 4 })
                                },
                                label = "nextPrayerName",
                            ) { title ->
                                Text(
                                    title,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 20.sp,
                                    lineHeight = 24.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                nextWajib?.let { Formatters.time(it.triggerMillis, tz) } ?: "--:--",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(bottom = 1.dp),
                            )
                        }
                        Text(
                            buildString {
                                append("dalam ${compactCountdown(nextWajib?.triggerMillis, now)}")
                                if (iqamahMillis != null) {
                                    append(" • Iqamah ${Formatters.time(iqamahMillis, tz)}")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                        )
                    }
                }
                if (secondRow != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .width(2.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFF56E98).copy(alpha = 0.5f))
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                if (secondRow.kind == ReminderKind.SUNNAH) "Sunnah berikutnya" else "Persiapan",
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp,
                                letterSpacing = (-0.1).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                GameArt(resId = R.drawable.game_sparkles, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    secondRow.title,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(bottom = 1.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    Formatters.time(secondRow.triggerMillis, tz),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    lineHeight = 20.sp,
                                    modifier = Modifier.padding(bottom = 1.dp),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.width(4.dp))
            HeroDietRing(progress = animatedProgress, remaining = remainingText)
        }
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                Formatters.time(previousWajibMillis, tz),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Text(
                nextWajib?.let { Formatters.time(it.triggerMillis, tz) } ?: "",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun HeroDietRing(progress: Float, remaining: String) {
    val arcColor = MaterialTheme.colorScheme.primary
    Box(Modifier.size(108.dp), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            val inset = 6.dp.toPx()
            val arcSize = androidx.compose.ui.geometry.Size(
                size.width - inset * 2,
                size.height - inset * 2,
            )
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(
                color = Color(0xFF8A98E8).copy(alpha = 0.35f),
                startAngle = 140f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                ),
            )
            drawArc(
                color = arcColor,
                startAngle = 140f,
                sweepAngle = 220f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                ),
            )
        }
        Box(
            Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(4.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    remaining,
                    fontWeight = FontWeight.Normal,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
                Text(
                    "tersisa",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                )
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
            GameBadge(
                resId = R.drawable.game_gem,
                size = 38.dp,
                container = MangoSoft,
                borderColor = Gold.copy(alpha = 0.45f),
                contentDescription = "Permata XP",
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Lv ${levelInfo.level} • ${levelInfo.title}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "$totalXp XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.weight(1f).height(6.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            Modifier.fillMaxWidth(animated.coerceAtLeast(0.02f))
                                .height(6.dp).clip(CircleShape)
                                .background(Mango)
                        )
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(
                        if (levelInfo.xpForNext > 0) {
                            "${levelInfo.xpIntoLevel}/${levelInfo.xpForNext}"
                        } else {
                            "MAX"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Kapsul vertikal ala WaterView + WaveView template: latar #E8EDFE,
 * dua lapis gelombang sinus gradien biru tua (belakang alpha 0.2-0.5,
 * depan 0.4-1.0) mengisi bagian bawah sebanding persentase, dan angka
 * persen ala template (angka besar + "%" kecil) di sepertiga atas.
 * Warna teks menyesuaikan lapisan di belakangnya agar selalu terbaca.
 * Dipakai untuk capaian hari ini di DailyMissionCard.
 */
@Composable
private fun WaveCapsule(percent: Int) {
    val p = percent.coerceIn(0, 100)
    Box(
        Modifier
            .width(56.dp)
            .height(112.dp)
            .clip(CircleShape)
            .background(Color(0xFFE8EDFE)),
    ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            fun wavePath(fraction: Float, phase: Float, amplitudeDp: Float): androidx.compose.ui.graphics.Path {
                val levelY = size.height * (1f - fraction)
                val path = androidx.compose.ui.graphics.Path()
                path.moveTo(0f, size.height)
                path.lineTo(0f, levelY)
                var x = 0f
                while (x < size.width) {
                    val waveY = levelY + sin(x / size.width * 2f * PI.toFloat() + phase) * amplitudeDp.dp.toPx()
                    path.lineTo(x, waveY)
                    x += 3.dp.toPx()
                }
                path.lineTo(size.width, size.height)
                path.close()
                return path
            }
            // Lapisan belakang: gradien biru tua alpha 0.2 -> 0.5
            drawPath(
                path = wavePath(((p - 8).coerceAtLeast(0)) / 100f, 1.1f, 5f),
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2633C5).copy(alpha = 0.2f),
                        Color(0xFF2633C5).copy(alpha = 0.5f),
                    ),
                ),
            )
            // Lapisan depan: gradien biru tua alpha 0.4 -> 1.0
            drawPath(
                path = wavePath(p / 100f, 0f, 3.5f),
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2633C5).copy(alpha = 0.4f),
                        Color(0xFF2633C5),
                    ),
                    start = androidx.compose.ui.geometry.Offset.Zero,
                    end = androidx.compose.ui.geometry.Offset.Infinite,
                ),
            )
        }
        Row(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 22.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                p.toString(),
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                color = if (p >= 55) Color.White else Color(0xFF2633C5),
            )
            Text(
                "%",
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = if (p >= 55) Color.White else Color(0xFF2633C5),
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}

@Composable
private fun DailyMissionCard(
    completedCount: Int,
    amalanDone: Int,
    amalanTotal: Int,
    doneKinds: Set<PrayerKind>,
    mosqueNames: Map<PrayerKind, String?>,
    xpByKind: Map<PrayerKind, Int>,
    evidenceByKind: Map<PrayerKind, EntryEvidence?> = emptyMap(),
    mosqueChecking: Boolean,
    onMosqueCheck: () -> Unit,
    isFriday: Boolean,
    now: Long,
    times: List<Pair<PrayerKind, Long>>,
    tz: TimeZone,
    nextWajib: Reminder?,
    onToggle: (PrayerKind, Long) -> Unit,
) {
    val overall = AmalanRules.overallFraction(
        fardhuDone = completedCount,
        fardhuTotal = ProgressStore.WAJIB.size,
        amalanDone = amalanDone,
        amalanTotal = amalanTotal,
    )
    val message = when {
        completedCount >= ProgressStore.WAJIB.size && amalanDone >= amalanTotal ->
            "Lengkap. Semoga istiqamah."
        completedCount >= ProgressStore.WAJIB.size ->
            "Fardhu lengkap. Amalan menanti."
        completedCount >= 3 -> "Separuh lebih. Sedikit lagi."
        completedCount > 0 -> "Satu langkah nyata."
        else -> "Mulai dari satu shalat."
    }
    // Kartu ini kini murni jadwal: judul, ringkasan capaian, lima waktu,
    // lalu tombol masjid. Ubin misi, level, dan strip pekan dipindah ke
    // ProgressSection + DailyQuestCard di bawah.
    ChunkyCard(contentPadding = PaddingValues(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Jadwal shalat hari ini",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "$completedCount dari ${ProgressStore.WAJIB.size} shalat tercatat" +
                        if (amalanTotal > 0) " • $amalanDone amalan" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            WaveCapsule(percent = (overall * 100).roundToInt())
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
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            )
        }
        Spacer(Modifier.height(10.dp))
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
                    integrityLevel = evidenceByKind[kind]?.level,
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
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Verifikasi masjid: 2 sampel GPS asli • radius ±250 m",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        AnimatedVisibility(
            visible = completedCount >= ProgressStore.WAJIB.size,
            enter = fadeIn(tween(250)) + expandVertically(tween(250)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(150)),
        ) {
            Column {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)),
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GameArt(
                            resId = R.drawable.game_trophy,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            "Fardhu lengkap • Alhamdulillah",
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
private fun NextLevelPath(currentLevel: Int) {
    val upcoming = XpRules.milestones.filter { it.level > currentLevel }.take(3)
    if (upcoming.isEmpty()) return
    Spacer(Modifier.height(8.dp))
    Text(
        "Jalur berikutnya",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    upcoming.forEach { milestone ->
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val nodeAccent = levelAccent(milestone.level)
            GameBadge(
                resId = if (milestone.level == XpRules.milestones.last().level) {
                    R.drawable.game_trophy
                } else {
                    R.drawable.game_medal
                },
                container = nodeAccent.copy(alpha = 0.16f),
                borderColor = nodeAccent.copy(alpha = 0.45f),
                size = 32.dp,
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    milestone.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Level ${milestone.level}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                "${milestone.threshold} XP",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
    integrityLevel: IntegrityLevel? = null,
    available: Boolean,
    isNext: Boolean,
    onClick: () -> Unit,
) {
    val label = labelFor(kind, isFriday)
    val accent = prayerAccent(kind)
    val container by animateColorAsState(
        targetValue = when {
            done -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(220),
        label = "missionRowColor",
    )
    // Baris template: borderless, bayangan lembut, lingkaran ikon
    // berwarna aksen shalat, dan bilah aksen vertikal di tepi kiri.
    Surface(
        onClick = onClick,
        enabled = available || done,
        shape = RoundedCornerShape(18.dp),
        color = container,
        shadowElevation = if (isNext || done) 4.dp else 2.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().animateContentSize(),
    ) {
        Row(
            Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (isNext || done) accent
                        else accent.copy(alpha = 0.35f)
                    )
            )
            Spacer(Modifier.width(10.dp))
            GameBadge(
                resId = prayerArt(kind),
                container = accent.copy(alpha = 0.16f),
                borderColor = accent.copy(alpha = 0.10f),
                size = 42.dp,
                contentDescription = label,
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
                    if (done && !mosqueName.isNullOrBlank()) {
                        GameArt(
                            resId = R.drawable.game_star,
                            modifier = Modifier.size(17.dp),
                            contentDescription = "Di masjid",
                        )
                        Spacer(Modifier.width(4.dp))
                    }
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
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 19.sp,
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
                        done && integrityLevel == IntegrityLevel.CLOCK_SUSPECT ->
                            "Tercatat • jam meragukan"
                        done && integrityLevel == IntegrityLevel.QADHA ->
                            "Tercatat (qadha)" + if (xp > 0) " • +$xp XP" else ""
                        done && !mosqueName.isNullOrBlank() &&
                            integrityLevel == IntegrityLevel.VERIFIED_MOSQUE ->
                            "di $mosqueName • +$xp XP • Terverifikasi"
                        done && integrityLevel == IntegrityLevel.WITNESSED ->
                            (if (!mosqueName.isNullOrBlank()) "di $mosqueName • " else "") +
                                "Disaksikan jamaah" + if (xp > 0) " • +$xp XP" else ""
                        done && !mosqueName.isNullOrBlank() -> "di $mosqueName • +$xp XP"
                        done && xp > 0 -> "Tercatat sendiri • +$xp XP"
                        done -> "Tercatat"
                        available -> "Ketuk setelah shalat • +${ProgressStore.XP_MANUAL} XP"
                        else -> "Belum masuk waktu"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        done && integrityLevel == IntegrityLevel.CLOCK_SUSPECT ->
                            Color(0xFFB97A00)
                        done && (integrityLevel == IntegrityLevel.WITNESSED ||
                            !mosqueName.isNullOrBlank()) ->
                            MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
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
                size = 42.dp,
            )
        }
    }
}

@Composable
private fun FlyGain(seed: Int, amount: Int) {
    if (seed == 0 || amount <= 0) return
    var go by remember { mutableStateOf(false) }
    LaunchedEffect(seed) {
        go = false
        go = true
    }
    val t by animateFloatAsState(
        targetValue = if (go) 1f else 0f,
        animationSpec = tween(750),
        label = "flyGain",
    )
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Row(
            Modifier.graphicsLayer {
                translationY = -150.dp.toPx() * t
                alpha = 1f - t
                scaleX = 1f + 0.25f * t
                scaleY = 1f + 0.25f * t
            },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameArt(
                resId = R.drawable.game_gem,
                modifier = Modifier.size(26.dp),
                contentDescription = "Permata",
            )
            Spacer(Modifier.width(4.dp))
            Text(
                "+$amount",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = BeeInk,
            )
        }
    }
}

private fun coachLine(seed: Int): String = listOf(
    "Tidak apa-apa — mulai lagi dari yang ini.",
    "Satu langkah kecil tetap berarti.",
    "Pelan-pelan, yang penting berlanjut.",
    "Yang terlewat biarlah; lanjutkan yang berikutnya.",
)[seed.mod(4)]

@Composable
internal fun DailyQuestCard(
    todayXp: Int,
    fardhuCount: Int,
    questAmalanTitle: String?,
    questAmalanDone: Boolean,
    chestClaimed: Boolean,
    isFriday: Boolean,
    onClaimChest: () -> Unit,
) {
    val xpDone = todayXp >= ProgressRules.QUEST_XP_TARGET
    val fardhuDone = fardhuCount >= ProgressRules.QUEST_FARDHU_TARGET
    ChunkyCard(contentPadding = PaddingValues(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = R.drawable.game_target,
                container = MaterialTheme.colorScheme.surfaceVariant,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                size = 44.dp,
                contentDescription = "Langkah harian",
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Langkah harian",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Selesaikan ketiganya untuk membuka peti permata.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (isFriday) {
                Tag(
                    "JUMAT ×2",
                    container = BeeSoft,
                    contentColor = BeeInk,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        QuestRow(
            title = "Kumpulkan ${ProgressRules.QUEST_XP_TARGET} XP hari ini",
            progress = todayXp.toFloat() / ProgressRules.QUEST_XP_TARGET,
            done = xpDone,
            accent = LeafGreen,
        )
        QuestRow(
            title = "Catat kelima shalat fardhu",
            progress = fardhuCount.toFloat() / ProgressRules.QUEST_FARDHU_TARGET,
            done = fardhuDone,
            accent = MacawBlue,
        )
        if (questAmalanTitle != null) {
            QuestRow(
                title = "Amalan: $questAmalanTitle",
                progress = if (questAmalanDone) 1f else 0f,
                done = questAmalanDone,
                accent = BeetlePurple,
            )
        }
        Spacer(Modifier.height(4.dp))
        ChestCard(
            questsComplete = ProgressRules.questsComplete(todayXp, fardhuCount, questAmalanDone),
            claimed = chestClaimed,
            onClaim = onClaimChest,
        )
    }
}

@Composable
private fun QuestRow(
    title: String,
    progress: Float,
    done: Boolean,
    accent: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        GameBadge(
            resId = if (done) R.drawable.game_medal else R.drawable.game_target,
            container = accent.copy(alpha = 0.14f),
            borderColor = accent.copy(alpha = 0.35f),
            size = 36.dp,
            contentDescription = title,
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    Modifier.fillMaxWidth(progress.coerceIn(0.03f, 1f)).height(6.dp)
                        .clip(CircleShape).background(accent)
                )
            }
        }
        if (done) {
            Spacer(Modifier.width(6.dp))
            GameArt(
                resId = R.drawable.game_star,
                modifier = Modifier.size(20.dp),
                contentDescription = "Selesai",
            )
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
internal fun StreakCalendar(
    month: YearMonth,
    today: LocalDate,
    isActive: (LocalDate) -> Boolean,
    isFrozen: (LocalDate) -> Boolean,
) {
    val cells = ProgressRules.monthCells(month.year, month.monthValue)
    Column {
        Text(
            month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("id", "ID"))),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(6.dp))
        Row {
            listOf("S", "S", "R", "K", "J", "S", "M").forEach { label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        cells.chunked(7).forEach { week ->
            Row {
                week.forEach { cell ->
                    Box(
                        Modifier.weight(1f).aspectRatio(1f).padding(1.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (cell != null) {
                            val frozen = isFrozen(cell)
                            val active = isActive(cell)
                            @Suppress("UNUSED_EXPRESSION")
                            Box(
                                Modifier.fillMaxSize()
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            frozen -> MacawBlue.copy(alpha = 0.25f)
                                            active -> MaterialTheme.colorScheme.primary
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (cell == today) {
                                            Modifier.border(1.5.dp, Gold, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${cell.dayOfMonth}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        active && !frozen -> MaterialTheme.colorScheme.onPrimary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeagueRow(weeklyXp: Int) {
    val league = ProgressRules.leagueFor(weeklyXp)
    val accent = when (league.name) {
        "Perunggu" -> Color(0xFFCD7900)
        "Perak" -> Color(0xFFAFAFAF)
        "Emas" -> BeeGold
        "Platinum" -> PeacockTeal
        "Berlian" -> MacawBlue
        else -> BeetlePurple
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        GameBadge(
            resId = R.drawable.game_medal,
            container = accent.copy(alpha = 0.16f),
            borderColor = accent.copy(alpha = 0.45f),
            size = 36.dp,
            contentDescription = "Liga ${league.name}",
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Liga ${league.name}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                if (league.nextName != null) {
                    "${league.weeklyXp} XP minggu ini • ${league.xpToNext} lagi ke ${league.nextName}"
                } else {
                    "${league.weeklyXp} XP minggu ini — liga tertinggi!"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun DalilHariIniCard(
    dalil: Dalil,
    onOpenDalil: () -> Unit,
) {
    val content = MaterialTheme.colorScheme.onSurface
    ChunkyCard(
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.outlineVariant,
        onClick = onOpenDalil,
        contentPadding = PaddingValues(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = R.drawable.game_quran,
                container = MaterialTheme.colorScheme.surfaceVariant,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                size = 44.dp,
                contentDescription = "Dalil hari ini",
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "DALIL HARI INI",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    dalil.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = content,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    dalil.translation,
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    dalil.source,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = content.copy(alpha = 0.65f),
                )
            }
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun MonthlyGoalRow(monthlyAmalan: Int) {
    val target = ProgressRules.MONTHLY_AMALAN_TARGET
    val fraction = (monthlyAmalan.toFloat() / target).coerceIn(0f, 1f)
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameArt(
                resId = R.drawable.game_calendar,
                modifier = Modifier.size(18.dp),
                contentDescription = "Tantangan bulanan",
            )
            Spacer(Modifier.width(6.dp))
            Text(
                if (monthlyAmalan >= target) {
                    "Tantangan bulan ini tercapai: $monthlyAmalan amalan!"
                } else {
                    "Amalan bulan ini: $monthlyAmalan • target $target"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier.fillMaxWidth(fraction.coerceAtLeast(0.03f)).height(6.dp)
                    .clip(CircleShape).background(LeafGreen)
            )
        }
    }
}

@Composable
private fun AchievementsRow(achievements: List<Achievement>) {
    Column {
        Text(
            "Lencana pencapaian",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            achievements.forEach { achievement ->
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.graphicsLayer(alpha = if (achievement.unlocked) 1f else 0.35f)) {
                        GameBadge(
                            resId = when (achievement.id) {
                                "first" -> R.drawable.game_medal
                                "weekfull" -> R.drawable.game_star
                                "streak7" -> R.drawable.game_fire
                                "streak30" -> R.drawable.game_trophy
                                "amalan25" -> R.drawable.game_sparkles
                                else -> R.drawable.game_gem
                            },
                            container = if (achievement.unlocked) BeeSoft else MaterialTheme.colorScheme.surfaceVariant,
                            borderColor = if (achievement.unlocked) BeeGold.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                            size = 40.dp,
                            contentDescription = achievement.name,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        achievement.name,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        color = if (achievement.unlocked) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun ChestCard(
    questsComplete: Boolean,
    claimed: Boolean,
    onClaim: () -> Unit,
) {
    val ready = ProgressRules.canClaimChest(questsComplete, claimed)
    ChunkyCard(
        containerColor = when {
            claimed -> MaterialTheme.colorScheme.primaryContainer
            ready -> BeeSoft
            else -> MaterialTheme.colorScheme.surface
        },
        borderColor = when {
            claimed -> MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
            ready -> Gold.copy(alpha = 0.65f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        shadowColor = if (ready) Gold.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant,
        contentPadding = PaddingValues(16.dp),
        onClick = if (ready) onClaim else null,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = when {
                    claimed -> R.drawable.game_medal
                    ready -> R.drawable.game_trophy
                    else -> R.drawable.game_lock
                },
                container = BeeGold.copy(alpha = if (ready) 0.28f else 0.12f),
                borderColor = BeeGold.copy(alpha = 0.40f),
                size = 46.dp,
                contentDescription = "Peti harian",
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Peti permata harian",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    when {
                        claimed -> "Sudah dibuka hari ini. +${ProgressStore.CHEST_GEMS} permata."
                        ready -> "Siap dibuka! Ketuk untuk +${ProgressStore.CHEST_GEMS} permata."
                        else -> "Selesaikan ketiga misi harian untuk membuka peti."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (ready) {
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = BeeInk,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

// -------------------------------------------------- perilaku v1.5.0 (#2–#6)

@Composable
internal fun ComebackCard(onStart: () -> Unit, onDismiss: () -> Unit) {
    ChunkyCard(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
        shadowColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = R.drawable.game_dua,
                container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f),
                size = 44.dp,
                contentDescription = "Mulai lagi",
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Pintu taubat selalu terbuka",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Mulai dari satu shalat. Yang kecil, dijaga terus-menerus, lebih dicintai Allah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
                Text(
                    "HR. Bukhari no. 6464 (makna)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.65f),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SoftPill(text = "Mulai dari satu shalat", onClick = onStart)
            SoftPill(
                text = "Nanti",
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onDismiss,
            )
        }
    }
}

@Composable
internal fun WeeklyFocusCard(
    focusItem: Amalan?,
    candidates: List<Amalan>,
    isDone: (String) -> Boolean,
    onPick: (Amalan) -> Unit,
    onStartSession: (Amalan) -> Unit,
    onToggle: (Amalan) -> Unit,
) {
    ChunkyCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = R.drawable.game_target,
                container = MaterialTheme.colorScheme.primaryContainer,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                size = 44.dp,
                contentDescription = "Fokus pekan ini",
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "FOKUS PEKAN INI",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    focusItem?.title ?: "Satu amalan, dijaga sepekan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (focusItem == null) {
            Text(
                "Pilih satu saja — yang paling ingin dijaga minggu ini. Amalan lain tetap ada di bawah, tidak wajib semua.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                candidates.chunked(2).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { candidate ->
                            Box(Modifier.weight(1f)) {
                                SoftPill(
                                    text = candidate.title,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { onPick(candidate) },
                                )
                            }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            Text(
                focusItem.twoMinute.ifBlank { focusItem.subtitle },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                focusItem.promise,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                focusItem.promiseSource,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(10.dp))
            if (isDone(focusItem.id)) {
                Text(
                    "Alhamdulillah, fokus ini tercatat hari ini. Semoga berlanjut besok.",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else if (SessionRules.isSessionAmalan(focusItem.id)) {
                ChunkyButton(
                    text = "Mulai sesi 1 menit: ${focusItem.title}",
                    onClick = { onStartSession(focusItem) },
                )
            } else {
                ChunkyButton(
                    text = "Catat hari ini: ${focusItem.title}",
                    onClick = { onToggle(focusItem) },
                )
            }
        }
    }
}

@Composable
internal fun ContextualDalilCard(
    item: ContextualDalil,
    dalil: Dalil?,
    onAction: () -> Unit,
) {
    // RunningView template: kartu putih radius 8dp dengan gambar besar
    // di kiri dan teks motivasi di kanannya. Di sini gambarnya ikon
    // Al-Qur'an; teks dalil sengaja tetap terbaca (bukan 10sp).
    val content = MaterialTheme.colorScheme.onSurface
    ChunkyCard(
        onClick = onAction,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = R.drawable.game_quran,
                container = MaterialTheme.colorScheme.primaryContainer,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                size = 64.dp,
                contentDescription = "Dalil untuk waktu ini",
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "UNTUK WAKTU INI",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = content.copy(alpha = 0.72f),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    item.heading,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = content,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (dalil != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        dalil.translation,
                        style = MaterialTheme.typography.bodySmall,
                        color = content.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        dalil.source,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = content.copy(alpha = 0.65f),
                    )
                }
            }
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        SoftPill(text = item.actionLabel, onClick = onAction)
    }
}

@Composable
internal fun NightIntentCard(
    existing: NightIntention?,
    tomorrowFajrLabel: String,
    departSuggestions: List<String>,
    onSave: (place: String, depart: String, companion: String) -> Unit,
    onClear: () -> Unit,
) {
    var editing by remember(existing) { mutableStateOf(existing == null) }
    var place by remember(existing) { mutableStateOf(existing?.place ?: "") }
    var depart by remember(existing) { mutableStateOf(existing?.departTime ?: "") }
    var companion by remember(existing) { mutableStateOf(existing?.companion ?: "") }

    ChunkyCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = R.drawable.game_night,
                container = MaterialTheme.colorScheme.primaryContainer,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                size = 44.dp,
                contentDescription = "Rencana malam",
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "RENCANA MALAM",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "Niat Subuh besok, malam ini",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Jika adzan Subuh, maka saya… — tulis rencana konkretnya. " +
                "Subuh besok pukul $tomorrowFajrLabel; alarm pagi akan membawanya.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        if (existing != null && !editing) {
            Text(
                NiatRules.summary(existing),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SoftPill(text = "Ubah rencana", onClick = { editing = true })
                SoftPill(
                    text = "Hapus",
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = onClear,
                )
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SoftPill(text = "Rumah", onClick = { place = "Rumah" })
                SoftPill(text = "Masjid", onClick = { if (!place.startsWith("Masjid")) place = "Masjid " })
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = place,
                onValueChange = { place = it },
                label = { Text("Di mana? mis. Masjid Al-Ikhlas") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                departSuggestions.forEach { suggestion ->
                    SoftPill(text = suggestion, onClick = { depart = suggestion })
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = depart,
                onValueChange = { depart = it },
                label = { Text("Berangkat pukul (mis. 04.35)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = companion,
                onValueChange = { companion = it },
                label = { Text("Bersama siapa? (mis. keluarga)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            ChunkyButton(
                text = "Simpan rencana malam",
                enabled = place.isNotBlank() || depart.isNotBlank() || companion.isNotBlank(),
                onClick = {
                    onSave(place, depart, companion)
                    editing = false
                },
            )
        }
    }
}

@Composable
internal fun MuhasabahCard(
    filledEasy: String,
    filledHindrance: String,
    onSave: (easy: String, hindrance: String) -> Unit,
) {
    var selectedEasy by remember { mutableStateOf<String?>(null) }
    var selectedHindrance by remember { mutableStateOf("Tidak ada") }

    ChunkyCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = R.drawable.game_star,
                container = MaterialTheme.colorScheme.tertiaryContainer,
                borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.30f),
                size = 44.dp,
                contentDescription = "Muhasabah",
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "MUHASABAH MALAM",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "Satu pertanyaan sebelum tidur",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (filledEasy.isNotBlank()) {
            Text(
                buildString {
                    append("Hari ini yang terasa mudah: $filledEasy.")
                    if (filledHindrance.isNotBlank() && filledHindrance != "Tidak ada") {
                        append(" Hambatannya: ${filledHindrance.lowercase()}.")
                    }
                    append(" Dievaluasi tanpa menghukum diri — besok pilih satu penyesuaian kecil.")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@ChunkyCard
        }
        Text(
            "Amal apa yang terasa mudah hari ini?",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MuhasabahRules.easyOptions.chunked(3).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { option ->
                        val selected = selectedEasy == option
                        Box(Modifier.weight(1f)) {
                            SoftPill(
                                text = option,
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                contentColor = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                onClick = { selectedEasy = option },
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Apa yang menghalangi sisanya? (opsional)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MuhasabahRules.hindranceOptions.chunked(2).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { option ->
                        val selected = selectedHindrance == option
                        Box(Modifier.weight(1f)) {
                            SoftPill(
                                text = option,
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                contentColor = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                onClick = { selectedHindrance = option },
                            )
                        }
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        ChunkyButton(
            text = "Simpan muhasabah",
            enabled = selectedEasy != null,
            onClick = { selectedEasy?.let { onSave(it, selectedHindrance) } },
        )
    }
}

@Composable
internal fun CircleCard(
    members: List<String>,
    isReminded: (String) -> Boolean,
    summaryText: String,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onToggleReminded: (String) -> Unit,
    onShare: (String) -> Unit,
    reminderTextFor: (String) -> String,
) {
    var newName by remember { mutableStateOf("") }
    ChunkyCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = R.drawable.game_charity,
                container = MaterialTheme.colorScheme.tertiaryContainer,
                borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.30f),
                size = 44.dp,
                contentDescription = "Lingkaran keluarga",
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "LINGKARAN SAYA",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "Saling mengingatkan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Tulis nama pasangan, anak, atau sahabat yang ingin Anda ajak. " +
                "Nama tersimpan hanya di perangkat ini — tanpa akun dan tanpa peringkat.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        if (members.isEmpty()) {
            Text(
                "Belum ada anggota. Tambahkan nama pertama di bawah.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                members.forEach { name ->
                    val remindedToday = isReminded(name)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (remindedToday) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.5.dp,
                            if (remindedToday) {
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        if (remindedToday) {
                                            "Sudah diingatkan hari ini"
                                        } else {
                                            "Belum diingatkan hari ini"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (remindedToday) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                                SoftPill(
                                    text = if (remindedToday) "Sudah" else "Ingatkan",
                                    containerColor = if (remindedToday) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    contentColor = if (remindedToday) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    onClick = { onToggleReminded(name) },
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SoftPill(
                                    text = "Kirim pesan ajakan",
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    onClick = { onShare(reminderTextFor(name)) },
                                )
                                TextButton(onClick = { onRemove(name) }) {
                                    Text("Hapus")
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text("Nama anggota") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            SoftPill(
                text = "Tambah",
                onClick = {
                    if (CircleRules.isValidNewMember(newName, members)) {
                        onAdd(newName)
                        newName = ""
                    }
                },
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            summaryText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        SoftPill(
            text = "Bagikan ringkasan pekan ini",
            onClick = { onShare(summaryText) },
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Ringkasan hanya tentang diri Anda. Saling mengingatkan adalah nasihat, bukan nilai untuk orang lain.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PostPrayerDialog(
    kind: PrayerKind,
    items: List<Amalan>,
    isFriday: Boolean,
    onDismiss: () -> Unit,
    onStartSession: (Amalan) -> Unit,
    onRecord: (Amalan) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        icon = {
            GameBadge(
                resId = R.drawable.game_dua,
                container = MaterialTheme.colorScheme.secondaryContainer,
                borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                size = 54.dp,
                contentDescription = "Amalan lanjutan",
            )
        },
        title = {
            Text(
                "Alhamdulillah, ${labelFor(kind, isFriday)} tercatat",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Lanjutkan dengan amalan penutupnya — kecil, tapi dijaga terus-menerus:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                items.forEach { item ->
                    if (SessionRules.isSessionAmalan(item.id)) {
                        ChunkyButton(
                            text = "Mulai 1 menit: ${item.title}",
                            onClick = { onStartSession(item) },
                        )
                    } else {
                        ChunkyButton(
                            text = "Catat: ${item.title}",
                            onClick = { onRecord(item) },
                        )
                    }
                    if (item.twoMinute.isNotBlank()) {
                        Text(
                            item.twoMinute,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Nanti saja") }
        },
    )
}

@Composable
private fun NiatCheckDialog(
    summary: String,
    onAnswer: (Boolean) -> Unit,
) {
    AlertDialog(
        onDismissRequest = { onAnswer(false) },
        shape = RoundedCornerShape(28.dp),
        icon = {
            GameBadge(
                resId = R.drawable.game_sunrise,
                container = MaterialTheme.colorScheme.primaryContainer,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                size = 54.dp,
                contentDescription = "Rencana Subuh",
            )
        },
        title = { Text("Sesuai rencana?", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    summary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "Alhamdulillah Subuh tercatat. Apakah pagi ini sesuai rencana itu? " +
                        "Tanpa menghukum — ini hanya bahan muhasabah.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onAnswer(true) }) { Text("Ya, sesuai rencana") }
        },
        dismissButton = {
            TextButton(onClick = { onAnswer(false) }) { Text("Belum kali ini") }
        },
    )
}

@Composable
private fun AmalanCard(
    items: List<Amalan>,
    now: Long,
    dayStart: Long,
    times: PrayerTimes,
    tz: TimeZone,
    isDone: (String) -> Boolean,
    xpFor: (String) -> Int,
    onToggle: (Amalan) -> Unit,
    focusId: String = "",
    onStartSession: (Amalan) -> Unit = {},
) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    val doneCount = items.count { isDone(it.id) }
    val fraction = if (items.isEmpty()) 0f else doneCount / items.size.toFloat()
    val ordered = items.sortedWith(
        compareBy<Amalan>(
            // Fokus pekan ini (bila belum tercatat) selalu paling atas (#4).
            { item ->
                when {
                    isDone(item.id) -> 2
                    item.id == focusId -> 0
                    else -> 1
                }
            },
            { AmalanInfo.startMillis(it, times, dayStart) > now },
            {
                val at = AmalanInfo.startMillis(it, times, dayStart)
                if (at <= now) -at else at
            },
        )
    )
    val shown = if (showAll) ordered else ordered.take(4)
    val focus = ordered.firstOrNull { it.id == focusId && !isDone(it.id) }
        ?: ordered.firstOrNull {
            !isDone(it.id) && AmalanInfo.startMillis(it, times, dayStart) <= now
        } ?: ordered.firstOrNull { !isDone(it.id) } ?: ordered.firstOrNull()

    ChunkyCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameBadge(
                resId = R.drawable.game_sparkles,
                container = MaterialTheme.colorScheme.secondaryContainer,
                borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f),
                size = 48.dp,
                contentDescription = "Amalan pendamping",
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Amalan pendamping",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "$doneCount dari ${items.size} amalan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ProgressRing(
                progress = fraction,
                size = 54.dp,
                strokeWidth = 4.dp,
                progressColor = MaterialTheme.colorScheme.secondary,
            ) {
                Text(
                    "$doneCount/${items.size}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        if (focus != null) {
            Spacer(Modifier.height(10.dp))
            PromisePanel(item = focus)
        }
        Spacer(Modifier.height(10.dp))
        if (shown.isEmpty()) {
            Text(
                "Belum ada amalan yang dapat dicatat hari ini.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shown.forEach { item ->
                    AmalanRow(
                        item = item,
                        now = now,
                        dayStart = dayStart,
                        times = times,
                        tz = tz,
                        done = isDone(item.id),
                        xp = xpFor(item.id),
                        // Ketuk baris: sesi 1 menit bila amalan itu punya sesi (#3);
                        // lingkaran centang selalu mencentang manual seperti semula.
                        onClick = {
                            if (!isDone(item.id) && SessionRules.isSessionAmalan(item.id)) {
                                onStartSession(item)
                            } else {
                                onToggle(item)
                            }
                        },
                        onCheckClick = { onToggle(item) },
                        isFocus = item.id == focusId,
                    )
                }
            }
        }
        if (items.size > 4) {
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                SoftPill(
                    text = if (showAll) "Ringkas" else "Lihat semua",
                    icon = if (showAll) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    onClick = { showAll = !showAll },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "XP & permata = progres aplikasi, bukan pahala.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "Amal diterima jika ikhlas & sesuai tuntunan.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PromisePanel(item: Amalan) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.24f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GameArt(
                    resId = R.drawable.game_dua,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Janji Allah & Rasul-Nya",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    item.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(5.dp))
            Text(
                item.promise,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                item.promiseSource,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.72f),
            )
        }
    }
}

@Composable
private fun AmalanRow(
    item: Amalan,
    now: Long,
    dayStart: Long,
    times: PrayerTimes,
    tz: TimeZone,
    done: Boolean,
    xp: Int,
    onClick: () -> Unit,
    onCheckClick: () -> Unit = onClick,
    isFocus: Boolean = false,
) {
    val startAt = AmalanInfo.startMillis(item, times, dayStart)
    val available = now >= startAt
    val accent = amalanAccent(item.period)
    val container by animateColorAsState(
        targetValue = when {
            done -> accent.copy(alpha = 0.14f)
            available -> MaterialTheme.colorScheme.surface
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        animationSpec = tween(220),
        label = "amalanRowColor",
    )
    // Baris template: borderless dengan bayangan lembut dan bilah aksen
    // vertikal; lingkaran ikon sudah berwarna aksen periode amalan.
    Surface(
        onClick = onClick,
        enabled = available || done,
        shape = RoundedCornerShape(18.dp),
        color = container,
        shadowElevation = if (done || available) 3.dp else 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().animateContentSize(),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (done || available) accent
                        else accent.copy(alpha = 0.35f)
                    )
            )
            Spacer(Modifier.width(10.dp))
            GameBadge(
                resId = amalanArt(item),
                container = accent.copy(alpha = if (done) 0.22f else 0.16f),
                borderColor = accent.copy(alpha = 0.10f),
                size = 42.dp,
                contentDescription = item.title,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(1.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!available && !done) {
                        GameArt(
                            resId = R.drawable.game_lock,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                    }
                    Text(
                        when {
                            done -> "Tercatat"
                            available -> item.timing
                            else -> "Mulai ${Formatters.time(startAt, tz)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            done -> MaterialTheme.colorScheme.primary
                            available -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isFocus && !done) {
                    Text(
                        item.twoMinute.ifBlank { "Fokus pekan ini" },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else if (available && !done && SessionRules.isSessionAmalan(item.id)) {
                    Text(
                        "Ketuk untuk sesi 1 menit",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Text(
                "+${if (done && xp > 0) xp else item.xp} XP",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (available || done) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(8.dp))
            CheckCircle(
                checked = done,
                enabled = available || done,
                onClick = onCheckClick,
                size = 40.dp,
            )
        }
    }
}

@Composable
private fun levelAccent(level: Int): Color = when ((level - 1).mod(7)) {
    0 -> LeafGreen
    1 -> MacawBlue
    2 -> BeetlePurple
    3 -> PeacockTeal
    4 -> FoxOrange
    5 -> CardinalRed
    else -> BeeGold
}

private fun amalanAccent(period: AmalanPeriod): Color = when (period) {
    AmalanPeriod.PAGI -> BeeGold
    AmalanPeriod.SIANG -> FoxOrange
    AmalanPeriod.SORE -> CardinalRed
    AmalanPeriod.MALAM -> BeetlePurple
    AmalanPeriod.KAPAN_SAJA -> PeacockTeal
}

private fun amalanArt(item: Amalan): Int = when (item.id) {
    "rawatib" -> R.drawable.game_mosque
    "dhuha" -> R.drawable.game_sunrise
    "tahajjud" -> R.drawable.game_night
    "witir" -> R.drawable.game_night
    "tarawih" -> R.drawable.game_sparkles
    "tilawah" -> R.drawable.game_quran
    "dzikir_pagi" -> R.drawable.game_sun
    "dzikir_petang" -> R.drawable.game_sunset
    "istighfar" -> R.drawable.game_dzikir
    "shalawat" -> R.drawable.game_star
    "sedekah" -> R.drawable.game_charity
    "puasa_sunnah" -> R.drawable.game_calendar
    else -> R.drawable.game_star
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
            art = R.drawable.game_mosque,
            container = MaterialTheme.colorScheme.surface,
            content = MaterialTheme.colorScheme.onSurface,
            onClick = onOpenSunnah,
        )
        QuickTile(
            modifier = Modifier.weight(1f),
            label = "Kiblat",
            caption = "Arah Ka'bah",
            art = R.drawable.game_target,
            container = MaterialTheme.colorScheme.surface,
            content = MaterialTheme.colorScheme.onSurface,
            onClick = onOpenKiblat,
        )
        QuickTile(
            modifier = Modifier.weight(1f),
            label = "Dalil",
            caption = "Qur'an & hadits",
            art = R.drawable.game_quran,
            container = MaterialTheme.colorScheme.surface,
            content = MaterialTheme.colorScheme.onSurface,
            onClick = onOpenDalil,
        )
    }
}

@Composable
private fun QuickTile(
    modifier: Modifier,
    label: String,
    caption: String,
    art: Int,
    container: Color,
    content: Color,
    onClick: () -> Unit,
) {
    ChunkyCard(
        modifier = modifier,
        containerColor = container,
        borderColor = MaterialTheme.colorScheme.outlineVariant,
        contentPadding = PaddingValues(14.dp),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick,
    ) {
        GameBadge(
            resId = art,
            container = MaterialTheme.colorScheme.surfaceVariant,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            size = 38.dp,
        )
        Spacer(Modifier.height(9.dp))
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
private fun PrayerTimesStrip(
    times: List<Pair<PrayerKind, Long>>,
    nextWajib: Reminder?,
    now: Long,
    tz: TimeZone,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
) {
    // TitleView + MealsListView template Fitness App: judul seksi dengan
    // aksi panah di kanan, lalu baris kartu horizontal bergaya MealsView
    // (lebar 130dp, gradien miring, radius sudut kanan-atas 54dp, gambar
    // menonjol di atas kartu). Isinya waktu shalat wajib hari ini.
    Column {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Jadwal hari ini",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                letterSpacing = 0.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Row(
                Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onToggleExpand)
                    .padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (expanded) "Tutup" else "Semua",
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = if (expanded) "Tutup semua jadwal" else "Lihat semua jadwal",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = PaddingValues(end = 12.dp),
        ) {
            items(times) { (kind, at) ->
                PrayerMealCard(
                    kind = kind,
                    at = at,
                    isNext = nextWajib?.triggerMillis == at,
                    isPast = at <= now,
                    now = now,
                    tz = tz,
                )
            }
        }
    }
}

private fun prayerGradient(kind: PrayerKind): Pair<Color, Color> = when (kind) {
    PrayerKind.FAJR -> Color(0xFFFA7D82) to Color(0xFFFFB295)
    PrayerKind.DHUHR -> Color(0xFF738AE6) to Color(0xFF5C5EDD)
    PrayerKind.ASR -> Color(0xFFFE95B6) to Color(0xFFFF5287)
    PrayerKind.MAGHRIB -> Color(0xFF6F72CA) to Color(0xFF1E1466)
    PrayerKind.ISHA -> Color(0xFF2633C5) to Color(0xFF6A88E5)
    else -> Color(0xFF738AE6) to Color(0xFF5C5EDD)
}

@Composable
private fun PrayerMealCard(
    kind: PrayerKind,
    at: Long,
    isNext: Boolean,
    isPast: Boolean,
    now: Long,
    tz: TimeZone,
) {
    val (startColor, endColor) = prayerGradient(kind)
    val shape = RoundedCornerShape(
        topStart = 8.dp,
        bottomStart = 8.dp,
        bottomEnd = 8.dp,
        topEnd = 54.dp,
    )
    Box(Modifier.width(130.dp).height(216.dp)) {
        Box(
            Modifier
                .padding(top = 32.dp, start = 8.dp, end = 8.dp, bottom = 16.dp)
                .fillMaxSize()
                .shadow(8.dp, shape, clip = false, spotColor = endColor.copy(alpha = 0.6f))
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(startColor, endColor),
                        start = androidx.compose.ui.geometry.Offset.Zero,
                        end = androidx.compose.ui.geometry.Offset.Infinite,
                    )
                )
                .padding(start = 16.dp, end = 16.dp, top = 54.dp, bottom = 8.dp),
        ) {
            Column(Modifier.fillMaxSize()) {
                Text(
                    kind.label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 0.2.sp,
                    color = Color.White,
                    maxLines = 1,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (isPast) "Sudah masuk,\ntelah lewat" else if (isNext) "Shalat,\nberikutnya" else "Hari ini,\ndalam ${compactCountdown(at, now)}",
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    letterSpacing = 0.2.sp,
                    color = Color.White,
                    lineHeight = 13.sp,
                )
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        Formatters.time(at, tz),
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp,
                        letterSpacing = 0.2.sp,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        if (isPast) Icons.Filled.Check else Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .padding(bottom = 3.dp)
                            .size(14.dp),
                    )
                }
            }
        }
        Box(
            Modifier
                .padding(top = 0.dp, start = 0.dp)
                .size(84.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
        )
        GameArt(
            resId = prayerArt(kind),
            modifier = Modifier.padding(start = 8.dp).size(80.dp),
        )
    }
}

@Composable
private fun ScheduleCard(
    reminders: List<Reminder>,
    nextSunnah: Reminder?,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onReminderClick: (Reminder) -> Unit,
    tz: TimeZone,
    imsakMillis: Long = 0L,
    syuruqMillis: Long = 0L,
    onOpenMonthly: () -> Unit = {},
) {
    val otherReminders = reminders.filter { it.kind != ReminderKind.WAJIB }
    ChunkyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(
                "Pengingat sunnah & persiapan",
                subtitle = "${otherReminders.count { it.kind == ReminderKind.SUNNAH }} pengingat sunnah hari ini",
                modifier = Modifier.weight(1f),
            )
            SoftPill(
                text = if (expanded) "Tutup" else "Semua",
                icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                onClick = onToggleExpand,
            )
        }
        if (imsakMillis > 0L && syuruqMillis > 0L) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Imsak ${Formatters.time(imsakMillis, tz)} • Syuruq ${Formatters.time(syuruqMillis, tz)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(
                onClick = onOpenMonthly,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text("Jadwal sebulan & bagikan ›", fontWeight = FontWeight.ExtraBold)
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
        shadowElevation = 2.dp,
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

/**
 * Kartu Jumat (v1.7, khusus hari Jumat): hitung mundur shalat Jumat dan
 * checklist promem — Al-Kahf, perbanyak shalawat, sedekah, dan datang awal.
 * Shalawat/sedekah memakai kunci amalan harian yang sama (termasuk XP-nya);
 * Al-Kahf dan datang awal hanya catatan centang tanpa XP.
 */
@Composable
private fun FridayCard(
    dhuhrMillis: Long,
    now: Long,
    tz: TimeZone,
    kahfDone: Boolean,
    awalDone: Boolean,
    shalawatDone: Boolean,
    sedekahDone: Boolean,
    onToggleKahf: () -> Unit,
    onToggleAwal: () -> Unit,
    onToggleShalawat: () -> Unit,
    onToggleSedekah: () -> Unit,
) {
    ChunkyCard(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
        shadowColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f),
    ) {
        SectionTitle(
            "Jumat Berkah",
            subtitle = if (now < dhuhrMillis) {
                "Shalat Jumat ${Formatters.time(dhuhrMillis, tz)} • dalam ${compactCountdown(dhuhrMillis, now)}"
            } else {
                "Shalat Jumat hari ini ${Formatters.time(dhuhrMillis, tz)}"
            },
        )
        Spacer(Modifier.height(10.dp))
        FridayCheckRow(
            title = "Baca Al-Kahf",
            subtitle = "Cahaya antara dua Jumat (HR. Baihaqi — dinilai hasan oleh sebagian ulama)",
            done = kahfDone,
            onClick = onToggleKahf,
        )
        FridayCheckRow(
            title = "Perbanyak shalawat",
            subtitle = "Hari Jumat adalah hari terbanyak bershalawat (HR. Abu Dawud 1047)",
            done = shalawatDone,
            onClick = onToggleShalawat,
        )
        FridayCheckRow(
            title = "Sedekah Jumat",
            subtitle = "Sedekah dilipatgandakan; hari terbaik untuk bersedekah (HR. Ibnu Hibban)",
            done = sedekahDone,
            onClick = onToggleSedekah,
        )
        FridayCheckRow(
            title = "Datang awal & mendengar khutbah",
            subtitle = "Siang hari Jumat ada saat mustajab berdoa — banyak ulama menunjuk akhir siang sebelum Maghrib (HR. Muslim 853)",
            done = awalDone,
            onClick = onToggleAwal,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Centang shalawat & sedekah di sini sama dengan amalan harian. Semoga Jumat membawa keberkahan.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FridayCheckRow(
    title: String,
    subtitle: String,
    done: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.5.dp,
            if (done) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (done) "Selesai" else "Belum",
                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Kartu Ramadhan (v1.6): tampil selama Ramadhan, sepekan sebelumnya
 * (hitung mundur), dan pada hari Idul Fitri. Memuat imsak/iftar hari ini,
 * hitung mundur berbuka, catatan 10 malam terakhir & Lailatul Qadr,
 * serta pelacak tadarus halaman (tanpa XP).
 */
@Composable
private fun RamadanCard(
    inRamadan: Boolean,
    isEidFitr: Boolean,
    daysToRamadan: Int?,
    hijriToday: id.attauhid.sholatku.data.HijriDate,
    imsakMillis: Long,
    maghribMillis: Long,
    now: Long,
    inLastTenNights: Boolean,
    isLaylatulNight: Boolean,
    todayPages: Int,
    ramadanTotalPages: Int,
    goalPages: Int,
    tz: TimeZone,
    onAddPages: (Int) -> Unit,
) {
    ChunkyCard(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f),
        shadowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
    ) {
        SectionTitle(
            when {
                isEidFitr -> "Idul Fitri"
                inRamadan -> "Ramadhan"
                else -> "Menyambut Ramadhan"
            },
            subtitle = hijriToday.toString(),
        )
        Spacer(Modifier.height(10.dp))
        when {
            isEidFitr -> {
                Text(
                    "Selamat Idul Fitri. Lanjutkan takbir, tunaikan zakat fitrah sebelum shalat Id, " +
                        "dan puasa 6 hari Syawal mulai besok (2–7 Syawal) bila mampu.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Awal Syawal mengikuti keputusan pemerintah melalui sidang isbat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            !inRamadan -> {
                Text(
                    "Ramadhan diperkirakan dimulai dalam ${daysToRamadan ?: "?"} hari " +
                        "(hitung tabular, ±1 hari — ikuti sidang isbat).",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Hari ini: Imsak ${Formatters.time(imsakMillis, tz)} • Maghrib ${Formatters.time(maghribMillis, tz)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            else -> {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("SAHUR / IMSAK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.time(imsakMillis, tz), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("BERBUKA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.time(maghribMillis, tz), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    when {
                        now < imsakMillis -> "Imsak dalam ${compactCountdown(imsakMillis, now)} — sahur sebelum itu."
                        now < maghribMillis -> "Berbuka dalam ${compactCountdown(maghribMillis, now)}. Semangat, tinggal sedikit lagi."
                        else -> "Sudah berbuka. Jangan lupakan shalat Maghrib dan tarawih setelah Isya."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (inLastTenNights) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            if (isLaylatulNight) {
                                "Malam ini malam ganjil dari 10 malam terakhir — perbanyak ibadah, bisa jadi Lailatul Qadr."
                            } else {
                                "10 malam terakhir Ramadhan — i'tikaf dan perbanyak ibadah, terutama malam ganjil."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Tadarus hari ini: $todayPages halaman (target harian $goalPages)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    val fraction = if (goalPages > 0) {
                        (todayPages.toFloat() / goalPages.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    Box(
                        Modifier.fillMaxWidth(fraction).height(10.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { onAddPages(1) }) { Text("+1 halaman") }
                    TextButton(onClick = { onAddPages(-1) }) { Text("−1") }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Total ${ProgressRules.juzFromPages(ramadanTotalPages)}/30 juz (±$ramadanTotalPages/604 hal.)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (hijriToday.day >= 20) {
                    Text(
                        "Menjelang akhir Ramadhan: tunaikan zakat fitrah sebelum shalat Idul Fitri.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Kartu qadha (v1.5): shalat hari ini yang sudah masuk waktu tetapi belum
 * dicatat dapat ditandai “Sudah” atau “Terlewat” oleh pengguna sendiri;
 * shalat terlewat dari hari-hari sebelumnya dicatat qadha-nya di sini.
 * Qadha tidak memberi XP/permata dan tidak pernah ditandai otomatis.
 */
@Composable
private fun QadhaCard(
    todayMissable: List<Pair<PrayerKind, Long>>,
    pending: List<Pair<String, PrayerKind>>,
    isFriday: Boolean,
    tz: TimeZone,
    onMarkDone: (PrayerKind, Long) -> Unit,
    onMarkMissed: (PrayerKind) -> Unit,
    onQadhaDone: (String, PrayerKind) -> Unit,
    onUndoMissed: (String, PrayerKind) -> Unit,
) {
    ChunkyCard {
        SectionTitle(
            "Qadha & yang terlewat",
            subtitle = "Hanya Anda yang menandai — aplikasi tidak menebak uzur siapa pun",
        )
        if (todayMissable.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Hari ini sudah masuk waktu, belum dicatat:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
            )
            todayMissable.forEach { (kind, at) ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            labelFor(kind, isFriday),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            Formatters.time(at, tz),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { onMarkDone(kind, at) }) { Text("Sudah") }
                    TextButton(onClick = { onMarkMissed(kind) }) { Text("Terlewat") }
                }
            }
        }
        if (pending.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(8.dp))
            Text(
                "Belum qadha (${pending.size}):",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(4.dp))
            val counts = pending.groupingBy { it.second }.eachCount()
            listOf(
                PrayerKind.FAJR, PrayerKind.DHUHR, PrayerKind.ASR,
                PrayerKind.MAGHRIB, PrayerKind.ISHA,
            ).forEach { kind ->
                val n = counts[kind] ?: 0
                if (n > 0) {
                    Text(
                        "${kind.label} • $n kali belum qadha",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            pending.take(6).forEach { (missedDay, kind) ->
                val friday = runCatching {
                    LocalDate.parse(missedDay).dayOfWeek == java.time.DayOfWeek.FRIDAY
                }.getOrDefault(false)
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            labelFor(kind, friday),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            missedDay,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { onQadhaDone(missedDay, kind) }) { Text("Sudah qadha") }
                    TextButton(onClick = { onUndoMissed(missedDay, kind) }) { Text("Urungkan") }
                }
            }
            if (pending.size > 6) {
                Text(
                    "dan ${pending.size - 6} lainnya…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        InfoNote("Qadha dicatat tanpa XP/permata agar jurnal tetap jujur. Sakit, perjalanan, dan haid adalah uzur — tidak perlu menandai apa pun bila sedang berhalangan.")
    }
}

@Composable
private fun AlarmReliabilityBanner(title: String, onOpen: () -> Unit) {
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
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    "Pengingat berisiko terlewat — periksa “Keandalan Alarm” di Pengaturan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Spacer(Modifier.width(8.dp))
            SoftPill(
                "Periksa",
                onClick = onOpen,
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                borderColor = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun NotificationPermissionBanner(onOpen: () -> Unit) {
    ChunkyCard(
        containerColor = MaterialTheme.colorScheme.errorContainer,
        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
        shadowColor = MaterialTheme.colorScheme.error.copy(alpha = 0.22f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(
                Icons.Filled.NotificationsOff,
                container = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                tint = MaterialTheme.colorScheme.error,
                size = 40.dp,
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Notifikasi nonaktif",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    "Pengingat waktu shalat tidak akan tampil. Aktifkan notifikasi untuk aplikasi ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Spacer(Modifier.width(8.dp))
            SoftPill(
                "Buka",
                onClick = onOpen,
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                borderColor = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun TasbihHomeCard() {
    val context = LocalContext.current
    ChunkyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(Icons.Filled.TouchApp, size = 40.dp)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Tasbih Digital",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "Penghitung dzikir dengan getar tiap ketukan — Subhanallah, Alhamdulillah, Allahu Akbar, dan lainnya. Hitungan tersimpan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = {
            context.startActivity(Intent(context, TasbihActivity::class.java))
        }) {
            Text("Buka tasbih", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ImamHomeCard() {
    val context = LocalContext.current
    ChunkyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(Icons.Filled.Mosque, size = 40.dp)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Layar Imam",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "Papan jadwal layar penuh untuk masjid/musala — shalat berikutnya besar, hitung mundur, layar tetap menyala.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = {
            context.startActivity(Intent(context, ImamActivity::class.java))
        }) {
            Text("Buka layar imam", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun KhusyukHomeCard(store: SettingsStore, now: Long, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val until = store.khusyukActiveUntil()
    val active = until > now
    ChunkyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(
                Icons.Filled.SelfImprovement,
                size = 40.dp,
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Mode Khusyuk",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    when {
                        active -> "Aktif hingga ${Formatters.time(until, store.timeZone)} — " +
                            "gangguan dibisukan, pengingat shalat wajib tetap berbunyi."
                        store.khusyukEnabled -> "Otomatis ${store.khusyukMinutesBefore} mnt sebelum s.d. " +
                            "${store.khusyukMinutesAfter} mnt sesudah shalat wajib."
                        else -> "Senyapkan gangguan di sekitar waktu shalat agar lebih khusyuk."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        when {
            active -> TextButton(onClick = { KhusyukManager.endSession(context) }) {
                Text("Akhiri sekarang", fontWeight = FontWeight.ExtraBold)
            }
            store.khusyukEnabled -> TextButton(onClick = { KhusyukManager.startManualSession(context) }) {
                Text("Mulai sekarang", fontWeight = FontWeight.ExtraBold)
            }
            else -> TextButton(onClick = onOpenSettings) {
                Text("Aktifkan di Pengaturan", fontWeight = FontWeight.ExtraBold)
            }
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
        shape = RoundedCornerShape(24.dp),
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

private fun notificationsEnabled(context: android.content.Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled()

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

/** Hari sipil (epochDay) dari instan di zona waktu — aman DST & API 26. */
private fun epochDayOf(millis: Long, tz: TimeZone): Long =
    Calendar.getInstance(tz).run {
        timeInMillis = millis
        LocalDate.of(get(Calendar.YEAR), get(Calendar.MONTH) + 1, get(Calendar.DAY_OF_MONTH)).toEpochDay()
    }

private fun compactCountdown(target: Long?, now: Long): String {
    if (target == null) return "--:--"
    val diff = ((target - now).coerceAtLeast(0) / 1000L).toInt()
    val h = diff / 3600
    val m = (diff % 3600) / 60
    val s = diff % 60
    return if (h > 0) String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}

private fun prayerArt(kind: PrayerKind): Int = when (kind) {
    PrayerKind.FAJR -> R.drawable.game_sunrise
    PrayerKind.DHUHR -> R.drawable.game_sun
    PrayerKind.ASR -> R.drawable.game_sun
    PrayerKind.MAGHRIB -> R.drawable.game_sunset
    PrayerKind.ISHA -> R.drawable.game_night
    else -> R.drawable.game_mosque
}

private fun prayerAccent(kind: PrayerKind): Color = when (kind) {
    PrayerKind.FAJR -> Lavender
    PrayerKind.DHUHR -> Color(0xFFB97A00)
    PrayerKind.ASR -> Coral
    PrayerKind.MAGHRIB -> Color(0xFFE86A33)
    PrayerKind.ISHA -> BerryBlue
    else -> BrandGreen
}


