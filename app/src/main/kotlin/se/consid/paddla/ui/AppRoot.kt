package se.consid.paddla.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import se.consid.paddla.ui.round.RoundScreen
import se.consid.paddla.ui.round.RoundViewModel
import se.consid.paddla.ui.setup.SetupScreen
import se.consid.paddla.ui.setup.SetupViewModel

@Composable
fun AppRoot(
    appViewModel: AppViewModel = viewModel(),
    setupViewModel: SetupViewModel = viewModel(),
    roundViewModel: RoundViewModel = viewModel()
) {
    val config by appViewModel.config.collectAsState()
    val setupState by setupViewModel.state.collectAsState()
    val roundState by roundViewModel.state.collectAsState()
    val round = roundState
    if (config == null || round == null) {
        SetupScreen(
            state = setupState,
            onDraftChange = setupViewModel::onDraftChange,
            onAddPlayer = setupViewModel::addPlayer,
            onRemovePlayer = setupViewModel::removePlayer,
            onCourtsChange = setupViewModel::changeCourts,
            onPointsChange = setupViewModel::changePoints,
            onRoundsChange = setupViewModel::changeRounds,
            onStart = {
                setupState.config?.let {
                    roundViewModel.start(it)
                    appViewModel.start(it)
                }
            }
        )
    } else {
        RoundScreen(state = round, onNextRound = roundViewModel::nextRound, onBack = appViewModel::backToSetup)
    }
}
