package se.consid.paddla.ui.setup

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Holds the Setup screen state so it survives rotation and language changes. */
class SetupViewModel : ViewModel() {
    private val mutableState = MutableStateFlow(SetupUiState())
    val state: StateFlow<SetupUiState> = mutableState.asStateFlow()

    fun onDraftChange(text: String) = mutableState.update { it.withDraft(text) }

    fun addPlayer() = mutableState.update { it.withPlayerAdded() }

    fun removePlayer(index: Int) = mutableState.update { it.withPlayerRemoved(index) }

    fun changeCourts(delta: Int) = mutableState.update { it.withCourtsChanged(delta) }

    fun changePoints(delta: Int) = mutableState.update { it.withPointsChanged(delta) }

    fun changeRounds(delta: Int) = mutableState.update { it.withRoundsChanged(delta) }
}
