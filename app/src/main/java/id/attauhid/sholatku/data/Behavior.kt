package id.attauhid.sholatku.data

import java.time.LocalDate

/**
 * Logika perilaku aplikasi (v1.5.0): tindak lanjut setelah adzan, niat malam,
 * sesi amal singkat, fokus pekan ini, muhasabah, dan dalil kontekstual.
 *
 * Semua di sini murni dan bisa diuji tanpa Android. Prinsipnya konsisten
 * dengan v1.4.x: aplikasi membantu memulai amal nyata — bukan menghukum,
 * bukan papan peringkat, dan XP/permata tetap hanya penanda progres aplikasi.
 */

// ------------------------------------------------------------ #1 Tindak lanjut

/** Aturan notifikasi susulan & tombol tunda setelah adzan shalat wajib. */
object FollowUpRules {
    /** Notifikasi susulan dikirim sekian menit setelah adzan bila belum dicatat. */
    const val FOLLOW_UP_MINUTES = 15

    /** Jeda satu kali ketuk “Tunda”. */
    const val SNOOZE_MINUTES = 10

    /** Maksimal tunda agar tidak nagging: sesudah itu tombol tunda disembunyikan. */
    const val MAX_SNOOZES = 2

    fun canSnooze(snoozeCount: Int): Boolean = snoozeCount.coerceAtLeast(0) < MAX_SNOOZES

    /** Tindak lanjut hanya tampil bila shalatnya belum tercatat. */
    fun shouldShowFollowUp(isDone: Boolean): Boolean = !isDone
}

// ------------------------------------------------------------------- #2 Niat

/** Rencana malam untuk Subuh besok: di mana, berangkat pukul berapa, bersama siapa. */
data class NightIntention(
    val place: String = "",
    val departTime: String = "",
    val companion: String = "",
) {
    val isEmpty: Boolean
        get() = place.isBlank() && departTime.isBlank() && companion.isBlank()
}

object NiatRules {
    /**
     * Satu kalimat niat untuk dibawa alarm Subuh, mis.
     * “Subuh berjamaah di Masjid Al-Ikhlas, berangkat 04.35, bersama keluarga”.
     * Bidang kosong dilewati; niat kosong menghasilkan kalimat dasar saja.
     */
    fun summary(niat: NightIntention): String {
        val parts = mutableListOf<String>()
        val place = niat.place.trim()
        if (place.isNotBlank()) {
            parts += if (place.startsWith("di ", ignoreCase = true)) place else "di $place"
        }
        val depart = niat.departTime.trim()
        if (depart.isNotBlank()) parts += "berangkat $depart"
        val teman = niat.companion.trim()
        if (teman.isNotBlank()) parts += "bersama $teman"
        return if (parts.isEmpty()) "Subuh berjamaah" else "Subuh berjamaah " + parts.joinToString(", ")
    }
}

// ---------------------------------------------------------- #3 Sesi amal 60 dtk

/** Satu ayat untuk sesi tilawah singkat (QS. Al-Ikhlas — surah pendek yang utuh). */
data class TilawahAyat(
    val number: Int,
    val arabic: String,
    val latin: String,
    val meaning: String,
)

/** Sesi tilawah: membaca satu surah pendek secara tartil, ayat demi ayat. */
object TilawahSession {
    const val SURAH_NAME = "QS. Al-Ikhlas [112]"

    val ayat: List<TilawahAyat> = listOf(
        TilawahAyat(
            1,
            "قُلْ هُوَ اللَّهُ أَحَدٌ",
            "Qul huwallāhu aḥad",
            "Katakanlah (Muhammad), “Dia adalah Allah, Yang Maha Esa.”",
        ),
        TilawahAyat(
            2,
            "اللَّهُ الصَّمَدُ",
            "Allāhuṣ-ṣamad",
            "Allah tempat meminta segala sesuatu.",
        ),
        TilawahAyat(
            3,
            "لَمْ يَلِدْ وَلَمْ يُولَدْ",
            "Lam yalid wa lam yūlad",
            "Dia tidak beranak dan tidak pula diperanakkan.",
        ),
        TilawahAyat(
            4,
            "وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ",
            "Wa lam yakul lahū kufuwan aḥad",
            "Dan tidak ada sesuatu yang setara dengan Dia.",
        ),
    )
}

object SessionRules {
    /** Target ketukan tasbih untuk amalan hitung (33 seperti tasbih pada umumnya). */
    const val TASBIH_TARGET = 33

