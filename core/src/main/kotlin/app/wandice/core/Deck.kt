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
    private val start: StartPoint,
    rangeMetres: Double,
    random: Random,
    private val now: () -> LocalTime = LocalTime::now,
    private val changed: (CardPageState) -> Unit = {},
) {
    private val pool = PlacePool(start, rangeMetres, random)
    private val illustrations = IllustrationPicker(random)

    /** Every card so far, and the one drawn ahead. */
    private val drawn = mutableListOf<Drawn>()
    private var index = 0
    private var allRead = false
    private var whileWaiting: Page = Page.Loading

    private class Drawn(
        val place: Place,
        val page: Page.Found,
    )

    val state: CardPageState
        get() =
            CardPageState(
                index = index,
                current = pageAt(index),
                next = if (index < drawn.size) pageAt(index + 1) else null,
                previous = drawn.getOrNull(index - 1)?.page,
            )

    /** Places from map squares just read; those out of range are dropped. */
    fun add(places: List<Place>) {
        whileWaiting = Page.Loading
        pool.add(places)
        update()
    }

    /** The map squares cannot be reached for now. */
    fun disconnected() {
        whileWaiting = Page.Offline
        update()
    }

    /** Every map square in range was read: when the places run out now, they were all shown. */
    fun allRead() {
        allRead = true
        update()
    }

    fun next() {
        if (state.next == null) return
        index++
        update()
    }

    fun back() {
        if (index == 0) return
        index--
        update()
    }

    /** From the end card: shuffles every place in range and draws again. The cards before stay behind it. */
    fun restart() {
        if (state.current != Page.AllSeen) return
        pool.restart(justSeen = drawn.last().place)
        update()
    }

    private fun update() {
        while (drawn.size < index + 2) {
            val place = pool.draw() ?: break
            drawn += Drawn(place, Page.Found(cardFor(place, start, illustrations.pick(place.kind.category, now()))))
        }
        changed(state)
    }

    private fun pageAt(index: Int): Page =
        when {
            index < drawn.size -> drawn[index].page

            // With nothing at all in range it keeps waiting; its own card comes with step 4 (Card-NoResult).
            allRead && drawn.isNotEmpty() -> Page.AllSeen

            else -> whileWaiting
        }
}
