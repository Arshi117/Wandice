package app.wandice

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.ReportDrawnWhen
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.wandice.core.Page
import app.wandice.places.locationPermissions
import app.wandice.ui.CardPage
import app.wandice.ui.CardPageActions

class MainActivity : ComponentActivity() {
    private val model: CardPageModel by viewModels()

    private val askLocation = registerForActivityResult(RequestMultiplePermissions()) { model.feed.locationAnswered() }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Both colour styles have a light ground, so the system's own icons stay dark.
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        super.onCreate(savedInstanceState)
        val actions =
            CardPageActions(
                next = model.deck::next,
                back = model.deck::back,
                restart = model.deck::restart,
                allowLocation = { askLocation.launch(locationPermissions) },
                refuseLocation = model.feed::locationAnswered,
                setRange = model.feed::setRange,
            )
        setContent {
            val band by model.feed.band.collectAsState()
            CardPage(model.state, band, actions)
            // Lets Android measure the time from the tap on the icon to the first card.
            ReportDrawnWhen { model.state.current is Page.Found }
        }
    }

    // Not onStart: a quick trip to the phone's settings and back pauses the app without stopping it.
    override fun onResume() {
        super.onResume()
        model.feed.refresh()
    }
}
