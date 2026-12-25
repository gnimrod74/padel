package se.consid.paddla.domain.tournament

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import se.consid.paddla.domain.round.config
import se.consid.paddla.domain.round.generate
import se.consid.paddla.domain.scoring.Side

class TournamentTest {
    private val config = config(5, rounds = 2)
    private val rounds = generate(config, seed = 1)
    private val started = Tournament.Setup.start(config, rounds)
    private val lastRound = started.enterScore(1, Side.HOME, 14).nextRound()
    private val finished = lastRound.enterScore(1, Side.HOME, 10).finish()

    private fun Tournament.progress() = (this as Tournament.InRound).progress

    @Test
    fun `start - should show the first round - when the tournament is being set up`() {
        assertEquals(TournamentProgress(config, rounds), started.progress())
    }

    @Test
    fun `nextRound - should move on - when the round is scored`() {
        assertEquals(2, lastRound.progress().current.number)
    }

    @Test
    fun `finish - should finish - when the last round is scored`() {
        assertTrue(finished is Tournament.Finished)
        assertEquals(2, (finished as Tournament.Finished).progress.results.size)
    }

    @Test
    fun `finish - should do nothing - when a score of the last round is missing`() {
        assertEquals(lastRound, lastRound.finish())
    }

    @Test
    fun `finish - should do nothing - when rounds remain`() {
        val scored = started.enterScore(1, Side.HOME, 14)

        assertEquals(scored, scored.finish())
    }

    @Test
    fun `transitions - should do nothing - when the tournament is being set up`() {
        val setup: Tournament = Tournament.Setup

        assertEquals(setup, setup.enterScore(1, Side.HOME, 1))
        assertEquals(setup, setup.nextRound())
        assertEquals(setup, setup.finish())
        assertEquals(setup, setup.newTournament())
    }

    @Test
    fun `transitions - should do nothing - when the tournament is running`() {
        assertEquals(started, started.start(config(8), rounds))
        assertEquals(started, started.newTournament())
    }

    @Test
    fun `transitions - should do nothing - when the tournament is finished`() {
        assertEquals(finished, finished.start(config, rounds))
        assertEquals(finished, finished.enterScore(1, Side.HOME, 1))
        assertEquals(finished, finished.nextRound())
        assertEquals(finished, finished.finish())
    }

    @Test
    fun `newTournament - should return to setup - when the tournament is finished`() {
        assertEquals(Tournament.Setup, finished.newTournament())
    }
}
