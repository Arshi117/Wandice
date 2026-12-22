package app.wandice.core

import java.time.LocalTime
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class DeckTest {
    private val centre = GeoPoint(3.1478, 101.6953)

    private fun deck(
        places: Int,
        allRead: Boolean = true,
        seed: Int = 46,
    ) = Deck(StartPoint(centre), 3_000.0, Random(seed), { LocalTime.NOON }).apply {
        add(places(1..places))
        if (allRead) allRead()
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
        val deck = deck(1, allRead = false)
        deck.next()
        assertEquals(Page.Loading, deck.state.current)
        deck.disconnected()
        assertEquals(Page.Offline, deck.state.current)
        assertEquals("p1", deck.state.previous.name)
        deck.add(places(2..2))
        assertEquals("p2", deck.state.current.name)
        deck.allRead()
        assertEquals(Page.AllSeen, deck.state.next)
    }

    @Test
    fun `the same card is not redrawn when more places arrive`() {
        val deck = deck(5, allRead = false)
        val before = deck.state
        deck.add(places(6..200))
        assertEquals(before, deck.state)
    }
}
