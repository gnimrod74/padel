package se.consid.paddla.ui.round

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import se.consid.paddla.R
import se.consid.paddla.domain.scoring.Side
import se.consid.paddla.domain.tournament.TournamentProgress
import se.consid.paddla.ui.AppHeader
import se.consid.paddla.ui.isLandscape

@Composable
fun RoundScreen(
    state: TournamentProgress,
    onScore: (court: Int, side: Side, score: Int) -> Unit,
    onNextRound: () -> Unit,
    onFinish: () -> Unit
) {
    val round = state.current
    ScoreEditor(state, onScore) { onScoreClick ->
        Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            AppHeader(
                title = stringResource(R.string.round_title, round.number, state.config.rounds),
                subtitle = stringResource(R.string.round_subtitle, state.config.pointsPerMatch)
            )
            val body = Modifier.weight(1f)
            // A new scroll position for each round, so every round starts at the first court.
            key(round.number) {
                if (isLandscape()) {
                    LandscapeRound(state, onScoreClick, onNextRound, onFinish, body)
                } else {
                    PortraitRound(state, onScoreClick, onNextRound, onFinish, body)
                }
            }
        }
    }
}
