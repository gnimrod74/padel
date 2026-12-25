package se.consid.paddla.domain.tournament

import se.consid.paddla.domain.round.Round
import se.consid.paddla.domain.scoring.MatchResult
import se.consid.paddla.domain.scoring.ScoredMatch
import se.consid.paddla.domain.scoring.Side
import se.consid.paddla.domain.scoring.Standing
import se.consid.paddla.domain.scoring.Standings
import se.consid.paddla.domain.setup.TournamentConfig

/** Identifies one match of the tournament. */
data class MatchId(val round: Int, val court: Int)

/**
 * How far a tournament has come: one of the planned [rounds] and the scores entered so far. Later rounds are not
 * shown until reached.
 */
data class TournamentProgress(
    val config: TournamentConfig,
    val rounds: List<Round>,
    val roundIndex: Int = 0,
    val results: Map<MatchId, MatchResult> = emptyMap()
) {
    val current: Round get() = rounds[roundIndex]
    val isLastRound: Boolean get() = roundIndex == rounds.lastIndex
    val missingScores: Int get() = current.matches.count { result(it.court) == null }
    val canAdvance: Boolean get() = !isLastRound && missingScores == 0
    val canFinish: Boolean get() = isLastRound && missingScores == 0

    /** Rounds in which every match has a score. */
    val completedRounds: Int get() = if (missingScores == 0) current.number else current.number - 1

    /** True when some, but not all, matches of the current round have a score. */
    val isRoundPartlyScored: Boolean get() = missingScores in 1 until current.matches.size

    val standings: List<Standing>
        get() = Standings.rank(
            config.players,
            rounds.flatMap { round ->
                round.matches.mapNotNull { match ->
                    results[MatchId(round.number, match.court)]?.let { ScoredMatch(match, it) }
                }
            }
        )

    fun result(court: Int): MatchResult? = results[MatchId(current.number, court)]

    /** Enters or corrects a score in the current round (FR-12). Scores outside 0..total are ignored. */
    fun withScore(court: Int, side: Side, score: Int): TournamentProgress {
        if (current.matches.none { it.court == court } || score !in 0..config.pointsPerMatch) return this
        val result = MatchResult(side, score, config.pointsPerMatch)
        return copy(results = results + (MatchId(current.number, court) to result))
    }

    fun withNextRound(): TournamentProgress = if (canAdvance) copy(roundIndex = roundIndex + 1) else this
}
