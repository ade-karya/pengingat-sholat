package id.attauhid.sholatku.location

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import id.attauhid.sholatku.MainActivity
import id.attauhid.sholatku.R
import id.attauhid.sholatku.alarm.AlarmScheduler
import id.attauhid.sholatku.alarm.PrayerReceiver
import id.attauhid.sholatku.data.PrayerKind
import id.attauhid.sholatku.data.ProgressStore
import id.attauhid.sholatku.data.ScheduleBuilder
import id.attauhid.sholatku.data.SettingsStore
import id.attauhid.sholatku.data.prayerTimesFor
import id.attauhid.sholatku.widget.PrayerWidgetProvider
import kotlinx.coroutines.CancellationException
import java.util.Locale
import java.util.TimeZone

data class MosqueCheckResult(
    val atMosque: Boolean = false,
    val mosque: Mosque? = null,
    val nearest: Mosque? = null,
    val alreadyDone: Boolean = false,
    /** Tambahan XP dari pemeriksaan ini (termasuk bonus 5/5 bila baru lengkap). */
    val xpGained: Int = 0,
    val celebratedNow: Boolean = false,
    /**
     * Pemeriksaan otomatis tidak berjalan karena izin lokasi “selalu” belum
     * diberikan. Penerima alarm memakai ini untuk memberi kabar hening sekali
     * per hari — bukan kegagalan senyap seperti sebelumnya.
     */
    val needsBackgroundPermission: Boolean = false,
    /**
     * Titik GPS pemeriksaan ini, diisi bila masjid terdekat belum dapat
     * dipakai untuk pencatatan (tidak ada yang terpetakan / layanan peta
     * tidak terjangkau / masjid terdekat masih jauh) agar Beranda dapat
     * menawarkan untuk menambahkan titik itu di Google Maps.
     */
    val searchLatitude: Double? = null,
    val searchLongitude: Double? = null,
    val message: String,
)

/**
 * Deteksi “sedang berada di masjid” pada waktu shalat wajib.
 *
 * Alur: Alarm receiver memanggil [checkAtPrayer] tepat saat adzan, lalu
 * menjadwalkan semua pemeriksaan susulan pada menit-menit [checkOffsetsMinutes]
 * sekaligus — dari masuk waktu wajib sampai shalat Badiyah selesai
 * dilaksanakan — agar satu alarm susulan yang terlewat tidak memutus rantai.
 * Lokasi hanya dibaca satu kali per pemeriksaan: pemeriksaan otomatis
 * memakai last-known segar (< 10 menit) atau satu fix GPS 8 detik; tombol
 * manual menunggu fix baru hingga 12 detik lalu boleh memakai last-known
 * ≤30 menit. Tidak ada pelacakan berkesinambungan dan tidak ada lokasi yang
 * disimpan selain nama masjid hasil deteksi pada jurnal harian.
 *
 * Pemeriksaan otomatis hanya bila pengguna mengaktifkan sakelar deteksi masjid
 * dan memberi izin lokasi latar belakang. Tombol manual “Saya di masjid
 * sekarang” memakai izin foreground yang sudah ada.
 */
object MosqueCheck {
    const val ACTION = "id.attauhid.sholatku.MOSQUE_CHECK"
    const val EXTRA_KIND = "prayer_kind"
    const val EXTRA_DAY_START = "day_start"
    const val EXTRA_TRIGGER = "trigger"
    const val EXTRA_OFFSET_MINUTES = "offset_minutes"

    /** Dipakai notifikasi izin: buka aplikasi langsung di tab Pengaturan. */
    const val EXTRA_OPEN_MOSQUE_SETTINGS = "open_mosque_settings"
    const val FOLLOW_UP_MINUTES = 10

    /**
     * Rentang pemeriksaan tiap shalat wajib: dari adzan sampai Ba'diyah
     * (bila ada) selesai. Perkiraan yang lapang dan tetap hemat:
     * Subuh (Qabliyah + Fardhu) 20 mnt, Dzuhur 35 mnt, Jumat 30 mnt,
     * Ashar (tanpa Ba'diyah) 25 mnt, Maghrib 20 mnt, Isya 30 mnt.
     */
    fun windowMinutes(kind: PrayerKind, isFriday: Boolean): Int = when (kind) {
        PrayerKind.FAJR -> 20
        PrayerKind.DHUHR -> if (isFriday) 30 else 35
        PrayerKind.ASR -> 25
        PrayerKind.MAGHRIB -> 20
        PrayerKind.ISHA -> 30
        else -> 20
    }

