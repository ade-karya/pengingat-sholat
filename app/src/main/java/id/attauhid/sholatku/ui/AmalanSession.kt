package id.attauhid.sholatku.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import id.attauhid.sholatku.R
import id.attauhid.sholatku.data.Amalan
import id.attauhid.sholatku.data.SessionRules
import id.attauhid.sholatku.data.TilawahSession

/**
 * Sesi amal 60 detik (#3): pengguna *melakukan* amalnya di dalam aplikasi —
 * tasbih 33 ketukan atau membaca ayat demi ayat — bukan sekadar mencentang.
 * Menyelesaikan sesi mencatat amalan itu seperti centang manual biasa.
 */
@Composable
fun AmalanSessionDialog(
    item: Amalan,
    onDismiss: () -> Unit,
    onComplete: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                Modifier
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GameBadge(
                    resId = if (item.id == "tilawah") R.drawable.game_quran else R.drawable.game_dzikir,
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f),
                    size = 54.dp,
                    contentDescription = item.title,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    item.promise,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Text(
                    item.promiseSource,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(14.dp))
                if (SessionRules.isTasbih(item.id)) {
                    TasbihContent(item = item, onComplete = onComplete)
                } else {
                    TilawahContent(item = item, onComplete = onComplete)
                }
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = onDismiss) { Text("Tutup") }
            }
        }
    }
}

@Composable
private fun TasbihContent(item: Amalan, onComplete: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val target = SessionRules.targetFor(item.id) ?: SessionRules.TASBIH_TARGET
    var count by remember(item.id) { mutableIntStateOf(0) }
    val phrase = SessionRules.phraseFor(item.id)

    Text(
        phrase,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(4.dp))
    Text(
        "Ketuk lingkaran setiap kali membaca. Mulai dari yang kecil, dijaga terus-menerus.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(14.dp))
    Box(
        Modifier
            .size(196.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable {
                if (count < target) {
                    count++
                    if (SessionRules.isComplete(count, target)) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onComplete()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        ProgressRing(
            progress = count.toFloat() / target,
            size = 196.dp,
            strokeWidth = 10.dp,
            progressColor = MaterialTheme.colorScheme.secondary,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "$count",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    "dari $target",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.72f),
                )
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SoftPill(
            text = "Atur ulang",
            onClick = { count = 0 },
        )
        SoftPill(
            text = if (count > 0) "Selesai • $count kali" else "Selesai",
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            onClick = { if (count > 0) onComplete() },
        )
    }
    if (item.twoMinute.isNotBlank()) {
        Spacer(Modifier.height(10.dp))
        Text(
            item.twoMinute,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TilawahContent(item: Amalan, onComplete: () -> Unit) {
    var read by remember(item.id) { mutableStateOf<Set<Int>>(emptySet()) }
    val total = TilawahSession.ayat.size

    Text(
        TilawahSession.SURAH_NAME,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(Modifier.height(4.dp))
    Text(
        "Baca ayat demi ayat dengan tartil, lalu ketuk untuk menandai sudah dibaca.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(12.dp))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TilawahSession.ayat.forEach { ayat ->
            val isRead = ayat.number in read
            Surface(
                onClick = {
                    read = if (isRead) read - ayat.number else read + ayat.number
                },
                shape = RoundedCornerShape(18.dp),
                color = if (isRead) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    1.5.dp,
                    if (isRead) {
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Ayat ${ayat.number}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        if (isRead) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "Sudah dibaca",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            if (isRead) "Dibaca" else "Ketuk bila dibaca",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    ArabicText(ayat.arabic, fontSize = MaterialTheme.typography.titleLarge.fontSize)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        ayat.latin,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        ayat.meaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text(
        "${read.size} dari $total ayat dibaca",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(10.dp))
    ChunkyButton(
        text = if (read.size >= total) "Selesai membaca" else "Baca semua ayat dulu",
        onClick = onComplete,
        enabled = read.size >= total,
    )
    if (item.twoMinute.isNotBlank()) {
        Spacer(Modifier.height(8.dp))
        Text(
            item.twoMinute,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
