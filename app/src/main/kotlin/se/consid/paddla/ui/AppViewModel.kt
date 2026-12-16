package se.consid.paddla.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import se.consid.paddla.domain.setup.TournamentConfig

/** Decides which screen is shown: setup while there is no config, the tournament once one has been started. */
class AppViewModel : ViewModel() {
    private val mutableConfig = MutableStateFlow<TournamentConfig?>(null)
    val config: StateFlow<TournamentConfig?> = mutableConfig.asStateFlow()

    fun start(config: TournamentConfig) {
        mutableConfig.value = config
    }

    fun backToSetup() {
        mutableConfig.value = null
    }
}
