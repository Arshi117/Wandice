package app.wandice.core

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan

private const val EARTH_RADIUS_M = 6_371_000.0
private const val METRES_PER_DEGREE = 111_195.0

/** The web map's projection ends here; no place we show lies beyond it. */
private const val MAX_LATITUDE = 85.0511

/** Degrees, WGS-84. */
data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
) {
    init {
        require(latitude in -MAX_LATITUDE..MAX_LATITUDE && longitude in -180.0..180.0) { "not a place on the map" }
    }

    fun metresTo(other: GeoPoint): Double {
        val dLat = Math.toRadians(other.latitude - latitude)
        val dLon = Math.toRadians(other.longitude - longitude)
        val a =
            sin(dLat / 2).pow(2) +
                cos(Math.toRadians(latitude)) * cos(Math.toRadians(other.latitude)) * sin(dLon / 2).pow(2)
        return 2 * EARTH_RADIUS_M * asin(sqrt(a.coerceAtMost(1.0)))
    }
}

/**
 * Where the user starts from. It never leaves the phone (I-1): it can be asked for distances and for the
 * map squares around it, but it does not give its position away, not even when printed.
 */
class StartPoint(
    private val point: GeoPoint,
) {
    fun metresTo(place: Place): Double = point.metresTo(place.location)

    fun metresTo(other: StartPoint): Double = point.metresTo(other.point)

    /** Every map square that a circle of [rangeMetres] touches. */
    fun squaresWithin(rangeMetres: Double): List<MapSquare> {
        val dLat = rangeMetres / METRES_PER_DEGREE
        val dLon = dLat / cos(Math.toRadians(point.latitude))
        val north = MapSquare.row(point.latitude + dLat)
        val south = MapSquare.row(point.latitude - dLat)
        val west = MapSquare.column(point.longitude - dLon)
        val east = MapSquare.column(point.longitude + dLon)
        return (west..east)
            .flatMap { x -> (north..south).map { y -> MapSquare(Math.floorMod(x, MapSquare.COUNT), y) } }
            .distinct()
            .filter { it.nearestTo(point).metresTo(point) <= rangeMetres }
    }

    override fun toString(): String = "StartPoint(•••)"
}

/** One square of the world map at the most detailed level the tiles have, about 2.4 km wide at the equator. */
data class MapSquare(
    val x: Int,
    val y: Int,
) {
    init {
        require(x in 0 until COUNT && y in 0 until COUNT) { "no such map square" }
    }

    /** The position at [right] and [down], each from 0 to 1, inside this square. */
    fun pointAt(
        right: Double,
        down: Double,
    ): GeoPoint =
        GeoPoint(
            latitude = Math.toDegrees(atan(sinh(PI * (1 - 2 * (y + down) / COUNT)))),
            longitude = (x + right) / COUNT * 360 - 180,
        )

    internal fun nearestTo(point: GeoPoint): GeoPoint {
        val topLeft = pointAt(0.0, 0.0)
        val bottomRight = pointAt(1.0, 1.0)
        // Next to the date line the square may lie on the other side of the world's edge.
        val longitude =
            listOf(point.longitude, point.longitude - 360, point.longitude + 360)
                .map { it.coerceIn(topLeft.longitude, bottomRight.longitude) to it }
                .minBy { (inside, asked) -> kotlin.math.abs(inside - asked) }
                .first
        return GeoPoint(point.latitude.coerceIn(bottomRight.latitude, topLeft.latitude), longitude)
    }

    companion object {
        const val ZOOM = 14
        const val COUNT = 1 shl ZOOM

        internal fun column(longitude: Double): Int = Math.floor((longitude + 180) / 360 * COUNT).toInt()

        internal fun row(latitude: Double): Int {
            val inside = latitude.coerceIn(-MAX_LATITUDE, MAX_LATITUDE)
            val down = (1 - asinh(tan(Math.toRadians(inside))) / PI) / 2
            return Math.floor(down * COUNT).toInt().coerceIn(0, COUNT - 1)
        }
    }
}
