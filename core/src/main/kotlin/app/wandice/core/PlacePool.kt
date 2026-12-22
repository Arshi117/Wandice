package app.wandice.core

import kotlin.random.Random

/** Two records of one name this close are one place mapped twice, for example a park and its gate (WD-36). */
private const val SAME_PLACE_METRES = 60.0

/** How many squares load at a time: the provider's limit (A-04). */
private const val SQUARES_AT_A_TIME = 4

/** The squares of the range in a random order, in the groups they load in, so no direction is favoured. */
fun loadingOrder(
    squares: List<MapSquare>,
    random: Random,
): List<List<MapSquare>> = squares.shuffled(random).chunked(SQUARES_AT_A_TIME)

/**
 * The places a card can be drawn from. Every place in it has the same chance: nothing here knows
 * which ones are popular (A-04).
 */
class PlacePool(
    private val start: StartPoint,
    private val rangeMetres: Double,
    private val random: Random,
) {
    private val byName = HashMap<String, MutableList<Place>>()
    private val unseen = mutableListOf<Place>()

    val size: Int get() = unseen.size

    /** Keeps the places in range that are not here yet. */
    fun add(places: List<Place>) {
        for (place in places) {
            if (start.metresTo(place) > rangeMetres) continue
            val namesakes = byName.getOrPut(place.name.lowercase()) { mutableListOf() }
            if (namesakes.any {
                    it.id == place.id || it.location.metresTo(
                        place.location,
                    ) <= SAME_PLACE_METRES
                }
            ) {
                continue
            }
            namesakes += place
            unseen += place
        }
    }

    /** Takes one place out at random, or null when none is left. */
    fun draw(): Place? {
        if (unseen.isEmpty()) return null
        val index = random.nextInt(unseen.size)
        val place = unseen[index]
        unseen[index] = unseen.last()
        unseen.removeAt(unseen.lastIndex)
        return place
    }
}
