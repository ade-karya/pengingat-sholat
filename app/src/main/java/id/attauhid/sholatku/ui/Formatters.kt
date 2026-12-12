package id.attauhid.sholatku.ui

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object Formatters {
    private val localeId = Locale("id", "ID")

    fun time(millis: Long, tz: TimeZone): String =
        SimpleDateFormat("HH:mm", localeId).apply { timeZone = tz }.format(millis)

    fun dateLong(millis: Long, tz: TimeZone): String =
        SimpleDateFormat("EEEE, d MMMM yyyy", localeId).apply { timeZone = tz }.format(millis)

    fun countdown(targetMillis: Long, now: Long): String {
        val diffSec = ((targetMillis - now).coerceAtLeast(0) / 1000L)
        val h = diffSec / 3600
        val m = (diffSec % 3600) / 60
        val s = diffSec % 60
        return if (h > 0) String.format(localeId, "%d jam %02d menit %02d detik", h, m, s)
        else String.format(localeId, "%02d menit %02d detik", m, s)
    }
}
