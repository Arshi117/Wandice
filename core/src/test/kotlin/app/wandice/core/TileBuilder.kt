package app.wandice.core

import com.google.protobuf.CodedOutputStream
import java.io.ByteArrayOutputStream

/** Builds small map tiles, so a test can say exactly what a tile holds, broken records included. */
class TileBuilder(
    private val layerName: String = "poi",
) {
    private val keys = mutableListOf<String>()
    private val values = mutableListOf<String>()
    private val features = mutableListOf<ByteArray>()

    fun place(
        vararg properties: Pair<String, String>,
        id: Long = features.size + 1L,
        x: Int = 2048,
        y: Int = 2048,
        extraTags: List<Int> = emptyList(),
    ) = apply {
        val tags = properties.flatMap { (key, value) -> listOf(keys.indexFor(key), values.indexFor(value)) } + extraTags
        features +=
            message {
                writeUInt64(1, id)
                writePacked(2, tags)
                writeEnum(3, 1)
                writePacked(4, listOf(9, CodedOutputStream.encodeZigZag32(x), CodedOutputStream.encodeZigZag32(y)))
            }
    }

    fun build(): ByteArray =
        message {
            writeByteArray(
                3,
                message {
                    writeUInt32(15, 2)
                    writeString(1, layerName)
                    features.forEach { writeByteArray(2, it) }
                    keys.forEach { writeString(3, it) }
                    values.forEach { writeByteArray(4, message { writeString(1, it) }) }
                    writeUInt32(5, 4096)
                },
            )
        }

    private fun MutableList<String>.indexFor(text: String): Int =
        indexOf(text).takeIf { it >= 0 } ?: size.also { add(text) }

    private fun message(write: CodedOutputStream.() -> Unit): ByteArray {
        val bytes = ByteArrayOutputStream()
        CodedOutputStream.newInstance(bytes).apply(write).flush()
        return bytes.toByteArray()
    }

    private fun CodedOutputStream.writePacked(
        field: Int,
        numbers: List<Int>,
    ) = writeByteArray(field, message { numbers.forEach { writeUInt32NoTag(it) } })
}
