package id.attauhid.sholatku.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class DayProgress(
    val dayKey: String,
    val label: String,
    val count: Int,
    val amalanCount: Int,
    val isToday: Boolean,
)

/** Hasil pencatatan satu shalat wajib (dipakai jalur manual maupun deteksi masjid). */
data class PrayerReward(
    /** Tambahan XP pemeriksaan ini, termasuk bonus 5/5 bila baru lengkap. */
    val xpGained: Int,
    /** Tambahan permata dari XP shalat ini (+ permata bonus harian bila baru lengkap). */
    val gemsGained: Int,
    val celebratedNow: Boolean,
)

/** Hasil pencatatan satu amalan pendamping. */
data class AmalanReward(
    val xpGained: Int,
    val gemsGained: Int,
)

/**
 * Jurnal shalat fardhu yang disimpan lokal.
 *
 * Sengaja tidak memakai akun/leaderboard: progres hanya untuk diri sendiri.
 * Rangkaian (streak) dihitung dari hari yang memiliki **minimal satu** shalat
 * tercatat, bukan harus lima. Dengan begitu aplikasi tetap mendorong konsistensi
 * tanpa menghukum saat manusia sedang lemah atau sakit.
 */
class ProgressStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("pengingat_sholat_progress", Context.MODE_PRIVATE)

    private val done = mutableStateMapOf<String, Boolean>()
    private val celebrated = mutableStateMapOf<String, Boolean>()
    private val xpByKey = mutableStateMapOf<String, Int>()
    private val mosqueByKey = mutableStateMapOf<String, String>()
    private val dailyBonus = mutableStateMapOf<String, Int>()
    private val amalanDone = mutableStateMapOf<String, Boolean>()
    private val amalanXp = mutableStateMapOf<String, Int>()
    private val gemsByKey = mutableStateMapOf<String, Int>()
    private val frozenByKey = mutableStateMapOf<String, Boolean>()
    private var gemsSpent by mutableIntStateOf(0)

    var revision by mutableIntStateOf(0)
        private set

    init {
        val loaded = loadState(prefs.all)
        done.putAll(loaded.done)
        celebrated.putAll(loaded.celebrated)
        xpByKey.putAll(loaded.xpByKey)
        dailyBonus.putAll(loaded.dailyBonus)
        mosqueByKey.putAll(loaded.mosqueByKey)
        amalanDone.putAll(loaded.amalanDone)
        amalanXp.putAll(loaded.amalanXp)
        gemsByKey.putAll(loaded.gemsByKey)
        frozenByKey.putAll(loaded.frozenByKey)
        gemsSpent = loaded.gemsSpent
    }

    fun isDone(dayKey: String, kind: PrayerKind): Boolean {
        revision
        return done[key(dayKey, kind)] == true
    }

    fun completedCount(dayKey: String): Int {
        revision
        return WAJIB.count { done[key(dayKey, it)] == true }
    }

    fun totalCompleted(): Int {
        revision
        return done.count { it.value }
    }

    // -------------------------------------------------- Amalan pendamping
    // Dicatat terpisah dari shalat wajib agar streak dan hitungan "5/5"
    // tetap bermakna, sementara amalan sunnah tetap punya progres sendiri.

    fun isAmalanDone(dayKey: String, id: String): Boolean {
        revision
        return amalanDone[amalanKey(dayKey, id)] == true
    }

    /** Jumlah amalan yang dicatat pada hari itu (semua amalan). */
    fun completedAmalanCount(dayKey: String): Int {
        revision
        val prefix = "$dayKey|"
        return amalanDone.count { it.value && it.key.startsWith(prefix) }
    }

    /** Jumlah amalan dari daftar [ids] yang sudah dicatat pada hari itu. */
    fun completedAmalanCount(dayKey: String, ids: Collection<String>): Int {
        revision
        return ids.count { amalanDone[amalanKey(dayKey, it)] == true }
    }

    fun totalAmalanCompleted(): Int {
        revision
        return amalanDone.count { it.value }
    }

    /** Mengembalikan true bila catatan baru saja ditambahkan. */
    fun markAmalanDone(dayKey: String, id: String): Boolean {
        val k = amalanKey(dayKey, id)
        if (amalanDone[k] == true) return false
        amalanDone[k] = true
        prefs.edit().putBoolean(AMALAN_DONE_PREFIX + k, true).apply()
        revision++
        return true
    }

    fun undoAmalanDone(dayKey: String, id: String) {
        val k = amalanKey(dayKey, id)
        if (amalanDone[k] != true && k !in amalanXp) return
        amalanDone.remove(k)
        amalanXp.remove(k)
        gemsByKey.remove(k)
        prefs.edit()
            .remove(AMALAN_DONE_PREFIX + k)
            .remove(AMALAN_XP_PREFIX + k)
            .remove(GEMS_PREFIX + k)
            .apply()
        reconcileGemsSpentAfterRemoval()
        revision++
    }

    fun markDone(dayKey: String, kind: PrayerKind) {
        val k = key(dayKey, kind)
        if (done[k] == true) return
        done[k] = true
        prefs.edit().putBoolean(DONE_PREFIX + k, true).apply()
        revision++
    }

    fun undoDone(dayKey: String, kind: PrayerKind) {
        val k = key(dayKey, kind)
        if (done[k] != true) return
        done[k] = false
        xpByKey.remove(k)
        mosqueByKey.remove(k)
        gemsByKey.remove(k)
        prefs.edit()
            .remove(DONE_PREFIX + k)
            .remove(XP_PREFIX + k)
            .remove(MOSQUE_PREFIX + k)
            .remove(GEMS_PREFIX + k)
            .apply()
        reconcileGemsSpentAfterRemoval()
        revision++
    }

    // ------------------------------------------------------------ Nilai (XP)

    fun xpFor(dayKey: String, kind: PrayerKind): Int {
        revision
        return xpByKey[key(dayKey, kind)] ?: 0
    }

    fun totalXp(): Int {
        revision
        return xpByKey.values.sum() + dailyBonus.values.sum() + amalanXp.values.sum()
    }

    fun xpForAmalan(dayKey: String, id: String): Int {
        revision
        return amalanXp[amalanKey(dayKey, id)] ?: 0
    }

    /**
     * Nilai untuk amalan pendamping. Idempoten dan hanya menaikkan, sama
     * seperti XP shalat wajib: mencentang ulang tidak menambah nilai.
     */
    fun awardAmalanXp(dayKey: String, id: String, points: Int): Int {
        val k = amalanKey(dayKey, id)
        val current = amalanXp[k] ?: 0
        if (points <= current) return 0
        amalanXp[k] = points
        prefs.edit().putInt(AMALAN_XP_PREFIX + k, points).apply()
        revision++
        return points - current
    }

    // ------------------------------------------------------------ Permata
    // Mata uang progres aplikasi (bukan pahala): diperoleh dari XP yang
    // tercatat, idempoten seperti XP, dan tidak pernah berkurang karena
    // hukuman — hanya bertambah dari amal yang dicatat dan peti harian.

    fun gemsForKey(dayKey: String, scope: String): Int {
        revision
        return gemsByKey["$dayKey|$scope"] ?: 0
    }

    fun totalGems(): Int {
        revision
        return (gemsByKey.values.sum() - gemsSpent).coerceAtLeast(0)
    }

    /**
     * Setelah permata satu kunci dihapus (undo/revoke), turunkan total
     * pembelanjaan bila kini melebihi permata yang bertahan. Tanpa ini saldo
     * bisa negatif secara tersembunyi: permata berikutnya tampak hilang karena
     * menutup “utang” yang tidak pernah ditampilkan. Saldo tersedia setelah
     * undo tidak pernah di bawah 0, dan pendapatan berikutnya langsung terlihat.
     */
    private fun reconcileGemsSpentAfterRemoval() {
        val clamped = ProgressRules.clampedGemsSpent(gemsSpent, gemsByKey.values.sum())
        if (clamped != gemsSpent) {
            gemsSpent = clamped
            prefs.edit().putInt(GEMS_SPENT_KEY, gemsSpent).apply()
        }
    }

    private fun gemsMultiplierForDay(dayKey: String): Int = ProgressRules.gemsMultiplierForDay(dayKey)

    /** Kurangi saldo permata (mis. untuk membekukan rangkaian). */
    fun spendGems(points: Int): Boolean {
        if (points <= 0 || totalGems() < points) return false
        gemsSpent += points
        prefs.edit().putInt(GEMS_SPENT_KEY, gemsSpent).apply()
        revision++
        return true
    }

    /** Selaraskan permata untuk satu kunci dengan total XP-nya (XP/5). */
    fun syncGemsFromXp(dayKey: String, scope: String, xpTotalForKey: Int, multiplier: Int = 1): Int {
        val target = ProgressRules.gemsForXp(xpTotalForKey) * multiplier.coerceAtLeast(1)
        val k = "$dayKey|$scope"
        val current = gemsByKey[k] ?: 0
        if (target <= current) return 0
        gemsByKey[k] = target
        prefs.edit().putInt(GEMS_PREFIX + k, target).apply()
        revision++
        return target - current
    }

    /** Beri permata langsung (dipakai peti harian). Mengembalikan delta. */
    fun awardGems(dayKey: String, scope: String, points: Int): Int {
        val k = "$dayKey|$scope"
        val current = gemsByKey[k] ?: 0
        if (points <= current) return 0
        gemsByKey[k] = points
        prefs.edit().putInt(GEMS_PREFIX + k, points).apply()
        revision++
        return points - current
    }

    fun chestClaimed(dayKey: String): Boolean {
        revision
        return gemsByKey["$dayKey|chest"] != null
    }

    /** XP hari ini (fardhu + amalan + bonus harian) untuk misi harian. */
    fun todayXp(dayKey: String): Int {
        revision
        val prefix = "$dayKey|"
        return xpByKey.filterKeys { it.startsWith(prefix) }.values.sum() +
            amalanXp.filterKeys { it.startsWith(prefix) }.values.sum() +
            (dailyBonus[dayKey] ?: 0)
    }

    /** XP tujuh hari terakhir termasuk hari ini, untuk liga personal. */
    fun weeklyXp(todayKey: String): Int {
        revision
        val today = runCatching { LocalDate.parse(todayKey) }.getOrNull() ?: return 0
        return (0..6).sumOf { todayXp(today.minusDays(it.toLong()).toString()) }
    }

    /** Jumlah amalan tercatat pada bulan yang sama dengan [todayKey]. */
    fun monthlyAmalanCount(todayKey: String): Int {
        revision
        val ym = todayKey.take(7)
        return amalanDone.count { it.value && it.key.startsWith(ym) }
    }

    /** Rangkaian terpanjang yang pernah dicapai (termasuk hari beku). */
    fun bestStreak(): Int {
        revision
        val active = done.asSequence()
            .filter { it.value }
            .map { it.key.substringBefore('|') }
            .toHashSet()
        active += frozenByKey.keys
        return ProgressRules.bestStreak(active)
    }

    fun isFrozen(dayKey: String): Boolean {
        revision
        return frozenByKey[dayKey] == true
    }

    /** Hari itu terhitung aktif bila ada shalat tercatat atau dibekukan. */
    fun dayActive(dayKey: String): Boolean {
        revision
        return completedCount(dayKey) > 0 || frozenByKey[dayKey] == true
    }

    /**
     * Bekukan kemarin dengan permata agar rangkaian tidak putus karena satu
     * hari yang terlewat (mis. sakit/perjalanan). Sekali per hari beku.
     */
    fun freezeYesterday(todayKey: String): Boolean {
        val today = runCatching { LocalDate.parse(todayKey) }.getOrNull() ?: return false
        val yesterday = today.minusDays(1).toString()
        val aliveBeforeYesterday = streak(yesterday)
        if (!ProgressRules.canFreeze(dayActive(yesterday), aliveBeforeYesterday, totalGems())) return false
        if (!spendGems(FREEZE_COST)) return false
        frozenByKey[yesterday] = true
        prefs.edit().putBoolean(FROZEN_PREFIX + yesterday, true).apply()
        revision++
        return true
    }

    /** Buka peti harian: semua misi harian selesai dan belum diklaim hari ini. */
    fun claimChest(questsComplete: Boolean, dayKey: String): Int {
        if (!ProgressRules.canClaimChest(questsComplete, chestClaimed(dayKey))) return 0
        return awardGems(dayKey, "chest", CHEST_GEMS * gemsMultiplierForDay(dayKey))
    }

    fun mosqueNameFor(dayKey: String, kind: PrayerKind): String? {
        revision
        return mosqueByKey[key(dayKey, kind)]
    }

    /**
     * Beri nilai untuk satu shalat. Idempoten dan hanya menaikkan:
     * cek manual 10 XP dapat ditingkatkan menjadi 25 XP bila terdeteksi di masjid.
     * Mengembalikan tambahan XP yang baru diperoleh (0 bila tidak naik).
     */
    fun awardXp(dayKey: String, kind: PrayerKind, points: Int, mosqueName: String? = null): Int {
        val k = key(dayKey, kind)
        val current = xpByKey[k] ?: 0
        val editor = prefs.edit()
        var changed = false
        if (points > current) {
            xpByKey[k] = points
            editor.putInt(XP_PREFIX + k, points)
            changed = true
        }
        if (!mosqueName.isNullOrBlank() && mosqueByKey[k] != mosqueName) {
            mosqueByKey[k] = mosqueName
            editor.putString(MOSQUE_PREFIX + k, mosqueName)
            changed = true
        }
        if (changed) {
            editor.apply()
            revision++
        }
        return (points - current).coerceAtLeast(0)
    }

    fun revokeXp(dayKey: String, kind: PrayerKind) {
        val k = key(dayKey, kind)
        if (k !in xpByKey && k !in mosqueByKey) return
        xpByKey.remove(k)
        mosqueByKey.remove(k)
        gemsByKey.remove(k)
        prefs.edit().remove(XP_PREFIX + k).remove(MOSQUE_PREFIX + k).remove(GEMS_PREFIX + k).apply()
        reconcileGemsSpentAfterRemoval()
        revision++
    }

    fun isCelebrated(dayKey: String): Boolean {
        revision
        return celebrated[dayKey] == true
    }

    /**
     * Tandai perayaan 5/5 sekali per hari sekaligus bonus harian.
     * Mengembalikan true bila baru saja ditandai (bonus [XP_DAILY_BONUS] diberikan).
     */
    fun celebrateIfComplete(dayKey: String): Boolean {
        if (completedCount(dayKey) < WAJIB.size) return false
        val targetDailyGems = ProgressRules.gemsForXp(XP_DAILY_BONUS) * gemsMultiplierForDay(dayKey)
        if (celebrated[dayKey] == true) {
            // Data lama yang bonus hariannya terlanjur tanpa multiplier Jumat
            // dinaikkan sekali ke target yang benar (tidak pernah menurunkan).
            val k = "$dayKey|daily"
            val current = gemsByKey[k] ?: 0
            if (dayKey in dailyBonus && targetDailyGems > current) {
                gemsByKey[k] = targetDailyGems
                prefs.edit().putInt(GEMS_PREFIX + k, targetDailyGems).apply()
                revision++
            }
            return false
        }
        celebrated[dayKey] = true
        val editor = prefs.edit().putBoolean(CELEBRATED_PREFIX + dayKey, true)
        if (dayKey !in dailyBonus) {
            dailyBonus[dayKey] = XP_DAILY_BONUS
            gemsByKey["$dayKey|daily"] = targetDailyGems
            editor.putInt(BONUS_PREFIX + dayKey, XP_DAILY_BONUS)
                .putInt(GEMS_PREFIX + "$dayKey|daily", targetDailyGems)
        }
        editor.apply()
        revision++
        return true
    }

    /**
     * Satu pintu pencatatan shalat wajib: tandai selesai, beri XP, selaraskan
     * permata (termasuk multiplier Jumat), lalu bonus 5/5. Dipakai jalur manual
     * maupun deteksi masjid otomatis agar hasilnya selalu sama.
     */
    fun recordPrayer(
        dayKey: String,
        kind: PrayerKind,
        points: Int,
        mosqueName: String? = null,
    ): PrayerReward {
        markDone(dayKey, kind)
        val prayerXp = awardXp(dayKey, kind, points, mosqueName)
        val prayerGems = syncGemsFromXp(
            dayKey, kind.name, xpFor(dayKey, kind), gemsMultiplierForDay(dayKey),
        )
        val dailyBefore = gemsForKey(dayKey, "daily")
        val celebratedNow = celebrateIfComplete(dayKey)
        val dailyGems = (gemsForKey(dayKey, "daily") - dailyBefore).coerceAtLeast(0)
        return PrayerReward(
            xpGained = prayerXp + if (celebratedNow) XP_DAILY_BONUS else 0,
            gemsGained = prayerGems + dailyGems,
            celebratedNow = celebratedNow,
        )
    }

    /** Satu pintu pencatatan amalan pendamping: tandai selesai, beri XP, selaraskan permata. */
    fun recordAmalan(dayKey: String, id: String, points: Int): AmalanReward {
        markAmalanDone(dayKey, id)
        val xpGained = awardAmalanXp(dayKey, id, points)
        val gemsGained = syncGemsFromXp(
            dayKey, id, xpForAmalan(dayKey, id), gemsMultiplierForDay(dayKey),
        )
        return AmalanReward(xpGained = xpGained, gemsGained = gemsGained)
    }

    fun streak(todayKey: String): Int {
        revision
        val activeDays = done.asSequence()
            .filter { it.value }
            .map { it.key.substringBefore('|') }
            .toHashSet()
        activeDays += frozenByKey.keys
        return ProgressRules.streak(activeDays, todayKey)
    }

    fun lastSevenDays(todayStart: Long, timeZone: TimeZone): List<DayProgress> {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = todayStart }
        val dayLabel = SimpleDateFormat("EEE", Locale("id", "ID")).apply { this.timeZone = timeZone }
        val todayKey = dayKey(todayStart, timeZone)
        val result = ArrayList<DayProgress>(7)
        for (i in 6 downTo 0) {
            val at = cal.timeInMillis
            val key = dayKey(at, timeZone)
            result += DayProgress(
                dayKey = key,
                label = dayLabel.format(Date(at)),
                count = completedCount(key),
                amalanCount = completedAmalanCount(key),
                isToday = key == todayKey,
            )
            cal.add(Calendar.DAY_OF_MONTH, -1)
        }
        return result.asReversed()
    }

    private fun key(dayKey: String, kind: PrayerKind): String = "$dayKey|${kind.name}"

    private fun amalanKey(dayKey: String, id: String): String = "$dayKey|$id"

    companion object {
        @Volatile
        private var instance: ProgressStore? = null

        /**
         * Satu instance per proses. UI ([MainActivity]) dan latar belakang
         * (deteksi masjid dari receiver) wajib berbagi instance yang sama;
         * instance baru akan membaca snapshot lama dan menimpa XP/permata.
         */
        fun get(context: Context): ProgressStore = instance ?: synchronized(this) {
            instance ?: ProgressStore(context.applicationContext).also { instance = it }
        }

        val WAJIB = listOf(
            PrayerKind.FAJR,
            PrayerKind.DHUHR,
            PrayerKind.ASR,
            PrayerKind.MAGHRIB,
            PrayerKind.ISHA,
        )

        /** Hasil uraian [SharedPreferences.all]; diuji langsung oleh unit test. */
        internal data class LoadedState(
            val done: Map<String, Boolean>,
            val celebrated: Map<String, Boolean>,
            val xpByKey: Map<String, Int>,
            val dailyBonus: Map<String, Int>,
            val mosqueByKey: Map<String, String>,
            val amalanDone: Map<String, Boolean>,
            val amalanXp: Map<String, Int>,
            val gemsByKey: Map<String, Int>,
            val frozenByKey: Map<String, Boolean>,
            val gemsSpent: Int,
        )

        internal fun loadState(all: Map<String, Any?>): LoadedState {
            val done = mutableMapOf<String, Boolean>()
            val celebrated = mutableMapOf<String, Boolean>()
            val xpByKey = mutableMapOf<String, Int>()
            val dailyBonus = mutableMapOf<String, Int>()
            val mosqueByKey = mutableMapOf<String, String>()
            val amalanDone = mutableMapOf<String, Boolean>()
            val amalanXp = mutableMapOf<String, Int>()
            val gemsByKey = mutableMapOf<String, Int>()
            val frozenByKey = mutableMapOf<String, Boolean>()
            var gemsSpent = 0
            all.forEach { (key, value) ->
                when {
                    // Kunci total pembelanjaan harus dicek SEBELUM prefix umum
                    // "gems_": "gems_spent_total" juga diawali prefix itu, dan
                    // bila dicek belakangan nilainya masuk gemsByKey sebagai
                    // kunci "spent_total" sehingga permata terbuang kembali.
                    key == GEMS_SPENT_KEY -> {
                        gemsSpent = ((value as? Number)?.toInt() ?: 0).coerceAtLeast(0)
                    }
                    key.startsWith(DONE_PREFIX) -> if (value == true) {
                        done[key.removePrefix(DONE_PREFIX)] = true
                    }
                    key.startsWith(CELEBRATED_PREFIX) -> if (value == true) {
                        celebrated[key.removePrefix(CELEBRATED_PREFIX)] = true
                    }
                    key.startsWith(XP_PREFIX) -> (value as? Number)?.toInt()?.takeIf { it > 0 }?.let {
                        xpByKey[key.removePrefix(XP_PREFIX)] = it
                    }
                    key.startsWith(BONUS_PREFIX) -> (value as? Number)?.toInt()?.takeIf { it > 0 }?.let {
                        dailyBonus[key.removePrefix(BONUS_PREFIX)] = it
                    }
                    key.startsWith(MOSQUE_PREFIX) -> (value as? String)?.takeIf { it.isNotBlank() }?.let {
                        mosqueByKey[key.removePrefix(MOSQUE_PREFIX)] = it
                    }
                    key.startsWith(AMALAN_DONE_PREFIX) -> if (value == true) {
                        amalanDone[key.removePrefix(AMALAN_DONE_PREFIX)] = true
                    }
                    key.startsWith(AMALAN_XP_PREFIX) -> (value as? Number)?.toInt()?.takeIf { it > 0 }?.let {
                        amalanXp[key.removePrefix(AMALAN_XP_PREFIX)] = it
                    }
                    key.startsWith(GEMS_PREFIX) -> (value as? Number)?.toInt()?.takeIf { it > 0 }?.let {
                        gemsByKey[key.removePrefix(GEMS_PREFIX)] = it
                    }
                    key.startsWith(FROZEN_PREFIX) -> if (value == true) {
                        frozenByKey[key.removePrefix(FROZEN_PREFIX)] = true
                    }
                }
            }
            return LoadedState(
                done = done,
                celebrated = celebrated,
                xpByKey = xpByKey,
                dailyBonus = dailyBonus,
                mosqueByKey = mosqueByKey,
                amalanDone = amalanDone,
                amalanXp = amalanXp,
                gemsByKey = gemsByKey,
                frozenByKey = frozenByKey,
                gemsSpent = gemsSpent,
            )
        }

        private const val DONE_PREFIX = "done_"
        private const val CELEBRATED_PREFIX = "celebrated_"
        private const val XP_PREFIX = "xp_"
        private const val MOSQUE_PREFIX = "mosque_"
        private const val BONUS_PREFIX = "bonus_"
        private const val AMALAN_DONE_PREFIX = "amalan_done_"
        private const val AMALAN_XP_PREFIX = "amalan_xp_"
        private const val GEMS_PREFIX = "gems_"
        private const val FROZEN_PREFIX = "frozen_"
        private const val GEMS_SPENT_KEY = "gems_spent_total"

        /** Nilai satu cek manual, deteksi di masjid, dan bonus melengkapi 5/5. */
        const val XP_MANUAL = 10
        const val XP_MOSQUE = 25
        const val XP_DAILY_BONUS = 20

        /** Peti harian: isi permata di dalamnya (dibuka setelah misi selesai). */
        const val CHEST_GEMS = 25

        /** Harga satu pembekuan rangkaian (hari kemarin) dalam permata. */
        const val FREEZE_COST = 10

        fun dayKey(dayStart: Long, timeZone: TimeZone): String {
            val cal = Calendar.getInstance(timeZone).apply { timeInMillis = dayStart }
            return "%04d-%02d-%02d".format(
                Locale.US,
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH),
            )
        }
    }
}

