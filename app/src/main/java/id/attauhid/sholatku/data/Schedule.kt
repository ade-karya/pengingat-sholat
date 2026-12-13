package id.attauhid.sholatku.data

import java.util.Calendar
import java.util.TimeZone

enum class ReminderKind { WAJIB, SUNNAH, PRE_WAJIB }

/**
 * Waktu pengingat shalat rawatib qabliyah.
 *
 * Qabliyah (rawatib sebelum) baru boleh — dan baru masuk waktunya — setelah
 * waktu shalat wajibnya tiba, yaitu setelah adzan dan sebelum shalat fardhu.
 * Karena itu pengingat dijadwalkan beberapa menit SETELAH masuk waktu wajib,
 * bukan sebelum waktu masuk. Jeda Maghrib dibuat lebih singkat karena jendela
 * antara adzan dan iqamah Maghrib memang pendek.
 */
object QabliyahTiming {
    const val DEFAULT_MINUTES_AFTER = 5
    const val MAGHRIB_MINUTES_AFTER = 2

    fun triggerMillis(prayerAt: Long, kind: PrayerKind): Long {
        val minutes = if (kind == PrayerKind.MAGHRIB) MAGHRIB_MINUTES_AFTER else DEFAULT_MINUTES_AFTER
        return prayerAt + minutes * 60_000L
    }
}

/**
 * Waktu pengingat Tahajjud.
 *
 * Pilihan pengguna disimpan sebagai selisih menit dari **awal sepertiga malam
 * terakhir** yang dihitung ulang setiap malam dari Maghrib→Subuh lokasi.
 * Dengan begitu pilihan ikut bergeser ketika panjang malam berubah, bukan
 * terpaku pada jam dinding yang sama sepanjang tahun.
 */
object TahajjudTiming {
    /** Pilihan yang ditampilkan di UI: awal sepertiga, lalu tiap 30 menit. */
    val offsetOptionsMinutes = listOf(0, 30, 60, 90)

    /** Jangan sampai alarm menabrak waktu Subuh; sisakan jeda 10 menit. */
    const val BEFORE_FAJR_GUARD_MINUTES = 10

    fun triggerMillis(lastThirdStart: Long, fajr: Long, offsetMinutes: Int): Long? {
        val at = lastThirdStart + offsetMinutes.coerceAtLeast(0) * 60_000L
        return if (at <= fajr - BEFORE_FAJR_GUARD_MINUTES * 60_000L) at else null
    }
}

data class Reminder(
    val id: String,
    val title: String,
    val body: String,
    val triggerMillis: Long,
    val kind: ReminderKind,
    /** Untuk notifikasi: teks dalil singkat / keutamaan. */
    val note: String,
    /** ID lama (sufiks epoch); hanya untuk membatalkan alarm yang terjadwal sebelum perbaikan. */
    val legacyId: String = id,
    /** Jenis shalat terkait (untuk aksi “Sudah shalat” & adzan); null bila tidak jelas. */
    val prayerKind: PrayerKind? = null,
    /** Kunci hari jurnal (yyyy-MM-dd) tanggal pengingat ini, untuk aksi notifikasi. */
    val dayKey: String = "",
    /** Pengingat uji dari tombol “Tes alarm” — tanpa aksi jurnal. */
    val isTest: Boolean = false,
) {
    /**
     * Request code stabil dari ID saja (tanpa [triggerMillis]) agar alarm lama
     * tetap dapat dibatalkan saat kota/metode/ikhtiyat/pre-reminder berubah.
     */
    val requestCode: Int get() = stableRequestCode(id)

    /** Request code formula lama (ID + trigger), untuk membersihkan alarm lama sekali migrasi. */
    val legacyRequestCode: Int get() = stableRequestCode("$legacyId|$triggerMillis")

    companion object {
        internal fun stableRequestCode(value: String): Int =
            kotlin.math.abs(value.hashCode().toLong()).let { (it % 1_000_000_000L).toInt() }
    }
}

/**
 * Membangun daftar pengingat untuk satu tanggal (menurut zona waktu lokasi).
 * [forceIncludeAll] dipakai scheduler untuk membatalkan semua alarm yang mungkin
 * pernah dijadwalkan, apa pun toggle saat ini.
 */
