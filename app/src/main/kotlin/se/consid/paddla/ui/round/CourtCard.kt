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

fun courtTag(court: Int): String = "court-$court"

/** One match: the two teams facing each other. */
@Composable
fun CourtCard(match: Match) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag(courtTag(match.court)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = stringResource(R.string.court_title, match.court).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamNames(match.home, TextAlign.Start, Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.versus),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TeamNames(match.away, TextAlign.End, Modifier.weight(1f))
            }
        }
    }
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
