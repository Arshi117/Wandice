package app.wandice.core

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TileReaderTest {
    private val square = MapSquare(12820, 8048)

    private fun read(tile: TileBuilder) = readPlaces(square, tile.build())

    private fun samples(): List<Pair<MapSquare, ByteArray>> =
        File(checkNotNull(System.getProperty("wandice.tiles")))
            .listFiles { file -> file.extension == "pbf" }!!
            .map { file ->
                val (x, y) =
                    file.nameWithoutExtension
                        .split("-")
                        .takeLast(2)
                        .map(String::toInt)
                MapSquare(x, y) to file.readBytes()
            }

    @Test
    fun `real tiles give named places of our kinds, inside their own square`() {
        assertEquals(3, samples().size)
        for ((square, tile) in samples()) {
            val places = readPlaces(square, tile)
            assertTrue(places.size > 20, "only ${places.size} places in $square")
            assertTrue(
                places.any { it.kind.category == Category.EAT } && places.any { it.kind.category == Category.PLAY },
            )
            assertEquals(places.size, places.map { it.id }.toSet().size)
            for (place in places) {
                assertTrue(place.name.isNotBlank())
                assertTrue(square.nearestTo(place.location).metresTo(place.location) < 1.0)
            }
        }
    }

    @Test
    fun `places without a name, of other kinds and of worship are left out`() {
        val tile =
            TileBuilder()
                .place("subclass" to "cafe", "name" to "Kopi")
                .place("subclass" to "cafe")
                .place("subclass" to "cafe", "name" to "  ")
                .place("subclass" to "bank", "name" to "Bank")
                .place("class" to "place_of_worship", "subclass" to "buddhist", "name" to "Temple")
        assertEquals(listOf("Kopi"), read(tile).map { it.name })
    }

    @Test
    fun `homes recorded as a garden are left out, a restaurant with such a name stays`() {
        val tile =
            TileBuilder()
                .place("subclass" to "garden", "name" to "Vista Residences")
                .place("subclass" to "restaurant", "name" to "The Residence Grill")
        assertEquals(listOf("The Residence Grill"), read(tile).map { it.name })
    }

    @Test
    fun `the Chinese name is kept only when it adds something, simplified first`() {
        val tile =
            TileBuilder()
                .place("subclass" to "park", "name" to "KLCC Park", "name:zh" to "城中城公園", "name:zh-Hans" to "城中城公园")
                .place("subclass" to "park", "name" to "七星公园 Seven Star Park", "name:zh" to "七星公园")
                .place("subclass" to "park", "name" to "Taman")
        assertEquals(listOf("城中城公园", null, null), read(tile).map { it.chineseName })
    }

    @Test
    fun `a place in the overlap belongs to the neighbouring square`() {
        val tile =
            TileBuilder()
                .place("subclass" to "bar", "name" to "Outside", x = -10)
                .place("subclass" to "bar", "name" to "Also outside", y = 4096)
                .place("subclass" to "bar", "name" to "Inside", x = 0, y = 4095)
        assertEquals(listOf("Inside"), read(tile).map { it.name })
    }

    @Test
    fun `a record that points at words the tile does not have is dropped, the others stay`() {
        val tile =
            TileBuilder()
                .place(extraTags = listOf(70, 80))
                .place("subclass" to "pub", extraTags = listOf(0))
                .place("subclass" to "pub", "name" to "Good")
        assertEquals(listOf("Good"), read(tile).map { it.name })
    }

    @Test
    fun `names are plain text on one line, and absurdly long ones are dropped`() {
        val tile =
            TileBuilder()
                .place("subclass" to "cafe", "name" to "Two\nlines\u202E\t here")
                .place("subclass" to "cafe", "name" to "x".repeat(201))
        assertEquals(listOf("Two lines here"), read(tile).map { it.name })
    }

    @Test
    fun `a tile cut short is refused`() {
        val whole = TileBuilder().place("subclass" to "cafe", "name" to "Kopi").build()
        assertFailsWith<BrokenTileException> { readPlaces(square, whole.copyOf(whole.size - 5)) }
        assertFailsWith<BrokenTileException> { readPlaces(square, "<html>not a tile</html>".toByteArray()) }
    }

    @Test
    fun `an empty tile and other layers hold no places`() {
        assertEquals(emptyList(), readPlaces(square, ByteArray(0)))
        assertEquals(emptyList(), read(TileBuilder("transportation").place("subclass" to "cafe", "name" to "Kopi")))
        assertNull(Kind.of("muslim"))
    }
}
