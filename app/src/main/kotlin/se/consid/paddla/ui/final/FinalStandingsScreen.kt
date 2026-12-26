package se.consid.paddla.ui.final

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import se.consid.paddla.ui.isLandscape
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
        val body = Modifier
            .weight(1f)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        if (isLandscape()) {
            Row(
                modifier = body.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Winners(podium)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        Others(podium)
                    }
                    NewTournamentButton(onNewTournament, Modifier.padding(top = 8.dp))
                }
            }
        } else {
            Column(
                modifier = body
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Winners(podium)
                Others(podium)
            }
            NewTournamentButton(
                onNewTournament,
                Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun Winners(podium: Podium) {
    if (podium.top.isNotEmpty()) TableCard { PodiumCard(podium.top) }
}

@Composable
private fun Others(podium: Podium) {
    if (podium.rest.isNotEmpty()) TableCard { StandingsTable(podium.rest) }
}

@Composable
private fun NewTournamentButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onBackground
        )
    ) {
        Text(stringResource(R.string.new_tournament))
    }
}
