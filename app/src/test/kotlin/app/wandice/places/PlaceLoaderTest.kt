package app.wandice.places

import app.wandice.core.BrokenTileException
import app.wandice.core.CardPageState
import app.wandice.core.Deck
import app.wandice.core.GeoPoint
import app.wandice.core.Kind
import app.wandice.core.MapSquare
import app.wandice.core.Page
import app.wandice.core.Place
import app.wandice.core.StartPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
class PlaceLoaderTest {
    private val start = StartPoint(GeoPoint(3.1478, 101.6953))
    private val online = MutableStateFlow(true)

    /** Every square holds one café in its middle, unless [answer] says otherwise. */
    private class FakeTiles(
        var reachable: Boolean = true,
        val answer: (nth: Int, square: MapSquare) -> List<Place> = { _, square -> listOf(cafeIn(square)) },
    ) : TileSource {
        val asked = mutableListOf<MapSquare>()

        override suspend fun places(square: MapSquare): List<Place> {
            asked += square
            if (!reachable) throw IOException("no network")
            return answer(asked.size, square)
        }
    }

    private val states = mutableListOf<CardPageState>()
    private val changes = MutableStateFlow<CardPageState?>(null)
    private val deck =
        Deck(
            Random(46),
            changed = {
                states += it
                changes.value = it
            },
        )

    private suspend fun load(tiles: TileSource) =
        PlaceLoader(tiles, online, Random(46)).load(start, 3_000.0, deck, changes)

    private val squares = start.squaresWithin(3_000.0)

    @Test
    fun `the first card comes after four squares, the others follow behind it`() =
        runTest {
            var askedAtFirstCard = 0
            lateinit var tiles: FakeTiles
            tiles =
                FakeTiles { _, square ->
                    if (states.any { it.current is Page.Found } &&
                        askedAtFirstCard == 0
                    ) {
                        askedAtFirstCard = tiles.asked.size - 1
                    }
                    listOf(cafeIn(square))
                }
            load(tiles)
            assertEquals(4, askedAtFirstCard)
            assertEquals(squares.toSet(), tiles.asked.toSet())
            assertEquals(squares.size, tiles.asked.size)
        }

    @Test
    fun `squares are read in another order each time`() =
        runTest {
            val orders =
                (1..5).map { seed ->
                    FakeTiles()
                        .also {
                            PlaceLoader(
                                it,
                                online,
                                Random(seed),
                            ).load(start, 3_000.0, deck, changes)
                        }.asked
                        .toList()
                }
            assertTrue(orders.toSet().size > 1)
        }

    @Test
    fun `a broken square is skipped, a lost one is asked for again`() =
        runTest {
            val tiles =
                FakeTiles { nth, square ->
                    when (nth) {
                        1 -> throw IOException("lost")
                        2 -> throw BrokenTileException(IOException("cut short"))
                        else -> listOf(cafeIn(square))
                    }
                }
            load(tiles)
            assertEquals(squares.size + 1, tiles.asked.size)
            assertEquals(2, tiles.asked.count { it == tiles.asked.first() })
            assertTrue(states.none { it.current == Page.Offline })
            assertEquals(squares.size - 1, cardsToTheEnd())
        }

    @Test
    fun `without a network it says so, and goes on by itself once connected`() =
        runTest {
            online.value = false
            val tiles = FakeTiles(reachable = false)
            backgroundScope.launch { load(tiles) }
            advanceTimeBy(600_000)
            assertEquals(Page.Offline, deck.state.current)
            assertEquals(4, tiles.asked.size, "it must not keep asking without a network")

            tiles.reachable = true
            online.value = true
            runCurrent()
            assertIs<Page.Found>(deck.state.current)
            assertEquals(squares.size, cardsToTheEnd())
        }

    @Test
    fun `with a network but no answer it asks again, less and less often`() =
        runTest {
            val tiles = FakeTiles(reachable = false)
            backgroundScope.launch { load(tiles) }
            advanceTimeBy(60_000)
            assertEquals(60_000, currentTime)
            assertTrue(tiles.asked.size / 4 in 4..7, "${tiles.asked.size} requests in a minute")
        }

    @Test
    fun `a large range stops at fifty places waiting, and goes on when the cards use them up`() =
        runTest {
            val tiles = FakeTiles()
            val loader = PlaceLoader(tiles, online, Random(46))
            backgroundScope.launch { loader.load(start, 50_000.0, deck, changes) }
            runCurrent()
            val before = tiles.asked.size
            assertTrue(before in 50..56, "$before squares")
            repeat(10) {
                deck.next()
                runCurrent()
            }
            assertTrue(tiles.asked.size - before in 8..12, "${tiles.asked.size - before} squares for ten cards")
        }

    @Test
    fun `where places are dense a large range still reads several squares, for cards from different parts`() =
        runTest {
            val tiles =
                FakeTiles {
                    _,
                    square,
                    ->
                    List(100) { cafeIn(square).copy(id = "$square $it", name = "$it $square") }
                }
            val loader = PlaceLoader(tiles, online, Random(46))
            backgroundScope.launch { loader.load(start, 50_000.0, deck, changes) }
            runCurrent()
            assertEquals(24, tiles.asked.size)
            assertIs<Page.Found>(deck.state.current)
        }

    /** Swipes up to the end card. */
    private fun cardsToTheEnd(): Int =
        generateSequence { deck.state.takeIf { it.current is Page.Found }?.also { deck.next() } }.count()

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
