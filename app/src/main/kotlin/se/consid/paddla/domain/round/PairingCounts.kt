package se.consid.paddla.domain.round

/**
 * Running count of partners and opponents over a schedule, with players given as indices. A "seating" is one round:
 * four seats per court, where seats 0 and 1 are one team and seats 2 and 3 the other.
 *
 * The scores are sums of squared counts. The number of pairings is fixed, so the lower the score, the more evenly
 * the pairings are spread.
 */
class PairingCounts(playerCount: Int) {
    private val partners = Array(playerCount) { IntArray(playerCount) }
    private val opponents = Array(playerCount) { IntArray(playerCount) }

    var partnerScore = 0
        private set
    var opponentScore = 0
        private set

    /** Adds ([sign] = 1) or removes ([sign] = -1) the match starting at seat [first]. */
    fun count(seating: IntArray, first: Int, sign: Int) {
        val a = seating[first]
        val b = seating[first + 1]
        val c = seating[first + 2]
        val d = seating[first + 3]
        partnerScore += change(partners, a, b, sign) + change(partners, c, d, sign)
        opponentScore += change(opponents, a, c, sign) + change(opponents, a, d, sign) +
            change(opponents, b, c, sign) + change(opponents, b, d, sign)
    }

    /** Updates one pair and returns how much its square changed. */
    private fun change(table: Array<IntArray>, x: Int, y: Int, sign: Int): Int {
        val low = minOf(x, y)
        val high = maxOf(x, y)
        val old = table[low][high]
        table[low][high] = old + sign
        return 2 * old * sign + 1
    }
}
