package se.consid.paddla.ui.final

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import se.consid.paddla.R
import se.consid.paddla.domain.scoring.Standing
import se.consid.paddla.ui.leaderboard.standingDescription

fun podiumTag(index: Int): String = "podium-$index"

private data class Step(val medal: String, val height: Int, val color: Color)

private val steps = listOf(
    Step("🥇", 128, Color(0xFF0B6E4F)),
    Step("🥈", 100, Color(0xFF2E7D63)),
    Step("🥉", 80, Color(0xFF4B7A69))
)

/** Up to three players, the best in the middle. Height and medal follow the position, so ties look alike. */
@Composable
fun PodiumCard(top: List<Standing>) {
    val indexed = top.withIndex().toList()
    val displayOrder = listOfNotNull(indexed.getOrNull(1), indexed.getOrNull(0), indexed.getOrNull(2))
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Bottom
    ) {
        displayOrder.forEach { (index, standing) -> Pod(standing, Modifier.testTag(podiumTag(index))) }
    }
}

@Composable
private fun Pod(standing: Standing, modifier: Modifier) {
    val step = steps[standing.position - 1]
    val description = standingDescription(standing)
    Column(
        modifier = modifier
            .width(104.dp)
            .heightIn(min = step.height.dp)
            .background(step.color, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .padding(horizontal = 6.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(step.medal, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLarge)
        Text(
            text = standing.player.name,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = stringResource(R.string.podium_points, standing.points),
            style = MaterialTheme.typography.bodySmall,
            color = Color.White
        )
    }
}
