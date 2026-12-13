package id.attauhid.sholatku.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.TimeZone

/** Mode tema pilihan pengguna (Pengaturan → Tampilan & Aksesibilitas). */
enum class ThemeMode(val label: String, val description: String) {
    SYSTEM("Sistem", "Mengikuti mode terang/gelap perangkat"),
    LIGHT("Terang", "Selalu memakai tema terang"),
    DARK("Gelap", "Selalu memakai tema gelap"),
}

/**
 * Seluruh pengaturan disimpan lokal di SharedPreferences (offline, tanpa akun).
 * State Compose dibaca dari sini agar UI langsung reaktif terhadap perubahan.
 */
class SettingsStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("pengingat_sholat", Context.MODE_PRIVATE)

    var cityName by mutableStateOf(prefs.getString("city", "Jakarta") ?: "Jakarta")
        private set
    var latitude by mutableDoubleStateOf(prefs.getFloat("lat", -6.2088f).toDouble())
        private set
    var longitude by mutableDoubleStateOf(prefs.getFloat("lng", 106.8456f).toDouble())
        private set
    var timeZoneId by mutableStateOf(prefs.getString("tz", "Asia/Jakarta") ?: "Asia/Jakarta")
        private set
    var isGps by mutableStateOf(prefs.getBoolean("gps", false))
        private set

    // Detail wilayah hasil GPS. Untuk pengguna lama yang memilih kota manual,
    // nilai awal diambil dari daftar kota agar kode negara/provinsi langsung terisi.
    private val seedCity: City? = if (prefs.getBoolean("gps", false)) {
        null
    } else {
        Cities.find(prefs.getString("city", "Jakarta") ?: "Jakarta")
    }
    var countryCode by mutableStateOf(
        prefs.getString("loc_country_code", seedCity?.countryCode ?: "") ?: ""
    )
        private set
    var countryName by mutableStateOf(
        prefs.getString("loc_country_name", seedCity?.countryName ?: "") ?: ""
    )
        private set
    var province by mutableStateOf(
        prefs.getString("loc_province", seedCity?.province ?: "") ?: ""
    )
        private set
    var cityDetail by mutableStateOf(
        prefs.getString("loc_city", seedCity?.name ?: "") ?: ""
    )
        private set
    var district by mutableStateOf(prefs.getString("loc_district", "") ?: "")
        private set
    var locationResolvedAt by mutableLongStateOf(prefs.getLong("loc_resolved_at", 0L))
        private set
    /**
     * Mode lokasi otomatis: saat aplikasi dibuka, lokasi GPS disegarkan dengan
     * jeda aman. Memilih kota secara manual akan mematikan mode ini.
     */
    var autoLocation by mutableStateOf(
        if (prefs.contains("autoLocation")) prefs.getBoolean("autoLocation", true)
        // Migrasi v1.2.0: pengguna yang sudah memilih kota manual tidak langsung
        // ditimpa GPS; pengguna baru memakai mode otomatis.
        else !prefs.contains("city") || prefs.getBoolean("gps", false)
    )
        private set
    var lastLocationAttemptAt by mutableLongStateOf(prefs.getLong("lastLocationAttempt", 0L))
        private set
    /**
     * Opt-in (bawaan mati): saat waktu shalat wajib tiba — dan sekali lagi
     * 10 menit kemudian — aplikasi membaca lokasi satu kali untuk mengetahui
     * apakah pengguna berada di masjid. Membutuhkan izin lokasi latar belakang
     * (“Izinkan selalu”) pada Android 10+.
     */
    var mosqueCheckEnabled by mutableStateOf(prefs.getBoolean("mosqueCheck", false))
        private set

    // #2 Rencana malam untuk Subuh besok (di mana / berangkat / bersama siapa).
    var nightPlace by mutableStateOf(prefs.getString("niat_place", "") ?: "")
        private set
    var nightDepart by mutableStateOf(prefs.getString("niat_depart", "") ?: "")
        private set
    var nightCompanion by mutableStateOf(prefs.getString("niat_companion", "") ?: "")
        private set
    /** Kunci hari (yyyy-MM-dd) Subuh yang direncanakan. */
    var nightForKey by mutableStateOf(prefs.getString("niat_for_key", "") ?: "")
        private set
    /** Hari yang sudah dievaluasi “sesuai rencana?” sesudah Subuh dicatat. */
    var niatCheckedForKey by mutableStateOf(prefs.getString("niat_checked_key", "") ?: "")
        private set

    // #4 Satu fokus pekan ini (berlaku hanya pada pekannya sendiri).
    var weeklyFocusId by mutableStateOf(prefs.getString("focus_id", "") ?: "")
        private set
    var weeklyFocusWeek by mutableStateOf(prefs.getString("focus_week", "") ?: "")
        private set

    // #5 Muhasabah malam: amal yang terasa mudah + hambatan hari ini.
    var muhasabahDate by mutableStateOf(prefs.getString("muhasabah_date", "") ?: "")
        private set
    var muhasabahEasy by mutableStateOf(prefs.getString("muhasabah_easy", "") ?: "")
        private set
    var muhasabahHindrance by mutableStateOf(prefs.getString("muhasabah_hindrance", "") ?: "")
        private set

    /** Hari kartu comeback terakhir disembunyikan pengguna. */
    var comebackDismissedKey by mutableStateOf(prefs.getString("comeback_dismissed", "") ?: "")
        private set

    // #6 Lingkaran keluarga/sahabat: nama saja, hanya di perangkat ini.
    var circleMembers by mutableStateOf(
        prefs.getString("circle_members", "")
            ?.split("|")?.map { it.trim() }?.filter { it.isNotBlank() }
            ?: emptyList()
    )
        private set

    var method by mutableStateOf(
        runCatching {
            CalculationMethod.valueOf(prefs.getString("method", CalculationMethod.KEMENAG.name)!!)
        }.getOrDefault(CalculationMethod.KEMENAG)
    )
        private set
    var madhab by mutableStateOf(
        runCatching { Madhab.valueOf(prefs.getString("madhab", Madhab.SHAFII.name)!!) }
            .getOrDefault(Madhab.SHAFII)
    )
        private set
    var ikhtiyatMinutes by mutableIntStateOf(prefs.getInt("ikhtiyat", 2))
        private set
    /** Pengingat tambahan sebelum waktu wajib (menit). 0 = mati. */
    var preReminderMinutes by mutableIntStateOf(prefs.getInt("preReminder", 10))
        private set
    var tahajjudOffsetMinutes by mutableIntStateOf(prefs.getInt("tahajjudOffset", 0))
        private set
    var soundEnabled by mutableStateOf(prefs.getBoolean("sound", true))
        private set
    var vibrateEnabled by mutableStateOf(prefs.getBoolean("vibrate", true))
        private set

    /**
     * Opt-in (bawaan mati): putar rekaman adzan sebagai pengingat masuk waktu
     * shalat wajib. Ini HANYA pengingat — bukan adzan syar'i dan tidak
     * menggantikan muadzin masjid (fatwa Lajnah Daimah: adzan dari rekaman
     * tidak sah sebagai adzan shalat). Rekaman hanya dipakai untuk shalat
     * wajib tepat waktu; tidak untuk sunnah, pengingat awal, atau nada dering.
     */
    var adhanEnabled by mutableStateOf(prefs.getBoolean("adhan", false))
        private set

    /** URI berkas audio pilihan pengguna sendiri (SAF, izin persisten). Null = rekaman bawaan aplikasi. */
    var adhanCustomUri by mutableStateOf(prefs.getString("adhan_custom_uri", null))
        private set
    var adhanCustomName by mutableStateOf(prefs.getString("adhan_custom_name", null))
        private set

    val hasCustomAdhan: Boolean get() = !adhanCustomUri.isNullOrBlank()

    /**
     * Opt-in (bawaan mati): Mode Khusyuk — pada jendela di sekitar shalat
     * wajib, gangguan disenyapkan (DND prioritas bila pengguna memberi akses
     * kebijakan notifikasi; bila tidak, hanya notifikasi aplikasi sendiri
     * yang dibisukan) sementara pengingat shalat wajib tetap berbunyi.
     * Pengaturan jendela dalam menit sebelum/sesudah waktu wajib.
     */
    var khusyukEnabled by mutableStateOf(prefs.getBoolean("khusyuk", false))
        private set
    var khusyukMinutesBefore by mutableIntStateOf(prefs.getInt("khusyuk_before", 10))
        private set
    var khusyukMinutesAfter by mutableIntStateOf(prefs.getInt("khusyuk_after", 10))
        private set

    /**
     * Sesi khusyuk yang sedang berjalan (ditulis receiver/manager lewat
     * instance SettingsStore lain, jadi dibaca langsung dari prefs — bukan
     * state Compose yang ter-cache per instance).
     */
    fun khusyukActiveUntil(): Long = prefs.getLong("khusyuk_until", 0L)
    fun khusyukPreviousFilter(): Int = prefs.getInt("khusyuk_prev_filter", -1)
    fun isKhusyukActive(now: Long = System.currentTimeMillis()): Boolean =
        khusyukActiveUntil() > now

    fun setKhusyukSession(untilMillis: Long, previousFilter: Int) {
        prefs.edit()
            .putLong("khusyuk_until", untilMillis)
            .putInt("khusyuk_prev_filter", previousFilter)
            .apply()
    }

    fun clearKhusyukSession() {
        prefs.edit().remove("khusyuk_until").remove("khusyuk_prev_filter").apply()
    }

    /**
     * Opt-in (bawaan mati): kunci aplikasi dengan biometrik/kredensial
     * perangkat setiap aplikasi dibuka. Hanya boleh diaktifkan bila perangkat
     * memang bisa mengautentikasi (diperiksa UI Pengaturan) agar tidak terkunci permanen.
     */
    var biometricEnabled by mutableStateOf(prefs.getBoolean("biometric", false))
        private set

    fun updateBiometricEnabled(enabled: Boolean) {
        biometricEnabled = enabled
        prefs.edit().putBoolean("biometric", enabled).apply()
    }

    /** Pola getar pengingat pilihan pengguna (bawaan STANDAR). */
    var vibrationLevel by mutableStateOf(
        runCatching {
            VibrationLevel.valueOf(prefs.getString("vibrate_pattern", VibrationLevel.STANDARD.name)!!)
        }.getOrDefault(VibrationLevel.STANDARD)
    )
        private set

    fun updateVibrationLevel(level: VibrationLevel) {
        vibrationLevel = level
        prefs.edit().putString("vibrate_pattern", level.name).apply()
    }

    // --- Tasbih digital: dibaca langsung dari prefs (state dipakai antar-sesi) ---
    fun tasbihCount(): Int = prefs.getInt("tasbih_count", 0)
    fun tasbihRounds(): Int = prefs.getInt("tasbih_rounds", 0)
    fun tasbihDzikir(): String? = prefs.getString("tasbih_dzikir", null)
    fun tasbihTarget(): Int = prefs.getInt("tasbih_target", 99)

    fun saveTasbih(count: Int, rounds: Int, dzikirKey: String, target: Int) {
        prefs.edit()
            .putInt("tasbih_count", count)
            .putInt("tasbih_rounds", rounds)
            .putString("tasbih_dzikir", dzikirKey)
            .putInt("tasbih_target", target)
            .apply()
    }

    // ---------------------------------------------------------- v1.5: adzan & audio
    /** Mode bunyi panjang adzan: mati / hanya Subuh / semua wajib. */
    var adzanMode by mutableStateOf(
        runCatching {
            AdzanMode.valueOf(prefs.getString("adzanMode", AdzanMode.ALL_WAJIB.name)!!)
        }.getOrDefault(AdzanMode.ALL_WAJIB)
    )
        private set

    /** URI berkas audio adzan pilihan pengguna (SAF, izin persist). Null = bunyi alarm perangkat. */
    var adzanAudioUri by mutableStateOf(prefs.getString("adzanAudioUri", null))
        private set

    // ---------------------------------------------------------- v1.5: offset & iqamah
    private val offsetState = mutableStateMapOfPrayerInts("offset_") { 0 }
    private val iqamahState = mutableStateMapOfPrayerInts("iqamah_") { IqamahTiming.defaultFor(it) }

    fun prayerOffsetMinutes(kind: PrayerKind): Int = offsetState[kind] ?: 0
    fun iqamahMinutes(kind: PrayerKind): Int = iqamahState[kind] ?: IqamahTiming.defaultFor(kind)
    fun prayerOffsets(): Map<PrayerKind, Int> = PrayerKind.entries.associateWith { prayerOffsetMinutes(it) }

    // ---------------------------------------------------------- v1.5: kalender & tampilan
    /** Koreksi tanggal Hijriah tabular ±2 hari mengikuti penetapan setempat. */
    var hijriCorrectionDays by mutableIntStateOf(prefs.getInt("hijriCorrection", 0).coerceIn(-2, 2))
        private set

    /** Mode tenang: sembunyikan unsur gamifikasi (misi XP, peti, peta akhirat) dari Beranda. */
    var focusMode by mutableStateOf(prefs.getBoolean("focusMode", false))
        private set

    /** Kurangi animasi (confetti & permata terbang dimatikan). */
    var reduceMotion by mutableStateOf(prefs.getBoolean("reduceMotion", false))
        private set

    // ---------------------------------------------------------- v1.7: aksesibilitas & tempat
    /** Mode tema pilihan pengguna; SYSTEM mengikuti perangkat (bawaan). */
    var themeMode by mutableStateOf(
        runCatching {
            ThemeMode.valueOf(prefs.getString("themeMode", ThemeMode.SYSTEM.name)!!)
        }.getOrDefault(ThemeMode.SYSTEM)
    )
        private set

    fun updateThemeMode(mode: ThemeMode) {
        themeMode = mode
        prefs.edit().putString("themeMode", mode.name).apply()
    }

    /** Kontras tinggi: skema warna hitam-putih pekat (lihat Theme). */
    var highContrastEnabled by mutableStateOf(prefs.getBoolean("highContrast", false))
        private set

    /** Skala teks global (85–140%; 100 = bawaan). Diterapkan via LocalDensity di MainActivity. */
    var textScalePercent by mutableIntStateOf(prefs.getInt("textScale", 100).coerceIn(85, 140))
        private set

    /** Nama tempat tersimpan yang sedang dipakai (kosong bila GPS/kota manual). */
    var activePlaceName by mutableStateOf(prefs.getString("activePlace", "") ?: "")
        private set

    fun clearActivePlace() {
        activePlaceName = ""
        prefs.edit().remove("activePlace").apply()
    }

    fun setHighContrast(enabled: Boolean) {
        highContrastEnabled = enabled
        prefs.edit().putBoolean("highContrast", enabled).apply()
    }

    fun updateTextScalePercent(percent: Int) {
        val v = percent.coerceIn(85, 140)
        textScalePercent = v
        prefs.edit().putInt("textScale", v).apply()
    }

    /**
     * Pakai tempat tersimpan sebagai lokasi tetap (manual): koordinat & detail
     * wilayahnya menggantikan lokasi aktif, GPS otomatis dimatikan seperti
     * memilih kota manual.
     */
    fun applySavedPlace(place: SavedPlace) {
        val label = place.city.ifBlank { place.province }.ifBlank { place.name }
        cityName = label
        latitude = place.latitude; longitude = place.longitude
        timeZoneId = place.timeZoneId
        isGps = false; autoLocation = false
        activePlaceName = place.name
        val details = place.details(resolvedAt = System.currentTimeMillis())
        applyDetailsToState(details)
        prefs.edit()
            .putString("city", label)
            .putFloat("lat", place.latitude.toFloat())
            .putFloat("lng", place.longitude.toFloat())
            .putString("tz", place.timeZoneId)
            .putBoolean("gps", false)
            .putBoolean("autoLocation", false)
            .putString("activePlace", place.name)
            .putDetails(details)
            .apply()
    }

    // ---------------------------------------------------------- v1.6: lintang tinggi & Ramadhan
    var highLatitudeRule by mutableStateOf(
        runCatching {
            HighLatitudeRule.valueOf(prefs.getString("highLatRule", HighLatitudeRule.ANGLE_BASED.name)!!)
        }.getOrDefault(HighLatitudeRule.ANGLE_BASED)
    )
        private set

    var imsakRamadanReminderEnabled by mutableStateOf(prefs.getBoolean("ramadanImsakReminder", true))
        private set
    var iftarRamadanReminderEnabled by mutableStateOf(prefs.getBoolean("ramadanIftarReminder", false))
        private set
    var laylatulQadrReminderEnabled by mutableStateOf(prefs.getBoolean("laylatulQadrReminder", true))
        private set
    var fastingDayReminderEnabled by mutableStateOf(prefs.getBoolean("fastingDayReminder", false))
        private set

    /** Jangkar puasa Daud (awal tengah malam hari puasa pertama); 0 = tidak aktif. */
    var daudAnchorAt by mutableLongStateOf(prefs.getLong("daudAnchorAt", 0L))
        private set

    /** Target tadarus saat Ramadhan (halaman per hari, 1–40). */
    var tadarusGoalPages by mutableIntStateOf(prefs.getInt("tadarusGoal", 10).coerceIn(1, 40))
        private set

    fun updateHighLatitudeRule(rule: HighLatitudeRule) {
        highLatitudeRule = rule
        prefs.edit().putString("highLatRule", rule.name).apply()
    }

    fun setImsakRamadanReminder(enabled: Boolean) {
        imsakRamadanReminderEnabled = enabled
        prefs.edit().putBoolean("ramadanImsakReminder", enabled).apply()
    }

    fun setIftarRamadanReminder(enabled: Boolean) {
        iftarRamadanReminderEnabled = enabled
        prefs.edit().putBoolean("ramadanIftarReminder", enabled).apply()
    }

    fun setLaylatulQadrReminder(enabled: Boolean) {
        laylatulQadrReminderEnabled = enabled
        prefs.edit().putBoolean("laylatulQadrReminder", enabled).apply()
    }

    fun setFastingDayReminder(enabled: Boolean) {
        fastingDayReminderEnabled = enabled
        prefs.edit().putBoolean("fastingDayReminder", enabled).apply()
    }

    fun updateDaudAnchorAt(millis: Long) {
        daudAnchorAt = millis
        prefs.edit().apply {
            if (millis <= 0L) remove("daudAnchorAt") else putLong("daudAnchorAt", millis)
        }.apply()
    }

    fun updateTadarusGoalPages(pages: Int) {
        val v = pages.coerceIn(1, 40)
        tadarusGoalPages = v
        prefs.edit().putInt("tadarusGoal", v).apply()
    }

    // ---------------------------------------------------------- v1.6: onboarding
    /**
     * Pemasangan lama (sudah punya kota tersimpan) langsung dianggap selesai;
     * pemasangan baru melewati onboarding singkat di awal.
     */
    var onboardingDone by mutableStateOf(
        prefs.getBoolean("onboardingDone", prefs.contains("city"))
    )
        private set

    fun completeOnboarding() {
        onboardingDone = true
        prefs.edit().putBoolean("onboardingDone", true).apply()
    }

    // ---------------------------------------------------------- v1.5: kesehatan pengingat
    /** Waktu alarm terakhir yang benar-benar berbunyi (untuk diagnosis di Pengaturan). */
    var lastAlarmAt by mutableLongStateOf(prefs.getLong("lastAlarmAt", 0L))
        private set
    var lastAlarmLabel by mutableStateOf(prefs.getString("lastAlarmLabel", "") ?: "")
        private set

    fun recordAlarmFired(label: String, at: Long = System.currentTimeMillis()) {
        lastAlarmAt = at
        lastAlarmLabel = label
        prefs.edit().putLong("lastAlarmAt", at).putString("lastAlarmLabel", label).apply()
    }

    fun updateAdzanMode(mode: AdzanMode) {
        adzanMode = mode
        prefs.edit().putString("adzanMode", mode.name).apply()
    }

    fun updateAdzanAudioUri(uri: String?) {
        adzanAudioUri = uri
        prefs.edit().apply {
            if (uri == null) remove("adzanAudioUri") else putString("adzanAudioUri", uri)
        }.apply()
    }

    fun setPrayerOffset(kind: PrayerKind, minutes: Int) {
        val v = minutes.coerceIn(-15, 15)
        offsetState[kind] = v
        prefs.edit().putInt("offset_${kind.name}", v).apply()
    }

    fun setIqamahMinutes(kind: PrayerKind, minutes: Int) {
        val v = minutes.coerceIn(0, 60)
        iqamahState[kind] = v
        prefs.edit().putInt("iqamah_${kind.name}", v).apply()
    }

    fun updateHijriCorrectionDays(days: Int) {
        val v = days.coerceIn(-2, 2)
        hijriCorrectionDays = v
        prefs.edit().putInt("hijriCorrection", v).apply()
    }

    fun updateFocusMode(enabled: Boolean) {
        focusMode = enabled
        prefs.edit().putBoolean("focusMode", enabled).apply()
    }

    fun updateReduceMotion(enabled: Boolean) {
        reduceMotion = enabled
        prefs.edit().putBoolean("reduceMotion", enabled).apply()
    }

    /**
     * Samakan zona waktu tersimpan dengan zona perangkat (dipakai receiver
     * TIMEZONE_CHANGED saat lokasi GPS/otomatis). Mengembalikan true bila berubah.
     */
    fun updateTimeZoneFromDevice(): Boolean {
        val deviceTz = TimeZone.getDefault().id
        if (deviceTz == timeZoneId) return false
        timeZoneId = deviceTz
        prefs.edit().putString("tz", deviceTz).apply()
        return true
    }

    private fun mutableStateMapOfPrayerInts(
        prefix: String,
        defaultFor: (PrayerKind) -> Int,
    ): MutableMap<PrayerKind, Int> {
        val map = mutableMapOf<PrayerKind, Int>()
        for (k in PrayerKind.entries) {
            map[k] = if (prefs.contains(prefix + k.name)) prefs.getInt(prefix + k.name, defaultFor(k))
            else defaultFor(k)
        }
        return androidx.compose.runtime.mutableStateMapOf<PrayerKind, Int>().also { it.putAll(map) }
    }
    // Toggle per shalat wajib (key = PrayerKind.name)
    private val wajibState = mutableStateMapOfKinds(PrayerKind.entries.filter { it != PrayerKind.SUNRISE && it != PrayerKind.IMSAK })
    private val sunnahState = mutableStateMapOfSunnah()

    fun isWajibEnabled(kind: PrayerKind): Boolean = wajibState[kind] ?: true
    fun isSunnahEnabled(id: String): Boolean = sunnahState[id] ?: defaultSunnah(id)

    private fun mutableStateMapOfKinds(kinds: List<PrayerKind>): MutableMap<PrayerKind, Boolean> {
        val map = mutableMapOf<PrayerKind, Boolean>()
        for (k in kinds) map[k] = prefs.getBoolean("wajib_${k.name}", true)
        return androidx.compose.runtime.mutableStateMapOf<PrayerKind, Boolean>().also { it.putAll(map) }
    }

    private fun mutableStateMapOfSunnah(): MutableMap<String, Boolean> {
        val map = mutableMapOf<String, Boolean>()
        for (info in SunnahInfo.allScheduled) {
            map[info.id] = prefs.getBoolean("sunnah_${info.id}", defaultSunnah(info.id))
        }
        return androidx.compose.runtime.mutableStateMapOf<String, Boolean>().also { it.putAll(map) }
    }

    fun setCity(city: City) {
        cityName = city.name; latitude = city.latitude; longitude = city.longitude
        timeZoneId = city.timeZoneId; isGps = false; autoLocation = false
        activePlaceName = ""
        prefs.edit().remove("activePlace").apply()
        val details = LocationDetails.forCity(city)
        applyDetailsToState(details)
        prefs.edit()
            .putString("city", city.name)
            .putFloat("lat", city.latitude.toFloat())
            .putFloat("lng", city.longitude.toFloat())
            .putString("tz", city.timeZoneId)
            .putBoolean("gps", false)
            .putBoolean("autoLocation", false)
            .putDetails(details)
            .apply()
    }

    /**
     * Menyimpan koordinat GPS. Bila [details] tersedia (hasil reverse geocoding),
     * nama kota, provinsi, dan negara langsung diisi; bila tidak, label netral
     * dipakai sampai pembacaan wilayah berhasil.
     */
    fun setGpsLocation(
        lat: Double,
        lng: Double,
        tz: TimeZone,
        details: LocationDetails? = null,
    ) {
        latitude = lat; longitude = lng; timeZoneId = tz.id; isGps = true; autoLocation = true
        activePlaceName = ""
        prefs.edit().remove("activePlace").apply()
        val resolved = details?.takeIf { it.hasArea }
        if (resolved != null) {
            cityName = resolved.city.ifBlank { resolved.province }
                .ifBlank { resolved.countryName }
                .ifBlank { "Lokasi saya (GPS)" }
            applyDetailsToState(resolved)
        } else {
            cityName = "Lokasi saya (GPS)"
            clearDetailsState()
        }
        prefs.edit()
            .putString("city", cityName)
            .putFloat("lat", lat.toFloat()).putFloat("lng", lng.toFloat())
            .putString("tz", tz.id).putBoolean("gps", true)
            .putBoolean("autoLocation", true)
            .apply {
                if (resolved != null) putDetails(resolved) else removeDetails()
            }
            .apply()
    }

    /** Dipakai saat wilayah berhasil dibaca tanpa perlu mengubah koordinat. */
    fun setLocationDetails(details: LocationDetails) {
        if (!details.hasArea) return
        applyDetailsToState(details)
        if (isGps && details.city.isNotBlank()) cityName = details.city
        prefs.edit()
            .putString("city", cityName)
            .putDetails(details)
            .apply()
    }

    fun updateAutoLocation(enabled: Boolean) {
        autoLocation = enabled
        prefs.edit().putBoolean("autoLocation", enabled).apply()
    }

    fun updateMosqueCheckEnabled(enabled: Boolean) {
        mosqueCheckEnabled = enabled
        prefs.edit().putBoolean("mosqueCheck", enabled).apply()
    }

    // ----------------------------------------------------- perilaku (v1.5.0)

    fun nightIntention(): NightIntention = NightIntention(nightPlace, nightDepart, nightCompanion)

    /** Rencana yang berlaku untuk Subuh pada [dayKey]; null bila kosong/lewat. */
    fun intentionFor(dayKey: String): NightIntention? =
        nightIntention().takeIf { !it.isEmpty && nightForKey == dayKey }

    fun setNightIntention(place: String, depart: String, companion: String, forDayKey: String) {
        nightPlace = place.trim()
        nightDepart = depart.trim()
        nightCompanion = companion.trim()
        nightForKey = forDayKey
        prefs.edit()
            .putString("niat_place", nightPlace)
            .putString("niat_depart", nightDepart)
            .putString("niat_companion", nightCompanion)
            .putString("niat_for_key", nightForKey)
            .apply()
    }

    fun clearNightIntention() {
        nightPlace = ""; nightDepart = ""; nightCompanion = ""; nightForKey = ""
        prefs.edit()
            .remove("niat_place").remove("niat_depart")
            .remove("niat_companion").remove("niat_for_key")
            .apply()
    }

    fun isNiatChecked(dayKey: String): Boolean = niatCheckedForKey == dayKey

    fun setNiatChecked(dayKey: String) {
        niatCheckedForKey = dayKey
        prefs.edit().putString("niat_checked_key", dayKey).apply()
    }

    fun effectiveWeeklyFocus(weekKey: String): String =
        if (weeklyFocusWeek == weekKey) weeklyFocusId else ""

    fun setWeeklyFocus(id: String, weekKey: String) {
        weeklyFocusId = id
        weeklyFocusWeek = weekKey
        prefs.edit().putString("focus_id", id).putString("focus_week", weekKey).apply()
    }

    fun isMuhasabahFilled(dayKey: String): Boolean =
        muhasabahDate == dayKey && muhasabahEasy.isNotBlank()

    fun setMuhasabah(dayKey: String, easy: String, hindrance: String) {
        muhasabahDate = dayKey
        muhasabahEasy = easy
        muhasabahHindrance = hindrance
        prefs.edit()
            .putString("muhasabah_date", dayKey)
            .putString("muhasabah_easy", easy)
            .putString("muhasabah_hindrance", hindrance)
            .apply()
    }

    fun setComebackDismissed(dayKey: String) {
        comebackDismissedKey = dayKey
        prefs.edit().putString("comeback_dismissed", dayKey).apply()
    }

    /** Simpan daftar lingkaran (maksimal 8 nama, dibersihkan & tanpa duplikat). */
    fun updateCircleMembers(names: List<String>) {
        val cleaned = names.map { CircleRules.sanitize(it) }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .take(8)
        circleMembers = cleaned
        prefs.edit().putString("circle_members", cleaned.joinToString("|")).apply()
    }

    fun addCircleMember(name: String) = updateCircleMembers(circleMembers + name)

    fun removeCircleMember(name: String) =
        updateCircleMembers(circleMembers.filter { !it.equals(name, ignoreCase = true) })

    fun locationDetails(): LocationDetails = LocationDetails(
        countryCode = countryCode,
        countryName = countryName,
        province = province,
        city = cityDetail,
        district = district,
        resolvedAt = locationResolvedAt,
    )

    /** Baris ringkas untuk header: "Kota Bandung, Jawa Barat, Indonesia". */
    fun areaLine(includeDistrict: Boolean = false): String {
        val line = locationDetails().areaLine(includeDistrict)
        return line.ifBlank { cityName }
    }

    fun countryLabel(): String = locationDetails().countryLabel().ifBlank { countryName }

    private fun applyDetailsToState(details: LocationDetails) {
        countryCode = details.countryCode
        countryName = details.countryName
        province = details.province
        cityDetail = details.city
        district = details.district
        locationResolvedAt = details.resolvedAt
    }

    private fun clearDetailsState() {
        countryCode = ""
        countryName = ""
        province = ""
        cityDetail = ""
        district = ""
        locationResolvedAt = 0L
    }

    private fun SharedPreferences.Editor.putDetails(details: LocationDetails): SharedPreferences.Editor = apply {
        putString("loc_country_code", details.countryCode)
        putString("loc_country_name", details.countryName)
        putString("loc_province", details.province)
        putString("loc_city", details.city)
        putString("loc_district", details.district)
        putLong("loc_resolved_at", details.resolvedAt)
    }

    private fun SharedPreferences.Editor.removeDetails(): SharedPreferences.Editor = apply {
        remove("loc_country_code")
        remove("loc_country_name")
        remove("loc_province")
        remove("loc_city")
        remove("loc_district")
        remove("loc_resolved_at")
    }

    fun markLocationAttempt(at: Long) {
        lastLocationAttemptAt = at
        prefs.edit().putLong("lastLocationAttempt", at).apply()
    }

    fun updateMethod(m: CalculationMethod) {
        method = m
        // Ikhtiyat 2 menit adalah kelaziman jadwal Kemenag; metode lain bawaan 0.
        ikhtiyatMinutes = if (m == CalculationMethod.KEMENAG) 2 else 0
        prefs.edit().putString("method", m.name).putInt("ikhtiyat", ikhtiyatMinutes).apply()
    }

    fun updateMadhab(m: Madhab) {
        madhab = m
        prefs.edit().putString("madhab", m.name).apply()
    }

    fun setIkhtiyat(minutes: Int) {
        ikhtiyatMinutes = minutes
        prefs.edit().putInt("ikhtiyat", minutes).apply()
    }

    fun setPreReminder(minutes: Int) {
        preReminderMinutes = minutes
        prefs.edit().putInt("preReminder", minutes).apply()
    }

    fun updateTahajjudOffset(minutes: Int) {
        tahajjudOffsetMinutes = minutes
        prefs.edit().putInt("tahajjudOffset", minutes).apply()
    }

    fun setSound(enabled: Boolean) {
        soundEnabled = enabled
        prefs.edit().putBoolean("sound", enabled).apply()
    }

    fun setVibrate(enabled: Boolean) {
        vibrateEnabled = enabled
        prefs.edit().putBoolean("vibrate", enabled).apply()
    }

    fun updateAdhanEnabled(enabled: Boolean) {
        adhanEnabled = enabled
        prefs.edit().putBoolean("adhan", enabled).apply()
    }

    /** Menyimpan (atau menghapus, bila [uri] null) berkas adzan kustom pilihan pengguna. */
    fun setCustomAdhan(uri: String?, name: String?) {
        adhanCustomUri = uri
        adhanCustomName = name
        prefs.edit().apply {
            if (uri.isNullOrBlank()) {
                remove("adhan_custom_uri"); remove("adhan_custom_name")
            } else {
                putString("adhan_custom_uri", uri)
                putString("adhan_custom_name", name)
            }
        }.apply()
    }

    fun updateKhusyukEnabled(enabled: Boolean) {
        khusyukEnabled = enabled
        prefs.edit().putBoolean("khusyuk", enabled).apply()
    }

    fun setKhusyukWindow(beforeMinutes: Int, afterMinutes: Int) {
        khusyukMinutesBefore = beforeMinutes.coerceIn(0, 30)
        khusyukMinutesAfter = afterMinutes.coerceIn(0, 30)
        prefs.edit()
            .putInt("khusyuk_before", khusyukMinutesBefore)
            .putInt("khusyuk_after", khusyukMinutesAfter)
            .apply()
    }

    fun setWajibEnabled(kind: PrayerKind, enabled: Boolean) {
        wajibState[kind] = enabled
        prefs.edit().putBoolean("wajib_${kind.name}", enabled).apply()
    }

    fun setSunnahEnabled(id: String, enabled: Boolean) {
        sunnahState[id] = enabled
        prefs.edit().putBoolean("sunnah_$id", enabled).apply()
    }

    val timeZone: TimeZone get() = TimeZone.getTimeZone(timeZoneId)

    companion object {
        fun defaultSunnah(id: String): Boolean = when (id) {
            // Rawatib mu'akkad + Dhuha + Witir: aktif secara bawaan.
            "qabliyah_subuh", "qabliyah_dhuhr", "badiyah_dhuhr", "badiyah_jumat",
            "badiyah_maghrib", "badiyah_isya", "dhuha", "witir" -> true
            // Ghairu mu'akkad & yang membutuhkan kesiapan khusus: bawaan mati.
            "qabliyah_ashar", "qabliyah_maghrib", "tahajjud", "tarawih" -> false
            else -> false
        }
    }
}

fun SettingsStore.prayerTimesFor(dateMillis: Long): PrayerTimes {
    val base = PrayerCalculator.compute(
        dateMillis, latitude, longitude, timeZone, method, madhab, ikhtiyatMinutes,
        hijriCorrectionDays, highLatitudeRule,
    )
    return PrayerCalculator.applyOffsets(base, prayerOffsets())
}