    /**
     * Menit-menit pemeriksaan dalam rentang itu: tepat adzan, 10 menit
     * sesudahnya (setelah iqamah), dan 3 menit sebelum rentang berakhir
     * (Ba'diyah lazimnya selesai menjelang titik ini).
     */
    fun checkOffsetsMinutes(kind: PrayerKind, isFriday: Boolean): List<Int> {
        val last = (windowMinutes(kind, isFriday) - 3).coerceAtLeast(FOLLOW_UP_MINUTES)
        return listOf(0, FOLLOW_UP_MINUTES, last).distinct().sorted()
    }

    fun windowEndMillis(kind: PrayerKind, isFriday: Boolean, triggerMillis: Long): Long =
        triggerMillis + windowMinutes(kind, isFriday) * 60_000L

    /** Pemeriksaan otomatis: cepat, karena berjalan dari broadcast alarm. */
    private const val AUTO_FIX_TIMEOUT_MS = 8_000L

    /**
     * Pemeriksaan manual: pengguna menunggu dengan sadar, jadi beri waktu GPS
     * lebih lapang (12 detik) dan utamakan fix baru sebelum last-known.
     */
    private const val MANUAL_FIX_TIMEOUT_MS = 12_000L
    private const val LAST_KNOWN_FRESH_MS = 10 * 60_000L
    private const val LAST_KNOWN_USABLE_MS = 30 * 60_000L

    private const val NOTICE_PREFS = "pengingat_sholat_mosque_notice"
    private const val NOTICE_PERMISSION_DAY = "permission_day"
    private const val NOTICE_PERMISSION_ID = 4217

    fun prayerKindFromReminderId(reminderId: String): PrayerKind? {
        if (!reminderId.startsWith("wajib_")) return null
        return when {
            reminderId.startsWith("wajib_fajr") -> PrayerKind.FAJR
            reminderId.startsWith("wajib_dhuhr") -> PrayerKind.DHUHR
            reminderId.startsWith("wajib_ashar") -> PrayerKind.ASR
            reminderId.startsWith("wajib_maghrib") -> PrayerKind.MAGHRIB
            reminderId.startsWith("wajib_isha") -> PrayerKind.ISHA
            else -> null
        }
    }

    /** Pemeriksaan otomatis dari alarm (memerlukan sakelar aktif). */
    suspend fun checkAtPrayer(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
    ): MosqueCheckResult {
        val store = SettingsStore(context)
        if (!store.mosqueCheckEnabled) {
            return MosqueCheckResult(message = "Deteksi masjid saat shalat nonaktif.")
        }
        // Jalur otomatis berjalan dari receiver di latar belakang, jadi izin
        // foreground saja tidak cukup: yang disyaratkan adalah izin “selalu”.
        // (Versi lama hanya memeriksa izin foreground, sehingga pemeriksaan
        // otomatis diam-diam gagal di Android 10+.)
        if (!LocationAutoRefresh.hasBackgroundLocationPermission(context)) {
            return MosqueCheckResult(
                message = "Izin lokasi “selalu” untuk deteksi masjid belum diberikan. " +
                    "Buka Pengaturan → Masjid & Nilai lalu izinkan “Selalu”.",
                needsBackgroundPermission = true,
            )
        }
        return try {
            check(context, store, kind, dayStartMillis, manual = false)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            MosqueCheckResult(
                message = "Pemeriksaan masjid otomatis gagal. Catat shalat secara manual bila " +
                    "sudah menunaikannya.",
            )
        }
    }

    /** Pemeriksaan dari tombol manual di Beranda (izin foreground cukup). */
    suspend fun checkNow(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
    ): MosqueCheckResult {
        val store = SettingsStore(context)
        if (!LocationAutoRefresh.hasLocationPermission(context)) {
            return MosqueCheckResult(message = "Izinkan lokasi terlebih dahulu, lalu ketuk lagi.")
        }
        return try {
            check(context, store, kind, dayStartMillis, manual = true)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            MosqueCheckResult(
                message = "Pemeriksaan masjid gagal. Coba lagi sebentar, atau catat shalat " +
                    "secara manual.",
            )
        }
    }

