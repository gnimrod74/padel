package se.consid.paddla.ui.round

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import se.consid.paddla.R
import se.consid.paddla.domain.round.Match
import se.consid.paddla.domain.round.Team
import se.consid.paddla.domain.scoring.MatchResult
import se.consid.paddla.domain.scoring.Side

fun courtTag(court: Int): String = "court-$court"

/** One match: the two teams facing each other, with their scores. */
@Composable
fun CourtCard(match: Match, result: MatchResult?, showHint: Boolean, onScoreClick: (Side) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag(courtTag(match.court)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Caption(stringResource(R.string.court_title, match.court))
                Caption(
                    text = stringResource(if (result == null) R.string.waiting_for_score else R.string.score_entered),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamNames(match.home, TextAlign.Start, Modifier.weight(1f))
                ScoreBox(match.court, Side.HOME, match.home.label, result) { onScoreClick(Side.HOME) }
                Text(
                    text = stringResource(R.string.score_separator),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ScoreBox(match.court, Side.AWAY, match.away.label, result) { onScoreClick(Side.AWAY) }
                TeamNames(match.away, TextAlign.End, Modifier.weight(1f))
            }
            if (showHint) ScoreHint(result)
        }
    }
}

@Composable
private fun ScoreHint(result: MatchResult?) {
    Text(
        text = if (result == null) {
            stringResource(R.string.score_hint_empty)
        } else {
            stringResource(R.string.score_hint_entered, result.total, result.enteredScore)
        },
        modifier = Modifier.padding(top = 8.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

val Team.label: String get() = players.joinToString(" & ") { it.name }

@Composable
private fun Caption(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        textAlign = textAlign,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun TeamNames(team: Team, align: TextAlign, modifier: Modifier) {
    Column(modifier = modifier) {
        team.players.forEach {
            Text(
                text = it.name,
                modifier = Modifier.fillMaxWidth(),
                textAlign = align,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
