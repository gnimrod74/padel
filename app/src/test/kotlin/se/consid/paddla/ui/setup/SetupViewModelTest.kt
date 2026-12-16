package se.consid.paddla.ui.setup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class SetupViewModelTest {
    private fun SetupViewModel.addPlayers(vararg names: String) = names.forEach {
        onDraftChange(it)
        addPlayer()
    }

    @Test
    fun `addPlayer - should add the typed name to the state - when a name was entered`() {
        val viewModel = SetupViewModel()

        viewModel.addPlayers("Anna", "Bo")

        assertEquals(listOf("Anna", "Bo"), viewModel.state.value.names)
    }

    @Test
    fun `removePlayer - should remove the player from the state - when index is valid`() {
        val viewModel = SetupViewModel()
        viewModel.addPlayers("Anna", "Bo")

        viewModel.removePlayer(0)

        assertEquals(listOf("Bo"), viewModel.state.value.names)
    }

    @Test
    fun `state - should provide a config - when five players have been added`() {
        val viewModel = SetupViewModel()

        viewModel.addPlayers("A", "B", "C", "D", "E")

        assertNotNull(viewModel.state.value.config)
    }

    @Test
    fun `changeCourts, changePoints and changeRounds - should update the state - when stepped`() {
        val viewModel = SetupViewModel()
        viewModel.addPlayers("A", "B", "C", "D", "E", "F", "G", "H")

        viewModel.changeCourts(-1)
        viewModel.changePoints(1)
        viewModel.changeRounds(-1)

        assertEquals(1, viewModel.state.value.courts)
        assertEquals(25, viewModel.state.value.pointsPerMatch)
        assertEquals(6, viewModel.state.value.rounds)
    }
}
