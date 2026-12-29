package app.wandice.core

import java.time.LocalTime
import kotlin.random.Random

/**
 * The cards since the app was opened: left draws the next, right goes back without limit (P-04), and no
 * place comes twice before every place in range was shown (I-6, P-20).
 *
 * The next card is drawn ahead, because it already shows while the current one is being swiped away.
 * Not safe to use from several threads.
 */
class Deck(
    random: Random,
    private val now: () -> LocalTime = LocalTime::now,
    private val changed: (CardPageState) -> Unit = {},
) {
    private val illustrations = IllustrationPicker(random)
    private var supply: Supply? = null

    /** Every card so far, and the one drawn ahead. */
    private val cards = mutableListOf<Dealt>()
    private var index = 0

    /** The furthest card the user got to; one beyond it was only drawn ahead. */
    private var furthest = 0

    /** The places shown in this round, also those from an earlier start point. */
    private val seen = HashSet<String>()
    private var whileWaiting: Page = Page.Loading

    /** An end card still on screen although there is a new supply: the next swipe draws from it (P-20). */
    private var held: Page? = null

    private class Dealt(
        val place: Place,
        val page: Page.Found,
    )

    val state: CardPageState
        get() =
            CardPageState(
                index = index,
                current = held ?: pageAt(index),
                next =
                    when {
                        held != null -> pageAt(index)
                        index < cards.size -> pageAt(index + 1)
                        else -> null
                    },
                previous = cards.getOrNull(index - 1)?.page,
            )

    /**
     * Draws from somewhere else, from the next card on: the one on screen stays (P-08, P-09). An end card
     * stays only if [keepEndCard]; after a new start point it would speak of the old one.
     */
    fun drawFrom(
        new: Supply,
        keepEndCard: Boolean = false,
    ) {
        val atEnd = held != null || index == cards.size
        val kept = if (atEnd) index else index + 1
        held = if (keepEndCard && atEnd) held ?: supply?.end else null
        supply = new
        whileWaiting = Page.Loading
        while (cards.size > kept) {
            val dropped = cards.removeAt(cards.lastIndex)
            if (cards.size > furthest) seen -= dropped.place.id
        }
        furthest = if (held == null) index else index - 1
        update()
    }

    /** The supply has something new, or has come to its end. */
    fun supplied() {
        whileWaiting = Page.Loading
        update()
    }

    /** What to show while there is no card to draw. */
    fun waitWith(page: Page) {
        whileWaiting = page
        update()
    }

    fun next() {
        if (state.next == null) return
        if (held == null) index++ else held = null
        furthest = maxOf(furthest, index)
        update()
    }

    fun back() {
        if (index == 0) return
        index--
        held = null
        update()
    }

    /** From the end card: shuffles every place in range and draws again. The cards before stay behind it. */
    fun restart() {
        if (state.current != Page.AllSeen) return
        held = null
        while (cards.size > index) cards.removeAt(cards.lastIndex)
        furthest = index
        seen.clear()
        supply?.restart(justSeen = cards.last().place)
        update()
    }

    private fun update() {
        val wanted = if (held == null) index + 2 else index + 1
        while (cards.size < wanted) {
            val drawn = supply?.draw() ?: break
            if (!seen.add(drawn.place.id)) continue
            val illustration = illustrations.pick(drawn.place.kind.category, now())
            cards += Dealt(drawn.place, Page.Found(cardFor(drawn, illustration)))
        }
        changed(state)
    }

    private fun pageAt(index: Int): Page = cards.getOrNull(index)?.page ?: supply?.end ?: whileWaiting
}
