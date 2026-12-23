package se.consid.paddla.domain.round

import org.junit.Assert.assertEquals
import org.junit.Test
import se.consid.paddla.domain.setup.Player

class PairingHistoryTest {
    private val a = Player("A")
    private val b = Player("B")
    private val c = Player("C")
    private val d = Player("D")
    private val round = Round(1, listOf(Match(1, Team(a, b), Team(c, d))), emptyList())

    @Test
    fun `partnerCount - should count in either order - when players have been partners twice`() {
        assertEquals(2, PairingHistory(listOf(round, round)).partnerCount(b, a))
    }

    @Test
    fun `opponentCount - should count only players across the net - when a match has been played`() {
        val history = PairingHistory(listOf(round))

        assertEquals(1, history.opponentCount(a, c))
        assertEquals(0, history.opponentCount(a, b))
    }
}
