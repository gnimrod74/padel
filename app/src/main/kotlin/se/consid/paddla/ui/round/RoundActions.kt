package se.consid.paddla.ui.round

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import se.consid.paddla.R
import se.consid.paddla.domain.tournament.TournamentProgress

/** Next round, or Finish on the last one, with a note on what is left to do. */
@Composable
fun RoundActions(
    state: TournamentProgress,
    onNextRound: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = if (state.isLastRound) onFinish else onNextRound,
            enabled = state.canAdvance || state.canFinish,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(if (state.isLastRound) R.string.finish_tournament else R.string.next_round))
        }
        hint(state)?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun hint(state: TournamentProgress): String? = when {
    state.missingScores > 0 ->
        pluralStringResource(R.plurals.scores_left, state.missingScores, state.missingScores)

    state.isLastRound -> stringResource(R.string.last_round)

    else -> null
}
