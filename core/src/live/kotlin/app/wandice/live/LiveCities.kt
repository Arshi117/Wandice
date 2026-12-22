package app.wandice.live

import app.wandice.core.StartPoint
import app.wandice.core.TileAddress
import app.wandice.core.readPlaces
import app.wandice.core.squaresOf
import app.wandice.core.worldCities
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import kotlin.system.exitProcess

private const val FEWEST = 20

/** By hand only: does every map square the world mode can pick hold places, and every city enough of them? */
fun main() {
    val address = checkNotNull(TileAddress.from(get(TileAddress.DESCRIPTION).decodeToString()))
    val four = Executors.newFixedThreadPool(4)
    val counts =
        worldCities
            .map { city ->
                four.submit(
                    Callable { city to squaresOf(city).map { readPlaces(it, get(address.of(it))).size } },
                )
            }.map { it.get() }
    four.shutdown()
    counts.sortedBy { it.second.sum() }.forEach { (city, squares) ->
        println("${city.inWords}: ${squares.sum()} $squares")
    }
    val poor = counts.filter { it.second.sum() < FEWEST }
    if (poor.isNotEmpty()) {
        println("FAILED: fewer than $FEWEST places in ${poor.joinToString { it.first.name }}")
        exitProcess(1)
    }
}
