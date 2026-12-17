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
- **Tampilan editorial “Zamrud Senja”** (v1.5.0): latar gading hangat, zamrud tua yang tenang
  dengan aksen kuningan lembut, judul & angka waktu berhuruf serif, kartu permukaan bergaris
  rambut 1dp dengan elevasi halus (bayangan keras ala versi lalu dihapus), dan hierarki Beranda
  yang ditata ulang — sapaan ringkas → shalat berikutnya → jadwal & ceklis lima waktu → pintasan
  tab → dalil hari ini → amalan pendamping → progres (rangkaian/XP/permata/level/strip pekan
  dikumpulkan di satu bagian bawah) → langkah harian & peti → janji akhirat. Bilah navigasi
  bawah kini melayang sebagai pil dengan penanda titik kuningan pada tab aktif. Animasi halus
  (transisi tab, ring/bar progres, check-in memantul, confetti kecil saat 5/5 selesai) dan
  target sentuh besar tetap dipertahankan
- **Misi harian & nilai (XP)**: catat 5 shalat fardhu (tombol hanya aktif setelah masuk waktu),
  ring progres, strip 7 hari, *streak* (hari dengan ≥1 shalat tercatat), level 1–10. Nilai: cek manual
  **+10 XP**, terdeteksi di masjid **+25 XP**, melengkapi 5/5 bonus **+20 XP**. Tanpa leaderboard/akun
- **Amalan pendamping bervisual game**: 12 amalan sunnah (rawatib, Dhuha, Tahajjud, Witir, Tarawih,
  tilawah, dzikir pagi/petang, istighfar, shalawat, sedekah, puasa sunnah) dengan kunci waktu,
  progres terpisah dari fardhu, dan panel **“Janji Allah & Rasul-Nya”** yang menampilkan janji
  dari Al-Qur'an/hadits sahih beserta sumbernya. XP tetap ditegaskan sebagai progres aplikasi,
  **bukan pahala**; amalan tidak menambah kewajiban dan tidak menghukum bila terlewat
- **Tindak lanjut setelah adzan (bukan alarm sekali bunyi)**: notifikasi shalat wajib kini punya
  tombol **Sudah shalat** dan **Tunda 10 menit** (maksimal dua kali, tidak nagging). Bila 15 menit
  setelah adzan shalat belum dicatat, muncul notifikasi susulan **“Sudah shalat …?”** dengan tombol
  Sudah, Tunda, dan **Saya di masjid** (memakai deteksi masjid yang sama bila sakelarnya aktif).
  Mencatat dari notifikasi memakai aturan yang sama seperti centang di Beranda, termasuk bonus 5/5
- **Rencana malam (niat Subuh besok)**: sesudah Maghrib, kartu **Rencana Malam** meminta satu
  rencana konkret — di mana, berangkat pukul berapa, bersama siapa (“jika adzan Subuh, maka saya…”).
  Alarm Subuh membawa kalimat niat pengguna sendiri; sesudah Subuh dicatat aplikasi bertanya satu
  ketukan **“Sesuai rencana?”** tanpa menghukum
- **Sesi amal 60 detik**: dzikir pagi/petang, istighfar, dan shalawat menjadi tasbih 33 ketukan di
  dalam aplikasi; tilawah menjadi membaca QS. Al-Ikhlas ayat demi ayat. Sesudah satu shalat fardhu
  dicatat, aplikasi menawarkan amalan lanjutannya (ba'diyah, dzikir, atau witir) dalam dialog yang
  bisa ditutup — amal dilakukan, bukan sekadar dicentang
- **Satu fokus pekan ini**: pengguna memilih satu amalan untuk dijaga sepekan (bukan dua belas
  sekaligus); amalan itu menonjol di Beranda dan panel “Janji Allah & Rasul-Nya”. Setiap amalan
  punya **versi 2 menit** sebagai pintu masuk terkecil
- **Muhasabah malam & comeback tanpa rasa bersalah**: sesudah Maghrib satu pertanyaan —
  amal apa yang terasa mudah, apa hambatannya (lelah/sibuk/lupa/belum tahu caranya) — lalu satu
  penyesuaian kecil untuk besok. Bila tiga hari kosong setelah pernah aktif, kartu **“Pintu taubat
  selalu terbuka — mulai dari satu shalat”** (HR. Bukhari 6464) muncul tanpa menampilkan rangkaian
  yang hilang
- **Dalil untuk waktu ini**: kartu dalil kontekstual mengikuti jam pengguna (sebelum Subuh, pagi,
  siang, sore, malam) dengan satu aksi nyata — mulai sesi dzikir, atau membuka panduan sunnah —
  di samping kartu Dalil Hari Ini yang tetap ada
- **Lingkaran saya (keluarga & sahabat)**: daftar nama lokal (maks. 8) yang ingin diajak berjamaah —
  tanpa akun/server/peringkat. Satu ketukan mencatat **“sudah diingatkan hari ini”** per anggota,
  tombol **Kirim pesan ajakan** membuka share sheet sistem (mis. WhatsApp) dengan pesan yang sudah
  ditulis, dan **ringkasan pekan diri sendiri** (shalat tercatat, hari aktif, rangkaian, jumlah
  mengingatkan) bisa dibagikan bila diinginkan. Nama & jurnal pengingat hanya di perangkat ini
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
  pemeriksaan saat adzan, +10 menit, dan 3 menit sebelum rentang berakhir). Pencatatan masjid hanya
  terjadi bila **≥2 sampel GPS asli berbeda waktu** berada dalam ±250 m dari masjid yang sama (data
  Google Maps); GPS palsu (mock), akurasi >100 m, dan fix kedaluwarsa (>2 menit) tidak dihitung
  untuk verifikasi. Tombol “Saya di masjid sekarang” di Beranda memakai izin “saat aplikasi dibuka”,
  memeriksa shalat terakhir yang waktunya sudah masuk, dan mengambil sampai 3 sampel berjeda ±20 detik