    /** Target sesi per amalan; null = amalan ini tidak punya sesi hitung/baca. */
    fun targetFor(amalanId: String): Int? = when (amalanId) {
        "dzikir_pagi", "dzikir_petang", "istighfar", "shalawat" -> TASBIH_TARGET
        "tilawah" -> TilawahSession.ayat.size
        else -> null
    }

    fun isSessionAmalan(amalanId: String): Boolean = targetFor(amalanId) != null

    fun isTasbih(amalanId: String): Boolean =
        targetFor(amalanId) == TASBIH_TARGET

    /** Lafaz yang dihitung pada sesi tasbih. */
    fun phraseFor(amalanId: String): String = when (amalanId) {
        "dzikir_pagi", "dzikir_petang" -> "Subhanallah • Alhamdulillah • Allahu Akbar"
        "istighfar" -> "Astaghfirullah"
        "shalawat" -> "Shallallahu ‘ala Muhammad"
        else -> ""
    }

    fun isComplete(count: Int, target: Int): Boolean = target > 0 && count >= target

    /** Amalan lanjutan yang ditawarkan segera setelah satu shalat fardhu dicatat. */
    fun suggestedAfterPrayer(kind: PrayerKind): List<String> = when (kind) {
        PrayerKind.FAJR -> listOf("dzikir_pagi", "rawatib")
        PrayerKind.DHUHR -> listOf("rawatib")
        PrayerKind.ASR -> listOf("dzikir_petang")
        PrayerKind.MAGHRIB -> listOf("rawatib")
        PrayerKind.ISHA -> listOf("witir")
        else -> emptyList()
    }
}

// ------------------------------------------------------------- #4 Fokus pekan

object FocusRules {
    /** Kandidat fokus pekan ini: cukup beberapa, bukan semua amalan sekaligus. */
    val candidateIds: List<String> = listOf(
        "dzikir_pagi", "tilawah", "dhuha", "rawatib", "istighfar", "shalawat",
    )

    /** Kunci pekaniso: tanggal Senin pada pekan [date] (yyyy-MM-dd). */
    fun weekKey(date: LocalDate): String =
        date.minusDays((date.dayOfWeek.value - 1).toLong()).toString()

    fun isCurrentWeek(focusWeekKey: String, today: LocalDate): Boolean =
        focusWeekKey.isNotBlank() && focusWeekKey == weekKey(today)

    /** Fokus hanya berlaku pada pekannya sendiri; pekan baru mulai dari kosong. */
    fun effectiveFocus(focusId: String, focusWeekKey: String, today: LocalDate): String =
        if (isCurrentWeek(focusWeekKey, today)) focusId else ""
}

// ------------------------------------------------------- #5 Muhasabah & comeback

object MuhasabahRules {
    val easyOptions: List<String> = listOf("Shalat", "Dzikir", "Tilawah", "Sedekah", "Keluarga")
    val hindranceOptions: List<String> = listOf("Lelah", "Sibuk", "Lupa", "Belum tahu caranya", "Tidak ada")

    /** Muhasabah ditawarkan pada malam hari (sesudah Maghrib) dan belum diisi hari ini. */
    fun shouldShow(isEvening: Boolean, filledToday: Boolean): Boolean = isEvening && !filledToday

    /**
     * Kartu “mulai dari satu shalat” tampil bila tiga hari terakhir kosong
     * padahal pengguna pernah mencatat sebelumnya. Tanpa rasa bersalah:
     * tidak menampilkan rangkaian yang hilang dan tidak menghukum.
     */
    fun comebackNeeded(activeDayKeys: Set<String>, todayKey: String): Boolean {
        val today = runCatching { LocalDate.parse(todayKey) }.getOrNull() ?: return false
        val active = activeDayKeys.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet()
        val recentEmpty = (0..2).none { today.minusDays(it.toLong()) in active }
        if (!recentEmpty) return false
        val threeDaysAgo = today.minusDays(2)
        return active.any { it.isBefore(threeDaysAgo) }
    }
}

// ---------------------------------------------------- #6 Dalil kontekstual

enum class DayPeriod { SEBELUM_SUBUH, PAGI, SIANG, SORE, MALAM }

enum class ContextAction { OPEN_DALIL, OPEN_SUNNAH, START_SESSION }

/** Satu dalil yang dipilih mengikuti waktu hari pengguna, dengan satu aksi nyata. */
data class ContextualDalil(
    val period: DayPeriod,
    val heading: String,
    /** Kata kunci judul dalil pada [DalilData]. */
    val dalilTitleKey: String,
    val action: ContextAction,
    val amalanId: String? = null,
    val actionLabel: String,
)

