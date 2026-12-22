package app.wandice.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TileAddressTest {
    private fun described(address: String) = """{"tilejson":"3.0.0","tiles":["$address"],"maxzoom":14}"""

    @Test
    fun `the current address is filled in with the square`() {
        val address =
            TileAddress.from(
                described("https://tiles.openfreemap.org/planet/20261220_080001_pt/{z}/{x}/{y}.pbf"),
            )
        assertEquals(
            "https://tiles.openfreemap.org/planet/20261220_080001_pt/14/12820/8048.pbf",
            address?.of(MapSquare(12820, 8048)),
        )
    }

    @Test
    fun `an address elsewhere, unencrypted or incomplete is refused`() {
        for (address in listOf(
            "https://example.org/{z}/{x}/{y}.pbf",
            "http://tiles.openfreemap.org/{z}/{x}/{y}.pbf",
            "https://tiles.openfreemap.org/planet",
        )) {
            assertNull(TileAddress.from(described(address)), address)
        }
        assertNull(TileAddress.from("<html>busy</html>"))
    }
}
