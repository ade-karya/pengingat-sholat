package id.attauhid.sholatku.data

data class City(
    val name: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val countryCode: String = "ID",
    val countryName: String = "Indonesia",
)

/**
 * Kota-kota Indonesia (koordinat pusat kota, perkiraan) dan beberapa kota besar
 * dunia sebagai pintu darurat bila GPS tidak dapat dipakai. Zona waktu mengikuti
 * wilayah masing-masing. Pengguna di mana pun tetap disarankan memakai GPS agar
 * kabupaten/kota, provinsi, dan kode negaranya terisi otomatis.
 */
object Cities {
    private const val WIB = "Asia/Jakarta"
    private const val WITA = "Asia/Makassar"
    private const val WIT = "Asia/Jayapura"

    val all: List<City> = listOf(
        City("Jakarta", "DKI Jakarta", -6.2088, 106.8456, WIB),
        City("Bogor", "Jawa Barat", -6.5971, 106.8060, WIB),
        City("Bandung", "Jawa Barat", -6.9175, 107.6191, WIB),
        City("Bekasi", "Jawa Barat", -6.2383, 106.9756, WIB),
        City("Cirebon", "Jawa Barat", -6.7063, 108.5570, WIB),
        City("Serang", "Banten", -6.1201, 106.1503, WIB),
        City("Semarang", "Jawa Tengah", -6.9667, 110.4167, WIB),
        City("Solo (Surakarta)", "Jawa Tengah", -7.5755, 110.8243, WIB),
        City("Yogyakarta", "DI Yogyakarta", -7.7956, 110.3695, WIB),
        City("Purwokerto", "Jawa Tengah", -7.4214, 109.2323, WIB),
        City("Surabaya", "Jawa Timur", -7.2575, 112.7521, WIB),
        City("Malang", "Jawa Timur", -7.9666, 112.6326, WIB),
        City("Kediri", "Jawa Timur", -7.8166, 112.0118, WIB),
        City("Madiun", "Jawa Timur", -7.6298, 111.5239, WIB),
        City("Banyuwangi", "Jawa Timur", -8.2192, 114.3691, WIB),
        City("Banda Aceh", "Aceh", 5.5483, 95.3238, WIB),
        City("Medan", "Sumatera Utara", 3.5897, 98.6739, WIB),
        City("Padang", "Sumatera Barat", -0.9492, 100.3543, WIB),
        City("Pekanbaru", "Riau", 0.5333, 101.4500, WIB),
        City("Batam", "Kepulauan Riau", 1.1300, 104.0529, WIB),
        City("Jambi", "Jambi", -1.6118, 103.6070, WIB),
        City("Palembang", "Sumatera Selatan", -2.9167, 104.7500, WIB),
        City("Bengkulu", "Bengkulu", -3.8004, 102.2655, WIB),
        City("Bandar Lampung", "Lampung", -5.4294, 105.2617, WIB),
        City("Pangkalpinang", "Kep. Bangka Belitung", -2.1333, 106.1333, WIB),
        City("Pontianak", "Kalimantan Barat", -0.0227, 109.3359, WIB),
        City("Palangka Raya", "Kalimantan Tengah", -2.2146, 113.9213, WIB),
        City("Banjarmasin", "Kalimantan Selatan", -3.3167, 114.5833, WITA),
        City("Balikpapan", "Kalimantan Timur", -1.2654, 116.8272, WITA),
        City("Samarinda", "Kalimantan Timur", -0.4948, 117.1536, WITA),
        City("Tanjung Selor", "Kalimantan Utara", 2.8500, 117.3667, WITA),
        City("Denpasar", "Bali", -8.6500, 115.2167, WITA),
        City("Mataram", "NTB", -8.5833, 116.1167, WITA),
        City("Kupang", "NTT", -10.1633, 123.5883, WITA),
        City("Makassar", "Sulawesi Selatan", -5.1477, 119.4327, WITA),
        City("Palopo", "Sulawesi Selatan", -2.9966, 120.1970, WITA),
        City("Kendari", "Sulawesi Tenggara", -3.9989, 122.5124, WITA),
        City("Palu", "Sulawesi Tengah", -0.8917, 119.8707, WITA),
        City("Gorontalo", "Gorontalo", 0.5434, 123.0587, WITA),
        City("Manado", "Sulawesi Utara", 1.4748, 124.8421, WITA),
        City("Mamuju", "Sulawesi Barat", -2.6765, 118.8750, WITA),
        City("Ternate", "Maluku Utara", 0.7833, 127.3667, WIT),
        City("Ambon", "Maluku", -3.6964, 128.1814, WIT),
        City("Sorong", "Papua Barat Daya", -0.8800, 131.2921, WIT),
        City("Jayapura", "Papua", -2.5916, 140.6691, WIT),
        City("Merauke", "Papua Selatan", -8.4711, 140.4041, WIT),
        // Beberapa kota dunia — hanya untuk pemilihan manual saat GPS tidak tersedia.
        City("Kuala Lumpur", "Wilayah Federal", 3.1390, 101.6869, "Asia/Kuala_Lumpur", "MY", "Malaysia"),
        City("Singapura", "Singapura", 1.3521, 103.8198, "Asia/Singapore", "SG", "Singapura"),
        City("Mekkah", "Makkah", 21.4225, 39.8262, "Asia/Riyadh", "SA", "Arab Saudi"),
        City("Madinah", "Madinah", 24.4672, 39.6111, "Asia/Riyadh", "SA", "Arab Saudi"),
        City("Kairo", "Kairo", 30.0444, 31.2357, "Africa/Cairo", "EG", "Mesir"),
        City("Istanbul", "Istanbul", 41.0082, 28.9784, "Europe/Istanbul", "TR", "Türkiye"),
        City("Dubai", "Dubai", 25.2048, 55.2708, "Asia/Dubai", "AE", "Uni Emirat Arab"),
        City("London", "Inggris", 51.5074, -0.1278, "Europe/London", "GB", "Inggris Raya"),
        City("New York", "New York", 40.7128, -74.0060, "America/New_York", "US", "Amerika Serikat"),
        City("Tokyo", "Tokyo", 35.6762, 139.6503, "Asia/Tokyo", "JP", "Jepang"),
        City("Sydney", "New South Wales", -33.8688, 151.2093, "Australia/Sydney", "AU", "Australia"),
    )

    fun find(name: String): City? = all.firstOrNull { it.name == name }

    fun search(query: String): List<City> {
        val q = query.trim()
        if (q.isBlank()) return all
        return all.filter { city ->
            city.name.contains(q, true) ||
                city.province.contains(q, true) ||
                city.countryName.contains(q, true) ||
                city.countryCode.equals(q, true)
        }
    }
}

data class Dalil(
    val title: String,
    val category: String, // "Wajib" / "Sunnah"
    val arabic: String,
    val translation: String,
    val source: String,
    val grade: String,
    val explanation: String,
    /** Kelompok per shalat untuk penataan tab Dalil (urutan harian, lihat DalilData.groupsInDayOrder). */
    val prayerGroup: String = "Semua Shalat",
)

/**
 * Dalil Al-Qur'an dan hadits yang menjadi dasar aplikasi.
 * Terjemahan mengikuti makna umum terjemahan Kemenag RI untuk ayat;
 * hadits diterjemahkan secara ringkas dengan lafal sumber tetap dicantumkan.
 */
object DalilData {

