package se.consid.paddla.ui.round

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import se.consid.paddla.domain.round.TournamentPlanner
import se.consid.paddla.domain.round.config
import se.consid.paddla.domain.scoring.Side

class RoundViewModelTest {
    private val viewModel = RoundViewModel(TournamentPlanner(Random(1)))

    private fun state() = checkNotNull(viewModel.state.value)

    private fun scoreAll() = state().current.matches.forEach { viewModel.enterScore(it.court, Side.HOME, 14) }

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
        scoreAll()

        viewModel.nextRound()

        assertEquals(planned[1], state().current)
        assertEquals(planned, state().rounds)
    }

    @Test
    fun `nextRound - should do nothing - when the last round is shown`() {
        viewModel.start(config(5, rounds = 2))
        scoreAll()
        viewModel.nextRound()
        scoreAll()
        val last = state()

        viewModel.nextRound()

        assertTrue(last.isLastRound)
        assertEquals(last, state())
    }

    @Test
    fun `start - should discard earlier rounds - when a new tournament is started`() {
        viewModel.start(config(5))
        scoreAll()
        viewModel.nextRound()

        viewModel.start(config(8))

        assertEquals(1, state().current.number)
        assertEquals(8, state().config.players.size)
        assertTrue(state().results.isEmpty())
    }

    @Test
    fun `enterScore - should derive the other score - when one team's score is entered`() {
        viewModel.start(config(5))

        viewModel.enterScore(1, Side.AWAY, 9)

        assertEquals(15, state().result(1)?.home)
        assertEquals(9, state().result(1)?.away)
    }

    @Test
    fun `enterScore - should replace the score - when it is corrected`() {
        viewModel.start(config(5))
        viewModel.enterScore(1, Side.HOME, 15)

        viewModel.enterScore(1, Side.HOME, 11)

        assertEquals(11, state().result(1)?.home)
        assertEquals(1, state().results.size)
        assertEquals(listOf(13, 13, 11, 11, 0), state().standings.map { it.points })
    }

    @Test
    fun `enterScore - should ignore the score - when it is out of range or the court does not exist`() {
        viewModel.start(config(5))

        viewModel.enterScore(1, Side.HOME, 25)
        viewModel.enterScore(1, Side.HOME, -1)
        viewModel.enterScore(2, Side.HOME, 10)

        assertTrue(state().results.isEmpty())
    }

    @Test
    fun `nextRound - should do nothing - when a score is missing`() {
        viewModel.start(config(8))
        viewModel.enterScore(1, Side.HOME, 10)

        viewModel.nextRound()

        assertEquals(1, state().current.number)
        assertEquals(1, state().missingScores)
        assertTrue(state().isRoundPartlyScored)
        assertEquals(0, state().completedRounds)
    }

    @Test
    fun `standings - should include earlier rounds - when the next round is shown`() {
        viewModel.start(config(5))
        scoreAll()

        viewModel.nextRound()

        assertEquals(1, state().completedRounds)
        assertEquals(48, state().standings.sumOf { it.points })
    }
}
