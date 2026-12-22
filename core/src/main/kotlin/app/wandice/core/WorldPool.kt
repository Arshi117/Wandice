package app.wandice.core

import kotlin.random.Random

/** Places drawn from random cities, one card a city, so a few swipes cross the world (P-13). */
class WorldPool(
    private val random: Random,
) : Supply {
    private val ready = ArrayDeque<Drawn>()

    /** How many cards can be drawn before the network is needed again. */
    val size: Int get() = ready.size

    fun add(
        city: City,
        places: List<Place>,
    ) {
        if (places.isNotEmpty()) ready += Drawn(places.random(random), city.inWords)
    }

    override fun draw(): Drawn? = ready.removeFirstOrNull()

    /** The world does not run out. */
    override val end: Page? get() = null

    override fun restart(justSeen: Place) = Unit
}
