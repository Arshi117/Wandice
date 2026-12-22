package app.wandice.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.wandice.R

/** One colour style. The values are owned by docs/design/themes.md; StyleTest fails when they differ. */
data class Style(
    val ground: Color,
    val ink: Color,
    val accent: Color,
    /** The empty card and its bars while a place loads; drawn on Card-Loading, not named in themes.md. */
    val placeholder: Color,
    val placeholderBar: Color,
    /** The cards that hold a message, and their quiet text; drawn on Card-Offline and Card-AllSeen. */
    val message: Color,
    val quietInk: Color,
    val cardCorner: Dp,
    /** For Latin names; Chinese falls back to the phone's own font (D-13). */
    val nameFont: FontFamily,
)

@OptIn(ExperimentalTextApi::class)
private val playfairDisplay =
    FontFamily(
        Font(
            R.font.playfair_display,
            weight = FontWeight.ExtraBold,
            variationSettings = FontVariation.Settings(FontVariation.weight(800)),
        ),
    )

/** A · 地中海, the default. */
val Mediterranean =
    Style(
        ground = Color(0xFFF5EFE3),
        ink = Color(0xFF14264A),
        accent = Color(0xFFC9562F),
        placeholder = Color(0xFFE8DECB),
        placeholderBar = Color(0xFFD9CDB6),
        message = Color(0xFFEAE1CF),
        quietInk = Color(0xFF55607A),
        cardCorner = 20.dp,
        nameFont = playfairDisplay,
    )
