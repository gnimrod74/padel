package se.consid.paddla.domain.tournament

import se.consid.paddla.domain.round.Round
import se.consid.paddla.domain.scoring.Side
import se.consid.paddla.domain.setup.TournamentConfig

/**
 * The life of a tournament: [Setup] -> [InRound] -> [Finished] -> [Setup]. Each transition returns the next state, and
 * a transition that is not allowed in the current state returns it unchanged. That makes the player list fixed once
 * the tournament has started (FR-6).
 */
sealed interface Tournament {
    fun start(config: TournamentConfig, rounds: List<Round>): Tournament = this

    fun enterScore(court: Int, side: Side, score: Int): Tournament = this

    fun nextRound(): Tournament = this

    fun finish(): Tournament = this

    fun newTournament(): Tournament = this

    data object Setup : Tournament {
        override fun start(config: TournamentConfig, rounds: List<Round>): Tournament =
            InRound(TournamentProgress(config, rounds))
    }

    data class InRound(val progress: TournamentProgress) : Tournament {
        override fun enterScore(court: Int, side: Side, score: Int): Tournament =
            InRound(progress.withScore(court, side, score))

        override fun nextRound(): Tournament = InRound(progress.withNextRound())

        /** Only once the last round is fully scored. */
        override fun finish(): Tournament = if (progress.canFinish) Finished(progress) else this
    }

    data class Finished(val progress: TournamentProgress) : Tournament {
        override fun newTournament(): Tournament = Setup
    }
}
