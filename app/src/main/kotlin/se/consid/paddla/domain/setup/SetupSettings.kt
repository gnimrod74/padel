package se.consid.paddla.domain.setup

/** The settings that apply to a [SetupInput], valid or not: chosen values, or the defaults for the player count. */
data class SetupSettings(
    val courts: Int,
    val maxCourts: Int,
    val pointsPerMatch: Int,
    val rounds: Int,
    /** 0 while there are too few players. */
    val sitOutPerRound: Int
)
