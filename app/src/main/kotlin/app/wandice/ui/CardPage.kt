package app.wandice.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.wandice.R
import app.wandice.core.Card
import app.wandice.core.CardPageState
import app.wandice.core.Page

private val cardShadow = Shadow(radius = 24.dp, color = Color.Black.copy(alpha = 0.14f), offset = DpOffset(0.dp, 6.dp))

/** The home page: one card, with room below it for the distance band and the two corner icons. */
@Composable
fun CardPage(
    state: CardPageState,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onRestart: () -> Unit,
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
        SwipeDeck(state, onNext, onBack, onRestart) { page, restart ->
            when (page) {
                Page.Loading -> LoadingCard(style)
                Page.Offline -> OfflineCard(style)
                Page.AllSeen -> AllSeenCard(style, restart)
                is Page.Found -> PlaceCard(page.card, style)
            }
        }
    }
}

/** The card itself: its size, corners and shadow are the same in every state. */
@Composable
private fun CardSurface(
    style: Style,
    colour: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(style.cardCorner)
    Box(
        modifier
            .fillMaxSize()
            .dropShadow(shape, cardShadow)
            .clip(shape)
            .background(colour),
        content = content,
    )
}

@Composable
private fun PlaceCard(
    card: Card,
    style: Style,
) {
    CardSurface(style, illustrationPaper) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                IllustrationImage(card.illustration, style)
            }
            Column(
                Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val soft = style.ink.copy(alpha = 0.8f)
                PlaceName(card.name, card.chineseName, style)
                BasicText(card.introduction, style = TextStyle(soft, fontSize = 16.sp, lineHeight = 24.sp))
                BasicText(card.facts, style = TextStyle(soft, fontSize = 14.sp, lineHeight = 20.sp))
            }
        }
    }
}

private val nameSizes = 21 downTo 16

/**
 * A name is never cut off (DESIGN.md): both names on one line, smaller if they must be; if the smallest is
 * still too wide, the Chinese one goes on a line of its own.
 */
@Composable
private fun PlaceName(
    name: String,
    chineseName: String?,
    style: Style,
) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(Modifier.fillMaxWidth().semantics { heading() }) {
        fun look(size: Int) =
            TextStyle(
                color = style.ink,
                fontSize = size.sp,
                lineHeight = (size + 6).sp,
                fontFamily = style.nameFont,
                fontWeight = FontWeight.ExtraBold,
            )

        fun sizeOnOneLine(text: String) =
            nameSizes.firstOrNull {
                measurer.measure(text, look(it), softWrap = false).size.width <=
                    constraints.maxWidth
            }

        val together = listOfNotNull(name, chineseName).joinToString(" ")
        val size = sizeOnOneLine(together)
        if (size != null || chineseName == null) {
            BasicText(together, style = look(size ?: nameSizes.last))
        } else {
            val lines = listOf(name, chineseName)
            val same = look(lines.minOf { sizeOnOneLine(it) ?: nameSizes.last })
            Column { lines.forEach { BasicText(it, style = same) } }
        }
    }
}

/** Every place in range was shown (P-20). 扩大范围 joins 重来 when there is a distance slider to point at. */
@Composable
private fun AllSeenCard(
    style: Style,
    onRestart: () -> Unit,
) {
    CardSurface(style, style.message) {
        Column(
            Modifier.align(Alignment.Center).padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                stringResource(R.string.all_seen_title),
                style = TextStyle(style.ink, fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium),
            )
            Column(
                Modifier.clickable(
                    interactionSource = null,
                    indication = null,
                    role = Role.Button,
                    onClick = onRestart,
                ),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(painterResource(R.drawable.ic_restart), contentDescription = null, Modifier.padding(14.dp))
                BasicText(stringResource(R.string.restart), style = TextStyle(style.quietInk, fontSize = 13.sp))
            }
        }
    }
}

@Composable
private fun OfflineCard(style: Style) {
    CardSurface(style, style.message) {
        Column(
            Modifier.align(Alignment.Center).padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.ic_offline), contentDescription = null)
            BasicText(
                stringResource(R.string.offline_title),
                style = TextStyle(style.ink, fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium),
            )
            BasicText(
                stringResource(R.string.offline_hint),
                style = TextStyle(style.quietInk, fontSize = 14.sp, lineHeight = 20.sp),
            )
        }
    }
}

@Composable
private fun LoadingCard(style: Style) {
    val description = stringResource(R.string.card_loading)
    CardSurface(style, style.placeholder, Modifier.semantics { contentDescription = description }) {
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
