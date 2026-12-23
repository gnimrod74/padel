package se.consid.paddla.domain.round

import kotlin.random.Random
import se.consid.paddla.domain.setup.SetupDefaults
import se.consid.paddla.domain.setup.TournamentConfig

/**
 * Generates the rounds of one tournament, one at a time. When everybody plays, partners follow a [CircleSchedule],
 * which guarantees no repeated partner for N - 1 rounds. With sit-outs, partners are searched for instead.
 */
class RoundGenerator(private val config: TournamentConfig, random: Random = Random.Default) {
    private val players = config.players.shuffled(random)
    private val sitOutRotation = SitOutRotation(random)
    private val teamAssigner = TeamAssigner(OrderOptimizer(random))

    fun next(previous: List<Round>): Round {
        val sittingOut = sitOutRotation.select(config.players, previous, config.sitOutPerRound)
        val history = PairingHistory(previous)
        val everybodyPlays = sittingOut.isEmpty() && players.size % SetupDefaults.PLAYERS_PER_COURT == 0
        val matches = if (everybodyPlays) {
            val teams = CircleSchedule(players).pairs(previous.size).map { Team(it.first, it.second) }
            teamAssigner.matchUp(teams, history)
        } else {
            teamAssigner.assign(players - sittingOut.toSet(), history)
        }
        return Round(previous.size + 1, matches, sittingOut)
    }
}
