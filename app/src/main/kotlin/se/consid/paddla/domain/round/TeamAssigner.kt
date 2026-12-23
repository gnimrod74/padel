package se.consid.paddla.domain.round

import se.consid.paddla.domain.setup.Player

private const val PARTNER_WEIGHT = 1000

/**
 * Puts players on courts as two teams of two (FR-7, FR-8). Repeating a partner is far more expensive than repeating
 * an opponent, and costs grow with the square of the count so that repeats are spread between players.
 */
class TeamAssigner(private val optimizer: OrderOptimizer) {
    /** Chooses both partners and opponents. The number of [players] must be a multiple of four. */
    fun assign(players: List<Player>, history: PairingHistory): List<Match> {
        val order = optimizer.optimize(players) { cost(toMatches(toTeams(it)), history) }
        return toMatches(toTeams(order))
    }

    /** Chooses opponents for teams that are already decided. The number of [teams] must be even. */
    fun matchUp(teams: List<Team>, history: PairingHistory): List<Match> {
        val order = optimizer.optimize(teams) { cost(toMatches(it), history) }
        return toMatches(order)
    }

    private fun toTeams(players: List<Player>): List<Team> = players.chunked(2) { Team(it[0], it[1]) }

    private fun toMatches(teams: List<Team>): List<Match> =
        teams.chunked(2).mapIndexed { index, (home, away) -> Match(index + 1, home, away) }

    private fun cost(matches: List<Match>, history: PairingHistory): Int = matches.sumOf { match ->
        val partners = listOf(match.home, match.away).sumOf { square(history.partnerCount(it.first, it.second)) }
        val opponents = match.home.players.sumOf { home ->
            match.away.players.sumOf { away -> square(history.opponentCount(home, away)) }
        }
        partners * PARTNER_WEIGHT + opponents
    }

    private fun square(value: Int) = value * value
}