- **Integritas catatan di perangkat**: setiap catatan fardhu menyimpan bukti (sumber manual/GPS,
  waktu jam dinding + mononik, drift jam, akurasi/mock GPS, jumlah sampel, nama masjid) dan diberi
  tingkat kepercayaan yang tampil di baris shalat (“Tercatat sendiri”, “Terverifikasi”, “jam meragukan”,
  “qadha”). Jangkar jam membandingkan jam dinding dengan waktu mononik: lompatan jam tidak wajar membuat
  catatan baru berstatus meragukan tanpa XP sampai jam ditandai ulang di Pengaturan → Masjid & Nilai.
  Pencatatan hanya diterima untuk hari ini/kemarin (qadha tanpa XP/streak). Seluruh peristiwa
  (catat, batal, beku, peti, tandai ulang jam) masuk jurnal append-only berantai HMAC-SHA256
  (kunci Android Keystore) sehingga sisipan/penghapusan/edit diam-diam merusak rantai. Ini menaikkan
  biaya manipulasi dan memudahkan deteksi — bukan jaminan mutlak pada perangkat milik pengguna sendiri
- **Kode masjid berputar & bukti saksi jamaah**: penyaji menampilkan kode 6 digit yang berganti tiap
  menit (diturunkan dari kunci publik perangkat, nama masjid, shalat, dan jendela menit). Saksi di
  masjid mengetik kode itu; aplikasinya menerbitkan atestasi bertanda tangan ECDSA (kode, masjid, shalat,
  waktu, sidik jari kunci saksi). Penyaji melampirkannya — aplikasi memverifikasi tanda tangan,
  mencocokkan kode pada jendela yang sama, menolak saksi-diri dan atestasi basi (>60 menit) — sehingga
  catatan naik menjadi “Disaksikan jamaah”. Sejak v1.7.0 kode juga ditampilkan sebagai **QR berputar**
  dan saksi dapat **memindainya dengan kamera** (CameraX + ML Kit bundled; izin kamera hanya diminta
  saat tombol pindai ditekan, dan mengetik kode tetap berfungsi bila izin ditolak)
- **Laporan bertanda tangan untuk wali/guru**: Pengaturan → Masjid & Nilai dapat membuat laporan
  7/30 hari (hitungan per tingkat integritas, amalan, XP periode, streak, ukuran+hash kepala jurnal
  dan status rantainya) yang ditandatangani kunci EC perangkat (Android Keystore), lalu disalin/
  dibagikan sebagai teks. Penerima mana pun dapat memeriksanya lewat “Periksa laporan yang saya
  terima”: tanda tangan, isi ringkasan, dan apakah laporan berasal dari perangkat ini. Tanda tangan
  membuktikan laporan asli dari kunci perangkat itu dan tidak diubah — kejujuran isi tetap dibaca
  dari tingkat integritasnya
- **Layar Sunnah per kategori**: Rawatib harian, Shalat malam, Dhuha & pagi, Saat dibutuhkan —
  tiap kategori dilengkapi “Praktik para sahabat” bersumber, lalu detail pengingat & dalilnya
- Pilihan jam Tahajjud dihitung dari awal sepertiga malam terakhir lokasi (jam aktual, bukan jam tetap)
- Chip pengaturan responsif — label seperti “15 menit” tidak terpotong pada layar sempit
- Alarm tepat waktu 7 hari ke depan (`AlarmManager`), pengingat awal opsional (0/5/10/15 mnt sebelum)
- **Rekaman adzan sebagai pengingat (opt-in, bawaan mati)**: bila diaktifkan di Pengaturan →
  Notifikasi, rekaman adzan diputar **hanya pada shalat wajib tepat waktu** lewat foreground-service
  media playback, dengan layar penuh pengingat saat perangkat terkunci dan tombol “Hentikan”.
  Sumber suara: rekaman bawaan aplikasi (CC0, ±85 detik) atau berkas audio milik pengguna sendiri
  (dipilih lewat pemilih berkas sistem, hanya dibaca dari perangkat, maksimal 5 menit). Ini
  **bukan adzan syar'i dan tidak menggantikan adzan masjid**: fatwa Lajnah Daimah menyatakan adzan
  dari rekaman/kaset tidak sah sebagai adzan shalat — muadzin wajib mengumandangkan langsung pada
  waktunya. Karena itu rekaman tidak dipakai untuk shalat sunnah, pengingat awal, atau nada dering
  telepon, tidak disunnahkan untuk dijawab seperti adzan hidup, dan label “bukan pengganti adzan
  masjid” ditampilkan di layar pengingat. Rujukan: IslamQA 48990 & 149375 (fatwa Lajnah Daimah),
  115674 (penggunaan suara adzan di perangkat untuk mengingatkan waktu shalat)
- **Aksi notifikasi shalat wajib**: “Sudah shalat” (langsung mencatat + XP manual), “Tunda 10 mnt”
  (maks. 3×), dan “Hentikan adzan” — tanpa membuka aplikasi
- **Adzan lewat foreground service** (`mediaPlayback`, tanpa izin layar-penuh): berkas MP3 pilihan
  pengguna dari pemilih berkas, atau bunyi alarm perangkat; mode “Hanya Subuh / Semua wajib / Mati”,
  plus tombol **Tes adzan**. Kanal notifikasi dipisah (adzan, sunnah, persiapan, status masjid) dan
  tidak pernah dibuat ulang sehingga pilihan kanal di pengaturan sistem tidak hilang
