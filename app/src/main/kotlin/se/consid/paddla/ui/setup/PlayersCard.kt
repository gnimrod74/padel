package se.consid.paddla.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import se.consid.paddla.R
import se.consid.paddla.domain.setup.SetupDefaults

@Composable
fun PlayersCard(
    state: SetupUiState,
    onDraftChange: (String) -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (Int) -> Unit
) {
    SetupCard(title = stringResource(R.string.players_title, state.playerCount)) {
        state.names.forEachIndexed { index, name ->
            PlayerRow(name = name, onRemove = { onRemovePlayer(index) })
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }
        AddPlayerRow(state, onDraftChange, onAddPlayer)
        PlayersMessages(state)
    }
}

@Composable
private fun PlayerRow(name: String, onRemove: () -> Unit) {
    val removeDescription = stringResource(R.string.remove_player, name)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        IconButton(
            onClick = onRemove,
            modifier = Modifier.semantics { contentDescription = removeDescription }
        ) {
            Text(
                text = "✕",
                modifier = Modifier.clearAndSetSemantics {
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AddPlayerRow(state: SetupUiState, onDraftChange: (String) -> Unit, onAddPlayer: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = state.draft,
            onValueChange = onDraftChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.player_name_hint)) },
            singleLine = true,
            isError = state.duplicateDraft != null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onAddPlayer() })
        )
        Button(onClick = onAddPlayer, enabled = state.canAdd) {
            Text(stringResource(R.string.add))
        }
    }
}

@Composable
private fun PlayersMessages(state: SetupUiState) {
    state.duplicateDraft?.let { Message(stringResource(R.string.error_duplicate_name, it), isError = true) }
    if (state.showMissingPlayers) {
        val text = stringResource(R.string.error_too_few_players, SetupDefaults.MIN_PLAYERS, state.missingPlayers)
        Message(text, isError = true)
    }
    if (state.isFull) {
        Message(stringResource(R.string.max_players_reached, SetupDefaults.MAX_PLAYERS), isError = false)
    }
    if (state.sitOutPerRound > 0) {
        val count = state.sitOutPerRound
        Message(pluralStringResource(R.plurals.sit_out_hint, count, count), isError = false)
    }
}

@Composable
private fun Message(text: String, isError: Boolean) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodySmall,
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
    )
}
