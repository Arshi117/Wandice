package app.wandice.places

import app.wandice.core.CardPageState
import app.wandice.core.Deck
import app.wandice.core.GeoPoint
import app.wandice.core.Kind
import app.wandice.core.MapSquare
import app.wandice.core.Page
import app.wandice.core.Place
import app.wandice.core.worldCities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
class CardFeedTest {
    private val guilin = GeoPoint(25.2742, 110.2902)
    private val lisbon = GeoPoint(38.708, -9.139)

    private class FakeLocator(
        var allowed: Boolean = true,
        var last: Fix? = null,
        var fixes: Flow<GeoPoint> = flow {},
    ) : Locator {
        override fun allowed() = allowed

        override fun last() = last

        override fun fixes() = fixes
    }

    private class FakeNotice(
        var answered: Boolean,
    ) : LocationNotice {
        override suspend fun wasAnswered() = answered

        override suspend fun markAnswered() {
            answered = true
        }
    }

    /** A grid of cafés in every square, each named after its square. */
    private val asked = mutableListOf<MapSquare>()
    private var reachable = true
    private val tiles =
        object : TileSource {
            override suspend fun places(square: MapSquare): List<Place> {
                asked += square
                if (!reachable) throw IOException("no network")
                return (1..81).map {
                    val at = square.pointAt((it / 9) / 9.0, (it % 9) / 9.0)
                    Place("osm:${square.x}/${square.y}/$it", "${square.x}/${square.y}", null, Kind.CAFE, at)
                }
            }
        }

    private val changes = MutableStateFlow<CardPageState?>(null)
    private val deck = Deck(Random(46), changed = { changes.value = it })
    private val online = MutableStateFlow(true)

    private fun TestScope.feed(
        locator: Locator,
        notice: LocationNotice = FakeNotice(answered = true),
    ): CardFeed {
        val scope: CoroutineScope = backgroundScope
        val nearby = PlaceLoader(tiles, online, Random(46))
        val world = WorldLoader(tiles, online, Random(46))
        return CardFeed(deck, changes, 3_000.0, locator, notice, nearby, world, scope)
    }

    private val facts get() = assertIs<Page.Found>(deck.state.current).card.facts
    private val inWorld get() = worldCities.any { facts.startsWith(it.inWords) }

    private fun columnOf(point: GeoPoint) = ((point.longitude + 180) / 360 * MapSquare.COUNT).toInt()

    private fun isNear(point: GeoPoint): Boolean {
        val column =
            assertIs<Page.Found>(deck.state.current)
                .card.name
                .substringBefore("/")
                .toInt()
        return column in columnOf(point) - 2..columnOf(point) + 2 && !inWorld
    }

    @Test
    fun `the first start asks before anything is loaded`() =
        runTest {
            val feed = feed(FakeLocator(allowed = false), FakeNotice(answered = false))
            feed.refresh()
            advanceTimeBy(60_000)
            assertEquals(Page.AskLocation, deck.state.current)
            assertEquals(0, asked.size)
        }

    @Test
    fun `refused, five swipes show at least three countries, and the question does not come back`() =
        runTest {
            val notice = FakeNotice(answered = false)
            val feed = feed(FakeLocator(allowed = false), notice)
            feed.refresh()
            runCurrent()
            feed.locationAnswered()
            runCurrent()
            val seen =
                List(5) {
                    assertTrue(inWorld, facts)
                    facts.also {
                        deck.next()
                        runCurrent()
                    }
                }
            assertTrue(notice.answered)
            assertEquals(5, seen.toSet().size)
            val countries = worldCities.filter { city -> seen.any { it.startsWith(city.inWords) } }.map { it.country }
            assertTrue(countries.toSet().size >= 3, "$countries")
        }

    @Test
    fun `around the world only a few cards load ahead`() =
        runTest {
            feed(FakeLocator(allowed = false)).refresh()
            advanceTimeBy(600_000)
            assertEquals(4, asked.size)
            deck.next()
            runCurrent()
            assertEquals(5, asked.size)
        }

    @Test
    fun `allowed, a recent position gives a card at once, before the exact one`() =
        runTest {
            val slow = flow { kotlinx.coroutines.delay(20_000).also { emit(guilin) } }
            feed(FakeLocator(last = Fix(guilin, 10.minutes), fixes = slow)).refresh()
            runCurrent()
            assertTrue(isNear(guilin))
        }

    @Test
    fun `an old position waits for the exact one, which wins`() =
        runTest {
            val quick = flow { kotlinx.coroutines.delay(800).also { emit(guilin) } }
            feed(FakeLocator(last = Fix(lisbon, 2.days), fixes = quick)).refresh()
            runCurrent()
            assertEquals(Page.Loading, deck.state.current)
            advanceTimeBy(1_000)
            assertTrue(isNear(guilin))
        }

    @Test
    fun `an old position has to do when no other comes in five seconds`() =
        runTest {
            val never = flow<GeoPoint> { kotlinx.coroutines.delay(30_000) }
            feed(FakeLocator(last = Fix(guilin, 2.days), fixes = never)).refresh()
            advanceTimeBy(5_001)
            assertTrue(isNear(guilin))
        }

    @Test
    fun `allowed but location switched off, it goes around the world, and nearby once found`() =
        runTest {
            val locator = FakeLocator()
            val feed = feed(locator)
            feed.refresh()
            runCurrent()
            assertTrue(inWorld)
            locator.fixes = flow { emit(guilin) }
            feed.refresh()
            runCurrent()
            assertTrue(inWorld, "the card on screen stays")
            deck.next()
            assertTrue(isNear(guilin))
        }

    @Test
    fun `allowed later in the phone's settings, nearby cards come back`() =
        runTest {
            val locator = FakeLocator(allowed = false, fixes = flow { emit(guilin) })
            val feed = feed(locator)
            feed.refresh()
            runCurrent()
            assertTrue(inWorld)
            locator.allowed = true
            feed.refresh()
            runCurrent()
            deck.next()
            assertTrue(isNear(guilin))
        }

    @Test
    fun `coming back to the app at the same spot loads nothing again, somewhere else it does`() =
        runTest {
            val locator = FakeLocator(fixes = flow { emit(guilin) })
            val feed = feed(locator)
            feed.refresh()
            runCurrent()
            val before = asked.size
            locator.fixes = flow { emit(GeoPoint(guilin.latitude + 0.0005, guilin.longitude)) }
            feed.refresh()
            runCurrent()
            assertEquals(before, asked.size)
            locator.fixes = flow { emit(lisbon) }
            feed.refresh()
            runCurrent()
            deck.next()
            assertTrue(isNear(lisbon))
        }

    @Test
    fun `around the world without a network it says so and goes on once connected`() =
        runTest {
            reachable = false
            online.value = false
            feed(FakeLocator(allowed = false)).refresh()
            advanceTimeBy(600_000)
            assertEquals(Page.Offline, deck.state.current)
            assertEquals(1, asked.size)
            reachable = true
            online.value = true
            runCurrent()
            assertTrue(inWorld)
        }
}
