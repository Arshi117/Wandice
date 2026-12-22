package app.wandice.core

import com.google.protobuf.CodedInputStream
import com.google.protobuf.InvalidProtocolBufferException
import com.google.protobuf.WireFormat

/** A map tile that cannot be read. It is skipped, never shown in part. */
class BrokenTileException(
    cause: Throwable,
) : Exception(cause)

private const val PLACES_LAYER = "poi"
private const val LONGEST_NAME = 200
private const val DEFAULT_EXTENT = 4096
private const val POINT = 1
private const val MOVE_TO_ONE = 9

/** Names of homes that a park or garden record sometimes carries (WD-36). */
private val HOMES =
    Regex("""residen|condo|apartment|pangsapuri|kondominium|\bsuites?\b|\bflats?\b|小区|公寓|住宅""", RegexOption.IGNORE_CASE)

private val CONTROL_CHARACTERS = Regex("""[\p{Cc}\p{Cf}\s]+""")

/**
 * Reads the places we show out of one OpenMapTiles vector tile (format: Mapbox Vector Tile 2.1, layer `poi`).
 *
 * The tile comes from outside, so nothing in it is trusted (T-7): a record that does not add up is dropped,
 * and a tile that does not is refused with [BrokenTileException].
 */
fun readPlaces(
    square: MapSquare,
    tile: ByteArray,
): List<Place> =
    try {
        val input = CodedInputStream.newInstance(tile)
        buildList {
            input.forEachField { tag ->
                if (tag == delimited(3)) addAll(readLayer(square, input.readByteArray())) else input.skipField(tag)
            }
        }
    } catch (e: InvalidProtocolBufferException) {
        throw BrokenTileException(e)
    }

private fun readLayer(
    square: MapSquare,
    layer: ByteArray,
): List<Place> {
    var name = ""
    var extent = DEFAULT_EXTENT
    val keys = mutableListOf<String>()
    val values = mutableListOf<String?>()
    val features = mutableListOf<ByteArray>()
    val input = CodedInputStream.newInstance(layer)
    input.forEachField { tag ->
        when (tag) {
            delimited(1) -> name = input.readString()
            delimited(2) -> features += input.readByteArray()
            delimited(3) -> keys += input.readString()
            delimited(4) -> values += readText(input.readByteArray())
            number(5) -> extent = input.readUInt32()
            else -> input.skipField(tag)
        }
    }
    if (name != PLACES_LAYER || extent <= 0) return emptyList()
    return features.mapNotNull { readFeature(square, it, keys, values, extent) }
}

/** The value when it is text; the numbers the layer also holds are of no use here. */
private fun readText(value: ByteArray): String? {
    var text: String? = null
    val input = CodedInputStream.newInstance(value)
    input.forEachField { tag -> if (tag == delimited(1)) text = input.readString() else input.skipField(tag) }
    return text
}

private fun readFeature(
    square: MapSquare,
    feature: ByteArray,
    keys: List<String>,
    values: List<String?>,
    extent: Int,
): Place? {
    var id = 0L
    var type = 0
    var tags = emptyList<Int>()
    var geometry = emptyList<Int>()
    val input = CodedInputStream.newInstance(feature)
    input.forEachField { tag ->
        when (tag) {
            number(1) -> id = input.readUInt64()
            delimited(2) -> tags = input.readPackedNumbers()
            number(3) -> type = input.readEnum()
            delimited(4) -> geometry = input.readPackedNumbers()
            else -> input.skipField(tag)
        }
    }
    if (type != POINT || geometry.size != 3 || geometry[0] != MOVE_TO_ONE) return null
    val x = CodedInputStream.decodeZigZag32(geometry[1])
    val y = CodedInputStream.decodeZigZag32(geometry[2])
    // Tiles overlap a little at the edges; each place belongs to the square it lies in.
    if (x !in 0 until extent || y !in 0 until extent) return null

    val properties = HashMap<String, String>()
    for ((key, value) in tags.chunked(2).filter { it.size == 2 }.map { (k, v) ->
        keys.getOrNull(k) to
            values.getOrNull(v)
    }) {
        if (key != null && value != null) properties[key] = value
    }
    val kind = Kind.of(properties["subclass"]) ?: return null
    val name = properties["name"].cleaned() ?: return null
    if (kind.category == Category.PLAY && HOMES.containsMatchIn(name)) return null
    return Place(
        id = if (id != 0L) "osm:${id.toULong()}" else "osm:${square.x}/${square.y}/$x/$y",
        name = name,
        chineseName =
            listOf("name:zh-Hans", "name:zh", "name:zh-Hant")
                .firstNotNullOfOrNull { properties[it].cleaned() }
                ?.takeUnless { it in name },
        kind = kind,
        location = square.pointAt(x.toDouble() / extent, y.toDouble() / extent),
    )
}

private fun String?.cleaned(): String? =
    this?.replace(CONTROL_CHARACTERS, " ")?.trim()?.takeIf { it.isNotEmpty() && it.length <= LONGEST_NAME }

private fun delimited(field: Int): Int = (field shl 3) or WireFormat.WIRETYPE_LENGTH_DELIMITED

private fun number(field: Int): Int = (field shl 3) or WireFormat.WIRETYPE_VARINT

private inline fun CodedInputStream.forEachField(read: (tag: Int) -> Unit) {
    while (true) {
        val tag = readTag()
        if (tag == 0) return
        read(tag)
    }
}

private fun CodedInputStream.readPackedNumbers(): List<Int> {
    val end = pushLimit(readRawVarint32())
    val numbers = buildList { while (!isAtEnd) add(readUInt32()) }
    popLimit(end)
    return numbers
}
