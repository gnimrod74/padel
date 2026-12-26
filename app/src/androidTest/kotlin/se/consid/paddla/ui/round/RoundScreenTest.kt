package se.consid.paddla.ui.round

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test
import se.consid.paddla.MainActivity
import se.consid.paddla.R
import se.consid.paddla.domain.scoring.Side
import se.consid.paddla.ui.TournamentTab
import se.consid.paddla.ui.final.podiumTag
import se.consid.paddla.ui.leaderboard.standingTag
import se.consid.paddla.ui.tabTag

private const val PLANNING_TIMEOUT_MILLIS = 10_000L

class RoundScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun text(@StringRes id: Int, vararg args: Any): String = rule.activity.getString(id, *args)

    private fun start(playerCount: Int) {
        (1..playerCount).forEach {
            rule.onNode(hasSetTextAction()).performScrollTo().performTextInput("Player $it")
            rule.onNodeWithText(text(R.string.add)).performScrollTo().performClick()
        }
        pressStart()
    }

    private fun pressStart() {
        rule.onNodeWithText(text(R.string.start_tournament)).performClick()
        // Planning runs in the background, which Compose does not wait for.
        rule.waitUntil(PLANNING_TIMEOUT_MILLIS) {
            rule.onAllNodesWithTag(scoreTag(1, Side.HOME)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun nextButton() = rule.onNodeWithText(text(R.string.next_round))

    private fun enter(court: Int, side: Side, score: String) {
        rule.onNodeWithTag(scoreTag(court, side)).performScrollTo().performClick()
        rule.onNodeWithTag(SCORE_INPUT_TAG).performTextReplacement(score)
        rule.onNodeWithText(text(R.string.save)).performClick()
    }

    private fun assertScore(court: Int, side: Side, score: String) {
        rule.onNodeWithTag(scoreTag(court, side))
            .assert(hasContentDescription(": $score", substring = true))
    }

    private fun finishButton() = rule.onNodeWithText(text(R.string.finish_tournament))

    private fun finish() {
        start(5)
        repeat(3) {
            enter(1, Side.HOME, "15")
            nextButton().performClick()
        }
        enter(1, Side.HOME, "15")
        finishButton().performClick()
    }

    @Test
    fun `finish - should show the final standings with a podium - when the last round is scored`() {
        finish()

        rule.onNodeWithText(text(R.string.final_title)).assertExists()
        rule.onNodeWithTag(podiumTag(0)).assertExists()
        rule.onNodeWithTag(tabTag(TournamentTab.LEADERBOARD)).assertDoesNotExist()
    }

    @Test
    fun `final standings - should survive a configuration change - when the activity is recreated`() {
        finish()

        rule.activityRule.scenario.recreate()

        rule.onNodeWithText(text(R.string.final_title)).assertExists()
    }

    @Test
    fun `new tournament - should return to setup with the same players - when the tournament is finished`() {
        finish()

        rule.onNodeWithText(text(R.string.new_tournament)).performClick()

        rule.onNodeWithText(text(R.string.players_title, 5), ignoreCase = true).assertExists()
        pressStart()
        rule.onNodeWithText(text(R.string.round_title, 1, 4)).assertExists()
    }

    @Test
    fun `round screen - should show every court - when nine players start`() {
        start(9)

        rule.onNodeWithText(text(R.string.round_title, 1, 8)).assertExists()
        rule.onNodeWithTag(courtTag(1)).assertExists()
        rule.onNodeWithTag(courtTag(2)).assertExists()
        rule.onNodeWithText(text(R.string.sitting_out, ""), substring = true).assertExists()
    }

    @Test
    fun `next round - should be replaced by finish - when the last round is reached`() {
        start(5)

        repeat(3) {
            enter(1, Side.HOME, "15")
            nextButton().performClick()
        }

        rule.onNodeWithText(text(R.string.round_title, 4, 4)).assertExists()
        nextButton().assertDoesNotExist()
        finishButton().assertIsNotEnabled()
        enter(1, Side.HOME, "15")
        finishButton().assertIsEnabled()
    }

    @Test
    fun `round - should survive a configuration change - when the activity is recreated`() {
        start(5)
        enter(1, Side.HOME, "15")
        nextButton().performClick()

        rule.activityRule.scenario.recreate()

        rule.onNodeWithText(text(R.string.round_title, 2, 4)).assertExists()
    }

    @Test
    fun `score - should derive the other score - when one score is entered`() {
        start(5)

        enter(1, Side.AWAY, "9")

        assertScore(1, Side.HOME, "15")
        assertScore(1, Side.AWAY, "9")
    }

    @Test
    fun `next round - should be disabled - when a score is missing`() {
        start(8)
        enter(1, Side.HOME, "15")

        nextButton().assertIsNotEnabled()
        enter(2, Side.HOME, "12")
        nextButton().assertIsEnabled()
    }

    @Test
    fun `save - should be disabled - when the score exceeds the total`() {
        start(5)

        rule.onNodeWithTag(scoreTag(1, Side.HOME)).performClick()
        rule.onNodeWithTag(SCORE_INPUT_TAG).performTextInput("25")

        rule.onNodeWithText(text(R.string.save)).assertIsNotEnabled()
    }

    @Test
    fun `leaderboard - should rank the winners first - when a score has been entered`() {
        start(5)
        enter(1, Side.HOME, "20")

        rule.onNodeWithTag(tabTag(TournamentTab.LEADERBOARD)).performClick()

        rule.onNodeWithText(text(R.string.after_round, 1, 4)).assertExists()
        rule.onNodeWithTag(standingTag(0)).assert(hasText("20", substring = false))
        rule.onNodeWithTag(standingTag(4)).assert(hasText("0", substring = false))
    }

    @Test
    fun `score dialog - should stay open - when the device is rotated`() {
        start(5)
        rule.onNodeWithTag(scoreTag(1, Side.HOME)).performClick()
        rule.onNodeWithTag(SCORE_INPUT_TAG).performTextInput("15")

        rule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        }

        rule.onNodeWithTag(SCORE_INPUT_TAG).assert(hasText("15"))
    }

    private fun rotateToLandscape() {
        rule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        }
    }

    @Test
    fun `round screen - should show courts and button at once - when in landscape`() {
        start(9)

        rotateToLandscape()

        rule.onNodeWithTag(courtTag(1)).assertIsDisplayed()
        rule.onNodeWithTag(courtTag(2)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.sitting_out, ""), substring = true).assertIsDisplayed()
        nextButton().assertIsDisplayed()
    }

    @Test
    fun `leaderboard - should list every player - when in landscape`() {
        start(9)
        rotateToLandscape()

        rule.onNodeWithTag(tabTag(TournamentTab.LEADERBOARD)).performClick()

        (0 until 9).forEach { rule.onNodeWithTag(standingTag(it)).assertExists() }
    }

    @Test
    fun `score dialog - should save - when in landscape`() {
        start(5)
        rotateToLandscape()

        enter(1, Side.HOME, "15")

        assertScore(1, Side.AWAY, "9")
    }
}
