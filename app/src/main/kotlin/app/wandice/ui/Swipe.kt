package app.wandice.ui

import kotlin.math.abs

enum class Swipe { NEXT, BACK }

/**
 * What a drag that just ended means: a card goes when it was pulled far enough, however slowly, or flicked,
 * however short; otherwise it springs back. Lengths in dp, to the right positive.
 */
fun swipeFrom(
    distance: Float,
    speedPerSecond: Float,
    cardWidth: Float,
): Swipe? {
    val direction = if (distance < 0) -1 else 1
    val pulled = abs(distance)
    // Positive when the finger was still moving outward as it left the screen.
    val outward = speedPerSecond * direction
    val goes =
        when {
            outward <= -FLICK_SPEED -> false
            outward >= FLICK_SPEED -> pulled >= SHORTEST_FLICK
            else -> pulled >= cardWidth / 4
        }
    return if (!goes) {
        null
    } else if (direction < 0) {
        Swipe.NEXT
    } else {
        Swipe.BACK
    }
}

private const val FLICK_SPEED = 500f
private const val SHORTEST_FLICK = 16f

/** How far a card that cannot go gives under the finger: less and less, never more than [LARGEST_GIVE]. */
fun give(distance: Float): Float = distance * LARGEST_GIVE / (LARGEST_GIVE + abs(distance))

private const val LARGEST_GIVE = 48f
