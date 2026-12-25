package se.consid.paddla.domain.scoring

import se.consid.paddla.domain.round.Match
import se.consid.paddla.domain.round.Team
import se.consid.paddla.domain.setup.Player

val anna = Player("Anna")
val bea = Player("Bea")
val cia = Player("Cia")
val dan = Player("Dan")
val eva = Player("Eva")
val fia = Player("Fia")

/** A match of 24 points between [home] and [away], where [home] scored [score]. */
fun scored(home: Pair<Player, Player>, away: Pair<Player, Player>, score: Int) = ScoredMatch(
    Match(1, Team(home.first, home.second), Team(away.first, away.second)),
    MatchResult(Side.HOME, score, 24)
)
