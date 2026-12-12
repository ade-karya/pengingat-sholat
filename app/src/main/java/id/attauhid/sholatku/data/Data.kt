package id.attauhid.sholatku.data

data class City(
    val name: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
)

/**
 * Kota-kota Indonesia (koordinat pusat kota, perkiraan). Zona waktu mengikuti
 * wilayah WIB/WITA/WIT. Pengguna juga dapat memakai GPS ("Lokasi saya").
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
    )

    fun find(name: String): City? = all.firstOrNull { it.name == name }
}

data class Dalil(
    val title: String,
    val category: String, // "Wajib" / "Sunnah"
    val arabic: String,
    val translation: String,
    val source: String,
    val grade: String,
    val explanation: String,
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
            "Disebut juga sunnah Fajar / qabliyah Subuh. Aplikasi mengingatkan 5 menit setelah masuk waktu Subuh — setelah adzan, sebelum shalat fardhu — agar sunnah Fajar tidak terlewat."
        ),
        Dalil(
            "Empat rakaat sebelum Dzuhur dan dua sesudahnya",
            "Sunnah",
            "كَانَ النَّبِيُّ ﷺ يُصَلِّي أَرْبَعًا قَبْلَ الظُّهْرِ وَرَكْعَتَيْنِ بَعْدَهَا",
            "“Nabi ﷺ biasa shalat empat rakaat sebelum Dzuhur dan dua rakaat sesudahnya.”",
            "HR. Muslim no. 731, dari ‘Aisyah radhiyallahu ‘anha (juga HR. Bukhari no. 1182 dengan redaksi yang mirip)",
            "Sahih",
            "Empat rakaat sebelum Dzuhur dikerjakan dengan dua kali salam (2 rakaat + salam). Adapun 2 rakaat sebelum Dzuhur terdapat dalam riwayat Abu Dawud & Tirmidzi."
        ),
        Dalil(
            "Empat rakaat sebelum Ashar (ghairu mu'akkad)",
            "Sunnah",
            "يَرْحَمُ اللَّهُ امْرَأً صَلَّى قَبْلَ الْعَصْرِ أَرْبَعًا",
            "“Allah merahmati seseorang yang shalat empat rakaat sebelum Ashar.”",
            "HR. Abu Dawud no. 1271, Tirmidzi no. 430",
            "Hasan (disahihkan sebagian ahli hadits, antara lain Al-Albani rahimahullah)",
            "Shalat sunnah ini rawatib ghairu mu'akkad (tidak mu'akkad): dianjurkan, tidak dikategorikan sebagai rawatib 12 rakaat. Aplikasi menampilkannya sebagai pilihan opsional."
        ),
        Dalil(
            "Dua rakaat sebelum Maghrib",
            "Sunnah",
            "صَلُّوا قَبْلَ الْمَغْرِبِ رَكْعَتَيْنِ",
            "“Shalatlah dua rakaat sebelum Maghrib…” Nabi ﷺ mengatakannya tiga kali, pada kali ketiga beliau bersabda “…bagi yang mau”, agar manusia tidak menjadikannya kewajiban.",
            "HR. Bukhari no. 1183, dari Abdullah bin Mughaffal radhiyallahu ‘anhu",
            "Sahih",
            "Rawatib ghairu mu'akkad. Opsional di aplikasi (bawaan: mati) karena jeda Maghrib sangat singkat."
        ),
        Dalil(
            "Shalat empat rakaat setelah Jumat",
            "Sunnah",
            "إِذَا صَلَّيْتُمْ بَعْدَ الْجُمُعَةِ فَصَلُّوا أَرْبَعًا",
            "“Apabila kalian shalat (Jumat), maka shalatlah empat rakaat sesudahnya.”",
            "HR. Muslim no. 881, dari Abu Hurairah radhiyallahu ‘anhu",
            "Sahih",
            "Khusus hari Jumat: aplikasi mengganti label Dzuhur menjadi Jumat (2 rakaat wajib) dan mengingatkan ba'diyah Jumat 4 rakaat, bukan ba'diyah Dzuhur."
        ),
        // ---------- SHALAT SUNNAH LAIN ----------
        Dalil(
            "Dhuha: dua rakaat mencukupi sedekah persendian",
            "Sunnah",
            "يُصْبِحُ عَلَى كُلِّ سُلَامَى مِنْ أَحَدِكُمْ صَدَقَةٌ… وَيُجْزِئُ مِنْ ذَلِكَ رَكْعَتَانِ يَرْكَعُهُمَا مِنَ الضُّحَى",
            "“Setiap persendian dari kalian wajib dikeluarkan sedekahnya setiap pagi… dan semua itu dapat dicukupkan dengan dua rakaat yang dikerjakan pada waktu Dhuha.”",
            "HR. Muslim no. 720, dari Abu Dzar radhiyallahu ‘anhu",
            "Sahih",
            "Waktu Dhuha: setelah matahari naik kira-kira 15–20 menit dari Syuruq hingga sebelum Dzuhur (±10 menit sebelum Dzuhur berhenti). Minimal 2 rakaat, boleh 4 atau 8 rakaat."
        ),
        Dalil(
            "Wasiat Dhuha, puasa tiga hari, dan Witir",
            "Sunnah",
            "أَوْصَانِي خَلِيلِي ﷺ بِثَلَاثٍ: صِيَامِ ثَلَاثَةِ أَيَّامٍ… وَرَكْعَتَيِ الضُّحَى، وَأَنْ أُوتِرَ قَبْلَ أَنْ أَنَامَ",
            "“Kekasihku (Nabi ﷺ) mewasiatkan kepadaku tiga hal: puasa tiga hari setiap bulan… dua rakaat Dhuha, dan agar aku berwitr sebelum tidur.”",
            "HR. Bukhari no. 1178 dan Muslim no. 721, dari Abu Hurairah radhiyallahu ‘anhu",
            "Sahih",
            "Mendukung anjuran Dhuha sekurang-kurangnya 2 rakaat dan Witir sebelum tidur bagi yang tidak yakin bangun malam."
        ),
        Dalil(
            "Isyraq/Syuruq: pahala haji dan umrah sempurna",
            "Sunnah",
            "مَنْ صَلَّى الْفَجْرَ فِي جَمَاعَةٍ ثُمَّ قَعَدَ يَذْكُرُ اللَّهَ حَتَّى تَطْلُعَ الشَّمْسُ ثُمَّ صَلَّى رَكْعَتَيْنِ كَانَتْ لَهُ كَأَجْرِ حَجَّةٍ وَعُمْرَةٍ",
            "“Barang siapa shalat Subuh berjamaah, kemudian duduk berdzikir kepada Allah hingga matahari terbit, lalu shalat dua rakaat, baginya pahala seperti haji dan umrah yang sempurna.”",
            "HR. Tirmidzi no. 586, dari Anas bin Malik radhiyallahu ‘anhu",
            "Hasan sahih menurut Tirmidzi & Al-Albani (ada pembahasan ulama mengenai jalurnya)",
            "Aplikasi menandai waktu ini sebagai awal Dhuha (Syuruq + 20 menit), bukan alarm terpisah, agar tidak mengganggu."
        ),
        Dalil(
            "Qiyamul Lail: shalat terbaik setelah yang fardhu",
            "Sunnah",
            "أَفْضَلُ الصَّلَاةِ بَعْدَ الْفَرِيضَةِ صَلَاةُ اللَّيْلِ",
            "“Shalat yang paling utama setelah shalat fardhu adalah shalat malam (Tahajjud).”",
            "HR. Muslim no. 1163, dari Abu Hurairah radhiyallahu ‘anhu",
            "Sahih",
            "Tahajjud dikerjakan setelah tidur pada malam hari, paling utama pada sepertiga malam terakhir. Aplikasi menampilkan awal sepertiga malam terakhir di kartu Tahajjud."
        ),
        Dalil(
            "Allah turun pada sepertiga malam terakhir",
            "Sunnah",
            "يَنْزِلُ رَبُّنَا تَبَارَكَ وَتَعَالَى كُلَّ لَيْلَةٍ إِلَى السَّمَاءِ الدُّنْيَا حِينَ يَبْقَى ثُلُثُ اللَّيْلِ الْآخِرُ",
            "“Rabb kita turun ke langit dunia setiap malam ketika tersisa sepertiga malam yang terakhir, lalu berfirman: ‘Barang siapa berdoa kepada-Ku, akan Aku kabulkan…’”",
            "HR. Bukhari no. 1145 dan Muslim no. 758, dari Abu Hurairah radhiyallahu ‘anhu (Muttafaqun ‘alaih)",
            "Sahih",
            "Keyakinan tentang turunnya Allah ditetapkan sebagaimana datangnya hadits tanpa takyif. Waktu inilah yang paling utama untuk Tahajjud — aplikasi menghitung mulainya dari Maghrib→Subuh."
        ),
        Dalil(
            "Witir itu benar (wajib dijaga)",
            "Sunnah",
            "إِنَّ اللَّهَ وِتْرٌ يُحِبُّ الْوِتْرَ فَأَوْتِرُوا يَا أَهْلَ الْقُرْآنِ",
            "“Sesungguhnya Allah itu Witir (Maha Esa) dan menyukai al-Witr (bilangan ganjil), maka berwitirlah wahai ahli Al-Qur'an.”",
            "HR. Abu Dawud no. 1416, Tirmidzi no. 453; juga hadits ‘Jadikan akhir shalat malam kalian adalah Witir’ HR. Bukhari no. 998 & Muslim no. 751",
            "Hasan–sahih (Tirmidzi: hasan sahih)",
            "Witir adalah sunnah mu'akkad menurut mayoritas ulama, dikerjakan setelah Isya hingga sebelum Subuh dengan bilangan ganjil (1, 3, 5, …). Aplikasi mengingatkan setelah Isya agar tidak terlewat."
        ),
        Dalil(
            "Tarawih di bulan Ramadhan",
            "Sunnah",
            "مَنْ قَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ",
            "“Barang siapa menegakkan (shalat malam) di bulan Ramadhan karena iman dan mengharap pahala, diampuni dosa-dosanya yang telah lalu.”",
            "HR. Bukhari no. 2008 dan Muslim no. 759",
            "Sahih",
            "Nabi ﷺ pernah shalat Tarawih berjamaah beberapa malam lalu tidak melanjutkannya karena khawatir menjadi fardhu. Aplikasi hanya menampilkan pengingat Tarawih pada bulan Ramadhan (kalender tabular; awal Ramadhan mengikuti isbat)."
        ),
        Dalil(
            "Tahiyatul Masjid dua rakaat",
            "Sunnah",
            "إِذَا دَخَلَ أَحَدُكُمُ الْمَسْجِدَ فَلْيَرْكَعْ رَكْعَتَيْنِ قَبْلَ أَنْ يَجْلِسَ",
            "“Apabila salah seorang dari kalian masuk masjid, hendaknya ia shalat dua rakaat sebelum duduk.”",
            "HR. Bukhari no. 1163 dan Muslim no. 714",
            "Sahih",
            "Tidak terjadwal — dikerjakan setiap kali masuk masjid (kecuali pada waktu terlarang shalat, seperti tepat saat matahari terbit/terbenam)."
        ),
        Dalil(
            "Istikharah dua rakaat",
            "Sunnah",
            "كَانَ رَسُولُ اللَّهِ ﷺ يُعَلِّمُنَا الِاسْتِخَارَةَ فِي الْأُمُورِ كُلِّهَا… إِذَا هَمَّ أَحَدُكُمْ بِالْأَمْرِ فَلْيَرْكَعْ رَكْعَتَيْنِ مِنْ غَيْرِ الْفَرِيضَةِ",
            "“Rasulullah ﷺ mengajarkan kami istikharah dalam semua perkara… ‘Apabila salah seorang dari kalian hendak melakukan suatu perkara, hendaknya ia shalat dua rakaat selain shalat fardhu, lalu berdoa: Ya Allah, aku beristikharah kepada-Mu dengan ilmu-Mu…’”",
            "HR. Bukhari no. 6382, dari Jabir bin Abdullah radhiyallahu ‘anhuma",
            "Sahih",
            "Tidak terjadwal. Doa istikharah lengkap (Arab, latin, arti) tersedia di tab Sunnah → kartu Istikharah."
        ),
        Dalil(
            "Shalat gerhana (Kusuf/Khusuf)",
            "Sunnah",
            "إِنَّ الشَّمْسَ وَالْقَمَرَ آيَتَانِ مِنْ آيَاتِ اللَّهِ لَا يَنْكَسِفَانِ لِمَوْتِ أَحَدٍ وَلَا لِحَيَاتِهِ فَإِذَا رَأَيْتُمْ ذَلِكَ فَادْعُوا اللَّهَ وَكَبِّرُوا وَصَلُّوا وَتَصَدَّقُوا",
            "“Sesungguhnya matahari dan bulan adalah dua tanda dari tanda-tanda kebesaran Allah, tidak terjadi gerhana karena kematian atau kelahiran seseorang. Apabila kalian melihatnya, berdoalah, bertakbirlah, shalatlah, dan bersedekahlah.”",
            "HR. Bukhari no. 1040 dan Muslim no. 901",
            "Sahih",
            "Shalat gerhana 2 rakaat dengan bacaan panjang, disunnahkan berjamaah di masjid. Kejadian gerhana tidak dapat diprediksi dari jadwal harian, sehingga aplikasi hanya memberi edukasi — bukan alarm."
        ),
    )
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
        "tahajjud", "Tahajjud (Qiyamul Lail)", "قِيَامُ اللَّيْلِ", "2 rakaat + salam, diulang sesuai kemampuan",
        "Sunnah — paling utama pada sepertiga malam terakhir", "Setelah tidur, hingga sebelum Subuh",
        "Shalat terbaik setelah fardhu (HR. Muslim 1163); waktu Allah turun ke langit dunia (HR. Bukhari 1145, Muslim 758).", "Qiyamul Lail"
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
