# Pengingat Sholat — Wajib & Sunnah

Aplikasi Android (Kotlin + Jetpack Compose) yang mengingatkan — bekerja **offline untuk hisab
dan pengingat**; internet hanya dipakai untuk membaca nama wilayah dari GPS, mencari masjid
terdekat (Google Maps Places API, hanya bila deteksi masjid diaktifkan/ditekan), dan memeriksa pembaruan
aplikasi di Pengaturan (hanya saat tombol ditekan) — yang mengingatkan:

- **Shalat wajib 5 waktu** — Subuh, Dzuhur/Jumat, Ashar, Maghrib, Isya
- **Shalat sunnah rawatib mu'akkad** (12 rakaat, HR. Muslim 728): qabliyah Subuh 2, qabliyah Dzuhur 4,
  ba'diyah Dzuhur 2, ba'diyah Maghrib 2, ba'diyah Isya 2
- **Rawatib ghairu mu'akkad (opsional)**: qabliyah Ashar 4 (HR. Abu Dawud 1271, Tirmidzi 430),
  qabliyah Maghrib 2 (HR. Bukhari 1183)
- **Pengingat qabliyah setelah masuk waktu** — qabliyah Subuh/Dzuhur/Ashar/Maghrib dibunyikan
  beberapa menit *setelah* adzan (bukan sebelumnya), karena rawatib qabliyah dikerjakan setelah
  waktu shalat wajib tiba dan sebelum shalat fardhu
- **Ba'diyah Jumat 4 rakaat** khusus hari Jumat (HR. Muslim 881) — label Dzuhur otomatis menjadi Jumat
- **Dhuha** (mulai Syuruq + 20 menit, HR. Tirmidzi 586 untuk fadilah Isyraq; HR. Muslim 720)
- **Tahajjud** — pengingat mengikuti **awal sepertiga malam terakhir** yang dihitung dari
  Maghrib→Subuh lokasi; pilihan waktu (awal, +30, +60, +90 menit) menampilkan jam aktual dan
  ikut bergeser mengikuti panjang malam (HR. Bukhari 1145, Muslim 758). Dilengkapi dalil praktik
  Abu Bakar (witir awal malam), Umar (witir akhir malam & membangunkan keluarga), dan Abdullah bin Umar
- **Witir** setelah Isya (HR. Bukhari 998, Muslim 751)
- **Tarawih** — hanya pada bulan Ramadhan (HR. Bukhari 2008, Muslim 759)
- Edukasi tanpa alarm: **Tahiyatul Masjid** (HR. Muslim 714), **Istikharah** lengkap Arab–latin–arti
  (HR. Bukhari 6382), **Shalat Gerhana** (HR. Bukhari 1040, Muslim 901)

Setiap shalat dilengkapi dalil Al-Qur'an/hadits (Arab, terjemahan, sumber, derajat) yang dapat dibuka
dari kartu jadwal maupun tab **Dalil** yang dapat dicari (tersusun per shalat mengikuti perjalanan sehari). Tab Dalil juga memuat dalil **bacaan dalam
shalat** — Al-Fatihah tiap rakaat, perintah membaca yang mudah dari Al-Qur'an, contoh bacaan Nabi ﷺ
di tiap shalat (termasuk Jumat), serta atsar para shahabat — yang menunjukkan keragaman teladan,
bukan satu surat yang dikunci untuk shalat tertentu.

## Perhitungan waktu

Waktu dihitung dari posisi matahari untuk lokasi pengguna (algoritma posisi matahari Meeus),
bukan mengambil data dari internet:

| Metode | Subuh | Isya | Keterangan |
|---|---|---|---|
| **Kemenag RI** (bawaan) | −20° | −18° | + ikhtiyat 2 menit (Syuruq −2 menit), sesuai jadwal Bimas Islam |
| Muslim World League | −18° | −17° | |
| ISNA | −15° | −15° | |
| Ummul Qura (Makkah) | −18,5° | Maghrib + 90 menit | |
| Mesir | −19,5° | −17,5° | |
| Karachi | −18° | −18° | |

