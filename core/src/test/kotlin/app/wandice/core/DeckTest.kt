package app.wandice.core

import java.time.LocalTime
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeckTest {
    private val centre = GeoPoint(3.1478, 101.6953)

    private fun deck(
        places: Int,
        allRead: Boolean = true,
        seed: Int = 46,
    ) = Deck(Random(seed), { LocalTime.NOON }).apply { drawFrom(pool(1..places, allRead, seed)) }

    private fun pool(
        numbers: IntRange,
        allRead: Boolean = true,
        seed: Int = 46,
    ) = PlacePool(StartPoint(centre), 3_000.0, Random(seed)).also {
        it.add(places(numbers))
        it.allRead = allRead
    }

    private fun places(numbers: IntRange) =
        numbers.map {
            Place("osm:$it", "p$it", null, Kind.CAFE, GeoPoint(centre.latitude + it / 111_195.0, centre.longitude))
        }

    private val Page?.name get() = assertIs<Page.Found>(this).card.name

    /** Swipes left up to the end card and returns the names passed. */
    private fun Deck.toTheEnd() =
        buildList {
            while (state.current is Page.Found) {
                add(state.current.name)
                next()
            }
        }

    @Test
    fun `ten swipes left and ten right show the same cards in reverse`() {
        val deck = deck(50)
        val there = List(10) { deck.next().let { deck.state.current } }
        val back = List(10) { deck.state.current.also { deck.back() } }
        assertEquals(there.reversed(), back)
        assertEquals(0, deck.state.index)
    }

    @Test
    fun `the card beneath is the one that comes`() {
        val deck = deck(50)
        repeat(20) {
            val (before, beneath) = deck.state.let { it.current to it.next }
            deck.next()
            assertEquals(beneath, deck.state.current)
            assertEquals(before, deck.state.previous)
        }
    }

    @Test
    fun `the first card has nothing before it`() {
        val deck = deck(5)
        val first = deck.state
        assertNull(first.previous)
        deck.back()
        assertEquals(first, deck.state)
    }

    @Test
    fun `every place comes once, then the end card, and nothing beyond it (I-6)`() {
        val deck = deck(12)
        assertEquals((1..12).map { "p$it" }.toSet(), deck.toTheEnd().also { assertEquals(12, it.size) }.toSet())
        val end = deck.state
        assertEquals(Page.AllSeen, end.current)
        assertNull(end.next)
        deck.next()
        assertEquals(end, deck.state)
    }

    @Test
    fun `going back from the end card and forward again repeats the same cards`() {
        val deck = deck(3)
        val names = deck.toTheEnd()
        repeat(3) { deck.back() }
        assertEquals(names, deck.toTheEnd())
        assertEquals(Page.AllSeen, deck.state.current)
    }

    @Test
    fun `starting over shows every place again, in a new order, with the old cards still behind`() {
        val deck = deck(12)
        val first = deck.toTheEnd()
        deck.restart()
        assertEquals(first.last(), deck.state.previous.name)
        val second = deck.toTheEnd()
        assertEquals(first.toSet(), second.toSet())
        assertEquals(12, second.size)
        assertNotEquals(first, second)
    }

    @Test
    fun `starting over never begins with the place just seen, unless it is the only one`() {
        for (seed in 1..200) {
            val deck = deck(2, seed = seed)
            val last = deck.toTheEnd().last()
            deck.restart()
            assertNotEquals(last, deck.state.current.name)
        }
        val alone = deck(1)
        alone.toTheEnd()
        alone.restart()
        assertEquals("p1", alone.state.current.name)
    }

    @Test
    fun `starting over does nothing before the end`() {
        val deck = deck(5)
        val before = deck.state
        deck.restart()
        assertEquals(before, deck.state)
    }

    @Test
    fun `when squares are still coming it waits instead of saying all were seen`() {
        val pool = pool(1..1, allRead = false)
        val deck = Deck(Random(46)).apply { drawFrom(pool) }
        deck.next()
        assertEquals(Page.Loading, deck.state.current)
        deck.waitWith(Page.Offline)
        assertEquals(Page.Offline, deck.state.current)
        assertEquals("p1", deck.state.previous.name)
        pool.add(places(2..2))
        deck.supplied()
        assertEquals("p2", deck.state.current.name)
        pool.allRead = true
        deck.supplied()
        assertEquals(Page.AllSeen, deck.state.next)
    }

    @Test
    fun `the same card is not redrawn when more places arrive`() {
        val pool = pool(1..5, allRead = false)
        val deck = Deck(Random(46)).apply { drawFrom(pool) }
        val before = deck.state
        pool.add(places(6..200))
        deck.supplied()
        assertEquals(before, deck.state)
    }

    @Test
    fun `a new start point counts from the next card, and the card on screen stays (P-08)`() {
        val deck = deck(20)
        repeat(3) { deck.next() }
        val before = deck.state
        deck.drawFrom(pool(101..120))
        assertEquals(before.current, deck.state.current)
        assertEquals(before.previous, deck.state.previous)
        val then = deck.toTheEnd().drop(1)
        assertEquals((101..120).map { "p$it" }.toSet(), then.toSet())
    }

    @Test
    fun `places seen from the last start point do not come again from the new one (I-6)`() {
        val deck = deck(20)
        val seen =
            List(5) {
                deck.state.current.name
                    .also { deck.next() }
            } + deck.state.current.name
        deck.drawFrom(pool(1..20))
        val then = deck.toTheEnd().drop(1)
        assertEquals((1..20).map { "p$it" }.toSet() - seen.toSet(), then.toSet())
        assertEquals(14, then.size)
        deck.restart()
        assertEquals(20, deck.toTheEnd().size)
    }

    @Test
    fun `before there is anywhere to draw from it shows what it is told`() {
        val deck = Deck(Random(46))
        assertEquals(Page.Loading, deck.state.current)
        deck.waitWith(Page.AskLocation)
        assertEquals(CardPageState(0, Page.AskLocation, null, null), deck.state)
        deck.drawFrom(pool(1..3))
        assertIs<Page.Found>(deck.state.current)
    }

    @Test
    fun `with nothing in range it says so, and a card before it can still be reached`() {
        val deck = deck(3)
        deck.drawFrom(pool(1..0))
        assertEquals(Page.NoneInRange("3 公里"), deck.state.next)
        deck.next()
        assertNull(deck.state.next)
        assertIs<Page.Found>(deck.state.previous)
    }

    @Test
    fun `a new distance on an end card counts from the next swipe, and the end card is then gone (P-20)`() {
        for (end in listOf(deck(0), deck(3).also { it.toTheEnd() })) {
            val before = end.state
            assertNull(before.next)
            end.drawFrom(pool(101..120), keepEndCard = true)
            end.drawFrom(pool(11..20), keepEndCard = true)
            assertEquals(before.current, end.state.current)
            assertEquals(before.previous, end.state.previous)
            val beneath = end.state.next
            end.next()
            assertEquals(beneath, end.state.current)
            assertEquals(before.previous, end.state.previous)
            assertEquals((11..20).map { "p$it" }.toSet(), end.toTheEnd().toSet())
        }
    }

    @Test
    fun `a new start point replaces an end card at once, also one kept for a new distance`() {
        val deck = deck(0)
        deck.drawFrom(pool(101..120), keepEndCard = true)
        assertIs<Page.NoneInRange>(deck.state.current)
        deck.drawFrom(pool(11..20))
        assertEquals((11..20).map { "p$it" }.toSet(), deck.toTheEnd().toSet())
        deck.drawFrom(pool(101..120))
        assertIs<Page.Found>(deck.state.current)
    }

    @Test
    fun `back from an end card with a new distance, and forward to the new cards`() {
        val deck = deck(3)
        val last = deck.toTheEnd().last()
        deck.drawFrom(pool(1..5), keepEndCard = true)
        deck.back()
        assertEquals(last, deck.state.current.name)
        assertEquals(setOf(last, "p4", "p5"), deck.toTheEnd().toSet())
    }

    @Test
    fun `starting over from an end card with a new distance shuffles that whole range`() {
        val deck = deck(3)
        deck.toTheEnd()
        deck.drawFrom(pool(1..5), keepEndCard = true)
        deck.restart()
        assertEquals((1..5).map { "p$it" }.toSet(), deck.toTheEnd().also { assertEquals(5, it.size) }.toSet())
    }

    @Test
    fun `around the world each card names its city instead of a distance (P-13)`() {
        val pool = WorldPool(Random(46))
        pool.add(City("吉隆坡", "马来西亚", 3.1478, 101.6953), places(1..9))
        pool.add(City("空城", "无", 0.0, 0.0), emptyList())
        pool.add(City("新加坡", "新加坡", 1.2897, 103.8501), places(11..19))
        val deck = Deck(Random(46)).apply { drawFrom(pool) }
        assertEquals("吉隆坡 · 马来西亚 · ★ — · 人均 —", assertIs<Page.Found>(deck.state.current).card.facts)
        deck.next()
        assertEquals("新加坡 · ★ — · 人均 —", assertIs<Page.Found>(deck.state.current).card.facts)
        deck.next()
        assertEquals(Page.Loading, deck.state.current)
    }

    @Test
    fun `the cities are many, each once, in many countries`() {
        assertTrue(worldCities.size >= 100)
        assertEquals(worldCities.size, worldCities.map { it.name }.toSet().size)
        assertTrue(worldCities.map { it.country }.toSet().size >= 50)
    }
}
