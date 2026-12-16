package se.consid.paddla.domain.setup

/** A tournament participant. Names are compared ignoring case and surrounding whitespace. */
data class Player(val name: String) {
    val key: String get() = name.trim().lowercase()
}
