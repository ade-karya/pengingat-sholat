package id.attauhid.sholatku.alarm

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.ui.PengingatSholatTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Layar penuh pengingat waktu shalat saat rekaman adzan diputar.
 *
 * Layar ini hanya menampilkan pengingat dan kontrol berhenti — audio diputar
 * oleh [AdhanService]. Labelnya sengaja tegas: rekaman ini BUKAN adzan syar'i.
 * Menurut fatwa Lajnah Daimah, adzan dari rekaman/kaset tidak sah sebagai
 * adzan shalat; muadzin harus mengumandangkan langsung pada waktunya.
 */
class AdhanActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Waktu Sholat"
        val body = intent.getStringExtra(EXTRA_BODY) ?: ""
        val note = intent.getStringExtra(EXTRA_NOTE) ?: ""
        val trigger = intent.getLongExtra(EXTRA_TRIGGER, System.currentTimeMillis())
        val store = SettingsStore(this)
        val timeText = rememberTimeText(store, trigger)

        setContent {
            PengingatSholatTheme {
                AdhanScreen(
                    title = title,
                    body = body,
                    note = note,
                    timeText = timeText,
                    onStop = {
                        stopService(Intent(this@AdhanActivity, AdhanService::class.java))
                        finish()
                    },
                    onOpenApp = {
                        startActivity(
                            Intent(this@AdhanActivity, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                        )
                        finish()
                    },
                )
            }
        }
    }

    private fun rememberTimeText(store: SettingsStore, trigger: Long): String {
        val fmt = SimpleDateFormat("HH:mm", Locale("id", "ID"))
        fmt.timeZone = store.timeZone
        return fmt.format(Date(trigger))
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_NOTE = "extra_note"
        const val EXTRA_ID = "extra_id"
        const val EXTRA_TRIGGER = "extra_trigger"
    }
}

@Composable
private fun AdhanScreen(
    title: String,
    body: String,
    note: String,
    timeText: String,
    onStop: () -> Unit,
    onOpenApp: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                "TELAH MASUK WAKTU",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                title,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                timeText,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            if (body.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    body,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (note.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    note,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(20.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "Suara yang Anda dengar adalah rekaman pengingat masuknya waktu shalat. " +
                        "Adzan yang syar'i dikumandangkan langsung oleh muadzin — dengarkan dan " +
                        "jawablah adzan masjid yang hidup di sekitar Anda. Rekaman ini tidak " +
                        "menggantikan adzan masjid dan tidak disunnahkan untuk dijawab.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onStop,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Hentikan suara pengingat", fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onOpenApp) {
                Text("Buka aplikasi — suara tetap berjalan", fontWeight = FontWeight.Bold)
            }
        }
    }
}
