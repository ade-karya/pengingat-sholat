import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.paparazzi)
    alias(libs.plugins.google.services)
}

// Penandatanganan rilis memakai keystore privat dari keystore.properties
// (tidak di-commit; lihat .gitignore). Tanpa file itu, build lokal memakai
// kunci debug — APK distribusi resmi tidak boleh dibangun dari konfigurasi itu
// karena sertifikat debug adalah sinyal yang ditandai Play Protect.
val keystoreProperties = Properties().apply {
    val propsFile = rootProject.file("keystore.properties")
    if (propsFile.exists()) propsFile.inputStream().use { load(it) }
}
val releaseStoreFile = keystoreProperties.getProperty("storeFile")
    ?.let { rootProject.file(it) }
    ?.takeIf { it.exists() }

// API key Google Maps Platform (Places API New) untuk pencarian masjid.
// Tidak pernah di-commit: isi lewat local.properties (googleMapsApiKey=...),
// env GOOGLE_MAPS_API_KEY, atau -PgoogleMapsApiKey=... saat build.
// Kosong = fitur deteksi masjid melaporkan layanan belum dikonfigurasi.
val localProperties = Properties().apply {
    val propsFile = rootProject.file("local.properties")
    if (propsFile.exists()) propsFile.inputStream().use { load(it) }
}
val googleMapsApiKey = listOfNotNull(
    providers.gradleProperty("googleMapsApiKey").orNull,
    System.getenv("GOOGLE_MAPS_API_KEY"),
    localProperties.getProperty("googleMapsApiKey"),
).map { it.trim() }.firstOrNull { it.isNotEmpty() }.orEmpty()

fun String.asBuildConfigString(): String =
    replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

android {
    namespace = "id.attauhid.sholatku"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.attauhid.sholatku"
        minSdk = 26
        targetSdk = 35
        versionCode = 25
        versionName = "1.4.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }

        buildConfigField(
            "String",
            "GOOGLE_MAPS_API_KEY",
            "\"${googleMapsApiKey.asBuildConfigString()}\"",
        )
    }

    signingConfigs {
        create("release") {
            if (releaseStoreFile != null) {
                storeFile = releaseStoreFile
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = if (releaseStoreFile != null) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

// Dependensi Firestore membawa constraint ke stub kosong listenablefuture
// 9999.0 (tanpa kelas) yang menimpa ListenableFuture di classpath. Eksklusi
// modul stub itu agar kelasnya disediakan jar guava penuh yang sudah ikut
// lewat dependensi Firebase/ML Kit.
configurations.configureEach {
    exclude(group = "com.google.guava", module = "listenablefuture")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.m3.adaptive.navigation.suite)
    implementation(libs.androidx.compose.material.icons.extended)
    // Fase 3: QR kode masjid (tampil via ZXing, pindai via CameraX + ML Kit bundled).
    implementation(libs.zxing.core)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mlkit.barcode.scanning)
    // Fase 4 gratis: tanda terima langsung ke Firestore (tanpa Cloud Functions/Auth).
    // Tanpa firebase-bom: BOM mem-pin listenablefuture ke stub kosong 9999
    // yang merusak CameraX (ListenableFuture). Versi Firestore eksplisit aman.
    implementation(libs.firebase.firestore)
    implementation(libs.androidx.concurrent.futures)
    // Menyediakan ListenableFuture pada compile classpath (modul listenablefuture
    // dieksklusi di atas; jar guava penuh yang memuatnya).
    implementation(libs.guava)
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    testImplementation(libs.paparazzi)
    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.android)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
