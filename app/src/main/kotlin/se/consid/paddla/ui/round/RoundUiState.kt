package se.consid.paddla.ui.round

import se.consid.paddla.domain.round.Round
import se.consid.paddla.domain.setup.TournamentConfig

/** What the Round screen shows: one of the planned [rounds]. Later rounds are not shown until reached. */
data class RoundUiState(val config: TournamentConfig, val rounds: List<Round>, val roundIndex: Int = 0) {
    val current: Round get() = rounds[roundIndex]
    val isLastRound: Boolean get() = roundIndex == rounds.lastIndex
}
