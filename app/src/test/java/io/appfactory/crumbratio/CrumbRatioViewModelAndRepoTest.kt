package io.appfactory.crumbratio

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.appfactory.crumbratio.data.local.CrumbRatioDatabase
import io.appfactory.crumbratio.data.repository.CrumbRatioRepository
import io.appfactory.crumbratio.domain.catalog.BundledFormulasCatalog
import io.appfactory.crumbratio.domain.engine.BakersPercentageEngine
import io.appfactory.crumbratio.domain.engine.DdtCalculatorEngine
import io.appfactory.crumbratio.domain.model.ActiveBakeSession
import io.appfactory.crumbratio.domain.model.BakeJournalEntry
import io.appfactory.crumbratio.domain.model.BakeStage
import io.appfactory.crumbratio.domain.model.BakeStageStatus
import io.appfactory.crumbratio.domain.model.DdtInput
import io.appfactory.crumbratio.domain.model.ScalingMode
import io.appfactory.crumbratio.platform.AppTier
import io.appfactory.crumbratio.ui.AppRoot
import io.appfactory.crumbratio.ui.BakeSubTab
import io.appfactory.crumbratio.ui.CrumbAction
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.CrumbRatioViewModel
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
class CrumbRatioViewModelAndRepoTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun enginesGuardNonFiniteNaNAndInfinityInputsCleanly() {
        val baseFormula =
            BundledFormulasCatalog
                .all()
                .first()
                .copy(waterPercent = Double.NaN, saltPercent = Double.POSITIVE_INFINITY)
        val breakdown = BakersPercentageEngine.calculate(baseFormula)
        assertTrue(breakdown.trueHydrationPercent.isFinite())
        assertTrue(breakdown.totalDoughWeightG.isFinite())

