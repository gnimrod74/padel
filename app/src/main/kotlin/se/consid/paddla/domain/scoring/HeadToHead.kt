package se.consid.paddla.domain.scoring

import kotlin.math.sign
import se.consid.paddla.domain.setup.Player

/** Results between players who are tied on points (FR-15a). */
class HeadToHead(private val matches: List<ScoredMatch>) {
    /**
     * Matches won minus matches lost by [player] against [rivals]. A match counts once if at least one rival was on
     * the other team. Partnering a rival says nothing about which of the two is better.
     */
    fun balance(player: Player, rivals: Set<Player>): Int = matches.sumOf { match ->
        val side = match.sideOf(player)
        val facedRival = side != null &&
            rivals.any { rival -> match.sideOf(rival).let { it != null && it != side } }
        if (facedRival) match.difference(checkNotNull(side)).sign else 0
    }
}
