package id.attauhid.sholatku.data

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Satu baris jadwal sebulan: waktu-waktu satu hari (sudah termasuk offset pengguna). */
data class MonthlyRow(
    val dayStart: Long,
    val hijri: HijriDate,
    val imsak: Long,
    val fajr: Long,
    val sunrise: Long,
    val dhuhr: Long,
    val asr: Long,
    val maghrib: Long,
    val isha: Long,
)

/** Penyusun teks jadwal sebulan untuk dibagikan/disalin (murni). */
object MonthlySchedule {
    fun buildText(title: String, areaLine: String, rows: List<MonthlyRow>, timeZone: TimeZone): String {
        val dateFmt = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id", "ID")).apply {
            this.timeZone = timeZone
        }
        val timeFmt = SimpleDateFormat("HH:mm", Locale("id", "ID")).apply {
            this.timeZone = timeZone
        }
        fun t(at: Long) = timeFmt.format(at)
        val sb = StringBuilder()
        sb.append(title).append('\n')
        if (areaLine.isNotBlank()) sb.append(areaLine).append('\n')
        sb.append("sumber hisab aplikasi Pengingat Sholat — dahulukan jadwal resmi masjid setempat bila berbeda")
        for (row in rows) {
            sb.append('\n')
            sb.append(dateFmt.format(row.dayStart))
            sb.append(" | ").append(row.hijri.toString())
            sb.append(" | Imsak ").append(t(row.imsak))
            sb.append(" | Subuh ").append(t(row.fajr))
            sb.append(" | Syuruq ").append(t(row.sunrise))
            sb.append(" | Dzuhur ").append(t(row.dhuhr))
            sb.append(" | Ashar ").append(t(row.asr))
            sb.append(" | Maghrib ").append(t(row.maghrib))
            sb.append(" | Isya ").append(t(row.isha))
        }
        return sb.toString()
    }
}
