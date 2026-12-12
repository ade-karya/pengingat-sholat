# Pengingat Sholat — Wajib & Sunnah

Aplikasi Android **offline** (Kotlin + Jetpack Compose) yang mengingatkan:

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
dari kartu jadwal maupun tab **Dalil** yang dapat dicari.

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
> Tanggal Hijriah yang ditampilkan bersifat tabular; awal Ramadhan/Syawal/Dzulhijjah mengikuti sidang isbat.

## Fitur

- Hitung mundur shalat wajib berikutnya + daftar jadwal & sunnah hari ini (ketuk untuk dalil)
- Tampilan Material 3 bernuansa zamrud–emas: tipografi serif untuk judul, kartu jadwal yang lebih
  mudah dipindai, indikator perjalanan menuju shalat berikutnya, dan kompas kiblat yang lebih jelas
- Pilihan jam Tahajjud dihitung dari awal sepertiga malam terakhir lokasi (jam aktual, bukan jam tetap)
- Chip pengaturan responsif — label seperti “15 menit” tidak terpotong pada layar sempit
- Alarm tepat waktu 7 hari ke depan (`AlarmManager`), pengingat awal opsional (0/5/10/15 mnt sebelum)
- Jadwal ulang otomatis setelah reboot & setiap notifikasi berbunyi
- 46 kota Indonesia (WIB/WITA/WIT) atau GPS (izin lokasi, koordinat hanya tersimpan di perangkat)
- Kompas kiblat (sensor magnetik) dengan sudut kiblat great-circle ke Ka'bah
- Widget layar utama: shalat berikutnya + hitung mundur kasar
- Sepenuhnya offline, tanpa akun, tanpa iklan, tanpa pelacak

### Izin yang perlu diberikan

1. **Notifikasi** — agar pengingat tampil.
2. **Alarm & pengingat (exact alarm)** — banner muncul di Beranda bila belum aktif;
   tanpa izin ini Android dapat menunda alarm.
3. **Lokasi** — hanya bila memakai tombol GPS (opsional; pilih kota manual pun bisa).
4. Agar tidak terlambat pada sebagian ponsel: matikan pembatasan baterai untuk aplikasi ini
   dan pastikan mode Jangan Ganggu tidak memblokirnya.

## Membangun dari kode sumber

Butuh JDK 17 dan Android SDK (platform 35).

```bash
# sesuaikan ANDROID_HOME dengan SDK Anda
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew testDebugUnitTest          # menjalankan unit test hisab
./gradlew assembleDebug              # APK debug: app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease            # APK release (ditandatangani kunci debug bawaan project ini)
```

Di Android Studio: *Open* folder ini → *Run* pada perangkat/emulator.

## Struktur

```
app/src/main/java/id/attauhid/sholatku/
├── MainActivity.kt          # navigasi tab + layar Beranda (hitung mundur & jadwal)
├── data/
│   ├── PrayerCalculator.kt  # hisab Meeus + metode sudut + ikhtiyat
│   ├── IslamicCalendar.kt   # kalender Hijriah tabular + arah kiblat
│   ├── Data.kt              # 46 kota, dalil Al-Qur'an/Hadits, info sunnah
│   ├── Schedule.kt          # menyusun pengingat wajib+sunnah harian (termasuk Jumat & Ramadhan)
│   └── Store.kt             # pengaturan lokal (SharedPreferences)
├── alarm/                   # AlarmScheduler, PrayerReceiver, BootReceiver
├── widget/                  # widget layar utama
└── ui/                      # tema, komponen bersama, layar Sunnah, Dalil, Pengaturan, Kiblat
```

## Lisensi & penggunaan

Boleh digunakan dan dikembangkan untuk keperluan pribadi/komunitas masjid.
Terjemahan ayat mengikuti makna terjemahan Kemenag RI; terjemahan hadits ringkas —
untuk kajian mendalam silakan merujuk kitab induk dan syarahnya.

## Riwayat rilis

- **v1.2.0** — pilihan jam pengingat Tahajjud kini mengikuti **awal sepertiga malam terakhir**
  di lokasi (dihitung ulang tiap malam dari Maghrib→Subuh), dalil praktik Abu Bakar, Umar, dan
  Abdullah bin Umar ditambahkan ke kartu Tahajjud, serta chip “15 menit” pada pengaturan pengingat
  awal tidak lagi terpotong di layar sempit.
- **v1.1.0** — penyempurnaan tampilan (Material 3 zamrud–emas, tipografi serif, kartu & kompas
  yang lebih terbaca, widget diperbarui) dan pengingat qabliyah dipindah ke **setelah masuk waktu**
  shalat wajib. APK rilis ditandatangani dengan kunci debug project (untuk sideload).
- **v1.0.0** — rilis pertama: hisab matahari, 5 shalat wajib, rawatib & sunnah pilihan, dalil,
  kiblat, widget, dan pengingat offline.