Ashar dapat dipilih mengikuti mazhab **Syafi'i** (faktor 1, bawaan Kemenag) atau **Hanafi** (faktor 2).

**Verifikasi:** Jakarta 1 Maret 2025 (Kemenag + ikhtiyat 2 mnt) aplikasi menghitung
Subuh 04:42, Dzuhur 12:07, Ashar 15:11, Maghrib 18:14, Isya 19:23 —
selisih ≤1 menit dari jadwal resmi Kemenag (04:43 / 12:08 / 15:12 / 18:15 / 19:24).
Makkah 1 Maret 2025 tepat: 05:25 / 12:33 / 18:25 / 19:55. Lihat `PrayerCalculatorTest`.

> Dasar penentuan waktu: QS. An-Nisa' [4]:103, QS. Al-Isra' [17]:78, QS. Hud [11]:114,
> dan hadits Jibril tentang waktu shalat (HR. Muslim 612). Hisab adalah ijtihad ahli falak —
> bila berbeda 1–3 menit dengan jadwal resmi setempat, dahulukan jadwal resmi/masjid setempat.
> Tanggal Masehi berganti tengah malam, sedangkan tanggal Hijriah yang ditampilkan berganti saat
> Maghrib (sejak matahari terbenam label memakai tanggal Islam berikutnya; penentu malam
> Ramadhan/Tarawih mengikuti tanggal Islam malam itu). Angkanya bersifat tabular (±1 hari dari
> hisab/rukyat setempat); awal Ramadhan/Syawal/Dzulhijjah mengikuti sidang isbat.

## Fitur

- Hitung mundur shalat wajib berikutnya + daftar jadwal & sunnah hari ini (ketuk untuk dalil)
- **Tampilan baru ala Duolingo yang sopan**: kartu membulat tebal dengan bayangan padat, aksen
  hijau zamrud–mangga–biru langit, font Nunito, animasi halus (transisi tab, progresion ring/bar,
  check-in memantul, confetti kecil saat misi 5/5 selesai), umpan balik instan, target sentuh besar
- **Misi harian & nilai (XP)**: catat 5 shalat fardhu (tombol hanya aktif setelah masuk waktu),
  ring progres, strip 7 hari, *streak* (hari dengan ≥1 shalat tercatat), level 1–10. Nilai: cek manual
  **+10 XP**, terdeteksi di masjid **+25 XP**, melengkapi 5/5 bonus **+20 XP**. Tanpa leaderboard/akun
- **Amalan pendamping bervisual game**: 12 amalan sunnah (rawatib, Dhuha, Tahajjud, Witir, Tarawih,
  tilawah, dzikir pagi/petang, istighfar, shalawat, sedekah, puasa sunnah) dengan kunci waktu,
  progres terpisah dari fardhu, dan panel **“Janji Allah & Rasul-Nya”** yang menampilkan janji
  dari Al-Qur'an/hadits sahih beserta sumbernya. XP tetap ditegaskan sebagai progres aplikasi,
  **bukan pahala**; amalan tidak menambah kewajiban dan tidak menghukum bila terlewat
- **Peta janji akhirat**: 100 derajat surga, **Firdaus sebagai derajat tertinggi**, nama-nama taman
  surga yang disebut Al-Qur'an, serta ringkasan kenikmatan yang dijanjikan — dari ridha Allah dan
  melihat-Nya hingga sungai, istana, pakaian, makanan, pasangan suci, dan kenikmatan yang tak
  terbayangkan. Semua bersumber dari Al-Qur'an dan hadits sahih. Panel ini menegaskan bahwa
  **masuk surga karena rahmat Allah**, **derajat surga sesuai amal yang diterima**, dan
  **amal diterima bila ikhlas serta sesuai tuntunan**; XP bukan pahala dan tidak menentukan derajat
- **Ilustrasi permainan OpenMoji** (CC BY-SA 4.0): piala, medali, permata, api, masjid, Al-Qur'an,
  matahari/rembulan, target, dan benda harian lain untuk memperkuat rasa progres tanpa unsur taruhan.
  **Pemainnya adalah diri sendiri di dunia nyata** — tidak ada avatar fiktif, dunia khayalan, atau
  hadiah buatan: yang dilacak adalah ibadah nyata, dan balasan sejatinya tetap janji Allah & Rasul-Nya
