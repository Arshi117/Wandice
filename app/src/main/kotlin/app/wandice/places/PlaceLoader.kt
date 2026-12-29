package app.wandice.places

import app.wandice.core.BrokenTileException
import app.wandice.core.Deck
import app.wandice.core.MapSquare
import app.wandice.core.Page
import app.wandice.core.Place
import app.wandice.core.PlacePool
import app.wandice.core.StartPoint
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.io.IOException
import kotlin.random.Random

/** The provider's limit (A-04). */
private const val SQUARES_AT_A_TIME = 4

/** A large range is not read to its end: this many places waiting are enough for now (A-04). */
private const val PLACES_WAITING = 50

/**
 * But at least this many squares are read, about what a range of 5 km has. One square of a dense city holds
 * hundreds of places, and card after card would come from the same few streets.
 */
private const val FEWEST_SQUARES = 24

/** Fills a deck with the places around a start point, over a network that may not be there. */
class PlaceLoader(
    private val source: TileSource,
    private val online: Flow<Boolean>,
    private val random: Random,
) {
    /**
     * Reads the squares in a random order, so the first cards favour no direction; those the network lost are
     * asked for again. Returns once every square was read. In a large range it stops while enough places are
     * waiting, and [changes] says whenever the deck may have used one.
     */
    suspend fun load(
        start: StartPoint,
        rangeMetres: Double,
        deck: Deck,
        changes: Flow<*>,
        keepEndCard: Boolean = false,
    ) {
        val pool = PlacePool(start, rangeMetres, random)
        val patience = Patience(online)
        val waiting = ArrayDeque(start.squaresWithin(rangeMetres).shuffled(random))
        var read = 0
        deck.drawFrom(pool, keepEndCard)
        while (waiting.isNotEmpty()) {
            if (read >= FEWEST_SQUARES) changes.first { pool.size < PLACES_WAITING }
            val group = List(minOf(SQUARES_AT_A_TIME, waiting.size)) { waiting.removeFirst() }
            val answers = coroutineScope { group.map { async { places(it) } }.awaitAll() }
            waiting += group.filterIndexed { i, _ -> answers[i] == null }
            read += answers.count { it != null }
            if (answers.any { it != null }) {
                patience.answered()
                pool.add(answers.filterNotNull().flatten())
                deck.supplied()
            } else {
                deck.waitWith(Page.Offline)
                patience.afterFailure()
            }
        }
        pool.allRead = true
        deck.supplied()
    }

    /** The places in a square: none when the tile is broken, null when the network lost it. */
    private suspend fun places(square: MapSquare): List<Place>? =
        try {
            source.places(square)
        } catch (_: IOException) {
            null
        } catch (_: BrokenTileException) {
            emptyList()
        }
}
