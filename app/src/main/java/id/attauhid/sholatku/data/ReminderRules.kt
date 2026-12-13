package id.attauhid.sholatku.data

/**
 * Aturan murni pengingat v1.5 — tanpa Android agar dapat diuji di JVM:
 * mode suara adzan, jeda iqamah, batas tunda (snooze), dan ringkasan qadha.
 */

/** Pilihan bunyi panjang (adzan) yang dikelola [id.attauhid.sholatku.alarm.AdhanService]. */
enum class AdzanMode(val label: String, val description: String) {
    OFF("Mati", "Hanya bunyi notifikasi singkat"),
    FAJR_ONLY("Hanya Subuh", "Adzan panjang khusus Subuh; waktu lain bunyi singkat"),
    ALL_WAJIB("Semua waktu wajib", "Adzan panjang pada kelima waktu wajib"),
}

object AudioRules {
    /**
     * Apakah pengingat ini membunyikan adzan panjang (bukan sekadar ding
     * notifikasi)? Hanya untuk shalat wajib; sunnah & persiapan tidak pernah.
     */
    fun playsAdzan(mode: AdzanMode, kind: ReminderKind, prayerKind: PrayerKind?): Boolean {
        if (kind != ReminderKind.WAJIB || prayerKind == null) return false
        if (prayerKind == PrayerKind.SUNRISE || prayerKind == PrayerKind.IMSAK) return false
        return when (mode) {
            AdzanMode.OFF -> false
            AdzanMode.FAJR_ONLY -> prayerKind == PrayerKind.FAJR
            AdzanMode.ALL_WAJIB -> true
        }
    }

    /** Master sakelar suara tetap berlaku di atas mode adzan. */
    fun shouldPlaySound(soundEnabled: Boolean): Boolean = soundEnabled
}

/** Jeda adzan → iqamah per waktu wajib (menit, default mengikuti kelaziman masjid). */
object IqamahTiming {
    val DEFAULTS: Map<PrayerKind, Int> = mapOf(
        PrayerKind.FAJR to 15,
        PrayerKind.DHUHR to 10,
        PrayerKind.ASR to 10,
        PrayerKind.MAGHRIB to 5,
        PrayerKind.ISHA to 10,
    )

    val OPTIONS: List<Int> = listOf(5, 10, 15, 20)

    fun defaultFor(kind: PrayerKind): Int = DEFAULTS[kind] ?: 10

    fun iqamahMillis(prayerAt: Long, minutes: Int): Long =
        prayerAt + minutes.coerceIn(0, 60) * 60_000L

    /** Hitung mundur iqamah berikut; null bila sudah lewat. */
    fun nextIqamah(prayerAt: Long, minutes: Int, now: Long): Long? =
        iqamahMillis(prayerAt, minutes).takeIf { it > now }
}

/** Tunda notifikasi dari tombol “Tunda 10 menit”. */
object SnoozeRules {
    const val SNOOZE_MINUTES = 10
    const val MAX_SNOOZES = 3

    fun canSnooze(snoozeCount: Int): Boolean = snoozeCount in 0 until MAX_SNOOZES

    fun nextTrigger(triggerMillis: Long, snoozeCount: Int): Long =
        triggerMillis + SNOOZE_MINUTES * 60_000L * (snoozeCount + 1)
}

/**
 * Ringkasan qadha dari himpunan kunci “hari|JENIS” (format sama dengan
 * ProgressStore). Qadha hanya dihitung untuk shalat yang ditandai terlewat
 * oleh pengguna sendiri — aplikasi tidak pernah menandai otomatis.
 */
object QadhaRules {
    fun parseKey(key: String): Pair<String, PrayerKind>? {
        val parts = key.split("|", limit = 2)
        if (parts.size != 2) return null
        val kind = runCatching { PrayerKind.valueOf(parts[1]) }.getOrNull() ?: return null
        return parts[0] to kind
    }

    /** Entri terlewat yang belum di-qadha, terurut tanggal lalu urutan waktu shalat. */
    fun pendingEntries(
        missedKeys: Set<String>,
        qadhaDoneKeys: Set<String>,
        kinds: List<PrayerKind>,
    ): List<Pair<String, PrayerKind>> =
        missedKeys.asSequence()
            .filter { it !in qadhaDoneKeys }
            .mapNotNull { parseKey(it) }
            .filter { it.second in kinds }
            .sortedWith(compareBy({ it.first }, { kinds.indexOf(it.second) }))
            .toList()

    /** Jumlah belum qadha per jenis shalat (hanya jenis dengan sisa > 0). */
    fun pendingCounts(
        missedKeys: Set<String>,
        qadhaDoneKeys: Set<String>,
        kinds: List<PrayerKind>,
    ): Map<PrayerKind, Int> =
        pendingEntries(missedKeys, qadhaDoneKeys, kinds)
            .groupingBy { it.second }
            .eachCount()
}
