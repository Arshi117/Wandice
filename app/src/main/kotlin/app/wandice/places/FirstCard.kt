package app.wandice.places

import app.wandice.core.BrokenTileException
import app.wandice.core.CardPageState
import app.wandice.core.IllustrationPicker
import app.wandice.core.MapSquare
import app.wandice.core.Place
import app.wandice.core.PlacePool
import app.wandice.core.StartPoint
import app.wandice.core.TileAddress
import app.wandice.core.cardFor
import app.wandice.core.loadingOrder
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.io.IOException
import java.time.LocalTime
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

private val SHORTEST_WAIT = 1.seconds
private val LONGEST_WAIT = 30.seconds

/** From a start point to the first card, over a network that may not be there. */
class FirstCard(
    private val source: TileSource,
    /** Whether the phone has a network now, and every change of it. */
    private val online: Flow<Boolean>,
    private val random: Random,
    private val now: () -> LocalTime = LocalTime::now,
) {
    private val illustrations = IllustrationPicker(random)

    fun near(
        start: StartPoint,
        rangeMetres: Double,
    ): Flow<CardPageState> =
        flow {
            emit(CardPageState.Loading)
            var wait = SHORTEST_WAIT
            while (true) {
                val place =
                    try {
                        draw(start, rangeMetres)
                    } catch (_: IOException) {
                        null
                    }
                if (place != null) {
                    emit(CardPageState.Showing(cardFor(place, start, illustrations.pick(place.kind.category, now()))))
                    return@flow
                }
                emit(CardPageState.Offline)
                if (online.first()) {
                    // There is a network but no answer: ask again, less and less often.
                    delay(wait)
                    wait = (wait * 2).coerceAtMost(LONGEST_WAIT)
                } else {
                    online.first { it }
                    wait = SHORTEST_WAIT
                }
            }
        }

    /** A random place from the first group of squares that has one. */
    private suspend fun draw(
        start: StartPoint,
        rangeMetres: Double,
    ): Place? {
        val address = source.address()
        val pool = PlacePool(start, rangeMetres, random)
        for (group in loadingOrder(start.squaresWithin(rangeMetres), random)) {
            coroutineScope { group.map { async { placesOrNone(address, it) } }.awaitAll() }.forEach(pool::add)
            pool.draw()?.let { return it }
        }
        return null
    }

    /** One square that is missing or broken does not stop the others. */
    private suspend fun placesOrNone(
        address: TileAddress,
        square: MapSquare,
    ): List<Place> =
        try {
            source.places(address, square)
        } catch (_: IOException) {
            emptyList()
        } catch (_: BrokenTileException) {
            emptyList()
        }
}
