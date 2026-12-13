package id.attauhid.sholatku.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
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

    var revision by mutableIntStateOf(0)
        private set

    init {
        prefs.all.forEach { (key, value) ->
            when {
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
            }
        }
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
        prefs.edit()
            .remove(AMALAN_DONE_PREFIX + k)
            .remove(AMALAN_XP_PREFIX + k)
            .apply()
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
        prefs.edit()
            .remove(DONE_PREFIX + k)
            .remove(XP_PREFIX + k)
            .remove(MOSQUE_PREFIX + k)
            .apply()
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
        prefs.edit().remove(XP_PREFIX + k).remove(MOSQUE_PREFIX + k).apply()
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
        if (celebrated[dayKey] == true) return false
        celebrated[dayKey] = true
        if (dayKey !in dailyBonus) dailyBonus[dayKey] = XP_DAILY_BONUS
        prefs.edit()
            .putBoolean(CELEBRATED_PREFIX + dayKey, true)
            .putInt(BONUS_PREFIX + dayKey, XP_DAILY_BONUS)
            .apply()
        revision++
        return true
    }

    fun streak(todayKey: String): Int {
        revision
        val activeDays = done.asSequence()
            .filter { it.value }
            .map { it.key.substringBefore('|') }
            .toHashSet()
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
        val WAJIB = listOf(
            PrayerKind.FAJR,
            PrayerKind.DHUHR,
            PrayerKind.ASR,
            PrayerKind.MAGHRIB,
            PrayerKind.ISHA,
        )

        private const val DONE_PREFIX = "done_"
        private const val CELEBRATED_PREFIX = "celebrated_"
        private const val XP_PREFIX = "xp_"
        private const val MOSQUE_PREFIX = "mosque_"
        private const val BONUS_PREFIX = "bonus_"
        private const val AMALAN_DONE_PREFIX = "amalan_done_"
        private const val AMALAN_XP_PREFIX = "amalan_xp_"

        /** Nilai satu cek manual, deteksi di masjid, dan bonus melengkapi 5/5. */
        const val XP_MANUAL = 10
        const val XP_MOSQUE = 25
        const val XP_DAILY_BONUS = 20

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
}
