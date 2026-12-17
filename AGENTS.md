# AGENTS.md — Pengingat Sholat

> **File ini hidup: perbarui selalu.** Setiap agen (AI) yang bekerja di repo ini wajib
> memperbarui file ini bila menemukan hal baru yang relevan untuk agen berikutnya —
> perintah build berubah, dependensi/arsitektur baru, jebakan (gotcha) baru, atau
> konvensi baru. Tulis ringkas dan faktual; jangan jadikan file ini changelog fitur
> (changelog ada di `README.md` → Riwayat rilis).

## Ringkasan proyek

- Aplikasi Android **Pengingat Sholat** (`id.attauhid.sholatku`), Kotlin + Jetpack Compose (Material 3), minSdk 26, target/compileSdk 35, JDK 17.
- Mengingatkan shalat wajib 5 waktu + sunnah (rawatib, Dhuha, Tahajjud, Witir, Tarawih, dll.) dengan **hisab offline** (algoritma posisi matahari Meeus), dalil Al-Qur'an/hadits bersumber, kompas kiblat, widget, dan progres harian (XP/permata/streak — ditegaskan sebagai penanda aplikasi, **bukan pahala**).
- Versi terkini: **1.4.4** (`versionCode` 14 di `app/build.gradle.kts`). Tiap menaikkan versi: naikkan `versionCode` + `versionName` dan tambah entri di `README.md` → Riwayat rilis. Catatan: garis rilis publik sengaja tetap **1.4.\*** meskipun kode memuat fitur 2.x; jangan “membetulkan” nomor versi tanpa instruksi pemilik proyek karena itu menentukan rilis mana yang dianggap lebih baru oleh `Updater`.
- **Rilis publik 1.4.x dibangun dari cabang `release/v1.4.3`, BUKAN `main`.** `main` memuat fitur 2.x (ML Kit barcode scanner `libbarhopper_v3.so` ±19 MB untuk 4 ABI, CameraX, Firestore, ZXing) sehingga APK-nya ~25,8 MB; APK rilis 1.4.x harus tetap ~2 MB (v1.4.4 Google Maps = 1,88 MB, v1.4.3 = 2,00 MB). Perubahan fitur untuk rilis publik 1.4.x di-port ke `release/v1.4.3`, lalu tag `v1.4.4` dipindah ke commit cabang itu.
- Bahasa dokumentasi & UI: Indonesia. Teks dalil wajib bersumber (kitab + nomor hadits); terjemahan mengikuti Kemenag RI.

## Build & test

```bash
export ANDROID_HOME=/tmp/opencode/android-sdk   # sesuaikan dengan mesin; berisi platform-35
./gradlew :app:compileDebugKotlin --offline     # kompilasi cepat
./gradlew :app:testDebugUnitTest --offline \
  --tests "id.attauhid.sholatku.PrayerCalculatorTest" \
  --tests "id.attauhid.sholatku.FeatureRulesTest" \
  --tests "id.attauhid.sholatku.RegressionFixTest"
./gradlew :app:recordPaparazziDebug --offline   # perbarui golden screenshot SETELAH perubahan visual disengaja
./gradlew :app:verifyPaparazziDebug --offline   # verifikasi golden (termasuk di testDebugUnitTest)
./gradlew :app:lintDebug --offline              # wajib bersih sebelum rilis
./gradlew :app:assembleDebug                    # APK debug
./gradlew :app:assembleRelease                  # APK release (butuh keystore, lihat bawah)
```

- Dependensi adaptif/notification-suite di-cache Gradle lokal; bila `--offline` gagal resolve, jalankan sekali tanpa `--offline` (repo Google/Maven terjangkau). Dependensi test (Paparazzi/Robolectric/org.json) juga perlu sekali unduh daring sebelum mode `--offline` bersih.
- Mesin kerja ini memakai JDK 21 (bukan JDK 17) tetapi Gradle 8.9 + AGP 8.7.3 berjalan normal; `sourceCompatibility`/`jvmTarget` proyek tetap 17.
- `gradle.properties` mengaktifkan build cache + configuration cache + parallel + heap 4GB — build ulang tanpa perubahan sumber selesai dalam hitungan detik. Bila configuration cache bermasalah dengan skrip build, jalankan dengan `--no-configuration-cache` untuk diagnosis (jangan matikan permanen tanpa alasan).
- **API key Google Maps (Places API New)** tidak di-commit: isi `googleMapsApiKey=...` di `local.properties` (gitignored), atau env `GOOGLE_MAPS_API_KEY`, atau `-PgoogleMapsApiKey=...`. Gradle memasukkannya ke `BuildConfig.GOOGLE_MAPS_API_KEY`; kosong berarti deteksi masjid melaporkan layanan belum dikonfigurasi (build/test tetap jalan).
- Jangan klaim selesai tanpa menjalankan test yang relevan dan melaporkan hasilnya apa adanya.

