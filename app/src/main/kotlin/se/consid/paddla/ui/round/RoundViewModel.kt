package se.consid.paddla.ui.round

import androidx.lifecycle.ViewModel
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import se.consid.paddla.domain.round.RoundGenerator
import se.consid.paddla.domain.setup.TournamentConfig

/** Holds the generated rounds so they survive rotation and language changes. */
class RoundViewModel(private val random: Random) : ViewModel() {
    constructor() : this(Random.Default)

    private var generator: RoundGenerator? = null
    private val mutableState = MutableStateFlow<RoundUiState?>(null)
    val state: StateFlow<RoundUiState?> = mutableState.asStateFlow()

    /** Starts a new tournament, discarding any earlier rounds. */
    fun start(config: TournamentConfig) {
        val newGenerator = RoundGenerator(config, random)
        generator = newGenerator
        mutableState.value = RoundUiState(config, listOf(newGenerator.next(emptyList())))
    }

    fun nextRound() {
        val state = mutableState.value ?: return
        val generator = generator ?: return
        if (state.isLastRound) return
        mutableState.value = state.copy(rounds = state.rounds + generator.next(state.rounds))
    }
}
