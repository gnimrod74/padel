package se.consid.paddla.domain.round

import kotlin.random.Random
import se.consid.paddla.domain.setup.Player

/**
 * Picks who sits out (FR-2): those who have sat out the fewest times, so nobody sits out twice before everyone has
 * sat out once. Among equals, players who did not sit out the previous round go first, then it is random.
 */
class SitOutRotation(private val random: Random) {
    fun select(players: List<Player>, previousSitOuts: List<List<Player>>, count: Int): List<Player> {
        val timesSatOut = previousSitOuts.flatten().groupingBy { it }.eachCount()
        val satOutLast = previousSitOuts.lastOrNull().orEmpty().toSet()
        val chosen = players.shuffled(random)
            .sortedWith(compareBy({ timesSatOut[it] ?: 0 }, { it in satOutLast }))
            .take(count)
            .toSet()
        return players.filter { it in chosen }
    }
}
