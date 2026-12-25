package se.consid.paddla.domain.scoring

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerTotalsTest {
    @Test
    fun `of - should add up the team's points - when the player has played on both sides`() {
        val matches = listOf(
            scored(anna to bea, cia to dan, 15),
            scored(cia to eva, anna to dan, 14)
        )

        assertEquals(PlayerTotals(anna, 25, 2), PlayerTotals.of(anna, matches))
    }

    @Test
    fun `of - should be zero - when the player has sat out`() {
        assertEquals(PlayerTotals(eva, 0, 0), PlayerTotals.of(eva, listOf(scored(anna to bea, cia to dan, 15))))
    }
}
