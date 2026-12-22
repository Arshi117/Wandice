package app.wandice

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.ReportDrawnWhen
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.wandice.core.CardPageState
import app.wandice.ui.CardPage

class MainActivity : ComponentActivity() {
    private val model: CardPageModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Both colour styles have a light ground, so the system's own icons stay dark.
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        super.onCreate(savedInstanceState)
        setContent {
            val state by model.state.collectAsState()
            CardPage(state)
            // Lets Android measure the time from the tap on the icon to the first card.
            ReportDrawnWhen { state is CardPageState.Showing }
        }
    }
}
