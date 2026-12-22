package app.wandice.places

import app.wandice.core.Deck
import app.wandice.core.GeoPoint
import app.wandice.core.Page
import app.wandice.core.StartPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

/** A last known position this young is good enough to start with. */
private val RECENT = 1.hours

/** How long the loading card waits for a position before it makes do with less. */
private val LONGEST_SEARCH = 5.seconds

/** Moving less than this does not change what is nearby. */
private const val SAME_SPOT_METRES = 100.0

/** Whether the user has answered our question before Android's own location dialog (N-2). */
interface LocationNotice {
    suspend fun wasAnswered(): Boolean

    suspend fun markAnswered()
}

/**
 * Decides where the deck draws from: around the phone when its position may be used, and otherwise anywhere
 * in the world (P-08, P-13).
 */
class CardFeed(
    private val deck: Deck,
    private val changes: Flow<*>,
    private val rangeMetres: Double,
    private val locator: Locator,
    private val notice: LocationNotice,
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
                    notice.wasAnswered() -> goAroundTheWorld()
                    else -> deck.waitWith(Page.AskLocation)
                }
            }
    }

    /** The user answered the notice, and Android's dialog if it came to that. */
    fun locationAnswered() {
        scope.launch {
            notice.markAnswered()
            refresh()
        }
    }

    private suspend fun locate() =
        coroutineScope {
            if (origin == null) deck.waitWith(Page.Loading)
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
        origin = Origin.Near(start)
        load { nearby.load(start, rangeMetres, deck) }
    }

    private fun goAroundTheWorld() {
        if (origin == Origin.World) return
        origin = Origin.World
        load { world.load(deck, changes) }
    }

    private fun load(places: suspend () -> Unit) {
        loading?.cancel()
        loading = scope.launch { places() }
    }
}
