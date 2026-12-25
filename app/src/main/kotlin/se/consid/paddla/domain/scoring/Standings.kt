package se.consid.paddla.domain.scoring

import se.consid.paddla.domain.setup.Player

/** One line of the leaderboard. Players that cannot be separated have the same [position]. */
data class Standing(val position: Int, val player: Player, val points: Int, val difference: Int)

/**
 * Ranks players by points (FR-14). Ties are broken by head-to-head among all players with the same points, then by
 * points difference (FR-15).
 */
object Standings {
    fun rank(players: List<Player>, matches: List<ScoredMatch>): List<Standing> {
        val totals = players.map { PlayerTotals.of(it, matches) }
        val headToHead = HeadToHead(matches)
        val balances = totals.groupBy { it.points }.values.flatMap { tied ->
            val rivals = tied.map { it.player }.toSet()
            rivals.map { it to headToHead.balance(it, rivals - it) }
        }.toMap()
        val order = compareByDescending<PlayerTotals> { it.points }
            .thenByDescending { balances.getValue(it.player) }
            .thenByDescending { it.difference }
        // The sort is stable, so players sharing a position stay in the order they were entered.
        val sorted = totals.sortedWith(order)
        var position = 1
        return sorted.mapIndexed { index, it ->
            if (index > 0 && order.compare(sorted[index - 1], it) != 0) position = index + 1
            Standing(position, it.player, it.points, it.difference)
        }
    }
}