data class LevelInfo(
    val level: Int,
    val title: String,
    val xpIntoLevel: Int,
    val xpForNext: Int,
    /** 0..1 menuju level berikutnya; 1 bila sudah level tertinggi. */
    val progress: Float,
)

/** Satu tahap pada jalur level; dipakai untuk ringkasan progres di UI. */
data class LevelMilestone(
    val level: Int,
    val threshold: Int,
    val title: String,
)

/** Level dari total XP — judulnya bersahabat, tanpa peringkat orang lain. */
object XpRules {
    // Ambang XP kumulatif untuk naik ke level tersebut.
    private val thresholds: List<Pair<Int, String>> = listOf(
        0 to "Langkah pertama",
        100 to "Mulai konsisten",
        300 to "Penjaga waktu",
        700 to "Istiqamah",
        1_200 to "Sahabat masjid",
        2_000 to "Penjaga subuh",
        3_500 to "Cahaya masjid",
        5_500 to "Amal berlanjut",
        8_000 to "Pelita keluarga",
        12_000 to "Khidmah sepanjang tahun",
    )

    val milestones: List<LevelMilestone> = thresholds.mapIndexed { index, (xp, title) ->
        LevelMilestone(level = index + 1, threshold = xp, title = title)
    }

    fun levelFor(totalXp: Int): LevelInfo {
        val xp = totalXp.coerceAtLeast(0)
        var index = 0
        for (i in thresholds.indices) {
            if (xp >= thresholds[i].first) index = i
        }
        val current = thresholds[index]
        val next = thresholds.getOrNull(index + 1)
        return if (next == null) {
            LevelInfo(index + 1, current.second, xp - current.first, 0, 1f)
        } else {
            val span = (next.first - current.first).coerceAtLeast(1)
            val into = xp - current.first
            LevelInfo(
                level = index + 1,
                title = current.second,
                xpIntoLevel = into,
                xpForNext = span,
                progress = (into.toFloat() / span).coerceIn(0f, 1f),
            )
        }
    }
}

