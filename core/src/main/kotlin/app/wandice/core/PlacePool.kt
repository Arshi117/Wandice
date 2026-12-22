package app.wandice.core

import kotlin.random.Random

/** Two records of one name this close are one place mapped twice, for example a park and its gate (WD-36). */
private const val SAME_PLACE_METRES = 60.0

/**
 * The places a card can be drawn from. Every place in it has the same chance: nothing here knows
 * which ones are popular (A-04).
 */
class PlacePool(
    private val start: StartPoint,
    private val rangeMetres: Double,
    private val random: Random,
) : Supply {
    private val byName = HashMap<String, MutableList<Place>>()
    private val unseen = mutableListOf<Place>()
    private var notNext: Place? = null

    val size: Int get() = unseen.size

    /** Set once every map square in range was read. */
    var allRead = false

    override val end: Page?
        get() =
            when {
                !allRead -> null
                byName.isEmpty() -> Page.NoneInRange(distanceInWords(rangeMetres))
                else -> Page.AllSeen
            }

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
    override fun draw(): Drawn? {
        if (unseen.isEmpty()) return null
        var index = random.nextInt(unseen.size)
        if (unseen[index] == notNext) index = (index + 1) % unseen.size
        notNext = null
        val place = unseen[index]
        unseen[index] = unseen.last()
        unseen.removeAt(unseen.lastIndex)
        return Drawn(place, distanceInWords(start.metresTo(place)))
    }

    override fun restart(justSeen: Place) {
        unseen.clear()
        byName.values.forEach(unseen::addAll)
        notNext = justSeen
    }
}
