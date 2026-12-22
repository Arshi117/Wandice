package app.wandice.places

import app.wandice.core.BrokenTileException
import app.wandice.core.Deck
import app.wandice.core.MapSquare
import app.wandice.core.Place
import app.wandice.core.StartPoint
import app.wandice.core.TileAddress
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.io.IOException
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

/** The provider's limit (A-04). */
private const val SQUARES_AT_A_TIME = 4

private val SHORTEST_WAIT = 1.seconds
private val LONGEST_WAIT = 30.seconds

/** Fills a deck with the places around a start point, over a network that may not be there. */
class PlaceLoader(
    private val source: TileSource,
    /** Whether the phone has a network now, and every change of it. */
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
        val waiting = ArrayDeque(start.squaresWithin(rangeMetres).shuffled(random))
        var address: TileAddress? = null
        var wait = SHORTEST_WAIT
        while (waiting.isNotEmpty()) {
            val group = List(minOf(SQUARES_AT_A_TIME, waiting.size)) { waiting.removeFirst() }
            val answers =
                try {
                    val current = address ?: source.address().also { address = it }
                    coroutineScope { group.map { async { places(current, it) } }.awaitAll() }
                } catch (_: IOException) {
                    group.map { null }
                }
            waiting += group.filterIndexed { i, _ -> answers[i] == null }
            if (answers.any { it != null }) {
                deck.add(answers.filterNotNull().flatten())
                wait = SHORTEST_WAIT
                continue
            }
            deck.disconnected()
            address = null
            if (online.first()) {
                // There is a network but no answer: ask again, less and less often.
                delay(wait)
                wait = (wait * 2).coerceAtMost(LONGEST_WAIT)
            } else {
                online.first { it }
                wait = SHORTEST_WAIT
            }
        }
        deck.allRead()
    }

    /** The places in a square: none when the tile is broken, null when the network lost it. */
    private suspend fun places(
        address: TileAddress,
        square: MapSquare,
    ): List<Place>? =
        try {
            source.places(address, square)
        } catch (_: IOException) {
            null
        } catch (_: BrokenTileException) {
            emptyList()
        }
}
