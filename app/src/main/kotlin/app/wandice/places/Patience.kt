package app.wandice.places

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.seconds

private val SHORTEST_WAIT = 1.seconds
private val LONGEST_WAIT = 30.seconds

/** How long to leave the server alone after it could not be reached. */
class Patience(
    /** Whether the phone has a network now, and every change of it. */
    private val online: Flow<Boolean>,
) {
    private var wait = SHORTEST_WAIT

    fun answered() {
        wait = SHORTEST_WAIT
    }

    suspend fun afterFailure() {
        if (online.first()) {
            // There is a network but no answer: ask again, less and less often.
            delay(wait)
            wait = (wait * 2).coerceAtMost(LONGEST_WAIT)
        } else {
            online.first { it }
            wait = SHORTEST_WAIT
        }
    }
}
