package se.consid.paddla.ui.final

import org.junit.Assert.assertEquals
import org.junit.Test
import se.consid.paddla.domain.scoring.Standing
import se.consid.paddla.domain.setup.Player

class PodiumTest {
    private fun standings(vararg positions: Int) =
        positions.mapIndexed { index, position -> Standing(position, Player("P$index"), 0, 0) }

    private fun sizes(vararg positions: Int) = Podium.of(standings(*positions)).let { it.top.size to it.rest.size }

    @Test
    fun `of - should put three on the podium - when positions are distinct`() {
        assertEquals(3 to 2, sizes(1, 2, 3, 4, 5))
    }

    @Test
    fun `of - should keep tied players together - when they share third place`() {
        assertEquals(2 to 3, sizes(1, 2, 3, 3, 5))
    }

    @Test
    fun `of - should fill three places - when two share first`() {
        assertEquals(3 to 2, sizes(1, 1, 3, 4, 5))
    }

    @Test
    fun `of - should leave the podium empty - when more than three share first`() {
        assertEquals(0 to 5, sizes(1, 1, 1, 1, 5))
    }

    @Test
    fun `of - should keep the order - when splitting`() {
        val all = standings(1, 2, 3, 4, 5)
        val podium = Podium.of(all)

        assertEquals(all, podium.top + podium.rest)
    }
}