- **Pusat Kesehatan Pengingat** di Pengaturan: status notifikasi, exact alarm, pembatasan baterai,
  mode Jangan Ganggu, lokasi latar belakang, dan **alarm terakhir yang benar-benar berbunyi** —
  lengkap dengan tombol tes alarm 10 detik, tes adzan, dan buka pengaturan baterai
- Jadwal ulang otomatis setelah reboot, pembaruan aplikasi, **perubahan jam/tanggal manual,
  pergantian zona waktu (perjalanan/DST)**, perubahan izin exact-alarm, dan setiap notifikasi berbunyi
- **Qadha & yang terlewat**: shalat yang Anda tandai terlewat dicatat terpisah dan dapat di-qadha
  kapan sempat (tanpa XP/permata); aplikasi tidak pernah menandai terlewat secara otomatis
- **Offset per waktu & iqamah**: geser tiap waktu wajib ±15 menit mengikuti jadwal resmi masjid
  setempat, dan atur jeda iqamah per waktu (tampil sebagai hitung mundur iqamah di Beranda)
- **Koreksi tanggal Hijriah** ±2 hari mengikuti penetapan resmi setempat (label, Tarawih, puasa sunnah)
- Baris **Imsak & Syuruq** pada kartu jadwal hari ini
- **Cadangan & pulihkan** lokal: ekspor/impor pengaturan + jurnal (termasuk qadha) sebagai JSON
  lewat pemilih berkas — tanpa akun dan tanpa izin penyimpanan
- **Mode fokus & kurangi animasi**: sembunyikan unsur gamifikasi dan confetti dari Beranda bila diinginkan
- **Mode Ramadhan** (v1.6): kartu khusus selama Ramadhan, sepekan sebelumnya (hitung mundur), dan hari
  Idul Fitri — imsak & berbuka hari ini, hitung mundur hidup, catatan **10 malam terakhir & Lailatul Qadr**,
  pengingat imsak/iftar & malam ganjil (dapat diatur), pengingat zakat fitrah menjelang Id, serta
  **pelacak tadarus** harian menuju target halaman dan perkiraan juz (total ±604 halaman/30 juz)
- **Kalender puasa sunnah 30 hari** di tab Sunnah: Ayyamul Bidh, Senin–Kamis, Tasu'a/Asyura, Arafah,
  6 hari Syawal, Ramadhan, hari terlarang, dan **Puasa Daud** berselang-sehari dari jangkar pilihan
  pengguna — lengkap dengan Imsak & Maghrib tiap hari dan pengingat imsak opsional
- **Jadwal sebulan & bagikan**: dialog bulanan dengan navigasi bulan dari kartu Jadwal — bagikan/salin
  sebagai teks (termasuk Imsak, Syuruq, dan tanggal Hijriah)
- **Widget lebih kaya + ubin Quick Settings**: hitung mundur kronometer hidup, tanggal Hijriah, baris lima
  waktu hari ini (waktu berikutnya disorot emas), dan ubin panel notifikasi “Shalat Berikutnya”
- **Onboarding pemasangan baru**: 4 langkah (privasi, lokasi GPS, metode hisab, izin notifikasi dengan
  penjelasan); pemasangan lama yang sudah punya kota tersimpan melewatinya
- **Aturan lintang tinggi** (Angle Based lama / Middle of the Night / One Seventh) bila sudut fajar/isya
  tak tercapai di musim panas lintang tinggi
- **Kartu Jumat Berkah** (v1.7, khusus hari Jumat): hitung mundur shalat Jumat + checklist promem
  membaca **Al-Kahf**, memperbanyak **shalawat**, **sedekah Jumat**, dan datang awal mendengar khutbah
  (shalawat/sedekah sinkron dengan amalan harian, termasuk XP-nya)
- **Tempat tersimpan** (v1.7): simpan Rumah/Kantor/Masjid langganan di Pengaturan → Lokasi, lalu
  berpindah cepat tanpa GPS; nama sama menggantikan yang lama
- **Tadarus sepanjang tahun**: pelacak halaman harian yang sama kini juga ada di tab Sunnah
  (target harian + total & perkiraan juz bulan ini), tidak hanya saat Ramadhan
- **Aksesibilitas** (v1.7): skala teks global 90–130%, skema **kontras tinggi** hitam-putih pekat,
  di samping kurangi animasi & mode fokus yang sudah ada
- **Lokasi otomatis tiap aplikasi dibuka, hemat baterai**: last-known < 10 menit dipakai tanpa GPS;
  fix baru paling cepat sekali per 3 menit dan berhenti setelah 6 detik; jadwal disusun ulang hanya
  bila berpindah > 1 km atau zona waktu berubah. Hasilnya menampilkan **bendera + kode negara,
  provinsi, dan kota/kabupaten** (reverse-geocode, di-cache 30 hari) — berlaku di Indonesia maupun
  di seluruh dunia; daftar manual berisi 46 kota Indonesia dan kota-kota besar dunia
- **Ubin Quick Settings “Sholat Berikutnya”**: label + sub-judul berisi nama shalat, jam, dan hitung
  mundur dari panel pintas Android; ketuk membuka aplikasi. Diperbarui tiap jadwal disusun ulang
- **Layar Imam**: papan jadwal layar penuh (layar tetap menyala) untuk masjid/musala — shalat
  berikutnya raksasa, hitung mundur per detik, progres, dan jadwal hari ini dengan baris berikutnya
  disorot. Dibuka dari kartu Beranda
- **Kunci biometrik (opt-in)**: aplikasi meminta sidik jari/wajah atau kredensial perangkat saat
  dibuka (BiometricPrompt platform). Sakelar hanya bisa diaktifkan bila perangkat memang mendukung
  autentikasi. Pengingat, widget, ubin QS, dan layar adzan tetap berfungsi agar jadwal tidak terlewat
