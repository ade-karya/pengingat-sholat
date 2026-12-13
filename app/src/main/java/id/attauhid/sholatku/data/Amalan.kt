package id.attauhid.sholatku.data

import java.util.TimeZone

/**
 * Amalan pendamping harian yang dicatat berdampingan dengan lima shalat wajib.
 *
 * Semua amalan di sini bersifat anjuran (bukan kewajiban tambahan): aplikasi
 * hanya menemani kebiasaan baik, tidak menghukum bila ditinggalkan. Dalil
 * dipilih dari Al-Qur'an dan hadits yang masyhur; perbedaan furu'iyah tetap
 * dikembalikan kepada bimbingan guru dan keyakinan masing-masing.
 */
enum class AmalanGroup(val label: String) {
    SHALAT_SUNNAH("Shalat sunnah"),
    AMAL_HARIAN("Dzikir & amal"),
}

/** Waktu utama pengerjaan — dipakai untuk warna ikon dan urutan tampil. */
enum class AmalanPeriod {
    PAGI,
    SIANG,
    SORE,
    MALAM,
    KAPAN_SAJA,
}

data class Amalan(
    val id: String,
    val title: String,
    val subtitle: String,
    val timing: String,
    val source: String,
    /** Janji/keutamaan dari dalil; bukan imbalan buatan aplikasi. */
    val promise: String,
    val promiseSource: String,
    /** Versi paling kecil yang tetap berarti — pintu masuk dua menit (#4). */
    val twoMinute: String = "",
    val xp: Int,
    val group: AmalanGroup,
    val period: AmalanPeriod,
    /** Hanya ditampilkan pada malam Ramadhan (mis. Tarawih). */
    val ramadanOnly: Boolean = false,
)

