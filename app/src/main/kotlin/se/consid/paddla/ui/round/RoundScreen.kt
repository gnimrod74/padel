package se.consid.paddla.ui.round

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.consid.paddla.R
import se.consid.paddla.domain.scoring.Side
import se.consid.paddla.domain.tournament.TournamentProgress
import se.consid.paddla.ui.AppHeader

@Composable
fun RoundScreen(
    state: TournamentProgress,
    onScore: (court: Int, side: Side, score: Int) -> Unit,
    onNextRound: () -> Unit,
    onFinish: () -> Unit
) {
    val round = state.current
    // The score being edited. Court 0 means none. Saveable, so the dialog survives rotation.
    var editedCourt by rememberSaveable { mutableIntStateOf(0) }
    var editedSide by rememberSaveable { mutableStateOf(Side.HOME) }
    round.matches.firstOrNull { it.court == editedCourt }?.let { match ->
        ScoreDialog(
            team = (if (editedSide == Side.HOME) match.home else match.away).label,
            total = state.config.pointsPerMatch,
            initial = state.result(match.court)?.score(editedSide),
            onSave = {
                onScore(match.court, editedSide, it)
                editedCourt = 0
            },
            onDismiss = { editedCourt = 0 }
        )
    }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppHeader(
            title = stringResource(R.string.round_title, round.number, state.config.rounds),
            subtitle = stringResource(R.string.round_subtitle, state.config.pointsPerMatch)
        )
        // A new scroll position for each round, so every round starts at the first court.
        key(round.number) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                round.matches.forEach { match ->
                    CourtCard(match, state.result(match.court)) {
                        editedCourt = match.court
                        editedSide = it
                    }
                }
                if (round.sittingOut.isNotEmpty()) SittingOutCard(round.sittingOut)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = if (state.isLastRound) onFinish else onNextRound,
                enabled = state.canAdvance || state.canFinish,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(if (state.isLastRound) R.string.finish_tournament else R.string.next_round))
            }
            footerHint(state)?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun footerHint(state: TournamentProgress): String? = when {
    state.missingScores > 0 ->
        pluralStringResource(R.plurals.scores_left, state.missingScores, state.missingScores)

    state.isLastRound -> stringResource(R.string.last_round)

    else -> null
}
