package se.consid.paddla.domain.round

/** A schedule (one seating per round) and its scores; repeated partners matter more than repeated opponents. */
class ScoredSchedule(val seatings: List<IntArray>, val partnerScore: Int, val opponentScore: Int) :
    Comparable<ScoredSchedule> {
    /** True when a schedule with these scores is better than this one. Lower is better. Creates no objects. */
    fun isWorseThan(partnerScore: Int, opponentScore: Int): Boolean = partnerScore < this.partnerScore ||
        (partnerScore == this.partnerScore && opponentScore < this.opponentScore)

    override fun compareTo(other: ScoredSchedule): Int = when {
        isWorseThan(other.partnerScore, other.opponentScore) -> 1
        other.isWorseThan(partnerScore, opponentScore) -> -1
        else -> 0
    }
}
