package se.consid.paddla.ui.round

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import se.consid.paddla.R
import se.consid.paddla.ui.isLandscape

/** Asks for one team's score. Only whole numbers within 0..[total] can be saved. */
@Composable
fun ScoreDialog(team: String, total: Int, initial: Int?, onSave: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial?.toString().orEmpty()) }
    val score = text.toIntOrNull()?.takeIf { it in 0..total }
    val save = { score?.let(onSave) ?: Unit }
    val title = stringResource(R.string.score_dialog_title, team)
    val field: @Composable (Modifier) -> Unit = { modifier ->
        ScoreField(text, total, isError = text.isNotEmpty() && score == null, { text = it }, save, modifier)
    }
    val saveButton: @Composable () -> Unit = {
        TextButton(onClick = save, enabled = score != null) { Text(stringResource(R.string.save)) }
    }
    val cancelButton: @Composable () -> Unit = {
        TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
    }
    if (isLandscape()) {
        CompactDialog(title, onDismiss) {
            field(Modifier.weight(1f))
            cancelButton()
            saveButton()
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(title) },
            text = { field(Modifier) },
            confirmButton = saveButton,
            dismissButton = cancelButton
        )
    }
}

/** Field and buttons on one row: low enough to stay above the keyboard in landscape. */
@Composable
private fun CompactDialog(title: String, onDismiss: () -> Unit, content: @Composable RowScope.() -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}
