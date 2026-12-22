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
import java.io.IOException
import kotlin.random.Random

/** The provider's limit (A-04). */
private const val SQUARES_AT_A_TIME = 4

/** Fills a deck with the places around a start point, over a network that may not be there. */
class PlaceLoader(
    private val source: TileSource,
    private val online: Flow<Boolean>,
    private val random: Random,
) {
    /**
     * Reads the squares in a random order, so the first cards favour no direction. Returns once every square
     * was read; those the network lost are asked for again.
     */
    suspend fun load(
        start: StartPoint,
        rangeMetres: Double,
        deck: Deck,
    ) {
        val pool = PlacePool(start, rangeMetres, random)
        val patience = Patience(online)
        val waiting = ArrayDeque(start.squaresWithin(rangeMetres).shuffled(random))
        deck.drawFrom(pool)
        while (waiting.isNotEmpty()) {
            val group = List(minOf(SQUARES_AT_A_TIME, waiting.size)) { waiting.removeFirst() }
            val answers = coroutineScope { group.map { async { places(it) } }.awaitAll() }
            waiting += group.filterIndexed { i, _ -> answers[i] == null }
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
