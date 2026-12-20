package com.example

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.model.GameScreen
import com.example.ui.theme.DoomShowdownTheme
import com.example.viewmodel.BattleViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xhdpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun playStoreMetadataAndSecurityFlagsPass() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
        assertTrue("Play Store app title must be <= 30 chars (was ${appName.length})", appName.length <= 30)
        assertFalse("Title must not be ALL CAPS", appName == appName.uppercase())
        assertFalse("Title must not contain promotional buzzwords", appName.lowercase().contains("free"))

        val appInfo = context.applicationInfo
        assertTrue("allowBackup should be disabled", (appInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP) == 0)
        assertTrue(
            "usesCleartextTraffic should be disabled",
            (appInfo.flags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC) == 0
        )
    }

    @Test
    fun fullUserJourneyOpensCouncilShopAndStartsBattleWithoutCrash() {
        val viewModel = BattleViewModel(
            enableAudio = false,
            enableAi = false,
            delayScale = 0f,
            random = Random(42)
        )
        composeTestRule.setContent {
            DoomShowdownTheme {
                DoomShowdownApp(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        // 1. Character select controls are visible
        composeTestRule.onNodeWithTag("open_shop_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_council_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("start_battle_button").assertIsDisplayed()

        // 2. Open War Council, apply Twin Siege preset, verify state updates
        composeTestRule.onNodeWithTag("open_council_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("war_council_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("council_preset_twin_siege").performClick()
        composeTestRule.waitForIdle()
        assertEquals(2, viewModel.uiState.value.councilSummary.dreadAllies.size)
        composeTestRule.onNodeWithTag("council_done_button").performClick()
        composeTestRule.waitForIdle()

        // 3. Open Armory Shop, close it cleanly
        composeTestRule.onNodeWithTag("open_shop_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("armory_shop_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("shop_close_button").performClick()
        composeTestRule.waitForIdle()

        // 4. Enter battle and verify action controls & hero banger bubble render
        composeTestRule.onNodeWithTag("start_battle_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GameScreen.BATTLE, viewModel.uiState.value.screen)
        composeTestRule.onNodeWithTag("hero_banger_bubble").assertIsDisplayed()
        composeTestRule.onNodeWithTag("attack_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("defend_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("special_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("taunt_button").assertIsDisplayed()
    }
}