## Arsitektur (peta paket)

```
app/src/main/java/id/attauhid/sholatku/
├── MainActivity.kt      # satu activity; AppRoot: onboarding / kunci biometrik / NavigationSuiteScaffold adaptif
├── data/                # PrayerCalculator (hisab), IslamicCalendar, Schedule, Store (SettingsStore),
│                        # ProgressStore (jurnal/XP/permata/bukti), Amalan, Behavior, Integrity, Witness,
│                        # FirestoreReceipts, SignedReport, Backup, FastingRules, MonthlySchedule,
│                        # SavedPlaces, ReminderRules, TasbihRules, VibrationPatterns, Surga, Data
├── alarm/               # AlarmScheduler (kanal per jenis), PrayerReceiver (aksi notifikasi),
│                        # AdhanService/AdhanRules/AdhanActivity, AlarmHealth,
│                        # KhusyukManager/Receiver/Rules, BootReceiver
├── location/            # LocationAutoRefresh, ReverseGeocoder, MosqueFinder (Google Places API), MapLinks, MosqueCheck (+verifikasi)
├── security/            # AppLock — BiometricPrompt platform (API 29+ untuk BiometricManager)
├── update/              # Version + Updater (GitHub Releases; hanya membuka browser, TIDAK memasang APK)
├── widget/              # PrayerWidgetProvider, PrayerScheduleWidgetProvider, *TileService (QS)
└── ui/                  # Theme, Components, HomeScreen, OtherScreens (Sunnah/Dalil), QiblaScreen,
                         # SettingsScreens, OnboardingScreen, AmalanSession, IntegrityTools,
                         # QrCode/QrScanner, ImamActivity, TasbihActivity, MonthlyScheduleDialog
```

## Konvensi UI/UX (penting, hasil rombak v1.5.0/v2.1.0)

