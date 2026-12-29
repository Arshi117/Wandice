package app.wandice.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.wandice.R
import app.wandice.core.Band
import app.wandice.core.Range
import app.wandice.core.Start
import app.wandice.core.Tick
import kotlin.math.abs

/** The band below the card: the start point, and the distance when there is one to measure from (P-08, P-09). */
@Composable
internal fun DistanceBand(
    band: Band,
    /** From 0 to 1: how far the thumb has grown because of 扩大范围. */
    pulse: () -> Float,
    onRange: (Double) -> Unit,
    style: Style,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().height(44.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StartIcon(band.start)
        val range = band.range
        if (range != null && band.start != Start.NONE) {
            // Kept until the new range arrives, so that the thumb does not jump back for a moment.
            var dragged by remember(range) { mutableStateOf<Double?>(null) }
            val shown = dragged ?: range
            val locating = band.start == Start.LOCATING
            DistanceSlider(
                shown,
                enabled = !locating,
                pulse,
                onMove = { dragged = it },
                onDone = onRange,
                style,
                Modifier.weight(1f),
            )
            DistanceNumber(Range.inWords(shown), style, if (locating) 0.33f else 1f)
        }
    }
}

/** Shows which start point is in use. It opens nothing until places can be searched. */
@Composable
private fun StartIcon(start: Start) {
    val alpha =
        if (start == Start.LOCATING) {
            rememberInfiniteTransition()
                .animateFloat(0.7f, 0.25f, infiniteRepeatable(tween(durationMillis = 700), RepeatMode.Reverse))
        } else {
            null
        }
    Image(
        painterResource(if (start == Start.NONE) R.drawable.ic_start_none else R.drawable.ic_start_here),
        stringResource(
            when (start) {
                Start.NONE -> R.string.start_none
                Start.LOCATING -> R.string.start_locating
                Start.HERE -> R.string.start_here
            },
        ),
        Modifier.padding(10.dp).graphicsLayer { this.alpha = alpha?.value ?: 1f },
    )
}

@Composable
private fun DistanceNumber(
    text: String,
    style: Style,
    alpha: Float,
) {
    val look =
        TextStyle(style.ink.copy(alpha = alpha), fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
    // As wide as the widest number, or the slider would change its length under the finger.
    val measurer = rememberTextMeasurer()
    val widest = remember(look.fontSize, LocalDensity.current) { measurer.measure("8.8 km", look).size.width }
    val width = with(LocalDensity.current) { widest.toDp() }
    // The slider already says it to a screen reader.
    BasicText(text, Modifier.widthIn(min = width).clearAndSetSemantics {}, look, softWrap = false)
}

private val thumbRadius = 8.dp
private val grownThumbRadius = 12.dp

/** Touching this close to the thumb takes hold of it where it is; anywhere else brings it to the finger. */
private val holdRadius = 22.dp

@Composable
private fun DistanceSlider(
    metres: Double,
    enabled: Boolean,
    pulse: () -> Float,
    onMove: (Double?) -> Unit,
    onDone: (Double) -> Unit,
    style: Style,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    var held by remember { mutableStateOf(false) }
    val grown by animateFloatAsState(if (held) 1f else 0f, tween(durationMillis = 120))
    val now by rememberUpdatedState(metres)
    val move by rememberUpdatedState(onMove)
    val done by rememberUpdatedState(onDone)

    fun moveTo(new: Double) {
        // D-14; the system's touch feedback setting decides whether it is felt.
        when (Range.tick(now, new)) {
            Tick.STEP -> view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            Tick.END -> view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            null -> Unit
        }
        move(new)
    }

    val label = stringResource(R.string.distance)
    Canvas(
        modifier
            .fillMaxHeight()
            .semantics {
                contentDescription = label
                stateDescription = Range.inWords(metres)
                progressBarRangeInfo = ProgressBarRangeInfo(Range.fractionOf(metres), 0f..1f)
                if (enabled) {
                    setProgress { fraction -> true.also { done(Range.at(fraction)) } }
                } else {
                    disabled()
                }
            }.pointerInput(enabled) {
                if (!enabled) return@pointerInput
                val inset = thumbRadius.toPx()
                val length = size.width - 2 * inset
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val thumb = inset + Range.fractionOf(now) * length
                    val offset = if (abs(down.position.x - thumb) <= holdRadius.toPx()) thumb - down.position.x else 0f
                    var last = now

                    fun follow(x: Float) {
                        // Measured from the last move: the new value is only shown with the next frame.
                        val new = Range.at((x + offset - inset) / length)
                        if (new != last) moveTo(new)
                        last = new
                    }
                    held = true
                    try {
                        follow(down.position.x)
                        val lifted =
                            drag(down.id) {
                                follow(it.position.x)
                                it.consume()
                            }
                        if (lifted) done(last) else move(null)
                    } finally {
                        held = false
                    }
                }
            },
    ) {
        val radius = thumbRadius.toPx()
        val thumb = Offset(radius + Range.fractionOf(metres) * (size.width - 2 * radius), center.y)
        val alpha = if (enabled) 1f else 0.3f
        drawLine(style.ink.copy(alpha = alpha), Offset(0f, center.y), Offset(size.width, center.y), 2.dp.toPx())
        val size = radius + (grownThumbRadius.toPx() - radius) * maxOf(grown, pulse())
        drawCircle(style.ground, size + 4.dp.toPx(), thumb, alpha = 0.9f)
        drawCircle(style.accent, size, thumb, alpha = alpha)
    }
}
