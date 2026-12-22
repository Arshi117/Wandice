package app.wandice.places

import app.wandice.core.MapSquare
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.time.Duration.Companion.days

private val KEPT_FOR = 7.days.inWholeMilliseconds
private const val LARGEST_TOTAL = 100L * 1024 * 1024

/**
 * The map tiles of recent areas, so a familiar place opens at once and without a network (A-05). They tell
 * where the user has been, so they stay in the app's own cache folder and are deleted after 7 days.
 */
class SavedTiles(
    private val folder: File,
    private val now: () -> Long = System::currentTimeMillis,
) {
    suspend fun read(square: MapSquare): ByteArray? =
        withContext(Dispatchers.IO) {
            try {
                file(square).takeIf { it.isFile && it.isFresh() }?.readBytes()
            } catch (_: IOException) {
                null
            }
        }

    /** A tile that cannot be saved is only loaded again next time. */
    suspend fun write(
        square: MapSquare,
        tile: ByteArray,
    ) = withContext(Dispatchers.IO) {
        try {
            folder.mkdirs()
            // Written beside and then renamed, so a half-written tile is never read.
            val half = File.createTempFile("half", null, folder)
            half.writeBytes(tile)
            half.setLastModified(now())
            if (!half.renameTo(file(square))) half.delete()
        } catch (_: IOException) {
        }
    }

    /** Deletes what is too old, and the oldest when there is too much. */
    suspend fun sweep() =
        withContext(Dispatchers.IO) {
            val (fresh, old) = folder.listFiles().orEmpty().partition { it.isFresh() }
            old.forEach(File::delete)
            var total = 0L
            for (file in fresh.sortedByDescending(File::lastModified)) {
                total += file.length()
                if (total > LARGEST_TOTAL) file.delete()
            }
        }

    private fun file(square: MapSquare) = File(folder, "${square.x}-${square.y}.pbf")

    private fun File.isFresh() = kotlin.math.abs(now() - lastModified()) <= KEPT_FOR
}
