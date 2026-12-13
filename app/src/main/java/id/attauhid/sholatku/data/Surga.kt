package id.attauhid.sholatku.data

/**
 * Ringkasan janji akhirat dari Al-Qur'an dan hadits sahih.
 *
 * Prinsip:
 * - Semua balasan sejati ada di akhirat dan berasal dari Allah, bukan dari aplikasi.
 * - XP hanyalah penanda progres aplikasi; ia tidak menentukan derajat surga.
 * - Yang disebut secara sahih sebagai derajat tertinggi adalah Firdaus.
 * - Nama-nama taman surga di bawah ini disebut Al-Qur'an, tetapi aplikasi tidak
 *   menetapkan urutan derajat di antara nama-nama tersebut.
 */
data class SurgaGarden(
    val id: String,
    val name: String,
    val meaning: String,
    val promise: String,
    val source: String,
)

data class SurgaReward(
    val id: String,
    val title: String,
    val promise: String,
    val source: String,
)

data class SurgaPrinciple(
    val id: String,
    val title: String,
    val value: String,
    val detail: String,
    val source: String,
)

object SurgaInfo {
    const val DEGREE_COUNT = 100
    const val DEGREE_PROMISE =
        "Di surga ada seratus derajat. Jarak antara dua derajat seperti jarak langit dan bumi."
    const val DEGREE_SOURCE = "HR. Tirmidzi no. 2531 (sahih); Bukhari no. 2790"
    const val DEGREE_NOTE =
        "Derajat surga berbeda sesuai amal yang diterima; masuk surga tetap karena rahmat Allah — bukan XP aplikasi."

    /** Tiga pegangan utama agar reward tidak dipahami sebagai imbalan otomatis. */
    val principles: List<SurgaPrinciple> = listOf(
        SurgaPrinciple(
            id = "rahmat",
            title = "Masuk surga",
            value = "Karena rahmat Allah",
            detail = "Amal adalah jalan; surga adalah rahmat dan karunia-Nya.",
            source = "HR. Bukhari no. 5673; Muslim no. 2816",
        ),
        SurgaPrinciple(
            id = "derajat",
            title = "Tingkatan surga",
            value = "Sesuai amal saleh",
            detail = "Allah meninggikan derajat sesuai amal yang diterima.",
            source = "QS. Al-Ahqaf [46]: 19; Al-An'am [6]: 132",
        ),
        SurgaPrinciple(
            id = "diterima",
            title = "Amal diterima",
            value = "Ikhlas & sesuai tuntunan",
            detail = "Niat untuk Allah; cara mengikuti sunnah Nabi ﷺ.",
            source = "QS. Al-Bayyinah [98]: 5; HR. Bukhari no. 1; Muslim no. 1718",
        ),
    )

    /** Derajat tertinggi yang disebut secara sahih. */
    val firdaus = SurgaGarden(
        id = "firdaus",
        name = "Firdaus",
        meaning = "Derajat tertinggi",
        promise = "Firdaus adalah derajat tertinggi; darinya mengalir empat sungai surga dan di atasnya 'Arsy Ar-Rahman.",
        source = "QS. Al-Kahf [18]: 107; HR. Tirmidzi no. 2531 (sahih)",
    )

    /** Nama-nama taman surga yang disebut Al-Qur'an (bukan urutan derajat). */
    val gardens: List<SurgaGarden> = listOf(
        SurgaGarden(
            id = "adn",
            name = "'Adn",
            meaning = "Tempat menetap",
            promise = "Allah menjanjikan surga 'Adn dan ridha-Nya yang lebih besar daripada kenikmatan di dalamnya.",
            source = "QS. At-Taubah [9]: 72",
        ),
        SurgaGarden(
            id = "naim",
            name = "Na'im",
            meaning = "Penuh kenikmatan",
            promise = "Sungai-sungai mengalir di dalamnya bagi orang beriman yang mengerjakan amal saleh.",
            source = "QS. Yunus [10]: 9",
        ),
        SurgaGarden(
            id = "mawa",
            name = "Ma'wa",
            meaning = "Tempat kembali",
            promise = "Disiapkan sebagai balasan bagi orang beriman yang beramal saleh.",
            source = "QS. As-Sajdah [32]: 19",
        ),
        SurgaGarden(
            id = "khuld",
            name = "Khuld",
            meaning = "Kekal",
            promise = "Surga yang kekal, dijanjikan bagi orang-orang yang bertakwa.",
            source = "QS. Al-Furqan [25]: 15",
        ),
        SurgaGarden(
            id = "darussalam",
            name = "Darussalam",
            meaning = "Negeri damai",
            promise = "Allah menyeru menuju negeri kesejahteraan dan memberi petunjuk ke jalan yang lurus.",
            source = "QS. Al-An'am [6]: 127; Yunus [10]: 25",
        ),
        SurgaGarden(
            id = "darul_qarar",
            name = "Darul Qarar",
            meaning = "Negeri yang kekal",
            promise = "Akhirat adalah negeri tempat menetap yang kekal, bukan kehidupan dunia yang sementara.",
            source = "QS. Ghafir [40]: 39",
        ),
        SurgaGarden(
            id = "darul_muqamah",
            name = "Darul Muqamah",
            meaning = "Tempat tinggal abadi",
            promise = "Allah menempatkan mereka di sana karena karunia-Nya; tidak ada lelah atau keletihan.",
            source = "QS. Fatir [35]: 34–35",
        ),
        SurgaGarden(
            id = "maqam_amin",
            name = "Maqam Amin",
            meaning = "Tempat yang aman",
            promise = "Orang-orang bertakwa berada dalam tempat yang aman, di taman-taman dan mata air.",
            source = "QS. Ad-Dukhan [44]: 51",
        ),
    )

