package id.attauhid.sholatku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.CalculationMethod
import id.attauhid.sholatku.data.SettingsStore

/**
 * Onboarding pemasangan baru (v1.6), 4 langkah singkat: selamat datang &
 * privasi, lokasi, metode hisab, izin notifikasi. Pemasangan lama yang
 * sudah punya kota tersimpan melewati layar ini (lihat SettingsStore).
 * Semua langkah dapat dilewati; sisanya bisa diubah kapan pun di Pengaturan.
 */
@Composable
fun OnboardingScreen(
    store: SettingsStore,
    onRequestGps: () -> Unit,
    onRequestNotifications: () -> Unit,
    onFinish: () -> Unit,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val lastStep = 3

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 22.dp, vertical = 18.dp),
    ) {
        // Indikator langkah
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            (0..lastStep).forEach { i ->
                Box(
                    Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (i == step) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (i == step) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                        ),
                )
                if (i < lastStep) Spacer(Modifier.size(4.dp))
            }
        }

        Spacer(Modifier.height(28.dp))

        Column(
            Modifier.fillMaxWidth().weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            when (step) {
                0 -> {
                    GameArt(R.drawable.game_mosque, Modifier.size(110.dp))
                    Spacer(Modifier.height(20.dp))
                    OnboardingTitle("Selamat datang")
                    OnboardingBody(
                        "Pengingat Sholat menghitung waktu shalat dari posisi matahari untuk lokasi Anda — " +
                            "lengkap dengan shalat sunnah, dalil bersumber, dan kompas kiblat.\n\n" +
                            "Tanpa akun, tanpa iklan, tanpa pelacak. Jadwal dihitung offline di perangkat; " +
                            "internet hanya dipakai untuk nama wilayah dari GPS dan deteksi masjid bila Anda mengaktifkannya.",
                    )
                }
                1 -> {
                    GameArt(R.drawable.game_quran, Modifier.size(110.dp))
                    Spacer(Modifier.height(20.dp))
                    OnboardingTitle("Lokasi Anda")
                    OnboardingBody(
                        "Waktu shalat bergantung pada posisi Anda. Izinkan lokasi agar aplikasi memakai GPS " +
                            "(disegarkan hemat baterai tiap dibuka), atau pilih kota manual kapan pun di Pengaturan.",
                    )
                    Spacer(Modifier.height(16.dp))
                    ChunkyButton(
                        text = "Gunakan lokasi saya (GPS)",
                        onClick = onRequestGps,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                2 -> {
                    GameArt(R.drawable.game_sun, Modifier.size(110.dp))
                    Spacer(Modifier.height(20.dp))
                    OnboardingTitle("Metode perhitungan")
                    OnboardingBody("Pilih sudut fajar/isya yang dipakai masjid di wilayah Anda. Bawaan Kemenag RI biasanya tepat untuk Indonesia.")
                    Spacer(Modifier.height(14.dp))
                    listOf(
                        CalculationMethod.KEMENAG,
                        CalculationMethod.MWL,
                        CalculationMethod.ISNA,
                        CalculationMethod.MAKKAH,
                    ).forEach { method ->
                        ChoiceRowOnboarding(
                            title = method.label,
                            subtitle = method.description,
                            selected = store.method == method,
                            onClick = { store.updateMethod(method) },
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
                else -> {
                    GameArt(R.drawable.game_clock, Modifier.size(110.dp))
                    Spacer(Modifier.height(20.dp))
                    OnboardingTitle("Pengingat tepat waktu")
                    OnboardingBody(
                        "Izinkan notifikasi agar pengingat masuk waktu berbunyi. Izin alarm tepat waktu dan " +
                            "pengaturan baterai diperiksa di kartu Kesehatan Pengingat pada Pengaturan — " +
                            "sebagian ponsel menunda alarm bila baterai dibatasi.",
                    )
                    Spacer(Modifier.height(16.dp))
                    ChunkyButton(
                        text = "Izinkan notifikasi",
                        onClick = onRequestNotifications,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = onFinish,
                enabled = step < lastStep,
            ) {
                Text("Lewati", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            if (step > 0) {
                TextButton(onClick = { step-- }) { Text("Kembali", fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1.4f)) {
                ChunkyButton(
                    text = if (step == lastStep) "Mulai" else "Lanjut",
                    onClick = { if (step == lastStep) onFinish() else step++ },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun OnboardingTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Black,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun OnboardingBody(text: String) {
    Spacer(Modifier.height(10.dp))
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    )
}

@Composable
private fun ChoiceRowOnboarding(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    SurfaceOnboarding(selected = selected, onClick = onClick) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (selected) {
                Text(
                    "✓",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun SurfaceOnboarding(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            2.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) { content() }
}
