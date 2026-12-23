package se.consid.paddla.domain.round

import kotlin.random.Random

private const val ATTEMPTS = 30

/**
 * Searches for a cheap ordering of items: starts from random orders and swaps two items as long as that lowers the
 * cost. Not guaranteed to find the best order, but it is fast for any tournament size.
 */
class OrderOptimizer(private val random: Random) {
    fun <T> optimize(items: List<T>, cost: (List<T>) -> Int): List<T> =
        (1..ATTEMPTS).map { improve(items.shuffled(random), cost) }.minBy(cost)

    private fun <T> improve(start: List<T>, cost: (List<T>) -> Int): List<T> {
        val order = start.toMutableList()
        var best = cost(order)
        var improved = true
        while (improved) {
            improved = false
            for (i in order.indices) {
                for (j in i + 1 until order.size) {
                    order.swap(i, j)
                    val candidate = cost(order)
                    if (candidate < best) {
                        best = candidate
                        improved = true
                    } else {
                        order.swap(i, j)
                    }
                }
            }
        }
        return order
    }

    private fun <T> MutableList<T>.swap(i: Int, j: Int) {
        this[i] = this[j].also { this[j] = this[i] }
    }
}
