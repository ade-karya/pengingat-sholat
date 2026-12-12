package id.attauhid.sholatku.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.annotation.RequiresApi
import id.attauhid.sholatku.data.LocationDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Mengubah koordinat menjadi negara, provinsi, kota/kabupaten, dan kecamatan.
 *
 * Pembacaan dilakukan di latar belakang dan dibatasi 8 detik. Bila perangkat
 * sedang offline atau layanan geocoder tidak tersedia, aplikasi tetap memakai
 * koordinat dan menampilkan label netral — waktu shalat tidak terpengaruh.
 */
object ReverseGeocoder {
    private const val TIMEOUT_MS = 8_000L

    suspend fun resolve(context: Context, latitude: Double, longitude: Double): LocationDetails? {
        if (!Geocoder.isPresent()) return null
        return withContext(Dispatchers.IO) {
            val geocoder = runCatching { Geocoder(context, Locale.getDefault()) }.getOrNull() ?: return@withContext null
            val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                resolveModern(geocoder, latitude, longitude)
            } else {
                resolveLegacy(geocoder, latitude, longitude)
            }
            address?.toLocationDetails()
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private suspend fun resolveModern(
        geocoder: Geocoder,
        latitude: Double,
        longitude: Double,
    ): Address? = withTimeoutOrNull(TIMEOUT_MS) {
        suspendCancellableCoroutine { continuation ->
            val listener = object : Geocoder.GeocodeListener {
                override fun onGeocode(addresses: MutableList<Address>) {
                    if (continuation.isActive) continuation.resume(addresses.firstOrNull())
                }

                override fun onError(errorMessage: String?) {
                    if (continuation.isActive) continuation.resume(null)
                }
            }
            runCatching {
                geocoder.getFromLocation(latitude, longitude, 1, listener)
            }.onFailure {
                if (continuation.isActive) continuation.resume(null)
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun resolveLegacy(
        geocoder: Geocoder,
        latitude: Double,
        longitude: Double,
    ): Address? = withTimeoutOrNull(TIMEOUT_MS) {
        runCatching {
            geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
        }.getOrNull()
    }

    private fun Address.toLocationDetails(): LocationDetails {
        val resolvedCountryCode = countryCode.orEmpty().uppercase(Locale.US)
        val resolvedCountryName = countryName.orEmpty().trim()
        val resolvedProvince = firstNonBlank(adminArea, subAdminArea)
        val resolvedCity = firstNonBlank(locality, subAdminArea, adminArea)
        val resolvedDistrict = subLocality
            ?.takeIf { it.isNotBlank() && !it.equals(resolvedCity, ignoreCase = true) }
            .orEmpty()
        return LocationDetails(
            countryCode = resolvedCountryCode,
            countryName = resolvedCountryName,
            province = resolvedProvince.orEmpty(),
            city = resolvedCity.orEmpty(),
            district = resolvedDistrict,
            fullAddress = getAddressLine(0).orEmpty(),
            resolvedAt = System.currentTimeMillis(),
        )
    }

    private fun firstNonBlank(vararg values: String?): String? =
        values.firstOrNull { !it.isNullOrBlank() }?.trim()
}
