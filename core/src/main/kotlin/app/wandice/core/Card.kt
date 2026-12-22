package app.wandice.core

import java.time.LocalTime
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

/** Everything one card shows, ready to be laid out. */
data class Card(
    val name: String,
    val chineseName: String?,
    val introduction: String,
    /** Distance, rating and cost; what a source does not know is "—" (P-03). */
    val facts: String,
    val illustration: Illustration,
)

fun cardFor(
    place: Place,
    start: StartPoint,
    illustration: Illustration,
): Card =
    Card(
        name = place.name,
        chineseName = place.chineseName,
        introduction = place.kind.introduction,
        facts = "${distanceInWords(start.metresTo(place))} · ★ — · 人均 —",
        illustration = illustration,
    )

/** "80 米", "1.2 公里", "12 公里": as exact as is useful on foot. */
fun distanceInWords(metres: Double): String {
    val tens = (metres / 10).roundToInt().coerceAtLeast(1) * 10
    val km = metres / 1000
    return when {
        tens < 1000 -> "$tens 米"
        km < 9.95 -> "${String.format(Locale.ROOT, "%.1f", km).removeSuffix(".0")} 公里"
        else -> "${km.roundToInt()} 公里"
    }
}

/** Our own drawings: three for each meal and three for going out (P-02). */
data class Illustration(
    val set: Set,
    val number: Int,
) {
    enum class Set { BREAKFAST, LUNCH, DINNER, PLAY }

    companion object {
        const val PER_SET = 3
    }
}

/** Picks a card's drawing: by the time of day for food (P-02), and never the same one twice in a row. */
class IllustrationPicker(
    private val random: Random,
) {
    private var last: Illustration? = null

    fun pick(
        category: Category,
        now: LocalTime,
    ): Illustration {
        val set = if (category == Category.PLAY) Illustration.Set.PLAY else mealAt(now)
        val choices = (1..Illustration.PER_SET).map { Illustration(set, it) } - setOfNotNull(last)
        return choices.random(random).also { last = it }
    }

    /** The hours the owner swiped with in the WD-36 spike. */
    private fun mealAt(now: LocalTime): Illustration.Set =
        when {
            now < LocalTime.of(10, 30) -> Illustration.Set.BREAKFAST
            now < LocalTime.of(16, 0) -> Illustration.Set.LUNCH
            else -> Illustration.Set.DINNER
        }
}
