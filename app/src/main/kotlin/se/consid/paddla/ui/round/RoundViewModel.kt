package se.consid.paddla.ui.round

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import se.consid.paddla.domain.round.TournamentPlanner
import se.consid.paddla.domain.scoring.Side
import se.consid.paddla.domain.setup.TournamentConfig

/** Holds the planned rounds and their scores so they survive rotation and language changes. */
class RoundViewModel(private val planner: TournamentPlanner) : ViewModel() {
    constructor() : this(TournamentPlanner())

    private val mutableState = MutableStateFlow<RoundUiState?>(null)
    val state: StateFlow<RoundUiState?> = mutableState.asStateFlow()

    /** Plans a new tournament, discarding any earlier one. */
    fun start(config: TournamentConfig) {
        mutableState.value = RoundUiState(config, planner.plan(config))
    }

    fun enterScore(court: Int, side: Side, score: Int) = mutableState.update { it?.withScore(court, side, score) }

    fun nextRound() = mutableState.update { it?.withNextRound() }
}