    val all: List<Dalil> = listOf(
        // ---------- DASAR WAKTU SHALAT ----------
        Dalil(
            "Shalat adalah kewajiban yang ditentukan waktunya",
            "Wajib",
            "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا",
            "“…sesungguhnya shalat adalah fardhu yang ditentukan waktunya atas orang-orang yang beriman.”",
            "QS. An-Nisa' [4]: 103",
            "Al-Qur'an",
            "Dasar bahwa lima waktu shalat memiliki awal waktu yang ditentukan. Karena itu aplikasi menghitung waktu matahari untuk tiap shalat dan mengingatkan tepat saat masuk waktu."
        ),
        Dalil(
            "Peliharalah shalat, dan shalat wustha",
            "Wajib",
            "حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَىٰ",
            "“Peliharalah semua shalat(mu), dan (peliharalah) shalat wustha. Berdirilah untuk Allah (dalam shalatmu) dengan khusyuk.”",
            "QS. Al-Baqarah [2]: 238",
            "Al-Qur'an",
            "Perintah menjaga seluruh shalat wajib. Jumhur ulama menafsirkan shalat wustha sebagai shalat Ashar berdasarkan hadits Nabi ﷺ pada hari Khandaq."
        ),
        Dalil(
            "Dirikan shalat pada kedua tepi siang dan permulaan malam",
            "Wajib",
            "وَأَقِمِ الصَّلَاةَ طَرَفَيِ النَّهَارِ وَزُلَفًا مِّنَ اللَّيْلِ",
            "“Dan dirikanlah shalat pada kedua tepi siang (pagi dan petang) dan pada permulaan malam…”",
            "QS. Hud [11]: 114",
            "Al-Qur'an",
            "Para ulama tafsir menjelaskan kedua tepi siang adalah Subuh, Dzuhur, dan Ashar, sedangkan permulaan malam adalah Maghrib dan Isya."
        ),
        Dalil(
            "Dirikan shalat sejak matahari tergelincir hingga gelap malam",
            "Wajib",
            "أَقِمِ الصَّلَاةَ لِدُلُوكِ الشَّمْسِ إِلَىٰ غَسَقِ اللَّيْلِ وَقُرْآنَ الْفَجْرِ",
            "“Dirikanlah shalat sejak matahari tergelincir sampai gelap malam dan (dirikanlah pula shalat) Subuh. Sesungguhnya shalat Subuh itu disaksikan (malaikat).”",
            "QS. Al-Isra' [17]: 78",
            "Al-Qur'an",
            "“Dulukisy-syams” (tergelincirnya matahari) menjadi awal Dzuhur; gelap malam menandai Isya; dan disebut khususnya shalat Subuh (Fajar)."
        ),
        Dalil(
            "Waktu lima shalat dari hadits Jibril ‘alaihissalam",
            "Wajib",
            "أَمَّنِي جِبْرِيلُ فَصَلَّيْتُ مَعَهُ الظُّهْرَ حِينَ زَالَتِ الشَّمْسُ… وَأَمَّنِي لِلْعِشَاءِ الْآخِرَةِ فَصَلَّى بِي حِينَ ذَهَبَ ثُلُثُ اللَّيْلِ الْأَوَّلُ",
            "Jibril mengimami shalat bersamaku: Dzuhur ketika matahari tergelincir, Ashar ketika bayangan benda sama dengan tingginya, Maghrib ketika matahari terbenam, Isya ketika sepertiga malam telah berlalu, dan Subuh ketika fajar menyingsing… (ringkasan)",
            "HR. Muslim no. 612 (juga Abu Dawud & Tirmidzi dengan redaksi sejenis)",
            "Sahih",
            "Hadits ini menetapkan batas awal tiap waktu shalat wajib, yang dihisab aplikasi dengan sudut ketinggian matahari sesuai metode yang dipilih."
        ),
        Dalil(
            "Lima shalat sehari semalam",
            "Wajib",
            "كَتَبَ اللَّهُ عَلَىٰ أُمَّتِي خَمْسَ صَلَوَاتٍ فِي الْيَوْمِ وَاللَّيْلَةِ",
            "“Allah telah mewajibkan atas umatku lima shalat dalam sehari semalam…” (dari hadits Isra' — sebagian redaksi)",
            "Disebutkan dalam hadits Isra' (Muttafaqun ‘alaih secara makna); lihat juga QS. An-Nisa' [4]: 103",
            "Sahih",
            "Lima shalat wajib: Subuh, Dzuhur, Ashar, Maghrib, Isya. Pada hari Jumat, Dzuhur diganti shalat Jumat 2 rakaat (lihat kartu Sunnah). "
        ),
        Dalil(
            "Amal yang paling dicintai: yang terus-menerus walau sedikit",
            "Sunnah",
            "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            "“Amalan yang paling dicintai Allah adalah yang paling terus-menerus dilakukan, meskipun sedikit.”",
            "HR. Bukhari no. 6464, dari ‘Aisyah radhiyallahu ‘anha",
            "Sahih",
            "Dipakai aplikasi sebagai motivasi memulai dari satu shalat dan menjaganya bertahap sesuai kemampuan " +
                "(bandingkan HR. Bukhari no. 6465: jangan membebankan diri kecuali amal yang mampu dikerjakan; " +
                "QS. Al-Baqarah [2]: 286). Prinsip “sedikit tapi terus” ini menyemangati langkah pertama dan " +
                "kesempurnaan sunnah — ia tidak menggugurkan kewajiban menjaga kelima shalat wajib pada waktunya " +
                "(QS. Al-Baqarah [2]: 238; QS. An-Nisa' [4]: 103)."
        ),
        // ---------- BACAAN DALAM SHALAT ----------
        Dalil(
            "Al-Fatihah dibaca pada tiap rakaat",
            "Wajib",
            "لَا صَلَاةَ لِمَنْ لَمْ يَقْرَأْ بِفَاتِحَةِ الْكِتَابِ",
            "“Tidak ada shalat bagi orang yang tidak membaca Fatihat al-Kitab (Al-Fatihah).”",
            "HR. Bukhari no. 756 & Muslim no. 394, dari Ubadah bin Ash-Shamit radhiyallahu ‘anhu",
            "Sahih",
            "Menurut jumhur ulama Al-Fatihah dibaca pada tiap rakaat. Adapun surat/ayat sesudahnya tidak ditetapkan satu surat tertentu untuk shalat tertentu: Nabi ﷺ memerintahkan membaca apa yang mudah dari Al-Qur'an (HR. Bukhari no. 757), dan Abu Hurairah menjelaskan Al-Fatihah saja telah mencukupi sedangkan menambah bacaan lain lebih utama (HR. Muslim no. 396). Rincian kedudukan makmum di belakang imam mengikuti mazhab masing-masing."
        ),
        Dalil(
            "Sesudah takbir: bacalah yang mudah dari Al-Qur'an",
            "Wajib",
            "إِذَا قُمْتَ إِلَى الصَّلاَةِ فَكَبِّرْ، ثُمَّ اقْرَأْ مَا تَيَسَّرَ مَعَكَ مِنَ الْقُرْآنِ",
            "“Apabila engkau berdiri untuk shalat, bertakbirlah, kemudian bacalah apa yang mudah bagimu dari Al-Qur'an.”",
            "HR. Bukhari no. 757 (pengajaran Nabi ﷺ kepada orang yang shalatnya belum baik); QS. Al-Muzzammil [73]: 20",
            "Sahih",
            "Ayat Al-Muzzammil turun dalam konteks keringanan qiyamul lail, sedangkan hadits ini menunjukkan prinsip umum bacaan dalam shalat: membaca Al-Fatihah lalu apa yang mudah/dihafal dari Al-Qur'an, tanpa mengunci satu surat untuk satu shalat tertentu. Yang dituntut adalah bacaan yang benar dan thuma'ninah, bukan panjang tertentu."
        ),
        Dalil(
            "Dzuhur, Ashar, dan Subuh: rakaat pertama lebih panjang",
            "Wajib",
            "كَانَ يُطَوِّلُ الرَّكْعَةَ الأُولَى مِنَ الظُّهْرِ وَيُقَصِّرُ الثَّانِيَةَ وَكَذَلِكَ فِي الصُّبْحِ",
            "“Beliau memanjangkan rakaat pertama Dzuhur dan memendekkan yang kedua, dan demikian juga dalam (shalat) Subuh.”",
            "HR. Muslim no. 451a; juga HR. Bukhari no. 759, dari Abu Qatadah radhiyallahu ‘anhu",
            "Sahih",
            "Abu Qatadah melaporkan Nabi ﷺ membaca Al-Fatihah dan surat lain pada dua rakaat pertama Dzuhur dan Ashar, kadang memperdengarkan ayat, memanjangkan rakaat pertama dan memendekkan rakaat kedua; pola serupa dalam Subuh. Ini menunjukkan panjang bacaan disesuaikan situasi dan keadaan jamaah — bukan satu surat wajib untuk tiap shalat."
        ),
        Dalil(
            "Contoh bacaan Nabi ﷺ: Al-Lail di Dzuhur–Ashar, lebih panjang di Subuh",
            "Wajib",
            "كَانَ النَّبِيُّ صلى الله عليه وسلم يَقْرَأُ فِي الظُّهْرِ بِـ {اللَّيْلِ إِذَا يَغْشَى} وَفِي الْعَصْرِ نَحْوَ ذَلِكَ وَفِي الصُّبْحِ أَطْوَلَ مِنْ ذَلِكَ",
            "“Nabi ﷺ membaca Al-Lail idza yaghsya (QS. 92) di Dzuhur, di Ashar seperti itu, dan di Subuh lebih panjang dari itu.”",
            "HR. Muslim no. 459, dari Jabir bin Samurah radhiyallahu ‘anhu; lihat juga Muslim no. 458 (Qaf di Subuh) dan Abu Dawud no. 805 / Tirmidzi no. 307 (Al-Buruj & Ath-Thariq di Dzuhur–Ashar)",
            "Sahih",
            "Satu shalat dicontohkan beberapa bacaan dalam riwayat yang sahih (Dzuhur misalnya Al-Lail maupun Al-Buruj/Ath-Thariq dan yang sepadan), dan Subuh lazim lebih panjang. Contoh-contoh ini teladan, bukan daftar wajib per shalat: tidak ada satu surat yang dikunci untuk Dzuhur, Ashar, atau Subuh."
        ),
        Dalil(
            "Di Maghrib pernah dibaca Ath-Thur dan Al-Mursalat",
            "Wajib",
            "سَمِعْتُ رَسُولَ اللَّهِ صلى الله عليه وسلم قَرَأَ فِي الْمَغْرِبِ بِالطُّورِ",
            "“Aku mendengar Rasulullah ﷺ membaca Ath-Thur (QS. 52) dalam (shalat) Maghrib.”",
            "HR. Bukhari no. 765, dari Jubair bin Muth'im radhiyallahu ‘anhu; Al-Mursalat diriwayatkan dalam Bukhari no. 766",
            "Sahih",
            "Dua surat yang berbeda pernah dicontohkan untuk Maghrib, sehingga tidak ada satu surat yang ditetapkan untuk setiap Maghrib. Pilihan bacaan mengikuti hafalan, situasi, dan keadaan jamaah.",
            prayerGroup = "Maghrib"
        ),
        Dalil(
            "Di Isya pernah dibaca At-Tin",
            "Wajib",
            "سَمِعْتُ النَّبِيَّ صلى الله عليه وسلم يَقْرَأُ {وَالْتِينِ وَالزَّيْتُونِ} فِي الْعِشَاءِ",
            "“Aku mendengar Nabi ﷺ membaca At-Tin waz-Zaitun (QS. 95) dalam (shalat) Isya.”",
            "HR. Bukhari no. 769 & Muslim no. 464, dari Al-Bara' bin ‘Azib radhiyallahu ‘anhu",
            "Sahih",
            "Riwayat ini menunjukkan contoh bacaan Isya — termasuk dalam perjalanan pada riwayat Bukhari no. 767 — bukan kewajiban membaca At-Tin setiap Isya. Panjang bacaan mengikuti kemampuan dan keadaan jamaah.",
            prayerGroup = "Isya"
        ),
        Dalil(
            "Atsar Umar: menangis saat membaca Yusuf di Isya",
            "Sunnah",
            "كَانَ عُمَرُ بْنُ الْخَطَّابِ يَقْرَأُ فِي الْعَتَمَةِ بِسُورَةِ يُوسُفَ وَأَنَا فِي مُؤَخَّرِ الصُّفُوفِ حَتَّى إِذَا جَاءَ ذِكْرُ يُوسُفَ سَمِعْتُ نَشِيجَهُ",
            "“Umar bin Khattab membaca Surah Yusuf dalam Isya (al-'atamah), dan aku berada di saf belakang; hingga sampai penyebutan Yusuf, aku mendengar isaknya.” (Alqamah bin Waqqash)",
            "Atsar dalam Sunan al-Kubra al-Baihaqi no. 3358",
            "Sahih",
            "Umar pernah membaca surat yang panjang (Yusuf) dalam Isya dengan penuh penghayatan; dalam kesempatan lain beliau membaca Al-Insyiqaq dalam Isya (Musannaf Ibnu Abi Syaibah no. 3616). Keragaman atsar ini menegaskan bacaan sesudah Al-Fatihah adalah pilihan teladan sesuai kemampuan, situasi, dan keadaan jamaah — bukan satu surat yang dikunci untuk Isya.",
            prayerGroup = "Isya"
        ),
        Dalil(
            "Atsar: Abu Bakar, Umar, dan Utsman membaca surat panjang di Subuh",
            "Sunnah",
            "مَا أَخَذْتُ سُورَةَ يُوسُفَ إِلَّا مِنْ قِرَاءَةِ عُثْمَانَ بْنِ عَفَّانَ إِيَّاهَا فِي الصُّبْحِ مِنْ كَثْرَةِ مَا كَانَ يُرَدِّدُهَا لَنَا",
            "“Aku tidaklah menghafalkan Surah Yusuf kecuali dari bacaan Utsman bin ‘Affan padanya dalam (shalat) Subuh, karena banyaknya ia mengulang-ulangnya untuk kami.” (Al-Furafishah bin Umair)",
            "Atsar dalam Muwatta Malik, bab bacaan dalam shalat Subuh; lihat Mishkat al-Mashabih no. 864–865",
            "Sahih (menurut penilaian al-Albani pada Mishkat no. 864–865)",
            "Para shahabat berbeda-beda dalam Subuh: Abu Bakar membaca Al-Baqarah, Umar membaca Yusuf dan Al-Hajj dengan perlahan, Utsman kerap membaca Yusuf, dan Ibnu Umar membaca sepuluh surat awal al-mufasshal satu surat tiap rakaat dalam perjalanan. Keragaman atsar ini menegaskan adanya pilihan teladan — bukan satu surat wajib untuk shalat Subuh.",
            prayerGroup = "Subuh"
        ),
        Dalil(
            "Atsar Abu Bakar: membaca Al-Baqarah dalam dua rakaat Subuh",
            "Sunnah",
            "أَنَّ أَبَا بَكْرٍ الصِّدِّيقَ صَلَّى الصُّبْحَ فَقَرَأَ فِيهَا سُورَةَ الْبَقَرَةِ فِي الرَّكْعَتَيْنِ كِلْتَيْهِمَا",
            "“Bahwa Abu Bakar ash-Shiddiq shalat Subuh, lalu membaca Surah Al-Baqarah dalam kedua rakaatnya.”",
            "Atsar dalam Muwatta Malik (riwayat Yahya dari Malik, dari Hisyam bin Urwah dari ayahnya), bab bacaan dalam shalat Subuh",
            "Sahih (Muwatta Malik)",
            "Abu Bakar membagi bacaan yang panjang itu dalam dua rakaat Subuh. Dalam riwayat lain Anas bin Malik menuturkan Umar menegurnya karena matahari hampir terbit sebelum salam, lalu Abu Bakar menjawab: “Seandainya matahari terbit, ia tidak akan mendapati kami lengah.” Atsar ini contoh pilihan imam yang hafal panjang — bukan kewajiban membaca Al-Baqarah setiap Subuh, dan waktunya tetap dijaga.",
            prayerGroup = "Subuh"
        ),
        Dalil(
            "Contoh bacaan Jumat dari Nabi ﷺ dan para shahabat",
            "Wajib",
            "إِنِّي سَمِعْتُ رَسُولَ اللَّهِ صلى الله عليه وسلم يَقْرَأُ بِهِمَا يَوْمَ الْجُمُعَةِ",
            "“Sungguh aku mendengar Rasulullah ﷺ membaca keduanya (Al-Jumu'ah dan Al-Munafiqun) pada hari Jumat.” (Abu Hurairah radhiyallahu ‘anhu)",
            "HR. Muslim no. 877 (juga praktik Ali bin Abi Thalib di Kufah dalam hadits yang sama); Muslim no. 878 (Al-A'la & Al-Ghasyiyah); Muslim no. 879 (Subuh Jumat: As-Sajdah & Al-Insan)",
            "Sahih",
            "Ada beberapa pasangan yang diriwayatkan dengan sahih untuk Jumat — termasuk Al-Jumu'ah lalu Al-Ghasyiyah dalam riwayat An-Nu'man bin Basyir — sehingga para ulama memandangnya sebagai sunnah/teladan Jumat. Shalat tetap sah dengan bacaan Al-Qur'an lain yang benar; tidak ada satu pasangan surat yang dikunci untuk semua Jumat.",
            prayerGroup = "Dzuhur & Jumat"
        ),
        // ---------- RAWATIB ----------
        Dalil(
            "12 rakaat rawatib: rumah di surga",
            "Sunnah",
            "مَنْ صَلَّى اثْنَتَيْ عَشْرَةَ رَكْعَةً فِي يَوْمٍ وَلَيْلَةٍ بُنِيَ لَهُ بِهِنَّ بَيْتٌ فِي الْجَنَّةِ",
            "“Barang siapa mengerjakan shalat (sunnah) dua belas rakaat dalam sehari semalam, akan dibangunkan baginya sebuah rumah di surga.”",
            "HR. Muslim no. 728, dari Ummu Habibah radhiyallahu ‘anha. Rinciannya: HR. Tirmidzi no. 415 & An-Nasa'i no. 1794",
            "Sahih",
            "Rinciannya: 4 rakaat sebelum Dzuhur, 2 rakaat sesudah Dzuhur, 2 rakaat sesudah Maghrib, 2 rakaat sesudah Isya, dan 2 rakaat sebelum Subuh — inilah yang diingatkan aplikasi sebagai rawatib mu'akkad."
        ),
        Dalil(
            "Dua rakaat sebelum Subuh lebih baik dari dunia dan isinya",
            "Sunnah",
            "رَكْعَتَا الْفَجْرِ خَيْرٌ مِنَ الدُّنْيَا وَمَا فِيهَا",
            "“Dua rakaat (sunnah) sebelum Subuh lebih baik daripada dunia dan seisinya.” ‘Aisyah radhiyallahu ‘anha berkata, Nabi ﷺ tidak pernah meninggalkan keduanya.",
            "HR. Muslim no. 724",
            "Sahih",
            "Disebut juga sunnah Fajar / qabliyah Subuh. Aplikasi mengingatkan 5 menit setelah masuk waktu Subuh — setelah adzan, sebelum shalat fardhu — agar sunnah Fajar tidak terlewat.",
            prayerGroup = "Subuh"
        ),
        Dalil(
            "Empat rakaat sebelum Dzuhur dan dua sesudahnya",
            "Sunnah",
            "كَانَ النَّبِيُّ ﷺ يُصَلِّي أَرْبَعًا قَبْلَ الظُّهْرِ وَرَكْعَتَيْنِ بَعْدَهَا",
            "“Nabi ﷺ biasa shalat empat rakaat sebelum Dzuhur dan dua rakaat sesudahnya.”",
            "HR. Muslim no. 731, dari ‘Aisyah radhiyallahu ‘anha (juga HR. Bukhari no. 1182 dengan redaksi yang mirip)",
            "Sahih",
            "Empat rakaat sebelum Dzuhur dikerjakan dengan dua kali salam (2 rakaat + salam). Adapun 2 rakaat sebelum Dzuhur terdapat dalam riwayat Abu Dawud & Tirmidzi.",
            prayerGroup = "Dzuhur & Jumat"
        ),
        Dalil(
            "Empat rakaat sebelum Ashar (ghairu mu'akkad)",
            "Sunnah",
            "يَرْحَمُ اللَّهُ امْرَأً صَلَّى قَبْلَ الْعَصْرِ أَرْبَعًا",
            "“Allah merahmati seseorang yang shalat empat rakaat sebelum Ashar.”",
            "HR. Abu Dawud no. 1271, Tirmidzi no. 430",
            "Hasan (disahihkan sebagian ahli hadits, antara lain Al-Albani rahimahullah)",
            "Shalat sunnah ini rawatib ghairu mu'akkad (tidak mu'akkad): dianjurkan, tidak dikategorikan sebagai rawatib 12 rakaat. Aplikasi menampilkannya sebagai pilihan opsional.",
            prayerGroup = "Ashar"
        ),
        Dalil(
            "Dua rakaat sebelum Maghrib",
            "Sunnah",
            "صَلُّوا قَبْلَ الْمَغْرِبِ رَكْعَتَيْنِ",
            "“Shalatlah dua rakaat sebelum Maghrib…” Nabi ﷺ mengatakannya tiga kali, pada kali ketiga beliau bersabda “…bagi yang mau”, agar manusia tidak menjadikannya kewajiban.",
            "HR. Bukhari no. 1183, dari Abdullah bin Mughaffal radhiyallahu ‘anhu",
            "Sahih",
            "Rawatib ghairu mu'akkad. Opsional di aplikasi (bawaan: mati) karena jeda Maghrib sangat singkat.",
            prayerGroup = "Maghrib"
        ),
        Dalil(
            "Shalat empat rakaat setelah Jumat",
            "Sunnah",
            "إِذَا صَلَّيْتُمْ بَعْدَ الْجُمُعَةِ فَصَلُّوا أَرْبَعًا",
            "“Apabila kalian shalat (Jumat), maka shalatlah empat rakaat sesudahnya.”",
            "HR. Muslim no. 881, dari Abu Hurairah radhiyallahu ‘anhu",
            "Sahih",
            "Khusus hari Jumat: aplikasi mengganti label Dzuhur menjadi Jumat (2 rakaat wajib) dan mengingatkan ba'diyah Jumat 4 rakaat, bukan ba'diyah Dzuhur.",
            prayerGroup = "Dzuhur & Jumat"
        ),
        // ---------- SHALAT SUNNAH LAIN ----------
        Dalil(
            "Dhuha: dua rakaat mencukupi sedekah persendian",
            "Sunnah",
            "يُصْبِحُ عَلَى كُلِّ سُلَامَى مِنْ أَحَدِكُمْ صَدَقَةٌ… وَيُجْزِئُ مِنْ ذَلِكَ رَكْعَتَانِ يَرْكَعُهُمَا مِنَ الضُّحَى",
            "“Setiap persendian dari kalian wajib dikeluarkan sedekahnya setiap pagi… dan semua itu dapat dicukupkan dengan dua rakaat yang dikerjakan pada waktu Dhuha.”",
            "HR. Muslim no. 720, dari Abu Dzar radhiyallahu ‘anhu",
            "Sahih",
            "Waktu Dhuha: setelah matahari naik kira-kira 15–20 menit dari Syuruq hingga sebelum Dzuhur (±10 menit sebelum Dzuhur berhenti). Minimal 2 rakaat, boleh 4 atau 8 rakaat.",
            prayerGroup = "Dhuha"
        ),
        Dalil(
            "Wasiat Dhuha, puasa tiga hari, dan Witir",
            "Sunnah",
            "أَوْصَانِي خَلِيلِي ﷺ بِثَلَاثٍ: صِيَامِ ثَلَاثَةِ أَيَّامٍ… وَرَكْعَتَيِ الضُّحَى، وَأَنْ أُوتِرَ قَبْلَ أَنْ أَنَامَ",
            "“Kekasihku (Nabi ﷺ) mewasiatkan kepadaku tiga hal: puasa tiga hari setiap bulan… dua rakaat Dhuha, dan agar aku berwitr sebelum tidur.”",
            "HR. Bukhari no. 1178 dan Muslim no. 721, dari Abu Hurairah radhiyallahu ‘anhu",
            "Sahih",
            "Mendukung anjuran Dhuha sekurang-kurangnya 2 rakaat dan Witir sebelum tidur bagi yang tidak yakin bangun malam.",
            prayerGroup = "Dhuha"
        ),
        Dalil(
            "Isyraq/Syuruq: pahala haji dan umrah sempurna",
            "Sunnah",
            "مَنْ صَلَّى الْفَجْرَ فِي جَمَاعَةٍ ثُمَّ قَعَدَ يَذْكُرُ اللَّهَ حَتَّى تَطْلُعَ الشَّمْسُ ثُمَّ صَلَّى رَكْعَتَيْنِ كَانَتْ لَهُ كَأَجْرِ حَجَّةٍ وَعُمْرَةٍ",
            "“Barang siapa shalat Subuh berjamaah, kemudian duduk berdzikir kepada Allah hingga matahari terbit, lalu shalat dua rakaat, baginya pahala seperti haji dan umrah yang sempurna.”",
            "HR. Tirmidzi no. 586, dari Anas bin Malik radhiyallahu ‘anhu",
            "Hasan sahih menurut Tirmidzi & Al-Albani (ada pembahasan ulama mengenai jalurnya)",
            "Aplikasi menandai waktu ini sebagai awal Dhuha (Syuruq + 20 menit), bukan alarm terpisah, agar tidak mengganggu.",
            prayerGroup = "Dhuha"
        ),
        Dalil(
            "Qiyamul Lail: shalat terbaik setelah yang fardhu",
            "Sunnah",
            "أَفْضَلُ الصَّلَاةِ بَعْدَ الْفَرِيضَةِ صَلَاةُ اللَّيْلِ",
            "“Shalat yang paling utama setelah shalat fardhu adalah shalat malam (Tahajjud).”",
            "HR. Muslim no. 1163, dari Abu Hurairah radhiyallahu ‘anhu",
            "Sahih",
            "Tahajjud dikerjakan setelah tidur pada malam hari, paling utama pada sepertiga malam terakhir. Aplikasi menghitung awal sepertiga malam dari Maghrib→Subuh lokasi dan menawarkan jam pengingat yang mengikuti perhitungan tersebut.",
            prayerGroup = "Malam"
        ),
        Dalil(
            "Allah turun pada sepertiga malam terakhir",
            "Sunnah",
            "يَنْزِلُ رَبُّنَا تَبَارَكَ وَتَعَالَى كُلَّ لَيْلَةٍ إِلَى السَّمَاءِ الدُّنْيَا حِينَ يَبْقَى ثُلُثُ اللَّيْلِ الْآخِرُ",
            "“Rabb kita turun ke langit dunia setiap malam ketika tersisa sepertiga malam yang terakhir, lalu berfirman: ‘Barang siapa berdoa kepada-Ku, akan Aku kabulkan…’”",
            "HR. Bukhari no. 1145 dan Muslim no. 758, dari Abu Hurairah radhiyallahu ‘anhu (Muttafaqun ‘alaih)",
            "Sahih",
            "Keyakinan tentang turunnya Allah ditetapkan sebagaimana datangnya hadits tanpa takyif. Waktu inilah yang paling utama untuk Tahajjud — aplikasi menghitung mulainya dari Maghrib→Subuh.",
            prayerGroup = "Malam"
        ),
        Dalil(
            "Witir Abu Bakar di awal malam, Umar di akhir malam",
            "Sunnah",
            "أَنَّ النَّبِيَّ ﷺ قَالَ لِأَبِي بَكْرٍ: مَتَى تُوتِرُ؟ قَالَ: أُوتِرُ مِنْ أَوَّلِ اللَّيْلِ. وَقَالَ لِعُمَرَ: مَتَى تُوتِرُ؟ قَالَ: آخِرَ اللَّيْلِ. فَقَالَ لِأَبِي بَكْرٍ: أَخَذَ هَذَا بِالْحَزْمِ، وَقَالَ لِعُمَرَ: أَخَذَ هَذَا بِالْقُوَّةِ",
            "“Nabi ﷺ bertanya kepada Abu Bakar: ‘Kapan engkau berwitir?’ Ia menjawab: ‘Aku berwitir di awal malam.’ Lalu beliau bertanya kepada Umar: ‘Kapan engkau berwitir?’ Ia menjawab: ‘Di akhir malam.’ Maka beliau bersabda kepada Abu Bakar: ‘Orang ini mengambil jalan kehati-hatian,’ dan kepada Umar: ‘Orang ini mengambil jalan kekuatan.’”",
            "HR. Abu Dawud no. 1434, dari Abu Qatadah; dinilai sahih oleh Al-Albani. Juga diriwayatkan Ibnu Majah no. 1202 dari Ibnu Umar",
            "Sahih (Al-Albani)",
            "Nabi ﷺ memuji kedua cara: Abu Bakar memilih witir di awal malam karena khawatir tidak terbangun, sedangkan Umar memilih akhir malam karena yakin bangun untuk tahajjud. Bagi yang sanggup, qiyamul lail di sepertiga malam terakhir lebih utama (HR. Muslim no. 755). Aplikasi memakai awal sepertiga malam lokasi sebagai acuan pilihan pengingat.",
            prayerGroup = "Malam"
        ),
        Dalil(
            "Umar membangunkan keluarganya di akhir malam",
            "Sunnah",
            "أَنَّ عُمَرَ بْنَ الْخَطَّابِ كَانَ يُصَلِّي مِنَ اللَّيْلِ مَا شَاءَ اللَّهُ، حَتَّى إِذَا كَانَ مِنْ آخِرِ اللَّيْلِ أَيْقَظَ أَهْلَهُ لِلصَّلَاةِ، يَقُولُ لَهُمُ: الصَّلَاةَ الصَّلَاةَ، ثُمَّ يَتْلُو هَذِهِ الْآيَةَ: ﴿وَأْمُرْ أَهْلَكَ بِالصَّلَاةِ وَاصْطَبِرْ عَلَيْهَا لَا نَسْأَلُكَ رِزْقًا نَحْنُ نَرْزُقُكَ وَالْعَاقِبَةُ لِلتَّقْوَى﴾",
            "“Umar bin Khattab shalat malam sebanyak yang Allah kehendaki. Ketika malam tersisa sedikit, ia membangunkan keluarganya untuk shalat seraya berkata: ‘Shalat, shalat!’ Lalu ia membaca ayat: ‘Dan perintahkanlah keluargamu mendirikan shalat dan bersabarlah kamu dalam mengerjakannya. Kami tidak meminta rezeki kepadamu, Kamilah yang memberi rezeki kepadamu…’”",
            "Muwatta Malik no. 259, dari Zaid bin Aslam dari ayahnya; dinilai sahih (mauquf) oleh Salim al-Hilali",
            "Atsar sahih",
            "Menunjukkan bahwa Umar menghidupkan malam dengan shalat dan membangunkan keluarganya pada akhir malam. Aplikasi menghitung akhir malam (Subuh) dan awal sepertiga malam dari posisi matahari di lokasi pengguna, bukan dari jam rata-rata.",
            prayerGroup = "Malam"
        ),
        Dalil(
            "Abdullah bin Umar menghidupkan malam",
            "Sunnah",
            "نِعْمَ الرَّجُلُ عَبْدُ اللَّهِ لَوْ كَانَ يُصَلِّي مِنَ اللَّيْلِ",
            "“Sebaik-baik lelaki adalah Abdullah, seandainya ia shalat malam.”",
            "HR. Bukhari no. 1121 & 3738 dan Muslim no. 2479a, dari Ibnu Umar radhiyallahu ‘anhuma (Muttafaqun ‘alaih)",
            "Sahih",
            "Setelah sabda Nabi ﷺ ini, Abdullah bin Umar tidak lagi tidur malam kecuali sedikit dan menghidupkan malam dengan shalat. Hadits ini memotivasi untuk menjaga qiyamul lail secara rutin sesuai kemampuan.",
            prayerGroup = "Malam"
        ),
        Dalil(
            "Witir itu benar (wajib dijaga)",
            "Sunnah",
            "إِنَّ اللَّهَ وِتْرٌ يُحِبُّ الْوِتْرَ فَأَوْتِرُوا يَا أَهْلَ الْقُرْآنِ",
            "“Sesungguhnya Allah itu Witir (Maha Esa) dan menyukai al-Witr (bilangan ganjil), maka berwitirlah wahai ahli Al-Qur'an.”",
            "HR. Abu Dawud no. 1416, Tirmidzi no. 453; juga hadits ‘Jadikan akhir shalat malam kalian adalah Witir’ HR. Bukhari no. 998 & Muslim no. 751",
            "Hasan–sahih (Tirmidzi: hasan sahih)",
            "Witir adalah sunnah mu'akkad menurut mayoritas ulama, dikerjakan setelah Isya hingga sebelum Subuh dengan bilangan ganjil (1, 3, 5, …). Aplikasi mengingatkan setelah Isya agar tidak terlewat.",
            prayerGroup = "Malam"
        ),
        Dalil(
            "Tarawih di bulan Ramadhan",
            "Sunnah",
            "مَنْ قَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ",
            "“Barang siapa menegakkan (shalat malam) di bulan Ramadhan karena iman dan mengharap pahala, diampuni dosa-dosanya yang telah lalu.”",
            "HR. Bukhari no. 2008 dan Muslim no. 759",
            "Sahih",
            "Nabi ﷺ pernah shalat Tarawih berjamaah beberapa malam lalu tidak melanjutkannya karena khawatir menjadi fardhu. Aplikasi hanya menampilkan pengingat Tarawih pada bulan Ramadhan (kalender tabular; awal Ramadhan mengikuti isbat).",
            prayerGroup = "Malam"
        ),
        Dalil(
            "Tahiyatul Masjid dua rakaat",
            "Sunnah",
            "إِذَا دَخَلَ أَحَدُكُمُ الْمَسْجِدَ فَلْيَرْكَعْ رَكْعَتَيْنِ قَبْلَ أَنْ يَجْلِسَ",
            "“Apabila salah seorang dari kalian masuk masjid, hendaknya ia shalat dua rakaat sebelum duduk.”",
            "HR. Bukhari no. 1163 dan Muslim no. 714",
            "Sahih",
            "Tidak terjadwal — dikerjakan setiap kali masuk masjid (kecuali pada waktu terlarang shalat, seperti tepat saat matahari terbit/terbenam).",
            prayerGroup = "Saat Dibutuhkan"
        ),
        Dalil(
            "Istikharah dua rakaat",
            "Sunnah",
            "كَانَ رَسُولُ اللَّهِ ﷺ يُعَلِّمُنَا الِاسْتِخَارَةَ فِي الْأُمُورِ كُلِّهَا… إِذَا هَمَّ أَحَدُكُمْ بِالْأَمْرِ فَلْيَرْكَعْ رَكْعَتَيْنِ مِنْ غَيْرِ الْفَرِيضَةِ",
            "“Rasulullah ﷺ mengajarkan kami istikharah dalam semua perkara… ‘Apabila salah seorang dari kalian hendak melakukan suatu perkara, hendaknya ia shalat dua rakaat selain shalat fardhu, lalu berdoa: Ya Allah, aku beristikharah kepada-Mu dengan ilmu-Mu…’”",
            "HR. Bukhari no. 6382, dari Jabir bin Abdullah radhiyallahu ‘anhuma",
            "Sahih",
            "Tidak terjadwal. Doa istikharah lengkap (Arab, latin, arti) tersedia di tab Sunnah → kartu Istikharah.",
            prayerGroup = "Saat Dibutuhkan"
        ),
        Dalil(
            "Shalat gerhana (Kusuf/Khusuf)",
            "Sunnah",
            "إِنَّ الشَّمْسَ وَالْقَمَرَ آيَتَانِ مِنْ آيَاتِ اللَّهِ لَا يَنْكَسِفَانِ لِمَوْتِ أَحَدٍ وَلَا لِحَيَاتِهِ فَإِذَا رَأَيْتُمْ ذَلِكَ فَادْعُوا اللَّهَ وَكَبِّرُوا وَصَلُّوا وَتَصَدَّقُوا",
            "“Sesungguhnya matahari dan bulan adalah dua tanda dari tanda-tanda kebesaran Allah, tidak terjadi gerhana karena kematian atau kelahiran seseorang. Apabila kalian melihatnya, berdoalah, bertakbirlah, shalatlah, dan bersedekahlah.”",
            "HR. Bukhari no. 1040 dan Muslim no. 901",
            "Sahih",
            "Shalat gerhana 2 rakaat dengan bacaan panjang, disunnahkan berjamaah di masjid. Kejadian gerhana tidak dapat diprediksi dari jadwal harian, sehingga aplikasi hanya memberi edukasi — bukan alarm.",
            prayerGroup = "Saat Dibutuhkan"
        ),
        // ---------- AMALAN HARIAN ----------
        Dalil(
            "Bacalah Al-Qur'an dengan tartil",
            "Sunnah",
            "وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا",
            "“…dan bacalah Al-Qur'an itu dengan tartil (perlahan dan benar).”",
            "QS. Al-Muzzammil [73]: 4",
            "Al-Qur'an",
            "Tilawah bukan lomba kecepatan. Tartil menjaga huruf, waqaf, dan makna; karena itu aplikasi mencatat tilawah harian sebagai amalan ringan tanpa target jumlah ayat yang mengikat.",
            prayerGroup = "Amalan Harian"
        ),
        Dalil(
            "Sebaik-baik kalian mempelajari dan mengajarkan Al-Qur'an",
            "Sunnah",
            "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            "“Sebaik-baik kalian adalah yang mempelajari Al-Qur'an dan mengajarkannya.”",
            "HR. Bukhari no. 5027",
            "Sahih",
            "Keutamaan ini mendorong tilawah sekaligus belajar dan mengajarkannya. Aplikasi hanya mengingatkan untuk membaca dan merenungkan — bukan menggantikan bimbingan guru dalam tajwid.",
            prayerGroup = "Amalan Harian"
        ),
        Dalil(
            "Dzikir pada pagi dan petang",
            "Sunnah",
            "فَسُبْحَانَ اللَّهِ حِينَ تُمْسُونَ وَحِينَ تُصْبِحُونَ ۝ وَلَهُ الْحَمْدُ فِي السَّمَاوَاتِ وَالْأَرْضِ وَعَشِيًّا وَحِينَ تُظْهِرُونَ",
            "“Maka bertasbihlah kepada Allah pada petang hari dan pada pagi hari, dan segala puji bagi-Nya di langit dan di bumi, dan (bertasbihlah) pada petang dan pada saat kamu berada di tengah hari.”",
            "QS. Ar-Rum [30]: 17–18",
            "Al-Qur'an",
            "Pagi dan petang disebut sebagai waktu berdzikir kepada Allah. Aplikasi mencatat dzikir pagi (setelah Subuh) dan dzikir petang (setelah Ashar) sebagai pengingat lembut, bukan kewajiban tambahan.",
            prayerGroup = "Amalan Harian"
        ),
        Dalil(
            "Nabi ﷺ beristighfar lebih dari tujuh puluh kali sehari",
            "Sunnah",
            "وَاللَّهِ إِنِّي لَأَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ فِي الْيَوْمِ أَكْثَرَ مِنْ سَبْعِينَ مَرَّةً",
            "“Demi Allah, sesungguhnya aku benar-benar memohon ampun kepada Allah dan bertaubat kepada-Nya dalam sehari lebih dari tujuh puluh kali.”",
            "HR. Bukhari no. 6307",
            "Sahih",
            "Istighfar adalah kebutuhan setiap hamba, termasuk Nabi ﷺ yang telah diampuni. Aplikasi tidak mewajibkan jumlah tertentu; satu istighfar yang tulus sudah dicatat sebagai langkah.",
            prayerGroup = "Amalan Harian"
        ),
        Dalil(
            "Perintah bershalawat kepada Nabi ﷺ",
            "Sunnah",
            "إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ يَا أَيُّهَا الَّذِينَ آمَنُوا صَلُّوا عَلَيْهِ وَسَلِّمُوا تَسْلِيمًا",
            "“Sesungguhnya Allah dan para malaikat-Nya bershalawat untuk Nabi. Wahai orang-orang yang beriman, bershalawatlah kamu untuk Nabi dan ucapkanlah salam dengan penuh penghormatan.”",
            "QS. Al-Ahzab [33]: 56",
            "Al-Qur'an",
            "Shalawat menghubungkan hamba dengan Nabi ﷺ. Aplikasi menganjurkannya setiap hari dan mengingatkan bahwa hari Jumat memiliki keutamaan tersendiri untuk memperbanyak shalawat.",
            prayerGroup = "Amalan Harian"
        ),
        Dalil(
            "Satu shalawat dibalas sepuluh shalawat",
            "Sunnah",
            "مَنْ صَلَّى عَلَيَّ وَاحِدَةً صَلَّى اللَّهُ عَلَيْهِ عَشْرًا",
            "“Barang siapa bershalawat kepadaku satu kali, Allah bershalawat kepadanya sepuluh kali.”",
            "HR. Muslim no. 384",
            "Sahih",
            "Balasan yang berlipat ini menunjukkan luasnya karunia Allah. Cukuplah satu shalawat yang sadar dan tulus untuk memulai kebiasaan.",
            prayerGroup = "Amalan Harian"
        ),
        Dalil(
            "Sedekah dari hasil yang baik",
            "Sunnah",
            "مَنْ تَصَدَّقَ بِعَدْلِ تَمْرَةٍ مِنْ كَسْبٍ طَيِّبٍ وَلَا يَقْبَلُ اللَّهُ إِلَّا الطَّيِّبَ فَإِنَّ اللَّهَ يَتَقَبَّلُهَا بِيَمِينِهِ",
            "“Barang siapa bersedekah dengan sebutir kurma dari hasil yang baik — dan Allah tidak menerima kecuali yang baik — maka Allah menerimanya dengan tangan kanan-Nya…” (ringkasan)",
            "HR. Bukhari no. 1410",
            "Sahih",
            "Sedekah tidak dinilai dari besarnya harta, melainkan kehalalan sumber dan ketulusan hati. Aplikasi mencatatnya sebagai amalan tanpa nominal, tanpa unggahan, dan tanpa pamer.",
            prayerGroup = "Amalan Harian"
        ),
        Dalil(
            "Keutamaan puasa satu hari di jalan Allah",
            "Sunnah",
            "مَنْ صَامَ يَوْمًا فِي سَبِيلِ اللَّهِ بَعَّدَ اللَّهُ وَجْهَهُ عَنِ النَّارِ سَبْعِينَ خَرِيفًا",
            "“Barang siapa berpuasa satu hari di jalan Allah, Allah menjauhkan wajahnya dari neraka sejauh tujuh puluh tahun.”",
            "HR. Bukhari no. 2840, Muslim no. 1153",
            "Sahih",
            "Puasa sunnah dianjurkan pada hari-hari utama seperti Senin–Kamis dan Ayyamul Bidh (tanggal 13–15 Hijriah) selama bukan hari yang dilarang. Aplikasi menyembunyikan kartunya pada Idul Fitri, Idul Adha, hari Tasyrik, dan hari syak.",
            prayerGroup = "Amalan Harian"
        ),
    )