object AmalanInfo {
    val rawatib = Amalan(
        id = "rawatib",
        title = "Rawatib 12 rakaat",
        subtitle = "Qabliyah Subuh, qabliyah–ba'diyah Dzuhur, ba'diyah Maghrib dan Isya",
        timing = "Setelah masuk waktu hingga ba'diyah",
        source = "HR. Muslim no. 728",
        promise = "Rumah di surga bagi yang menjaga dua belas rakaat rawatib.",
        promiseSource = "HR. Muslim no. 728",
        twoMinute = "Versi 2 menit: qabliyah Subuh 2 rakaat saja, atau ba'diyah 2 rakaat setelah fardhu.",
        xp = 15,
        group = AmalanGroup.SHALAT_SUNNAH,
        period = AmalanPeriod.KAPAN_SAJA,
    )
    val dhuha = Amalan(
        id = "dhuha",
        title = "Shalat Dhuha",
        subtitle = "Dua rakaat sudah mencukupi sedekah seluruh persendian",
        timing = "Mulai Syuruq + 20 menit hingga sebelum Dzuhur",
        source = "HR. Muslim no. 720",
        promise = "Dua rakaat Dhuha mencukupi sedekah seluruh persendian.",
        promiseSource = "HR. Muslim no. 720",
        twoMinute = "Versi 2 menit: 2 rakaat Dhuha sebelum aktivitas siang mulai.",
        xp = 15,
        group = AmalanGroup.SHALAT_SUNNAH,
        period = AmalanPeriod.PAGI,
    )
    val tahajjud = Amalan(
        id = "tahajjud",
        title = "Tahajjud",
        subtitle = "Setelah tidur, paling utama pada sepertiga malam terakhir",
        timing = "Setelah Isya hingga sebelum Subuh",
        source = "HR. Muslim no. 1163",
        promise = "Shalat malam adalah shalat paling utama setelah shalat wajib.",
        promiseSource = "HR. Muslim no. 1163",
        twoMinute = "Versi 2 menit: 2 rakaat di sepertiga malam terakhir, lalu witir 1 rakaat.",
        xp = 20,
        group = AmalanGroup.SHALAT_SUNNAH,
        period = AmalanPeriod.MALAM,
    )
    val witir = Amalan(
        id = "witir",
        title = "Witir",
        subtitle = "Penutup shalat malam dengan bilangan ganjil",
        timing = "Setelah Isya hingga sebelum Subuh",
        source = "HR. Bukhari no. 998, Muslim no. 751",
        promise = "Allah itu Witir (ganjil) dan mencintai witir.",
        promiseSource = "HR. Bukhari no. 6410, Muslim no. 2677",
        twoMinute = "Versi 2 menit: witir 1 rakaat sebelum tidur.",
        xp = 10,
        group = AmalanGroup.SHALAT_SUNNAH,
        period = AmalanPeriod.MALAM,
    )
    val tarawih = Amalan(
        id = "tarawih",
        title = "Tarawih",
        subtitle = "Menghidupkan malam Ramadhan, sendiri atau berjamaah",
        timing = "Setelah Isya, khusus malam Ramadhan",
        source = "HR. Bukhari no. 2008, Muslim no. 759",
        promise = "Diampuni dosa yang lalu bagi yang menghidupkan malam Ramadhan.",
        promiseSource = "HR. Bukhari no. 37, Muslim no. 759",
        twoMinute = "Versi 2 menit: 2 rakaat Tarawih setelah Isya.",
        xp = 15,
        group = AmalanGroup.SHALAT_SUNNAH,
        period = AmalanPeriod.MALAM,
        ramadanOnly = true,
    )
    val tilawah = Amalan(
        id = "tilawah",
        title = "Tilawah Al-Qur'an",
        subtitle = "Baca dan renungkan ayat — walau hanya beberapa ayat",
        timing = "Kapan saja",
        source = "QS. Al-Muzzammil [73]: 4",
        promise = "Al-Qur'an memberi syafaat bagi pembacanya di hari kiamat.",
        promiseSource = "HR. Muslim no. 804",
        twoMinute = "Versi 2 menit: baca QS. Al-Ikhlas (4 ayat) dengan tartil.",
        xp = 10,
        group = AmalanGroup.AMAL_HARIAN,
        period = AmalanPeriod.KAPAN_SAJA,
    )
    val dzikirPagi = Amalan(
        id = "dzikir_pagi",
        title = "Dzikir pagi",
        subtitle = "Tasbih, tahmid, tahlil, dan doa pagi",
        timing = "Setelah Subuh",
        source = "QS. Ar-Rum [30]: 17–18",
        promise = "Tidak disakiti sesuatu pun bila dibaca tiga kali pagi dan petang.",
        promiseSource = "HR. Abu Dawud no. 5088, Tirmidzi no. 3388; sahih — Al-Albani",
        twoMinute = "Versi 2 menit: Subhanallah–Alhamdulillah–Allahu Akbar, 33 hitungan tasbih.",
        xp = 10,
        group = AmalanGroup.AMAL_HARIAN,
        period = AmalanPeriod.PAGI,
    )
    val dzikirPetang = Amalan(
        id = "dzikir_petang",
        title = "Dzikir petang",
        subtitle = "Dzikir dan doa menjelang malam",
        timing = "Setelah Ashar",
        source = "HR. Muslim no. 2723",
        promise = "Tidak disakiti sesuatu pun bila dibaca tiga kali pagi dan petang.",
        promiseSource = "HR. Abu Dawud no. 5088, Tirmidzi no. 3388; sahih — Al-Albani",
        twoMinute = "Versi 2 menit: Subhanallah–Alhamdulillah–Allahu Akbar, 33 hitungan tasbih.",
        xp = 10,
        group = AmalanGroup.AMAL_HARIAN,
        period = AmalanPeriod.SORE,
    )
    val istighfar = Amalan(
        id = "istighfar",
        title = "Istighfar",
        subtitle = "Mohon ampun sepanjang hari, walau hanya sekali",
        timing = "Kapan saja",
        source = "HR. Bukhari no. 6307",
        promise = "Ampunan, hujan, harta, dan keturunan bagi yang beristighfar.",
        promiseSource = "QS. Nuh [71]: 10–12",
        twoMinute = "Versi 2 menit: Astaghfirullah 33 kali perlahan.",
        xp = 10,
        group = AmalanGroup.AMAL_HARIAN,
        period = AmalanPeriod.KAPAN_SAJA,
    )
    val shalawat = Amalan(
        id = "shalawat",
        title = "Shalawat",
        subtitle = "Perbanyak shalawat, terutama pada hari Jumat",
        timing = "Kapan saja",
        source = "QS. Al-Ahzab [33]: 56",
        promise = "Allah bershalawat sepuluh kali bagi yang bershalawat sekali.",
        promiseSource = "HR. Muslim no. 384",
        twoMinute = "Versi 2 menit: Shallallahu ‘ala Muhammad 33 kali.",
        xp = 10,
        group = AmalanGroup.AMAL_HARIAN,
        period = AmalanPeriod.KAPAN_SAJA,
    )
    val sedekah = Amalan(
        id = "sedekah",
        title = "Sedekah",
        subtitle = "Sekecil apa pun, dengan ikhlas dan tanpa menyakiti",
        timing = "Kapan saja",
        source = "HR. Bukhari no. 1410",
        promise = "Sedekah di jalan Allah dilipatgandakan hingga tujuh ratus kali.",
        promiseSource = "QS. Al-Baqarah [2]: 261",
        twoMinute = "Versi 2 menit: sisihkan sedekah kecil hari ini, walau seribu rupiah.",
        xp = 15,
        group = AmalanGroup.AMAL_HARIAN,
        period = AmalanPeriod.KAPAN_SAJA,
    )
    val puasaSunnah = Amalan(
        id = "puasa_sunnah",
        title = "Puasa sunnah",
        subtitle = "Senin–Kamis, Ayyamul Bidh, atau hari-hari utama",
        timing = "Sejak fajar hingga Maghrib",
        source = "HR. Bukhari no. 1178, Muslim no. 721",
        promise = "Wajahnya dijauhkan dari neraka tujuh puluh tahun.",
        promiseSource = "HR. Bukhari no. 2840, Muslim no. 1153",
        twoMinute = "Versi 2 menit: niatkan puasa Senin/Kamis besok mulai sekarang.",
        xp = 20,
        group = AmalanGroup.AMAL_HARIAN,
        period = AmalanPeriod.KAPAN_SAJA,
    )

