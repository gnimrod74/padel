package se.consid.paddla.domain.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MatchResultTest {
    @Test
    fun `score - should derive the other side - when one side is entered`() {
        val result = MatchResult(Side.AWAY, 9, 24)

        assertEquals(15, result.home)
        assertEquals(9, result.away)
    }

    @Test
    fun `score - should allow the bounds - when a team takes nothing or everything`() {
        assertEquals(24, MatchResult(Side.HOME, 0, 24).away)
        assertEquals(0, MatchResult(Side.HOME, 24, 24).away)
    }

    @Test
    fun `constructor - should reject the score - when it is outside 0 to total`() {
        assertThrows(IllegalArgumentException::class.java) { MatchResult(Side.HOME, -1, 24) }
        assertThrows(IllegalArgumentException::class.java) { MatchResult(Side.HOME, 25, 24) }
    }
}
