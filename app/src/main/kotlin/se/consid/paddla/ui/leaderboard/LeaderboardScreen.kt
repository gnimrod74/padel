package se.consid.paddla.ui.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.consid.paddla.R
import se.consid.paddla.domain.scoring.Standing
import se.consid.paddla.domain.tournament.TournamentProgress
import se.consid.paddla.ui.AppHeader
import se.consid.paddla.ui.isLandscape

/** The live ranking (FR-13). */
@Composable
fun LeaderboardScreen(state: TournamentProgress) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppHeader(title = stringResource(R.string.leaderboard), subtitle = progress(state))
        val body = Modifier
            .weight(1f)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
        val standings = state.standings
        if (isLandscape()) {
            TwoColumns(standings, body)
        } else {
            Column(modifier = body, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TableCard { StandingsTable(standings) }
                TieBreakNote()
            }
        }
    }
}

/** The upper half of the ranking to the left and the rest to the right. */
@Composable
private fun TwoColumns(standings: List<Standing>, modifier: Modifier) {
    val leftCount = (standings.size + 1) / 2
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(modifier = Modifier.weight(1f)) {
            TableCard { StandingsTable(standings, 0 until leftCount) }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TableCard { StandingsTable(standings, leftCount until standings.size) }
            TieBreakNote()
        }
    }
}

@Composable
private fun TieBreakNote() {
    Text(
        text = stringResource(R.string.tie_break_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun progress(state: TournamentProgress): String = when {
    state.isRoundPartlyScored ->
        stringResource(R.string.round_in_progress, state.current.number, state.config.rounds)

    state.completedRounds == 0 -> stringResource(R.string.no_scores_yet)

    else -> stringResource(R.string.after_round, state.completedRounds, state.config.rounds)
}
