package id.attauhid.sholatku.data

import java.time.Instant
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/** Metode perhitungan yang umum dipakai. Default aplikasi: Kemenag RI. */
enum class CalculationMethod(
    val label: String,
    val description: String,
    /** Sudut fajar shadiq di bawah ufuk (derajat, positif). */
    val fajrAngle: Double,
    /** Sudut hilangnya syafaq untuk Isya. Null bila memakai interval menit setelah Maghrib (Ummul Qura). */
    val ishaAngle: Double?,
    val ishaIntervalMinutes: Int? = null,
    val ishaIntervalRamadanMinutes: Int? = null,
) {
    KEMENAG(
        "Kemenag RI",
        "Subuh -20°, Isya -18° (dipakai Bimas Islam Kemenag)",
        20.0, 18.0
    ),
    MWL(
        "Muslim World League",
        "Subuh -18°, Isya -17°",
        18.0, 17.0
    ),
    ISNA(
        "ISNA (Amerika Utara)",
        "Subuh -15°, Isya -15°",
        15.0, 15.0
    ),
    MAKKAH(
        "Ummul Qura, Makkah",
        "Subuh -18,5°, Isya 90 menit setelah Maghrib",
        18.5, null, 90, 90
    ),
    EGYPT(
        "Mesir",
        "Subuh -19,5°, Isya -17,5°",
        19.5, 17.5
    ),
    KARACHI(
        "Karachi (Hanafi)",
        "Subuh -18°, Isya -18°",
        18.0, 18.0
    ),
}

/**
 * Aturan lintang tinggi: dipakai hanya bila sudut fajar/isya tidak tercapai
 * (siang sangat panjang di musim panas lintang tinggi). ANGLE_BASED adalah
 * perilaku lama aplikasi (sebagian sudut ÷ 60 dari malam).
 */
enum class HighLatitudeRule(
    val label: String,
    val description: String,
) {
    ANGLE_BASED(
        "Angle Based",
        "Subuh/Isya dari sebagian sudut malam (bawaan lama)",
    ),
    MIDDLE_OF_NIGHT(
        "Middle of the Night",
        "Subuh & Isya di tengah malam (Maghrib→Syuruq berikutnya)",
    ),
    ONE_SEVENTH(
        "One Seventh",
        "Subuh sepertujuh malam sebelum Syuruq; Isya sepertujuh malam setelah Maghrib",
    ),
}

enum class Madhab(val label: String, val asrFactor: Double, val description: String) {
    SHAFII("Syafi'i", 1.0, "Bayangan benda = tinggi benda + bayangan saat tengah hari (mayoritas mazhab & Kemenag)"),
    HANAFI("Hanafi", 2.0, "Bayangan benda = 2× tinggi benda + bayangan saat tengah hari"),
}

data class PrayerTimes(
    /** Epoch millis untuk tiap waktu (detik sudah dinolkan). */
    val fajr: Long,
    val sunrise: Long,
    val dhuhr: Long,
    val asr: Long,
    val maghrib: Long,
    val isha: Long,
    val imsak: Long,
) {
    fun millisOf(kind: PrayerKind): Long = when (kind) {
        PrayerKind.FAJR -> fajr
        PrayerKind.SUNRISE -> sunrise
        PrayerKind.DHUHR -> dhuhr
        PrayerKind.ASR -> asr
        PrayerKind.MAGHRIB -> maghrib
        PrayerKind.ISHA -> isha
        PrayerKind.IMSAK -> imsak
    }
}

enum class PrayerKind(val label: String, val arabic: String, val rakaat: Int) {
    FAJR("Subuh", "الفجر", 2),
    SUNRISE("Syuruq (Terbit)", "الشروق", 0),
    DHUHR("Dzuhur", "الظهر", 4),
    ASR("Ashar", "العصر", 4),
    MAGHRIB("Maghrib", "المغرب", 3),
    ISHA("Isya", "العشاء", 4),
    IMSAK("Imsak", "الإمساك", 0),
}

/**
 * Hisab waktu sholat berbasis posisi matahari (posisi matahari presisi-rendah
 * Meeus — deklinasi & equation of time dievaluasi pada perkiraan jam tiap
 * sholat, lalu sudut jam dihitung dari ketinggian matahari; terverifikasi
 * terhadap jadwal Kemenag Jakarta & Ummul Qura Makkah dalam ±2 menit).
 *
 * Ketelitian: umumnya dalam 1–3 menit dibanding jadwal resmi untuk Indonesia
 * bila parameter metode sama. Selisih kecil dapat muncul dari ikhtiyat,
 * ketinggian tempat, dan pembulatan — lihat catatan di layar Pengaturan.
 */
object PrayerCalculator {

