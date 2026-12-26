package se.consid.paddla.ui.round

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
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

/** Courts and sitting-out list in one scrolling column, with the button below. */
@Composable
fun PortraitRound(
    state: TournamentProgress,
    onScoreClick: (court: Int, side: Side) -> Unit,
    onNextRound: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.current.matches.forEach { match ->
                CourtCard(match, state.result(match.court), showHint = true) { onScoreClick(match.court, it) }
            }
            if (state.current.sittingOut.isNotEmpty()) SittingOutCard(state.current.sittingOut)
        }
        RoundActions(state, onNextRound, onFinish, Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
    }
}