- Tema **persis template Fitness App** (mitesh77/Best-Flutter-UI-Templates): latar #F2F3F8, aksen #00B6F0 + biru tua #2633C5, font Roboto = `FontFamily.Default` (semua teks sans, termasuk judul), kartu putih tanpa border dengan bayangan lembut (`ChunkyCard` kini borderless + elevasi 6dp), tombol pil biru. Nama konstanta warna lama dipertahankan (nilai biru) — ubah nilai di Theme, bukan nama. Skema gelap adalah turunan navy; template asli hanya terang. Isi tetap Pengingat Sholat — yang ditiru persis adalah bahasanya, bukan konten fitness-nya.
- `ChunkyCard`/`ChunkyButton` adalah nama lama: kini kartu borderless + elevasi halus (tanpa bayangan keras, tanpa garis tepi). Bentuk bawaan `ChunkyCard` radius **8dp** (kartu template); kartu daun ala template memakai sudut kanan-atas 68dp lewat parameter `shape`. Jangan kembalikan gaya “chunky” lama.
- Struktur template disesuaikan satu per satu ke fitur (v2.4.0, branch `feat/fitness-exact-template`): **BottomBarView** (hanya Compact; bar putih elevasi 16, tombol tengah gradien `#2633C5→#6A88E5` 60dp untuk “Saya di masjid sekarang” via `checkMosqueFromBar()`; Medium/Expanded tetap `NavigationSuiteScaffold`), app bar atas kartu putih radius bawah-kiri 32dp (`HomeTopBar`), hero **MediterraneanDietView** (`NextPrayerHero`: dua baris berbilah `#87A0E5`/`#F56E98` + ring 108dp sapuan 220° berisi sisa waktu), strip **MealsListView** + **TitleView** (`PrayerTimesStrip`, kartu 130×216dp gradien per shalat; `ScheduleCard` kini hanya pengingat sunnah & persiapan), **BodyMeasurementView** + **GlassView** di `ProgressSection` (fardhu hari ini besar, tiga kolom nilai; kartu `#D7E0F9` berisi grafik batang pekan — mode gelap memakai `tertiaryContainer`), kapsul gelombang **WaveView** dua lapis di header `DailyMissionCard` (`WaveCapsule`; teks persen putih bila ≥55, biru tua bila tidak), kartu sunnah berikutnya ala **WorkoutView** (gradien `#2633C5→#6F56E8`, panah lingkaran membuka kategori), dan grid 2 kolom **AreaListView** di atas `SunnahScreen` (pemilih kategori). **WaterView** (tombol +/− hidrasi) dan **RunningView** (teks motivasi 10sp) sengaja tidak diadopsi mentah: tidak ada fitur hidrasi, dan teks dalil konteks harus tetap terbaca (`ContextualDalilCard` hanya dibuat kartu putih ala RunningView). Border pada baris pilihan terpilih & jadwal terlarang dipertahankan karena fungsional.
- Navigasi adaptif ala nowinandroid: `currentWindowAdaptiveInfo()` dihitung di root `AppRoot` (`MainActivity.kt`) dan diteruskan ke layar yang butuh; `NavigationSuiteScaffold(layoutType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(info))` — bar bawah di ponsel, rail di tablet potret, drawer di layar lebar; konten dibatasi 720dp (Medium) / 840dp (Expanded). Properti kelas lebarnya `windowSizeClass.windowWidthSizeClass` (androidx.window), bukan `widthSizeClass` (itu milik artifact windowsizeclass Material 3 — jangan tertukar). Dalil memakai pola list–detail dua panel di Medium/Expanded (`DalilTwoPane` di `OtherScreens.kt`), satu kolom di ponsel. Dependensi: `material3-adaptive-navigation-suite` (BOM); `ListDetailPaneScaffold` dari `material3-adaptive-layout` **tidak** tersedia untuk BOM 2024.10.01 — jangan menambahkannya tanpa menaikkan BOM.
- Tema: pilihan pengguna **Sistem/Terang/Gelap** (`ThemeMode` di `data/Store.kt`, pref `themeMode`, bawaan Sistem) diteruskan sebagai `darkTheme` ke `PengingatSholatTheme`; kontras tinggi adalah sakelar terpisah di atasnya. Pengaturan ada di Pengaturan → Tampilan & Aksesibilitas.
- **Pengaturan bertingkat (v1.4.3)**: `SettingsScreen` bukan lagi satu `LazyColumn` panjang. Halaman utama = hub kartu kategori; tiap kategori membuka halaman detail (`SettingsPage` enum, `rememberSaveable`, `BackHandler` + tombol kembali) berisi `SectionCard` terkait. Saat menambah pengaturan baru, taruh di halaman kategori yang tepat dan pastikan `gpsMessage`/`actionMessage` tetap tampil di halaman tempat aksi dipicu. Signature `SettingsScreen` dipertahankan agar `MainActivity` tidak perlu tahu struktur internal.
- **Beranda/Sunnah/Dalil bertingkat (v1.4.3)**: Beranda memakai pemilih halaman `HomePage` (Hari Ini/Progres/Amalan/Akhirat) berupa tab kartu `stickyHeader` di satu `LazyColumn` (`homeListState` digulir ke atas saat ganti halaman; feedback & confetti di lapisan atas). Sunnah = hub (ringkasan + hero berikutnya + grid kategori + kartu kalender) → `SunnahCategoryPage`/`SunnahCalendarPage` dengan `BackHandler` di tingkat halaman (jangan pasang `BackHandler` di dalam item `LazyColumn` — handler terlepas saat item tergulir keluar; lihat komentar `DetailPageHeader`). Dalil = hub kartu kelompok (`DalilData.grouped()`) → `DalilGroupPage`; pencarian/filter disimpan di `DalilScreen` dan diteruskan, pola dua-panel hanya di dalam halaman kelompok. Signature `HomeScreen`/`SunnahScreen`/`DalilScreen` dan signature kartu golden Paparazzi tidak diubah.
- Tata letak Beranda: sapaan → shalat berikutnya → banner → Ramadan/Jumat → kartu konteks → jadwal & ceklis → progres → peti → janji akhirat. Pertahankan hierarki ini kecuali diminta berubah.
- `FontWeight.Black` hanya untuk pemetaan font Nunito 900 di Theme; di UI pakai ExtraBold/Bold.
- Paparazzi: tanda tangan fungsi yang dipakai `ScreenshotQaTest` (mis. `AkhiratCard`, `DailyQuestCard`, `ChestCard`, `DalilHariIniCard`, `StreakCalendar`) **jangan diubah sembarangan** — ubah hanya bila perlu, lalu `recordPaparazziDebug` dan periksa hasil visualnya.
- Alias versi katalog Gradle: segmen `class` terlarang sebagai alias (mis. `m3-window-sizeclass`, bukan `...-size-class`).