    private suspend fun check(
        context: Context,
        store: SettingsStore,
        kind: PrayerKind,
        dayStartMillis: Long,
        manual: Boolean,
    ): MosqueCheckResult {
        val location = obtainLocation(context, manual)
            ?: return MosqueCheckResult(
                message = "Lokasi belum tersedia. Pastikan GPS menyala, lalu coba lagi di area " +
                    "terbuka.",
            )

        val search = MosqueFinder.nearest(context, location.latitude, location.longitude)
        val nearest = when (search) {
            is MosqueSearchResult.Found -> search.mosque
            is MosqueSearchResult.NoneNearby -> return MosqueCheckResult(
                searchLatitude = location.latitude,
                searchLongitude = location.longitude,
                message = "${kind.label}: tidak ada masjid terpetakan di Google Maps dalam radius " +
                    "${MosqueFinder.SEARCH_RADIUS_METERS / 1_000} km dari lokasi Anda. Data " +
                    "Google Maps bisa belum lengkap; catat shalat secara manual bila sudah " +
                    "menunaikannya.",
            )
            is MosqueSearchResult.Unavailable -> {
                val message = when (search.reason) {
                    MosqueUnavailableReason.NOT_CONFIGURED ->
                        "${kind.label}: layanan peta (Google Maps) belum dikonfigurasi di " +
                            "aplikasi ini. Catat shalat secara manual bila sudah menunaikannya."
                    MosqueUnavailableReason.QUOTA_EXCEEDED ->
                        "${kind.label}: batas pemakaian gratis Google Maps bulan ini sudah " +
                            "tercapai. Coba lagi bulan depan atau catat shalat secara manual."
                    MosqueUnavailableReason.NETWORK ->
                        "${kind.label}: layanan peta (Google Maps) tidak dapat dihubungi. Periksa " +
                            "koneksi internet lalu coba lagi; shalat tetap dapat dicatat manual."
                }
                return MosqueCheckResult(
                    searchLatitude = location.latitude,
                    searchLongitude = location.longitude,
                    message = message,
                )
            }
        }

        val label = kind.label
        if (nearest.distanceMeters > MosqueFinder.AT_MOSQUE_RADIUS_METERS) {
            val cacheNote = if (search.staleCache) {
                " Data masjid berasal dari cache lama karena layanan peta tidak terjangkau."
            } else {
                ""
            }
            return MosqueCheckResult(
                nearest = nearest,
                searchLatitude = location.latitude,
                searchLongitude = location.longitude,
                message = "$label: masjid terdekat ${nearest.name} berjarak " +
                    "${MosqueFinder.formatDistance(nearest.distanceMeters)}.$cacheNote " +
                    "Catat shalat secara manual bila sudah menunaikannya.",
            )
        }

        val progress = ProgressStore(context)
        val dayKey = ProgressStore.dayKey(dayStartMillis, store.timeZone)
        val alreadyDone = progress.isDone(dayKey, kind)
        progress.markDone(dayKey, kind)
        var gained = progress.awardXp(dayKey, kind, ProgressStore.XP_MOSQUE, nearest.name)
        val celebrated = progress.celebrateIfComplete(dayKey)
        if (celebrated) gained += ProgressStore.XP_DAILY_BONUS
        PrayerWidgetProvider.updateAll(context)

        val message = when {
            gained > 0 && celebrated ->
                "Masya Allah! $label di ${nearest.name} tercatat (+$gained XP, termasuk bonus lengkap hari ini)."
            gained > 0 ->
                "Terdeteksi di ${nearest.name}. $label tercatat (+$gained XP)."
            alreadyDone ->
                "Anda sudah tercatat di ${nearest.name} untuk $label. Barakallahu lakum."
            else ->
                "Anda berada di ${nearest.name}. $label tercatat."
        }
        return MosqueCheckResult(
            atMosque = true,
            mosque = nearest,
            nearest = nearest,
            alreadyDone = alreadyDone,
            xpGained = gained,
            celebratedNow = celebrated,
            message = message,
        )
    }

