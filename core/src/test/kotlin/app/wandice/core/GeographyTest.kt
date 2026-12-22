package app.wandice.core

import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GeographyTest {
    private val kualaLumpur = GeoPoint(3.1478, 101.6953)

    private fun placeAt(point: GeoPoint) = Place("osm:1", "Somewhere", null, Kind.CAFE, point)

    @Test
    fun `distances agree with the map`() {
        // Kuala Lumpur to Singapore, city centres: about 316 km.
        val metres = kualaLumpur.metresTo(GeoPoint(1.2897, 103.8501))
        assertTrue(abs(metres - 316_000) < 3_000, "$metres")
    }

    @Test
    fun `the start point does not give its position away when printed`() {
        val printed = StartPoint(kualaLumpur).toString()
        assertFalse("3.1" in printed || "101" in printed)
    }

    @Test
    fun `the squares of a range cover every point in it`() {
        val random = Random(46)
        for (point in listOf(kualaLumpur, GeoPoint(64.1466, -21.9426), GeoPoint(-16.8, 179.99), GeoPoint(0.0, 0.0))) {
            val start = StartPoint(point)
            val squares = start.squaresWithin(3_000.0)
            repeat(500) {
                val x = Math.floorMod(MapSquare.column(point.longitude) + random.nextInt(-4, 5), MapSquare.COUNT)
                val square = MapSquare(x, MapSquare.row(point.latitude) + random.nextInt(-4, 5))
                val there = square.pointAt(random.nextDouble(), random.nextDouble())
                if (start.metresTo(placeAt(there)) <=
                    3_000
                ) {
                    assertTrue(square in squares, "$square is missing around $point")
                }
            }
        }
    }

    @Test
    fun `three kilometres around Kuala Lumpur is at most nine squares`() {
        assertTrue(StartPoint(kualaLumpur).squaresWithin(3_000.0).size in 5..9)
    }

    @Test
    fun `squares load in random groups of four, each once`() {
        val squares = StartPoint(kualaLumpur).squaresWithin(3_000.0)
        val order = loadingOrder(squares, Random(1))
        assertEquals(squares.toSet(), order.flatten().toSet())
        assertEquals(squares.size, order.flatten().size)
        assertTrue(order.all { it.size <= 4 } && order.first().size == 4)
        assertTrue((2..20).any { loadingOrder(squares, Random(it)) != order })
    }
}
