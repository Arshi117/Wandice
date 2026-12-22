package app.wandice.places

import app.wandice.core.BrokenTileException
import app.wandice.core.City
import app.wandice.core.Deck
import app.wandice.core.Page
import app.wandice.core.Place
import app.wandice.core.WorldPool
import app.wandice.core.squaresOf
import app.wandice.core.worldCities
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.io.IOException
import kotlin.random.Random

/** Cards kept ready beyond the one beneath the current card; each costs one map tile, about half a megabyte. */
private const val CARDS_AHEAD = 2

/** Fills a deck with places from cities around the world, one card a city (P-13). */
class WorldLoader(
    private val source: TileSource,
    private val online: Flow<Boolean>,
    private val random: Random,
) {
    /** Goes on until cancelled. [changes] says whenever the deck may have used a card. */
    suspend fun load(
        deck: Deck,
        changes: Flow<*>,
    ) {
        val pool = WorldPool(random)
        val patience = Patience(online)
        val cities = ArrayDeque<City>()
        deck.drawFrom(pool)
        while (true) {
            changes.first { pool.size < CARDS_AHEAD }
            // Every city comes once before any comes again.
            if (cities.isEmpty()) cities += worldCities.shuffled(random)
            try {
                pool.add(cities.first(), placesIn(cities.first()))
                cities.removeFirst()
                patience.answered()
                deck.supplied()
            } catch (_: IOException) {
                deck.waitWith(Page.Offline)
                patience.afterFailure()
            }
        }
    }

    /** The places in one square of the city's centre, whichever comes first that has any. */
    private suspend fun placesIn(city: City): List<Place> {
        for (square in squaresOf(city).shuffled(random)) {
            val places =
                try {
                    source.places(square)
                } catch (_: BrokenTileException) {
                    continue
                }
            if (places.isNotEmpty()) return places
        }
        return emptyList()
    }
}