/** Satu lencana pencapaian; [unlocked] dihitung dari total catatan. */
data class Achievement(
    val id: String,
    val name: String,
    val unlocked: Boolean,
)

/** Liga personal mingguan (murni penanda diri sendiri, tanpa peringkat orang lain). */
data class LeagueInfo(
    val name: String,
    val weeklyXp: Int,
    val nextName: String?,
    val xpToNext: Int,
)

/** Logika murni agar bisa diuji tanpa Android. */
object ProgressRules {
    fun streak(activeDays: Set<String>, todayKey: String): Int {
        var date = runCatching { LocalDate.parse(todayKey) }.getOrNull() ?: return 0
        if (date.toString() !in activeDays) date = date.minusDays(1)
        var count = 0
        while (count < 3660 && date.toString() in activeDays) {
            count++
            date = date.minusDays(1)
        }
        return count
    }

    /** Permata dari XP satu kunci: 10 XP -> 2, 25 XP -> 5. */
    fun gemsForXp(xp: Int): Int = xp.coerceAtLeast(0) / 5

    /** Multiplier permata Jumat ×2; hari lain (atau tanggal tak valid) ×1. */
    fun gemsMultiplierForDay(dayKey: String): Int {
        val date = runCatching { LocalDate.parse(dayKey) }.getOrNull() ?: return 1
        return if (date.dayOfWeek == DayOfWeek.FRIDAY) 2 else 1
    }

