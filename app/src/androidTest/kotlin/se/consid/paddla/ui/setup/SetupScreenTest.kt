package se.consid.paddla.ui.setup

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import se.consid.paddla.MainActivity
import se.consid.paddla.R

private const val PLANNING_TIMEOUT_MILLIS = 10_000L

class SetupScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun text(@StringRes id: Int, vararg args: Any): String = rule.activity.getString(id, *args)

    private fun addPlayer(name: String) {
        rule.onNode(hasSetTextAction()).performScrollTo().performTextInput(name)
        rule.onNodeWithText(text(R.string.add)).performScrollTo().performClick()
    }

    private fun addPlayers(count: Int) = (1..count).forEach { addPlayer("Player $it") }

    private fun startButton() = rule.onNodeWithText(text(R.string.start_tournament))

    @Test
    fun `start button - should be enabled only from five players - when players are added one by one`() {
        addPlayers(4)
        startButton().assertIsNotEnabled()

        addPlayer("Player 5")

        startButton().assertIsEnabled()
    }

    @Test
    fun `too few players message - should show how many are missing - when three players are added`() {
        addPlayers(3)

        rule.onNodeWithText(text(R.string.error_too_few_players, 5, 2)).assertExists()
    }

    @Test
    fun `duplicate name - should show an error and not add the player - when the name exists in another case`() {
        addPlayer("Anna")

        addPlayer("anna")

        rule.onNodeWithText(text(R.string.error_duplicate_name, "anna")).assertExists()
        rule.onNodeWithText(text(R.string.players_title, 1), ignoreCase = true).assertExists()
    }

    @Test
    fun `remove button - should remove the player - when clicked`() {
        addPlayer("Anna")

        rule.onNodeWithContentDescription(text(R.string.remove_player, "Anna")).performClick()

        rule.onNodeWithText(text(R.string.players_title, 0), ignoreCase = true).assertExists()
    }

    @Test
    fun `settings steppers - should show defaults and change values - when eight players are added`() {
        addPlayers(8)

        rule.onNodeWithTag(COURTS_TAG).assertTextEquals("2")
        rule.onNodeWithTag(POINTS_TAG).assertTextEquals("24")
        rule.onNodeWithTag(ROUNDS_TAG).assertTextEquals("7")

        val decreaseCourts = text(R.string.decrease, text(R.string.courts))
        val increasePoints = text(R.string.increase, text(R.string.points_per_match))
        val decreaseRounds = text(R.string.decrease, text(R.string.rounds))
        rule.onNodeWithContentDescription(decreaseCourts).performScrollTo().performClick()
        rule.onNodeWithContentDescription(increasePoints).performScrollTo().performClick()
        rule.onNodeWithContentDescription(decreaseRounds).performScrollTo().performClick()

        rule.onNodeWithTag(COURTS_TAG).assertTextEquals("1")
        rule.onNodeWithTag(POINTS_TAG).assertTextEquals("25")
        rule.onNodeWithTag(ROUNDS_TAG).assertTextEquals("6")
    }

    @Test
    fun `start - should show the first round - when five players are added`() {
        addPlayers(5)

        startButton().performClick()

        // Planning runs in the background, which Compose does not wait for.
        val roundTitle = text(R.string.round_title, 1, 4)
        rule.waitUntil(PLANNING_TIMEOUT_MILLIS) {
            rule.onAllNodesWithText(roundTitle).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText(roundTitle).assertExists()
    }

    @Test
    fun `setup state - should survive a configuration change - when the activity is recreated`() {
        addPlayers(6)

        rule.activityRule.scenario.recreate()

        rule.onNodeWithText(text(R.string.players_title, 6), ignoreCase = true).assertExists()
        startButton().assertIsEnabled()
    }
}
