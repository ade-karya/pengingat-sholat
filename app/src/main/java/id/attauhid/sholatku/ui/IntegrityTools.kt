package id.attauhid.sholatku.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.data.DeviceSigningKey
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.FirestoreReceipts
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.SignedReportCodec
import id.attauhid.sholatku.data.WitnessRules
import id.attauhid.sholatku.data.prayerTimesFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ToolDialog { CODE, REPORT, VERIFY_REPORT, WITNESS_MINT, ATTACH }

private fun todayKey(store: SettingsStore, nowMs: Long): String {
    val dayStart = ScheduleBuilder.dayStartMillis(nowMs, store)
    return ProgressStore.dayKey(dayStart, store.timeZone)
}

private fun latestPassedKind(store: SettingsStore, nowMs: Long): PrayerKind {
    val dayStart = ScheduleBuilder.dayStartMillis(nowMs, store)
    val times = store.prayerTimesFor(dayStart)
    val pairs = listOf(
        PrayerKind.FAJR to times.fajr,
        PrayerKind.DHUHR to times.dhuhr,
        PrayerKind.ASR to times.asr,
        PrayerKind.MAGHRIB to times.maghrib,
        PrayerKind.ISHA to times.isha,
    )
    return pairs.lastOrNull { it.second <= nowMs }?.first ?: PrayerKind.FAJR
}

/**
 * Alat integritas Fase 2 di kartu “Masjid & Nilai”: kode masjid berputar,
 * bukti saksi jamaah dua arah, serta laporan bertanda tangan untuk
 * wali/guru (buat, salin/bagikan, dan periksa laporan yang diterima).
 */
