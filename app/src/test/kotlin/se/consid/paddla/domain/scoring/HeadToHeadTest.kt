package se.consid.paddla.domain.scoring

import org.junit.Assert.assertEquals
import org.junit.Test

class HeadToHeadTest {
    private val headToHead = HeadToHead(
        listOf(
            scored(anna to bea, cia to dan, 15),
            scored(anna to cia, bea to dan, 12),
            scored(anna to eva, cia to fia, 10)
        )
    )

    @Test
    fun `balance - should be wins minus losses - when the rival was on the other team`() {
        assertEquals(0, headToHead.balance(anna, setOf(cia)))
        assertEquals(0, headToHead.balance(anna, setOf(bea)))
        assertEquals(1, headToHead.balance(bea, setOf(cia)))
    }

    @Test
    fun `balance - should count a match once - when two rivals were on the other team`() {
        assertEquals(0, headToHead.balance(anna, setOf(cia, dan)))
        assertEquals(1, headToHead.balance(bea, setOf(cia, dan)))
    }

    @Test
    fun `balance - should be zero - when the players have never faced each other`() {
        assertEquals(0, headToHead.balance(eva, setOf(anna)))
    }
}
