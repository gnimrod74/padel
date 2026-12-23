package se.consid.paddla.domain.round

import kotlin.math.exp
import kotlin.math.pow
import kotlin.random.Random
import se.consid.paddla.domain.setup.SetupDefaults

private const val PARTNER_WEIGHT = 4
private const val START_TEMPERATURE = 8.0
private const val END_TEMPERATURE = 1.0

/** A schedule (one seating per round) and its scores; repeated partners matter more than repeated opponents. */
class ScoredSchedule(val seatings: List<IntArray>, val partnerScore: Int, val opponentScore: Int) :
    Comparable<ScoredSchedule> {
    override fun compareTo(other: ScoredSchedule): Int =
        compareValuesBy(this, other, { it.partnerScore }, { it.opponentScore })
}

/**
 * Improves a whole schedule by simulated annealing: makes one swap in one round at a time, keeps changes that help
 * and, less and less often, changes that do not. Who sits out is never changed. The result is never worse than the
 * start, see [ScoredSchedule] and [PairingCounts] for what is measured.
 */
class ScheduleOptimizer(private val playerCount: Int, private val random: Random) {
    fun optimize(start: List<IntArray>, iterations: Int): ScoredSchedule {
        val seatings = start.map { it.copyOf() }
        val counts = PairingCounts(playerCount)
        seatings.forEach { countAll(counts, it, 1) }
        var best = snapshot(seatings, counts)
        var cost = cost(counts)
        repeat(iterations) { step ->
            val temperature = temperature(step, iterations)
            val seating = seatings[random.nextInt(seatings.size)]
            // Swapping two whole teams changes opponents but keeps partners, which single swaps cannot do without
            // passing through repeated partners. No objects are created here, as that is slow on Android.
            val teams = random.nextBoolean()
            val size = if (teams) 2 else 1
            val i = random.nextInt(seating.size / size) * size
            val j = random.nextInt(seating.size / size) * size
            swap(counts, seating, i, j, teams)
            val newCost = cost(counts)
            if (newCost <= cost || random.nextDouble() < exp((cost - newCost) / temperature)) {
                cost = newCost
                if (isBetter(counts, best)) best = snapshot(seatings, counts)
            } else {
                swap(counts, seating, i, j, teams)
            }
        }
        return best
    }

    private fun temperature(step: Int, iterations: Int): Double =
        START_TEMPERATURE * (END_TEMPERATURE / START_TEMPERATURE).pow(step.toDouble() / iterations)

    /** Swaps the players in seats [i] and [j], or the teams starting there. Calling it again undoes it. */
    private fun swap(counts: PairingCounts, seating: IntArray, i: Int, j: Int, teams: Boolean) {
        val first = i - i % SetupDefaults.PLAYERS_PER_COURT
        val second = j - j % SetupDefaults.PLAYERS_PER_COURT
        counts.count(seating, first, -1)
        if (second != first) counts.count(seating, second, -1)
        exchange(seating, i, j)
        if (teams) exchange(seating, i + 1, j + 1)
        counts.count(seating, first, 1)
        if (second != first) counts.count(seating, second, 1)
    }

    private fun exchange(seating: IntArray, i: Int, j: Int) {
        val moved = seating[i]
        seating[i] = seating[j]
        seating[j] = moved
    }

    private fun countAll(counts: PairingCounts, seating: IntArray, sign: Int) {
        for (first in seating.indices step SetupDefaults.PLAYERS_PER_COURT) counts.count(seating, first, sign)
    }

    private fun cost(counts: PairingCounts) = counts.partnerScore * PARTNER_WEIGHT + counts.opponentScore

    private fun isBetter(counts: PairingCounts, best: ScoredSchedule) = counts.partnerScore < best.partnerScore ||
        (counts.partnerScore == best.partnerScore && counts.opponentScore < best.opponentScore)

    private fun snapshot(seatings: List<IntArray>, counts: PairingCounts) =
        ScoredSchedule(seatings.map { it.copyOf() }, counts.partnerScore, counts.opponentScore)
}
