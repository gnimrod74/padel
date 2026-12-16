package se.consid.paddla.ui.setup

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.consid.paddla.R

const val COURTS_TAG = "courts_value"
const val POINTS_TAG = "points_value"
const val ROUNDS_TAG = "rounds_value"

@Composable
fun SettingsCard(
    state: SetupUiState,
    onCourtsChange: (Int) -> Unit,
    onPointsChange: (Int) -> Unit,
    onRoundsChange: (Int) -> Unit
) {
    SetupCard(title = stringResource(R.string.settings_title)) {
        Spacer(Modifier.height(4.dp))
        StepperRow(
            label = stringResource(R.string.courts),
            hint = stringResource(R.string.courts_hint),
            value = state.courts,
            valueTag = COURTS_TAG,
            canDecrease = state.canDecreaseCourts,
            canIncrease = state.canIncreaseCourts,
            onChange = onCourtsChange
        )
        Spacer(Modifier.height(10.dp))
        StepperRow(
            label = stringResource(R.string.points_per_match),
            hint = stringResource(R.string.points_hint),
            value = state.pointsPerMatch,
            valueTag = POINTS_TAG,
            canDecrease = state.canDecreasePoints,
            canIncrease = state.canIncreasePoints,
            onChange = onPointsChange
        )
        Spacer(Modifier.height(10.dp))
        StepperRow(
            label = stringResource(R.string.rounds),
            hint = stringResource(R.string.rounds_hint),
            value = state.rounds,
            valueTag = ROUNDS_TAG,
            canDecrease = state.canDecreaseRounds,
            canIncrease = state.canIncreaseRounds,
            onChange = onRoundsChange
        )
    }
}