    /**
     * Total pembelanjaan sesudah satu sumber permata dihapus (undo): tidak
     * boleh melebihi permata yang masih bertahan, agar saldo tidak negatif
     * tersembunyi dan pendapatan berikutnya langsung menambah saldo.
     */
    fun clampedGemsSpent(spent: Int, earned: Int): Int =
        spent.coerceAtLeast(0).coerceAtMost(earned.coerceAtLeast(0))

    /** Target misi harian: XP hari ini dan kelima shalat fardhu. */
    const val QUEST_XP_TARGET = 30
    const val QUEST_FARDHU_TARGET = 5

    /** Peti harian bisa dibuka bila semua misi selesai dan belum diklaim. */
    fun canClaimChest(questsComplete: Boolean, alreadyClaimed: Boolean): Boolean =
        questsComplete && !alreadyClaimed

    fun questsComplete(todayXp: Int, fardhuCount: Int, questAmalanDone: Boolean): Boolean =
        todayXp >= QUEST_XP_TARGET &&
            fardhuCount >= QUEST_FARDHU_TARGET &&
            questAmalanDone

    /** Amalan misi hari ini: satu amalan terpilih deterministik dari daftar. */
    fun dailyQuestAmalanId(dayKey: String, availableIds: List<String>): String? =
        if (availableIds.isEmpty()) null else availableIds[dayKey.hashCode().mod(availableIds.size)]

