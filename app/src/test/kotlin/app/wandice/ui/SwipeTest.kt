package app.wandice.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SwipeTest {
    private fun swipe(
        distance: Float,
        speed: Float,
    ) = swipeFrom(distance, speed, cardWidth = 334f)

    @Test
    fun `a slow drag far enough moves a card`() {
        assertEquals(Swipe.NEXT, swipe(distance = -120f, speed = 0f))
        assertEquals(Swipe.BACK, swipe(distance = 120f, speed = 0f))
    }

    @Test
    fun `a short flick moves a card`() {
        assertEquals(Swipe.NEXT, swipe(distance = -30f, speed = -900f))
        assertEquals(Swipe.BACK, swipe(distance = 30f, speed = 900f))
    }

    @Test
    fun `a short slow drag, a touch, and a card flicked back stay`() {
        assertEquals(null, swipe(distance = -60f, speed = 0f))
        assertEquals(null, swipe(distance = -4f, speed = -900f))
        assertEquals(null, swipe(distance = -200f, speed = 900f))
    }

    @Test
    fun `a card that cannot go gives a little, more the harder it is pulled, and never far`() {
        val pulls = listOf(10f, 50f, 100f, 300f, 2_000f).map(::give)
        assertEquals(pulls.sorted(), pulls)
        assertTrue(pulls.all { it in 5f..48f }, "$pulls")
        assertEquals(-give(50f), give(-50f))
    }
}
