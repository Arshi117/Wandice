package app.wandice

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.wandice.core.CardPageState
import app.wandice.core.GeoPoint
import app.wandice.core.StartPoint
import app.wandice.places.FirstCard
import app.wandice.places.OpenFreeMap
import app.wandice.places.online
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.TimeSource

/** Kuala Lumpur's centre, until the app asks for the phone's own position (WD-46, step 4). */
private val fixedStart = StartPoint(GeoPoint(3.1478, 101.6953))
private const val RANGE_METRES = 3_000.0

/** Keeps the card while the screen turns or the app is in the background. */
class CardPageModel(
    application: Application,
) : AndroidViewModel(application) {
    private val shown = MutableStateFlow<CardPageState>(CardPageState.Loading)
    val state: StateFlow<CardPageState> = shown.asStateFlow()

    init {
        val begun = TimeSource.Monotonic.markNow()
        val firstCard = FirstCard(OpenFreeMap(OkHttp.create()), application.online(), Random.Default)
        viewModelScope.launch {
            firstCard.near(fixedStart, RANGE_METRES).collect {
                shown.value = it
                // How long, and nothing about where (I-7).
                Log.i("Wandice", "${it.javaClass.simpleName} after ${begun.elapsedNow().inWholeMilliseconds} ms")
            }
        }
    }
}
