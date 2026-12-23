package se.consid.paddla.domain.round

import org.junit.Assert.assertEquals
import org.junit.Test

class PairingCountsTest {
    private val seating = intArrayOf(0, 1, 2, 3)

    @Test
    fun `count - should sum the squared counts - when the same match is added twice`() {
        val counts = PairingCounts(4)

        repeat(2) { counts.count(seating, 0, 1) }

        assertEquals(2 * 4, counts.partnerScore)
        assertEquals(4 * 4, counts.opponentScore)
    }

    @Test
    fun `count - should return to zero - when a match is removed again`() {
        val counts = PairingCounts(4)
        counts.count(seating, 0, 1)

        counts.count(seating, 0, -1)

        assertEquals(0, counts.partnerScore)
        assertEquals(0, counts.opponentScore)
    }
}