- Kompas kiblat halus: sensor rotation-vector (fusion sistem; cadangan accelerometer+magnetometer
  berfilter), koreksi deklination magnetik ke utara sejati, dial berputar dengan spring tanpa
  overshoot, indikator akurasi/kalibrasi-8, gelembung level “datar”, getar lembut saat tepat kiblat,
  sudut kiblat great-circle ke Ka'bah. Tab Kiblat juga punya **mode Matahari** (tanpa sensor):
  azimut & ketinggian matahari dihitung dari hisab yang sama — pengguna menghadap matahari lalu
  berputar sebesar selisih kiblat−matahari sesuai penanda pada dial relatif (tidak dipakai saat
  matahari di bawah ufuk atau hampir tepat di overhead)
- Widget layar utama: shalat berikutnya + hitung mundur kasar, dan **widget Jadwal Hari Ini**
  (lima shalat wajib dengan baris berikutnya disorot emas)
- **Tasbih digital**: lingkaran ketuk besar dengan cincin progres, pilihan dzikir (Subhanallah,
  Alhamdulillah, Allahu Akbar, tahlil, istighfar, shalawat), target 33/99/100/500/1000 per putaran,
  getar halus tiap ketukan dan getar panjang saat putaran selesai; hitungan tersimpan di perangkat
- **Pola getar pengingat**: Lembut / Standar / Tegas & panjang di Pengaturan → Notifikasi
  (shalat wajib minimal Standar). **Ubin QS “Senter”** menyalakan lampu kilat tanpa izin kamera
- **Pemeriksaan pembaruan**: tombol “Periksa pembaruan” di Pengaturan memeriksa GitHub Releases lalu
  membuka halaman rilis resmi di browser. Aplikasi **tidak** mengunduh/memasang APK sendiri dan tidak
  meminta izin `REQUEST_INSTALL_PACKAGES` — pola pemasangan-sendiri itulah yang ditandai Play Protect
- **Pusat Keandalan Alarm** (Pengaturan): memeriksa izin notifikasi, channel “Waktu Sholat & Sunnah”,
  exact alarm, pembatasan baterai, mode Jangan Ganggu, dan izin layar penuh adzan — tiap masalah
  dilengkapi tombol “Perbaiki” ke halaman Pengaturan sistem yang tepat, plus tombol **tes notifikasi
  sekarang** dan **tes alarm 10 detik**. Banner merah di Beranda muncul bila ada masalah kritis
- **Mode Khusyuk (opt-in)**: jendela senyap di sekitar shalat wajib (menit sebelum/sesudah dapat
  diatur 0–30). Selama sesi, notifikasi bukan-wajib dari aplikasi ini dibisukan dan — bila pengguna
  memberi akses kebijakan notifikasi — DND prioritas sistem diaktifkan lalu dipulihkan otomatis.
  Pengingat shalat wajib **tidak pernah** dibisukan. Dapat dimulai manual dari Beranda/Pengaturan
  dan diakhiri kapan pun dari notifikasi persistennya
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
6. **Foreground service media playback, wake lock & layar penuh** — hanya berjalan saat rekaman
   adzan pengingat diputar pada shalat wajib (bila sakelarnya diaktifkan). Izin layar penuh dapat
   dicabut kapan pun di Pengaturan sistem; tanpa izin itu pengingat tetap tampil sebagai notifikasi.
7. **Akses kebijakan notifikasi (Jangan Ganggu)** — **hanya bila Anda mengaktifkan Mode Khusyuk**
   dan menekan “Izinkan akses Jangan Ganggu” di Pengaturan. Tanpa izin ini Mode Khusyuk tetap
   berjalan terbatas (hanya membisukan notifikasi aplikasinya sendiri). Izin dapat dicabut kapan pun.
8. **Biometrik** — izin normal (tanpa dialog): hanya dipakai bila Anda mengaktifkan sakelar
   “Kunci aplikasi dengan biometrik” di Pengaturan → Privasi & Keamanan.
9. Agar tidak terlambat pada sebagian ponsel: matikan pembatasan baterai untuk aplikasi ini
   dan pastikan mode Jangan Ganggu tidak memblokirnya. Kartu **Keandalan Alarm** di Pengaturan
   memeriksa semuanya dan menyediakan jalan pintas perbaikannya.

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

## Struktur

