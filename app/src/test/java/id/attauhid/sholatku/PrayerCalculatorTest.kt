package id.attauhid.sholatku

import id.attauhid.sholatku.data.CalculationMethod
import id.attauhid.sholatku.data.IslamicCalendar
import id.attauhid.sholatku.data.Madhab
import id.attauhid.sholatku.data.PrayerCalculator
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.QabliyahTiming
import id.attauhid.sholatku.data.Qibla
import id.attauhid.sholatku.data.TahajjudTiming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class PrayerCalculatorTest {

    private fun millisAt(tz: TimeZone, year: Int, month1to12: Int, day: Int): Long {
        val c = Calendar.getInstance(tz)
        c.set(year, month1to12 - 1, day, 12, 0, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun fmt(millis: Long, tz: TimeZone): String =
        SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = tz }.format(millis)

    private fun minutesOfDay(s: String): Int {
        val p = s.split(":"); return p[0].toInt() * 60 + p[1].toInt()
    }

    private fun assertWithin(actual: String, expected: String, toleranceMin: Int) {
        val diff = kotlin.math.abs(minutesOfDay(actual) - minutesOfDay(expected))
        assertTrue("Selisih $actual vs $expected = $diff menit (> $toleranceMin)", diff <= toleranceMin)
    }

    @Test
    fun jakartaKemenag_maret2025_masuk_akal() {
        // Jakarta, 1 Maret 2025 — jadwal resmi Kemenag (Bimas Islam):
        // Subuh 04:43, Terbit 05:55, Dzuhur 12:08, Ashar 15:12, Maghrib 18:15, Isya 19:24 (WIB).
        // Toleransi 2 menit (perbedaan koordinat kota & pembulatan).
        val tz = TimeZone.getTimeZone("Asia/Jakarta")
        val t = PrayerCalculator.compute(
            millisAt(tz, 2025, 3, 1), -6.2088, 106.8456, tz,
            CalculationMethod.KEMENAG, Madhab.SHAFII, ikhtiyatMinutes = 2
        )
        println("Jakarta 2025-03-01 Kemenag(+2): Fajr=${fmt(t.fajr, tz)} Sunrise=${fmt(t.sunrise, tz)} Dhuhr=${fmt(t.dhuhr, tz)} Asr=${fmt(t.asr, tz)} Maghrib=${fmt(t.maghrib, tz)} Isha=${fmt(t.isha, tz)}")
        assertWithin(fmt(t.fajr, tz), "04:43", 2)
        assertWithin(fmt(t.sunrise, tz), "05:55", 2)
        assertWithin(fmt(t.dhuhr, tz), "12:08", 2)
        assertWithin(fmt(t.asr, tz), "15:12", 2)
        assertWithin(fmt(t.maghrib, tz), "18:15", 2)
        assertWithin(fmt(t.isha, tz), "19:24", 2)
        assertTrue(t.fajr < t.sunrise && t.sunrise < t.dhuhr && t.dhuhr < t.asr && t.asr < t.maghrib && t.maghrib < t.isha)
        assertEquals(t.fajr - 10 * 60000L, t.imsak)
    }

    @Test
    fun makkah_masuk_akal() {
        // Makkah, 1 Maret 2025 (1 Ramadhan 1446, Ummul Qura resmi):
        // Subuh 05:25, Dzuhur 12:33, Maghrib 18:25, Isya 19:55 (= Maghrib + 90 menit).
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val t = PrayerCalculator.compute(
            millisAt(tz, 2025, 3, 1), 21.4225, 39.8262, tz,
            CalculationMethod.MAKKAH, Madhab.SHAFII, ikhtiyatMinutes = 0
        )
        println("Makkah 2025-03-01 UmmulQura: Fajr=${fmt(t.fajr, tz)} Dhuhr=${fmt(t.dhuhr, tz)} Maghrib=${fmt(t.maghrib, tz)} Isha=${fmt(t.isha, tz)}")
        assertWithin(fmt(t.fajr, tz), "05:25", 2)
        assertWithin(fmt(t.dhuhr, tz), "12:33", 2)
        assertWithin(fmt(t.maghrib, tz), "18:25", 2)
        assertWithin(fmt(t.isha, tz), "19:55", 2)
        assertTrue(t.isha - t.maghrib in 89 * 60000L..91 * 60000L)
    }

    @Test
    fun urutan_waktu_selalu_naik() {
        val tz = TimeZone.getTimeZone("Asia/Jakarta")
        for (day in 1..28 step 7) {
            val t = PrayerCalculator.compute(
                millisAt(tz, 2025, 6, day), -7.7956, 110.3695, tz,
                CalculationMethod.MWL, Madhab.SHAFII, ikhtiyatMinutes = 0
            )
            assertTrue(
                "Yogyakarta Juni day=$day urutan salah: ${t}",
                t.fajr < t.sunrise && t.sunrise < t.dhuhr && t.dhuhr < t.asr && t.asr < t.maghrib && t.maghrib < t.isha
            )
        }
    }

    @Test
    fun hijriTabular_dikenal() {
        val tz = TimeZone.getTimeZone("Asia/Jakarta")
        // 1 Ramadhan 1445 tabular ≈ 11–12 Maret 2024; 1 Muharram 1447 tabular ≈ 26 Juni 2025.
        val ramadan = IslamicCalendar.fromGregorian(millisAt(tz, 2024, 3, 12), tz)
        println("2024-03-12 -> $ramadan")
        assertEquals(9, ramadan.month)
        assertTrue(ramadan.day in 1..2)
        // Kalender tabular: 1 Muharram 1447 jatuh 27 Juni 2025 (penetapan resmi
        // berbasis hisab hakiki/rukyat dapat berbeda 1 hari — 26 Juni 2025).
        val muharram = IslamicCalendar.fromGregorian(millisAt(tz, 2025, 6, 27), tz)
        println("2025-06-27 -> $muharram")
        assertEquals(1, muharram.month)
        assertEquals(1447, muharram.year)
    }

    @Test
    fun hijri_berganti_saat_maghrib_bukan_tengah_malam() {
        val tz = TimeZone.getTimeZone("Asia/Jakarta")
        fun at(day: Int, hour: Int, minute: Int): Long {
            val c = Calendar.getInstance(tz)
            c.set(2024, Calendar.MARCH, day, hour, minute, 0)
            c.set(Calendar.MILLISECOND, 0)
            return c.timeInMillis
        }
        // Maghrib Jakarta kisaran 18:05; batasnya momen itu, bukan 00:00.
        val maghrib = at(11, 18, 5)

        // Siang 11 Maret: tanggal Islam = tanggal Masehi 11 Maret.
        assertEquals(
            IslamicCalendar.fromGregorian(at(11, 12, 0), tz),
            IslamicCalendar.islamicDateAt(at(11, 12, 0), tz, maghrib),
        )
        // Tepat Maghrib 11 Maret: sudah masuk tanggal Islam berikutnya (12 Maret).
        assertEquals(
            IslamicCalendar.fromGregorian(at(12, 12, 0), tz),
            IslamicCalendar.islamicDateAt(at(11, 18, 5), tz, maghrib),
        )
        // Lewat tengah malam (12 Maret 00:30): tetap tanggal yang sama, tidak berubah.
        assertEquals(
            IslamicCalendar.fromGregorian(at(12, 12, 0), tz),
            IslamicCalendar.islamicDateAt(at(12, 0, 30), tz, at(12, 18, 5)),
        )
        // Malam 11 Maret (setelah Isya) memakai tanggal Islam 12 Maret.
        assertEquals(
            IslamicCalendar.fromGregorian(at(12, 12, 0), tz),
            IslamicCalendar.islamicDateOnNightOf(at(11, 0, 0), tz),
        )
    }

    @Test
    fun kiblat_jakarta() {
        // Dari Jakarta kiblat ≈ 295° (barat laut).
        val b = Qibla.bearingDegrees(-6.2088, 106.8456)
        println("Kiblat Jakarta = $b")
        assertTrue(b in 290.0..300.0)
    }

    @Test
    fun qabliyah_dijadwalkan_setelah_masuk_waktu() {
        // Qabliyah (rawatib sebelum) baru masuk waktu setelah waktu wajib tiba,
        // yaitu setelah adzan dan sebelum shalat fardhu — bukan sebelumnya.
        val base = 1_700_000_000_000L
        val delays = mapOf(
            PrayerKind.FAJR to 5,
            PrayerKind.DHUHR to 5,
            PrayerKind.ASR to 5,
            PrayerKind.MAGHRIB to 2,
        )
        for ((kind, minutes) in delays) {
            val at = QabliyahTiming.triggerMillis(base, kind)
            assertTrue("Qabliyah ${kind.label} harus SETELAH masuk waktu", at > base)
            assertEquals(minutes * 60_000L, at - base)
        }
    }

    @Test
    fun tahajjud_mengikuti_awal_sepertiga_malam_lokasi() {
        // Pilihan pengingat adalah selisih dari awal sepertiga malam yang
        // dihitung per malam — bukan jam dinding tetap seperti 03:00.
        val lastThird = 1_700_000_000_000L
        val fajr = lastThird + 3 * 60 * 60_000L
        assertEquals(lastThird, TahajjudTiming.triggerMillis(lastThird, fajr, 0))
        assertEquals(lastThird + 30 * 60_000L, TahajjudTiming.triggerMillis(lastThird, fajr, 30))
        assertEquals(lastThird + 60 * 60_000L, TahajjudTiming.triggerMillis(lastThird, fajr, 60))
        assertEquals(lastThird + 90 * 60_000L, TahajjudTiming.triggerMillis(lastThird, fajr, 90))
    }

    @Test
    fun tahajjud_tidak_melewati_batas_subuh() {
        val lastThird = 1_700_000_000_000L
        // Jendela hanya 45 menit: pilihan +60 menit harus ditolak (guard 10 menit).
        val fajr = lastThird + 45 * 60_000L
        assertEquals(lastThird + 30 * 60_000L, TahajjudTiming.triggerMillis(lastThird, fajr, 30))
        assertNull(TahajjudTiming.triggerMillis(lastThird, fajr, 60))
    }

    @Test
    fun lintang_tinggi_tidak_crash_dan_urutan() {
        val tz = TimeZone.getTimeZone("Europe/London")
        val t = PrayerCalculator.compute(
            millisAt(tz, 2025, 6, 21), 51.5074, -0.1278, tz,
            CalculationMethod.MWL, Madhab.SHAFII, ikhtiyatMinutes = 0
        )
        println("London Juni: Fajr=${fmt(t.fajr, TimeZone.getTimeZone("UTC"))} ...")
        // Cukup memastikan tidak NaN/kacau pada kasus ekstrem musim panas lintang tinggi.
        assertTrue(t.fajr < t.dhuhr && t.dhuhr < t.isha)
    }
}