    private suspend fun obtainLocation(context: Context, manual: Boolean): Location? {
        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val now = System.currentTimeMillis()
        val lastKnown = runCatching { LocationAutoRefresh.bestLastKnown(manager) }.getOrNull()
            ?.takeIf { it.time > 0L && now - it.time in 0..LAST_KNOWN_USABLE_MS }
        if (manual) {
            // Pengguna baru saja menekan tombol di masjid: utamakan fix baru
            // agar titik pencarian tidak memakai posisi lama sebelum tiba.
            val fresh = LocationAutoRefresh.getSingleFix(manager, MANUAL_FIX_TIMEOUT_MS)
            return fresh ?: lastKnown
        }
        if (lastKnown != null && now - lastKnown.time <= LAST_KNOWN_FRESH_MS) {
            return lastKnown
        }
        val fresh = LocationAutoRefresh.getSingleFix(manager, AUTO_FIX_TIMEOUT_MS)
        return fresh ?: lastKnown
    }

    // ---------------------------------------------------------- tindak lanjut

    /** Offset pemeriksaan berikutnya setelah [afterOffsetMinutes], atau null bila rentang selesai. */
    fun nextOffsetAfter(kind: PrayerKind, isFriday: Boolean, afterOffsetMinutes: Int): Int? =
        checkOffsetsMinutes(kind, isFriday).firstOrNull { it > afterOffsetMinutes }

    /** Jadwalkan pemeriksaan pertama sesudah adzan ([FOLLOW_UP_MINUTES] menit). */
    fun scheduleFollowUp(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
        triggerMillis: Long,
    ) {
        scheduleCheck(context, kind, dayStartMillis, triggerMillis, FOLLOW_UP_MINUTES)
    }

    /**
     * Jadwalkan seluruh pemeriksaan susulan dalam rentang shalat sekaligus
     * (bukan berantai hanya dari pemeriksaan +10 menit). Bila satu alarm
     * susulan terlewat — mis. perangkat baru dinyalakan — alarm berikutnya
     * tetap terjadwal. Request code tiap offset stabil, jadi penjadwalan
     * ulang tidak menggandakan alarm.
     */
    fun scheduleFollowUps(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
        triggerMillis: Long,
    ) {
        val store = SettingsStore(context)
        if (!store.mosqueCheckEnabled) return
        val isFriday = java.util.Calendar.getInstance(store.timeZone).apply {
            timeInMillis = dayStartMillis
        }.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.FRIDAY
        val now = System.currentTimeMillis()
        checkOffsetsMinutes(kind, isFriday)
            .filter { it > 0 }
            .forEach { offset ->
                val at = triggerMillis + offset * 60_000L
                // Offset yang sudah lewat tidak dijadwalkan ulang (nanti akan
                // ditarik ke “sekarang+1 menit” dan bertabrakan dengan
                // pemeriksaan yang sedang berjalan).
                if (at > now + 15_000L) {
                    scheduleCheck(context, kind, dayStartMillis, triggerMillis, offset)
                }
            }
    }

    /**
     * Susun ulang tindak lanjut hari ini setelah boot/perubahan waktu: alarm
     * AlarmManager hilang saat perangkat dimatikan, sedangkan jadwal shalat
     * hari ini masih tersisa.
     */
    fun rescheduleTodayFollowUps(context: Context, store: SettingsStore) {
        if (!store.mosqueCheckEnabled) return
        cancelFollowUps(context, store)
        val now = System.currentTimeMillis()
        val dayStart = ScheduleBuilder.dayStartMillis(now, store)
        val times = store.prayerTimesFor(dayStart)
        val isFriday = java.util.Calendar.getInstance(store.timeZone).apply {
            timeInMillis = dayStart
        }.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.FRIDAY
        for (kind in ProgressStore.WAJIB) {
            val trigger = when (kind) {
                PrayerKind.FAJR -> times.fajr
                PrayerKind.DHUHR -> times.dhuhr
                PrayerKind.ASR -> times.asr
                PrayerKind.MAGHRIB -> times.maghrib
                PrayerKind.ISHA -> times.isha
                else -> null
            } ?: continue
            if (now < windowEndMillis(kind, isFriday, trigger)) {
                scheduleFollowUps(context, kind, dayStart, trigger)
            }
        }
    }

