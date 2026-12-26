package se.consid.paddla.domain.setup

/** Resolves the settings of a [SetupInput] and validates it (FR-1..5). */
class SetupValidator(private val nameValidator: PlayerNameValidator = PlayerNameValidator()) {
    fun validate(input: SetupInput): SetupResult {
        val playerCount = input.names.size
        val settings = resolve(input)

        val errors = nameValidator.validate(input.names) +
            playerCountErrors(playerCount) +
            courtsErrors(playerCount, settings.courts) +
            pointsErrors(settings.pointsPerMatch) +
            roundsErrors(input.rounds)

        if (errors.isNotEmpty()) return SetupResult.Invalid(errors, settings)
        val players = input.names.map { Player(it.trim()) }
        val config = TournamentConfig(players, settings.courts, settings.pointsPerMatch, settings.rounds)
        return SetupResult.Valid(config, settings)
    }

    /** Chosen courts are capped, as players can be removed after the courts were chosen. */
    private fun resolve(input: SetupInput): SetupSettings {
        val playerCount = input.names.size
        val maxCourts = SetupDefaults.maxCourts(playerCount)
        val courts = input.courts?.coerceAtMost(maxCourts) ?: SetupDefaults.defaultCourts(playerCount)
        return SetupSettings(
            courts = courts,
            maxCourts = maxCourts,
            pointsPerMatch = input.pointsPerMatch ?: SetupDefaults.DEFAULT_POINTS_PER_MATCH,
            rounds = input.rounds ?: SetupDefaults.defaultRounds(playerCount).coerceAtLeast(SetupDefaults.MIN_ROUNDS),
            sitOutPerRound = if (playerCount < SetupDefaults.MIN_PLAYERS) {
                0
            } else {
                SetupDefaults.sitOutCount(playerCount, courts)
            }
        )
    }

    private fun playerCountErrors(count: Int): List<SetupError> = when {
        count < SetupDefaults.MIN_PLAYERS -> listOf(SetupError.TooFewPlayers(SetupDefaults.MIN_PLAYERS - count))
        count > SetupDefaults.MAX_PLAYERS -> listOf(SetupError.TooManyPlayers(SetupDefaults.MAX_PLAYERS))
        else -> emptyList()
    }

    private fun courtsErrors(playerCount: Int, courts: Int): List<SetupError> {
        val max = SetupDefaults.maxCourts(playerCount)
        // With too few players the player-count error already explains the problem.
        if (playerCount < SetupDefaults.MIN_PLAYERS || courts in 1..max) return emptyList()
        return listOf(SetupError.CourtsOutOfRange(min = 1, max = max))
    }

    private fun pointsErrors(points: Int): List<SetupError> =
        if (points in SetupDefaults.MIN_POINTS_PER_MATCH..SetupDefaults.MAX_POINTS_PER_MATCH) {
            emptyList()
        } else {
            listOf(SetupError.PointsOutOfRange(SetupDefaults.MIN_POINTS_PER_MATCH, SetupDefaults.MAX_POINTS_PER_MATCH))
        }

    private fun roundsErrors(rounds: Int?): List<SetupError> =
        if (rounds == null || rounds in SetupDefaults.MIN_ROUNDS..SetupDefaults.MAX_ROUNDS) {
            emptyList()
        } else {
            listOf(SetupError.RoundsOutOfRange(SetupDefaults.MIN_ROUNDS, SetupDefaults.MAX_ROUNDS))
        }
}