@Composable
fun IntegrityToolsSection(store: SettingsStore) {
    val context = LocalContext.current
    val progress = remember { ProgressStore(context) }
    var dialog by remember { mutableStateOf<ToolDialog?>(null) }

    Column {
        SubLabel("Laporan & saksi jamaah")
        Spacer(Modifier.height(4.dp))
        Text(
            "Bagikan ringkasan ibadah yang jujur apa adanya: laporan ditandatangani kunci " +
                "perangkatmu dan dapat diperiksa tanda tangannya oleh siapa pun. Kode masjid " +
                "berganti tiap menit — saksi di sebelahmu cukup mengetiknya, lalu bukti saksi " +
                "bertanda tangan dapat dilampirkan pada catatanmu.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        ChunkyButton(
            text = "Tunjukkan kode masjid saya",
            onClick = { dialog = ToolDialog.CODE },
            icon = Icons.Filled.Mosque,
        )
        Spacer(Modifier.height(6.dp))
        ChunkyButton(
            text = "Lampirkan bukti saksi",
            onClick = { dialog = ToolDialog.ATTACH },
            icon = Icons.Filled.Link,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
        )
        Spacer(Modifier.height(6.dp))
        ChunkyButton(
            text = "Saksikan kehadiran teman",
            onClick = { dialog = ToolDialog.WITNESS_MINT },
            icon = Icons.Filled.Group,
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
        )
        Spacer(Modifier.height(6.dp))
        ChunkyButton(
            text = "Buat laporan bertanda tangan",
            onClick = { dialog = ToolDialog.REPORT },
            icon = Icons.Filled.Assessment,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
        )
        Spacer(Modifier.height(6.dp))
        ChunkyButton(
            text = "Periksa laporan yang saya terima",
            onClick = { dialog = ToolDialog.VERIFY_REPORT },
            icon = Icons.Filled.Shield,
        )
    }

    when (dialog) {
        ToolDialog.CODE -> MosqueCodeDialog(store, progress) { dialog = null }
        ToolDialog.REPORT -> SignedReportDialog(store, progress) { dialog = null }
        ToolDialog.VERIFY_REPORT -> VerifyReportDialog { dialog = null }
        ToolDialog.WITNESS_MINT -> WitnessMintDialog(store, progress) { dialog = null }
        ToolDialog.ATTACH -> AttachWitnessDialog(store, progress) { dialog = null }
        null -> Unit
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KindChips(selected: PrayerKind, onSelect: (PrayerKind) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        ProgressStore.WAJIB.forEach { kind ->
            ChoiceChip(label = kind.label, selected = kind == selected) { onSelect(kind) }
        }
    }
}

@Composable
private fun MosqueCodeDialog(
    store: SettingsStore,
    progress: ProgressStore,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val dayKey = todayKey(store, System.currentTimeMillis())
    var mosqueName by remember {
        mutableStateOf(
            ProgressStore.WAJIB.firstNotNullOfOrNull { progress.mosqueNameFor(dayKey, it) }
                ?: ""
        )
    }
    var kind by remember { mutableStateOf(latestPassedKind(store, System.currentTimeMillis())) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            nowMs = System.currentTimeMillis()
        }
    }
    val presenterPub = remember { DeviceSigningKey.publicKeyB64(context) }
    val window = WitnessRules.windowStartSec(nowMs)
    val code = if (mosqueName.isBlank()) "" else
        WitnessRules.codeFor(presenterPub, mosqueName, kind.name, dayKey, window)
    val secondsLeft = 60L - (nowMs / 1_000L) % 60L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kode masjid saya") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = mosqueName,
                    onValueChange = { mosqueName = it },
                    label = { Text("Nama masjid sekarang") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                KindChips(kind) { kind = it }
                Spacer(Modifier.height(14.dp))
                Text(
                    if (code.isEmpty()) "—— ——" else code.chunked(3).joinToString(" "),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 6.sp,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Kode berganti dalam $secondsLeft detik. Tunjukkan kepada saksi di masjid; " +
                        "ia mengetik kode ini di aplikasinya untuk menerbitkan bukti saksi " +
                        "bertanda tangan yang dapat kamu lampirkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (code.isNotEmpty()) {
                    val payload = WitnessRules.qrPayload(code, window, mosqueName, kind.name, dayKey)
                    val qr = remember(payload) { QrCodes.bitmap(payload) }
                    if (qr != null) {
                        Spacer(Modifier.height(12.dp))
                        Image(
                            bitmap = qr.asImageBitmap(),
                            contentDescription = "QR kode masjid — pindai dengan aplikasi untuk mengisi kode",
                            modifier = Modifier.size(210.dp).fillMaxWidth(),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Saksi dapat memindai QR ini (atau mengetik 6 digit di atas).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Mengerti") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SignedReportDialog(
    store: SettingsStore,
    progress: ProgressStore,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var days by remember { mutableIntStateOf(7) }
    var encoded by remember { mutableStateOf<String?>(null) }
    var uploading by remember { mutableStateOf(false) }
    var uploadResult by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Laporan bertanda tangan") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Ringkasan ibadah per tingkat integritas untuk wali/guru/halaqah, " +
                        "ditandatangani kunci perangkatmu. Penerima dapat memeriksa tanda " +
                        "tangannya di menu “Periksa laporan” — tanpa akun dan tanpa server.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    ChoiceChip("7 hari", days == 7) { days = 7 }
                    ChoiceChip("30 hari", days == 30) { days = 30 }
                }
                Spacer(Modifier.height(10.dp))
                ChunkyButton(
                    text = "Buat laporan $days hari",
                    icon = Icons.Filled.Assessment,
                    onClick = {
                        val key = todayKey(store, System.currentTimeMillis())
                        encoded = SignedReportCodec.encode(
                            progress.buildSignedReport(key, days),
                        )
                    },
                )
                val text = encoded
                if (text != null) {
                    Spacer(Modifier.height(10.dp))
                    SelectionContainer {
                        Text(
                            text,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                            ),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    ChunkyButton(
                        text = "Salin laporan",
                        icon = Icons.Filled.Assessment,
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                        onClick = { clipboard.setText(AnnotatedString(text)) },
                    )
                    Spacer(Modifier.height(6.dp))
                    ChunkyButton(
                        text = "Bagikan laporan",
                        icon = Icons.Filled.Share,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(
                                Intent.createChooser(intent, "Bagikan laporan"),
                            )
                        },
                    )
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(12.dp))
                SubLabel("Tanda terima Firestore (gratis)")
                Spacer(Modifier.height(4.dp))
                Text(
                    "Simpan laporan sebagai tanda terima berantai-hash di Firestore proyek " +
                        "riau-education (paket Spark/gratis, tanpa fungsi server). " +
                        "Rules Firestore melarang perubahan/penghapusan tanda terima; siapa pun " +
                        "dapat memeriksa rantai dan tanda tangan laporan di dalamnya. Hanya " +
                        "terkirim saat kamu menekan tombol.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                ChunkyButton(
                    text = if (uploading) "Menyimpan…" else "Simpan tanda terima $days hari ke Firestore",
                    icon = Icons.Filled.Send,
                    enabled = !uploading,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    onClick = {
                        uploading = true
                        uploadResult = null
                        scope.launch {
                            val report = progress.buildSignedReport(
                                todayKey(store, System.currentTimeMillis()), days,
                            )
                            val outcome = FirestoreReceipts.submit(context, report)
                            if (outcome.success) {
                                progress.recordEvent(
                                    "RECEIPT_STORED",
                                    report.thumbprint,
                                    "seq=${outcome.seq}",
                                )
                                encoded = SignedReportCodec.encode(report)
                            }
                            uploading = false
                            uploadResult = outcome.message
                        }
                    },
                )
                Spacer(Modifier.height(6.dp))
                ChunkyButton(
                    text = "Periksa rantai tanda terima",
                    icon = Icons.Filled.Shield,
                    enabled = !uploading,
                    onClick = {
                        uploading = true
                        uploadResult = null
                        scope.launch {
                            val verification = FirestoreReceipts.verifyChain(context)
                            uploading = false
                            uploadResult = verification.message
                        }
                    },
                )
                uploadResult?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    InfoNote(msg)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
    )
}

@Composable
private fun VerifyReportDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Periksa laporan") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Tempel teks laporan") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                )
                Spacer(Modifier.height(10.dp))
                ChunkyButton(
                    text = "Periksa tanda tangan",
                    icon = Icons.Filled.Shield,
                    onClick = {
                        val report = SignedReportCodec.decode(input)
                        result = when {
                            report == null ->
                                "Format teks tidak dikenali sebagai laporan aplikasi ini."
                            !SignedReportCodec.verify(report) ->
                                "Tanda tangan TIDAK sah — laporan mungkin diubah setelah dibuat."
                            else -> {
                                val sameDevice =
                                    report.thumbprint == DeviceSigningKey.thumbprint(context)
                                buildString {
                                    append("Tanda tangan SAH.\n")
                                    append("Periode: ${report.startDayKey} s.d. ${report.endDayKey}\n")
                                    append("Total shalat tercatat: ${report.totalPrayers} " +
                                        "(masjid terverifikasi ${report.verifiedMosque}, " +
                                        "manual ${report.recorded}, disaksikan ${report.witnessed}, " +
                                        "qadha ${report.qadha}, jam meragukan ${report.clockSuspect}, " +
                                        "lama ${report.legacy}).\n")
                                    append("Amalan: ${report.amalanCount}. XP aplikasi periode itu: " +
                                        "${report.xpInPeriod}.\n")
                                    append("Rangkaian kini ${report.streakNow} hari, terpanjang " +
                                        "${report.bestStreak} hari.\n")
                                    append("Jurnal sumber: ${report.journalSize} peristiwa, " +
                                        "rantai ${if (report.journalVerified) "terverifikasi utuh" else "TIDAK utuh"} " +
                                        "saat laporan dibuat.\n")
                                    append("Kunci penanda tangan: ${report.thumbprint}" +
                                        if (sameDevice) " (perangkat ini)" else " (perangkat lain)")
                                }
                            }
                        }
                    },
                )
                result?.let { text ->
                    Spacer(Modifier.height(10.dp))
                    InfoNote(text)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WitnessMintDialog(
    store: SettingsStore,
    progress: ProgressStore,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var mosqueName by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(latestPassedKind(store, System.currentTimeMillis())) }
    var code by remember { mutableStateOf("") }
    var witnessName by remember { mutableStateOf("") }
    var attestationText by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showScanner by remember { mutableStateOf(false) }
    var scannedWindowSec by remember { mutableLongStateOf(0L) }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            showScanner = true
        } else {
            error = "Izin kamera ditolak — ketik kode 6 digit secara manual."
        }
    }
    fun requestScan() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) showScanner = true else cameraLauncher.launch(Manifest.permission.CAMERA)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Saksikan kehadiran teman") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Ketik kode 6 digit yang ditunjukkan temanmu di masjid sekarang. " +
                        "Aplikasimu menerbitkan bukti saksi bertanda tangan kunci perangkatmu — " +
                        "teruskan teksnya kepada temanmu untuk dilampirkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                ChunkyButton(
                    text = "Pindai QR kode teman",
                    icon = Icons.Filled.QrCodeScanner,
                    onClick = { requestScan() },
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = mosqueName,
                    onValueChange = { mosqueName = it; scannedWindowSec = 0L },
                    label = { Text("Nama masjid") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                KindChips(kind) { kind = it }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = code,
                    onValueChange = {
                        code = it.filter { c -> c.isDigit() }.take(6)
                        scannedWindowSec = 0L
                    },
                    label = { Text("Kode teman (6 digit)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = witnessName,
                    onValueChange = { witnessName = it },
                    label = { Text("Nama saksi (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                ChunkyButton(
                    text = "Terbitkan bukti saksi",
                    icon = Icons.Filled.Group,
                    onClick = {
                        if (mosqueName.isBlank() || code.length != 6) {
                            error = "Isi nama masjid dan kode 6 digit yang ditunjukkan temanmu."
                            attestationText = null
                        } else {
                            error = null
                            val now = System.currentTimeMillis()
                            val att = WitnessRules.createAttestation(
                                code = code,
                                windowSec = if (scannedWindowSec > 0L) {
                                    scannedWindowSec
                                } else {
                                    WitnessRules.windowStartSec(now)
                                },
                                mosqueName = mosqueName,
                                kind = kind.name,
                                dayKey = todayKey(store, now),
                                witnessName = witnessName,
                                keyPair = DeviceSigningKey.keyPair(context),
                                mintedAtMs = now,
                            )
                            progress.recordEvent("WITNESS_ATTEST", att.witnessThumbprint, kind.name)
                            attestationText = WitnessRules.encode(att)
                        }
                    },
                )
                error?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    InfoNote(msg)
                }
                attestationText?.let { text ->
                    Spacer(Modifier.height(10.dp))
                    SelectionContainer {
                        Text(
                            text,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                            ),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    ChunkyButton(
                        text = "Salin bukti saksi",
                        icon = Icons.Filled.Group,
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                        onClick = { clipboard.setText(AnnotatedString(text)) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
    )

    if (showScanner) {
        CameraQrScannerDialog(
            onValue = { raw ->
                showScanner = false
                val payload = WitnessRules.parseQrPayload(raw)
                if (payload == null) {
                    error = "QR yang dipindai bukan QR kode masjid aplikasi ini."
                } else {
                    mosqueName = payload.mosqueName
                    code = payload.code
                    scannedWindowSec = payload.windowSec
                    runCatching { PrayerKind.valueOf(payload.kind) }.getOrNull()?.let { kind = it }
                    error = null
                }
            },
            onDismiss = { showScanner = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AttachWitnessDialog(
    store: SettingsStore,
    progress: ProgressStore,
    onDismiss: () -> Unit,
) {
    val dayKey = todayKey(store, System.currentTimeMillis())
    val doneKinds = ProgressStore.WAJIB.filter { progress.isDone(dayKey, it) }
    var kind by remember {
        mutableStateOf(doneKinds.firstOrNull() ?: latestPassedKind(store, System.currentTimeMillis()))
    }
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lampirkan bukti saksi") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Tempel teks bukti saksi dari teman se-masjidmu. Aplikasi memverifikasi " +
                        "tanda tangannya dan mencocokkan kode dengan kode masjidmu pada " +
                        "jendela waktu yang sama sebelum melampirkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                if (doneKinds.isEmpty()) {
                    InfoNote("Belum ada shalat fardhu tercatat hari ini untuk dilampiri saksi.")
                } else {
                    KindChips(kind) { kind = it }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        label = { Text("Tempel bukti saksi") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    ChunkyButton(
                        text = "Lampirkan ke ${kind.label}",
                        icon = Icons.Filled.Link,
                        onClick = {
                            val att = WitnessRules.decode(input)
                            result = if (att == null) {
                                "Format teks tidak dikenali sebagai bukti saksi."
                            } else {
                                progress.attachWitness(dayKey, kind, att).message
                            }
                        },
                    )
                }
                result?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    InfoNote(msg)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
    )
}
