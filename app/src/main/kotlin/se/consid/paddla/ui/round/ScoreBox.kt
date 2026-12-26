package se.consid.paddla.ui.round

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import se.consid.paddla.R
import se.consid.paddla.domain.scoring.MatchResult
import se.consid.paddla.domain.scoring.Side

fun scoreTag(court: Int, side: Side): String = "score-$court-$side"

/** A tappable score. The entered side is outlined, the calculated side is shaded. */
@Composable
fun ScoreBox(court: Int, side: Side, team: String, result: MatchResult?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val value = result?.score(side)?.toString()
    val spoken = value ?: stringResource(R.string.score_missing)
    val description = stringResource(R.string.score_description, team, spoken)
    Surface(
        onClick = onClick,
        modifier = Modifier
            .sizeIn(minWidth = 56.dp, minHeight = 48.dp)
            .testTag(scoreTag(court, side))
            .semantics {
                contentDescription = description
                role = Role.Button
            },
        shape = RoundedCornerShape(10.dp),
        color = if (result != null && result.entered != side) colors.surfaceVariant else colors.surface,
        border = BorderStroke(1.5.dp, if (result?.entered == side) colors.primary else colors.outline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = value ?: "?",
                modifier = Modifier.clearAndSetSemantics {},
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (result?.entered == side) colors.onSurface else colors.onSurfaceVariant
            )
        }
    }
}
