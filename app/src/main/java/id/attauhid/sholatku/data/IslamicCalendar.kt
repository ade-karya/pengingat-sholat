package id.attauhid.sholatku.data

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.sin

data class HijriDate(val year: Int, val month: Int, val day: Int) {
    val monthName: String get() = MONTH_NAMES.getOrElse(month) { "?" }
    override fun toString(): String = "$day $monthName $year H"

    companion object {
        val MONTH_NAMES = arrayOf(
            "", "Muharram", "Safar", "Rabi'ulawal", "Rabi'ulakhir", "Jumadilawal",
            "Jumadilakhir", "Rajab", "Sya'ban", "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
        )
    }
}

/**
 * Kalender Hijriah tabular (aritmetika, siklus 30 tahun). Tanggal ini adalah
 * perkiraan hisab tabular — penetapan awal bulan (terutama Ramadhan, Syawal,
 * Dzulhijjah) tetap mengikuti keputusan pemerintah/otoritas setempat
 * berdasarkan observasi hilal (sidang isbat).
 *
 * Dipakai aplikasi hanya untuk: label tanggal Hijriah & penanda bulan Ramadhan
 * (waktu Tarawih dan interval Isya Ummul Qura).
 *
 * Batas hari: kalender Masehi berganti tengah malam, sedangkan hari Islam
 * berganti saat Maghrib (matahari terbenam). Karena itu ada dua pemetaan:
 * [fromGregorian] memetakan tanggal Masehi, sedangkan [islamicDateAt] dan
 * [islamicDateOnNightOf] memetakan tanggal Islam yang berlaku pada suatu
 * momen/malam — keduanya dapat berbeda satu hari dari tanggal Masehi pada
 * malam hari (setelah Maghrib sampai tengah malam).
 */
object IslamicCalendar {
    private val LEAP_YEARS_IN_CYCLE = setOf(2, 5, 7, 10, 13, 16, 18, 21, 24, 26, 29)
    private const val EPOCH_JDN = 1948440L // 1 Muharram 1 H

    /**
     * [correctionDays] menggeser hasil tabular sebesar ± hari (dijepit −2..+2)
     * agar pengguna dapat menyesuaikan dengan penetapan resmi setempat
     * (mis. sidang isbat). Bawaan 0 = tanpa koreksi.
     */
    fun fromGregorian(
        millis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
        correctionDays: Int = 0,
    ): HijriDate {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val jdn = gregorianToJdn(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        return fromJdn(jdn + correctionDays.coerceIn(-2, 2))
    }

    fun fromGregorian(cal: Calendar, correctionDays: Int = 0): HijriDate {
        val jdn = gregorianToJdn(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        return fromJdn(jdn + correctionDays.coerceIn(-2, 2))
    }

    fun isRamadan(
        millis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
        correctionDays: Int = 0,
    ): Boolean = fromGregorian(millis, timeZone, correctionDays).month == 9

    /**
     * Tanggal Islam yang berlaku pada momen [millis], dengan batas Maghrib
     * ([maghribMillis] untuk tanggal Masehi yang sama). Sebelum Maghrib sama
     * dengan tanggal Masehi; mulai Maghrib sudah masuk tanggal Islam berikutnya
     * dan tetap sama sampai Maghrib berikutnya — tidak berubah tengah malam.
     */
    fun islamicDateAt(
        millis: Long,
        timeZone: TimeZone,
        maghribMillis: Long,
        correctionDays: Int = 0,
    ): HijriDate {
        if (millis < maghribMillis) return fromGregorian(millis, timeZone, correctionDays)
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = millis
            add(Calendar.DAY_OF_MONTH, 1)
        }
        return fromGregorian(cal, correctionDays)
    }

    /**
     * Tanggal Islam yang dimulai pada Maghrib tanggal Masehi [gregorianDayMillis]
     * (malam itu). Dipakai untuk hal-hal yang berlaku pada malam hari,
     * misalnya Tarawih setelah Isya dan interval Isya pada malam Ramadhan.
     */
    fun islamicDateOnNightOf(
        gregorianDayMillis: Long,
        timeZone: TimeZone,
        correctionDays: Int = 0,
    ): HijriDate {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = gregorianDayMillis
            add(Calendar.DAY_OF_MONTH, 1)
        }
        return fromGregorian(cal, correctionDays)
    }