- **Deteksi masjid saat jam shalat (opt-in)**: bila sakelar di Pengaturan diaktifkan dan izin lokasi
  “selalu” diberikan, lokasi dibaca satu kali per pemeriksaan pada rentang **adzan → Ba'diyah selesai**
  (Subuh ±20 mnt, Dzuhur ±35 mnt, Jumat ±30 mnt, Ashar ±25 mnt, Maghrib ±20 mnt, Isya ±30 mnt;
  pemeriksaan saat adzan, +10 menit, dan 3 menit sebelum rentang berakhir). Berada dalam ±250 m dari
  masjid (data Google Maps) mencatatkan nama masjidnya pada baris shalat itu. Tombol
  “Saya di masjid sekarang” di Beranda memakai izin “saat aplikasi dibuka” dan memeriksa shalat
  terakhir yang waktunya sudah masuk
- **Layar Sunnah per kategori**: Rawatib harian, Shalat malam, Dhuha & pagi, Saat dibutuhkan —
  tiap kategori dilengkapi “Praktik para sahabat” bersumber, lalu detail pengingat & dalilnya
- Pilihan jam Tahajjud dihitung dari awal sepertiga malam terakhir lokasi (jam aktual, bukan jam tetap)
- Chip pengaturan responsif — label seperti “15 menit” tidak terpotong pada layar sempit
- Alarm tepat waktu 7 hari ke depan (`AlarmManager`), pengingat awal opsional (0/5/10/15 mnt sebelum)
- Jadwal ulang otomatis setelah reboot & setiap notifikasi berbunyi
- **Lokasi otomatis tiap aplikasi dibuka, hemat baterai**: last-known < 10 menit dipakai tanpa GPS;
  fix baru paling cepat sekali per 3 menit dan berhenti setelah 6 detik; jadwal disusun ulang hanya
  bila berpindah > 1 km atau zona waktu berubah. Hasilnya menampilkan **bendera + kode negara,
  provinsi, dan kota/kabupaten** (reverse-geocode, di-cache 30 hari) — berlaku di Indonesia maupun
  di seluruh dunia; daftar manual berisi 46 kota Indonesia dan kota-kota besar dunia
- Kompas kiblat halus: sensor rotation-vector (fusion sistem; cadangan accelerometer+magnetometer
  berfilter), koreksi deklination magnetik ke utara sejati, dial berputar dengan spring tanpa
  overshoot, indikator akurasi/kalibrasi-8, gelembung level “datar”, getar lembut saat tepat kiblat,
  sudut kiblat great-circle ke Ka'bah
- Widget layar utama: shalat berikutnya + hitung mundur kasar
- **Pemeriksaan pembaruan**: tombol “Periksa pembaruan” di Pengaturan memeriksa GitHub Releases lalu
  membuka halaman rilis resmi di browser. Aplikasi **tidak** mengunduh/memasang APK sendiri dan tidak
  meminta izin `REQUEST_INSTALL_PACKAGES` — pola pemasangan-sendiri itulah yang ditandai Play Protect
- Tanpa akun, tanpa iklan, tanpa pelacak; data XP/jurnal hanya di perangkat

### Izin yang perlu diberikan

1. **Notifikasi** — agar pengingat tampil.
2. **Alarm & pengingat (exact alarm)** — banner muncul di Beranda bila belum aktif;
   tanpa izin ini Android dapat menunda alarm.
3. **Lokasi (saat aplikasi dibuka)** — untuk lokasi otomatis & tombol GPS/masjid (opsional;
   pilih kota manual pun bisa). Berlaku di mana pun di dunia.
4. **Lokasi selalu / latar belakang** — **hanya bila Anda mengaktifkan sakelar “Deteksi masjid
   pada jam shalat”** di Pengaturan; dipakai satu kali per pemeriksaan pada rentang adzan→Ba'diyah.
   Matikan sakelar kapan pun untuk mencabutnya.
