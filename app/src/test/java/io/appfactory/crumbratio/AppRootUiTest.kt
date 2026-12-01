package io.appfactory.crumbratio

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import io.appfactory.crumbratio.platform.AppTier
import io.appfactory.crumbratio.ui.AppRoot
import io.appfactory.crumbratio.ui.BakeSubTab
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.CrumbTab
import io.appfactory.crumbratio.ui.JournalSubTab
import io.appfactory.crumbratio.ui.theme.CrumbRatioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class AppRootUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appRootDisplaysBrandWheelAndBottomNavInLightAndDarkThemes() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot()
            }
        }

        assertCoreChromeDisplayed()
    }

    @Test
    fun appRootDisplaysBrandWheelAndBottomNavInDarkTheme() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = true) {
                AppRoot()
            }
        }

        assertCoreChromeDisplayed()
    }

    @Test
    fun freeTierShowsProPreviewGateOnReversePlanAndJournal() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot(
                    state =
                        CrumbRatioUiState(
                            activeTab = CrumbTab.BAKE,
                            activeBakeSubTab = BakeSubTab.REVERSE,
                            tier = AppTier.FREE,
                        ),
                )
            }
        }

        composeRule.onNodeWithTag("pro_preview_gate_card").assertIsDisplayed()
        composeRule.onNodeWithTag("unlock_pro_preview_button").assertIsDisplayed()
    }

    @Test
    fun freeTierShowsProPreviewGateOnJournalTab() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = true) {
                AppRoot(
                    state =
                        CrumbRatioUiState(
                            activeTab = CrumbTab.JOURNAL,
                            activeJournalSubTab = JournalSubTab.AI_LAB,
                            tier = AppTier.FREE,
                        ),
                )
            }
        }

        composeRule.onNodeWithTag("pro_preview_gate_card").assertIsDisplayed()
    }

    @Test
    fun proTierUnlocksReverseScheduleControls() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot(
                    state =
                        CrumbRatioUiState(
                            activeTab = CrumbTab.BAKE,
                            activeBakeSubTab = BakeSubTab.REVERSE,
                            tier = AppTier.PRO,
                        ),
                )
            }
        }

        composeRule.onNodeWithTag("pro_preview_gate_card").assertDoesNotExist()
        composeRule.onNodeWithText("Reverse-Time Bake Planner").assertIsDisplayed()
        composeRule.onNodeWithTag("reverse_oven_out_value").assertIsDisplayed()
        composeRule.onNodeWithTag("reverse_oven_hour_inc").assertIsDisplayed()
        composeRule.onNodeWithTag("reverse_schedule_list").performScrollToNode(hasTestTag("log_starter_feed_btn"))
        composeRule.onNodeWithTag("log_starter_feed_btn").assertIsDisplayed()
    }

    @Test
    fun proTierUnlocksAiCrumbLabControls() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot(
                    state =
                        CrumbRatioUiState(
                            activeTab = CrumbTab.JOURNAL,
                            activeJournalSubTab = JournalSubTab.AI_LAB,
                            tier = AppTier.PRO,
                            aiBackendLabel = "Offline Artisan Heuristic Engine",
                        ),
                )
            }
        }

        composeRule.onNodeWithTag("pro_preview_gate_card").assertDoesNotExist()
        composeRule.onNodeWithText("AI Sourdough & Crumb Troubleshooter").assertIsDisplayed()
        composeRule.onNodeWithTag("run_ai_diagnosis_btn").assertIsDisplayed()
    }

    private fun assertCoreChromeDisplayed() {
        composeRule.onNodeWithText("CrumbRatio").assertIsDisplayed()
        composeRule.onNodeWithTag("hydration_composition_wheel").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_scale").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_formulas").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_bake").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_journal").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_settings").assertIsDisplayed()
    }
}
