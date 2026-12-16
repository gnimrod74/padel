package se.consid.paddla.domain.setup

sealed interface SetupResult {
    data class Valid(val config: TournamentConfig) : SetupResult

    data class Invalid(val errors: List<SetupError>) : SetupResult
}
