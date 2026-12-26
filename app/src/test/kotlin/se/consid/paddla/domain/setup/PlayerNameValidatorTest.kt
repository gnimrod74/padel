package se.consid.paddla.domain.setup

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerNameValidatorTest {
    private val validator = PlayerNameValidator()

    @Test
    fun `validate - should return no errors - when all names are non-empty and unique`() {
        assertEquals(emptyList<SetupError>(), validator.validate(listOf("Anna", "Bo", "Cia")))
    }

    @Test
    fun `validate - should report blank name with its index - when a name is empty`() {
        assertEquals(listOf<SetupError>(SetupError.BlankName(1)), validator.validate(listOf("Anna", "", "Cia")))
    }

    @Test
    fun `validate - should report blank name - when a name is only whitespace`() {
        assertEquals(listOf<SetupError>(SetupError.BlankName(0)), validator.validate(listOf("   ", "Bo")))
    }

    @Test
    fun `validate - should report duplicate - when names differ only by case`() {
        assertEquals(
            listOf<SetupError>(SetupError.DuplicateName("Anna")),
            validator.validate(listOf("Anna", "Bo", "anna"))
        )
    }

    @Test
    fun `validate - should report duplicate - when names differ only by surrounding whitespace`() {
        assertEquals(
            listOf<SetupError>(SetupError.DuplicateName("Anna")),
            validator.validate(listOf("Anna", " Anna "))
        )
    }

    @Test
    fun `validate - should report each duplicated name once - when a name occurs three times`() {
        assertEquals(
            listOf<SetupError>(SetupError.DuplicateName("Bo")),
            validator.validate(listOf("Bo", "bo", "BO", "Cia"))
        )
    }

    @Test
    fun `validate - should not count blanks as duplicates - when several names are empty`() {
        assertEquals(
            listOf<SetupError>(SetupError.BlankName(0), SetupError.BlankName(1)),
            validator.validate(listOf("", " "))
        )
    }

    @Test
    fun `validate - should return no errors - when a name has 15 characters and surrounding spaces`() {
        assertEquals(emptyList<SetupError>(), validator.validate(listOf("  ${"a".repeat(15)}  ")))
    }

    @Test
    fun `validate - should report too long name with its index - when a name has 16 characters`() {
        assertEquals(
            listOf<SetupError>(SetupError.NameTooLong(index = 1, max = 15)),
            validator.validate(listOf("Anna", "a".repeat(16)))
        )
    }

    @Test
    fun `validate - should return no errors - when the list is empty`() {
        assertEquals(emptyList<SetupError>(), validator.validate(emptyList()))
    }
}
