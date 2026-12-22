package app.wandice.core

/** A place about to become a card, with the words that say where it is. */
data class Drawn(
    val place: Place,
    val whereabouts: String,
)

/** Where a deck gets its cards: the places around a start point, or cities around the world. */
interface Supply {
    /** The next place, or null when there is none now. */
    fun draw(): Drawn?

    /** What the page shows when there is none and none will come; null while more are on their way. */
    val end: Page?

    /** Puts every place back; the one [justSeen] does not come first again unless it is the only one. */
    fun restart(justSeen: Place)
}
