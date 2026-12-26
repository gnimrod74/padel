package se.consid.paddla.ui.setup

import se.consid.paddla.domain.setup.PlayerNameValidator
import se.consid.paddla.domain.setup.SetupDefaults
import se.consid.paddla.domain.setup.SetupError
import se.consid.paddla.domain.setup.SetupInput
import se.consid.paddla.domain.setup.SetupResult
import se.consid.paddla.domain.setup.SetupValidator
import se.consid.paddla.domain.setup.TournamentConfig

private val validator = SetupValidator()
private val nameValidator = PlayerNameValidator()

/**
 * Everything the Setup screen shows. Settings the user has not touched (`null` overrides) follow the defaults,
 * which depend on the number of players.
 */
data class SetupUiState(
    val names: List<String> = emptyList(),
    val draft: String = "",
    /** The name the user tried to add although it is already in the list, or null. */
    val duplicateDraft: String? = null,
    val courtsOverride: Int? = null,
    val pointsOverride: Int? = null,
    val roundsOverride: Int? = null
) {
    private val result = validator.validate(SetupInput(names, courtsOverride, pointsOverride, roundsOverride))

    val playerCount: Int get() = names.size
    val maxCourts: Int get() = result.settings.maxCourts
    val courts: Int get() = result.settings.courts
    val pointsPerMatch: Int get() = result.settings.pointsPerMatch
    val rounds: Int get() = result.settings.rounds

    val isFull: Boolean get() = playerCount >= SetupDefaults.MAX_PLAYERS
    val canAdd: Boolean get() = draft.isNotBlank() && !isFull
    val missingPlayers: Int
        get() = (result as? SetupResult.Invalid)?.errors
            ?.filterIsInstance<SetupError.TooFewPlayers>()?.firstOrNull()?.missing ?: 0
    val showMissingPlayers: Boolean get() = playerCount > 0 && missingPlayers > 0
    val sitOutPerRound: Int get() = result.settings.sitOutPerRound

    val canDecreaseCourts: Boolean get() = courts > 1
    val canIncreaseCourts: Boolean get() = courts < maxCourts
    val canDecreasePoints: Boolean get() = pointsPerMatch > SetupDefaults.MIN_POINTS_PER_MATCH
    val canIncreasePoints: Boolean get() = pointsPerMatch < SetupDefaults.MAX_POINTS_PER_MATCH
    val canDecreaseRounds: Boolean get() = rounds > SetupDefaults.MIN_ROUNDS
    val canIncreaseRounds: Boolean get() = rounds < SetupDefaults.MAX_ROUNDS

    /** The tournament to start, or null while the setup is not valid. */
    val config: TournamentConfig? get() = (result as? SetupResult.Valid)?.config

    fun withDraft(text: String): SetupUiState =
        copy(draft = text.cutTo(SetupDefaults.MAX_NAME_LENGTH), duplicateDraft = null)

    fun withPlayerAdded(): SetupUiState {
        val name = draft.trim()
        if (name.isEmpty() || isFull) return this
        val isDuplicate = nameValidator.validate(names + name).any { it is SetupError.DuplicateName }
        return if (isDuplicate) {
            copy(duplicateDraft = name)
        } else {
            copy(names = names + name, draft = "", duplicateDraft = null)
        }
    }

    fun withPlayerRemoved(index: Int): SetupUiState = copy(names = names.filterIndexed { i, _ -> i != index })

    fun withCourtsChanged(delta: Int): SetupUiState =
        if (maxCourts < 1) this else copy(courtsOverride = (courts + delta).coerceIn(1, maxCourts))

    fun withPointsChanged(delta: Int): SetupUiState = copy(
        pointsOverride = (pointsPerMatch + delta)
            .coerceIn(SetupDefaults.MIN_POINTS_PER_MATCH, SetupDefaults.MAX_POINTS_PER_MATCH)
    )

    fun withRoundsChanged(delta: Int): SetupUiState = copy(
        roundsOverride = (rounds + delta).coerceIn(SetupDefaults.MIN_ROUNDS, SetupDefaults.MAX_ROUNDS)
    )
}

/** At most [length] characters, without splitting a character that takes two, such as an emoji. */
private fun String.cutTo(length: Int): String {
    if (this.length <= length) return this
    val end = if (this[length - 1].isHighSurrogate()) length - 1 else length
    return take(end)
}
