package se.consid.paddla.domain.setup

sealed interface SetupResult {
    val settings: SetupSettings

    data class Valid(val config: TournamentConfig, override val settings: SetupSettings) : SetupResult

    data class Invalid(val errors: List<SetupError>, override val settings: SetupSettings) : SetupResult
}
