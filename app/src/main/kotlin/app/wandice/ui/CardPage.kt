package app.wandice.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import app.wandice.core.Band
import app.wandice.core.Card
import app.wandice.core.CardPageState
import app.wandice.core.Page
import kotlinx.coroutines.launch

private val cardShadow = Shadow(radius = 24.dp, color = Color.Black.copy(alpha = 0.14f), offset = DpOffset(0.dp, 6.dp))

/** What the user can do on the card page. */
class CardPageActions(
    val next: () -> Unit,
    val back: () -> Unit,
    val restart: () -> Unit,
    val allowLocation: () -> Unit,
    val refuseLocation: () -> Unit,
    /** In metres. */
    val setRange: (Double) -> Unit,
)

/** The home page: one card, the distance band below it, and room beside the band for the two corner icons. */
@Composable
fun CardPage(
    state: CardPageState,
    band: Band,
    actions: CardPageActions,
    style: Style = Mediterranean,
) {
    // Distances from the 390 x 844 artboards, less their status bar (47) and gesture bar (34).
    val pulse = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    // Points at the slider, which the user then drags (P-20).
    val widen: () -> Unit = {
        scope.launch {
            pulse.animateTo(1f, tween(durationMillis = 200))
            pulse.animateTo(0f, tween(durationMillis = 300))
        }
    }
    Box(Modifier.fillMaxSize().background(style.ground).safeDrawingPadding()) {
        Box(Modifier.padding(start = 28.dp, end = 28.dp, top = 25.dp, bottom = 134.dp)) {
            SwipeDeck(state, actions.next, actions.back, actions.restart) { page, restart ->
                when (page) {
                    Page.Loading -> LoadingCard(style)
                    Page.Offline -> OfflineCard(style)
                    Page.AskLocation -> AskLocationCard(style, actions)
                    is Page.NoneInRange -> NoneInRangeCard(page.range, style, widen)
                    Page.AllSeen -> AllSeenCard(style, restart, widen)
                    is Page.Found -> PlaceCard(page.card, style)
                }
            }
        }
        DistanceBand(
            band,
            pulse::value,
            actions.setRange,
            style,
            Modifier.align(Alignment.BottomStart).padding(start = 18.dp, end = 70.dp, bottom = 66.dp),
        )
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

/** N-2: comes before Android's own dialog, once. */
@Composable
private fun AskLocationCard(
    style: Style,
    actions: CardPageActions,
) {
    CardSurface(style, style.message) {
        Column(
            Modifier.align(Alignment.Center).padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MessageTitle(stringResource(R.string.location_title), style)
            val body = TextStyle(style.quietInk, fontSize = 15.sp, lineHeight = 24.sp)
            BasicText(stringResource(R.string.location_why), style = body)
            BasicText(stringResource(R.string.location_or_not), style = body)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), Arrangement.SpaceEvenly) {
                TextButton(stringResource(R.string.location_refuse), style.quietInk, actions.refuseLocation)
                TextButton(stringResource(R.string.location_allow), style.accent, actions.allowLocation)
            }
        }
    }
}

@Composable
private fun TextButton(
    text: String,
    colour: Color,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .defaultMinSize(minWidth = 88.dp, minHeight = 48.dp)
            .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text, style = TextStyle(colour, fontSize = 16.sp, fontWeight = FontWeight.Medium))
    }
}

@Composable
private fun MessageTitle(
    text: String,
    style: Style,
) {
    BasicText(text, style = TextStyle(style.ink, fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium))
}

/** Not one place in range (P-20). */
@Composable
private fun NoneInRangeCard(
    range: String,
    style: Style,
    onWiden: () -> Unit,
) {
    EndCard(stringResource(R.string.none_in_range, range), style) {
        IconButton(R.drawable.ic_widen, R.string.widen, style, onWiden)
    }
}

/** Every place in range was shown (P-20). */
@Composable
private fun AllSeenCard(
    style: Style,
    onRestart: () -> Unit,
    onWiden: () -> Unit,
) {
    EndCard(stringResource(R.string.all_seen_title), style) {
        IconButton(R.drawable.ic_restart, R.string.restart, style, onRestart)
        IconButton(R.drawable.ic_widen, R.string.widen, style, onWiden)
    }
}

@Composable
private fun EndCard(
    title: String,
    style: Style,
    buttons: @Composable () -> Unit,
) {
    CardSurface(style, style.message) {
        Column(
            Modifier.align(Alignment.Center).padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MessageTitle(title, style)
            Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) { buttons() }
        }
    }
}

@Composable
private fun IconButton(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    style: Style,
    onClick: () -> Unit,
) {
    Column(
        Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(painterResource(icon), contentDescription = null, Modifier.padding(14.dp))
        BasicText(stringResource(label), style = TextStyle(style.quietInk, fontSize = 13.sp))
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
            MessageTitle(stringResource(R.string.offline_title), style)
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
