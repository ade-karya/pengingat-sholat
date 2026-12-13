package id.attauhid.sholatku.data

/** Tingkat pola getar pengingat yang dipilih pengguna. */
enum class VibrationLevel(val label: String) {
    GENTLE("Lembut"),
    STANDARD("Standar"),
    STRONG("Tegas & panjang"),
}

/**
 * Pola getar notifikasi (mili-detik, diawali jeda 0).
 * Pengingat shalat wajib minimal STANDAR agar mudah terasa di saku;
 * pilihan LEMBUT hanya diterapkan penuh pada pengingat sunnah/persiapan.
 */
object VibrationPatterns {

    private val GENTLE = longArrayOf(0, 100, 250, 100)
    private val STANDARD = longArrayOf(0, 250, 150, 250)
    private val STRONG = longArrayOf(0, 350, 150, 250, 150, 350)

    fun patternFor(level: VibrationLevel, isWajib: Boolean): LongArray = when (level) {
        VibrationLevel.GENTLE -> if (isWajib) STANDARD.copyOf() else GENTLE.copyOf()
        VibrationLevel.STANDARD -> STANDARD.copyOf()
        VibrationLevel.STRONG -> STRONG.copyOf()
    }
}
