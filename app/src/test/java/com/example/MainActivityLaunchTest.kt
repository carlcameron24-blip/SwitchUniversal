package com.example

import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivityLaunchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `MainActivity launches cleanly and navigates all primary tabs without crashing`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("main_scaffold").assertIsDisplayed()
        composeRule.onNodeWithTag("noc_dashboard_screen").assertIsDisplayed()

        val tabTags = listOf(
            "tab_providers",
            "tab_crm",
            "tab_partners",
            "tab_logs",
            "tab_catalog",
            "tab_activation",
            "tab_switch_gpt",
            "tab_entertainment",
            "tab_group_hub",
            "tab_aether_net_super",
            "tab_illuminated",
            "tab_noc"
        )

        for (tag in tabTags) {
            composeRule.onNodeWithTag("bottom_navigation_bar")
                .performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).performClick()
            composeRule.waitForIdle()
        }

        composeRule.onNodeWithTag("noc_dashboard_screen").assertIsDisplayed()
    }

    @Test
    fun `CustomerPortalActivity launches cleanly without crashing`() {
        val controller = Robolectric.buildActivity(CustomerPortalActivity::class.java).setup()
        assertNotNull(controller.get())
        controller.pause().stop().destroy()
    }

    @Test
    fun `configureAppCheck runs safely with launch intent`() {
        val intent = Intent().putExtra("FIREBASE_APPCHECK_DEBUG_TOKEN", "00000000-0000-0000-0000-000000000000")
        val controller = Robolectric.buildActivity(MainActivity::class.java, intent).setup()
        assertNotNull(controller.get())
        controller.pause().stop().destroy()
    }
}
