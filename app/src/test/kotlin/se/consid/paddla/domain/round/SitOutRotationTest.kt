package se.consid.paddla.domain.round

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Test

class SitOutRotationTest {
    private val players = players(5)

    private fun satOut(vararg indices: Int) = Round(1, emptyList(), indices.map { players[it] })

    @Test
    fun `select - should pick nobody - when the count is zero`() {
        assertEquals(0, SitOutRotation(Random(1)).select(players, emptyList(), 0).size)
    }

    @Test
    fun `select - should pick the player who has not sat out - when all others have`() {
        val previous = listOf(satOut(0), satOut(1), satOut(3), satOut(4))

        assertEquals(listOf(players[2]), SitOutRotation(Random(1)).select(players, previous, 1))
    }

    @Test
    fun `select - should avoid the previous round - when everybody has sat out equally often`() {
        val previous = listOf(satOut(0, 1, 2), satOut(3, 4, 0), satOut(1, 2, 3), satOut(4))
        for (seed in 1..10) {
            val selected = SitOutRotation(Random(seed)).select(players, previous, 4)

            assertEquals("seed $seed", players.take(4), selected)
        }
    }
}