object ScheduleBuilder {

    fun dayStartMillis(millis: Long, store: SettingsStore): Long {
        val cal = Calendar.getInstance(store.timeZone).apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Tambah/kurang hari secara kalender di zona waktu [timeZone]. Jangan
     * memakai ±86.400.000 ms: hari DST berdurasi 23/25 jam sehingga tanggal
     * bisa terlewat atau terduplikasi.
     */
    fun addDaysMillis(millis: Long, days: Int, timeZone: TimeZone): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = millis
            add(Calendar.DAY_OF_MONTH, days)
        }
        return cal.timeInMillis
    }

    /**
     * Pre-reminder selalu dibangun pada mode [forceIncludeAll] (untuk
     * pembatalan), apa pun menit pre-reminder saat ini; pada mode normal hanya
     * bila pengguna mengaktifkannya.
     */
    internal fun includePreReminder(forceIncludeAll: Boolean, preReminderMinutes: Int): Boolean =
        forceIncludeAll || preReminderMinutes > 0

    fun buildForDay(
        store: SettingsStore,
        dayMillis: Long,
        forceIncludeAll: Boolean = false,
    ): List<Reminder> {
        val tz = store.timeZone
        val start = dayStartMillis(dayMillis, store)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = start }
        val isFriday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
        val times = store.prayerTimesFor(start)
        // Tarawih dikerjakan setelah Isya, yaitu pada tanggal Islam yang dimulai
        // sejak Maghrib tanggal Masehi ini — bukan tanggal Masehinya sendiri.
        val isRamadan = IslamicCalendar.isRamadanOnNightOf(start, tz, store.hijriCorrectionDays)
        val out = mutableListOf<Reminder>()

        fun wajibEnabled(kind: PrayerKind) = forceIncludeAll || store.isWajibEnabled(kind)
        fun sunnahEnabled(id: String) = forceIncludeAll || store.isSunnahEnabled(id)
        fun dateKey() = ProgressStore.dayKey(start, tz)
        fun legacyDayKey() = (start / 86400000L).toString()

        fun add(
            id: String, title: String, body: String, at: Long, kind: ReminderKind, note: String,
            prayerKind: PrayerKind? = null, isTest: Boolean = false,
        ) {
            out += Reminder(
                id = "${id}_${dateKey()}",
                title = title,
                body = body,
                triggerMillis = at,
                kind = kind,
                note = note,
                legacyId = "${id}_${legacyDayKey()}",
                prayerKind = prayerKind,
                dayKey = dateKey(),
                isTest = isTest,
            )
        }

        // ---------- Wajib ----------
        val wajibNotes = mapOf(
            PrayerKind.FAJR to "QS. An-Nisa' [4]: 103 — shalat ditentukan waktunya. 2 rakaat.",
            PrayerKind.DHUHR to if (isFriday) "QS. An-Nisa' [4]: 103 — Jumat 2 rakaat menggantikan Dzuhur." else "QS. An-Nisa' [4]: 103 — 4 rakaat.",
            PrayerKind.ASR to "QS. Al-Baqarah [2]: 238 — peliharalah shalat wustha. 4 rakaat.",
            PrayerKind.MAGHRIB to "QS. Hud [11]: 114 — permulaan malam. 3 rakaat.",
            PrayerKind.ISHA to "QS. Al-Isra' [17]: 78 — hingga gelap malam. 4 rakaat.",
        )
        val wajibList: List<Pair<PrayerKind, Long>> = listOf(
            PrayerKind.FAJR to times.fajr,
            PrayerKind.DHUHR to times.dhuhr,
            PrayerKind.ASR to times.asr,
            PrayerKind.MAGHRIB to times.maghrib,
            PrayerKind.ISHA to times.isha,
        )
        for ((kind, at) in wajibList) {
            if (!wajibEnabled(kind)) continue
            val title = if (kind == PrayerKind.DHUHR && isFriday) "Waktu Shalat Jumat" else "Waktu Shalat ${kind.label}"
            val body = if (kind == PrayerKind.DHUHR && isFriday) "2 rakaat wajib — dengarkan khutbah dengan khusyuk."
                else "${kind.rakaat} rakaat wajib."
            add(
                "wajib_${kind.name.lowercase()}", title, body, at, ReminderKind.WAJIB,
                wajibNotes[kind] ?: "", prayerKind = kind,
            )
            if (includePreReminder(forceIncludeAll, store.preReminderMinutes)) {
                add(
                    "pre_${kind.name.lowercase()}", "Persiapan Shalat ${if (kind == PrayerKind.DHUHR && isFriday) "Jumat" else kind.label}",
                    "±${store.preReminderMinutes} menit lagi masuk waktu shalat.",
                    at - store.preReminderMinutes * 60000L, ReminderKind.PRE_WAJIB,
                    "Bersiaplah — berwudhu dan menuju tempat shalat.",
                    prayerKind = kind,
                )
            }
        }

        // ---------- Sunnah Rawatib ----------
        fun sunnah(info: SunnahInfo.Info, at: Long, afterPrayer: PrayerKind? = null) {
            val body = if (afterPrayer == null) {
                "${info.rakaatText} • ${info.hukum}"
            } else {
                "${info.rakaatText} • ${info.hukum} • Setelah masuk waktu ${afterPrayer.label}, sebelum shalat fardhu."
            }
            add(
                "sunnah_${info.id}", info.title, body, at, ReminderKind.SUNNAH, info.dalilTitle,
                prayerKind = afterPrayer,
            )
        }

        if (sunnahEnabled("qabliyah_subuh")) {
            sunnah(
                SunnahInfo.qabliyahSubuh,
                QabliyahTiming.triggerMillis(times.fajr, PrayerKind.FAJR),
                afterPrayer = PrayerKind.FAJR,
            )
        }
        if (!isFriday) {
            if (sunnahEnabled("qabliyah_dhuhr")) {
                sunnah(
                    SunnahInfo.qabliyahDhuhr,
                    QabliyahTiming.triggerMillis(times.dhuhr, PrayerKind.DHUHR),
                    afterPrayer = PrayerKind.DHUHR,
                )
            }
            if (sunnahEnabled("badiyah_dhuhr")) sunnah(SunnahInfo.baDiyahDhuhr, times.dhuhr + 5 * 60000L)
        } else {
            if (sunnahEnabled("badiyah_jumat")) sunnah(SunnahInfo.baDiyahJumat, times.dhuhr + 5 * 60000L)
        }
        if (sunnahEnabled("qabliyah_ashar")) {
            sunnah(
                SunnahInfo.qabliyahAshar,
                QabliyahTiming.triggerMillis(times.asr, PrayerKind.ASR),
                afterPrayer = PrayerKind.ASR,
            )
        }
        if (sunnahEnabled("qabliyah_maghrib")) {
            sunnah(
                SunnahInfo.qabliyahMaghrib,
                QabliyahTiming.triggerMillis(times.maghrib, PrayerKind.MAGHRIB),
                afterPrayer = PrayerKind.MAGHRIB,
            )
        }
        if (sunnahEnabled("badiyah_maghrib")) sunnah(SunnahInfo.baDiyahMaghrib, times.maghrib + 5 * 60000L)
        if (sunnahEnabled("badiyah_isya")) sunnah(SunnahInfo.baDiyahIsya, times.isha + 5 * 60000L)

        // ---------- Dhuha ----------
        if (sunnahEnabled("dhuha")) {
            sunnah(SunnahInfo.dhuha, times.sunrise + 20 * 60000L)
        }

        // ---------- Witir (setelah Isya) ----------
        if (sunnahEnabled("witir")) {
            sunnah(SunnahInfo.witir, times.isha + 60 * 60000L)
        }

        // ---------- Tarawih (Ramadhan) ----------
        if (isRamadan && sunnahEnabled("tarawih")) {
            sunnah(SunnahInfo.tarawih, times.isha + 15 * 60000L)
        }

        // ---------- Ramadhan & puasa (v1.6) ----------
        // forceIncludeAll ikut menyertakan pengingat ini agar alarm lama tetap
        // dapat dibatalkan scheduler walau sakelarnya baru dimatikan.
        val hijriToday = IslamicCalendar.fromGregorian(start, tz, store.hijriCorrectionDays)
        val fastingRamadan = hijriToday.month == 9
        if (fastingRamadan && (forceIncludeAll || store.imsakRamadanReminderEnabled)) {
            add(
                "ramadan_imsak", "Imsak — mulai puasa Ramadhan",
                "Tahan dari makan, minum, dan nafsu sejak imsak hingga Maghrib.",
                times.imsak, ReminderKind.SUNNAH,
                "Puasa Ramadhan: perisai dari api neraka (HR. Bukhari 1894).",
                prayerKind = PrayerKind.IMSAK,
            )
        }
        if (fastingRamadan && (forceIncludeAll || store.iftarRamadanReminderEnabled)) {
            add(
                "ramadan_iftar", "Waktu berbuka puasa",
                "Selamat berbuka — dahulukan yang manis dan jangan berlebihan.",
                times.maghrib, ReminderKind.SUNNAH,
                "Orang berpuasa memiliki dua kegembiraan: saat berbuka dan saat bertemu Rabb-nya (Muslim 1151).",
                prayerKind = PrayerKind.MAGHRIB,
            )
        }
        if (isRamadan && (forceIncludeAll || store.laylatulQadrReminderEnabled)) {
            val nightHijri = IslamicCalendar.islamicDateOnNightOf(
                start, tz, store.hijriCorrectionDays,
            )
            if (nightHijri.month == 9 && nightHijri.day >= 21 && nightHijri.day % 2 == 1) {
                add(
                    "laylatul_qadr", "Malam Lailatul Qadr (ganjil)",
                    "Malam ganjil dalam 10 malam terakhir Ramadhan — perbanyak ibadah.",
                    times.isha + 30 * 60000L, ReminderKind.SUNNAH,
                    "Lailatul Qadr lebih baik dari seribu bulan (QS. Al-Qadr [97]: 3).",
                    prayerKind = PrayerKind.ISHA,
                )
            }
        }
        if (!fastingRamadan && (forceIncludeAll || store.fastingDayReminderEnabled)) {
            val fasting = FastingRules.forDay(
                start, tz, store.hijriCorrectionDays,
                store.daudAnchorAt.takeIf { it > 0L },
            )
            if (fasting.suggested) {
                add(
                    "puasa_sunnah_imsak", "Imsak puasa sunnah",
                    "Hari ini dianjurkan berpuasa: " +
                        fasting.reasons.joinToString(" • ") { it.label } + ".",
                    times.imsak, ReminderKind.SUNNAH,
                    "Puasa adalah perisai (HR. Bukhari 1894) — niatkan sejak imsak.",
                    prayerKind = PrayerKind.IMSAK,
                )
            }
        }

        // ---------- Tahajjud (mengikuti awal sepertiga malam terakhir lokasi) ----------
        if (sunnahEnabled("tahajjud")) {
            val lastThirdStart = lastThirdStartFor(store, start)
            val at = TahajjudTiming.triggerMillis(
                lastThirdStart = lastThirdStart,
                fajr = times.fajr,
                offsetMinutes = store.tahajjudOffsetMinutes,
            )
            if (at != null) sunnah(SunnahInfo.tahajjud, at)
        }

        return out.sortedBy { it.triggerMillis }
    }

    /** Mulai sepertiga malam terakhir untuk malam yang berakhir pada Subuh di tanggal [dayMillis]. */
    fun lastThirdStartFor(store: SettingsStore, dayMillis: Long): Long {
        val start = dayStartMillis(dayMillis, store)
        val yesterday = store.prayerTimesFor(addDaysMillis(start, -1, store.timeZone))
        val today = store.prayerTimesFor(start)
        return PrayerCalculator.lastThirdOfNightStart(yesterday, today.fajr)
    }

    fun nextReminder(reminders: List<Reminder>, now: Long): Reminder? =
        reminders.firstOrNull { it.triggerMillis > now }
}
