# Keep default rules; no reflection-heavy libraries are used.
# security-crypto (EncryptedSharedPreferences) mereferensikan anotasi Tink/
# error-prone yang tidak ikut sebagai kelas runtime; tanpa aturan
# ini R8 gagal dengan "Missing classes" (lihat missing_rules.txt).
-dontwarn com.google.errorprone.annotations.CanIgnoreReturnValue
-dontwarn com.google.errorprone.annotations.CheckReturnValue
-dontwarn com.google.errorprone.annotations.Immutable
-dontwarn com.google.errorprone.annotations.RestrictedApi
-dontwarn javax.annotation.Nullable
-dontwarn javax.annotation.concurrent.GuardedBy
