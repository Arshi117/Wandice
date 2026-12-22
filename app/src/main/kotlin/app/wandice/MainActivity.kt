package app.wandice

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.ReportDrawnWhen
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import app.wandice.core.Page
import app.wandice.ui.CardPage

class MainActivity : ComponentActivity() {
    private val model: CardPageModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Both colour styles have a light ground, so the system's own icons stay dark.
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        super.onCreate(savedInstanceState)
        setContent {
            CardPage(model.state, model.deck::next, model.deck::back, model.deck::restart)
            // Lets Android measure the time from the tap on the icon to the first card.
            ReportDrawnWhen { model.state.current is Page.Found }
        }
    }
}