object ContextualDalilRules {
    fun periodForHour(hour: Int): DayPeriod = when (hour.coerceIn(0, 23)) {
        in 0..4 -> DayPeriod.SEBELUM_SUBUH
        in 5..10 -> DayPeriod.PAGI
        in 11..14 -> DayPeriod.SIANG
        in 15..18 -> DayPeriod.SORE
        else -> DayPeriod.MALAM
    }

    val items: List<ContextualDalil> = listOf(
        ContextualDalil(
            period = DayPeriod.SEBELUM_SUBUH,
            heading = "Malam yang berkah, sebelum fajar",
            dalilTitleKey = "Dua rakaat sebelum Subuh",
            action = ContextAction.OPEN_DALIL,
            actionLabel = "Baca dalilnya",
        ),
        ContextualDalil(
            period = DayPeriod.PAGI,
            heading = "Pagi hari — mulai dengan dzikir",
            dalilTitleKey = "Dzikir pada pagi dan petang",
            action = ContextAction.START_SESSION,
            amalanId = "dzikir_pagi",
            actionLabel = "Mulai dzikir pagi • 1 menit",
        ),
        ContextualDalil(
            period = DayPeriod.SIANG,
            heading = "Siang hari — rawatib sebelum & sesudah Dzuhur",
            dalilTitleKey = "Empat rakaat sebelum Dzuhur",
            action = ContextAction.OPEN_SUNNAH,
            actionLabel = "Lihat shalat sunnah hari ini",
        ),
        ContextualDalil(
            period = DayPeriod.SORE,
            heading = "Petang hari — dzikir menjelang malam",
            dalilTitleKey = "Dzikir pada pagi dan petang",
            action = ContextAction.START_SESSION,
            amalanId = "dzikir_petang",
            actionLabel = "Mulai dzikir petang • 1 menit",
        ),
        ContextualDalil(
            period = DayPeriod.MALAM,
            heading = "Malam hari — witir penutup",
            dalilTitleKey = "Witir Abu Bakar",
            action = ContextAction.OPEN_SUNNAH,
            actionLabel = "Buka panduan shalat malam",
        ),
    )

    fun forPeriod(period: DayPeriod): ContextualDalil = items.first { it.period == period }

    fun dalilFor(period: DayPeriod): Dalil? {
        val key = forPeriod(period).dalilTitleKey
        return DalilData.all.firstOrNull { it.title.contains(key, ignoreCase = true) }
    }
}

// ------------------------------------------------------ #6 Lingkaran keluarga

/**
 * Lingkaran keluarga/sahabat (v1.6.0): nama-nama disimpan hanya di perangkat
 * — tanpa akun, tanpa server, tanpa peringkat. Aplikasi hanya membantu
 * *saling mengingatkan* dan membagikan ringkasan diri sendiri bila diminta.
 */
object CircleRules {
    /** Nama anggota dibersihkan untuk disimpan: tanpa pemisah “|”, maksimal 30 karakter. */
    fun sanitize(name: String): String =
        name.replace("|", " ").replace("\n", " ").trim().take(30)

    fun isValidNewMember(name: String, existing: List<String>): Boolean {
        val cleaned = sanitize(name)
        return cleaned.isNotBlank() && existing.none { it.equals(cleaned, ignoreCase = true) }
    }

    /** Pesan ajakan untuk dikirim lewat share sheet (WhatsApp dsb.) ke satu anggota. */
    fun reminderMessage(name: String, prayerLabel: String): String =
        "Assalamu'alaikum $name, sudah salat $prayerLabel? " +
            "Semoga Allah mudahkan. Kalau sudah, ajak saya berjamaah ya."

    /**
     * Ringkasan pekan diri sendiri untuk dibagikan bila pengguna menekan tombolnya.
     * Hanya angka diri sendiri — tidak ada nilai/peringkat anggota lain.
     */
    fun weeklySummary(prayers: Int, activeDays: Int, streak: Int, reminded: Int): String =
        buildString {
            append("Alhamdulillah, pekan ini: $prayers shalat tercatat")
            append(" • aktif $activeDays hari")
            if (streak > 0) append(" • rangkaian $streak hari")
            if (reminded > 0) append(" • mengingatkan keluarga/sahabat $reminded kali")
            append("\nSemoga Allah menerima amal kita. (dari aplikasi Pengingat Sholat)")
        }
}
