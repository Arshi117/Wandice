package app.wandice.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import app.wandice.R
import app.wandice.core.Illustration

/** The paper the illustrations are drawn on; parts of them are painted in it, so it fills the whole card. */
val illustrationPaper = Color(0xFFF3ECDF)

private const val WIDTH = 334f
private const val HEIGHT = 440f

private val drawings =
    mapOf(
        Illustration.Set.BREAKFAST to
            listOf(R.drawable.illus_breakfast_1, R.drawable.illus_breakfast_2, R.drawable.illus_breakfast_3),
        Illustration.Set.LUNCH to listOf(R.drawable.illus_lunch_1, R.drawable.illus_lunch_2, R.drawable.illus_lunch_3),
        Illustration.Set.DINNER to
            listOf(R.drawable.illus_dinner_1, R.drawable.illus_dinner_2, R.drawable.illus_dinner_3),
        Illustration.Set.PLAY to listOf(R.drawable.illus_play_1, R.drawable.illus_play_2, R.drawable.illus_play_3),
    )

/** The one drawing with a word in it, a shop sign: Android drawables cannot hold text. */
private val withSign = Illustration(Illustration.Set.BREAKFAST, 2)

@Composable
fun IllustrationImage(
    illustration: Illustration,
    style: Style,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(drawings.getValue(illustration.set)[illustration.number - 1]),
        contentDescription = null,
        modifier =
            modifier
                .aspectRatio(WIDTH / HEIGHT)
                .then(if (illustration == withSign) Modifier.sign(style) else Modifier),
    )
}

@Composable
private fun Modifier.sign(style: Style): Modifier {
    val word = stringResource(R.string.illustration_breakfast_sign)
    val measurer = rememberTextMeasurer()
    return drawWithContent {
        drawContent()
        val unit = size.width / WIDTH
        val text =
            measurer.measure(
                word,
                TextStyle(color = style.accent, fontSize = (19 * unit).toSp(), fontWeight = FontWeight.Bold),
            )
        drawText(text, topLeft = Offset(240 * unit - text.size.width / 2f, 250 * unit - text.firstBaseline))
    }
}
