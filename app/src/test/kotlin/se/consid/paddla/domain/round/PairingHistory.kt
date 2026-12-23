package se.consid.paddla.domain.round

import se.consid.paddla.domain.setup.Player

/** How many times any two players have been partners or opponents in [rounds]. */
class PairingHistory(rounds: List<Round>) {
    private val partners = count(rounds) { match ->
        listOf(match.home.first to match.home.second, match.away.first to match.away.second)
    }
    private val opponents = count(rounds) { match ->
        match.home.players.flatMap { home -> match.away.players.map { away -> home to away } }
    }

    fun partnerCount(a: Player, b: Player): Int = partners[setOf(a, b)] ?: 0

    fun opponentCount(a: Player, b: Player): Int = opponents[setOf(a, b)] ?: 0

    private fun count(rounds: List<Round>, pairs: (Match) -> List<Pair<Player, Player>>): Map<Set<Player>, Int> =
        rounds.flatMap { it.matches }
            .flatMap(pairs)
            .groupingBy { setOf(it.first, it.second) }
            .eachCount()
}
