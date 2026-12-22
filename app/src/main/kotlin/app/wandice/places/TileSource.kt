package app.wandice.places

import app.wandice.core.BrokenTileException
import app.wandice.core.MapSquare
import app.wandice.core.Place
import app.wandice.core.TileAddress
import app.wandice.core.readPlaces
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsBytes
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException

/** Where places come from. Tests use a fake, so they never reach the public server. */
interface TileSource {
    /**
     * @throws IOException when the server cannot be reached
     * @throws BrokenTileException when what it sent is not a tile
     */
    suspend fun places(square: MapSquare): List<Place>
}

class OpenFreeMap(
    engine: HttpClientEngine,
    /** Keeps the tiles for next time, or null when they are not worth keeping. */
    private val saved: SavedTiles? = null,
) : TileSource {
    private val client =
        HttpClient(engine) {
            install(UserAgent) { agent = "Wandice" }
            install(HttpTimeout) {
                connectTimeoutMillis = 5_000
                requestTimeoutMillis = 15_000
            }
        }

    private val asking = Mutex()
    private var known: TileAddress? = null
    private var failures = 0

    override suspend fun places(square: MapSquare): List<Place> {
        saved?.read(square)?.let { return parse(square, it) }
        val tile =
            try {
                fetch(address().of(square)).bodyAsBytes()
            } catch (e: IOException) {
                // The address changes about once a week; ask for it again before the next try.
                known = null
                throw e
            }
        return parse(square, tile).also { saved?.write(square, tile) }
    }

    private suspend fun parse(
        square: MapSquare,
        tile: ByteArray,
    ): List<Place> = withContext(Dispatchers.Default) { readPlaces(square, tile) }

    /** Four squares load at a time, but only one of them asks for the address, and one failure counts for all. */
    private suspend fun address(): TileAddress {
        val before = failures
        return asking.withLock {
            known ?: run {
                if (failures != before) throw IOException("the tile address could not be read just now")
                try {
                    TileAddress.from(fetch(TileAddress.DESCRIPTION).bodyAsText())?.also { known = it }
                        ?: throw IOException("no usable tile address")
                } catch (e: IOException) {
                    failures++
                    throw e
                }
            }
        }
    }

    private suspend fun fetch(address: String): HttpResponse {
        val answer = client.get(address)
        // The message leaves out the address: it names the square the user is in.
        if (!answer.status.isSuccess()) throw IOException("the tile server answered ${answer.status.value}")
        return answer
    }
}
