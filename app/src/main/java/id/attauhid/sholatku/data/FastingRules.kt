package id.attauhid.sholatku.data

import java.time.LocalDate
import java.util.Calendar
import java.util.TimeZone

/** Alasan sunnah berpuasa pada suatu hari. */
enum class FastingReason(val label: String) {
    RAMADAN("Puasa Ramadhan (wajib)"),
    AYYAMUL_BIDH("Ayyamul Bidh (13–15 Hijriah)"),
    SENIN_KAMIS("Senin–Kamis"),
    TASUA("Tasu'a (9 Muharram)"),
    ASYURA("Asyura (10 Muharram)"),
    ASYURA_SESUDAHNYA("Hari sesudah Asyura (11 Muharram)"),
    ARAFAH("Arafah (9 Dzulhijjah, bagi yang tidak berhaji)"),
    SIX_SYAWAL("6 hari Syawal"),
    DAUD("Puasa Daud (sehari puasa, sehari tidak)"),
}

/**
 * Satu hari pada kalender puasa: alasan yang berlaku, atau tanda hari
 * terlarang berpuasa (di mana [reasons] dikosongkan).
 */
data class FastingDay(
    /** Tengah malam lokal tanggal Masehi itu. */
    val dayStart: Long,
    val hijri: HijriDate,
    val reasons: List<FastingReason>,
    val forbidden: Boolean,
) {
    /** Dianjurkan/wajib berpuasa hari ini. */
    val suggested: Boolean get() = reasons.isNotEmpty() && !forbidden
}

/**
 * Penyusun kalender puasa (murni, untuk diuji): Ayyamul Bidh, Senin–Kamis,
 * Tasu'a/Asyura, Arafah, 6 Syawal, Ramadhan, dan Daud opsional dari jangkar
 * yang dipilih pengguna. Hari terlarang mengikuti [AmalanRules] yang sama
 * dengan penyembunyian amalan puasa sunnah di Beranda.
 */
object FastingRules {

    fun forDay(
        dayStartMillis: Long,
        timeZone: TimeZone,
        correctionDays: Int = 0,
        daudAnchorMillis: Long? = null,
    ): FastingDay {
        val start = dayStartCal(dayStartMillis, timeZone)
        val hijri = IslamicCalendar.fromGregorian(start, timeZone, correctionDays)

        if (hijri.month == 9) {
            return FastingDay(start, hijri, listOf(FastingReason.RAMADAN), forbidden = false)
        }
        if (AmalanRules.isVoluntaryFastingHidden(hijri)) {
            return FastingDay(start, hijri, emptyList(), forbidden = true)
        }

        val reasons = mutableListOf<FastingReason>()
        if (hijri.day in 13..15) reasons += FastingReason.AYYAMUL_BIDH
        val weekday = Calendar.getInstance(timeZone).apply { timeInMillis = start }
            .get(Calendar.DAY_OF_WEEK)
        if (weekday == Calendar.MONDAY || weekday == Calendar.THURSDAY) {
            reasons += FastingReason.SENIN_KAMIS
        }
        if (hijri.month == 1) {
            when (hijri.day) {
                9 -> reasons += FastingReason.TASUA
                10 -> reasons += FastingReason.ASYURA
                11 -> reasons += FastingReason.ASYURA_SESUDAHNYA
            }
        }
        if (hijri.month == 12 && hijri.day == 9) reasons += FastingReason.ARAFAH
        if (hijri.month == 10 && hijri.day in 2..7) reasons += FastingReason.SIX_SYAWAL
        if (daudAnchorMillis != null && isDaudDay(start, daudAnchorMillis, timeZone)) {
            reasons += FastingReason.DAUD
        }
        return FastingDay(start, hijri, reasons, forbidden = false)
    }

    /** [count] hari mulai dari tanggal [fromMillis] (termasuk hari itu). */
    fun nextDays(
        fromMillis: Long,
        timeZone: TimeZone,
        correctionDays: Int = 0,
        count: Int = 30,
        daudAnchorMillis: Long? = null,
    ): List<FastingDay> {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = dayStartCal(fromMillis, timeZone)
        }
        val result = ArrayList<FastingDay>(count.coerceAtLeast(0))
        repeat(count.coerceAtLeast(0)) {
            result += forDay(cal.timeInMillis, timeZone, correctionDays, daudAnchorMillis)
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return result
    }

    /**
     * Puasa Daud: berselang sehari sejak hari jangkar (jangkar = hari puasa).
     * Selisih dihitung dari tanggal sipil agar aman terhadap DST.
     */
    internal fun isDaudDay(dayStart: Long, anchorMillis: Long, timeZone: TimeZone): Boolean {
        val diff = civilEpochDay(dayStart, timeZone) - civilEpochDay(anchorMillis, timeZone)
        return diff >= 0 && diff % 2L == 0L
    }

    /** Hari sipil (epochDay) dari instan di zona waktu — aman DST & API 26. */
    private fun civilEpochDay(millis: Long, timeZone: TimeZone): Long {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        return LocalDate.of(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        ).toEpochDay()
    }

    private fun dayStartCal(millis: Long, timeZone: TimeZone): Long =
        Calendar.getInstance(timeZone).apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
}
