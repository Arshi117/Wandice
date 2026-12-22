package app.wandice.core

/** What the card page shows. Each state has its artboard in docs/design/canvas. */
sealed interface CardPageState {
    /** No card yet: the empty card (Card-Loading), with no dice and no text. */
    data object Loading : CardPageState

    /** No network and no card to show; goes on by itself once connected (Card-Offline). */
    data object Offline : CardPageState

    data class Showing(
        val card: Card,
    ) : CardPageState
}
