package se.consid.paddla.domain.setup

import org.junit.Assert.assertEquals
import org.junit.Test

class SetupDefaultsTest {
    @Test
    fun `defaultCourts - should round down players divided by 4 - when count is not a multiple of 4`() {
        assertEquals(1, SetupDefaults.defaultCourts(5))
        assertEquals(2, SetupDefaults.defaultCourts(9))
        assertEquals(2, SetupDefaults.defaultCourts(11))
    }

    @Test
    fun `defaultCourts - should return players divided by 4 - when count is a multiple of 4`() {
        assertEquals(1, SetupDefaults.defaultCourts(4))
        assertEquals(2, SetupDefaults.defaultCourts(8))
    }

    @Test
    fun `defaultRounds - should return players minus 1 - when any player count is given`() {
        assertEquals(4, SetupDefaults.defaultRounds(5))
        assertEquals(7, SetupDefaults.defaultRounds(8))
        assertEquals(8, SetupDefaults.defaultRounds(9))
    }

    @Test
    fun `sitOutCount - should return surplus players - when count is not a multiple of 4`() {
        assertEquals(1, SetupDefaults.sitOutCount(playerCount = 5, courts = 1))
        assertEquals(1, SetupDefaults.sitOutCount(playerCount = 9, courts = 2))
        assertEquals(3, SetupDefaults.sitOutCount(playerCount = 11, courts = 2))
    }

    @Test
    fun `sitOutCount - should return zero - when count is a multiple of 4 and all courts are used`() {
        assertEquals(0, SetupDefaults.sitOutCount(playerCount = 8, courts = 2))
    }

    @Test
    fun `sitOutCount - should include extra players - when fewer courts than possible are used`() {
        assertEquals(4, SetupDefaults.sitOutCount(playerCount = 8, courts = 1))
    }
}
