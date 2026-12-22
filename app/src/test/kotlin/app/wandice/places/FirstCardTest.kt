package app.wandice.places

import app.wandice.core.BrokenTileException
import app.wandice.core.CardPageState
import app.wandice.core.GeoPoint
import app.wandice.core.Kind
import app.wandice.core.MapSquare
import app.wandice.core.Place
import app.wandice.core.StartPoint
import app.wandice.core.TileAddress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FirstCardTest {
    private val start = StartPoint(GeoPoint(3.1478, 101.6953))
    private val online = MutableStateFlow(true)

    /** Every square holds one café in its middle, unless [answer] says otherwise. */
    private class FakeTiles(
        var reachable: Boolean = true,
        val answer: (nth: Int, square: MapSquare) -> List<Place> = { _, square -> listOf(cafeIn(square)) },
    ) : TileSource {
        val asked = mutableListOf<MapSquare>()
        var addressRequests = 0

        override suspend fun address(): TileAddress {
            addressRequests++
            if (!reachable) throw IOException("no network")
            return checkNotNull(TileAddress.from("""{"tiles":["https://tiles.openfreemap.org/t/{z}/{x}/{y}.pbf"]}"""))
        }

        override suspend fun places(
            address: TileAddress,
            square: MapSquare,
        ): List<Place> {
            asked += square
            return answer(asked.size, square)
        }
    }

    private fun near(tiles: TileSource) = FirstCard(tiles, online, Random(46)).near(start, 3_000.0)

    @Test
    fun `the first card comes from the first four squares`() =
        runTest {
            val tiles = FakeTiles()
            val states = near(tiles).toList()
            assertEquals(CardPageState.Loading, states.first())
            assertIs<CardPageState.Showing>(states.last())
            assertEquals(2, states.size)
            assertEquals(4, tiles.asked.size)
        }

    @Test
    fun `missing and broken squares are skipped`() =
        runTest {
            val tiles =
                FakeTiles { nth, square ->
                    when (nth) {
                        1, 2 -> throw IOException("lost")
                        3 -> throw BrokenTileException(IOException("cut short"))
                        else -> listOf(cafeIn(square))
                    }
                }
            assertIs<CardPageState.Showing>(near(tiles).toList().last())
            assertEquals(4, tiles.asked.size)
        }

    @Test
    fun `when the first four squares are empty the next ones are read`() =
        runTest {
            val tiles = FakeTiles { nth, square -> if (nth <= 4) emptyList() else listOf(cafeIn(square)) }
            assertIs<CardPageState.Showing>(near(tiles).toList().last())
            assertTrue(tiles.asked.size > 4)
        }

    @Test
    fun `without a network it says so, and goes on by itself once connected`() =
        runTest {
            online.value = false
            val tiles = FakeTiles(reachable = false)
            val states = mutableListOf<CardPageState>()
            backgroundScope.launch { near(tiles).collect(states::add) }
            advanceTimeBy(600_000)
            assertEquals(CardPageState.Offline, states.last())
            assertEquals(1, tiles.addressRequests, "it must not keep asking without a network")

            tiles.reachable = true
            online.value = true
            runCurrent()
            assertIs<CardPageState.Showing>(states.last())
        }

    @Test
    fun `with a network but no answer it asks again, less and less often`() =
        runTest {
            val tiles = FakeTiles(reachable = false)
            backgroundScope.launch { near(tiles).collect {} }
            advanceTimeBy(60_000)
            assertEquals(60_000, currentTime)
            assertTrue(tiles.addressRequests in 4..7, "${tiles.addressRequests} requests in a minute")
        }

    private companion object {
        fun cafeIn(square: MapSquare): Place =
            Place("osm:${square.x}/${square.y}", "Kopi ${square.x}/${square.y}", null, Kind.CAFE, near(square))

        /** The point of the square closest to the start, so that it is always in range. */
        fun near(square: MapSquare): GeoPoint {
            val centre = GeoPoint(3.1478, 101.6953)
            val steps = List(21) { it / 20.0 }
            return steps.flatMap { x -> steps.map { y -> square.pointAt(x, y) } }.minBy(centre::metresTo)
        }
    }
}
