package id.attauhid.sholatku.alarm

import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.PrayerTimes

/** Jendela khusyuk untuk satu shalat wajib: [start] sebelum, [end] sesudah waktu wajib. */
data class KhusyukWindow(
    val label: String,
    val prayerAt: Long,
    val start: Long,
    val end: Long,
)

/**
 * Aturan murni Mode Khusyuk.
 *
 * Mode Khusyuk tidak pernah membisukan pengingat shalat wajib. Selama sesi
 * khusyuk aktif, yang dibisukan hanya pengingat bukan-wajib (sunnah &
 * persiapan) pada aplikasi ini; gangguan aplikasi lain hanya bisa disenyapkan
 * lewat DND prioritas sistem bila pengguna memberi akses kebijakan notifikasi.
 */
object KhusyukRules {

    fun windowsForDay(
        times: PrayerTimes,
        beforeMinutes: Int,
        afterMinutes: Int,
        isFriday: Boolean,
    ): List<KhusyukWindow> {
        val wajib = listOf(
            PrayerKind.FAJR to times.fajr,
            PrayerKind.DHUHR to times.dhuhr,
            PrayerKind.ASR to times.asr,
            PrayerKind.MAGHRIB to times.maghrib,
            PrayerKind.ISHA to times.isha,
        )
        return wajib.map { (kind, at) ->
            val label = if (kind == PrayerKind.DHUHR && isFriday) "Jumat" else kind.label
            KhusyukWindow(
                label = label,
                prayerAt = at,
                start = at - beforeMinutes.coerceAtLeast(0) * 60_000L,
                end = at + afterMinutes.coerceAtLeast(0) * 60_000L,
            )
        }
    }

    fun activeWindow(windows: List<KhusyukWindow>, now: Long): KhusyukWindow? =
        windows.firstOrNull { now in it.start until it.end }

    /**
     * Sesi manual “mulai sekarang”: berakhir setelah shalat wajib berikutnya
     * (+ [afterMinutes]). [prayers] harus urut waktu dan mencakup besok bila
     * hari ini sudah lewat Isya.
     */
    fun manualSession(prayers: List<Pair<String, Long>>, now: Long, afterMinutes: Int): Pair<String, Long>? {
        val next = prayers.firstOrNull { it.second > now } ?: return null
        return next.first to (next.second + afterMinutes.coerceAtLeast(0) * 60_000L)
    }

    /**
     * Selama khusyuk aktif, pengingat bukan-wajib dibisukan oleh aplikasi ini
     * (notifikasi tetap tampil senyap). Pengingat wajib tidak pernah dibisukan.
     */
    fun shouldSuppressReminder(kindExtra: String?, reminderId: String, khusyukActive: Boolean): Boolean {
        if (!khusyukActive) return false
        val isWajib = if (!kindExtra.isNullOrBlank()) {
            kindExtra == "WAJIB"
        } else {
            reminderId.startsWith("wajib_")
        }
        return !isWajib
    }
}
