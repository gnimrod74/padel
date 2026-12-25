package se.consid.paddla.domain.scoring

import se.consid.paddla.domain.setup.Player

/** What one player has collected: every player receives the points of their team (FR-11). */
data class PlayerTotals(val player: Player, val points: Int, val difference: Int) {
    companion object {
        fun of(player: Player, matches: List<ScoredMatch>): PlayerTotals {
            var points = 0
            var difference = 0
            matches.forEach {
                val side = it.sideOf(player) ?: return@forEach
                points += it.result.score(side)
                difference += it.difference(side)
            }
            return PlayerTotals(player, points, difference)
        }
    }
}