    /** Urutan kelompok per shalat mengikuti perjalanan sehari: Subuh → ... → Malam. */
    val groupsInDayOrder: List<String> = listOf(
        "Semua Shalat",
        "Subuh",
        "Dhuha",
        "Dzuhur & Jumat",
        "Ashar",
        "Maghrib",
        "Isya",
        "Malam",
        "Amalan Harian",
        "Saat Dibutuhkan",
    )

    /** Dalil terkelompok per shalat dalam urutan harian (kelompok kosong dilewati). */
    fun grouped(): List<Pair<String, List<Dalil>>> =
        groupsInDayOrder.mapNotNull { group ->
            val items = all.filter { it.prayerGroup == group }
            if (items.isEmpty()) null else group to items
        }
}

object SunnahInfo {
    data class Info(
        val id: String,
        val title: String,
        val arabic: String,
        val rakaatText: String,
        val hukum: String,
        val windowText: String,
        val virtue: String,
        val dalilTitle: String,
        val scheduled: Boolean = true,
    )

    val qabliyahSubuh = Info(
        "qabliyah_subuh", "Qabliyah Subuh (Sunnah Fajar)", "سُنَّةُ الْفَجْرِ", "2 rakaat, 1× salam",
        "Mu'akkad — sangat ditekankan", "Setelah masuk waktu Subuh (pengingat 5 menit setelah adzan)",
        "Lebih baik dari dunia dan seisinya (HR. Muslim 724).", "Dua rakaat sebelum Subuh"
    )
    val qabliyahDhuhr = Info(
        "qabliyah_dhuhr", "Qabliyah Dzuhur", "رَاتِبَةُ الظُّهْرِ الْقَبْلِيَّةُ", "4 rakaat, 2× salam",
        "Mu'akkad (bagian dari 12 rakaat)", "Setelah masuk waktu Dzuhur (pengingat 5 menit setelah adzan)",
        "Sebahagian dari 12 rakaat yang dijanjikan rumah di surga (HR. Muslim 728).", "Empat rakaat sebelum Dzuhur"
    )
    val baDiyahDhuhr = Info(
        "badiyah_dhuhr", "Ba'diyah Dzuhur", "رَاتِبَةُ الظُّهْرِ الْبَعْدِيَّةُ", "2 rakaat, 1× salam",
        "Mu'akkad (bagian dari 12 rakaat)", "Segera setelah Dzuhur",
        "Sebahagian dari 12 rakaat yang dijanjikan rumah di surga (HR. Muslim 728).", "12 rakaat rawatib"
    )
    val qabliyahAshar = Info(
        "qabliyah_ashar", "Qabliyah Ashar", "رَاتِبَةُ الْعَصْرِ الْقَبْلِيَّةُ", "4 rakaat, 2× salam",
        "Ghairu mu'akkad — dianjurkan", "Setelah masuk waktu Ashar (pengingat 5 menit setelah adzan)",
        "“Allah merahmati orang yang shalat 4 rakaat sebelum Ashar.” (HR. Abu Dawud 1271, Tirmidzi 430)", "Empat rakaat sebelum Ashar"
    )
    val qabliyahMaghrib = Info(
        "qabliyah_maghrib", "Qabliyah Maghrib", "رَاتِبَةُ الْمَغْرِبِ الْقَبْلِيَّةُ", "2 rakaat, 1× salam",
        "Ghairu mu'akkad — dianjurkan", "Setelah masuk waktu Maghrib (pengingat 2 menit setelah adzan; jeda iqamah singkat)",
        "“Shalatlah 2 rakaat sebelum Maghrib.” (HR. Bukhari 1183)", "Dua rakaat sebelum Maghrib"
    )
    val baDiyahMaghrib = Info(
        "badiyah_maghrib", "Ba'diyah Maghrib", "رَاتِبَةُ الْمَغْرِبِ الْبَعْدِيَّةُ", "2 rakaat, 1× salam",
        "Mu'akkad (bagian dari 12 rakaat)", "Segera setelah Maghrib",
        "Sebahagian dari 12 rakaat yang dijanjikan rumah di surga (HR. Muslim 728).", "12 rakaat rawatib"
    )
    val baDiyahIsya = Info(
        "badiyah_isya", "Ba'diyah Isya", "رَاتِبَةُ الْعِشَاءِ الْبَعْدِيَّةُ", "2 rakaat, 1× salam",
        "Mu'akkad (bagian dari 12 rakaat)", "Segera setelah Isya",
        "Sebahagian dari 12 rakaat yang dijanjikan rumah di surga (HR. Muslim 728).", "12 rakaat rawatib"
    )
    val baDiyahJumat = Info(
        "badiyah_jumat", "Ba'diyah Jumat", "رَاتِبَةُ الْجُمُعَةِ الْبَعْدِيَّةُ", "4 rakaat, 2× salam",
        "Sunnah Jumat", "Segera setelah shalat Jumat",
        "“Apabila kalian shalat Jumat, shalatlah empat rakaat sesudahnya.” (HR. Muslim 881)", "Shalat empat rakaat setelah Jumat"
    )
    val dhuha = Info(
        "dhuha", "Shalat Dhuha", "صَلَاةُ الضُّحَى", "Minimal 2 rakaat (boleh 4–8, 2× salam tiap 2 rakaat)",
        "Sunnah", "Mulai Syuruq + 20 menit hingga ±10 menit sebelum Dzuhur",
        "2 rakaat Dhuha mencukupi sedekah seluruh persendian (HR. Muslim 720). Pada awal waktunya juga pahala haji-umrah sempurna bagi yang menunggu Syuruq dengan dzikir (HR. Tirmidzi 586).", "Dhuha: dua rakaat"
    )
    val tahajjud = Info(
        "tahajjud", "Tahajjud (Qiyamul Lail)", "قِيَامُ اللَّيْلِ",
        "2 rakaat + salam, diulang sesuai kemampuan; tutup dengan Witir",
        "Sunnah — paling utama pada sepertiga malam terakhir",
        "Setelah tidur, mulai awal sepertiga malam terakhir (Maghrib–Subuh lokasi) hingga sebelum Subuh. " +
            "Yang khawatir tidak terbangun boleh witir sebelum tidur (HR. Muslim 755)",
        "Shalat terbaik setelah fardhu (HR. Muslim 1163); Allah turun ke langit dunia pada sepertiga malam terakhir (HR. Bukhari 1145, Muslim 758). Abu Bakar berwitir di awal malam, Umar di akhir malam (HR. Abu Dawud 1434).", "Qiyamul Lail"
    )
    val witir = Info(
        "witir", "Shalat Witir", "الْوِتْرُ", "1, 3, atau 5 rakaat (ganjil) — salam di akhir",
        "Sunnah mu'akkad", "Setelah Isya hingga sebelum Subuh; jadikan penutup malam",
        "“Jadikan akhir shalat malam kalian Witir.” (HR. Bukhari 998, Muslim 751)", "Witir itu benar"
    )
    val tarawih = Info(
        "tarawih", "Shalat Tarawih", "صَلَاة التَّرَاوِيح", "2 rakaat + salam, diulang (umumnya 8 atau 20 rakaat + Witir menurut kebiasaan setempat)",
        "Sunnah pada bulan Ramadhan", "Setelah Isya hingga sebelum Subuh, bulan Ramadhan saja",
        "Diampuni dosa yang telah lalu (HR. Bukhari 2008, Muslim 759).", "Tarawih di bulan Ramadhan"
    )
    val tahiyatulMasjid = Info(
        "tahiyatul_masjid", "Tahiyatul Masjid", "تَحِيَّةُ الْمَسْجِدِ", "2 rakaat, 1× salam",
        "Sunnah setiap masuk masjid", "Tidak terjadwal — saat masuk masjid",
        "“Hendaknya ia shalat dua rakaat sebelum duduk.” (HR. Bukhari 1163, Muslim 714)", "Tahiyatul Masjid dua rakaat", scheduled = false
    )
    val istikharah = Info(
        "istikharah", "Istikharah", "صَلَاةُ الِاسْتِخَارَةِ", "2 rakaat di luar shalat fardhu, lalu berdoa",
        "Sunnah saat hendak menentukan pilihan", "Tidak terjadwal — saat membutuhkan petunjuk",
        "Nabi ﷺ mengajarkan doa istikharah untuk semua perkara (HR. Bukhari 6382).", "Istikharah dua rakaat", scheduled = false
    )
    val kusuf = Info(
        "kusuf", "Shalat Gerhana (Kusuf/Khusuf)", "صَلَاةُ الْكُسُوفِ وَالْخُسُوفِ", "2 rakaat dengan bacaan panjang, dianjurkan berjamaah di masjid",
        "Sunnah mu'akkad saat gerhana", "Hanya saat terjadi gerhana matahari/bulan",
        "“Apabila kalian melihatnya, berdoalah, bertakbirlah, shalatlah, dan bersedekahlah.” (HR. Bukhari 1040, Muslim 901)", "Shalat gerhana", scheduled = false
    )

