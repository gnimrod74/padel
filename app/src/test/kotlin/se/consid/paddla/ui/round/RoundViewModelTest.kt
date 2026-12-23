package se.consid.paddla.ui.round

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import se.consid.paddla.domain.round.TournamentPlanner
import se.consid.paddla.domain.round.config

class RoundViewModelTest {
    private val viewModel = RoundViewModel(TournamentPlanner(Random(1)))

    private fun state() = checkNotNull(viewModel.state.value)

    @Test
    fun `state - should be null - when nothing has been started`() {
        assertNull(viewModel.state.value)
    }

    @Test
    fun `start - should show the first round - when a tournament is started`() {
        viewModel.start(config(5))

        assertEquals(1, state().current.number)
        assertFalse(state().isLastRound)
    }

    @Test
    fun `nextRound - should show the next planned round - when rounds remain`() {
        viewModel.start(config(5))
        val planned = state().rounds

        viewModel.nextRound()

        assertEquals(planned[1], state().current)
        assertEquals(planned, state().rounds)
    }

    @Test
    fun `nextRound - should do nothing - when the last round is shown`() {
        viewModel.start(config(5, rounds = 2))
        viewModel.nextRound()
        val last = state()

        viewModel.nextRound()

        assertTrue(last.isLastRound)
        assertEquals(last, state())
    }

    @Test
    fun `start - should discard earlier rounds - when a new tournament is started`() {
        viewModel.start(config(5))
        viewModel.nextRound()

        viewModel.start(config(8))

        assertEquals(1, state().current.number)
        assertEquals(8, state().config.players.size)
    }
}
