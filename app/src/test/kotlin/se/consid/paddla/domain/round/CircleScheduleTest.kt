package se.consid.paddla.domain.round

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CircleScheduleTest {
    @Test
    fun `pairs - should pair everybody with everybody once - when run for size minus one rounds`() {
        val schedule = CircleSchedule((1..8).toList())

        val pairs = (0 until 7).flatMap { schedule.pairs(it) }.map { setOf(it.first, it.second) }

        assertEquals(28, pairs.size)
        assertEquals(28, pairs.toSet().size)
    }

    @Test
    fun `constructor - should reject the items - when their number is odd`() {
        assertThrows(IllegalArgumentException::class.java) { CircleSchedule(listOf(1, 2, 3)) }
    }
}