```
app/src/main/java/id/attauhid/sholatku/
├── MainActivity.kt          # navigasi tab, izin, penyegaran lokasi saat dibuka
├── data/
│   ├── PrayerCalculator.kt  # hisab Meeus + metode sudut + ikhtiyat
│   ├── IslamicCalendar.kt   # kalender Hijriah tabular + arah kiblat
│   ├── Data.kt              # kota Indonesia & dunia, dalil, info sunnah + kategori & praktik sahabat
│   ├── Amalan.kt            # 12 amalan pendamping, kunci waktu, janji & sumber, versi 2 menit, aturan puasa
│   ├── Behavior.kt          # aturan perilaku: tindak lanjut adzan, niat malam, sesi, fokus pekan, muhasabah, dalil kontekstual
│   ├── Integrity.kt         # bukti entri, tingkat integritas, jangkar jam, jurnal HMAC berantai
│   ├── SignedReport.kt      # laporan periode bertanda tangan ECDSA + kunci perangkat (Keystore)
│   ├── Witness.kt           # kode masjid berputar & atestasi saksi jamaah
│   ├── Surga.kt             # janji akhirat: rahmat, derajat amal, 100 tingkat, Firdaus & taman surga
│   ├── Schedule.kt          # menyusun pengingat wajib+sunnah harian (termasuk Jumat & Ramadhan)
│   ├── ReminderRules.kt     # aturan murni v1.5: mode adzan, iqamah, tunda, ringkasan qadha
│   ├── FastingRules.kt      # kalender puasa: Ayyamul Bidh, Senin–Kamis, Asyura, Arafah, Syawal, Daud
│   ├── SavedPlaces.kt       # tempat tersimpan (Rumah/Kantor/Masjid): codec JSON + store lokal
│   ├── MonthlySchedule.kt   # baris & teks jadwal sebulan untuk dibagikan
│   └── Backup.kt            # codec cadangan JSON pengaturan+jurnal (ekspor/impor SAF)
│   ├── Store.kt             # pengaturan lokal (SharedPreferences) + detail wilayah
│   ├── LocationDetails.kt   # negara/provinsi/kota + bendera kode ISO
│   └── ProgressStore.kt     # jurnal harian, streak, XP, level, nama masjid, bukti & integritas
├── location/                # LocationAutoRefresh, ReverseGeocoder, MosqueFinder (Google Places API), MapLinks, MosqueCheck, MosqueVerification
├── update/                  # Version + Updater (GitHub Releases; membuka halaman rilis resmi di browser, tidak memasang APK)
├── alarm/                   # AlarmScheduler, PrayerReceiver, BootReceiver, AdhanRules/AdhanService/AdhanActivity (rekaman pengingat adzan), AlarmHealth (pusat keandalan), KhusyukRules/KhusyukManager/KhusyukReceiver (mode khusyuk)
├── widget/                  # widget layar utama + ubin Quick Settings \u201cSholat Berikutnya\u201d
├── security/                # AppLock — kunci biometrik platform (opt-in)
└── ui/                      # tema Zamrud Senja (zamrud + kuningan, serif), komponen, Beranda, Sunnah, Dalil, Pengaturan, Kiblat, IntegrityTools, QrCode, QrScanner, AmalanSession (sesi amal 60 detik), ImamActivity, TasbihActivity, OnboardingScreen, MonthlyScheduleDialog, Backup (data)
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
Rekaman adzan bawaan “The Adhan — Muslim Call to Prayer” oleh Atcovi memakai CC0 1.0
(Wikimedia Commons), disunting menjadi mono ±85 detik (`licenses/CC0-Adhan-Azeez.txt`).

## Server verifikasi Firebase (opsional, Fase 4)

Backend tanda terima memakai **Firebase CLI saja** dan **hanya kuota gratis (Spark)** di proyek
**`riau-education`** (proyek khusus lain tidak dipakai agar jumlah proyek tidak bertambah):
karena deploy Cloud Functions apa pun (Gen1/Gen2) pada proyek Spark baru kini dikunci Blaze di
API build-nya, logika dipindah ke klien + **Firestore langsung** — tanpa Cloud Functions dan
tanpa Auth (Anonymous Auth juga dikunci billing melalui Identity Platform untuk proyek baru).

- Aplikasi menyimpan tanda terima sebagai log **berantai-hash SHA-256 di Firestore**
  (`receipts/{seq}` + `meta/receiptChain`) dalam satu batch; `firestore.rules` menegakkan
  susunan rantai (create-only, seq berurutan, `prevHash` menyambung ke meta, `serverAt` dari
  server) dan melarang update/delete. Rules ini adalah **gabungan**: aturan existing aplikasi
  Riau Education (auth per user + backups) dipertahankan — catch-all lama dipersempit memakai
  segmen pertama agar tidak mencakup `receipts`/`meta`. **Jangan deploy `firestore.rules` repo
  ini ke proyek lain tanpa meninjau bagian existing tersebut.**
- Integritas kriptografis diverifikasi pembaca: `ReceiptChain.verify` memeriksa urutan & hash,
  dan setiap laporan di dalam rantai diverifikasi tanda tangannya (`SignedReportCodec.verify`).
  Ini bukti *tamper-evident* (suntingan, penghapusan, percabangan terdeteksi), bukan tanda
  tangan server — konsekuensi jujur dari batas Spark. Folder `functions/` berisi implementasi
  Gen1 setara sebagai jalur opsional bila proyek di-upgrade ke Blaze kelak; ia **tidak**
  dideploy pada jalur gratis ini.
- Hosting hanya untuk halaman penjelasan di site khusus `pengingat-sholat-riau.web.app`
  (site default `riau-education.web.app` tidak disentuh). `app/google-services.json` adalah
  konfigurasi aplikasi Android `id.attauhid.sholatku` milik proyek `riau-education`.

```bash
npm i -g firebase-tools
firebase login                # login web akun Google (browser); di headless: login --no-localhost
firebase use riau-education
firebase deploy --only hosting,firestore:rules
firebase emulators:start      # uji lokal: firestore 8080, hosting 5000 (functions 5001 opsional)
```

**Pembatasan gratis yang dijaga kode:** tidak ada layanan berbayar yang dipanggil; teks laporan
per tanda terima≤ 8 KiB (rules); satu batch = 2 tulis Firestore per tanda terima, jauh di bawah
kuota tulis harian Spark untuk skala komunitas; hosting hanya statis. Di aplikasi, simpan/
periksa tanda terima lewat Pengaturan → Masjid & Nilai → Laporan → “Tanda terima Firestore”.
Pencarian masjid memakai Google Maps Places API (New) **Nearby Search Pro** yang punya kuota
gratis 5.000 panggilan/bulan per project Google Cloud; aplikasi memakai field mask SKU Pro saja,
cache 30 hari, satu request per pemeriksaan, dan membatasi 200 panggilan per perangkat per bulan.
API key tidak di-commit — isi `googleMapsApiKey=...` di `local.properties` (atau env
`GOOGLE_MAPS_API_KEY`) dan batasi key di Google Cloud ke package Android + SHA-1 rilis serta API
`Places API (New)`.

## Riwayat rilis

- **v1.4.5** — pencarian masjid beralih dari OpenStreetMap (Overpass/Photon) ke **Google Maps
  Places API (New) — Nearby Search** dengan kuota gratis 5.000 panggilan Nearby Search Pro/bulan
  per project. Aplikasi memakai field mask SKU Pro saja (`id`, `displayName`, `location`,
  `types`), satu request per pemeriksaan, cache 30 hari (termasuk hasil kosong), dan batas lokal
  **200 panggilan per perangkat per bulan**. API key diisi lewat `local.properties`
  (`googleMapsApiKey`), env `GOOGLE_MAPS_API_KEY`, atau `-PgoogleMapsApiKey=...` (tidak
  di-commit); tanpa key, deteksi masjid melaporkan layanan belum dikonfigurasi. Permintaan REST
  dari Android menyertakan `X-Android-Package` dan `X-Android-Cert` agar API key ber-restriksi
  Android (package + SHA-1 rilis) diterima. Login/kontribusi OpenStreetMap (OAuth, catatan OSM,
  editor OSM, dependency `security-crypto`) dihapus; bila masjid belum terpetakan, aplikasi
  hanya membuka Google Maps pada titik Anda untuk “Tambahkan tempat” (Google tidak punya API
  tulis gratis). Pesan deteksi masjid kini membedakan “tidak ada masjid di Google Maps dalam
  radius 1 km”, “layanan belum dikonfigurasi/API key ditolak”, “kuota gratis bulan ini habis”,
  dan “layanan tidak dapat dihubungi”; data masjid menampilkan atribusi **Powered by Google**.
  Tanpa perubahan hisab, jadwal, alarm, atau verifikasi 2 sampel GPS.
- **v1.4.3** — rilis perbaikan deteksi masjid & layar bertingkat: pencarian masjid
  OpenStreetMap kini memakai beberapa server Overpass dengan failover otomatis (termasuk
  server regional Asia), cadangan Photon/OSM bila semua server sibuk, cache yang tetap
  dipakai saat internet mati, serta pesan yang membedakan “tidak ada masjid terpetakan
  dalam 1 km” dari “layanan peta tidak dapat dihubungi”. Pemeriksaan manual memakai waktu
  tunggu GPS lebih longgar dan boleh memakai lokasi terakhir yang masih wajar, tetapi
  verifikasi tetap 2 sampel GPS asli berbeda waktu, bukan mock, akurasi ≤100 m, radius
  ±250 m. Deteksi otomatis pada jam shalat yang kekurangan izin “Selalu” kini memberi
  kabar, tidak lagi gagal senyap; pemeriksaan susulan juga dijadwalkan ulang setelah
  perangkat menyala ulang. Layar **Pengaturan, Beranda, Sunnah, dan Dalil** dipecah
  menjadi halaman utama berbasis kartu dan halaman detail per kategori dengan tombol
  kembali — Pengaturan menjadi 8 kategori, Beranda menjadi tab **Hari Ini / Progres /
  Amalan / Akhirat**, Sunnah membuka halaman per kategori, Dalil menjadi kartu kelompok
  per shalat dengan pencarian/filter tetap bekerja; seluruh fitur lama tetap tersedia.
  Tanpa perubahan hisab, jadwal, alarm, atau data pengguna.
- **v2.4.0** — struktur template **Fitness App** disesuaikan satu per satu ke semua fitur
  (bahasa visual v2.3.0 dipertahankan): bilah bawah **BottomBarView** di ponsel dengan tombol
  tengah gradien untuk cek masjid, app bar atas kartu putih radius 32dp, hero shalat berikutnya
  ala **MediterraneanDietView** (dua baris berbilah warna + ring progres berisi sisa waktu),
  strip jadwal horizontal **MealsListView** + header **TitleView**, progres pekan ala
  **BodyMeasurementView** dan **GlassView** (grafik batang mingguan), kapsul gelombang
  **WaveView** untuk capaian hari ini, kartu sunnah berikutnya ala **WorkoutView**, serta
  pemilih kategori sunnah grid **AreaListView**; kartu aplikasi kini radius 8dp borderless
  mengikuti kartu template. Tanpa perubahan hisab, alarm, jadwal, atau data.
- **v2.3.0** — tema **persis template Fitness App** (mitesh77/Best-Flutter-UI-Templates)
  diterapkan di seluruh aplikasi Compose: latar biru-abu `#F2F3F8`, aksen `#00B6F0` dan biru tua
  `#2633C5`, font Roboto (sans bawaan) di semua teks, kartu putih tanpa border dengan bayangan
  lembut, tombol pil biru, dan warna item navigasi suite biru; widget layar utama memakai gradien
  biru yang sama. Skema gelap adalah turunan navy dari biru yang sama. Isi aplikasi tetap
  Pengingat Sholat — yang ditiru persis adalah bahasa visual template-nya.
