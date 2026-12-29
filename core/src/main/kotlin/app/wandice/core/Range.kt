package app.wandice.core

import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/** How far from the start point a card may lie, and where that is on the slider (P-09). */
object Range {
    const val SHORTEST = 500.0
    const val LONGEST = 50_000.0
    const val DEFAULT = 3_000.0

    /** A place on the slider, from 0 to 1. Each doubling takes the same length, so short distances get more. */
    fun fractionOf(metres: Double): Float = (ln(metres / SHORTEST) / ln(LONGEST / SHORTEST)).toFloat().coerceIn(0f, 1f)

    /** The distance there: in steps of 0.1 km below 10 km and whole km above. */
    fun at(fraction: Float): Double {
        val metres = SHORTEST * (LONGEST / SHORTEST).pow(fraction.coerceIn(0f, 1f).toDouble())
        val step = if (metres < 9_950) 100 else 1_000
        return (metres / step).roundToInt() * step.toDouble()
    }

    /** "3 km", "3.2 km", as the band shows it. */
    fun inWords(metres: Double): String = String.format(Locale.ROOT, "%.1f", metres / 1000).removeSuffix(".0") + " km"

    /** The ticks felt between two distances: every km up to 10, every 5 km beyond, and firmer at either end. */
    fun tick(
        from: Double,
        to: Double,
    ): Tick? =
        when {
            from == to -> null
            to == SHORTEST || to == LONGEST -> Tick.END
            marksUpTo(from) != marksUpTo(to) -> Tick.STEP
            else -> null
        }

    private fun marksUpTo(metres: Double): Int {
        val km = (metres / 1000).toInt()
        return if (km < 10) km else 10 + (km - 10) / 5
    }
}

enum class Tick { STEP, END }
