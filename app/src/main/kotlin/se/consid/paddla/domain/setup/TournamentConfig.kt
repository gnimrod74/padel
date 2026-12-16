package se.consid.paddla.domain.setup

/** A validated tournament setup. Only [SetupValidator] creates instances. */
data class TournamentConfig(val players: List<Player>, val courts: Int, val pointsPerMatch: Int, val rounds: Int) {
    val sitOutPerRound: Int get() = SetupDefaults.sitOutCount(players.size, courts)
}