- **v2.2.0** — tata letak adaptif pola **nowinandroid** + pilihan tema: `NavigationSuiteScaffold`
  resmi (Material 3 Adaptive) dengan `currentWindowAdaptiveInfo()` dari root — bilah bawah di
  ponsel, rel navigasi di tablet potret, drawer di layar lebar — menggantikan bilah melayang
  manual; lebar konten dibatasi 720dp/840dp di layar Medium/Expanded; layar **Dalil kini
  dua-panel** (daftar + detail) di layar lebar, tetap satu kolom di ponsel. Ditambah pilihan
  **Mode Tema Sistem/Terang/Gelap** di Pengaturan → Tampilan & Aksesibilitas (tersimpan,
  langsung berlaku; kontras tinggi tetap sebagai sakelar terpisah). `AGENTS.md` ditambahkan
  sebagai panduan kerja agen yang selalu diperbarui. Tanpa perubahan hisab, alarm, atau data.
- **v2.1.0** — penyatuan semua rilis & worktree lokal ke satu aplikasi: tampilan editorial
  “Zamrud Senja” (palet zamrud–kuningan, tipografi serif, kartu garis rambut, bilah navigasi
  melayang, Beranda ditata ulang) di atas seluruh fitur v2.0.0 (integritas Fase 1–4, perilaku
  v1.5.0/v1.6.0), ditambah tiga gelombang dari worktree sampingan: (1) perbaikan regresi —
  permata terbuang tidak kembali, satu pintu pencatatan manual/masjid dengan multiplier Jumat,
  alarm yatim dibuang & alarm lama dibatalkan bersih, izin “Selalu” via Pengaturan aplikasi,
  aritmetika hari zona-waktu/DST; (2) perangkat & keandalan — rekaman adzan opt-in (foreground
  service + layar penuh, berkas bawaan CC0/pilihan sendiri), Pusat Keandalan Alarm + tes alarm,
  Mode Khusyuk, kunci biometrik opt-in, pola getar pilihan, tasbih digital, Layar Imam, mode
  kiblat Matahari, widget Jadwal Hari Ini + ubin QS (termasuk Senter); (3) fitur canyon —
  aksi notifikasi Sudah/Tunda/Hentikan, kanal terpisah per jenis, qadha & yang terlewat,
  offset masjid ±15 mnt & iqamah, koreksi Hijriah ±2, lintang tinggi, kartu Jumat Berkah &
  Ramadhan (imsak/iftar, Lailatul Qadr, tadarus), kalender puasa sunnah 30 hari, jadwal
  bulanan, onboarding, Tempat Tersimpan, cadangan JSON, mode fokus/kurangi animasi, skala
  teks & kontras tinggi. Adzan memakai satu implementasi MediaPlayer (worktree tidy) yang juga
  menghormati mode bunyi canyon (Mati/Subuh saja/Semua wajib); kanal wajib tetap berbunyi-bawaan
  agar pengingat tidak senyap saat adzan mati.