    /** Urutan mengikuti ritme hari: fajar → pagi → sore → malam. */
    val all: List<Amalan> = listOf(
        rawatib,
        dzikirPagi,
        dhuha,
        tilawah,
        puasaSunnah,
        dzikirPetang,
        istighfar,
        shalawat,
        sedekah,
        witir,
        tahajjud,
        tarawih,
    )

    fun byId(id: String): Amalan? = all.firstOrNull { it.id == id }

    /**
     * Amalan yang relevan untuk tanggal Masehi [dayStart] (tengah malam lokal).
     * Tarawih hanya muncul bila malam itu masuk bulan Ramadhan; puasa sunnah
     * disembunyikan pada hari-hari yang dilarang berpuasa dan saat Ramadhan.
     */
    fun visibleForDay(dayStart: Long, timeZone: TimeZone, correctionDays: Int = 0): List<Amalan> {
        val hijri = IslamicCalendar.fromGregorian(dayStart, timeZone, correctionDays)
        val ramadanNight = IslamicCalendar.isRamadanOnNightOf(dayStart, timeZone, correctionDays)
        return all.filter { item ->
            when {
                item.ramadanOnly && !ramadanNight -> false
                item.id == puasaSunnah.id && AmalanRules.isVoluntaryFastingHidden(hijri) -> false
                else -> true
            }
        }
    }

    /** Saat amalan mulai boleh dicatat pada hari itu. */
    fun startMillis(item: Amalan, times: PrayerTimes, dayStart: Long): Long = when (item.id) {
        rawatib.id, dzikirPagi.id -> times.fajr
        dhuha.id -> times.sunrise + 20 * 60_000L
        dzikirPetang.id -> times.asr
        witir.id, tahajjud.id, tarawih.id -> times.isha
        else -> dayStart
    }
}

object AmalanRules {
    /**
     * Puasa sunnah tidak ditampilkan saat Ramadhan (kewajiban puasa sudah ada),
     * pada Idul Fitri, Idul Adha, hari Tasyrik, dan hari syak (30 Sya'ban).
     */
    fun isVoluntaryFastingHidden(hijri: HijriDate): Boolean = when {
        hijri.month == 9 -> true
        hijri.month == 10 && hijri.day == 1 -> true
        hijri.month == 12 && hijri.day in 10..13 -> true
        hijri.month == 8 && hijri.day == 30 -> true
        else -> false
    }

    /** Progres gabungan fardhu + amalan untuk cincin "Progres hari ini". */
    fun overallFraction(
        fardhuDone: Int,
        fardhuTotal: Int,
        amalanDone: Int,
        amalanTotal: Int,
    ): Float {
        val total = fardhuTotal.coerceAtLeast(0) + amalanTotal.coerceAtLeast(0)
        if (total == 0) return 0f
        val done = fardhuDone.coerceAtLeast(0) + amalanDone.coerceAtLeast(0)
        return (done.toFloat() / total).coerceIn(0f, 1f)
    }
}
