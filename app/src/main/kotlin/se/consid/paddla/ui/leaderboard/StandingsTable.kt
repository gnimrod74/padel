package se.consid.paddla.ui.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import se.consid.paddla.R
import se.consid.paddla.domain.scoring.Standing

private val LeaderBackground = Color(0xFFF2FBD3)

fun standingTag(index: Int): String = "standing-$index"

/** Position, player, points and points difference, best first. Only the [rows] of [standings] are listed. */
@Composable
fun StandingsTable(standings: List<Standing>, rows: IntRange = standings.indices) {
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
        TableRow(
            position = stringResource(R.string.column_position),
            name = stringResource(R.string.column_player),
            points = stringResource(R.string.column_points),
            difference = stringResource(R.string.column_difference),
            header = true
        )
        // Nobody leads while everybody shares the first position.
        val hasLeader = standings.any { it.position > 1 }
        rows.forEach { index ->
            val standing = standings[index]
            val description = standingDescription(standing)
            HorizontalDivider()
            val leader = hasLeader && standing.position == 1
            TableRow(
                position = standing.position.toString(),
                name = standing.player.name,
                points = standing.points.toString(),
                difference = signed(standing.difference),
                bold = leader,
                modifier = Modifier
                    .background(if (leader) LeaderBackground else Color.Transparent)
                    .testTag(standingTag(index))
                    .semantics(mergeDescendants = true) { contentDescription = description }
            )
        }
    }
}

/** What a screen reader says for one player's line or podium step. */
@Composable
fun standingDescription(standing: Standing): String = stringResource(
    R.string.standing_description,
    standing.position,
    standing.player.name,
    standing.points,
    signed(standing.difference)
)

private fun signed(value: Int): String = when {
    value > 0 -> "+$value"
    value < 0 -> "−${-value}"
    else -> "0"
}

@Composable
private fun TableRow(
    position: String,
    name: String,
    points: String,
    difference: String,
    modifier: Modifier = Modifier,
    header: Boolean = false,
    bold: Boolean = false
) {
    val style = if (header) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyLarge
    val color = if (header) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
    val weight = if (bold) FontWeight.Bold else FontWeight.Normal
    Row(modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 9.dp)) {
        Text(position, Modifier.width(34.dp), color, style = style, fontWeight = FontWeight.Bold)
        Text(name, Modifier.weight(1f), color, style = style, fontWeight = weight)
        // The points column grows with the font size, so that its header is not broken in the middle of the word.
        val pointsWidth = with(LocalDensity.current) { maxOf(72.dp, 12.sp.toDp() * 4) }
        listOf(points to pointsWidth, difference to 64.dp).forEach { (value, width) ->
            Text(value, Modifier.width(width), color, style = style, fontWeight = weight, textAlign = TextAlign.End)
        }
    }
}
