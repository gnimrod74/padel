package se.consid.paddla.ui.round

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import se.consid.paddla.domain.scoring.Side
import se.consid.paddla.domain.tournament.TournamentProgress

/** Courts to the left; sitting-out list and button to the right, so the button does not take height from courts. */
@Composable
fun LandscapeRound(
    state: TournamentProgress,
    onScoreClick: (court: Int, side: Side) -> Unit,
    onNextRound: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1.6f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            state.current.matches.forEach { match ->
                CourtCard(match, state.result(match.court), showHint = false) { onScoreClick(match.court, it) }
            }
        }
        Column(modifier = Modifier.weight(1f).fillMaxHeight().padding(vertical = 10.dp)) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                if (state.current.sittingOut.isNotEmpty()) SittingOutCard(state.current.sittingOut)
            }
            RoundActions(state, onNextRound, onFinish)
        }
    }
}
