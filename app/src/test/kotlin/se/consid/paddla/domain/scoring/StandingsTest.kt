package se.consid.paddla.domain.scoring

import org.junit.Assert.assertEquals
import org.junit.Test
import se.consid.paddla.domain.setup.Player

class StandingsTest {
    private fun rank(vararg players: Player, matches: List<ScoredMatch>) =
        Standings.rank(players.toList(), matches).map { it.position to it.player }

    @Test
    fun `rank - should share first position in entry order - when nothing has been scored`() {
        assertEquals(listOf(1 to bea, 1 to anna), rank(bea, anna, matches = emptyList()))
    }

    @Test
    fun `rank - should order by points - when points differ`() {
        val matches = listOf(scored(anna to bea, cia to dan, 15))

        assertEquals(listOf(1 to anna, 2 to cia), rank(cia, anna, matches = matches))
    }

    @Test
    fun `rank - should use head-to-head before difference - when two players have the same points`() {
        // Anna: 13 + 7 = 20 (-8). Cia: 11 + 9 = 20 (-8 too), so only their match can separate them.
        val matches = listOf(
            scored(anna to bea, cia to dan, 13),
            scored(anna to eva, bea to fia, 7),
            scored(cia to eva, dan to fia, 9)
        )

        assertEquals(listOf(1 to anna, 2 to cia), rank(cia, anna, matches = matches))
    }

    @Test
    fun `rank - should use difference - when head-to-head is even`() {
        // Both have 20 points and never met. Anna got them in one match, Cia in two.
        val matches = listOf(
            scored(anna to bea, dan to eva, 20),
            scored(cia to fia, dan to eva, 10),
            scored(cia to bea, dan to fia, 10)
        )

        assertEquals(listOf(1 to anna, 2 to cia), rank(cia, anna, matches = matches))
    }

    @Test
    fun `rank - should order by head-to-head among all tied players - when three players have the same points`() {
        // Each has 27 points. Anna beats Cia and Eva, Cia beats Eva. Cia and Eva have the same difference.
        val matches = listOf(
            scored(anna to bea, cia to dan, 14),
            scored(anna to bea, eva to dan, 13),
            scored(cia to bea, eva to fia, 14),
            scored(cia to bea, dan to fia, 3),
            scored(eva to bea, dan to fia, 6)
        )

        assertEquals(listOf(1 to anna, 2 to cia, 3 to eva), rank(eva, cia, anna, matches = matches))
    }

    @Test
    fun `rank - should share the position and skip the next - when players cannot be separated`() {
        val matches = listOf(scored(anna to bea, cia to dan, 15))

        assertEquals(listOf(1 to anna, 1 to bea, 3 to cia, 3 to dan), rank(anna, bea, cia, dan, matches = matches))
    }
}
