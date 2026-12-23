package se.consid.paddla.domain.round

import kotlin.random.Random
import se.consid.paddla.domain.setup.Player
import se.consid.paddla.domain.setup.SetupDefaults
import se.consid.paddla.domain.setup.TournamentConfig

private const val ATTEMPTS = 4
private const val ITERATIONS_PER_ATTEMPT = 125_000

/**
 * Plans all rounds of a tournament at once, so that partners and opponents can be balanced over the whole of it
 * (FR-7, FR-8). Each attempt decides the sit-outs, builds a first schedule and optimizes it; the best one wins.
 */
class TournamentPlanner(private val random: Random = Random.Default) {
    fun plan(config: TournamentConfig): List<Round> {
        // Shuffled so that the order in which names were entered does not decide who meets whom.
        val players = config.players.shuffled(random)
        val optimizer = ScheduleOptimizer(players.size, random)
        val (sittingOut, schedule) = (1..ATTEMPTS)
            .map {
                val sitOuts = sitOuts(players, config)
                sitOuts to optimizer.optimize(firstSchedule(players, sitOuts), ITERATIONS_PER_ATTEMPT)
            }
            .minBy { it.second }
        return schedule.seatings.mapIndexed { index, seating ->
            Round(index + 1, toMatches(seating, players), config.players.filter { it in sittingOut[index] })
        }
    }

    private fun sitOuts(players: List<Player>, config: TournamentConfig): List<List<Player>> {
        val rotation = SitOutRotation(random)
        val rounds = mutableListOf<Round>()
        repeat(config.rounds) {
            rounds += Round(it + 1, emptyList(), rotation.select(players, rounds, config.sitOutPerRound))
        }
        return rounds.map { it.sittingOut }
    }

    /**
     * When everybody plays, partners follow a [CircleSchedule], which has no repeated partner for N - 1 rounds.
     * With sit-outs the players are simply seated in random order.
     */
    private fun firstSchedule(players: List<Player>, sitOuts: List<List<Player>>): List<IntArray> =
        sitOuts.mapIndexed { round, sittingOut -> firstSeating(players, round, sittingOut).toIntArray() }

    private fun firstSeating(players: List<Player>, round: Int, sittingOut: List<Player>): List<Int> {
        val everybodyPlays = sittingOut.isEmpty() && players.size % SetupDefaults.PLAYERS_PER_COURT == 0
        return if (everybodyPlays) {
            CircleSchedule(players.indices.toList()).pairs(round).flatMap { it.toList() }
        } else {
            players.indices.filter { players[it] !in sittingOut }.shuffled(random)
        }
    }

    private fun toMatches(seating: IntArray, players: List<Player>): List<Match> = seating.map { players[it] }
        .chunked(SetupDefaults.PLAYERS_PER_COURT)
        .mapIndexed { court, (a, b, c, d) -> Match(court + 1, Team(a, b), Team(c, d)) }
}
