package se.consid.paddla.ui.round

import se.consid.paddla.domain.round.Round
import se.consid.paddla.domain.setup.TournamentConfig

/** What the Round screen shows: the latest of the rounds generated so far. */
data class RoundUiState(val config: TournamentConfig, val rounds: List<Round>) {
    val current: Round get() = rounds.last()
    val isLastRound: Boolean get() = rounds.size >= config.rounds
}
