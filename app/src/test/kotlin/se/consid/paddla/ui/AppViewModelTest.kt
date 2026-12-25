package se.consid.paddla.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class AppViewModelTest {
    @Test
    fun `tab - should be the round tab - when nothing has been selected`() {
        assertEquals(TournamentTab.ROUND, AppViewModel().tab.value)
    }

    @Test
    fun `select - should show the chosen tab - when the leaderboard is selected`() {
        val viewModel = AppViewModel()

        viewModel.select(TournamentTab.LEADERBOARD)

        assertEquals(TournamentTab.LEADERBOARD, viewModel.tab.value)
    }
}