- **v2.0.0** — gabungan fitur perilaku v1.5.0/v1.6.0 dari `main` dan integritas ibadah Fase 1–4.
  Fase 4 dirombak khusus Spark/gratis di proyek **`riau-education`**: tanda terima
  kini log berantai-hash langsung di Firestore dari aplikasi (rules gabungan: aturan existing
  Riau Education dipertahankan + ledger receipts/meta create-only), tanpa Cloud Functions/Auth
  (keduanya dikunci Blaze untuk proyek baru); hosting di site khusus `pengingat-sholat-riau`.
  Kode Gen1 di `functions/` dipertahankan sebagai jalur opsional Blaze. Protokol HTTP lama digantikan.
  Fase 1: bukti per entri, verifikasi masjid 2 sampel GPS asli, jangkar jam anti-manipulasi,
  jendela qadha hari ini/kemarin, dan jurnal append-only berantai HMAC — catatan berlabel
  “jam meragukan” tidak menerima XP. Fase 2: kode masjid berputar + atestasi saksi jamaah
  bertanda tangan ECDSA dua perangkat dan laporan periode bertanda tangan kunci perangkat.
  Fase 3: QR kode masjid (tampil via ZXing, pindai kamera CameraX + ML Kit; ketik manual tetap ada).
- **v1.6.0** — tahap lingkaran keluarga/masjid dari rencana v1.5.0: daftar nama lokal “Lingkaran
  saya” (tanpa akun/peringkat), jurnal harian “sudah diingatkan”, pesan ajakan via share sheet sistem,
  dan ringkasan pekan diri sendiri yang bisa dibagikan. Nama dan jurnal hanya tersimpan di perangkat.
- **v1.5.0** — fitur yang menggerakkan amal, bukan sekadar mengukur pencatatan: tindak lanjut setelah
  adzan (tombol Sudah/Tunda maks. 2× pada notifikasi, susulan 15 menit dengan “Saya di masjid”),
  rencana malam niat Subuh yang dibawa alarm pagi + pertanyaan “Sesuai rencana?”, sesi amal 60 detik
  (tasbih 33 & tilawah Al-Ikhlas) dan tawaran amalan lanjutan sesudah fardhu, satu fokus pekan ini
  dengan versi 2 menit tiap amalan, muhasabah malam satu pertanyaan + kartu comeback tanpa rasa
  bersalah, dan dalil kontekstual mengikuti waktu hari. Tanpa akun/backend/izin baru; semua data lokal.
- **Perbaikan yang ikut di v2.1.0** — permata terbuang tidak lagi kembali setelah aplikasi ditutup;
  deteksi masjid otomatis mencatat XP **dan** permata lewat jalur yang sama dengan pencatatan manual
  (termasuk multiplier Jumat ×2 untuk permata dari XP shalat/amalan, bonus harian, dan peti);
  alarm lama benar-benar dibatalkan saat jadwal berubah dan pengingat persiapan ikut dibersihkan;
  izin lokasi “Selalu” di Android 11+ membuka Pengaturan aplikasi; deteksi otomatis mensyaratkan
  izin “Selalu” dan hanya menerima lokasi segar; status notifikasi nonaktif ditampilkan di Beranda;
  aritmetika hari mengikuti kalender zona waktu (aman pada hari DST).
- **v1.6.0** — Tasbih digital (getar per ketukan, target & putaran, tersimpan); pola getar
  Lembut/Standar/Tegas; ubin QS “Senter” (tanpa izin kamera); widget Jadwal Hari Ini dengan
  baris berikutnya disorot.
- **v1.5.0** — tranche perangkat: ubin Quick Settings “Sholat Berikutnya”; Layar Imam layar-penuh
  untuk papan masjid; mode kiblat berbasis matahari tanpa sensor (hisab azimut matahari yang sama
  dengan jadwal shalat); kunci biometrik opt-in saat aplikasi dibuka. Logika “shalat berikutnya”
  widget kini dipakai bersama ubin QS.
