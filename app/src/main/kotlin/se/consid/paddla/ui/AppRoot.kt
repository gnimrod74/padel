package se.consid.paddla.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import se.consid.paddla.ui.round.RoundPlaceholderScreen
import se.consid.paddla.ui.setup.SetupScreen
import se.consid.paddla.ui.setup.SetupViewModel

@Composable
fun AppRoot(appViewModel: AppViewModel = viewModel(), setupViewModel: SetupViewModel = viewModel()) {
    val config by appViewModel.config.collectAsState()
    val setupState by setupViewModel.state.collectAsState()
    val started = config
    if (started == null) {
        SetupScreen(
            state = setupState,
            onDraftChange = setupViewModel::onDraftChange,
            onAddPlayer = setupViewModel::addPlayer,
            onRemovePlayer = setupViewModel::removePlayer,
            onCourtsChange = setupViewModel::changeCourts,
            onPointsChange = setupViewModel::changePoints,
            onRoundsChange = setupViewModel::changeRounds,
            onStart = { setupState.config?.let(appViewModel::start) }
        )
    } else {
        RoundPlaceholderScreen(config = started, onBack = appViewModel::backToSetup)
    }
}
