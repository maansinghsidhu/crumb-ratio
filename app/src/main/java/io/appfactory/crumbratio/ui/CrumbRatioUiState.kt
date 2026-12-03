package io.appfactory.crumbratio.ui

import android.app.Activity
import androidx.annotation.StringRes
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.data.preferences.ThemeMode
import io.appfactory.crumbratio.data.preferences.UserPreferences
import io.appfactory.crumbratio.domain.catalog.BundledFormulasCatalog
import io.appfactory.crumbratio.domain.engine.BakersPercentageEngine
import io.appfactory.crumbratio.domain.engine.DdtCalculatorEngine
import io.appfactory.crumbratio.domain.engine.FermentationScheduleEngine
import io.appfactory.crumbratio.domain.model.ActiveBakeSession
import io.appfactory.crumbratio.domain.model.BakeJournalEntry
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticReport
import io.appfactory.crumbratio.domain.model.CrumbSymptom
import io.appfactory.crumbratio.domain.model.DdtInput
import io.appfactory.crumbratio.domain.model.DdtResult
import io.appfactory.crumbratio.domain.model.FermentationEstimate
import io.appfactory.crumbratio.domain.model.FlourType
import io.appfactory.crumbratio.domain.model.FormulaCategory
import io.appfactory.crumbratio.domain.model.MixerFrictionPreset
import io.appfactory.crumbratio.domain.model.PanPreset
import io.appfactory.crumbratio.domain.model.PrefermentType
import io.appfactory.crumbratio.domain.model.ReverseScheduleInput
import io.appfactory.crumbratio.domain.model.ReverseSchedulePlan
import io.appfactory.crumbratio.domain.model.ScaledFormulaBreakdown
import io.appfactory.crumbratio.domain.model.ScalingMode
import io.appfactory.crumbratio.domain.model.StarterFeedLog
import io.appfactory.crumbratio.domain.model.StarterRatioPreset
import io.appfactory.crumbratio.platform.AccountState
import io.appfactory.crumbratio.platform.AppTier
import io.appfactory.crumbratio.platform.AuthCapabilities
import io.appfactory.crumbratio.platform.BillingCatalogState
import io.appfactory.crumbratio.platform.BillingPlan
import io.appfactory.crumbratio.platform.CloudSyncState
import io.appfactory.crumbratio.platform.EntitlementSource

enum class CrumbTab(val route: String, val label: String) {
    SCALE("scale", "Scale"),
    FORMULAS("formulas", "Formulas"),
    BAKE("bake", "Bake"),
    JOURNAL("journal", "Journal"),
    SETTINGS("settings", "Settings"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                SCALE -> R.string.nav_scale
                FORMULAS -> R.string.nav_formulas
                BAKE -> R.string.nav_bake
                JOURNAL -> R.string.nav_journal
                SETTINGS -> R.string.nav_settings
            }
}

enum class BakeSubTab(val label: String) {
    DDT("DDT Temp"),
    TIMER("Fold Timer"),
    REVERSE("Reverse Plan"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                DDT -> R.string.bake_subtab_ddt
                TIMER -> R.string.bake_subtab_timer
                REVERSE -> R.string.bake_subtab_reverse
            }
}

enum class JournalSubTab(val label: String) {
    LOG("Bake Journal"),
    AI_LAB("AI Crumb Lab"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                LOG -> R.string.journal_subtab_log
                AI_LAB -> R.string.journal_subtab_ai
            }
}

data class CrumbRatioUiState(
    val activeTab: CrumbTab = CrumbTab.SCALE,
    val activeBakeSubTab: BakeSubTab = BakeSubTab.DDT,
    val activeJournalSubTab: JournalSubTab = JournalSubTab.LOG,
    val tier: AppTier = AppTier.FREE,
    val entitlementSource: EntitlementSource = EntitlementSource.DEFAULT_FREE,
    val isBillingLive: Boolean = false,
    val billingCatalog: BillingCatalogState = BillingCatalogState(),
    val accountState: AccountState = AccountState.SignedOut,
    val authCapabilities: AuthCapabilities =
        AuthCapabilities(
            isSignInSupported = false,
            isEmailAuthSupported = false,
            isCloudSyncSupported = false,
            isLiveFirebaseConfigured = false,
        ),
    val cloudSyncState: CloudSyncState = CloudSyncState(),
    val isFirebaseConfigured: Boolean = false,
    val isAuthBusy: Boolean = false,
    val authErrorMessage: String? = null,
    val passwordResetSentTo: String? = null,
    val requiresRecentLoginForDelete: Boolean = false,
    val showAuthScreen: Boolean = false,
    val showSubscriptionScreen: Boolean = false,
    val aiBackendLabel: String = "",
    val preferences: UserPreferences = UserPreferences(),
    val formulas: List<BreadFormula> = BundledFormulasCatalog.all(),
    val activeFormula: BreadFormula = BundledFormulasCatalog.all().first(),
    val scalingMode: ScalingMode = ScalingMode.TOTAL_WEIGHT,
    val targetTotalWeightG: Double = 900.0,
    val loafCount: Int = 1,
    val weightPerLoafG: Double = 900.0,
    val selectedPanPreset: PanPreset = PanPreset.BANNETON_9_ROUND,
    val breakdown: ScaledFormulaBreakdown = BakersPercentageEngine.calculate(BundledFormulasCatalog.all().first()),
    val formulaSearchQuery: String = "",
    val selectedCategory: FormulaCategory? = null,
    val ddtInput: DdtInput = DdtInput(),
    val ddtResult: DdtResult = DdtCalculatorEngine.calculate(DdtInput()),
    val activeBake: ActiveBakeSession? = null,
    val reverseInput: ReverseScheduleInput = ReverseScheduleInput(formulaName = "Country Sourdough Boule"),
    val reversePlan: ReverseSchedulePlan =
        FermentationScheduleEngine.computeReverseSchedule(
            ReverseScheduleInput(formulaName = "Country Sourdough Boule"),
        ),
    val fermentationEstimate: FermentationEstimate = FermentationScheduleEngine.estimateFermentationRate(22.0),
    val starterFeedLogs: List<StarterFeedLog> = emptyList(),
    val journalEntries: List<BakeJournalEntry> = emptyList(),
    val compareFormulaIdA: String = "country-sourdough-boule",
    val compareFormulaIdB: String = "ciabatta-biga-82",
    val selectedSymptom: CrumbSymptom = CrumbSymptom.GUMMY_CRUMB,
    val diagnosticBulkHours: Double = 4.5,
    val diagnosticNotes: String = "",
    val diagnosticReport: CrumbDiagnosticReport? = null,
    val isDiagnosing: Boolean = false,
    val statusMessage: String? = null,
) {
    val isPro: Boolean get() = tier == AppTier.PRO
}

