package se.consid.paddla.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import se.consid.paddla.domain.setup.TournamentConfig

/** The screens that can be switched between while a tournament is running. */
enum class TournamentTab { ROUND, LEADERBOARD }

/** Decides which screen is shown: setup while there is no config, the tournament once one has been started. */
class AppViewModel : ViewModel() {
    private val mutableConfig = MutableStateFlow<TournamentConfig?>(null)
    val config: StateFlow<TournamentConfig?> = mutableConfig.asStateFlow()

    private val mutableTab = MutableStateFlow(TournamentTab.ROUND)
    val tab: StateFlow<TournamentTab> = mutableTab.asStateFlow()

    fun start(config: TournamentConfig) {
        mutableTab.value = TournamentTab.ROUND
        mutableConfig.value = config
    }

    fun select(tab: TournamentTab) {
        mutableTab.value = tab
    }

    fun backToSetup() {
        mutableConfig.value = null
    }
}
