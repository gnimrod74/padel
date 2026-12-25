package se.consid.paddla.ui.final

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.consid.paddla.R
import se.consid.paddla.domain.tournament.TournamentProgress
import se.consid.paddla.ui.AppHeader
import se.consid.paddla.ui.leaderboard.StandingsTable
import se.consid.paddla.ui.leaderboard.TableCard

/** The result of a finished tournament (FR-16). */
@Composable
fun FinalStandingsScreen(progress: TournamentProgress, onNewTournament: () -> Unit) {
    val podium = Podium.of(progress.standings)
    val rounds = progress.config.rounds
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppHeader(
            title = stringResource(R.string.final_title),
            subtitle = pluralStringResource(R.plurals.tournament_complete, rounds, rounds)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (podium.top.isNotEmpty()) TableCard { PodiumCard(podium.top) }
            if (podium.rest.isNotEmpty()) TableCard { StandingsTable(podium.rest) }
        }
        Button(
            onClick = onNewTournament,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onBackground
            )
        ) {
            Text(stringResource(R.string.new_tournament))
        }
    }
}
