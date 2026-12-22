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
import app.wandice.core.Page
import app.wandice.places.CardFeed
import app.wandice.places.OpenFreeMap
import app.wandice.places.PhoneLocator
import app.wandice.places.PlaceLoader
import app.wandice.places.SavedTiles
import app.wandice.places.WorldLoader
import app.wandice.places.online
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.File
import kotlin.random.Random
import kotlin.time.TimeSource

/** Until there is a slider to change it (WD-46, step 5). */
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

    private val changes = MutableStateFlow(state)

    val deck = Deck(Random.Default, changed = ::show)

    val feed: CardFeed

    init {
        val engine = OkHttp.create()
        val online = application.online()
        val savedTiles = SavedTiles(File(application.cacheDir, "tiles"))
        feed =
            CardFeed(
                deck,
                changes,
                RANGE_METRES,
                PhoneLocator(application),
                Settings(application),
                PlaceLoader(OpenFreeMap(engine, savedTiles), online, Random.Default),
                // The world's tiles are not kept: the next visit goes to other cities.
                WorldLoader(OpenFreeMap(engine), online, Random.Default),
                viewModelScope,
            )
        viewModelScope.launch { savedTiles.sweep() }
    }

    private fun show(new: CardPageState) {
        state = new
        changes.value = new
        if (!firstCardShown && new.current is Page.Found) {
            firstCardShown = true
            // How long, and nothing about where (I-7).
            Log.i("Wandice", "first card after ${begun.elapsedNow().inWholeMilliseconds} ms")
        }
    }
}