    val rawatibMuakkad: List<Info> = listOf(qabliyahSubuh, qabliyahDhuhr, baDiyahDhuhr, baDiyahMaghrib, baDiyahIsya)
    val allScheduled: List<Info> = listOf(
        qabliyahSubuh, qabliyahDhuhr, baDiyahDhuhr, qabliyahAshar, qabliyahMaghrib,
        baDiyahMaghrib, baDiyahIsya, baDiyahJumat, dhuha, tahajjud, witir, tarawih
    )
    val unscheduled: List<Info> = listOf(tahiyatulMasjid, istikharah, kusuf)

    fun byId(id: String): Info? = allScheduled.firstOrNull { it.id == id } ?: unscheduled.firstOrNull { it.id == id }
}

/** Praktik para sahabat, ditampilkan per kategori shalat sunnah. */
data class SahabatPractice(
    val title: String,
    val detail: String,
    val source: String,
)

data class SunnahCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val infoIds: List<String>,
    val practices: List<SahabatPractice>,
)

/**
 * Pengelompokan sunnah agar layar tidak menjadi daftar panjang yang ramai.
 * Urutannya mengikuti ritme hari: rawatib → malam → pagi → kebutuhan.
 */
object SunnahCategories {
    val rawatib = SunnahCategory(
        id = "rawatib",
        title = "Rawatib harian",
        subtitle = "Mengiringi shalat wajib — 12 rakaat mu'akkad dan tambahan opsional.",
        infoIds = listOf(
            "qabliyah_subuh", "qabliyah_dhuhr", "badiyah_dhuhr", "qabliyah_ashar",
            "qabliyah_maghrib", "badiyah_maghrib", "badiyah_isya", "badiyah_jumat",
        ),
        practices = listOf(
            SahabatPractice(
                "Aisyah tidak meninggalkan rawatib Nabi ﷺ",
                "Aisyah radhiyallahu ‘anha berkata: Nabi ﷺ tidak pernah meninggalkan empat rakaat " +
                    "sebelum Dzuhur dan dua rakaat sebelum Subuh.",
                "HR. Bukhari no. 1182",
            ),
            SahabatPractice(
                "Ummu Habibah meriwayatkan janji rumah di surga",
                "Ummu Habibah radhiyallahu ‘anha mendengar Nabi ﷺ bersabda: barang siapa shalat dua belas " +
                    "rakaat dalam sehari semalam, akan dibangunkan baginya rumah di surga.",
                "HR. Muslim no. 728",
            ),
        ),
    )