    fun compute(
        dateMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone,
        method: CalculationMethod = CalculationMethod.KEMENAG,
        madhab: Madhab = Madhab.SHAFII,
        /** Ikhtiyat Kemenag: tambah menit untuk waktu wajib (tidak untuk Syuruq). */
        ikhtiyatMinutes: Int = 2,
        /** Koreksi tanggal Hijriah tabular ±2 hari (interval Ramadhan Ummul Qura). */
        hijriCorrectionDays: Int = 0,
        /** Aturan lintang tinggi bila sudut tak tercapai. */
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
    ): PrayerTimes {
        require(latitude in -90.0..90.0) { "Latitude di luar rentang" }
        require(longitude in -180.0..180.0) { "Longitude di luar rentang" }

        val day = Calendar.getInstance(timeZone).apply {
            timeInMillis = dateMillis
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val dayStart = day.timeInMillis
        val latRad = Math.toRadians(latitude)

        // Konversi menit-dinding dari tengah malam lokal ke instan secara
        // benar pada hari DST (offset berubah di tengah hari): menit selalu
        // ditafsirkan sebagai waktu dinding, bukan elapsed sejak tengah malam.
        val zoneId = timeZone.toZoneId()
        val localDate = Instant.ofEpochMilli(dayStart).atZone(zoneId).toLocalDate()
        fun instantForLocalMinutes(localMinutes: Double): Long {
            val seconds = (localMinutes * 60.0).toLong()
            return localDate.atStartOfDay().plusSeconds(seconds).atZone(zoneId)
                .toInstant().toEpochMilli()
        }
        fun offsetMinutesAtLocal(localMinutes: Double): Double =
            (timeZone.getOffset(instantForLocalMinutes(localMinutes)) / 60000).toDouble()

        // --- fungsi sudut jam untuk ketinggian matahari tertentu (derajat) ---
        fun hourAngleMinutes(altitudeDeg: Double, declRad: Double): Double? {
            val zenithRad = Math.toRadians(90.0 - altitudeDeg)
            val cosH = (cos(zenithRad) / (cos(latRad) * cos(declRad))) - tan(latRad) * tan(declRad)
            if (cosH < -1.0 || cosH > 1.0) return null
            return Math.toDegrees(acos(cosH)) * 4.0 // 1 derajat sudut jam = 4 menit
        }

        /** Transit (matahari kulminasi) dalam menit dari tengah malam lokal. */
        fun solarNoonMinutes(declAndEoT: Pair<Double, Double>, localMinutesForOffset: Double = 720.0): Double {
            val eqTimeMinutes = declAndEoT.second
            return 720.0 - eqTimeMinutes - 4.0 * longitude + offsetMinutesAtLocal(localMinutesForOffset)
        }

        fun sunParamsAt(localMinutesOfDay: Double): Pair<Double, Double> =
            sunDeclinationAndEquationOfTime(instantForLocalMinutes(localMinutesOfDay))

        // Iterasi dua kali: perkiraan awal tengah hari, lalu perkiraan tiap sholat.
        var noon = solarNoonMinutes(sunParamsAt(720.0), 720.0)

        fun timeForAltitude(altitudeDeg: Double, afterNoon: Boolean, initialGuess: Double): Double? {
            var guess = initialGuess
            repeat(2) {
                val (decl, _) = sunParamsAt(guess)
                val n = solarNoonMinutes(sunParamsAt(guess), guess)
                val half = hourAngleMinutes(altitudeDeg, decl) ?: return null
                guess = if (afterNoon) n + half else n - half
            }
            return guess
        }

        // Syuruq/Maghrib: piringan atas matahari di ufuk ditambah refraksi => altitude -0.833°
        val sunriseMin = timeForAltitude(-0.833, false, noon - 360.0)
        val sunsetMin = timeForAltitude(-0.833, true, noon + 360.0)
        noon = solarNoonMinutes(sunParamsAt(noon), noon)

        val fajrMinRaw = timeForAltitude(-method.fajrAngle, false, noon - 420.0)
        val ishaAngle = method.ishaAngle
        val ishaMinRaw = if (ishaAngle != null) {
            timeForAltitude(-ishaAngle, true, noon + 420.0)
        } else null

        val asrAltitudeDeg: Double = run {
            val (decl, _) = sunParamsAt(noon)
            val shadow = madhab.asrFactor + tan(kotlin.math.abs(latRad - decl))
            Math.toDegrees(atan(1.0 / shadow))
        }
        val asrMin = timeForAltitude(asrAltitudeDeg, true, noon + 240.0) ?: (noon + 240.0)

        // ----- Penyesuaian lintang tinggi (angle-based) bila sudut tidak tercapai -----
        val sunriseFinal = sunriseMin ?: (noon - 360.0)
        val sunsetFinal = sunsetMin ?: (noon + 360.0)
        val nightMinutes = (sunriseFinal + 1440.0) - sunsetFinal

        var fajrMin = fajrMinRaw
        if (fajrMin == null) {
            fajrMin = highLatitudeFajrMin(
                highLatitudeRule, sunriseFinal, nightMinutes, method.fajrAngle,
            )
        }
        var ishaMin = ishaMinRaw
        if (method.ishaIntervalMinutes != null) {
            // Isya berada pada malam setelah Maghrib: yang berlaku adalah tanggal
            // Islam yang dimulai Maghrib hari ini (mis. malam pertama Ramadhan
            // sudah memakai interval Ramadhan).
            val hijri = IslamicCalendar.islamicDateOnNightOf(day.timeInMillis, timeZone, hijriCorrectionDays)
            val interval = if (hijri.month == 9 && method.ishaIntervalRamadanMinutes != null)
                method.ishaIntervalRamadanMinutes else method.ishaIntervalMinutes
            ishaMin = sunsetFinal + interval
        } else if (ishaMin == null && ishaAngle != null) {
            ishaMin = highLatitudeIshaMin(
                highLatitudeRule, sunsetFinal, nightMinutes, ishaAngle,
            )
        }
        if (ishaMin == null) ishaMin = sunsetFinal + 90.0

        fun toMillis(minutesOfDay: Double, addIkhtiyat: Boolean): Long {
            val m = minutesOfDay + if (addIkhtiyat) ikhtiyatMinutes else 0
            val rounded = floor(m + 0.5).toLong() // bulatkan ke menit terdekat
            return instantForLocalMinutes(rounded.toDouble())
        }

        val fajr = toMillis(fajrMin, true)
        return PrayerTimes(
            fajr = fajr,
            // Ikhtiyat untuk Syuruq diterapkan ke arah sebaliknya (dikurangi),
            // sebagaimana jadwal resmi Kemenag: batas akhir Subuh didahulukan.
            sunrise = toMillis(sunriseFinal, false) - ikhtiyatMinutes * 60000L,
            dhuhr = toMillis(noon, true),
            asr = toMillis(asrMin, true),
            maghrib = toMillis(sunsetFinal, true),
            isha = toMillis(ishaMin, true),
            imsak = fajr - 10 * 60000L,
        )
    }

    /**
     * Deklinasi matahari (radian) & equation of time (menit) — algoritma
     * posisi matahari presisi-rendah Jean Meeus (Astronomical Algorithms).
     * eqTime = waktu matahari hakiki − waktu rata-rata = 4·(bujur rata-rata − RA).
     */
    private fun sunDeclinationAndEquationOfTime(utcMillis: Long): Pair<Double, Double> {
        val jd = utcMillis / 86400000.0 + 2440587.5
        val t = (jd - 2451545.0) / 36525.0

        fun norm360(x: Double): Double {
            var r = x % 360.0
            if (r < 0) r += 360.0
            return r
        }
        fun sinD(deg: Double) = sin(Math.toRadians(deg))
        fun cosD(deg: Double) = cos(Math.toRadians(deg))

        val meanLongitude = norm360(280.46646 + t * (36000.76983 + 0.0003032 * t))
        val meanAnomalyDeg = 357.52911 + t * (35999.05029 - 0.0001537 * t)
        val equationOfCenter = sinD(meanAnomalyDeg) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
            sinD(2 * meanAnomalyDeg) * (0.019993 - 0.000101 * t) +
            sinD(3 * meanAnomalyDeg) * 0.000289
        val trueLongitude = meanLongitude + equationOfCenter
        val omegaDeg = 125.04 - 1934.136 * t
        val apparentLongitude = trueLongitude - 0.00569 - 0.00478 * sinD(omegaDeg)

        val meanObliquity = 23.0 + (26.0 + (21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60.0) / 60.0
        val correctedObliquity = meanObliquity + 0.00256 * cosD(omegaDeg)

        val declRad = kotlin.math.asin(sinD(correctedObliquity) * sinD(apparentLongitude))
        val rightAscensionDeg = norm360(
            Math.toDegrees(kotlin.math.atan2(
                cosD(correctedObliquity) * sinD(apparentLongitude),
                cosD(apparentLongitude)
            ))
        )
        var diff = (meanLongitude - rightAscensionDeg) % 360.0
        if (diff > 180.0) diff -= 360.0
        if (diff < -180.0) diff += 360.0
        val eqTimeMinutes = diff * 4.0
        return declRad to eqTimeMinutes
    }

    /** Posisi matahari hakiki: azimut dari utara sejati (searah jarum jam) & ketinggian (altitude), derajat. */
    data class SunPosition(val azimuthDegrees: Double, val altitudeDegrees: Double)

    /**
     * Azimut & altitude matahari pada suatu instan untuk lokasi tertentu.
     * Sudut jam dihitung dari waktu matahari hakiki (equation of time +
     * bujur + offset zona, sama seperti solar noon di [compute]); konversi
     * ekuator→langit memakai komponen East/North/Up:
     * E = −cos δ·sin H, N = sin δ·cos φ − cos δ·cos H·sin φ, U = sin δ·sin φ + cos δ·cos H·cos φ.
     */
    fun sunPosition(epochMillis: Long, latitude: Double, longitude: Double, timeZone: TimeZone): SunPosition {
        val (declRad, eqTimeMinutes) = sunDeclinationAndEquationOfTime(epochMillis)
        val tzOffsetMinutes = (timeZone.getOffset(epochMillis) / 60000).toDouble()
        val solarNoonMinutes = 720.0 - eqTimeMinutes - 4.0 * longitude + tzOffsetMinutes

        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
        val localMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60.0 +
            cal.get(Calendar.MINUTE) +
            cal.get(Calendar.SECOND) / 60.0 +
            cal.get(Calendar.MILLISECOND) / 60000.0
        val hourAngleRad = Math.toRadians((localMinutes - solarNoonMinutes) / 4.0)

        val latRad = Math.toRadians(latitude)
        val east = -cos(declRad) * sin(hourAngleRad)
        val north = sin(declRad) * cos(latRad) - cos(declRad) * cos(hourAngleRad) * sin(latRad)
        val up = sin(declRad) * sin(latRad) + cos(declRad) * cos(hourAngleRad) * cos(latRad)

        val azimuth = ((Math.toDegrees(kotlin.math.atan2(east, north)) + 360.0) % 360.0)
        val altitude = Math.toDegrees(kotlin.math.asin(up.coerceIn(-1.0, 1.0)))
        return SunPosition(azimuthDegrees = azimuth, altitudeDegrees = altitude)
    }

    /** Awal sepertiga malam terakhir: sepertiga terakhir dari rentang Maghrib → Subuh berikutnya. */
    fun lastThirdOfNightStart(today: PrayerTimes, tomorrowFajr: Long): Long {
        val night = tomorrowFajr - today.maghrib
        return tomorrowFajr - night / 3
    }

    /**
     * Subuh cadangan lintang tinggi (menit dari tengah malam lokal hari itu):
     * [sunriseMin] adalah Syuruq hari itu, [nightMinutes] panjang malam
     * Maghrib→Syuruq berikutnya. Murni agar dapat diuji.
     */
    fun highLatitudeFajrMin(
        rule: HighLatitudeRule,
        sunriseMin: Double,
        nightMinutes: Double,
        fajrAngle: Double,
    ): Double = when (rule) {
        HighLatitudeRule.ANGLE_BASED -> sunriseMin - (fajrAngle / 60.0) * nightMinutes
        HighLatitudeRule.MIDDLE_OF_NIGHT -> sunriseMin - nightMinutes / 2.0
        HighLatitudeRule.ONE_SEVENTH -> sunriseMin - nightMinutes / 7.0
    }

    /** Isya cadangan lintang tinggi (menit dari tengah malam): [sunsetMin] = Maghrib hari itu. */
    fun highLatitudeIshaMin(
        rule: HighLatitudeRule,
        sunsetMin: Double,
        nightMinutes: Double,
        ishaAngle: Double,
    ): Double = when (rule) {
        HighLatitudeRule.ANGLE_BASED -> sunsetMin + (ishaAngle / 60.0) * nightMinutes
        HighLatitudeRule.MIDDLE_OF_NIGHT -> sunsetMin + nightMinutes / 2.0
        HighLatitudeRule.ONE_SEVENTH -> sunsetMin + nightMinutes / 7.0
    }

    /**
     * Terapkan offset per waktu (menit) yang diatur pengguna untuk mengikuti
     * jadwal masjid setempat. Hanya lima waktu wajib yang digeser; Syuruq
     * tetap, dan Imsak ikut bergeser bersama Subuh agar selisih 10 menitnya
     * terjaga. Nilai dijepit ke ±30 menit agar tidak merusak urutan waktu.
     */
    fun applyOffsets(times: PrayerTimes, offsets: Map<PrayerKind, Int>): PrayerTimes {
        if (offsets.isEmpty()) return times
        fun shift(at: Long, kind: PrayerKind): Long {
            val deltaMillis = offsets[kind]?.coerceIn(-30, 30)?.toLong()?.times(60_000L) ?: 0L
            return at + deltaMillis
        }
        val fajr = shift(times.fajr, PrayerKind.FAJR)
        return times.copy(
            fajr = fajr,
            dhuhr = shift(times.dhuhr, PrayerKind.DHUHR),
            asr = shift(times.asr, PrayerKind.ASR),
            maghrib = shift(times.maghrib, PrayerKind.MAGHRIB),
            isha = shift(times.isha, PrayerKind.ISHA),
            imsak = fajr - 10 * 60_000L,
        )
    }
}
