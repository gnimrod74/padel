package se.consid.paddla.ui.round

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import se.consid.paddla.MainActivity
import se.consid.paddla.R

class RoundScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun text(@StringRes id: Int, vararg args: Any): String = rule.activity.getString(id, *args)

    private fun start(playerCount: Int) {
        (1..playerCount).forEach {
            rule.onNode(hasSetTextAction()).performScrollTo().performTextInput("Player $it")
            rule.onNodeWithText(text(R.string.add)).performScrollTo().performClick()
        }
        rule.onNodeWithText(text(R.string.start_tournament)).performClick()
    }

    private fun nextButton() = rule.onNodeWithText(text(R.string.next_round))

    @Test
    fun `round screen - should show every court - when nine players start`() {
        start(9)

        rule.onNodeWithText(text(R.string.round_title, 1, 8)).assertExists()
        rule.onNodeWithTag(courtTag(1)).assertExists()
        rule.onNodeWithTag(courtTag(2)).assertExists()
        rule.onNodeWithText(text(R.string.sitting_out, ""), substring = true).assertExists()
    }

    @Test
    fun `next round - should be disabled - when the last round is reached`() {
        start(5)

        repeat(3) { nextButton().performClick() }

        rule.onNodeWithText(text(R.string.round_title, 4, 4)).assertExists()
        nextButton().assertIsNotEnabled()
        rule.onNodeWithText(text(R.string.last_round)).assertExists()
    }

    @Test
    fun `round - should survive a configuration change - when the activity is recreated`() {
        start(5)
        nextButton().performClick()

        rule.activityRule.scenario.recreate()

        rule.onNodeWithText(text(R.string.round_title, 2, 4)).assertExists()
    }
}
