package io.appfactory.crumbratio

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.appfactory.crumbratio.data.local.CrumbRatioDatabase
import io.appfactory.crumbratio.data.repository.BakeJournalRepository
import io.appfactory.crumbratio.data.repository.CrumbRatioRepository
import io.appfactory.crumbratio.domain.engine.CrumbHeuristicAdvisorEngine
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticRequest
import io.appfactory.crumbratio.domain.model.StarterRatioPreset
import io.appfactory.crumbratio.ui.AppRoot
import io.appfactory.crumbratio.ui.CrumbAction
import io.appfactory.crumbratio.ui.CrumbActionReducer
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.CrumbTab
import io.appfactory.crumbratio.ui.JournalSubTab
import io.appfactory.crumbratio.ui.theme.CrumbRatioTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class CrumbRatioFullInteractionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun scaleWorkbenchButtonsAdjustWeightsAndModes() {
        var uiState by mutableStateOf(CrumbActionReducer.recalculate(CrumbRatioUiState()))
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot(state = uiState, onAction = { uiState = reduceForInteractionTest(uiState, it) })
            }
        }

        composeRule.onNodeWithTag("dismiss_onboarding_btn").performClick()
        assertTrue(uiState.preferences.onboardingDismissed)

        val initialWeight = uiState.breakdown.totalDoughWeightG
        composeRule.onNodeWithTag("scale_formula_screen").performScrollToNode(hasTestTag("weight_increment_btn"))
        composeRule.onNodeWithTag("weight_increment_btn").performClick()
        assertEquals(initialWeight + 50.0, uiState.breakdown.totalDoughWeightG, 0.5)

        composeRule.onNodeWithTag("scale_mode_loaves").performClick()
        composeRule.onNodeWithTag("loaf_count_inc").performClick()
        assertEquals(2, uiState.loafCount)

        composeRule.onNodeWithTag("scale_formula_screen").performScrollToNode(hasTestTag("hydration_increment_btn"))
        val initialHyd = uiState.activeFormula.waterPercent
        composeRule.onNodeWithTag("hydration_increment_btn").performClick()
        assertEquals(initialHyd + 1.0, uiState.activeFormula.waterPercent, 0.1)
    }

    @Test
    fun formulasSearchAndSelectionSwitchActiveFormula() {
        var uiState by mutableStateOf(CrumbActionReducer.recalculate(CrumbRatioUiState()))
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot(state = uiState, onAction = { uiState = reduceForInteractionTest(uiState, it) })
            }
        }

        composeRule.onNodeWithTag("nav_formulas").performClick()
        composeRule.onNodeWithTag("formulas_library_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_search_input").performTextInput("Ciabatta")
        composeRule.onNodeWithTag("formula_card_ciabatta-biga-82").performClick()
        assertEquals("ciabatta-biga-82", uiState.activeFormula.id)
        composeRule.onNodeWithText("Artisan Ciabatta (82% Biga)").assertIsDisplayed()
    }

    @Test
    fun settingsProPreviewUnlocksJournalAndAiCrumbDiagnosis() {
        var uiState by mutableStateOf(
            CrumbActionReducer.recalculate(
                CrumbRatioUiState(aiBackendLabel = "Offline Artisan Heuristic Engine"),
            ),
        )
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot(state = uiState, onAction = { uiState = reduceForInteractionTest(uiState, it) })
            }
        }

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("temp_unit_switch"))
        composeRule.onNodeWithTag("temp_unit_switch").performClick()
        assertFalse(uiState.preferences.useCelsius)

        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("developer_preview_header"))
        composeRule.onNodeWithTag("developer_preview_header").performClick()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("pro_preview_toggle_switch"))
        composeRule.onNodeWithTag("pro_preview_toggle_switch").performClick()
        assertTrue(uiState.isPro)

        composeRule.onNodeWithTag("nav_journal").performClick()
        composeRule.onNodeWithTag("compare_chip_a").performClick()
        composeRule.onNodeWithTag("compare_chip_b").performClick()
        assertEquals("tartine-high-hydration-batard", uiState.compareFormulaIdA)
        assertTrue(uiState.compareFormulaIdB.isNotBlank())
        assertTrue(uiState.compareFormulaIdB != "tartine-high-hydration-batard")

        composeRule.onNodeWithTag("journal_subtab_ai").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithTag("journal_subtab_ai").performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(JournalSubTab.AI_LAB, uiState.activeJournalSubTab)
        composeRule.onNodeWithTag("ai_lab_list").performScrollToNode(hasTestTag("symptom_chip_dense_flat"))
        composeRule.onNodeWithTag("symptom_chip_dense_flat").performClick()
        composeRule.onNodeWithTag("ai_lab_list").performScrollToNode(hasTestTag("ai_bulk_inc"))
        composeRule.onNodeWithTag("ai_bulk_inc").performClick()
        composeRule.onNodeWithTag("ai_lab_list").performScrollToNode(hasTestTag("run_ai_diagnosis_btn"))
        composeRule.onNodeWithTag("run_ai_diagnosis_btn").performClick()
        composeRule.onNodeWithTag("ai_lab_list").performScrollToNode(hasTestTag("ai_diagnosis_report_card"))
        composeRule.onNodeWithTag("ai_diagnosis_report_card").assertIsDisplayed()
        assertTrue(uiState.diagnosticReport?.immediateFixes?.isNotEmpty() == true)
    }

    @Test
    fun repositoryAndJournalPersistenceHandleFullLifecycleInRoomDb() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CrumbRatioDatabase::class.java).allowMainThreadQueries().build()
        try {
            val repo = CrumbRatioRepository(db)
            val journalRepo = BakeJournalRepository(db)
            repo.ensureBundledFormulasSeeded()

            val base = repo.formulas.first().first()
            val custom = CrumbActionReducer.buildCustomFormula(
                CrumbRatioUiState(activeFormula = base),
                CrumbAction.SaveCustomFormula("Audit Custom Loaf", base.category, "QA test"),
            )
            repo.saveFormula(custom)
            assertTrue(repo.formulas.first().any { it.id == custom.id })

            repo.deleteCustomFormula(custom.id)
            assertFalse(repo.formulas.first().any { it.id == custom.id })

            val entry = CrumbActionReducer.buildJournalEntry(
                CrumbRatioUiState(activeFormula = base),
                CrumbAction.AddJournalEntry(22.0, 60, 5, "Thin crisp", "Open honeycomb", ""),
            )
            journalRepo.addJournalEntry(entry)
            assertEquals(1, journalRepo.journalEntries.first().size)
            journalRepo.deleteJournalEntry(entry.id)
            assertTrue(journalRepo.journalEntries.first().isEmpty())
        } finally {
            db.close()
        }
    }

    private fun reduceForInteractionTest(state: CrumbRatioUiState, action: CrumbAction): CrumbRatioUiState =
        when (action) {
            is CrumbAction.SelectTab,
            is CrumbAction.SelectBakeSubTab,
            is CrumbAction.SelectJournalSubTab,
            is CrumbAction.DismissOnboarding,
            is CrumbAction.SetUseCelsius,
            is CrumbAction.SetPreviewTier,
            -> reduceNavAndPrefs(state, action)
            is CrumbAction.SelectFormula,
            is CrumbAction.SaveCustomFormula,
            is CrumbAction.AddJournalEntry,
            is CrumbAction.RunCrumbDiagnosis,
            -> reduceDomainAndAi(state, action)
            is CrumbAction.SetSearchQuery,
            is CrumbAction.SetCategoryFilter,
            is CrumbAction.SetCompareFormulas,
            is CrumbAction.UpdateDdt,
            is CrumbAction.ApplyMixerPreset,
            is CrumbAction.UpdateReverseSchedule,
            is CrumbAction.SelectSymptom,
            is CrumbAction.AdjustDiagnosticBulkHours,
            is CrumbAction.SetDiagnosticNotes,
            -> CrumbActionReducer.reduceBakeMath(state, action)
            else -> CrumbActionReducer.reduceScaling(state, action)
        }

    private fun reduceNavAndPrefs(state: CrumbRatioUiState, action: CrumbAction): CrumbRatioUiState = when (action) {
        is CrumbAction.SelectTab -> state.copy(activeTab = action.tab)
        is CrumbAction.SelectBakeSubTab -> state.copy(activeBakeSubTab = action.subTab)
        is CrumbAction.SelectJournalSubTab -> state.copy(activeJournalSubTab = action.subTab)
        is CrumbAction.DismissOnboarding ->
            state.copy(preferences = state.preferences.copy(onboardingDismissed = true))
        is CrumbAction.SetUseCelsius ->
            state.copy(preferences = state.preferences.copy(useCelsius = action.useCelsius))
        is CrumbAction.SetPreviewTier -> state.copy(tier = action.tier)
        else -> state
    }

    private fun reduceDomainAndAi(state: CrumbRatioUiState, action: CrumbAction): CrumbRatioUiState = when (action) {
        is CrumbAction.SelectFormula -> {
            val found = state.formulas.find { it.id == action.formulaId } ?: state.activeFormula
            CrumbActionReducer.recalculate(
                state.copy(
                    activeFormula = found,
                    targetTotalWeightG = found.defaultTotalWeightG,
                    activeTab = if (action.switchToScale) CrumbTab.SCALE else state.activeTab,
                ),
            )
        }
        is CrumbAction.SaveCustomFormula -> {
            val saved = CrumbActionReducer.buildCustomFormula(state, action)
            state.copy(formulas = state.formulas + saved)
        }
        is CrumbAction.AddJournalEntry -> {
            val entry = CrumbActionReducer.buildJournalEntry(state, action)
            state.copy(journalEntries = listOf(entry) + state.journalEntries)
        }
        is CrumbAction.RunCrumbDiagnosis -> {
            val report = CrumbHeuristicAdvisorEngine.diagnose(
                CrumbDiagnosticRequest(
                    formulaName = state.activeFormula.name,
                    trueHydrationPercent = state.breakdown.trueHydrationPercent,
                    wholeGrainPercent = state.breakdown.wholeGrainPercent,
                    ambientTempC = state.ddtInput.ambientTempC,
                    bulkHours = state.diagnosticBulkHours,
                    starterRatio = StarterRatioPreset.ONE_TWO_TWO,
                    symptom = state.selectedSymptom,
                    notes = state.diagnosticNotes,
                ),
            )
            state.copy(diagnosticReport = report)
        }
        else -> state
    }
}
