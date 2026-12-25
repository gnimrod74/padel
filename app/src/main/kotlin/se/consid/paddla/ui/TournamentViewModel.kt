package se.consid.paddla.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import se.consid.paddla.domain.round.TournamentPlanner
import se.consid.paddla.domain.scoring.Side
import se.consid.paddla.domain.setup.TournamentConfig
import se.consid.paddla.domain.tournament.Tournament

/** Holds the tournament so it survives rotation and language changes. */
class TournamentViewModel(private val planner: TournamentPlanner) : ViewModel() {
    constructor() : this(TournamentPlanner())

    private val mutableState = MutableStateFlow<Tournament>(Tournament.Setup)
    val state: StateFlow<Tournament> = mutableState.asStateFlow()

    /** Plans all rounds and starts. Ignored unless the tournament is being set up. */
    fun start(config: TournamentConfig) {
        if (state.value != Tournament.Setup) return
        val rounds = planner.plan(config)
        mutableState.update { it.start(config, rounds) }
    }

    fun enterScore(court: Int, side: Side, score: Int) = mutableState.update { it.enterScore(court, side, score) }

    fun nextRound() = mutableState.update { it.nextRound() }

    fun finish() = mutableState.update { it.finish() }

    fun newTournament() = mutableState.update { it.newTournament() }
}
