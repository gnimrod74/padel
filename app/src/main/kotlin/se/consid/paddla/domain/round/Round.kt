package se.consid.paddla.domain.round

import se.consid.paddla.domain.setup.Player

data class Team(val first: Player, val second: Player) {
    val players: List<Player> get() = listOf(first, second)
}

/** One match on a court. Courts are numbered from 1. */
data class Match(val court: Int, val home: Team, val away: Team) {
    val players: List<Player> get() = home.players + away.players
}

data class Round(val number: Int, val matches: List<Match>, val sittingOut: List<Player>)
