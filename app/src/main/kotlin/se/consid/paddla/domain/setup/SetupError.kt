package se.consid.paddla.domain.setup

/** A reason the setup is not valid. Carries data so the UI can show a localized message. */
sealed interface SetupError {
    /** The name at [index] in the input list is empty or blank. */
    data class BlankName(val index: Int) : SetupError

    /** [name] occurs more than once (ignoring case); [name] is the first spelling entered. */
    data class DuplicateName(val name: String) : SetupError

    /** [missing] more players are needed to reach the minimum. */
    data class TooFewPlayers(val missing: Int) : SetupError

    data class TooManyPlayers(val max: Int) : SetupError

    /** The name at [index] in the input list is longer than [max] characters. */
    data class NameTooLong(val index: Int, val max: Int) : SetupError

    data class CourtsOutOfRange(val min: Int, val max: Int) : SetupError

    data class PointsOutOfRange(val min: Int, val max: Int) : SetupError

    data class RoundsOutOfRange(val min: Int, val max: Int) : SetupError
}
