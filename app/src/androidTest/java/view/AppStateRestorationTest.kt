package view

import DroidMaster.apps.R

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import apps.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppStateRestorationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    // Verifica a preservação do menu e do estado da pesquisa.
    @Test
    fun drawerAndSearchSurviveActivityRecreation() {

        composeRule
            .onNodeWithContentDescription(composeRule.activity.getString(R.string.menu_open))
            .performClick()

        composeRule
            .onNodeWithContentDescription(composeRule.activity.getString(R.string.search_conversations))
            .performClick()

        // Simula a destruição e recriação da Activity.
        composeRule.activityRule.scenario.recreate()

        composeRule.waitForIdle()

        // Confirma que o menu e a pesquisa continuam abertos.
        composeRule
            .onNodeWithContentDescription(composeRule.activity.getString(R.string.search_close))
            .assertIsDisplayed()
    }
}
