package app.wandice.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RangeTest {
    /** Every distance the slider can stop at. */
    private val stops = (5..99).map { it * 100.0 } + (10..50).map { it * 1000.0 }

    @Test
    fun `every distance comes back from its place on the slider`() {
        assertEquals(stops, stops.map { Range.at(Range.fractionOf(it)) })
    }

    @Test
    fun `along the slider come exactly these distances, in order`() {
        assertEquals(stops, (0..20_000).map { Range.at(it / 20_000f) }.distinct())
    }

    @Test
    fun `it sits where the artboards have it, with most of the slider for short distances`() {
        assertEquals(0.389f, Range.fractionOf(3_000.0), 0.001f)
        assertEquals(0.403f, Range.fractionOf(3_200.0), 0.001f)
        assertTrue(Range.fractionOf(10_000.0) > 0.6f)
    }

    @Test
    fun `a finger beyond the ends stays at the ends`() {
        assertEquals(500.0, Range.at(-1f))
        assertEquals(50_000.0, Range.at(2f))
    }

    @Test
    fun `it reads short`() {
        assertEquals(listOf("0.5 km", "3 km", "3.2 km", "50 km"), listOf(500.0, 3e3, 3.2e3, 5e4).map(Range::inWords))
    }

    @Test
    fun `it ticks at every km up to ten, every five beyond, and firmer at the ends (D-14)`() {
        val up = stops.zipWithNext().filter { (a, b) -> Range.tick(a, b) == Tick.STEP }.map { it.second / 1000 }
        assertEquals((1..10).map { it.toDouble() } + listOf(15.0, 20.0, 25.0, 30.0, 35.0, 40.0, 45.0), up)
        assertEquals(Tick.END, Range.tick(49_000.0, 50_000.0))
        assertEquals(Tick.END, Range.tick(600.0, 500.0))
        assertNull(Range.tick(50_000.0, 50_000.0))
        assertNull(Range.tick(3_100.0, 3_200.0))
    }
}
