package se.consid.paddla.ui.round

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import se.consid.paddla.R

const val SCORE_INPUT_TAG = "score-input"

/** A focused number field for a score of at most two digits. The keyboard's Done key saves. */
@Composable
fun ScoreField(
    text: String,
    total: Int,
    isError: Boolean,
    onTextChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    OutlinedTextField(
        value = text,
        onValueChange = { new -> onTextChange(new.filter(Char::isDigit).take(2)) },
        modifier = modifier.focusRequester(focusRequester).testTag(SCORE_INPUT_TAG),
        singleLine = true,
        isError = isError,
        label = { Text(stringResource(R.string.score_range, total)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() })
    )
}
