package app.wandice.core

import java.time.LocalTime
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlacePoolTest {
    private val centre = GeoPoint(3.1478, 101.6953)
    private val start = StartPoint(centre)

    private fun place(
        name: String,
        metresNorth: Double = 0.0,
        id: String = "osm:$name",
    ) = Place(id, name, null, Kind.CAFE, GeoPoint(centre.latitude + metresNorth / 111_195, centre.longitude))

    private fun pool(seed: Int = 1) = PlacePool(start, 3_000.0, Random(seed))

    private fun PlacePool.drawAll() = generateSequence { draw()?.place }.toList()

    @Test
    fun `a place beyond the range is never drawn (I-5)`() {
        val pool = pool()
        pool.add((0..100).map { place("p$it", metresNorth = it * 60.0) })
        val drawn = pool.drawAll()
        assertEquals(51, drawn.size)
        assertTrue(drawn.all { start.metresTo(it) <= 3_000 })
    }

    @Test
    fun `every place is drawn once before none is left (I-6)`() {
        val places = (1..50).map { place("p$it", metresNorth = it * 10.0) }
        val pool = pool()
        pool.add(places)
        assertEquals(places.toSet(), pool.drawAll().toSet())
        assertNull(pool.draw())
    }

    @Test
    fun `a place already drawn does not come back when its square is read again`() {
        val pool = pool()
        pool.add(listOf(place("a")))
        pool.draw()
        pool.add(listOf(place("a")))
        assertNull(pool.draw())
    }

    @Test
    fun `one name twice within 60 metres is one place, farther apart it is two`() {
        val pool = pool()
        pool.add(listOf(place("Park", 0.0, "osm:1"), place("park", 50.0, "osm:2"), place("Park", 200.0, "osm:3")))
        assertEquals(setOf("osm:1", "osm:3"), pool.drawAll().map { it.id }.toSet())
    }

    @Test
    fun `it ends differently when nothing was in range and when all were drawn`() {
        val empty = pool()
        empty.add(listOf(place("far", 5_000.0)))
        assertNull(empty.end)
        empty.allRead = true
        assertEquals(Page.NoneInRange("3 公里"), empty.end)
        val some = pool()
        some.add(listOf(place("a")))
        some.allRead = true
        assertEquals(Page.AllSeen, some.end)
    }

    @Test
    fun `every place has the same chance`() {
        val counts = HashMap<String, Int>()
        val random = Random(46)
        repeat(10_000) {
            val pool = PlacePool(start, 3_000.0, random)
            pool.add((1..10).map { place("p$it", it * 100.0) })
            counts.merge(pool.draw()!!.place.name, 1, Int::plus)
        }
        assertEquals(10, counts.size)
        assertTrue(counts.values.all { it in 850..1150 }, "$counts")
    }

    @Test
    fun `distances read as a person would say them`() {
        val spoken = listOf(0.0, 84.0, 996.0, 1_000.0, 1_240.0, 9_940.0, 9_960.0, 49_600.0).map(::distanceInWords)
        assertEquals(listOf("10 米", "80 米", "1 公里", "1 公里", "1.2 公里", "9.9 公里", "10 公里", "50 公里"), spoken)
    }

    @Test
    fun `what the source does not know shows as a dash`() {
        val card = cardFor(Drawn(place("Kopi"), "600 米"), Illustration(Illustration.Set.LUNCH, 1))
        assertEquals("一家咖啡馆", card.introduction)
        assertEquals("600 米 · ★ — · 人均 —", card.facts)
    }

    @Test
    fun `food gets the drawings of the hour, going out always its own, never one twice in a row`() {
        val picker = IllustrationPicker(Random(3))
        val hours = mapOf(8 to Illustration.Set.BREAKFAST, 12 to Illustration.Set.LUNCH, 19 to Illustration.Set.DINNER)
        for ((hour, set) in hours) assertEquals(set, picker.pick(Category.EAT, LocalTime.of(hour, 0)).set)
        val row = List(200) { picker.pick(Category.PLAY, LocalTime.of(8, 0)) }
        assertTrue(row.all { it.set == Illustration.Set.PLAY })
        for ((one, next) in row.zipWithNext()) assertNotEquals(one, next)
        assertEquals(3, row.toSet().size)
    }
}
