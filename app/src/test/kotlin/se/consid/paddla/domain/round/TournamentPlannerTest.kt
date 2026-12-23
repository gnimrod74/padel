package se.consid.paddla.domain.round

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import se.consid.paddla.domain.setup.TournamentConfig

private val SEEDS = 1..5

class TournamentPlannerTest {
    @Test
    fun `plan - should use every player exactly once - when there are 5 to 16 players`() {
        for (count in 5..16) {
            val config = config(count)
            generate(config, seed = 1).forEach { round ->
                val all = round.matches.flatMap { it.players } + round.sittingOut
                assertEquals("$count players", config.players.sortedBy { it.name }, all.sortedBy { it.name })
                assertEquals("$count players", config.courts, round.matches.size)
            }
        }
    }

    @Test
    fun `plan - should number rounds and courts from one - when rounds are generated`() {
        val rounds = generate(config(9), seed = 1)

        assertEquals((1..8).toList(), rounds.map { it.number })
        rounds.forEach { round -> assertEquals(listOf(1, 2), round.matches.map { it.court }) }
    }

    @Test
    fun `plan - should not sit anybody out twice before all have sat out once - when there are sit-outs`() {
        for (count in 5..16) {
            for (courts in 1..count / 4) {
                val config = config(count, courts, rounds = 2 * count)
                val timesSatOut = config.players.associateWith { 0 }.toMutableMap()
                generate(config, seed = 1).forEach { round ->
                    round.sittingOut.forEach { timesSatOut[it] = timesSatOut.getValue(it) + 1 }
                    val spread = timesSatOut.values.max() - timesSatOut.values.min()
                    assertTrue("$count players, $courts courts", spread <= 1)
                }
            }
        }
    }

    @Test
    fun `plan - should never repeat a partner for N-1 rounds - when everybody plays`() {
        for (count in listOf(8, 12, 16)) {
            for (seed in SEEDS) {
                val partnerships = generate(config(count), seed)
                    .flatMap { it.matches }
                    .flatMap { listOf(it.home.players.toSet(), it.away.players.toSet()) }

                assertEquals("$count players, seed $seed", count * (count - 1) / 2, partnerships.toSet().size)
                assertEquals("$count players, seed $seed", partnerships.size, partnerships.toSet().size)
            }
        }
    }

    @Test
    fun `plan - should never repeat a partner - when there are 5 to 16 players and default rounds`() {
        for (count in 5..16) {
            val partnerships = generate(config(count), seed = 1)
                .flatMap { it.matches }
                .flatMap { listOf(it.home.players.toSet(), it.away.players.toSet()) }

            assertEquals("$count players", partnerships.size, partnerships.toSet().size)
        }
    }

    @Test
    fun `plan - should meet every opponent exactly twice - when eight players play seven rounds`() {
        for (seed in SEEDS) {
            assertEquals("seed $seed", setOf(2), opponentCounts(config(8), seed).toSet())
        }
    }

    @Test
    fun `plan - should keep repeated opponents low - when there are 12 or 16 players`() {
        for (count in listOf(12, 16)) {
            val counts = opponentCounts(config(count), seed = 1)

            assertTrue("$count players: $counts", counts.max() <= 4)
        }
    }

    private fun opponentCounts(config: TournamentConfig, seed: Int): List<Int> {
        val history = PairingHistory(generate(config, seed))
        return config.players.flatMapIndexed { i, a ->
            config.players.drop(i + 1).map { b -> history.opponentCount(a, b) }
        }
    }
}