    /** Pembekuan rangkaian layak bila kemarin kosong, rangkaian hidup, permata cukup. */
    fun canFreeze(yesterdayActive: Boolean, streakAlive: Int, gems: Int): Boolean =
        !yesterdayActive && streakAlive > 0 && gems >= ProgressStore.FREEZE_COST

    /** Sel-sel kalender satu bulan (mulai Senin; null = di luar bulan). */
    fun monthCells(year: Int, month: Int): List<LocalDate?> {
        val first = LocalDate.of(year, month, 1)
        val lead = first.dayOfWeek.value - 1 // Senin = 1
        val days = first.lengthOfMonth()
        val cells = ArrayList<LocalDate?>(lead + days)
        repeat(lead) { cells.add(null) }
        for (d in 1..days) cells.add(LocalDate.of(year, month, d))
        while (cells.size % 7 != 0) cells.add(null)
        return cells
    }

    /** Liga personal mingguan dari XP tujuh hari terakhir. */
    val leagueThresholds: List<Pair<Int, String>> = listOf(
        0 to "Perunggu",
        100 to "Perak",
        250 to "Emas",
        450 to "Platinum",
        700 to "Berlian",
        1000 to "Obsidian",
    )

    /** Target tantangan bulanan: jumlah amalan pendamping dalam sebulan. */
    const val MONTHLY_AMALAN_TARGET = 60

