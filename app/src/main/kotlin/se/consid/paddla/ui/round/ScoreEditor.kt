package se.consid.paddla.ui.round

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import se.consid.paddla.domain.scoring.Side
import se.consid.paddla.domain.tournament.TournamentProgress

/** Shows the score dialog over [content] once it asks for a score of the current round to be edited. */
@Composable
fun ScoreEditor(
    state: TournamentProgress,
    onScore: (court: Int, side: Side, score: Int) -> Unit,
    content: @Composable (onScoreClick: (court: Int, side: Side) -> Unit) -> Unit
) {
    // The score being edited. Court 0 means none. Saveable, so the dialog survives rotation.
    var editedCourt by rememberSaveable { mutableIntStateOf(0) }
    var editedSide by rememberSaveable { mutableStateOf(Side.HOME) }
    state.current.matches.firstOrNull { it.court == editedCourt }?.let { match ->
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
    content { court, side ->
        editedCourt = court
        editedSide = side
    }
}