5. **Internet** — hanya untuk membaca nama wilayah (sekali, tersimpan 30 hari), mencari masjid di
   Google Maps (Places API) saat pemeriksaan masjid, dan memeriksa pembaruan saat tombol ditekan.
6. Agar tidak terlambat pada sebagian ponsel: matikan pembatasan baterai untuk aplikasi ini
   dan pastikan mode Jangan Ganggu tidak memblokirnya.

> Aplikasi **tidak** meminta izin memasang paket (`REQUEST_INSTALL_PACKAGES`) dan tidak pernah
> memasang APK dari dalam aplikasi. Membuka/memasang APK hasil unduhan browser tetap tunduk pada
> pemindaian Play Protect di perangkat seperti APK sideload lain; rilis distribusi ditandatangani
> keystore rilis privat (bukan sertifikat debug) agar tidak membawa sinyal sertifikat uji.

## Membangun dari kode sumber

Butuh JDK 17 dan Android SDK (platform 35).

```bash
# sesuaikan ANDROID_HOME dengan SDK Anda
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew testDebugUnitTest          # menjalankan unit test hisab
./gradlew assembleDebug              # APK debug: app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease            # APK release (memakai keystore.properties bila ada; tanpa itu kunci debug lokal)
```

Di Android Studio: *Open* folder ini → *Run* pada perangkat/emulator.

Pencarian masjid memakai Google Maps Places API (New) **Nearby Search Pro** yang punya kuota
gratis 5.000 panggilan/bulan per project Google Cloud; aplikasi memakai field mask SKU Pro saja,
cache 30 hari, satu request per pemeriksaan, dan membatasi 200 panggilan per perangkat per bulan.
API key tidak di-commit — isi `googleMapsApiKey=...` di `local.properties` (atau env
`GOOGLE_MAPS_API_KEY`, atau `-PgoogleMapsApiKey=...`) dan batasi key di Google Cloud ke package
Android + SHA-1 rilis serta API `Places API (New)`. Permintaan REST dari Android menyertakan
header `X-Android-Package` dan `X-Android-Cert`; tanpa key, deteksi masjid melaporkan layanan
belum dikonfigurasi.

## Struktur

```
app/src/main/java/id/attauhid/sholatku/
├── MainActivity.kt          # navigasi tab, izin, penyegaran lokasi saat dibuka
├── data/
│   ├── PrayerCalculator.kt  # hisab Meeus + metode sudut + ikhtiyat
│   ├── IslamicCalendar.kt   # kalender Hijriah tabular + arah kiblat
│   ├── Data.kt              # kota Indonesia & dunia, dalil, info sunnah + kategori & praktik sahabat
│   ├── Amalan.kt            # 12 amalan pendamping, kunci waktu, janji & sumber, aturan puasa
│   ├── Surga.kt             # janji akhirat: rahmat, derajat amal, 100 tingkat, Firdaus & taman surga
│   ├── Schedule.kt          # menyusun pengingat wajib+sunnah harian (termasuk Jumat & Ramadhan)
│   ├── Store.kt             # pengaturan lokal (SharedPreferences) + detail wilayah
│   ├── LocationDetails.kt   # negara/provinsi/kota + bendera kode ISO
│   └── ProgressStore.kt     # jurnal harian, streak, XP, level, nama masjid
├── location/                # LocationAutoRefresh, ReverseGeocoder, MosqueFinder (Google Places API), MapLinks, MosqueCheck
├── update/                  # Version + Updater (GitHub Releases, verifikasi tanda tangan, pasang APK)
├── alarm/                   # AlarmScheduler, PrayerReceiver, BootReceiver
├── widget/                  # widget layar utama
└── ui/                      # tema Duolingo-inspired, komponen, Beranda, Sunnah, Dalil, Pengaturan, Kiblat
```

## Lisensi & penggunaan

Boleh digunakan dan dikembangkan untuk keperluan pribadi/komunitas masjid.
Terjemahan ayat mengikuti makna terjemahan Kemenag RI; terjemahan hadits ringkas —
untuk kajian mendalam silakan merujuk kitab induk dan syarahnya.

