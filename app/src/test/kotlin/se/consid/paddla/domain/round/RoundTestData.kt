package se.consid.paddla.domain.round

import kotlin.random.Random
import se.consid.paddla.domain.setup.Player
import se.consid.paddla.domain.setup.SetupDefaults
import se.consid.paddla.domain.setup.TournamentConfig

fun players(count: Int): List<Player> = (1..count).map { Player("P$it") }

fun config(playerCount: Int, courts: Int = SetupDefaults.defaultCourts(playerCount), rounds: Int = playerCount - 1) =
    TournamentConfig(players(playerCount), courts, SetupDefaults.DEFAULT_POINTS_PER_MATCH, rounds)

fun generate(config: TournamentConfig, seed: Int, count: Int = config.rounds): List<Round> {
    val generator = RoundGenerator(config, Random(seed))
    return (1..count).fold(emptyList()) { rounds, _ -> rounds + generator.next(rounds) }
}
