package app.wandice

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.wandice.core.CardPageState
import app.wandice.core.Deck
import app.wandice.core.GeoPoint
import app.wandice.core.Page
import app.wandice.core.StartPoint
import app.wandice.places.OpenFreeMap
import app.wandice.places.PlaceLoader
import app.wandice.places.online
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.TimeSource

/** Kuala Lumpur's centre, until the app asks for the phone's own position (WD-46, step 4). */
private val fixedStart = StartPoint(GeoPoint(3.1478, 101.6953))
private const val RANGE_METRES = 3_000.0

/** Keeps the cards while the screen turns or the app is in the background. */
class CardPageModel(
    application: Application,
) : AndroidViewModel(application) {
    private val begun = TimeSource.Monotonic.markNow()
    private var firstCardShown = false

    /** Compose state, not a flow: a swiped card and the one beneath it must change in the same frame. */
    var state by mutableStateOf(CardPageState(index = 0, current = Page.Loading, next = null, previous = null))
        private set

    val deck = Deck(fixedStart, RANGE_METRES, Random.Default, changed = ::show)

    init {
        val loader = PlaceLoader(OpenFreeMap(OkHttp.create()), application.online(), Random.Default)
        viewModelScope.launch { loader.load(fixedStart, RANGE_METRES, deck) }
    }

    private fun show(new: CardPageState) {
        state = new
        if (!firstCardShown && new.current is Page.Found) {
            firstCardShown = true
            // How long, and nothing about where (I-7).
            Log.i("Wandice", "first card after ${begun.elapsedNow().inWholeMilliseconds} ms")
        }
    }
}
