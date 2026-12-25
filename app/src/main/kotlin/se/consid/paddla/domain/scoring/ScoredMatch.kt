package se.consid.paddla.domain.scoring

import se.consid.paddla.domain.round.Match
import se.consid.paddla.domain.round.Team
import se.consid.paddla.domain.setup.Player

/** A match that has been played, with its result. */
data class ScoredMatch(val match: Match, val result: MatchResult) {
    fun sideOf(player: Player): Side? = when (player) {
        in match.home.players -> Side.HOME
        in match.away.players -> Side.AWAY
        else -> null
    }

    fun team(side: Side): Team = if (side == Side.HOME) match.home else match.away

    /** Points scored by [side] minus points scored against it. */
    fun difference(side: Side): Int = 2 * result.score(side) - result.total
}
