package app.wandice.places

import app.wandice.core.BrokenTileException
import app.wandice.core.Deck
import app.wandice.core.MapSquare
import app.wandice.core.Page
import app.wandice.core.StartPoint
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import java.io.File
import java.io.IOException
import kotlin.io.path.createTempDirectory
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

class OpenFreeMapTest {
    private val build = "https://tiles.openfreemap.org/planet/20261220_080001_pt"
    private val description = """{"tiles":["$build/{z}/{x}/{y}.pbf"]}"""
    private val requests = mutableListOf<HttpRequestData>()

    /** The start point is the middle of the saved Guilin square, so its places are in range. */
    private val square = MapSquare(13211, 7002)
    private val centre = square.pointAt(0.5, 0.5)
    private val tile =
        File(checkNotNull(System.getProperty("wandice.tiles")), "guilin-${square.x}-${square.y}.pbf").readBytes()

    private fun engine(tileAnswer: ByteArray = tile) =
        MockEngine { request ->
            synchronized(requests) { requests += request }
            when {
                request.url.encodedPath == "/planet" -> respond(description)
                request.url.encodedPath.endsWith("/${square.x}/${square.y}.pbf") -> respond(tileAnswer)
                else -> respond(ByteArray(0))
            }
        }

    private fun server(tileAnswer: ByteArray = tile) = OpenFreeMap(engine(tileAnswer))

    @Test
    fun `no request carries the start point, only the squares around it (I-1)`() =
        runTest {
            val start = StartPoint(centre)
            val deck = Deck(Random(46))
            PlaceLoader(server(), flowOf(true), Random(46)).load(start, 3_000.0, deck, flowOf(null))
            assertIs<Page.Found>(deck.state.current)

            assertTrue(requests.size > 1)
            val allowed = Regex("""https://tiles\.openfreemap\.org/planet(/20261220_080001_pt/14/\d+/\d+\.pbf)?""")
            for (request in requests) {
                assertTrue(allowed.matches(request.url.toString()), request.url.toString())
                assertEquals("GET", request.method.value)
                assertEquals(0, request.body.toByteArray().size)
                val sent = request.url.toString() + request.headers.entries()
                for (degrees in listOf(centre.latitude, centre.longitude)) {
                    assertFalse("%.2f".format(degrees) in sent, sent)
                }
            }
        }

    @Test
    fun `a real tile becomes places`() =
        runTest {
            val source = server()
            assertTrue(source.places(square).size > 20)
        }

    @Test
    fun `an answer that is not a tile is refused`() =
        runTest {
            val source = server("<html>busy</html>".toByteArray())
            assertFailsWith<BrokenTileException> { source.places(square) }
        }

    @Test
    fun `an error from the server is a failed request, and does not name the square`() =
        runTest {
            val busy =
                OpenFreeMap(
                    MockEngine {
                        if (it.url.encodedPath ==
                            "/planet"
                        ) {
                            respond(description)
                        } else {
                            respondError(HttpStatusCode.TooManyRequests)
                        }
                    },
                )
            val failure = assertFailsWith<IOException> { busy.places(square) }
            assertFalse(square.x.toString() in failure.message.orEmpty())
        }

    @Test
    fun `four squares at once ask for the address once, also when it fails`() =
        runTest {
            val source = server()
            List(4) { async { source.places(square) } }.awaitAll()
            assertEquals(1, requests.count { it.url.encodedPath == "/planet" })

            var asked = 0
            val down = OpenFreeMap(MockEngine { respondError(HttpStatusCode.BadGateway).also { asked++ } })
            List(4) { async { assertFailsWith<IOException> { down.places(square) } } }.awaitAll()
            assertEquals(1, asked)
        }

    @Test
    fun `a saved square needs no network for seven days, and is then loaded again and deleted`() =
        runTest {
            val folder = createTempDirectory("tiles").toFile()
            var now = 1_800_000_000_000
            val saved = SavedTiles(folder) { now }
            val first = OpenFreeMap(engine(), saved).places(square)
            val offline = OpenFreeMap(MockEngine { throw IOException("no network") }, saved)
            now += 7.days.inWholeMilliseconds
            saved.sweep()
            assertEquals(first, offline.places(square))
            now += 1.hours.inWholeMilliseconds
            assertFailsWith<IOException> { offline.places(square) }
            saved.sweep()
            assertEquals(0, folder.listFiles()!!.size)
            folder.delete()
        }

    @Test
    fun `an answer that is not a tile is not saved`() =
        runTest {
            val folder = createTempDirectory("tiles").toFile()
            val source = OpenFreeMap(engine("<html>busy</html>".toByteArray()), SavedTiles(folder))
            assertFailsWith<BrokenTileException> { source.places(square) }
            assertEquals(0, folder.listFiles()!!.size)
            folder.delete()
        }
}
