package uk.edbetter.kemdaily

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeLaunchesAndDailyBoardIsPlayable() {
        composeRule.onNodeWithContentDescription("Kemistri Everyday logo").assertIsDisplayed()
        // Home's only board entry is the Daily Molecule Board; a saved daily game may have used moves.
        composeRule.onNodeWithText("Daily Molecule Board").assertIsDisplayed().performClick()

        composeRule.onNodeWithText("Moves").assertIsDisplayed()
        composeRule.onNodeWithText("Discover").assertIsEnabled()
        composeRule.onNodeWithText("Hint", substring = true).assertIsEnabled()
        composeRule.onNodeWithText("Shuffle", substring = true).assertIsEnabled()
        composeRule.onNodeWithContentDescription("Back").assertIsDisplayed()
    }

    @Test
    fun elementOfDayOpens() {
        openFromHome("Element a Day")
        composeRule.onNodeWithText("TODAY'S ELEMENT").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").assertIsDisplayed()
    }

    @Test
    fun scienceUncoveredOpens() {
        openFromHome("Science Uncovered")
        composeRule.onNodeWithText("RUN SCORE", substring = true).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").assertIsDisplayed()
    }

    @Test
    fun streakCalendarOpens() {
        openFromHome("Streak")
        composeRule.onNodeWithText("Best streak").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Previous month").assertIsDisplayed()
    }

    /** The cards lower down on Home only exist once the list has scrolled to them. */
    private fun openFromHome(card: String) {
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(card))
        composeRule.onNodeWithText(card).assertIsDisplayed().performClick()
    }

    private companion object {
        /** A fresh install opens on the intro comic, which would cover Home. */
        @JvmStatic
        @BeforeClass
        fun skipIntro() {
            InstrumentationRegistry.getInstrumentation().targetContext
                .getSharedPreferences("kemistri_everyday", Context.MODE_PRIVATE)
                .edit().putBoolean("intro_seen_v1", true).commit()
        }
    }
}
