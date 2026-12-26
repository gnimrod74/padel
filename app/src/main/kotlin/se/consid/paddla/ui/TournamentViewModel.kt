package se.consid.paddla.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.consid.paddla.domain.round.TournamentPlanner
import se.consid.paddla.domain.scoring.Side
import se.consid.paddla.domain.setup.TournamentConfig
import se.consid.paddla.domain.tournament.Tournament

/** Holds the tournament so it survives rotation and language changes. */
class TournamentViewModel(
    private val planner: TournamentPlanner = TournamentPlanner(),
    private val planningDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {
    private val mutableState = MutableStateFlow<Tournament>(Tournament.Setup)
    val state: StateFlow<Tournament> = mutableState.asStateFlow()

    private val mutableIsPlanning = MutableStateFlow(false)

    /** True while the rounds are being planned, before the tournament starts. */
    val isPlanning: StateFlow<Boolean> = mutableIsPlanning.asStateFlow()

    /**
     * Plans all rounds in the background and then starts. Ignored unless the tournament is being set up and no
     * planning is in progress.
     */
    fun start(config: TournamentConfig) {
        if (state.value != Tournament.Setup || isPlanning.value) return
        mutableIsPlanning.value = true
        viewModelScope.launch {
            try {
                val rounds = withContext(planningDispatcher) { planner.plan(config) }
                mutableState.update { it.start(config, rounds) }
            } finally {
                mutableIsPlanning.value = false
            }
        }
    }

    fun enterScore(court: Int, side: Side, score: Int) = mutableState.update { it.enterScore(court, side, score) }

    fun nextRound() = mutableState.update { it.nextRound() }

    fun finish() = mutableState.update { it.finish() }

    fun newTournament() = mutableState.update { it.newTournament() }
}
