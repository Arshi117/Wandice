package app.wandice.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** docs/design/themes.md owns the colours; the code may not drift from it. */
class StyleTest {
    private val styleA =
        File(checkNotNull(System.getProperty("wandice.themes")))
            .readText()
            .substringAfter("## A · 地中海")
            .substringBefore("\n## ")

    private fun documented(role: String): String =
        Regex("""\| $role \|[^|]*\| `(#[0-9A-F]{6})`""").find(styleA)?.groupValues?.get(1)
            ?: error("themes.md, style A, has no colour for $role")

    private fun Color.hex(): String = "#%06X".format(toArgb() and 0xFFFFFF)

    @Test
    fun `style A uses the colours the design document names`() {
        assertEquals(documented("Ground"), Mediterranean.ground.hex())
        assertEquals(documented("Ink"), Mediterranean.ink.hex())
        assertEquals(documented("Accent"), Mediterranean.accent.hex())
    }

    @Test
    fun `style A rounds the card's corners as the design document says`() {
        val corner = Regex("""Card: corners (\d+) px""").find(styleA)!!.groupValues[1].toInt()
        assertEquals(corner.dp, Mediterranean.cardCorner)
    }
}
