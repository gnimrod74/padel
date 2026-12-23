package se.consid.paddla.domain.round

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleOptimizerTest {
    /** The same eight players in the same seats, three rounds in a row. */
    private val start = List(3) { IntArray(8) { it } }

    @Test
    fun `optimize - should keep the same players in each round - when seats are swapped`() {
        val result = ScheduleOptimizer(8, Random(1)).optimize(start, iterations = 10_000)

        result.seatings.forEach { assertEquals((0..7).toList(), it.sorted()) }
    }

    @Test
    fun `optimize - should remove repeated partners - when the start repeats them`() {
        val result = ScheduleOptimizer(8, Random(1)).optimize(start, iterations = 10_000)

        assertEquals(12, result.partnerScore)
    }

    @Test
    fun `optimize - should lower the opponent score - when the start repeats opponents`() {
        val result = ScheduleOptimizer(8, Random(1)).optimize(start, iterations = 10_000)

        assertTrue("${result.opponentScore}", result.opponentScore < 8 * 9)
    }

    @Test
    fun `optimize - should leave the start untouched - when it returns a better schedule`() {
        ScheduleOptimizer(8, Random(1)).optimize(start, iterations = 1_000)

        start.forEach { assertEquals((0..7).toList(), it.toList()) }
    }
}
