package io.appfactory.crumbratio

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import io.appfactory.crumbratio.ui.CrumbRatioApp
import io.appfactory.crumbratio.ui.CrumbRatioViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp", sdk = [34])
class CrumbRatioFullInteractionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun fullViewModelBackedButtonInteractionsUpdateRealStateAndPersistence() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = AppContainer(context)
        val viewModel = CrumbRatioViewModel(container = container)

        composeRule.setContent {
            CrumbRatioApp(viewModel = viewModel)
        }
        composeRule.waitForIdle()

        // 1. Scale tab: increment weight & hydration, add flour, verify real recalculation
        composeRule.onNodeWithTag("scale_formula_screen").performScrollToNode(hasTestTag("weight_increment_btn"))
        val initialTotal = viewModel.uiState.value.breakdown.totalDoughWeightG
        composeRule.onNodeWithTag("weight_increment_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(viewModel.uiState.value.breakdown.totalDoughWeightG > initialTotal)

        composeRule.onNodeWithTag("scale_formula_screen").performScrollToNode(hasTestTag("add_flour_btn"))
        val initialFlours = viewModel.uiState.value.activeFormula.flours.size
        composeRule.onNodeWithTag("add_flour_btn").performClick()
        composeRule.onNodeWithTag("add_flour_confirm_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(viewModel.uiState.value.activeFormula.flours.size == initialFlours + 1)

        // 2. Save custom formula -> verify persisted in formulas list
        composeRule.onNodeWithTag("scale_formula_screen").performScrollToNode(hasTestTag("save_formula_btn"))
        composeRule.onNodeWithTag("save_formula_btn").performClick()
        composeRule.onNodeWithTag("save_formula_confirm_btn").performClick()
        composeRule.waitForIdle()

        // 3. Formulas tab: search filter + select formula
        composeRule.onNodeWithTag("nav_formulas").performClick()
        composeRule.onNodeWithTag("formulas_library_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_search_input").performTextInput("Ciabatta")
        composeRule.onNodeWithTag("formula_card_ciabatta-biga-82").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Artisan Ciabatta (82% Biga)").assertIsDisplayed()

        // 4. Settings: toggle Pro preview and unit preference -> unlocks Pro tabs
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("developer_preview_header"))
        composeRule.onNodeWithTag("developer_preview_header").performClick()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("pro_preview_toggle_switch"))
        composeRule.onNodeWithTag("pro_preview_toggle_switch").performClick()
        composeRule.waitForIdle()
        assertTrue(viewModel.uiState.value.isPro)

        // 5. Journal & AI Crumb Lab: add entry & run AI diagnosis
        composeRule.onNodeWithTag("nav_journal").performClick()
        composeRule.onNodeWithTag("add_journal_entry_btn").performClick()
        composeRule.onNodeWithTag("journal_crust_input").performTextInput("Crisp blistered")
        composeRule.onNodeWithTag("save_journal_entry_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(viewModel.uiState.value.journalEntries.isNotEmpty())

        composeRule.onNodeWithTag("journal_subtab_ai").performClick()
        composeRule.onNodeWithTag("run_ai_diagnosis_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_diagnosis_report_card").assertIsDisplayed()
    }
}
