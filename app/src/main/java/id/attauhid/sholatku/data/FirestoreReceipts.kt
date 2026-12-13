package id.attauhid.sholatku.data

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.MessageDigest
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Field satu tanda terima di koleksi `receipts` (Firestore, paket Spark). */
data class ReceiptFields(
    val seq: Long,
    val receivedAtMs: Long,
    val thumbprint: String,
    val journalHead: String,
    val startDayKey: String,
    val endDayKey: String,
    val reportSha256: String,
    val prevHash: String,
)

/**
 * Rantai hash tanda terima Firestore (murni, dapat diuji JVM).
 *
 * core = seq|receivedAtMs|thumbprint|journalHead|start|end|reportSha256|prevHash
 * chainHash = SHA256-hex(prevHash + "|" + core)
 *
 * Urutan seq harus berurutan mulai 1 dan prevHash tiap baris harus sama
 * dengan chainHash baris sebelumnya — celah, fork, suntingan isi, atau urutan
 * salah terdeteksi oleh [verify].
 */
object ReceiptChain {
    const val GENESIS = "0000000000000000000000000000000000000000000000000000000000000000"

    fun sha256Hex(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    fun core(f: ReceiptFields): String = listOf(
        f.seq.toString(),
        f.receivedAtMs.toString(),
        f.thumbprint,
        f.journalHead,
        f.startDayKey,
        f.endDayKey,
        f.reportSha256,
        f.prevHash,
    ).joinToString("|")

    fun chainHash(f: ReceiptFields): String = sha256Hex("${f.prevHash}|${core(f)}")

    /**
     * Verifikasi urutan daftar (seq, field, chainHash tercatat).
     * Mengembalikan seq pertama yang rusak, atau null bila utuh.
     */
    fun firstBadSeq(entries: List<Pair<ReceiptFields, String>>): Long? {
        var prev = GENESIS
        for ((index, entry) in entries.withIndex()) {
            val (f, recordedHash) = entry
            if (f.seq != (index + 1).toLong()) return f.seq
            if (f.prevHash != prev) return f.seq
            if (chainHash(f) != recordedHash) return f.seq
            prev = recordedHash
        }
        return null
    }
}

data class ReceiptOutcome(
    val success: Boolean,
    val message: String,
    val seq: Long = 0,
    val chainHash: String = "",
)

data class ChainVerification(
    val valid: Boolean,
    val count: Int,
    val firstBadSeq: Long? = null,
    val message: String,
)

/**
 * Klien log tanda terima Firestore (Fase 4 gratis/Spark).
 *
 * Tanpa Cloud Functions & tanpa Auth (keduanya dikunci Blaze untuk proyek
 * baru): aplikasi menulis receipt+meta dalam satu batch; Firestore rules
 * menegakkan susunan rantai dan imutabilitas, sedangkan kebenaran hash dan
 * tanda tangan laporan di dalamnya diverifikasi siapa pun yang membaca
 * rantai ([verifyChain]). Ini bukti kepemilikan-data yang *tamper-evident*,
 * bukan tanda tangan server — lihat README untuk model kepercayaan ini.
 */
object FirestoreReceipts {
    private const val META_COLLECTION = "meta"
    private const val META_DOC = "receiptChain"
    private const val RECEIPTS = "receipts"
    private const val MAX_ATTEMPTS = 4

