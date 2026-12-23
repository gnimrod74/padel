package se.consid.paddla.ui.round

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.consid.paddla.R
import se.consid.paddla.ui.AppHeader

@Composable
fun RoundScreen(state: RoundUiState, onNextRound: () -> Unit, onBack: () -> Unit) {
    val round = state.current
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
                round.matches.forEach { CourtCard(it) }
                if (round.sittingOut.isNotEmpty()) SittingOutCard(round.sittingOut)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(onClick = onNextRound, enabled = !state.isLastRound, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.next_round))
            }
            if (state.isLastRound) {
                Text(
                    text = stringResource(R.string.last_round),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.back_to_setup))
            }
        }
    }
}
