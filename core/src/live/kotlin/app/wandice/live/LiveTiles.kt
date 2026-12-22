package app.wandice.live

import app.wandice.core.Category
import app.wandice.core.GeoPoint
import app.wandice.core.Illustration
import app.wandice.core.PlacePool
import app.wandice.core.StartPoint
import app.wandice.core.TileAddress
import app.wandice.core.cardFor
import app.wandice.core.loadingOrder
import app.wandice.core.readPlaces
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.Properties
import java.util.zip.GZIPInputStream
import kotlin.random.Random
import kotlin.system.exitProcess

private const val RANGE_METRES = 3_000.0
private const val DRAWS = 30
private const val LARGEST_FALL = 0.3

/** Public city centres (R-10's two validation cities), not anyone's position. */
private val cities =
    mapOf("kuala-lumpur" to GeoPoint(3.1478, 101.6953), "guilin" to GeoPoint(25.2742, 110.2902))

private val http = HttpClient.newHttpClient()

private fun get(address: String): ByteArray {
    val request =
        HttpRequest
            .newBuilder(URI(address))
            .header("User-Agent", "Wandice")
            .header("Accept-Encoding", "gzip")
            .build()
    val answer = http.send(request, HttpResponse.BodyHandlers.ofByteArray())
    check(answer.statusCode() == 200) { "$address answered ${answer.statusCode()}" }
    val zipped = answer.headers().firstValue("Content-Encoding").orElse("") == "gzip"
    return if (zipped) GZIPInputStream(answer.body().inputStream()).readBytes() else answer.body()
}

/** By hand only: do the live tiles still hold what the lists of kinds expect, and are the cards real places? */
fun main(args: Array<String>) {
    val expected = Properties().apply { File(args[0]).takeIf { it.exists() }?.inputStream()?.use(::load) }
    val address = checkNotNull(TileAddress.from(get(TileAddress.DESCRIPTION).decodeToString()))
    val random = Random(46)
    var fallen = false
    for ((city, centre) in cities) {
        val start = StartPoint(centre)
        val places =
            loadingOrder(start.squaresWithin(RANGE_METRES), random).flatten().flatMap { square ->
                readPlaces(square, get(address.of(square)))
            }
        for (category in Category.entries) {
            val pool = PlacePool(start, RANGE_METRES, random)
            pool.add(places.filter { it.kind.category == category })
            val key = "$city.$category"
            val before = expected.getProperty(key)?.toInt()
            val fell = before != null && pool.size < before * (1 - LARGEST_FALL)
            fallen = fallen || fell
            println("\n== $key=${pool.size} (accepted: ${before ?: "none yet"})${if (fell) "  FELL" else ""}")
            repeat(DRAWS) {
                val place = pool.draw() ?: return@repeat
                val card = cardFor(place, start, Illustration(Illustration.Set.PLAY, 1))
                println("${it + 1}. ${card.name} ${card.chineseName.orEmpty()} | ${place.kind.osm} | ${card.facts}")
            }
        }
    }
    if (fallen) {
        println("\nFAILED: a count fell by more than 30%")
        exitProcess(1)
    }
}