    val malam = SunnahCategory(
        id = "malam",
        title = "Shalat malam",
        subtitle = "Tahajjud, Witir, dan Tarawih — mengikuti kemampuan, bukan target yang memberatkan.",
        infoIds = listOf("tahajjud", "witir", "tarawih"),
        practices = listOf(
            SahabatPractice(
                "Abu Bakar memilih witir di awal malam",
                "Nabi ﷺ bertanya kepada Abu Bakar: ‘Kapan engkau berwitir?’ Ia menjawab: ‘Aku berwitir di awal " +
                    "malam.’ Nabi ﷺ bersabda: ‘Orang ini mengambil jalan kehati-hatian.’",
                "HR. Abu Dawud no. 1434 — sahih menurut Al-Albani",
            ),
            SahabatPractice(
                "Umar memilih witir di akhir malam",
                "Umar radhiyallahu ‘anhu menjawab: ‘Di akhir malam.’ Nabi ﷺ bersabda: ‘Orang ini mengambil " +
                    "jalan kekuatan.’",
                "HR. Abu Dawud no. 1434",
            ),
            SahabatPractice(
                "Umar membangunkan keluarganya",
                "Pada akhir malam Umar membangunkan keluarganya seraya berkata: ‘Shalat, shalat!’ Lalu ia " +
                    "membaca: ‘Dan perintahkanlah keluargamu mendirikan shalat…’ (QS. Thaha: 132).",
                "Muwatta Malik no. 259 — atsar sahih",
            ),
            SahabatPractice(
                "Abdullah bin Umar menghidupkan malam",
                "Nabi ﷺ bersabda: ‘Sebaik-baik lelaki adalah Abdullah, seandainya ia shalat malam.’ Setelah itu " +
                    "Abdullah bin Umar hanya tidur sedikit di malam hari dan menghidupkan malam dengan shalat.",
                "HR. Bukhari no. 1121 & 3738, Muslim no. 2479a",
            ),
            SahabatPractice(
                "Umar menghidupkan Tarawih berjamaah",
                "Umar mengumpulkan orang-orang untuk shalat Tarawih berjamaah di masjid, lalu berkata: " +
                    "‘Sebaik-baik bid‘ah adalah ini.’",
                "HR. Bukhari no. 2010",
            ),
        ),
    )

