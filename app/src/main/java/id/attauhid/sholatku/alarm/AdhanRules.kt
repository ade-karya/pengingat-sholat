package id.attauhid.sholatku.alarm

/**
 * Aturan kapan rekaman adzan boleh diputar.
 *
 * Batasan ini mengikuti fatwa Lajnah Daimah: adzan dari kaset/rekaman TIDAK sah
 * sebagai adzan syar'i untuk shalat — muadzin harus mengumandangkan langsung
 * pada waktunya. Karena itu rekaman di aplikasi ini hanya berfungsi sebagai
 * pengingat masuk waktu shalat wajib:
 * - hanya untuk pengingat shalat WAJIB tepat waktu — tidak untuk shalat
 *   sunnah, tidak untuk pengingat awal (pre-reminder), dan tidak sebagai
 *   nada dering telepon;
 * - hanya bila pengguna mengaktifkannya (opt-in) dan suara tidak dimatikan.
 */
object AdhanRules {

    /**
     * @param kindExtra nilai `ReminderKind.name` dari extra intent, bila ada.
     * @param reminderId id pengingat, misalnya `wajib_fajr_20700`.
     */
    fun shouldPlayAdhan(
        kindExtra: String?,
        reminderId: String,
        adhanEnabled: Boolean,
        soundEnabled: Boolean,
    ): Boolean {
        if (!adhanEnabled || !soundEnabled) return false
        // Bila jenis pengingat diketahui dari intent, percayai itu. Fallback ke
        // awalan id dipakai untuk alarm lama yang terjadwal sebelum extra kind ada.
        return if (!kindExtra.isNullOrBlank()) {
            kindExtra == "WAJIB"
        } else {
            reminderId.startsWith("wajib_")
        }
    }
}
