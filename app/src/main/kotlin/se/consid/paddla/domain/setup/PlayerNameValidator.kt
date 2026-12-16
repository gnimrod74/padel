package se.consid.paddla.domain.setup

/** Checks player names: non-empty and unique ignoring case (FR-1). */
class PlayerNameValidator {
    fun validate(names: List<String>): List<SetupError> = blankNames(names) + duplicateNames(names)

    private fun blankNames(names: List<String>): List<SetupError> =
        names.withIndex().filter { it.value.isBlank() }.map { SetupError.BlankName(it.index) }

    private fun duplicateNames(names: List<String>): List<SetupError> = names.filter { it.isNotBlank() }
        .groupBy { Player(it).key }
        .filterValues { it.size > 1 }
        .map { SetupError.DuplicateName(it.value.first().trim()) }
}
