package id.attauhid.sholatku.data

/** Keadaan penghitung tasbih: hitungan putaran berjalan & jumlah putaran selesai. */
data class TasbihState(val count: Int = 0, val rounds: Int = 0)

/** Aturan murni penghitung tasbih digital (ketuk, koreksi, target). */
object TasbihRules {

    /**
     * Satu ketukan. Mengembalikan keadaan baru dan `true` bila ketukan ini
     * menyelesaikan satu putaran (hitungan kembali ke 0, putaran bertambah).
     */
    fun tap(state: TasbihState, target: Int): Pair<TasbihState, Boolean> {
        val t = target.coerceAtLeast(1)
        val next = state.count + 1
        return if (next >= t) {
            TasbihState(count = 0, rounds = state.rounds + 1) to true
        } else {
            state.copy(count = next) to false
        }
    }

    fun decrement(state: TasbihState): TasbihState =
        state.copy(count = (state.count - 1).coerceAtLeast(0))
}
