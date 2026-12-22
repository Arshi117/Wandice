package app.wandice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import app.wandice.R
import app.wandice.core.CardPageState

private val cardShadow = Shadow(radius = 24.dp, color = Color.Black.copy(alpha = 0.14f), offset = DpOffset(0.dp, 6.dp))

/** The home page: one card, with room below it for the distance band and the two corner icons. */
@Composable
fun CardPage(
    state: CardPageState,
    style: Style = Mediterranean,
) {
    // Distances from the 390 x 844 artboards, less their status bar (47) and gesture bar (34).
    Box(
        Modifier
            .fillMaxSize()
            .background(style.ground)
            .safeDrawingPadding()
            .padding(start = 28.dp, end = 28.dp, top = 25.dp, bottom = 134.dp),
    ) {
        when (state) {
            CardPageState.Loading -> LoadingCard(style)
        }
    }
}

@Composable
private fun LoadingCard(style: Style) {
    val description = stringResource(R.string.card_loading)
    val shape = RoundedCornerShape(style.cardCorner)
    Box(
        Modifier
            .fillMaxSize()
            .dropShadow(shape, cardShadow)
            .clip(shape)
            .background(style.placeholder)
            .semantics { contentDescription = description },
    ) {
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PlaceholderBar(style, widthFraction = 0.7f, height = 22.dp)
            PlaceholderBar(style, widthFraction = 0.9f, height = 14.dp)
            PlaceholderBar(style, widthFraction = 0.5f, height = 14.dp)
        }
    }
}

@Composable
private fun PlaceholderBar(
    style: Style,
    widthFraction: Float,
    height: Dp,
) {
    Box(
        Modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .clip(RoundedCornerShape(6.dp))
            .background(style.placeholderBar),
    )
}
