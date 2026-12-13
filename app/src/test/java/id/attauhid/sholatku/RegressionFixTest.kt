package id.attauhid.sholatku

import android.Manifest
import android.content.Context
import id.attauhid.sholatku.data.PrayerCalculator
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ProgressRules
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.Reminder
import id.attauhid.sholatku.data.ReminderKind
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.location.MosqueCheck
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowApplication
import java.util.Calendar
import java.util.TimeZone

/** Regresi murni untuk perbaikan ledger permata, alarm, dan multiplier Jumat. */
class RegressionRulesTest {

    @Test
    fun gemsSpentDimuatSebagaiPembelanjaanBukanPendapatan() {
        val loaded = ProgressStore.loadState(
            mapOf<String, Any?>(
                "gems_spent_total" to 37,
                "gems_2026-12-13|FAJR" to 5,
                "gems_2026-12-13|daily" to 4,
            )
        )
        assertEquals(37, loaded.gemsSpent)
        assertEquals(
            mapOf("2026-12-13|FAJR" to 5, "2026-12-13|daily" to 4),
            loaded.gemsByKey,
        )
        assertFalse(loaded.gemsByKey.containsKey("spent_total"))
    }

    @Test
    fun multiplierJumatDanKlemPembelanjaan() {
        // 11 Desember 2026 adalah Jumat; 13 Desember 2026 adalah Minggu.
        assertEquals(2, ProgressRules.gemsMultiplierForDay("2026-12-11"))
        assertEquals(1, ProgressRules.gemsMultiplierForDay("2026-12-13"))
        assertEquals(1, ProgressRules.gemsMultiplierForDay("tanggal-rusak"))

        assertEquals(10, ProgressRules.clampedGemsSpent(15, 10))
        assertEquals(5, ProgressRules.clampedGemsSpent(5, 10))
        assertEquals(0, ProgressRules.clampedGemsSpent(-3, 10))
        assertEquals(0, ProgressRules.clampedGemsSpent(5, -1))
    }

    @Test
    fun requestCodeAlarmStabilMeskiJamBerubah() {
        val pagi = Reminder("wajib_fajr_2026-12-13", "Subuh", "", 1_000L, ReminderKind.WAJIB, "")
        val geser = Reminder("wajib_fajr_2026-12-13", "Subuh", "", 9_999_000L, ReminderKind.WAJIB, "")
        assertEquals(pagi.requestCode, geser.requestCode)
        assertEquals(
            Reminder.stableRequestCode("wajib_fajr_2026-12-13|1000"),
            pagi.legacyRequestCode,
        )
    }

    @Test
    fun preReminderSelaluMasukDaftarPembatalan() {
        assertTrue(ScheduleBuilder.includePreReminder(forceIncludeAll = true, preReminderMinutes = 0))
        assertTrue(ScheduleBuilder.includePreReminder(forceIncludeAll = false, preReminderMinutes = 10))
        assertFalse(ScheduleBuilder.includePreReminder(forceIncludeAll = false, preReminderMinutes = 0))
    }

