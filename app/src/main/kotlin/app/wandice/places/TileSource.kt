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
import kotlinx.coroutines.withContext
import java.io.IOException

/** Where places come from. Tests use a fake, so they never reach the public server. */
interface TileSource {
    /** @throws IOException when the server cannot be reached or gives no usable address */
    suspend fun address(): TileAddress

    /**
     * @throws IOException when the server cannot be reached
     * @throws BrokenTileException when what it sent is not a tile
     */
    suspend fun places(
        address: TileAddress,
        square: MapSquare,
    ): List<Place>
}

class OpenFreeMap(
    engine: HttpClientEngine,
) : TileSource {
    private val client =
        HttpClient(engine) {
            install(UserAgent) { agent = "Wandice" }
            install(HttpTimeout) {
                connectTimeoutMillis = 5_000
                requestTimeoutMillis = 15_000
            }
        }

    override suspend fun address(): TileAddress =
        TileAddress.from(fetch(TileAddress.DESCRIPTION).bodyAsText()) ?: throw IOException("no usable tile address")

    override suspend fun places(
        address: TileAddress,
        square: MapSquare,
    ): List<Place> {
        val tile = fetch(address.of(square)).bodyAsBytes()
        return withContext(Dispatchers.Default) { readPlaces(square, tile) }
    }

    private suspend fun fetch(address: String): HttpResponse {
        val answer = client.get(address)
        // The message leaves out the address: it names the square the user is in.
        if (!answer.status.isSuccess()) throw IOException("the tile server answered ${answer.status.value}")
        return answer
    }
}
