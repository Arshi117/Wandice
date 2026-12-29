package app.wandice.core

/** What one card-sized place on the page can hold. Each has its artboard in docs/design/canvas. */
sealed interface Page {
    /** Places are on their way: the empty card (Card-Loading), with no dice and no text. */
    data object Loading : Page

    /** Nothing to show without a network; goes on by itself once connected (Card-Offline). */
    data object Offline : Page

    data class Found(
        val card: Card,
    ) : Page

    /** Before Android asks for the location: why we want it, and that no is fine too (N-2). */
    data object AskLocation : Page

    /** Not one place in range (Card-NoResult). */
    data class NoneInRange(
        val range: String,
    ) : Page

    /** Every place in range was shown (Card-AllSeen, P-20). */
    data object AllSeen : Page
}

/** Where the distances are measured from. */
enum class Start {
    /** Nowhere: cards come from around the world. */
    NONE,
    LOCATING,

    /** The current location. */
    HERE,
}

/** What the band below the card shows (P-08, P-09). */
data class Band(
    val start: Start = Start.NONE,
    /** In metres; null until the remembered one was read. */
    val range: Double? = null,
)

/** What the card page shows, and what lies beneath the card when it is swiped away. */
data class CardPageState(
    /** Counts the pages since the app was opened, so the same place met twice is still two cards. */
    val index: Int,
    val current: Page,
    /** Beneath a swipe to the left; null when there is nothing further on. */
    val next: Page?,
    /** Beneath a swipe to the right; null on the first card, which springs back (P-04). */
    val previous: Page?,
)
