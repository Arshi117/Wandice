package app.wandice.places

import app.wandice.core.Band
import app.wandice.core.Deck
import app.wandice.core.GeoPoint
import app.wandice.core.Page
import app.wandice.core.Range
import app.wandice.core.Start
import app.wandice.core.StartPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

/** A last known position this young is good enough to start with. */
private val RECENT = 1.hours

/** How long the loading card waits for a position before it makes do with less. */
private val LONGEST_SEARCH = 5.seconds

/** Moving less than this does not change what is nearby. */
private const val SAME_SPOT_METRES = 100.0

/** What is remembered between starts. Tests use a fake. */
interface Memory {
    /** Whether the user has answered our question before Android's own location dialog (N-2). */
    suspend fun locationAnswered(): Boolean

    suspend fun rememberLocationAnswered()

    /** The last distance chosen, in metres; null when none was. */
    suspend fun range(): Double?

    suspend fun rememberRange(metres: Double)
}

/**
 * Decides where the deck draws from: around the phone when its position may be used, and otherwise anywhere
 * in the world (P-08, P-13).
 */
class CardFeed(
    private val deck: Deck,
    private val changes: Flow<*>,
    private val locator: Locator,
    private val memory: Memory,
    private val nearby: PlaceLoader,
    private val world: WorldLoader,
    private val scope: CoroutineScope,
) {
    private sealed interface Origin {
        data object World : Origin

        class Near(
            val start: StartPoint,
        ) : Origin
    }

    private val shown = MutableStateFlow(Band())

    /** The start point and distance as they are now. */
    val band: StateFlow<Band> = shown

    private val rangeKnown =
        scope.launch {
            val range = memory.range() ?: Range.DEFAULT
            shown.update { it.copy(range = range) }
        }

    private var origin: Origin? = null
    private var locating: Job? = null
    private var loading: Job? = null

    /** Looks at the permission and the position again, each time the app comes to the front. */
    fun refresh() {
        locating?.cancel()
        locating =
            scope.launch {
                when {
                    locator.allowed() -> locate()
                    memory.locationAnswered() -> goAroundTheWorld()
                    else -> deck.waitWith(Page.AskLocation)
                }
            }
    }

    /** The user answered the notice, and Android's dialog if it came to that. */
    fun locationAnswered() {
        scope.launch {
            memory.rememberLocationAnswered()
            refresh()
        }
    }

    /** Counts from the next card (P-09). */
    fun setRange(metres: Double) {
        if (metres == shown.value.range) return
        shown.update { it.copy(range = metres) }
        scope.launch { memory.rememberRange(metres) }
        (origin as? Origin.Near)?.let { loadNear(it, keepEndCard = true) }
    }

    private suspend fun locate() =
        coroutineScope {
            if (origin == null) {
                deck.waitWith(Page.Loading)
                shown.update { it.copy(start = Start.LOCATING) }
            }
            val last = locator.last()
            if (last != null && last.age <= RECENT && origin !is Origin.Near) goNear(last.point)

            fun makeDo() {
                if (origin is Origin.Near) return
                if (last != null) goNear(last.point) else goAroundTheWorld()
            }
            val patience =
                launch {
                    delay(LONGEST_SEARCH)
                    makeDo()
                }
            locator.fixes().collect {
                patience.cancel()
                goNear(it)
            }
            // Location is switched off in the phone, or it found nothing.
            patience.cancel()
            makeDo()
        }

    private fun goNear(point: GeoPoint) {
        val start = StartPoint(point)
        val before = origin
        if (before is Origin.Near && before.start.metresTo(start) < SAME_SPOT_METRES) return
        loadNear(Origin.Near(start))
    }

    private fun loadNear(
        near: Origin.Near,
        keepEndCard: Boolean = false,
    ) {
        origin = near
        shown.update { it.copy(start = Start.HERE) }
        load {
            rangeKnown.join()
            nearby.load(near.start, shown.value.range ?: Range.DEFAULT, deck, changes, keepEndCard)
        }
    }

    private fun goAroundTheWorld() {
        if (origin == Origin.World) return
        origin = Origin.World
        shown.update { it.copy(start = Start.NONE) }
        load { world.load(deck, changes) }
    }

    private fun load(places: suspend () -> Unit) {
        loading?.cancel()
        loading = scope.launch { places() }
    }
}