- **v1.4.4** — Pusat Keandalan Alarm (diagnostik izin notifikasi, channel, exact alarm, baterai,
  DND, layar penuh + tombol perbaikan & tes alarm 10 detik; banner kritis di Beranda) dan Mode
  Khusyuk opt-in di sekitar shalat wajib (bisukan sunnah/persiapan, DND prioritas bila diizinkan,
  wajib tetap berbunyi, mulai/akhiri manual dari Beranda & notifikasi).
- **v1.4.3** — rekaman adzan sebagai pengingat shalat wajib (opt-in): diputar lewat foreground
  service media playback dengan layar penuh saat perangkat terkunci, sumber rekaman bawaan (CC0)
  atau berkas audio pengguna sendiri, berhenti maksimal 5 menit. Sesuai fatwa Lajnah Daimah
  rekaman adzan TIDAK sah sebagai adzan syar'i, jadi fitur ini hanya pengingat masuk waktu —
  tidak untuk sunnah/pengingat awal/nada dering, tidak dijawab seperti adzan hidup, dan layar
  pengingat menegaskan kewajiban tetap menjawab adzan muadzin masjid yang hidup.
- **v1.7.0** — Kartu Jumat Berkah (hitung mundur Jumat, checklist Al-Kahf/shalawat/sedekah/datang awal);
  Tempat Tersimpan Rumah/Kantor/Masjid untuk berpindah lokasi cepat tanpa GPS; pelacak tadarus
  sepanjang tahun di tab Sunnah; aksesibilitas: skala teks 90–130% & kontras tinggi hitam-putih.
- **v1.6.0** — Mode Ramadhan & Puasa: kartu Ramadhan (imsak/iftar, hitung mundur, 10 malam terakhir,
  Lailatul Qadr, zakat fitrah, Idul Fitri) + pelacak tadarus halaman/juz; kalender puasa sunnah 30 hari
  (Ayyamul Bidh, Senin–Kamis, Tasu'a/Asyura, Arafah, Syawal, Daud berjangkar, hari terlarang) dengan
  pengingat imsak opsional; jadwal sebulan + bagikan/salin teks; widget kronometer hidup + lima waktu +
  Hijriah dan ubin Quick Settings; onboarding 4 langkah untuk pemasangan baru; aturan lintang tinggi
  Middle of the Night & One Seventh selain Angle Based.
- **v1.5.0** — “Andal & Responsif” (Prioritas 1 dari peta jalan): aksi notifikasi “Sudah shalat /
  Tunda 10 mnt / Hentikan adzan”; adzan foreground service `mediaPlayback` dengan berkas pilihan
  pengguna (SAF) atau bunyi alarm perangkat dan mode Subuh-saja/semua wajib; kanal notifikasi
  terpisah yang tidak lagi dihapus-dibuat ulang; **Qadha & yang terlewat** (ditandai pengguna
  sendiri, qadha tanpa XP); **Pusat Kesehatan Pengingat** (status izin/baterai/DND + alarm terakhir
  berbunyi + tes alarm 10 detik & tes adzan); jadwal ulang saat jam/zona waktu/tanggal/izin
  exact-alarm berubah; **cadangan JSON** ekspor-impor lewat SAF. Quick-win Prioritas 2–3:
  offset per waktu ±15 mnt mengikuti masjid setempat, jeda iqamah per waktu, koreksi Hijriah ±2 hari,
  baris Imsak–Syuruq, mode fokus & kurangi animasi.
- **v1.5.0** — rombak UI/UX total menjadi bahasa visual editorial “Zamrud Senja”: palet zamrud tua
  + kuningan lembut di atas gading hangat (warna jenuh lama diturunkan kejenuhannya), tipografi
  serif untuk judul & angka waktu dengan Nunito untuk isi, kartu bergaris rambut 1dp tanpa
  bayangan keras, tombol & lencana yang lebih tipis, kepala layar bergaris kuningan, bilah
  navigasi bawah melayang (pil) dengan titik penanda tab aktif, serta penataan ulang posisi
  semua bagian di kelima tab — terutama Beranda: sapaan dibuat ringkas (lencana progres turun
  ke bagian “Progres pekan ini”), jadwal lima waktu & ceklis menjadi fokus tepat di bawah
  shalat berikutnya, pintasan tab naik ke atas dalil, dan langkah harian/peti diturunkan
  sebelum penutup “Janji akhirat”. Widget & warna sistem diselaraskan; golden screenshot
  Paparazzi diperbarui. Tanpa perubahan hisab, alarm, atau data.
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
  **pembaruan dalam aplikasi** dari GitHub Releases dengan verifikasi paket & tanda tangan
  (pada masa itu; kini pembaruan hanya membuka halaman rilis resmi di browser dan tidak memasang APK).
- **v1.2.0** — pilihan jam pengingat Tahajjud kini mengikuti **awal sepertiga malam terakhir**
  di lokasi (dihitung ulang tiap malam dari Maghrib→Subuh), dalil praktik Abu Bakar, Umar, dan
  Abdullah bin Umar ditambahkan ke kartu Tahajjud, serta chip “15 menit” pada pengaturan pengingat
  awal tidak lagi terpotong di layar sempit.
- **v1.1.0** — penyempurnaan tampilan (Material 3 zamrud–emas, tipografi serif, kartu & kompas
  yang lebih terbaca, widget diperbarui) dan pengingat qabliyah dipindah ke **setelah masuk waktu**
  shalat wajib. APK rilis ditandatangani dengan kunci debug project (untuk sideload).
- **v1.0.0** — rilis pertama: hisab matahari, 5 shalat wajib, rawatib & sunnah pilihan, dalil,
  kiblat, widget, dan pengingat offline.