## Aturan domain yang tidak boleh dilanggar

- **Hisab**: jangan ubah `PrayerCalculator`/`ScheduleBuilder` tanpa menjalankan `PrayerCalculatorTest` (verifikasi Kemenag: Jakarta 1 Mar 2025 selisih ≤1 mnt dari jadwal resmi). Tanggal Hijriah berganti saat **Maghrib**, bukan tengah malam.
- **Tanpa self-update**: aplikasi tidak boleh mengunduh/memasang APK sendiri (jangan tambah `REQUEST_INSTALL_PACKAGES`/FileProvider). `Updater` hanya memeriksa GitHub Releases lalu membuka browser.
- **Offline-first & privasi**: tanpa akun/pelacak/iklan; internet hanya untuk reverse-geocode (cache 30 hari), pencarian masjid Google Maps Places API saat pemeriksaan, tanda terima Firestore (bila dipakai), dan cek pembaruan saat tombol ditekan. Tidak ada lagi login/kontribusi/token OpenStreetMap.
- **Pencarian masjid**: `MosqueFinder` memakai **Google Maps Places API (New) Nearby Search** (`POST places:searchNearby`, `includedTypes=["mosque"]`, radius 1 km, `rankPreference=DISTANCE`, maks 20). Field mask dibatasi ke `places.id,places.displayName,places.location,places.types` = SKU **Nearby Search Pro** (kuota gratis 5.000 panggilan/bulan per project Google Cloud); **jangan** menambah field telepon/website/rating/jam buka/ulasan (naik ke Enterprise, gratis hanya 1.000/bulan) dan jangan menambah request kedua per pemeriksaan. API key dari `BuildConfig.GOOGLE_MAPS_API_KEY` (lihat bagian build); batasi di Google Cloud ke Android app (package + SHA-1 rilis) dan API `Places API (New)` saja. Panggilan REST dari aplikasi **wajib** mengirim header `X-Android-Package` dan `X-Android-Cert` (SHA-1 sertifikat APK, huruf besar tanpa titik dua) — tanpa keduanya Google membalas 403 `PERMISSION_DENIED`. Pengaman kuota: cache 30 hari (termasuk hasil kosong) + batas lokal `GOOGLE_MONTHLY_CALL_BUDGET` = 200 panggilan per perangkat per bulan. Hasil harus membedakan `Found`, `NoneNearby` (“tidak ada masjid terpetakan”), dan `Unavailable(reason)` (`NOT_CONFIGURED`/`QUOTA_EXCEEDED`/`NETWORK`); jangan samakan semuanya menjadi `null`. Verifikasi tetap 2 sampel GPS asli berbeda waktu (bukan mock, akurasi ≤100 m, radius ±250 m); kelonggaran fix/last-known hanya untuk memperoleh titik pencarian, bukan untuk melonggarkan verifikasi.
- **Tanpa OSM**: fitur login/kontribusi OpenStreetMap sudah dihapus (jangan tambah ulang `OsmAuth`/`OsmContribution`). Untuk masjid yang belum terpetakan, `MapLinks.googleMapsUrl` hanya membuka Google Maps di browser/aplikasi peta (Google tidak punya API tulis gratis). Tampilkan atribusi `Powered by Google` (`MosqueFinder.ATTRIBUTION`) di layar yang menampilkan data masjid.
- **Pencatatan**: jalur manual, aksi notifikasi, dan deteksi masjid harus konsisten (bukti `EntryEvidence`, jendela qadha hari ini/kemarin, jam meragukan tidak menerima XP). Verifikasi masjid = 2 sampel GPS asli berbeda waktu; mock/akurasi buruk ditolak.
- Alarm: `requestCode` stabil dari ID (kaggle) + `legacyId`/`legacyRequestCode` untuk membersihkan alarm lama; alarm yatim dari pengaturan lama harus dibuang oleh `isCurrentReminder` di `PrayerReceiver`.

