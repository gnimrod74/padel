package se.consid.paddla.ui.setup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupUiStateTest {
    private fun stateWithPlayers(count: Int) = SetupUiState(names = (1..count).map { "Player $it" })

    @Test
    fun `withPlayerAdded - should add trimmed name and clear draft - when draft is a new name`() {
        val state = SetupUiState(names = listOf("Anna"), draft = "  Bo ").withPlayerAdded()

        assertEquals(listOf("Anna", "Bo"), state.names)
        assertEquals("", state.draft)
        assertNull(state.duplicateDraft)
    }

    @Test
    fun `withPlayerAdded - should change nothing - when draft is blank`() {
        val state = SetupUiState(names = listOf("Anna"), draft = "   ")

        assertEquals(state, state.withPlayerAdded())
    }

    @Test
    fun `withPlayerAdded - should flag duplicate and keep the list - when name exists ignoring case`() {
        val state = SetupUiState(names = listOf("Anna", "Bo"), draft = "anna").withPlayerAdded()

        assertEquals(listOf("Anna", "Bo"), state.names)
        assertEquals("anna", state.duplicateDraft)
        assertEquals("anna", state.draft)
    }

    @Test
    fun `withDraft - should clear the duplicate flag - when the user edits the draft`() {
        val flagged = SetupUiState(names = listOf("Anna"), draft = "anna").withPlayerAdded()

        assertNull(flagged.withDraft("annas").duplicateDraft)
    }

    @Test
    fun `withDraft - should cut the text at 15 characters - when it is longer`() {
        assertEquals("a".repeat(15), SetupUiState().withDraft("a".repeat(20)).draft)
    }

    @Test
    fun `withDraft - should not split an emoji - when it crosses the limit`() {
        assertEquals("a".repeat(14), SetupUiState().withDraft("a".repeat(14) + "\uD83C\uDFBE").draft)
    }

    @Test
    fun `withPlayerAdded - should change nothing - when there are already 32 players`() {
        val state = stateWithPlayers(32).withDraft("Extra")

        assertFalse(state.canAdd)
        assertEquals(state, state.withPlayerAdded())
    }

    @Test
    fun `canAdd - should be false - when draft is blank`() {
        assertFalse(SetupUiState(draft = " ").canAdd)
        assertTrue(SetupUiState(draft = "A").canAdd)
    }

    @Test
    fun `withPlayerRemoved - should remove the player at the index - when index is valid`() {
        val state = SetupUiState(names = listOf("Anna", "Bo", "Cia")).withPlayerRemoved(1)

        assertEquals(listOf("Anna", "Cia"), state.names)
    }

    @Test
    fun `courts - should default to players divided by 4 - when courts is not changed`() {
        assertEquals(1, stateWithPlayers(5).courts)
        assertEquals(2, stateWithPlayers(9).courts)
        assertEquals(0, stateWithPlayers(3).courts)
    }

    @Test
    fun `courts - should follow the player count - when players are added and removed`() {
        val state = stateWithPlayers(8)

        assertEquals(2, state.courts)
        assertEquals(1, state.withPlayerRemoved(0).courts)
    }

    @Test
    fun `withCourtsChanged - should keep the chosen value - when it is within the limits`() {
        val state = stateWithPlayers(12).withCourtsChanged(-1)

        assertEquals(2, state.courts)
        assertEquals(2, state.withDraft("Extra").withPlayerAdded().courts)
    }

    @Test
    fun `courts - should be capped by the player count - when players are removed after choosing courts`() {
        val full = stateWithPlayers(12).withCourtsChanged(0)
        val state = full.withPlayerRemoved(0).withPlayerRemoved(0).withPlayerRemoved(0)

        assertEquals(2, state.courts)
    }

    @Test
    fun `withCourtsChanged - should not go below 1 or above players divided by 4 - when at the limits`() {
        val state = stateWithPlayers(9)

        assertEquals(1, state.withCourtsChanged(-1).withCourtsChanged(-1).courts)
        assertEquals(2, state.withCourtsChanged(1).courts)
        assertFalse(state.canIncreaseCourts)
        assertTrue(state.canDecreaseCourts)
    }

    @Test
    fun `withCourtsChanged - should change nothing - when there are fewer than 4 players`() {
        val state = stateWithPlayers(3)

        assertEquals(state, state.withCourtsChanged(1))
    }

    @Test
    fun `pointsPerMatch - should default to 24 - when not changed`() {
        assertEquals(24, SetupUiState().pointsPerMatch)
    }

    @Test
    fun `withPointsChanged - should clamp between 1 and 99 - when stepping past the limits`() {
        assertEquals(1, SetupUiState(pointsOverride = 1).withPointsChanged(-1).pointsPerMatch)
        assertEquals(99, SetupUiState(pointsOverride = 99).withPointsChanged(1).pointsPerMatch)
        assertEquals(25, SetupUiState().withPointsChanged(1).pointsPerMatch)
    }

    @Test
    fun `rounds - should default to players minus 1 - when not changed`() {
        assertEquals(4, stateWithPlayers(5).rounds)
        assertEquals(8, stateWithPlayers(9).rounds)
    }

    @Test
    fun `rounds - should be at least 1 - when there are no players`() {
        assertEquals(1, SetupUiState().rounds)
    }

    @Test
    fun `withRoundsChanged - should keep the chosen value - when players are added later`() {
        val state = stateWithPlayers(5).withRoundsChanged(2)

        assertEquals(6, state.rounds)
        assertEquals(6, state.withDraft("Extra").withPlayerAdded().rounds)
    }

    @Test
    fun `withRoundsChanged - should clamp between 1 and 99 - when stepping past the limits`() {
        assertEquals(1, SetupUiState(roundsOverride = 1).withRoundsChanged(-1).rounds)
        assertEquals(99, SetupUiState(roundsOverride = 99).withRoundsChanged(1).rounds)
    }

    @Test
    fun `sitOutPerRound - should be the surplus players - when there are 5 or more players`() {
        assertEquals(1, stateWithPlayers(5).sitOutPerRound)
        assertEquals(0, stateWithPlayers(8).sitOutPerRound)
        assertEquals(1, stateWithPlayers(9).sitOutPerRound)
    }

    @Test
    fun `sitOutPerRound - should be 0 - when there are too few players`() {
        assertEquals(0, stateWithPlayers(3).sitOutPerRound)
    }

    @Test
    fun `missingPlayers - should count players needed for the minimum - when there are fewer than 5`() {
        assertEquals(2, stateWithPlayers(3).missingPlayers)
        assertEquals(0, stateWithPlayers(5).missingPlayers)
    }

    @Test
    fun `showMissingPlayers - should be true only - when some but not enough players are listed`() {
        assertFalse(SetupUiState().showMissingPlayers)
        assertTrue(stateWithPlayers(3).showMissingPlayers)
        assertFalse(stateWithPlayers(5).showMissingPlayers)
    }

    @Test
    fun `config - should be null - when there are fewer than 5 players`() {
        assertNull(stateWithPlayers(4).config)
    }

    @Test
    fun `config - should use defaults - when there are 9 players and nothing is changed`() {
        val config = stateWithPlayers(9).config

        assertNotNull(config)
        assertEquals(9, config!!.players.size)
        assertEquals(2, config.courts)
        assertEquals(24, config.pointsPerMatch)
        assertEquals(8, config.rounds)
    }

    @Test
    fun `config - should use the chosen values - when courts, points and rounds are changed`() {
        val config = stateWithPlayers(9).withCourtsChanged(-1).withPointsChanged(8).withRoundsChanged(-3).config

        assertEquals(1, config!!.courts)
        assertEquals(32, config.pointsPerMatch)
        assertEquals(5, config.rounds)
    }
}
