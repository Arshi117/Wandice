package app.wandice.core

/**
 * Where OpenFreeMap keeps the current tiles. The address carries the build date and changes about once a
 * week, so it is read at every start instead of being written here.
 */
class TileAddress private constructor(
    private val template: String,
) {
    /** The only thing a request says about the user is which square, about 2.4 km wide, they look at (I-1). */
    fun of(square: MapSquare): String =
        template
            .replace("{z}", MapSquare.ZOOM.toString())
            .replace("{x}", square.x.toString())
            .replace("{y}", square.y.toString())

    companion object {
        const val HOST = "tiles.openfreemap.org"
        const val DESCRIPTION = "https://$HOST/planet"

        private val template = Regex(""""tiles"\s*:\s*\[\s*"(https://[^"\\]+)"""")

        /** The address in OpenFreeMap's description of its tiles, or null when it is not one we can trust. */
        fun from(description: String): TileAddress? =
            template
                .find(description)
                ?.groupValues
                ?.get(1)
                ?.takeIf { it.startsWith("https://$HOST/") && listOf("{z}", "{x}", "{y}").all(it::contains) }
                ?.let(::TileAddress)
    }
}
