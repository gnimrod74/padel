package se.consid.paddla.domain.setup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupValidatorTest {
    private val validator = SetupValidator()

    private fun names(count: Int) = (1..count).map { "Player $it" }

    private fun validConfig(input: SetupInput): TournamentConfig =
        (validator.validate(input) as SetupResult.Valid).config

    private fun errors(input: SetupInput) = (validator.validate(input) as SetupResult.Invalid).errors

    @Test
    fun `validate - should return config with defaults - when only 5 names are given`() {
        val config = validConfig(SetupInput(names(5)))

        assertEquals(1, config.courts)
        assertEquals(24, config.pointsPerMatch)
        assertEquals(4, config.rounds)
        assertEquals(1, config.sitOutPerRound)
    }

    @Test
    fun `validate - should return config with defaults - when 8 names are given`() {
        val config = validConfig(SetupInput(names(8)))

        assertEquals(2, config.courts)
        assertEquals(7, config.rounds)
        assertEquals(0, config.sitOutPerRound)
    }

    @Test
    fun `validate - should return config with defaults - when 9 names are given`() {
        val config = validConfig(SetupInput(names(9)))

        assertEquals(2, config.courts)
        assertEquals(8, config.rounds)
        assertEquals(1, config.sitOutPerRound)
    }

    @Test
    fun `validate - should use overrides - when courts, points and rounds are given`() {
        val config = validConfig(SetupInput(names(9), courts = 1, pointsPerMatch = 32, rounds = 5))

        assertEquals(1, config.courts)
        assertEquals(32, config.pointsPerMatch)
        assertEquals(5, config.rounds)
        assertEquals(5, config.sitOutPerRound)
    }

    @Test
    fun `validate - should trim names in the config - when names have surrounding whitespace`() {
        val config = validConfig(SetupInput(listOf(" Anna ", "Bo", "Cia", "Dan", "Eva ")))

        assertEquals(listOf("Anna", "Bo", "Cia", "Dan", "Eva"), config.players.map { it.name })
    }

    @Test
    fun `validate - should keep entered order - when names are valid`() {
        val config = validConfig(SetupInput(listOf("Eva", "Dan", "Cia", "Bo", "Anna")))

        assertEquals(listOf("Eva", "Dan", "Cia", "Bo", "Anna"), config.players.map { it.name })
    }

    @Test
    fun `validate - should report too few players - when there are 4 players`() {
        assertEquals(listOf<SetupError>(SetupError.TooFewPlayers(1)), errors(SetupInput(names(4))))
    }

    @Test
    fun `validate - should report how many players are missing - when there are 3 players`() {
        assertEquals(listOf<SetupError>(SetupError.TooFewPlayers(2)), errors(SetupInput(names(3))))
    }

    @Test
    fun `validate - should report too few players - when there are no players`() {
        assertEquals(listOf<SetupError>(SetupError.TooFewPlayers(5)), errors(SetupInput(emptyList())))
    }

    @Test
    fun `validate - should report name errors and player count together - when both are wrong`() {
        val result = errors(SetupInput(listOf("Anna", "anna", "Bo")))

        assertEquals(listOf<SetupError>(SetupError.DuplicateName("Anna"), SetupError.TooFewPlayers(2)), result)
    }

    @Test
    fun `validate - should cap the courts - when courts exceed players divided by 4`() {
        assertEquals(2, validConfig(SetupInput(names(9), courts = 3)).courts)
    }

    @Test
    fun `validate - should report courts out of range - when courts is zero`() {
        assertEquals(
            listOf<SetupError>(SetupError.CourtsOutOfRange(min = 1, max = 2)),
            errors(SetupInput(names(8), courts = 0))
        )
    }

    @Test
    fun `validate - should accept the maximum number of courts - when courts equals players divided by 4`() {
        assertEquals(2, validConfig(SetupInput(names(9), courts = 2)).courts)
    }

    @Test
    fun `validate - should report points out of range - when points per match is zero`() {
        assertEquals(
            listOf<SetupError>(SetupError.PointsOutOfRange(min = 1, max = 99)),
            errors(SetupInput(names(5), pointsPerMatch = 0))
        )
    }

    @Test
    fun `validate - should report points out of range - when points per match is above the maximum`() {
        assertEquals(
            listOf<SetupError>(SetupError.PointsOutOfRange(min = 1, max = 99)),
            errors(SetupInput(names(5), pointsPerMatch = 100))
        )
    }

    @Test
    fun `validate - should accept points at both limits - when points are 1 and 99`() {
        assertEquals(1, validConfig(SetupInput(names(5), pointsPerMatch = 1)).pointsPerMatch)
        assertEquals(99, validConfig(SetupInput(names(5), pointsPerMatch = 99)).pointsPerMatch)
    }

    @Test
    fun `validate - should report rounds out of range - when rounds is zero`() {
        assertEquals(
            listOf<SetupError>(SetupError.RoundsOutOfRange(min = 1, max = 99)),
            errors(SetupInput(names(5), rounds = 0))
        )
    }

    @Test
    fun `validate - should report rounds out of range - when rounds is above the maximum`() {
        assertEquals(
            listOf<SetupError>(SetupError.RoundsOutOfRange(min = 1, max = 99)),
            errors(SetupInput(names(5), rounds = 100))
        )
    }

    @Test
    fun `validate - should not report courts - when player count is too low to determine a maximum`() {
        val result = errors(SetupInput(names(3), courts = 2))

        assertEquals(listOf<SetupError>(SetupError.TooFewPlayers(2)), result)
    }

    @Test
    fun `validate - should resolve the settings - when there are no players`() {
        val settings = validator.validate(SetupInput(emptyList())).settings

        val expected = SetupSettings(courts = 0, maxCourts = 0, pointsPerMatch = 24, rounds = 1, sitOutPerRound = 0)

        assertEquals(expected, settings)
    }

    @Test
    fun `validate - should report no sit-outs - when there are too few players`() {
        assertEquals(0, validator.validate(SetupInput(names(3))).settings.sitOutPerRound)
    }

    @Test
    fun `validate - should keep the chosen values in the settings - when the input is invalid`() {
        val settings = validator.validate(SetupInput(names(3), pointsPerMatch = 32, rounds = 6)).settings

        assertEquals(32, settings.pointsPerMatch)
        assertEquals(6, settings.rounds)
    }

    @Test
    fun `validate - should accept the maximum number of players - when there are 32 players`() {
        val config = validConfig(SetupInput(names(32)))

        assertEquals(8, config.courts)
        assertEquals(31, config.rounds)
    }

    @Test
    fun `validate - should report too many players - when there are 33 players`() {
        assertEquals(listOf<SetupError>(SetupError.TooManyPlayers(32)), errors(SetupInput(names(33))))
    }

    @Test
    fun `validate - should return invalid result - when any input is wrong`() {
        assertTrue(validator.validate(SetupInput(names(5), rounds = 0)) is SetupResult.Invalid)
    }
}
