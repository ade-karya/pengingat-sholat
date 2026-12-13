package id.attauhid.sholatku.security

import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.ComponentActivity

/**
 * Kunci aplikasi dengan BiometricPrompt platform (tanpa dependensi baru).
 * API 30+: biometrik lemah ATAU kredensial perangkat. API 28–29: biometrik
 * saja dengan tombol negatif. Di bawah Android 9 fitur tidak tersedia.
 */
object AppLock {

    enum class Availability { SUCCESS, NO_HARDWARE, HW_UNAVAILABLE, NONE_ENROLLED, UNSUPPORTED }

    fun availability(context: Context): Availability {
        // BiometricManager baru ada di API 29; di bawahnya fitur tidak tersedia.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return Availability.UNSUPPORTED
        val bm = context.getSystemService(BiometricManager::class.java) ?: return Availability.NO_HARDWARE
        return try {
            val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                bm.canAuthenticate(
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            } else {
                @Suppress("DEPRECATION")
                bm.canAuthenticate()
            }
            when (result) {
                BiometricManager.BIOMETRIC_SUCCESS -> Availability.SUCCESS
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> Availability.NO_HARDWARE
                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> Availability.HW_UNAVAILABLE
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
                BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED,
                -> Availability.NONE_ENROLLED
                else -> Availability.NONE_ENROLLED
            }
        } catch (_: Exception) {
            Availability.NONE_ENROLLED
        }
    }

    fun prompt(
        activity: ComponentActivity,
        onSuccess: () -> Unit,
        onCancel: () -> Unit,
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            onCancel()
            return
        }
        val executor = activity.mainExecutor
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                activity.runOnUiThread(onSuccess)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                activity.runOnUiThread(onCancel)
            }
        }
        val builder = BiometricPrompt.Builder(activity)
            .setTitle("Pengingat Sholat terkunci")
            .setDescription("Autentikasi untuk membuka aplikasi.")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
        } else {
            @Suppress("DEPRECATION")
            builder.setNegativeButton("Batal", executor) { _, _ -> onCancel() }
        }
        try {
            builder.build().authenticate(CancellationSignal(), executor, callback)
        } catch (_: Exception) {
            activity.runOnUiThread(onCancel)
        }
    }
}
