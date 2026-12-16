package se.consid.paddla.domain.setup

/** Validates [SetupInput] (FR-1..5) and applies defaults for unset values. */
class SetupValidator(private val nameValidator: PlayerNameValidator = PlayerNameValidator()) {
    fun validate(input: SetupInput): SetupResult {
        val playerCount = input.names.size
        val courts = input.courts ?: SetupDefaults.defaultCourts(playerCount)
        val points = input.pointsPerMatch ?: SetupDefaults.DEFAULT_POINTS_PER_MATCH
        val rounds = input.rounds ?: SetupDefaults.defaultRounds(playerCount)

        val errors = nameValidator.validate(input.names) +
            playerCountErrors(playerCount) +
            courtsErrors(playerCount, courts) +
            pointsErrors(points) +
            roundsErrors(input.rounds)

        if (errors.isNotEmpty()) return SetupResult.Invalid(errors)
        val players = input.names.map { Player(it.trim()) }
        return SetupResult.Valid(TournamentConfig(players, courts, points, rounds))
    }

    private fun playerCountErrors(count: Int): List<SetupError> {
        if (count >= SetupDefaults.MIN_PLAYERS) return emptyList()
        return listOf(SetupError.TooFewPlayers(SetupDefaults.MIN_PLAYERS - count))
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
