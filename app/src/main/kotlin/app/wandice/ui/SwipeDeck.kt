package app.wandice.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import app.wandice.R
import app.wandice.core.CardPageState
import app.wandice.core.Page
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** A card on its way out. It no longer takes part, so the next swipe can start at once. */
private class Leaving(
    val page: Page,
    val offset: Animatable<Float, *>,
)

/** The card tilts as it moves; Card-FirstBounce: 2.5 degrees at 36 px. */
private const val TILT_PER_DP = 2.5f / 36f
private const val LARGEST_TILT = 12f

/**
 * The current card under the finger and the one beneath it (P-04).
 *
 * The drag is read on the box around the cards, which stays still. Read on the moving card, a slow drag
 * cancels itself out (WD-26).
 */
@Composable
internal fun SwipeDeck(
    state: CardPageState,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onRestart: () -> Unit,
    page: @Composable (Page, restart: () -> Unit) -> Unit,
) {
    val current by rememberUpdatedState(state)
    val density = LocalDensity.current.density
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var width by remember { mutableIntStateOf(0) }
    var drag by remember { mutableFloatStateOf(0f) }
    var settling by remember { mutableStateOf<Job?>(null) }
    val leaving = remember { mutableStateListOf<Leaving>() }

    fun offset(): Float {
        val free = if (drag < 0) current.next != null else current.previous != null
        return if (free) drag else give(drag / density) * density
    }

    fun send(
        swipe: Swipe,
        move: () -> Unit,
    ) {
        // D-14: a light tap for next and back, one vibration for the end card. The system's touch feedback
        // setting decides whether it is felt.
        val atTheEnd = swipe == Swipe.NEXT && current.next == Page.AllSeen
        view.performHapticFeedback(
            if (atTheEnd) HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.CONTEXT_CLICK,
        )
        settling?.cancel()
        val card = Leaving(current.current, Animatable(offset()))
        leaving += card
        drag = 0f
        move()
        scope.launch {
            val away = if (swipe == Swipe.NEXT) -1.5f * width else 1.5f * width
            card.offset.animateTo(away, tween(durationMillis = 260, easing = LinearOutSlowInEasing))
            leaving -= card
        }
    }

    fun next() {
        if (current.next != null) send(Swipe.NEXT, onNext)
    }

    fun back() {
        if (current.previous != null) send(Swipe.BACK, onBack)
    }

    fun released(speed: Float) {
        val swipe = swipeFrom(drag / density, speed / density, width / density)
        when {
            swipe == Swipe.NEXT && current.next != null -> next()
            swipe == Swipe.BACK && current.previous != null -> back()
            else -> settling = scope.launch { animate(drag, 0f) { value, _ -> drag = value } }
        }
    }

    val restart = { send(Swipe.NEXT, onRestart) }
    val actions =
        listOf(
            CustomAccessibilityAction(stringResource(R.string.next_card)) { true.also { next() } },
            CustomAccessibilityAction(stringResource(R.string.previous_card)) { true.also { back() } },
        )

    Box(
        Modifier
            .fillMaxSize()
            .onSizeChanged { width = it.width }
            .draggable(
                state =
                    rememberDraggableState {
                        settling?.cancel()
                        drag += it
                    },
                orientation = Orientation.Horizontal,
                onDragStopped = { released(it) },
            ),
    ) {
        val towardsBack by remember { derivedStateOf { drag > 0 } }
        val beneath =
            if (towardsBack) {
                state.previous?.let {
                    state.index - 1 to it
                }
            } else {
                state.next?.let { state.index + 1 to it }
            }
        // One loop and one key per card, so the card beneath becomes the current one without being built again.
        for ((index, content) in listOfNotNull(beneath, state.index to state.current)) {
            key(index) {
                val isCurrent = index == state.index
                Box(
                    if (isCurrent) {
                        Modifier
                            .moved { offset() }
                            .semantics(mergeDescendants = true) { customActions = actions }
                    } else {
                        // Hidden until the card above moves, so that their shadows do not add up.
                        Modifier.drawWithContent { if (drag != 0f) drawContent() }.clearAndSetSemantics {}
                    },
                ) { page(content, restart) }
            }
        }
        for (card in leaving) {
            key(card) {
                Box(Modifier.moved { card.offset.value }.clearAndSetSemantics {}) { page(card.page) {} }
            }
        }
    }
}

private fun Modifier.moved(offset: () -> Float): Modifier =
    graphicsLayer {
        translationX = offset()
        rotationZ = (translationX / density * TILT_PER_DP).coerceIn(-LARGEST_TILT, LARGEST_TILT)
    }