Ilustrasi permainan memakai **OpenMoji** (CC BY-SA 4.0, <https://openmoji.org/>) yang
diunduh ke `app/src/main/res/drawable-nodpi/`, diperkecil menjadi 192×192 px, dan diberi
awalan `game_`. Teks atribusi lengkap serta daftar berkas ada di
`licenses/OpenMoji-CC-BY-SA-4.0.txt`; atribusi juga ditampilkan di Pengaturan.
Font Nunito memakai SIL Open Font License 1.1 (`licenses/OFL-Nunito.txt`).

## Riwayat rilis

- **v1.4.4** — pencarian masjid beralih dari OpenStreetMap (Overpass/Photon) ke **Google Maps
  Places API (New) — Nearby Search** dengan kuota gratis 5.000 panggilan Nearby Search Pro/bulan
  per project Google Cloud. Aplikasi memakai field mask SKU Pro saja (`id`, `displayName`,
  `location`, `types`), satu request per pemeriksaan, cache 30 hari (termasuk hasil kosong), dan
  batas lokal **200 panggilan per perangkat per bulan**. API key diisi lewat `local.properties`
  (`googleMapsApiKey`), env `GOOGLE_MAPS_API_KEY`, atau `-PgoogleMapsApiKey=...` (tidak
  di-commit); tanpa key, deteksi masjid melaporkan layanan belum dikonfigurasi. Permintaan REST
  dari Android menyertakan `X-Android-Package` dan `X-Android-Cert` agar API key ber-restriksi
  Android (package + SHA-1 rilis) diterima. Login/kontribusi OpenStreetMap (OAuth, catatan OSM,
  editor OSM, dependency `security-crypto`) dihapus; bila masjid belum terpetakan, aplikasi
  hanya membuka Google Maps pada titik Anda untuk “Tambahkan tempat” (Google tidak punya API
  tulis gratis). Pesan deteksi masjid kini membedakan “tidak ada masjid di Google Maps dalam
  radius 1 km”, “layanan belum dikonfigurasi/API key ditolak”, “kuota gratis bulan ini habis”,
  dan “layanan tidak dapat dihubungi”; data masjid menampilkan atribusi **Powered by Google**.
  Tanpa perubahan hisab, jadwal, alarm, atau data pengguna.
- **v1.4.3** — rilis perbaikan di atas v1.4.2: **deteksi masjid diperbaiki** (penyebabnya server
  Overpass tunggal `overpass-api.de` sering membalas 502 “at capacity”). Pencarian masjid
  OpenStreetMap kini memakai beberapa server Overpass dengan failover otomatis (termasuk server
  regional Asia), cadangan Photon/OSM bila semua server sibuk, cache yang tetap dipakai saat
  internet mati, serta pesan yang membedakan “tidak ada masjid terpetakan dalam 1 km” dari
  “layanan peta tidak dapat dihubungi”. Pemeriksaan otomatis kini benar-benar mensyaratkan izin
  lokasi “Selalu” (sebelumnya izin foreground saja sehingga gagal senyap di latar belakang) dan
  memberi kabar hening sekali bila izin itu belum ada; semua pemeriksaan susulan dalam rentang
  adzan–Ba’diyah dijadwalkan sekaligus dan disusun ulang setelah perangkat menyala ulang.
  Pemeriksaan manual dari tombol “Saya di masjid sekarang” menunggu fix GPS lebih lama dan
  mengutamakan fix baru. Layar **Pengaturan, Beranda, Sunnah, dan Dalil** dipecah menjadi
  halaman utama berbasis kartu dan halaman detail per kategori dengan tombol kembali —
  semua fitur v1.4.2 tetap tersedia, tanpa perubahan hisab, jadwal, alarm, atau data.
  Aturan deteksi tetap seperti v1.4.2: berada dalam ±250 m dari masjid OpenStreetMap. Bila masjid di lokasi Anda belum terpetakan, tombol cek masjid di Beranda kini menawarkan kontribusi titik itu: kirim catatan OpenStreetMap (tanpa akun, ditinjau mapper), buka editor OSM untuk menggambar titiknya, atau tambahkan di Google Maps (perlu masuk akun Google di aplikasi Maps; aplikasi tidak memiliki API key Google dan tidak mengirim data ke Google). Bisa juga masuk OpenStreetMap lewat OAuth di browser (password tidak pernah masuk aplikasi; token sesi tersimpan terenkripsi) lalu titik masjid dibuat langsung atas akun Anda via API OSM.
- **v1.4.2** — hasil analisis Duolingo dengan REA (rekayasa-balik tingkat desain), diadaptasi penuh
  tanpa akun/peringkat/hukuman: permata (dari XP tercatat, bukan pahala), misi harian 3 target +
  peti permata, liga personal mingguan, kalender rangkaian, pembekuan rangkaian dengan permata,
  tantangan bulanan, lencana pencapaian, dalil harian, animasi permata terbang, pesan penyemangat,
  bonus permata Jumat ×2, crown masjid, palet juicy terukur, dan metrik tombol 56dp/radius 16dp.
- **v1.4.1** — ikon launcher baru: siluet masjid emas di atas gradien emerald dengan sabit emas
  (adaptive icon + lapisan monochrome untuk themed icon). Aset dari Material Symbols (Apache-2.0)
  dan OpenMoji (CC BY-SA 4.0), diwarnai ulang.
- **v1.4.0** — rombak Beranda menjadi peta progres bergaya permainan: kartu misi dengan piala,
  ubin misi fardhu/amalan, jalur level 1–10, strip pekan bergaya medali, dan ilustrasi OpenMoji
  (CC BY-SA 4.0). Menambah **12 amalan pendamping** dengan kunci waktu, progres terpisah dari
  fardhu, serta panel **“Janji Allah & Rasul-Nya”** berisi janji dari Al-Qur'an dan hadits sahih
  beserta sumbernya. XP ditegaskan hanya sebagai progres aplikasi, bukan pahala. Grup dalil
  **Amalan Harian** ditambahkan; teks Beranda dirapikan agar lebih visual dan tidak ramai.
  Konsep permainannya jelas: **pemainnya adalah diri sendiri di dunia nyata**, bukan avatar fiktif.
  Ditambahkan **Peta Janji Akhirat**: 100 derajat surga, Firdaus sebagai derajat tertinggi,
  nama-nama taman surga, dan ringkasan kenikmatan akhirat yang dijanjikan Al-Qur'an dan hadits sahih.
  Panel ini menegaskan **masuk surga karena rahmat Allah**, **derajat sesuai amal yang diterima**,
  serta **amal diterima bila ikhlas dan sesuai tuntunan** — bukan karena XP aplikasi.
- **v1.3.5** — susunan tab Dalil dirombak sesuai pilihan pengguna: kini **berkelompok per shalat
  mengikuti perjalanan sehari** (Semua Shalat → Subuh → Dhuha → Dzuhur & Jumat → Ashar → Maghrib →
  Isya → Malam → Saat Dibutuhkan) dengan kepala bab lengket (sticky) saat menggulir; filter
  Semua/Wajib/Sunnah dan pencarian tetap bekerja di dalamnya; badge derajat berwarna
  (Qur'an/Sahih/Hasan) dengan nomor hadits jelas; kartu tetap sedang (Arab, arti, sumber,
  penjelasan). Atsar shahabat diperbanyak (Abu Bakar membaca Al-Baqarah di Subuh; Umar membaca
  Yusuf di Isya) — total 36 dalil.
- **v1.3.4** — kompas kiblat dirombak mengikuti praktik terbaik Android (riset sensor & UX):
  rotation-vector + fallback berfilter, heading aman 0°/360°, koreksi deklination ke utara sejati
  (model WMM bawaan `GeomagneticField`), dial berputar mulus (spring kritis), angka derajat & mata
  angin, indikator akurasi/kalibrasi gerakan-8, gelembung level ponsel datar, dan getar saat tepat
  menghadap kiblat.
- **v1.3.3** — perbaikan kepercayaan Play Protect: (1) pola *self-update* dicabut — izin
  `REQUEST_INSTALL_PACKAGES`, FileProvider, dan pengunduh/pemasang APK di dalam aplikasi dihapus;
  “Periksa pembaruan” kini hanya memeriksa GitHub lalu membuka halaman rilis resmi di browser;
  (2) rilis kini ditandatangani **keystore rilis privat khusus** (bukan sertifikat debug `CN=Android
  Debug`), disimpan di luar repo. **Catatan migrasi:** karena penandatangan berganti, Android tidak
  dapat menimpa instalasi lama (≤v1.3.2) — pengguna lama perlu memasang v1.3.3 sebagai instalasi baru
  (data lokal lama tidak ikut; v1.3.3 dan seterusnya saling menimpa normal dengan kunci yang sama).
- **v1.3.2** — redaksi motivasi misi harian diperjelas berlandaskan dalil: kalimat “Tidak perlu sempurna”
  diganti “Mulai dari satu shalat. Yang kecil, dijaga terus-menerus, lebih dicintai Allah” (parafrase
  HR. Bukhari 6464; ditambahkan ke tab Dalil beserta catatan bahwa prinsip ini tidak menggugurkan
  kewajiban lima shalat wajib). Ditambah bagian **bacaan dalam shalat** di tab Dalil: Al-Fatihah tiap
  rakaat, “bacalah yang mudah dari Al-Qur'an”, contoh bacaan Nabi ﷺ per shalat (Subuh–Isya & Jumat),
  dan atsar Abu Bakar–Umar–Utsman–Ibnu Umar — semuanya sebagai teladan bervariasi, tanpa mengunci
  satu surat tertentu untuk shalat tertentu.
- **v1.3.1** — perbaikan batas kalender: tanggal Hijriah kini berganti saat **Maghrib** (bukan tengah
  malam seperti Masehi), dan penanda malam Ramadhan untuk Tarawih serta interval Isya Ummul Qura
  memakai tanggal Islam malam itu — malam pertama Ramadhan kini benar terdeteksi sejak Isya.
- **v1.3.0** — rombak UI/UX total ala Duolingo (kartu tebal, Nunito, animasi halus, misi harian 5
  shalat, streak, strip mingguan, confetti); **nilai XP & level 1–7** (manual +10, di masjid +25,
  lengkap 5/5 +20); **deteksi masjid opt-in** dengan izin lokasi latar belakang pada rentang
  adzan→Ba'diyah tiap shalat wajib (sumber OpenStreetMap, cache 30 hari) + tombol “Saya di masjid
  sekarang”; lokasi otomatis hemat baterai tiap aplikasi dibuka (≤1 fix/3 mnt, timeout 6 dtk,
  reschedule hanya bila >1 km/zonawaktu berubah) dengan tampilan **kode negara, provinsi,
  kota/kabupaten di seluruh dunia**; layar Sunnah tersusun 4 kategori + praktik sahabat;
  **pembaruan dalam aplikasi** dari GitHub Releases dengan verifikasi paket & tanda tangan.
- **v1.2.0** — pilihan jam pengingat Tahajjud kini mengikuti **awal sepertiga malam terakhir**
  di lokasi (dihitung ulang tiap malam dari Maghrib→Subuh), dalil praktik Abu Bakar, Umar, dan
  Abdullah bin Umar ditambahkan ke kartu Tahajjud, serta chip “15 menit” pada pengaturan pengingat
  awal tidak lagi terpotong di layar sempit.
- **v1.1.0** — penyempurnaan tampilan (Material 3 zamrud–emas, tipografi serif, kartu & kompas
  yang lebih terbaca, widget diperbarui) dan pengingat qabliyah dipindah ke **setelah masuk waktu**
  shalat wajib. APK rilis ditandatangani dengan kunci debug project (untuk sideload).
- **v1.0.0** — rilis pertama: hisab matahari, 5 shalat wajib, rawatib & sunnah pilihan, dalil,
  kiblat, widget, dan pengingat offline.