## Keamanan & rilis (jangan dilanggar)

- **Keystore rilis privat TIDAK ada di repo.** Keadaan terkini di mesin ini: `/kaggle/working/dari-workspace/.credentials/release-signing/pengingat-sholat.keystore` (salinan lain di `/kaggle/working/release-signing/`), dengan `keystore.properties` di `/kaggle/working/pengingat-sholat/`. Untuk build release di worktree lain: buat `keystore.properties` di root worktree dengan `storeFile` absolut ke file tsb. File itu **gitignored** — jangan pernah commit file kredensial/token/keystore dalam bentuk apa pun, dan jangan tampilkan isinya di log/chat.
- Tanpa keystore, `assembleRelease` jatuh ke **tanda tangan debug** (build.gradle) — APK seperti itu **dilarang** diunggah sebagai rilis resmi (sinyal Play Protect). Selalu verifikasi: `apksigner verify --verbose --print-certs` harus menunjukkan `CN=Pengingat Sholat, O=Komunitas Pengingat Sholat, C=ID`, SHA-256 `847d12cd8ba4650c6d570ba83186e4ce95863fc49abff867b5227927f5fa7bd0`, skema v2.
- Alur rilis GitHub: unit test → record Paparazzi bila visual berubah → lint bersih → `assembleRelease` signed → salin APK ke `PengingatSholat-vX.Y.Z.apk` → buat `PengingatSholat-vX.Y.Z-tanda-tangan.zip` (README + `apk-signing-block.bin` dari EOCD + `apksigner-verify.txt` + `SHA256SUMS.txt`) → tag `vX.Y.Z` (lightweight) → push → `gh release create` dengan catatan dari README → unduh kembali aset dan cocokkan SHA-256 + sertifikat. Urutan publikasi terakhir harus versi tertinggi agar menjadi rilis *latest*.
- Token GitHub: jangan ditulis ke remote/config repo; pakai sesaat lewat environment untuk push/`gh`, lalu cabut salinannya.

## Git & worktree

- Repo ini sering punya banyak worktree (`git worktree list`) — **periksa dulu** sebelum menyentuh branch apa pun; jangan checkout/pindah branch di worktree lain tanpa izin, dan jangan asumsikan `main` lokal mutakhir (bandingkan dengan `origin/main`).
- Perubahan belum ter-commit di worktree lain adalah pekerjaan sesi lain: perlakukan read-only (ambil patch/snapshot commit di worktree sendiri) kecuali pemiliknya menyuruh menggabungkannya.
- Riwayat commit ringkas bergaya: `feat: … (vX.Y.Z)`, `merge: …`, `snapshot: …`, `test: …`. Satu commit per perubahan bermakna; perbaiki di commit yang sama bila masih dalam pekerjaan yang sama.
- Setelah merge besar: selalu kompilasi + test + lint, dan periksa hasil visual (golden) — merge tekstual yang “bersih” belum tentu benar secara semantik (contoh jebakan: kurung hilang di sambungan test, `markDone` ganda, dua implementasi `AdhanService`).

## Memelihara file ini

Perbarui `AGENTS.md` (commit bersama perubahan terkait) setiap kali:
1. Perintah build/test/rilis berubah atau dependensi arsitektur baru ditambah.
2. Paket/berkas penting baru dibuat atau dipindah.
3. Ditemukan jebakan baru (API eksperimental, alias Gradle terlarang, perilaku Paparazzi/lint, dsb.).
4. Konvensi UI/domain berubah.

Terakhir diperbarui: 2026-12-17 (rilis v1.4.4: pencarian masjid pindah dari OpenStreetMap ke Google Maps Places API New dengan batas gratis 5.000 panggilan Nearby Search Pro/bulan + pagar lokal 200 panggilan/perangkat/bulan; header `X-Android-Package`/`X-Android-Cert` wajib untuk API key ber-restriksi Android; login/kontribusi OSM dihapus, dialog masjid belum terpetakan hanya membuka Google Maps; API key lewat local.properties/env).
