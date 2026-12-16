package se.consid.paddla.ui.round

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.consid.paddla.R
import se.consid.paddla.domain.setup.TournamentConfig
import se.consid.paddla.ui.AppHeader

/** Temporary screen shown after Start until the real Round screen exists (step 5). */
@Composable
fun RoundPlaceholderScreen(config: TournamentConfig, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppHeader()
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(stringResource(R.string.started_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(
                    R.string.started_summary,
                    config.players.size,
                    config.courts,
                    config.pointsPerMatch,
                    config.rounds
                )
            )
            config.players.forEach { Text(it.name) }
        }
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(stringResource(R.string.back_to_setup))
        }
    }
}
