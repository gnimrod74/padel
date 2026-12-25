package se.consid.paddla.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The screens that can be switched between while a tournament is running. */
enum class TournamentTab { ROUND, LEADERBOARD }

/** Holds which of the tabs is shown. */
class AppViewModel : ViewModel() {
    private val mutableTab = MutableStateFlow(TournamentTab.ROUND)
    val tab: StateFlow<TournamentTab> = mutableTab.asStateFlow()

    fun select(tab: TournamentTab) {
        mutableTab.value = tab
    }
}