    /** Jadwalkan satu pemeriksaan pada menit ke-[offsetMinutes] sejak adzan. */
    fun scheduleCheck(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
        triggerMillis: Long,
        offsetMinutes: Int,
    ) {
        val store = SettingsStore(context)
        if (!store.mosqueCheckEnabled) return
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        var at = triggerMillis + offsetMinutes * 60_000L
        val now = System.currentTimeMillis()
        if (at <= now + 5_000L) at = now + 60_000L

        val pi = followUpIntent(context, kind, dayStartMillis, triggerMillis, offsetMinutes)
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
            if (canExact) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        } catch (_: SecurityException) {
            runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi) }
        }
    }

    /** Batalkan semua tindak lanjut hari ini dan besok (dipanggil saat sakelar dimatikan). */
    fun cancelFollowUps(context: Context, store: SettingsStore) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        for (offset in listOf(0L, 86_400_000L)) {
            val dayStart = ScheduleBuilder.dayStartMillis(now + offset, store)
            val cal = java.util.Calendar.getInstance(store.timeZone).apply { timeInMillis = dayStart }
            val friday = cal.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.FRIDAY
            for (kind in ProgressStore.WAJIB) {
                for (offsetMin in checkOffsetsMinutes(kind, friday).filter { it > 0 }) {
                    val pi = followUpIntent(context, kind, dayStart, dayStart, offsetMin)
                    am.cancel(pi)
                }
            }
        }
    }

    private fun followUpIntent(
        context: Context,
        kind: PrayerKind,
        dayStartMillis: Long,
        triggerMillis: Long,
        offsetMinutes: Int,
    ): PendingIntent {
        val requestCode = (("mosque_" + kind.name + "|" + dayStartMillis + "|" + offsetMinutes).hashCode()
            .toLong().let { kotlin.math.abs(it) } % 1_000_000_000L).toInt()
        val intent = Intent(context, PrayerReceiver::class.java).apply {
            action = ACTION
            data = Uri.parse(
                "sholatku://mosque/${kind.name.lowercase(Locale.US)}/$dayStartMillis/$offsetMinutes"
            )
            putExtra(EXTRA_KIND, kind.name)
            putExtra(EXTRA_DAY_START, dayStartMillis)
            putExtra(EXTRA_TRIGGER, triggerMillis)
            putExtra(EXTRA_OFFSET_MINUTES, offsetMinutes)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /** Notifikasi hening: kabar “terdeteksi di masjid +XP” sebagai umpan balik instan. */
    fun notifyDetected(context: Context, kind: PrayerKind, result: MosqueCheckResult) {
        val mosque = result.mosque ?: return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        AlarmScheduler.ensureStatusChannel(context)
        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val body = if (result.xpGained > 0) {
            "${kind.label} tercatat di ${mosque.name} • +${result.xpGained} XP"
        } else {
            "${kind.label} tercatat di ${mosque.name}"
        }
        val notification = NotificationCompat.Builder(context, AlarmScheduler.CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle("Terdeteksi di masjid")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setSilent(true)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(mosque.name.hashCode(), notification)
        }
    }

    /**
     * Kabar hening sekali per hari bila izin lokasi “selalu” belum ada.
     * Tanpa ini, pemeriksaan otomatis dari alarm berhenti tanpa jejak yang
     * terlihat pengguna (dulu sakelar bahkan dimatikan diam-diam saat resume).
     */
    fun notifyBackgroundPermissionNeeded(context: Context) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        val prefs = context.applicationContext
            .getSharedPreferences(NOTICE_PREFS, Context.MODE_PRIVATE)
        val today = ProgressStore.dayKey(System.currentTimeMillis(), TimeZone.getDefault())
        if (prefs.getString(NOTICE_PERMISSION_DAY, null) == today) return
        prefs.edit().putString(NOTICE_PERMISSION_DAY, today).apply()

        AlarmScheduler.ensureStatusChannel(context)
        val openIntent = PendingIntent.getActivity(
            context,
            NOTICE_PERMISSION_ID,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra(EXTRA_OPEN_MOSQUE_SETTINGS, true)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val text = "Izinkan lokasi “Selalu” di Pengaturan → Masjid & Nilai agar deteksi " +
            "otomatis saat shalat dapat berjalan. Tanpa izin itu, pemeriksaan masjid " +
            "tidak dapat dilakukan dari latar belakang."
        val notification = NotificationCompat.Builder(context, AlarmScheduler.CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle("Deteksi masjid otomatis belum aktif")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setSilent(true)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(NOTICE_PERMISSION_ID, notification)
        }
    }
}
