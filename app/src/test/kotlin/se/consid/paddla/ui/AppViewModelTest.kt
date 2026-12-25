package se.consid.paddla.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import se.consid.paddla.domain.setup.Player
import se.consid.paddla.domain.setup.TournamentConfig

class AppViewModelTest {
    private val config = TournamentConfig(listOf("A", "B", "C", "D", "E").map(::Player), 1, 24, 4)

    @Test
    fun `config - should be null - when nothing has been started`() {
        assertNull(AppViewModel().config.value)
    }

    @Test
    fun `start - should expose the config - when a tournament is started`() {
        val viewModel = AppViewModel()

        viewModel.start(config)

        assertEquals(config, viewModel.config.value)
    }

    @Test
    fun `backToSetup - should clear the config - when a tournament was started`() {
        val viewModel = AppViewModel()
        viewModel.start(config)

        viewModel.backToSetup()

        assertNull(viewModel.config.value)
    }

    @Test
    fun `select - should show the chosen tab - when the leaderboard is selected`() {
        val viewModel = AppViewModel()

        viewModel.select(TournamentTab.LEADERBOARD)

        assertEquals(TournamentTab.LEADERBOARD, viewModel.tab.value)
    }

    @Test
    fun `start - should show the round tab - when the leaderboard was selected earlier`() {
        val viewModel = AppViewModel()
        viewModel.select(TournamentTab.LEADERBOARD)

        viewModel.start(config)

        assertEquals(TournamentTab.ROUND, viewModel.tab.value)
    }
}
