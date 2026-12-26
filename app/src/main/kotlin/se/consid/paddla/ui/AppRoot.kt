package se.consid.paddla.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import se.consid.paddla.domain.setup.TournamentConfig
import se.consid.paddla.domain.tournament.Tournament
import se.consid.paddla.domain.tournament.TournamentProgress
import se.consid.paddla.ui.final.FinalStandingsScreen
import se.consid.paddla.ui.leaderboard.LeaderboardScreen
import se.consid.paddla.ui.round.RoundScreen
import se.consid.paddla.ui.setup.SetupScreen
import se.consid.paddla.ui.setup.SetupViewModel

/** Shows the screen that belongs to the state of the tournament. */
@Composable
fun AppRoot(
    appViewModel: AppViewModel = viewModel(),
    setupViewModel: SetupViewModel = viewModel(),
    tournamentViewModel: TournamentViewModel = viewModel()
) {
    val tournament by tournamentViewModel.state.collectAsState()
    when (val state = tournament) {
        Tournament.Setup -> {
            val isPlanning by tournamentViewModel.isPlanning.collectAsState()
            Setup(setupViewModel, isPlanning) {
                appViewModel.select(TournamentTab.ROUND)
                tournamentViewModel.start(it)
            }
        }

        is Tournament.InRound -> InRound(state.progress, appViewModel, tournamentViewModel)

        is Tournament.Finished -> FinalStandingsScreen(state.progress, tournamentViewModel::newTournament)
    }
}

@Composable
private fun Setup(viewModel: SetupViewModel, isPlanning: Boolean, onStart: (TournamentConfig) -> Unit) {
    val state by viewModel.state.collectAsState()
    SetupScreen(
        state = state,
        onDraftChange = viewModel::onDraftChange,
        onAddPlayer = viewModel::addPlayer,
        onRemovePlayer = viewModel::removePlayer,
        onCourtsChange = viewModel::changeCourts,
        onPointsChange = viewModel::changePoints,
        onRoundsChange = viewModel::changeRounds,
        onStart = { state.config?.let(onStart) },
        isPlanning = isPlanning
    )
}

@Composable
private fun InRound(progress: TournamentProgress, appViewModel: AppViewModel, viewModel: TournamentViewModel) {
    val tab by appViewModel.tab.collectAsState()
    BackHandler(enabled = tab != TournamentTab.ROUND) { appViewModel.select(TournamentTab.ROUND) }
    TournamentScaffold(selected = tab, onSelect = appViewModel::select) {
        when (tab) {
            TournamentTab.ROUND -> RoundScreen(
                state = progress,
                onScore = viewModel::enterScore,
                onNextRound = viewModel::nextRound,
                onFinish = viewModel::finish
            )

            TournamentTab.LEADERBOARD -> LeaderboardScreen(progress)
        }
    }
}