sealed interface CrumbAction {
    data class SelectTab(val tab: CrumbTab) : CrumbAction

    data class SelectBakeSubTab(val subTab: BakeSubTab) : CrumbAction

    data class SelectJournalSubTab(val subTab: JournalSubTab) : CrumbAction

    data class SelectFormula(val formulaId: String, val switchToScale: Boolean = true) : CrumbAction

    data class SetScalingMode(val mode: ScalingMode) : CrumbAction

    data class AdjustTotalWeight(val deltaG: Double) : CrumbAction

    data class SetTotalWeight(val weightG: Double) : CrumbAction

    data class AdjustLoafCount(val delta: Int) : CrumbAction

    data class AdjustWeightPerLoaf(val deltaG: Double) : CrumbAction

    data class SelectPanPreset(val preset: PanPreset) : CrumbAction

    data class AdjustHydration(val deltaPercent: Double) : CrumbAction

    data class AdjustSalt(val deltaPercent: Double) : CrumbAction

    data class SetPrefermentType(val type: PrefermentType) : CrumbAction

    data class AdjustPrefermentPercent(val deltaPercent: Double) : CrumbAction

    data class AdjustFlourShare(val flourId: String, val deltaPercent: Double) : CrumbAction

    data class AddFlourToBlend(val name: String, val flourType: FlourType, val percentage: Double) : CrumbAction

    data class RemoveFlourFromBlend(val flourId: String) : CrumbAction

    data class SaveCustomFormula(val name: String, val category: FormulaCategory, val description: String) :
        CrumbAction

    data class ToggleFavorite(val formulaId: String, val favorite: Boolean) : CrumbAction

    data class DeleteCustomFormula(val formulaId: String) : CrumbAction

    data class SetSearchQuery(val query: String) : CrumbAction

    data class SetCategoryFilter(val category: FormulaCategory?) : CrumbAction

    data class UpdateDdt(val transform: (DdtInput) -> DdtInput) : CrumbAction

    data class ApplyMixerPreset(val preset: MixerFrictionPreset) : CrumbAction

    data object StartActiveBake : CrumbAction

    data object MarkFoldDone : CrumbAction

    data object SnoozeFold15Min : CrumbAction

    data object TogglePauseBake : CrumbAction

    data object ClearActiveBake : CrumbAction

    data class UpdateReverseSchedule(val transform: (ReverseScheduleInput) -> ReverseScheduleInput) : CrumbAction

    data class LogStarterFeed(
        val ratio: StarterRatioPreset,
        val starterG: Double,
        val ambientTempC: Double,
        val notes: String,
    ) : CrumbAction

    data class AddJournalEntry(
        val ambientTempC: Double,
        val humidityPercent: Int,
        val crumbRating: Int,
        val crustNotes: String,
        val crumbNotes: String,
        val photoUri: String,
    ) : CrumbAction

    data class DeleteJournalEntry(val id: String) : CrumbAction

    data class SetCompareFormulas(val idA: String, val idB: String) : CrumbAction

    data class SelectSymptom(val symptom: CrumbSymptom) : CrumbAction

    data class AdjustDiagnosticBulkHours(val deltaHours: Double) : CrumbAction

    data class SetDiagnosticNotes(val notes: String) : CrumbAction

    data object RunCrumbDiagnosis : CrumbAction

    data class SetPreviewTier(val tier: AppTier) : CrumbAction

    data class SetUseCelsius(val useCelsius: Boolean) : CrumbAction

    data class SetDynamicColor(val enabled: Boolean) : CrumbAction

    data class SetThemeMode(val mode: ThemeMode) : CrumbAction

    data class SetNotificationsEnabled(val enabled: Boolean) : CrumbAction

    data class SetHapticsEnabled(val enabled: Boolean) : CrumbAction

    data object DismissOnboarding : CrumbAction

    data object OpenAuthScreen : CrumbAction

    data object CloseAuthScreen : CrumbAction

    data object OpenSubscriptionScreen : CrumbAction

    data object CloseSubscriptionScreen : CrumbAction

    data object RestorePurchases : CrumbAction

    data object RefreshEntitlements : CrumbAction

    data class PurchaseSubscription(val activity: Activity?, val plan: BillingPlan) : CrumbAction

    data class ImportRecipePackJson(val rawJson: String) : CrumbAction

    data object ClearStatusMessage : CrumbAction
}
