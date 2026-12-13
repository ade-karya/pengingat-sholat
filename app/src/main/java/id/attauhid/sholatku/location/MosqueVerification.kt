package id.attauhid.sholatku.location

import java.util.Locale

/**
 * Satu sampel posisi saat pemeriksaan masjid. Aturan murni (tanpa Android)
 * agar bisa diuji di JVM: sampel yang sah bukan mock GPS, akurasinya cukup
 * baik, dan berada dalam radius masjid. Verifikasi mensyaratkan
 * [MosqueVerification.REQUIRED_SAMPLES] sampel sah *berbeda waktu* pada
 * masjid yang sama — satu titik melayang atau satu fix palsu tidak cukup.
 */
data class LocationSample(
    /** Waktu fix dari penyedia lokasi (epoch ms); sampel sekejap tidak dihitung dua kali. */
    val fixTimeMs: Long,
    val mosqueName: String,
    val distanceMeters: Float,
    /** NaN bila penyedia tidak melaporkan akurasi → tidak dapat diverifikasi. */
    val accuracyMeters: Float,
    val isMock: Boolean,
)

object MosqueVerification {
    /** Sampel sah berbeda waktu pada masjid yang sama untuk verifikasi. */
    const val REQUIRED_SAMPLES = 2

    /** Akurasi maksimum (meter) yang masih diterima untuk verifikasi. */
    const val MAX_ACCURACY_METERS = 100f

    /** Samakan dengan radius “di masjid” MosqueFinder (const tersendiri untuk JVM). */
    const val RADIUS_METERS = 250f

    fun isUsable(sample: LocationSample): Boolean =
        !sample.isMock &&
            sample.mosqueName.isNotBlank() &&
            !sample.accuracyMeters.isNaN() &&
            sample.accuracyMeters > 0f &&
            sample.accuracyMeters <= MAX_ACCURACY_METERS &&
            sample.distanceMeters <= RADIUS_METERS

    fun normalizeMosqueName(name: String): String =
        name.trim().lowercase(Locale.US)

    /** Jumlah sampel sah untuk satu masjid, fix dengan waktu sama dihitung sekali. */
    fun countFor(samples: List<LocationSample>, mosqueName: String): Int {
        val target = normalizeMosqueName(mosqueName)
        return samples
            .filter { isUsable(it) && normalizeMosqueName(it.mosqueName) == target }
            .distinctBy { it.fixTimeMs }
            .size
    }

    /** Nama masjid yang sudah terverifikasi (≥ [REQUIRED_SAMPLES]), atau null. */
    fun verifiedMosque(samples: List<LocationSample>): String? {
        val usable = samples.filter { isUsable(it) }.distinctBy { it.fixTimeMs }
        val counts = usable.groupingBy { normalizeMosqueName(it.mosqueName) }.eachCount()
        val verifiedKey = counts.entries
            .firstOrNull { it.value >= REQUIRED_SAMPLES }?.key ?: return null
        return usable.firstOrNull { normalizeMosqueName(it.mosqueName) == verifiedKey }
            ?.mosqueName
    }
}