    /** Apakah malam tanggal Masehi tersebut adalah malam bulan Ramadhan? */
    fun isRamadanOnNightOf(
        gregorianDayMillis: Long,
        timeZone: TimeZone,
        correctionDays: Int = 0,
    ): Boolean = islamicDateOnNightOf(gregorianDayMillis, timeZone, correctionDays).month == 9

    private fun dayStartOf(millis: Long, timeZone: TimeZone): Long =
        Calendar.getInstance(timeZone).apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    /**
     * Awal Ramadhan tabular berikutnya (tengah malam lokal tanggal 1 Ramadhan),
     * termasuk hari ini bila hari ini memang 1 Ramadhan. Null bila tak ditemukan
     * dalam [maxDays] hari (seharusnya tak pernah: siklus 354 hari).
     */
    fun nextRamadanStartMillis(
        fromMillis: Long,
        timeZone: TimeZone,
        correctionDays: Int = 0,
        maxDays: Int = 400,
    ): Long? {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = dayStartOf(fromMillis, timeZone) }
        repeat(maxDays) {
            val hijri = fromGregorian(cal.timeInMillis, timeZone, correctionDays)
            if (hijri.month == 9 && hijri.day == 1) return cal.timeInMillis
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return null
    }

    /** Awal Ramadhan yang sedang berjalan (bila [millis] di bulan Ramadhan), selain itu null. */
    fun ramadanStartOnOrBefore(
        millis: Long,
        timeZone: TimeZone,
        correctionDays: Int = 0,
    ): Long? {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = dayStartOf(millis, timeZone) }
        repeat(31) {
            val hijri = fromGregorian(cal.timeInMillis, timeZone, correctionDays)
            if (hijri.month == 9 && hijri.day == 1) return cal.timeInMillis
            cal.add(Calendar.DAY_OF_MONTH, -1)
        }
        return null
    }

    /** Julian Day Number untuk tanggal Gregorian (Fliegel-Van Flandern). */
    internal fun gregorianToJdn(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return (day + (153L * m + 2) / 5 + 365L * y + y / 4 - y / 100 + y / 400 - 32045).toLong()
    }

    private fun daysBeforeYear(year: Int): Long {
        // year 1-indexed
        val elapsed = (year - 1).toLong()
        val cycles = elapsed / 30
        val rem = (elapsed % 30).toInt()
        var days = cycles * 10631L
        for (y in 1..rem) {
            days += if (LEAP_YEARS_IN_CYCLE.contains(y)) 355L else 354L
        }
        return days
    }

    private fun isLeapYear(year: Int): Boolean {
        val pos = ((year - 1) % 30) + 1
        return LEAP_YEARS_IN_CYCLE.contains(pos)
    }

    private fun daysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 9, 11 -> 30
        2, 4, 6, 8, 10 -> 29
        12 -> if (isLeapYear(year)) 30 else 29
        else -> 29
    }

    internal fun fromJdn(jdn: Long): HijriDate {
        var days = jdn - EPOCH_JDN // 0 = 1 Muharram 1 H
        var year = (days * 30 / 10631).toInt() + 1
        // Koreksi perkiraan tahun
        while (days < daysBeforeYear(year)) year--
        while (days >= daysBeforeYear(year + 1)) year++
        days -= daysBeforeYear(year)
        var month = 1
        while (true) {
            val dim = daysInMonth(year, month)
            if (days < dim) break
            days -= dim
            month++
        }
        return HijriDate(year, month, (days + 1).toInt())
    }
}

/** Arah kiblat (sudut awal dari lokasi ke Ka'bah, derajat dari utara searah jarum jam). */
object Qibla {
    const val KAABA_LAT = 21.422487
    const val KAABA_LNG = 39.826206

    /**
     * Selisih terarah kiblat terhadap azimut matahari (derajat, dinormalisasi
     * ke (−180°, 180°]). Positif berarti kiblat berada searah jarum jam —
     * yaitu ke **kanan** — dari arah matahari; negatif berarti ke kiri.
     */
    fun relativeToSunDegrees(qiblaBearingDegrees: Double, sunAzimuthDegrees: Double): Double {
        var diff = (qiblaBearingDegrees - sunAzimuthDegrees) % 360.0
        if (diff > 180.0) diff -= 360.0
        if (diff <= -180.0) diff += 360.0
        return diff
    }

    fun bearingDegrees(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val dLng = Math.toRadians(KAABA_LNG - longitude)
        val y = sin(dLng) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
        val bearing = Math.toDegrees(kotlin.math.atan2(y, x))
        return (bearing + 360.0) % 360.0
    }
}