    val pagi = SunnahCategory(
        id = "pagi",
        title = "Dhuha & pagi",
        subtitle = "Sedekah seluruh persendian dan wasiat yang dijaga para sahabat.",
        infoIds = listOf("dhuha"),
        practices = listOf(
            SahabatPractice(
                "Abu Hurairah menjaga wasiat Dhuha",
                "Kekasihku ﷺ mewasiatkan kepadaku tiga hal: puasa tiga hari setiap bulan, dua rakaat Dhuha, " +
                    "dan agar aku berwitir sebelum tidur.",
                "HR. Bukhari no. 1178, Muslim no. 721",
            ),
            SahabatPractice(
                "Aisyah menyaksikan Dhuha Nabi ﷺ",
                "Aisyah radhiyallahu ‘anha berkata: Rasulullah ﷺ shalat Dhuha empat rakaat dan menambah " +
                    "sesuai kehendak Allah.",
                "HR. Muslim no. 719",
            ),
        ),
    )

    val kebutuhan = SunnahCategory(
        id = "kebutuhan",
        title = "Saat dibutuhkan",
        subtitle = "Tanpa alarm — dikerjakan sesuai keadaan dan kebutuhan.",
        infoIds = listOf("tahiyatul_masjid", "istikharah", "kusuf"),
        practices = listOf(
            SahabatPractice(
                "Jabir belajar istikharah dari Nabi ﷺ",
                "Nabi ﷺ mengajarkan kami istikharah dalam segala perkara, sebagaimana beliau mengajarkan " +
                    "surat dari Al-Qur'an.",
                "HR. Bukhari no. 6382",
            ),
            SahabatPractice(
                "Tahiyatul Masjid sebelum duduk",
                "Apabila salah seorang dari kalian masuk masjid, hendaknya ia shalat dua rakaat sebelum duduk.",
                "HR. Bukhari no. 1163, Muslim no. 714",
            ),
            SahabatPractice(
                "Shalat gerhana dan sedekah",
                "Apabila kalian melihat gerhana, berdoalah, bertakbirlah, shalatlah, dan bersedekahlah.",
                "HR. Bukhari no. 1040, Muslim no. 901",
            ),
        ),
    )

    val all: List<SunnahCategory> = listOf(rawatib, malam, pagi, kebutuhan)

    fun byId(id: String): SunnahCategory? = all.firstOrNull { it.id == id }

    fun forInfo(infoId: String): SunnahCategory? = all.firstOrNull { infoId in it.infoIds }
}
