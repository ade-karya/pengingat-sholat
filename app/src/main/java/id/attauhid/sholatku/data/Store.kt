package id.attauhid.sholatku.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.TimeZone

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
        timeZoneId = city.timeZoneId; isGps = false
        prefs.edit()
            .putString("city", city.name)
            .putFloat("lat", city.latitude.toFloat())
            .putFloat("lng", city.longitude.toFloat())
            .putString("tz", city.timeZoneId)
            .putBoolean("gps", false)
            .apply()
    }

    fun setGpsLocation(lat: Double, lng: Double, tz: TimeZone) {
        cityName = "Lokasi saya (GPS)"
        latitude = lat; longitude = lng; timeZoneId = tz.id; isGps = true
        prefs.edit()
            .putString("city", cityName)
            .putFloat("lat", lat.toFloat()).putFloat("lng", lng.toFloat())
            .putString("tz", tz.id).putBoolean("gps", true)
            .apply()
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

fun SettingsStore.prayerTimesFor(dateMillis: Long): PrayerTimes =
    PrayerCalculator.compute(dateMillis, latitude, longitude, timeZone, method, madhab, ikhtiyatMinutes)