    /** Kenikmatan tertinggi, di atas taman-taman surga. */
    val seeingAllah = SurgaReward(
        id = "melihat_allah",
        title = "Melihat Allah",
        promise = "Wajah orang beriman berseri-seri memandang Tuhannya; tidak ada pemberian yang lebih dicintai daripada itu.",
        source = "QS. Al-Qiyamah [75]: 22–23; HR. Muslim no. 181",
    )

    /** Ringkasan janji kenikmatan akhirat yang disebut Al-Qur'an dan hadits sahih. */
    val rewards: List<SurgaReward> = listOf(
        SurgaReward(
            id = "ridha",
            title = "Ridha Allah",
            promise = "Keridhaan Allah lebih besar daripada seluruh kenikmatan surga.",
            source = "QS. At-Taubah [9]: 72",
        ),
        SurgaReward(
            id = "ampunan",
            title = "Ampunan",
            promise = "Mereka memperoleh ampunan dari Tuhan mereka bersama segala kenikmatan surga.",
            source = "QS. Muhammad [47]: 15",
        ),
        SurgaReward(
            id = "kekal",
            title = "Kekal tanpa kematian",
            promise = "Mereka tidak merasakan kematian lagi dan kekal menikmati surga selamanya.",
            source = "QS. Ad-Dukhan [44]: 56",
        ),
        SurgaReward(
            id = "sungai",
            title = "Sungai & buah",
            promise = "Sungai air, susu, khamar surga yang lezat, dan madu murni; segala macam buah tersedia.",
            source = "QS. Muhammad [47]: 15",
        ),
        SurgaReward(
            id = "istana",
            title = "Istana & kamar",
            promise = "Rumah-rumah baik dan kamar-kamar bertingkat, dengan sungai mengalir di bawahnya.",
            source = "QS. At-Taubah [9]: 72; Az-Zumar [39]: 20",
        ),
        SurgaReward(
            id = "pakaian",
            title = "Pakaian & perhiasan",
            promise = "Gelang emas dan mutiara, pakaian sutra, dan perhiasan yang indah.",
            source = "QS. Al-Kahf [18]: 31; Fatir [35]: 33",
        ),
        SurgaReward(
            id = "makanan",
            title = "Makanan & keinginan",
            promise = "Dilayani piring emas dan gelas; tersedia apa yang diinginkan jiwa dan menyenangkan mata.",
            source = "QS. Az-Zukhruf [43]: 71",
        ),
        SurgaReward(
            id = "pasangan",
            title = "Pasangan yang suci",
            promise = "Pasangan-pasangan suci yang kekal, sebagai balasan amal saleh.",
            source = "QS. Al-Baqarah [2]: 25",
        ),
        SurgaReward(
            id = "tenang",
            title = "Tanpa lelah & sedih",
            promise = "Tidak ada kelelahan, kesedihan, atau permusuhan; hati bersih dan damai.",
            source = "QS. Fatir [35]: 34–35; Al-A'raf [7]: 43",
        ),
        SurgaReward(
            id = "salam",
            title = "Salam & kedamaian",
            promise = "Salam dari Tuhan Yang Maha Penyayang; hanya perkataan baik dan damai.",
            source = "QS. Yasin [36]: 58; Al-Waqi'ah [56]: 25–26",
        ),
        SurgaReward(
            id = "penyambutan",
            title = "Disambut malaikat",
            promise = "Malaikat masuk menemui mereka dengan salam, dan pintu-pintu surga dibuka.",
            source = "QS. Ar-Ra'd [13]: 23–24; Az-Zumar [39]: 73",
        ),
        SurgaReward(
            id = "tak_terbayangkan",
            title = "Tak terbayangkan",
            promise = "Kenikmatan yang belum pernah dilihat mata, didengar telinga, atau terlintas di hati.",
            source = "QS. As-Sajdah [32]: 17; HR. Bukhari no. 3244; Muslim no. 2824",
        ),
    )

    const val NOTE =
        "Nama-nama taman surga di atas disebut Al-Qur'an. Aplikasi tidak menetapkan urutan derajat di antara nama-nama itu; yang disebut paling tinggi secara sahih adalah Firdaus."

    const val XP_NOTE =
        "XP & permata hanya progres aplikasi, bukan pahala. Masuk surga adalah rahmat Allah; derajatnya sesuai amal yang diterima, bukan XP."
}