    private fun db(context: Context): FirebaseFirestore =
        FirebaseFirestore.getInstance()

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resumeWithException(it) }
        cont.invokeOnCancellation { /* Task Firebase tidak dapat dibatalkan */ }
    }

    /**
     * Simpan tanda terima untuk [report]. Batch receipt(seq) + meta;
     * bila bentrok nomor urut (penulis lain mendahului), dibaca ulang dan
     * dicoba lagi — rules menolak receipt dengan prevHash basi.
     */
    suspend fun submit(context: Context, report: SignedReport): ReceiptOutcome {
        val firestore = db(context)
        val metaRef = firestore.collection(META_COLLECTION).document(META_DOC)
        val reportText = SignedReportCodec.encode(report)
        val reportSha = ReceiptChain.sha256Hex(reportText)
        repeat(MAX_ATTEMPTS) {
            val metaSnap = metaRef.get().await()
            val seq = (metaSnap.getLong("seq") ?: 0L) + 1L
            val prevHash = metaSnap.getString("lastHash") ?: ReceiptChain.GENESIS
            val fields = ReceiptFields(
                seq = seq,
                receivedAtMs = System.currentTimeMillis(),
                thumbprint = report.thumbprint,
                journalHead = report.journalHead,
                startDayKey = report.startDayKey,
                endDayKey = report.endDayKey,
                reportSha256 = reportSha,
                prevHash = prevHash,
            )
            val hash = ReceiptChain.chainHash(fields)
            val receiptRef = firestore.collection(RECEIPTS).document(seq.toString())
            val batch = firestore.batch()
            batch.set(
                receiptRef,
                mapOf(
                    "seq" to seq,
                    "receivedAtMs" to fields.receivedAtMs,
                    "serverAt" to FieldValue.serverTimestamp(),
                    "thumbprint" to fields.thumbprint,
                    "journalHead" to fields.journalHead,
                    "startDayKey" to fields.startDayKey,
                    "endDayKey" to fields.endDayKey,
                    "reportSha256" to fields.reportSha256,
                    "reportText" to reportText,
                    "prevHash" to fields.prevHash,
                    "chainHash" to hash,
                ),
            )
            batch.set(
                metaRef,
                mapOf(
                    "seq" to seq,
                    "lastHash" to hash,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            try {
                batch.commit().await()
                return ReceiptOutcome(
                    success = true,
                    message = "Tanda terima #$seq tersimpan di Firestore (rantai terverifikasi aturan).",
                    seq = seq,
                    chainHash = hash,
                )
            } catch (e: Exception) {
                // Bentrok urutan/prevHash karena penulis lain: ulangi dari meta terbaru.
                if (it == MAX_ATTEMPTS - 1) {
                    return ReceiptOutcome(
                        false,
                        "Gagal menyimpan tanda terima setelah $MAX_ATTEMPTS percobaan: ${e.message}",
                    )
                }
            }
        }
        return ReceiptOutcome(false, "Gagal menyimpan tanda terima.")
    }

    /**
     * Baca seluruh rantai dari Firestore dan verifikasi: urutan & hash rantai,
     * kesesuaian hash teks laporan, serta tanda tangan setiap laporan di
     * dalamnya terverifikasi dengan kunci publik yang tersemat.
     */
    suspend fun verifyChain(context: Context): ChainVerification {
        val firestore = db(context)
        val metaSnap = firestore.collection(META_COLLECTION).document(META_DOC).get().await()
        val metaSeq = metaSnap.getLong("seq") ?: 0L
        if (metaSeq == 0L) {
            return ChainVerification(true, 0, message = "Belum ada tanda terima di Firestore.")
        }
        val snap = firestore.collection(RECEIPTS)
            .orderBy("seq")
            .get()
            .await()
        val entries = ArrayList<Pair<ReceiptFields, String>>()
        val reports = ArrayList<Pair<Long, SignedReport>>()
        for (doc in snap.documents) {
            val fields = doc.toReceiptFields() ?: return ChainVerification(
                valid = false,
                count = snap.size(),
                firstBadSeq = doc.getLong("seq") ?: -1L,
                message = "Dokumen receipt tidak lengkap pada seq ${doc.id}.",
            )
            entries += fields to (doc.getString("chainHash") ?: "")
            val report = SignedReportCodec.decode(doc.getString("reportText"))
                ?: return ChainVerification(
                    valid = false,
                    count = snap.size(),
                    firstBadSeq = fields.seq,
                    message = "Teks laporan pada receipt #${fields.seq} tidak dapat dibaca.",
                )
            if (ReceiptChain.sha256Hex(doc.getString("reportText") ?: "") != fields.reportSha256 ||
                report.thumbprint != fields.thumbprint ||
                report.journalHead != fields.journalHead
            ) {
                return ChainVerification(
                    valid = false,
                    count = snap.size(),
                    firstBadSeq = fields.seq,
                    message = "Isi receipt #${fields.seq} tidak cocok dengan laporannya.",
                )
            }
            if (!SignedReportCodec.verify(report)) {
                return ChainVerification(
                    valid = false,
                    count = snap.size(),
                    firstBadSeq = fields.seq,
                    message = "Tanda tangan laporan pada receipt #${fields.seq} tidak sah.",
                )
            }
            reports += fields.seq to report
        }
        val bad = ReceiptChain.firstBadSeq(entries)
        if (bad != null) {
            return ChainVerification(
                valid = false,
                count = snap.size(),
                firstBadSeq = bad,
                message = "Rantai putus/rusak pada receipt #$bad.",
            )
        }
        if (snap.size().toLong() != metaSeq) {
            return ChainVerification(
                valid = false,
                count = snap.size(),
                message = "Jumlah receipt (${snap.size()}) tidak sama dengan meta ($metaSeq).",
            )
        }
        val mine = reports.count { !it.second.let { r -> r.thumbprint == DeviceSigningKey.thumbprint(context) } }
        return ChainVerification(
            valid = true,
            count = snap.size(),
            message = "Rantai utuh: ${snap.size()} tanda terima terverifikasi " +
                "($mine dari perangkat/kunci lain, ${snap.size() - mine} dari perangkat ini).",
        )
    }

    private fun DocumentSnapshot.toReceiptFields(): ReceiptFields? {
        val seq = getLong("seq") ?: return null
        val receivedAtMs = getLong("receivedAtMs") ?: return null
        val thumbprint = getString("thumbprint") ?: return null
        val journalHead = getString("journalHead") ?: return null
        val startDayKey = getString("startDayKey") ?: return null
        val endDayKey = getString("endDayKey") ?: return null
        val reportSha256 = getString("reportSha256") ?: return null
        val prevHash = getString("prevHash") ?: return null
        return ReceiptFields(seq, receivedAtMs, thumbprint, journalHead, startDayKey, endDayKey, reportSha256, prevHash)
    }
}
