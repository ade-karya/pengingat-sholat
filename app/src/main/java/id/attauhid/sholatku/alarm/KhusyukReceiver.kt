package id.attauhid.sholatku.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import id.attauhid.sholatku.data.SettingsStore

/** Menerima alarm jendela Mode Khusyuk (start/end) dan aksi “Akhiri” dari notifikasi. */
class KhusyukReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val now = System.currentTimeMillis()
        when (intent?.action) {
            KhusyukManager.ACTION_START -> {
                val label = intent.getStringExtra(KhusyukManager.EXTRA_LABEL) ?: "Shalat wajib"
                val until = intent.getLongExtra(KhusyukManager.EXTRA_UNTIL, 0L)
                if (until > now) KhusyukManager.startSession(context, label, until)
            }
            KhusyukManager.ACTION_END -> {
                // Alarm end per-jendela tidak boleh mengakhiri sesi manual yang
                // diperpanjang lebih lama: hanya akhiri bila waktunya tercapai.
                val store = SettingsStore(context)
                val activeUntil = store.khusyukActiveUntil()
                if (activeUntil == 0L || now >= activeUntil - 1_000L) {
                    KhusyukManager.endSession(context)
                }
            }
            KhusyukManager.ACTION_STOP -> KhusyukManager.endSession(context)
        }
    }
}
