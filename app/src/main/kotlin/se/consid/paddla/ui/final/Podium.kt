package se.consid.paddla.ui.final

import se.consid.paddla.domain.scoring.Standing

private const val PODIUM_PLACES = 3

/** The final standings divided into those on the podium and the rest. */
data class Podium(val top: List<Standing>, val rest: List<Standing>) {
    companion object {
        /**
         * The podium has room for three. Players sharing a position are never split up, so it holds the best
         * positions that fit, and nobody if more than three share first place.
         */
        fun of(standings: List<Standing>): Podium {
            val top = standings
                .groupBy { it.position }
                .values
                .runningReduce { placed, next -> placed + next }
                .lastOrNull { it.size <= PODIUM_PLACES }
                .orEmpty()
            return Podium(top, standings.drop(top.size))
        }
    }
}
