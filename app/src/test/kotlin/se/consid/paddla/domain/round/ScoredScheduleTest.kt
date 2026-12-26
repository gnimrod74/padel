package se.consid.paddla.domain.round

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoredScheduleTest {
    private fun scored(partnerScore: Int, opponentScore: Int) = ScoredSchedule(emptyList(), partnerScore, opponentScore)

    @Test
    fun `isWorseThan - should decide by partner score first - when partner scores differ`() {
        assertTrue(scored(2, 0).isWorseThan(1, 9))
        assertFalse(scored(1, 9).isWorseThan(2, 0))
    }

    @Test
    fun `isWorseThan - should decide by opponent score - when partner scores are equal`() {
        assertTrue(scored(1, 3).isWorseThan(1, 2))
        assertFalse(scored(1, 2).isWorseThan(1, 3))
    }

    @Test
    fun `isWorseThan - should be false - when both scores are equal`() {
        assertFalse(scored(1, 2).isWorseThan(1, 2))
    }

    @Test
    fun `compareTo - should order the better schedule first - when scores differ`() {
        assertTrue(scored(1, 9) < scored(2, 0))
        assertTrue(scored(1, 3) > scored(1, 2))
        assertEquals(0, scored(1, 2).compareTo(scored(1, 2)))
    }
}
