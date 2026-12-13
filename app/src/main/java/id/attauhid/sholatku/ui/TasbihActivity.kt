package id.attauhid.sholatku.ui

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.TasbihRules
import id.attauhid.sholatku.data.TasbihState

private data class DzikirOption(val id: String, val latin: String, val arabic: String)

private val DZIKIR_OPTIONS = listOf(
    DzikirOption("subhanallah", "Subhanallah", "سُبْحَانَ ٱللَّٰهِ"),
    DzikirOption("alhamdulillah", "Alhamdulillah", "ٱلْحَمْدُ لِلَّٰهِ"),
    DzikirOption("allahuakbar", "Allahu Akbar", "ٱللَّٰهُ أَكْبَرُ"),
    DzikirOption("tahlil", "La ilaha illallah", "لَا إِلَٰهَ إِلَّا ٱللَّٰهُ"),
    DzikirOption("istighfar", "Astaghfirullah", "أَسْتَغْفِرُ ٱللَّٰهَ"),
    DzikirOption("shalawat", "Allahumma sholli 'ala Muhammad", "ٱللَّٰهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ"),
)

private val TASBIH_TARGETS = listOf(33, 99, 100, 500, 1000)

/**
 * Tasbih digital: ketuk lingkaran besar untuk menghitung dzikir, dengan
 * getar halus tiap ketukan dan getar panjang saat satu putaran selesai.
 * Hitungan, dzikir pilihan, target, dan jumlah putaran tersimpan di perangkat.
 */
class TasbihActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val store = SettingsStore(this)
        setContent {
            PengingatSholatTheme {
                TasbihScreen(store = store, onExit = { finish() })
            }
        }
    }
}

@Composable
private fun TasbihScreen(store: SettingsStore, onExit: () -> Unit) {
    val haptic = LocalHapticFeedback.current

    var dzikirKey by remember {
        mutableStateOf(store.tasbihDzikir()?.takeIf { key -> DZIKIR_OPTIONS.any { it.id == key } }
            ?: DZIKIR_OPTIONS[0].id)
    }
    var target by remember { mutableIntStateOf(store.tasbihTarget().coerceAtLeast(1)) }
    var tasbih by remember {
        mutableStateOf(TasbihState(count = store.tasbihCount(), rounds = store.tasbihRounds()))
    }
    var justCompleted by remember { mutableStateOf(false) }

    LaunchedEffect(tasbih, dzikirKey, target) {
        store.saveTasbih(tasbih.count, tasbih.rounds, dzikirKey, target)
    }

    val dzikir = DZIKIR_OPTIONS.firstOrNull { it.id == dzikirKey } ?: DZIKIR_OPTIONS[0]
    val accent = MaterialTheme.colorScheme.primary
    val ringTrack = MaterialTheme.colorScheme.surfaceVariant
    val fraction = if (target > 0) (tasbih.count.toFloat() / target).coerceIn(0f, 1f) else 0f

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "TASBIH DIGITAL",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DZIKIR_OPTIONS, key = { it.id }) { option ->
                    FilterChip(
                        selected = option.id == dzikirKey,
                        onClick = {
                            dzikirKey = option.id
                            justCompleted = false
                        },
                        label = { Text(option.latin, fontWeight = FontWeight.Bold) },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Box(
                Modifier
                    .size(280.dp)
                    .clip(CircleShape)
                    .semantics { contentDescription = "Ketuk untuk menghitung dzikir" }
                    .clickable {
                        val (next, completed) = TasbihRules.tap(tasbih, target)
                        tasbih = next
                        justCompleted = completed
                        haptic.performHapticFeedback(
                            if (completed) HapticFeedbackType.LongPress
                            else HapticFeedbackType.TextHandleMove
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    val topLeft = Offset(stroke / 2, stroke / 2)
                    drawArc(
                        color = ringTrack,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    if (fraction > 0f) {
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = 360f * fraction,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(228.dp),
                ) {
                    Column(
                        Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            dzikir.arabic,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            dzikir.latin,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tasbih.count.toString(),
                            fontSize = 64.sp,
                            lineHeight = 64.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            "dari $target • putaran ${tasbih.rounds}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                if (justCompleted) {
                    "Alhamdulillah — satu putaran $target selesai. Ketuk lagi untuk putaran berikutnya."
                } else {
                    "Ketuk lingkaran untuk menghitung."
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (justCompleted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
            Text(
                "Target per putaran",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TASBIH_TARGETS.forEach { value ->
                    FilterChip(
                        selected = target == value,
                        onClick = {
                            target = value
                            justCompleted = false
                        },
                        label = { Text(value.toString(), fontWeight = FontWeight.Bold) },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = {
                    tasbih = TasbihRules.decrement(tasbih)
                    justCompleted = false
                }) {
                    Text("Kurangi 1", fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = {
                    tasbih = tasbih.copy(count = 0)
                    justCompleted = false
                }) {
                    Text("Ulangi putaran", fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = {
                    tasbih = TasbihState()
                    justCompleted = false
                }) {
                    Text("Atur ulang semua", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                "Getar halus setiap ketukan dan getar panjang saat putaran selesai. " +
                    "Hitungan tersimpan otomatis di perangkat — tidak ada akun dan tidak meninggalkan aplikasi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(18.dp))
            Button(onClick = onExit, shape = RoundedCornerShape(16.dp)) {
                Text("Selesai", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
