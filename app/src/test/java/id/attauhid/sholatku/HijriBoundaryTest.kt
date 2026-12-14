package id.attauhid.sholatku

import id.attauhid.sholatku.data.IslamicCalendar
import id.attauhid.sholatku.data.PrayerCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/**
 * Batas hari: tanggal Hijriah masuk hari baru saat Maghrib (matahari
 * terbenam), sedangkan tanggal Masehi berganti tengah malam. Pemetaan
 * per jam ini meniru persis cara label Beranda menghitungnya dari Maghrib
 * asli kalkulator (tanpa ikhtiyat).
 */
class HijriBoundaryTest {
    private val tz = TimeZone.getTimeZone("Asia/Jakarta")

    private fun at(day: Int, hour: Int, minute: Int): Long {
        val c = Calendar.getInstance(tz)
        c.set(2024, Calendar.MARCH, day, hour, minute, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    /** Matahari terbenam 11/12 Maret 2024 dari kalkulator, tanpa ikhtiyat. */
    private fun sunset(day: Int): Long =
        PrayerCalculator.compute(at(day, 0, 0), -6.2088, 106.8456, tz, ikhtiyatMinutes = 0).maghrib

    private fun fajr(day: Int): Long =
        PrayerCalculator.compute(at(day, 0, 0), -6.2088, 106.8456, tz, ikhtiyatMinutes = 0).fajr

    private fun h(day: Int): String =
        IslamicCalendar.fromGregorian(at(day, 12, 0), tz).toString()

    @Test
    fun label_hijriah_berganti_saat_maghrib_bukan_tengah_malam() {
        val maghrib11 = sunset(11)
        val maghrib12 = sunset(12)

        // Siang 11 Mar: Hijriah 11 Mar; sesaat sebelum Maghrib masih sama.
        assertEquals(h(11), IslamicCalendar.islamicDateAt(at(11, 12, 0), tz, maghrib11).toString())
        assertEquals(h(11), IslamicCalendar.islamicDateAt(maghrib11 - 60_000, tz, maghrib11).toString())
        // Tepat Maghrib: sudah hari Hijriah berikutnya.
        assertEquals(h(12), IslamicCalendar.islamicDateAt(maghrib11, tz, maghrib11).toString())
        // Malam 11 Mar 23:59: tetap Hijriah 12 Mar (belum tengah malam Masehi).
        assertEquals(h(12), IslamicCalendar.islamicDateAt(at(11, 23, 59), tz, maghrib11).toString())
        // Lewat tengah malam 12 Mar 00:30: Hijriah TIDAK berubah.
        assertEquals(h(12), IslamicCalendar.islamicDateAt(at(12, 0, 30), tz, maghrib12).toString())
        // Siang 12 Mar tetap Hijriah 12 Mar; setelah Maghrib 12 Mar -> 13 Mar.
        assertEquals(h(12), IslamicCalendar.islamicDateAt(at(12, 12, 0), tz, maghrib12).toString())
        assertEquals(h(13), IslamicCalendar.islamicDateAt(maghrib12 + 60_000, tz, maghrib12).toString())
    }

    @Test
    fun malam_ini_tidak_meleset_setelah_tengah_malam() {
        val maghrib11 = sunset(11)
        val maghrib12 = sunset(12)
        val fajr12 = fajr(12)

        // Siang 11 Mar: malam yang akan datang = Hijriah 12 Mar.
        assertEquals(
            h(12),
            IslamicCalendar.tonightIslamicDate(at(11, 12, 0), tz, maghrib11, at(11, 4, 40)).toString(),
        )
        // Malam 11 Mar setelah Maghrib: Hijriah 12 Mar.
        assertEquals(
            h(12),
            IslamicCalendar.tonightIslamicDate(at(11, 20, 0), tz, maghrib11, at(11, 4, 40)).toString(),
        )
        // Dini hari 12 Mar 01:00 (setelah tengah malam, sebelum Subuh):
        // malam yang sedang berjalan tetap Hijriah 12 Mar — bukan 13 Mar.
        assertEquals(
            h(12),
            IslamicCalendar.tonightIslamicDate(at(12, 1, 0), tz, maghrib12, fajr12).toString(),
        )
        // Siang 12 Mar: malam nanti Hijriah 13 Mar.
        assertEquals(
            h(13),
            IslamicCalendar.tonightIslamicDate(at(12, 12, 0), tz, maghrib12, fajr12).toString(),
        )
    }
}
