package id.attauhid.sholatku.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import id.attauhid.sholatku.data.LocationDetails
import id.attauhid.sholatku.data.SettingsStore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.TimeZone
import kotlin.coroutines.resume

/**
 * Penyegar lokasi otomatis saat aplikasi dibuka.
 *
 * Aturan performa (agar GPS tidak menyala terus dan baterai tetap hemat):
 * - hanya berjalan bila mode lokasi otomatis aktif dan izin sudah diberikan;
 * - memakai last-known location bila usianya < 10 menit (tanpa menyalakan GPS);
 * - permintaan fix baru dibatasi satu kali per 3 menit;
 * - batas tunggu fix 6 detik, lalu kembali memakai last-known (< 24 jam);
 * - jadwal alarm hanya disusun ulang jika koordinat berubah > 1 km atau zona waktu berubah;
 * - pembacaan nama negara/provinsi/kota dibatasi 8 detik dan di-cache 30 hari.
 */
object LocationAutoRefresh {
    private const val MIN_ATTEMPT_INTERVAL_MS = 3 * 60_000L
    private const val LAST_KNOWN_FRESH_MS = 10 * 60_000L
    private const val LAST_KNOWN_USABLE_MS = 24 * 60 * 60_000L
    private const val FIX_TIMEOUT_MS = 6_000L
    private const val MIN_DISTANCE_METERS = 1_000f
    private const val DETAILS_MAX_AGE_MS = 30L * 24 * 60 * 60_000L

    /**
     * Dipanggil saat aplikasi kembali terbuka. Mengembalikan true bila
     * koordinat/zona waktu berubah sehingga alarm perlu disusun ulang.
     */
    suspend fun refreshIfNeeded(context: Context, store: SettingsStore): Boolean {
        if (!store.autoLocation) return false
        if (!hasLocationPermission(context)) return false
        val now = System.currentTimeMillis()
        if (now - store.lastLocationAttemptAt < MIN_ATTEMPT_INTERVAL_MS) return false

        val manager = context.getSystemService(LocationManager::class.java) ?: return false
        store.markLocationAttempt(now)
        val lastKnown = bestLastKnown(manager)?.takeIf { now - it.time <= LAST_KNOWN_USABLE_MS }
        val chosen = if (lastKnown != null && now - lastKnown.time <= LAST_KNOWN_FRESH_MS) {
            lastKnown
        } else {
            getSingleFix(manager) ?: lastKnown
        } ?: return false
        return apply(context, store, chosen, now)
    }

    /**
     * Dipakai saat pengguna menekan tombol lokasi. Selalu meminta fix baru
     * (maks. 6 detik) dan mengembalikan pesan yang siap ditampilkan.
     */
    suspend fun refreshNow(context: Context, store: SettingsStore): String {
        if (!hasLocationPermission(context)) {
            return "Izin lokasi belum diberikan. Pilih kota secara manual atau izinkan akses lokasi."
        }
        val manager = context.getSystemService(LocationManager::class.java)
            ?: return "Layanan lokasi tidak tersedia di perangkat ini."
        val now = System.currentTimeMillis()
        store.markLocationAttempt(now)
        val lastKnown = bestLastKnown(manager)?.takeIf { now - it.time <= LAST_KNOWN_USABLE_MS }
        val location = getSingleFix(manager) ?: lastKnown
            ?: return "GPS aktif, tetapi lokasi belum tersedia. Pastikan GPS menyala lalu coba lagi."
        apply(context, store, location, now, force = true)
        return if (store.locationDetails().hasArea) {
            "Lokasi diperbarui: ${store.areaLine(includeDistrict = true)}."
        } else {
            "Koordinat diperbarui. Nama negara/provinsi belum terbaca — sambungkan internet agar detail wilayah muncul."
        }
    }

    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Izin membaca lokasi saat aplikasi di latar belakang (dipakai hanya untuk
     * deteksi masjid pada waktu shalat wajib). Di Android < 10 izin foreground
     * sudah mencakup latar belakang; mulai Android 10+ perlu izin terpisah.
     */
    fun hasBackgroundLocationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return hasLocationPermission(context)
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private suspend fun apply(
        context: Context,
        store: SettingsStore,
        location: Location,
        now: Long,
        force: Boolean = false,
    ): Boolean {
        val timeZone = TimeZone.getDefault()
        val distance = FloatArray(1)
        Location.distanceBetween(
            store.latitude,
            store.longitude,
            location.latitude,
            location.longitude,
            distance,
        )
        val moved = store.timeZoneId != timeZone.id || distance[0] >= MIN_DISTANCE_METERS
        val updateCoordinates = force || moved
        val currentDetails = store.locationDetails()
        val detailsStale = !currentDetails.hasArea ||
            now - currentDetails.resolvedAt > DETAILS_MAX_AGE_MS
        val needsDetails = detailsStale || moved

        if (!updateCoordinates && !needsDetails) return false

        val details: LocationDetails? = if (needsDetails) {
            ReverseGeocoder.resolve(context, location.latitude, location.longitude)
        } else {
            currentDetails
        }

        if (updateCoordinates) {
            store.setGpsLocation(location.latitude, location.longitude, timeZone, details)
        } else if (details != null) {
            store.setLocationDetails(details)
        }
        return updateCoordinates
    }

    @SuppressLint("MissingPermission")
    internal fun bestLastKnown(manager: LocationManager): Location? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        var best: Location? = null
        for (provider in providers) {
            val location = runCatching { manager.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || location.time > best.time) best = location
        }
        return best
    }

    @SuppressLint("MissingPermission")
    internal suspend fun getSingleFix(manager: LocationManager, timeoutMs: Long = FIX_TIMEOUT_MS): Location? {
        val providers = buildList {
            if (runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
        }
        if (providers.isEmpty()) return null

        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { continuation ->
                var resumed = false
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (resumed) return
                        resumed = true
                        runCatching { manager.removeUpdates(this) }
                        if (continuation.isActive) continuation.resume(location)
                    }
                }
                providers.forEach { provider ->
                    runCatching {
                        manager.requestLocationUpdates(
                            provider,
                            0L,
                            0f,
                            listener,
                            Looper.getMainLooper(),
                        )
                    }
                }
                continuation.invokeOnCancellation {
                    runCatching { manager.removeUpdates(listener) }
                }
            }
        }
    }
}