    @Test
    fun hisabHariDstTetapPadaJamDindingYangWajar() {
        val tz = TimeZone.getTimeZone("America/New_York")
        val noon = Calendar.getInstance(tz).apply {
            set(2026, Calendar.MARCH, 8, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val times = PrayerCalculator.compute(
            dateMillis = noon,
            latitude = 40.7128,
            longitude = -74.0060,
            timeZone = tz,
            ikhtiyatMinutes = 0,
        )

        fun hourAt(epoch: Long): Int = Calendar.getInstance(tz)
            .apply { timeInMillis = epoch }
            .get(Calendar.HOUR_OF_DAY)

        assertTrue(hourAt(times.fajr) in 5..6)
        assertTrue(hourAt(times.sunrise) in 6..7)
        assertTrue(hourAt(times.dhuhr) in 12..13)
        assertTrue(hourAt(times.asr) in 15..17)
        assertTrue(hourAt(times.maghrib) in 18..19)
        assertTrue(times.fajr < times.sunrise && times.sunrise < times.dhuhr)
        assertTrue(times.dhuhr < times.asr && times.asr < times.maghrib && times.maghrib < times.isha)
    }
}

/** Regresi yang butuh Android (SharedPreferences & izin): dijalankan via Robolectric. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RegressionFixRobolectricTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("pengingat_sholat_progress", Context.MODE_PRIVATE)
            .edit().clear().commit()
        context.getSharedPreferences("pengingat_sholat", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun gemsSpentTidakKembaliSetelahMuatUlang() {
        context.getSharedPreferences("pengingat_sholat_progress", Context.MODE_PRIVATE)
            .edit()
            .putInt("gems_spent_total", 10)
            .putInt("gems_2026-12-13|FAJR", 25)
            .commit()

        val progress = ProgressStore(context)
        assertEquals(15, progress.totalGems())
    }

    @Test
    fun undoTidakMeninggalkanUtangSaldoTersembunyi() {
        val day = "2026-12-13" // Minggu
        val progress = ProgressStore(context)
        progress.markDone(day, PrayerKind.FAJR)
        progress.awardGems(day, "FAJR", 20)
        assertTrue(progress.spendGems(10))
        assertEquals(10, progress.totalGems())

        progress.undoDone(day, PrayerKind.FAJR)
        assertEquals(0, progress.totalGems())

        // Pendapatan berikutnya langsung terlihat (bukan menutup utang tersembunyi).
        progress.recordPrayer(day, PrayerKind.ASR, ProgressStore.XP_MANUAL)
        assertEquals(2, progress.totalGems())
    }

    @Test
    fun recordPrayerJumatDuaKaliDanHariBiasaSekali() {
        val friday = ProgressStore(context)
        for (kind in ProgressStore.WAJIB) {
            friday.recordPrayer("2026-12-11", kind, ProgressStore.XP_MANUAL)
        }
        assertEquals(70, friday.totalXp()) // 5x10 + bonus 20
        assertEquals(28, friday.totalGems()) // 5x(2x2) + bonus harian (4x2)

        context.getSharedPreferences("pengingat_sholat_progress", Context.MODE_PRIVATE)
            .edit().clear().commit()
        val sunday = ProgressStore(context)
        for (kind in ProgressStore.WAJIB) {
            sunday.recordPrayer("2026-12-13", kind, ProgressStore.XP_MANUAL)
        }
        assertEquals(70, sunday.totalXp())
        assertEquals(14, sunday.totalGems()) // 5x2 + bonus harian 4
    }

    @Test
    fun petiJumatDuaKaliLipatan() {
        val progress = ProgressStore(context)
        assertEquals(50, progress.claimChest(true, "2026-12-11"))
        assertEquals(50, progress.totalGems())
        assertEquals(0, progress.claimChest(true, "2026-12-11"))
    }

    @Test
    fun daftarPembatalanMemuatPreReminderWalauNonaktif() {
        val store = SettingsStore(context)
        store.setPreReminder(0)
        val tz = store.timeZone
        val day = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 13, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val possible = ScheduleBuilder.buildForDay(store, day, forceIncludeAll = true)
        assertTrue(possible.any { it.kind == ReminderKind.PRE_WAJIB })
        assertTrue(possible.any { it.id.startsWith("pre_fajr_") })

        val normal = ScheduleBuilder.buildForDay(store, day)
        assertFalse(normal.any { it.kind == ReminderKind.PRE_WAJIB })
    }

    @Test
    fun tambahHariMengikutiKalenderDst() {
        val tz = TimeZone.getTimeZone("America/New_York")
        fun at(year: Int, month: Int, dayOfMonth: Int): Long =
            Calendar.getInstance(tz).apply {
                set(year, month, dayOfMonth, 12, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

        val springBase = at(2026, Calendar.MARCH, 7)
        val spring1 = ScheduleBuilder.addDaysMillis(springBase, 1, tz)
        val spring2 = ScheduleBuilder.addDaysMillis(springBase, 2, tz)
        assertEquals("2026-03-08", ProgressStore.dayKey(spring1, tz))
        assertEquals("2026-03-09", ProgressStore.dayKey(spring2, tz))
        assertEquals(23L * 3_600_000L, spring1 - springBase)

        val fallBase = at(2026, Calendar.OCTOBER, 31)
        val fall1 = ScheduleBuilder.addDaysMillis(fallBase, 1, tz)
        assertEquals("2026-11-01", ProgressStore.dayKey(fall1, tz))
        assertEquals(25L * 3_600_000L, fall1 - fallBase)
    }

    @Test
    fun deteksiOtomatisMensyaratkanIzinSelalu() = runBlocking {
        val store = SettingsStore(context)
        store.updateMosqueCheckEnabled(true)
        ShadowApplication.getInstance().grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        ShadowApplication.getInstance().denyPermissions(Manifest.permission.ACCESS_BACKGROUND_LOCATION)

        val result = MosqueCheck.checkAtPrayer(
            context,
            PrayerKind.DHUHR,
            System.currentTimeMillis(),
        )
        assertTrue(result.message.contains("selalu"))
        assertFalse(result.atMosque)
    }
}
