package se.consid.paddla.domain.setup

/** Default values and limits for a new tournament (FR-2..5). */
object SetupDefaults {
    const val MIN_PLAYERS = 5
    const val MAX_PLAYERS = 32
    const val MAX_NAME_LENGTH = 15
    const val PLAYERS_PER_COURT = 4
    const val DEFAULT_POINTS_PER_MATCH = 24
    const val MIN_POINTS_PER_MATCH = 1
    const val MAX_POINTS_PER_MATCH = 99
    const val MIN_ROUNDS = 1
    const val MAX_ROUNDS = 99

    /** Courts that can be filled by [playerCount] players; also the upper limit for the courts setting. */
    fun maxCourts(playerCount: Int): Int = playerCount / PLAYERS_PER_COURT

    fun defaultCourts(playerCount: Int): Int = maxCourts(playerCount)

    fun defaultRounds(playerCount: Int): Int = playerCount - 1

    fun sitOutCount(playerCount: Int, courts: Int): Int = playerCount - courts * PLAYERS_PER_COURT
}
