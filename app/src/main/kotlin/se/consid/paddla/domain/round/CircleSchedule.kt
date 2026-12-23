package se.consid.paddla.domain.round

/**
 * The "circle method" for round robins: splits an even number of items into pairs so that over size - 1
 * consecutive rounds every item is paired with every other item exactly once.
 */
class CircleSchedule<T>(private val items: List<T>) {
    init {
        require(items.size >= 2 && items.size % 2 == 0) { "Needs an even number of items" }
    }

    fun pairs(roundIndex: Int): List<Pair<T, T>> {
        val rotating = items.drop(1)
        val shift = roundIndex % rotating.size
        val circle = listOf(items.first()) + rotating.drop(shift) + rotating.take(shift)
        return List(circle.size / 2) { circle[it] to circle[circle.lastIndex - it] }
    }
}