    /** Rangkaian terpanjang dari himpunan hari aktif. */
    fun bestStreak(activeDays: Set<String>): Int {
        val dates = activeDays.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .sorted()
        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (d in dates) {
            run = if (prev != null && prev.plusDays(1) == d) run + 1 else 1
            if (run > best) best = run
            prev = d
        }
        return best
    }

    /** Lencana pencapaian dari total catatan (murni penanda aplikasi). */
    fun achievements(
        totalPrayers: Int,
        totalAmalan: Int,
        totalXp: Int,
        bestStreak: Int,
    ): List<Achievement> = listOf(
        Achievement("first", "Langkah pertama", totalPrayers >= 1),
        Achievement("weekfull", "35 shalat", totalPrayers >= 35),
        Achievement("streak7", "Rangkaian 7 hari", bestStreak >= 7),
        Achievement("streak30", "Rangkaian 30 hari", bestStreak >= 30),
        Achievement("amalan25", "25 amalan", totalAmalan >= 25),
        Achievement("xp1000", "1000 XP", totalXp >= 1000),
    )

    fun leagueFor(weeklyXp: Int): LeagueInfo {
        val xp = weeklyXp.coerceAtLeast(0)
        var index = 0
        for (i in leagueThresholds.indices) {
            if (xp >= leagueThresholds[i].first) index = i
        }
        val next = leagueThresholds.getOrNull(index + 1)
        return LeagueInfo(
            name = leagueThresholds[index].second,
            weeklyXp = xp,
            nextName = next?.second,
            xpToNext = if (next == null) 0 else (next.first - xp).coerceAtLeast(0),
        )
    }
}
