package id.attauhid.sholatku.alarm

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import id.attauhid.sholatku.data.SettingsStore
import androidx.core.content.ContextCompat

/**
 * Pemeriksaan keandalan alarm: potret kondisi perangkat yang memengaruhi
 * apakah pengingat shalat benar-benar berbunyi tepat waktu, beserta masalah
 * yang perlu ditindaklanjuti pengguna di Pengaturan sistem.
 */
object AlarmHealth {

    enum class Severity { CRITICAL, WARNING, INFO }

    enum class Fix { NONE, NOTIFICATIONS, EXACT_ALARM, BATTERY, CHANNEL, DND, FULL_SCREEN }

    data class Issue(
        val id: String,
        val severity: Severity,
        val title: String,
        val detail: String,
        val fix: Fix,
    )

    // Nilai ini mengikuti NotificationManager.INTERRUPTION_FILTER_* di platform.
    const val ZEN_ALL = 1
    const val ZEN_PRIORITY = 2
    const val ZEN_NONE = 3
    const val ZEN_ALARMS = 4

    data class Snapshot(
        val notificationsEnabled: Boolean,
        val notificationsGranted: Boolean,
        val channelEnabled: Boolean,
        val exactAllowed: Boolean,
        val batteryUnrestricted: Boolean,
        val zenFilter: Int,
        val fullScreenAllowed: Boolean,
        val adhanEnabled: Boolean,
    )

    fun issues(s: Snapshot): List<Issue> = buildList {
        if (!s.notificationsEnabled) {
            add(
                Issue(
                    "notif_off", Severity.CRITICAL,
                    "Notifikasi aplikasi mati",
                    "Pengingat tidak akan tampil. Aktifkan notifikasi untuk Pengingat Sholat.",
                    Fix.NOTIFICATIONS,
                )
            )
        }
        if (!s.notificationsGranted) {
            add(
                Issue(
                    "notif_permission", Severity.CRITICAL,
                    "Izin notifikasi belum diberikan",
                    "Pada Android 13+, izin ini wajib agar pengingat bisa tampil dan berbunyi.",
                    Fix.NOTIFICATIONS,
                )
            )
        }
        if (!s.channelEnabled) {
            add(
                Issue(
                    "channel_off", Severity.CRITICAL,
                    "Channel “Waktu Sholat & Sunnah” dimatikan",
                    "Pengingat akan terlewat diam-diam. Aktifkan kembali channel ini di pengaturan notifikasi.",
                    Fix.CHANNEL,
                )
            )
        }
        if (!s.exactAllowed) {
            add(
                Issue(
                    "exact_alarm", Severity.CRITICAL,
                    "Alarm tepat waktu (exact alarm) belum aktif",
                    "Sistem dapat menunda pengingat. Aplikasi memakai alarm-clock cadangan, tetapi izinkan exact alarm agar tepat waktu.",
                    Fix.EXACT_ALARM,
                )
            )
        }
        if (!s.batteryUnrestricted) {
            add(
                Issue(
                    "battery", Severity.WARNING,
                    "Pembatasan baterai masih aktif",
                    "Sebagian ponsel (OEM) menunda alarm aplikasi yang dibatasi baterainya. Tetapkan “Tanpa batasan” untuk aplikasi ini.",
                    Fix.BATTERY,
                )
            )
        }
        when (s.zenFilter) {
            ZEN_NONE -> add(
                Issue(
                    "zen_none", Severity.WARNING,
                    "Jangan Ganggu total sedang aktif",
                    "Mode ini dapat membisukan pengingat. Matikan DND, atau pastikan kategori Alarm diizinkan.",
                    Fix.DND,
                )
            )
            ZEN_PRIORITY -> add(
                Issue(
                    "zen_priority", Severity.INFO,
                    "DND prioritas sedang aktif",
                    "Pastikan panggilan/pesan prioritas dan kategori Alarm diizinkan, agar pengingat shalat tetap berbunyi.",
                    Fix.DND,
                )
            )
            ZEN_ALARMS -> add(
                Issue(
                    "zen_alarms", Severity.INFO,
                    "Mode “alarm saja” sedang aktif",
                    "Hanya alarm yang berbunyi — pastikan itu memang yang Anda inginkan.",
                    Fix.DND,
                )
            )
        }
        if (s.adhanEnabled && !s.fullScreenAllowed) {
            add(
                Issue(
                    "full_screen", Severity.WARNING,
                    "Layar penuh pengingat adzan belum diizinkan",
                    "Rekaman adzan tetap diputar, tetapi layar pengingat saat perangkat terkunci tidak ditampilkan. Opsional — izinkan bila ingin melihatnya.",
                    Fix.FULL_SCREEN,
                )
            )
        }
    }

    fun criticalCount(s: Snapshot): Int = issues(s).count { it.severity == Severity.CRITICAL }

    /** Intent perbaikan untuk tiap masalah, dengan fallback ke detail aplikasi. */
    fun fixIntent(context: Context, fix: Fix): Intent? {
        val pkg = context.packageName
        val appDetails = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.parse("package:$pkg"))
        return runCatching {
            when (fix) {
                Fix.NONE -> null
                Fix.NOTIFICATIONS -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, pkg)
                Fix.EXACT_ALARM -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                        .setData(Uri.parse("package:$pkg"))
                } else appDetails
                Fix.BATTERY -> Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                    .setData(Uri.parse("package:$pkg"))
                Fix.CHANNEL -> Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, pkg)
                    .putExtra(Settings.EXTRA_CHANNEL_ID, AlarmScheduler.CHANNEL_ID)
                Fix.DND -> Intent(Settings.ACTION_SOUND_SETTINGS)
                Fix.FULL_SCREEN -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    Intent("android.settings.MANAGE_APP_USE_FULL_SCREEN_INTENT")
                        .setData(Uri.parse("package:$pkg"))
                } else appDetails
            }
        }.getOrElse { appDetails }
    }

    /** Baca potret kondisi perangkat saat ini (murah; aman dipanggil ulang tiap layar tampil). */
    fun read(context: Context, store: SettingsStore): Snapshot {
        val nm = context.getSystemService(NotificationManager::class.java)
        val am = context.getSystemService(AlarmManager::class.java)
        val pm = context.getSystemService(PowerManager::class.java)

        AlarmScheduler.ensureChannel(context)
        val channel = nm?.getNotificationChannel(AlarmScheduler.CHANNEL_ID)

        val granted = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        return Snapshot(
            notificationsEnabled = nm?.areNotificationsEnabled() ?: true,
            notificationsGranted = granted,
            channelEnabled = channel?.importance != NotificationManager.IMPORTANCE_NONE,
            exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                (am?.canScheduleExactAlarms() ?: true),
            batteryUnrestricted = pm?.isIgnoringBatteryOptimizations(context.packageName) ?: true,
            zenFilter = runCatching { nm?.currentInterruptionFilter ?: ZEN_ALL }.getOrDefault(ZEN_ALL),
            fullScreenAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE ||
                (nm?.canUseFullScreenIntent() ?: true),
            adhanEnabled = store.adhanEnabled,
        )
    }
}
