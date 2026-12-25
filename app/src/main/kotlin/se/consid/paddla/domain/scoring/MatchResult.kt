package se.consid.paddla.domain.scoring

enum class Side { HOME, AWAY }

/**
 * The score of one match. The user enters the score of the [entered] side and the other side gets the rest of
 * [total] (FR-10).
 */
data class MatchResult(val entered: Side, val enteredScore: Int, val total: Int) {
    init {
        require(enteredScore in 0..total) { "Score $enteredScore is outside 0..$total" }
    }

    val home: Int get() = score(Side.HOME)
    val away: Int get() = score(Side.AWAY)

    fun score(side: Side): Int = if (side == entered) enteredScore else total - enteredScore
}
