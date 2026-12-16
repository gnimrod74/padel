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
    val playerCount: Int get() = names.size
    val maxCourts: Int get() = SetupDefaults.maxCourts(playerCount)
    val courts: Int get() = courtsOverride?.coerceAtMost(maxCourts) ?: SetupDefaults.defaultCourts(playerCount)
    val pointsPerMatch: Int get() = pointsOverride ?: SetupDefaults.DEFAULT_POINTS_PER_MATCH
    val rounds: Int
        get() = roundsOverride ?: SetupDefaults.defaultRounds(playerCount).coerceAtLeast(SetupDefaults.MIN_ROUNDS)

    val canAdd: Boolean get() = draft.isNotBlank()
    val missingPlayers: Int get() = (SetupDefaults.MIN_PLAYERS - playerCount).coerceAtLeast(0)
    val showMissingPlayers: Boolean get() = playerCount > 0 && missingPlayers > 0
    val sitOutPerRound: Int get() = if (missingPlayers > 0) 0 else SetupDefaults.sitOutCount(playerCount, courts)

    val canDecreaseCourts: Boolean get() = courts > 1
    val canIncreaseCourts: Boolean get() = courts < maxCourts
    val canDecreasePoints: Boolean get() = pointsPerMatch > SetupDefaults.MIN_POINTS_PER_MATCH
    val canIncreasePoints: Boolean get() = pointsPerMatch < SetupDefaults.MAX_POINTS_PER_MATCH
    val canDecreaseRounds: Boolean get() = rounds > SetupDefaults.MIN_ROUNDS
    val canIncreaseRounds: Boolean get() = rounds < SetupDefaults.MAX_ROUNDS

    /** The tournament to start, or null while the setup is not valid. */
    val config: TournamentConfig?
        get() = (validator.validate(input()) as? SetupResult.Valid)?.config

    fun withDraft(text: String): SetupUiState = copy(draft = text, duplicateDraft = null)

    fun withPlayerAdded(): SetupUiState {
        val name = draft.trim()
        if (name.isEmpty()) return this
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

    private fun input() = SetupInput(names, courts, pointsOverride, roundsOverride)
}
