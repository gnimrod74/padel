package se.consid.paddla.domain.setup

/**
 * Raw values from the setup screen. A null value means "use the default", which depends on the player count.
 */
data class SetupInput(
    val names: List<String>,
    val courts: Int? = null,
    val pointsPerMatch: Int? = null,
    val rounds: Int? = null
)