        val ddt =
            DdtCalculatorEngine.calculate(
                DdtInput(desiredDoughTempC = Double.NaN, ambientTempC = Double.POSITIVE_INFINITY),
            )
        assertTrue(ddt.requiredWaterTempC.isFinite())
    }

    @Test
    fun repositoryImportValidatesFieldsProtectsBundledIdsAndGuardsCompletedStages() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CrumbRatioDatabase::class.java).allowMainThreadQueries().build()
        try {
            val repo = CrumbRatioRepository(db)
            repo.ensureBundledFormulasSeeded()

            val bundled = BundledFormulasCatalog.all().first()
            val invalidBlank = bundled.copy(id = "bad-1", name = "   ")
            val collidingBundled = bundled.copy(name = "Imported Override", defaultLoafCount = -3)

            val count = repo.importFormulas(listOf(invalidBlank, collidingBundled))
            assertEquals(1, count)

            val all = repo.formulas.first()
            val originalBundled = all.first { it.id == bundled.id }
            assertTrue(originalBundled.isBundled)
            assertEquals(bundled.name, originalBundled.name)

            val importedCopy = all.first { it.name == "Imported Override" }
            assertFalse(importedCopy.isBundled)
            assertEquals(1, importedCopy.defaultLoafCount)

            val session = repo.startBakeSession(bundled, 900.0, 22.0, nowMs = 1000L)
            repeat(session.stages.size + 2) {
                repo.markCurrentStageDone(nowMs = 2000L)
            }
            val finished = repo.activeBake.first()
            assertEquals(session.stages.size, finished?.currentStageIndex)
        } finally {
            db.close()
        }
    }

    @Test
    fun viewModelRestoresTabAndScalingFromSavedStateHandle() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val container = AppContainer(context)
        val handle = SavedStateHandle()
        val vm1 = CrumbRatioViewModel(container = container, savedStateHandle = handle)
        vm1.dispatch(CrumbAction.SelectTab(CrumbTab.BAKE))
        vm1.dispatch(CrumbAction.SelectBakeSubTab(BakeSubTab.TIMER))
        vm1.dispatch(CrumbAction.SetScalingMode(ScalingMode.LOAF_COUNT))
        vm1.dispatch(CrumbAction.AdjustLoafCount(2))

        val vm2 = CrumbRatioViewModel(container = container, savedStateHandle = handle)
        val restored = vm2.uiState.value
        assertEquals(CrumbTab.BAKE, restored.activeTab)
        assertEquals(BakeSubTab.TIMER, restored.activeBakeSubTab)
        assertEquals(ScalingMode.LOAF_COUNT, restored.scalingMode)
        assertEquals(3, restored.loafCount)
    }

    @Test
    fun formulasEmptyFilterShowsClearButtonAndBakeStageUsesLocalizedSemantics() {
        val dispatched = mutableListOf<CrumbAction>()
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot(
                    state =
                    CrumbRatioUiState(
                        activeTab = CrumbTab.FORMULAS,
                        formulaSearchQuery = "nonexistent-loaf-xyz",
                    ),
                    onAction = { dispatched += it },
                )
            }
        }

        composeRule.onNodeWithTag("clear_formula_filters_btn").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(dispatched.contains(CrumbAction.SetSearchQuery("")))
        assertTrue(dispatched.contains(CrumbAction.SetCategoryFilter(null)))
    }

    @Test
    fun bakeStageRailAndJournalPhotoAndRatingExposeCleanAccessibility() {
        val sampleSession =
            ActiveBakeSession(
                id = "bake-test",
                formulaId = "country-sourdough-boule",
                formulaName = "Country Sourdough Boule",
                startedAtMs = 1000L,
                targetTotalWeightG = 900.0,
                ambientTempC = 22.0,
                stages =
                listOf(
                    BakeStage("s1", "Autolyse", "Rest 40m", 40, BakeStageStatus.DONE, false),
                    BakeStage("s2", "Fold #1", "Stretch & fold", 30, BakeStageStatus.ACTIVE, true),
                ),
                currentStageIndex = 1,
                nextStageTriggerMs = System.currentTimeMillis() + 600_000L,
                isPaused = false,
                remainingSecondsWhenPaused = 0,
            )

        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot(
                    state =
                    CrumbRatioUiState(
                        activeTab = CrumbTab.BAKE,
                        activeBakeSubTab = BakeSubTab.TIMER,
                        activeBake = sampleSession,
                    ),
                )
            }
        }

        composeRule.onNodeWithContentDescription("Done").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("In Progress").assertIsDisplayed()
    }

    @Test
    fun journalEntryCardFormatsPhotoUriCleanlyAndExposesRatingSemantics() {
        val entry =
            BakeJournalEntry(
                id = "j1",
                formulaId = "country-sourdough-boule",
                formulaName = "Country Sourdough Boule",
                bakedAtMs = 1000L,
                totalWeightG = 900.0,
                trueHydrationPercent = 75.0,
                ambientTempC = 22.0,
                humidityPercent = 55,
                crumbRating = 4,
                crustNotes = "Blistered",
                crumbNotes = "Open",
                photoUri = "content://media/picker/0/com.android.providers.media.photopicker/media/101",
                formulaSnapshotJson = "{}",
            )

        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot(
                    state =
                    CrumbRatioUiState(
                        activeTab = CrumbTab.JOURNAL,
                        activeJournalSubTab = JournalSubTab.LOG,
                        tier = AppTier.PRO,
                        journalEntries = listOf(entry),
                    ),
                )
            }
        }

        composeRule
            .onNodeWithTag("bake_journal_list")
            .performScrollToNode(hasContentDescription("Crumb rating 4 out of 5"))
        composeRule.onNodeWithContentDescription("Crumb rating 4 out of 5").assertIsDisplayed()
        composeRule
            .onNodeWithTag("bake_journal_list")
            .performScrollToNode(hasTestTag("crumb_photo_thumbnail"))
        composeRule.onNodeWithTag("crumb_photo_thumbnail").assertIsDisplayed()
        composeRule.onNodeWithText("content://", substring = true).assertDoesNotExist()
    }
}
