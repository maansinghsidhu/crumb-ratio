package io.appfactory.crumbratio.ui

import android.app.Activity
import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.crumbratio.AppContainer
import io.appfactory.crumbratio.data.preferences.UserPreferencesRepository
import io.appfactory.crumbratio.data.repository.BakeJournalRepository
import io.appfactory.crumbratio.data.repository.CrumbRatioRepository
import io.appfactory.crumbratio.domain.backup.RecipePackCodec
import io.appfactory.crumbratio.domain.engine.BakersPercentageEngine
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticRequest
import io.appfactory.crumbratio.domain.model.StarterFeedLog
import io.appfactory.crumbratio.platform.AccountAuthRepository
import io.appfactory.crumbratio.platform.ActiveBakeGlanceWidget
import io.appfactory.crumbratio.platform.AiAdvisorRepository
import io.appfactory.crumbratio.platform.BakeTimerNotificationManager
import io.appfactory.crumbratio.platform.EntitlementRepository
import io.appfactory.crumbratio.platform.RecipeCardExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class CrumbRatioViewModel(
    private val appContext: Context,
    private val repository: CrumbRatioRepository,
    private val journalRepository: BakeJournalRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val accountAuthRepository: AccountAuthRepository,
    private val aiAdvisorRepository: AiAdvisorRepository,
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(
            CrumbRatioUiState(
                isBillingLive = entitlementRepository.isBillingLive,
                isFirebaseConfigured = accountAuthRepository.isFirebaseConfigured,
                aiBackendLabel = aiAdvisorRepository.backendLabel,
            ),
        )
    val uiState: StateFlow<CrumbRatioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { repository.ensureBundledFormulasSeeded() }
        observeFlows()
    }

    private fun observeFlows() {
        viewModelScope.launch { entitlementRepository.tier.collect { t -> _uiState.update { it.copy(tier = t) } } }
        viewModelScope.launch {
            entitlementRepository.source.collect { s -> _uiState.update { it.copy(entitlementSource = s) } }
        }
        viewModelScope.launch {
            accountAuthRepository.accountState.collect { a -> _uiState.update { it.copy(accountState = a) } }
        }
        viewModelScope.launch {
            preferencesRepository.preferences.collect { p -> _uiState.update { it.copy(preferences = p) } }
        }
        viewModelScope.launch {
            repository.formulas.collect { formulas ->
                if (formulas.isNotEmpty()) {
                    _uiState.update { state ->
                        val active =
                            formulas.find { it.id == state.activeFormula.id }
                                ?: formulas.find { it.id == state.preferences.selectedFormulaId }
                                ?: formulas.first()
                        CrumbActionReducer.recalculate(state.copy(formulas = formulas, activeFormula = active))
                    }
                }
            }
        }
        viewModelScope.launch { repository.activeBake.collect { b -> _uiState.update { it.copy(activeBake = b) } } }
        viewModelScope.launch {
            journalRepository.journalEntries.collect { j -> _uiState.update { it.copy(journalEntries = j) } }
        }
        viewModelScope.launch {
            journalRepository.starterFeedLogs.collect { l -> _uiState.update { it.copy(starterFeedLogs = l) } }
        }
    }

    fun handleDeepLinkTab(tabKey: String?) {
        when (tabKey) {
            "scale" -> _uiState.update { it.copy(activeTab = CrumbTab.SCALE) }
            "ddt" -> _uiState.update { it.copy(activeTab = CrumbTab.BAKE, activeBakeSubTab = BakeSubTab.DDT) }
            "timer", "bake" ->
                _uiState.update { it.copy(activeTab = CrumbTab.BAKE, activeBakeSubTab = BakeSubTab.TIMER) }
        }
    }

    fun dispatch(action: CrumbAction) {
        when (action) {
            is CrumbAction.SelectTab -> _uiState.update { it.copy(activeTab = action.tab) }
            is CrumbAction.SelectBakeSubTab -> _uiState.update { it.copy(activeBakeSubTab = action.subTab) }
            is CrumbAction.SelectJournalSubTab -> _uiState.update { it.copy(activeJournalSubTab = action.subTab) }
            is CrumbAction.ClearStatusMessage -> _uiState.update { it.copy(statusMessage = null) }
            is CrumbAction.SelectFormula -> selectFormula(action)
            is CrumbAction.SetScalingMode,
            is CrumbAction.AdjustTotalWeight,
            is CrumbAction.SetTotalWeight,
            is CrumbAction.AdjustLoafCount,
            is CrumbAction.AdjustWeightPerLoaf,
            is CrumbAction.SelectPanPreset,
            is CrumbAction.AdjustHydration,
            is CrumbAction.AdjustSalt,
            is CrumbAction.SetPrefermentType,
            is CrumbAction.AdjustPrefermentPercent,
            is CrumbAction.AdjustFlourShare,
            is CrumbAction.AddFlourToBlend,
            is CrumbAction.RemoveFlourFromBlend,
            -> _uiState.update { CrumbActionReducer.reduceScaling(it, action) }
            is CrumbAction.UpdateDdt,
            is CrumbAction.ApplyMixerPreset,
            is CrumbAction.UpdateReverseSchedule,
            -> _uiState.update { CrumbActionReducer.reduceBakeMath(it, action) }
            is CrumbAction.StartActiveBake,
            is CrumbAction.MarkFoldDone,
            is CrumbAction.SnoozeFold15Min,
            is CrumbAction.TogglePauseBake,
            is CrumbAction.ClearActiveBake,
            is CrumbAction.LogStarterFeed,
            -> handleBakeSessionAction(action)
            else -> handleAsyncAction(action)
        }
    }

    private fun selectFormula(action: CrumbAction.SelectFormula) {
        val found = _uiState.value.formulas.find { it.id == action.formulaId } ?: return
        _uiState.update { state ->
            val next =
                state.copy(
                    activeFormula = found,
                    targetTotalWeightG = found.defaultTotalWeightG,
                    loafCount = found.defaultLoafCount,
                    weightPerLoafG = found.defaultTotalWeightG / found.defaultLoafCount.coerceAtLeast(1),
                    reverseInput = state.reverseInput.copy(formulaName = found.name),
                    activeTab = if (action.switchToScale) CrumbTab.SCALE else state.activeTab,
                )
            CrumbActionReducer.recalculate(next)
        }
        viewModelScope.launch { preferencesRepository.setSelectedFormulaId(found.id) }
    }

    private fun handleBakeSessionAction(action: CrumbAction) {
        viewModelScope.launch {
            val state = _uiState.value
            when (action) {
                is CrumbAction.StartActiveBake -> {
                    val session =
                        repository.startBakeSession(
                            formula = state.activeFormula,
                            targetTotalWeightG = state.breakdown.totalDoughWeightG,
                            ambientTempC = state.ddtInput.ambientTempC,
                        )
                    if (state.preferences.notificationsEnabled) {
                        BakeTimerNotificationManager.postActiveStageNotification(appContext, session)
                    }
                    _uiState.update {
                        it.copy(
                            activeTab = CrumbTab.BAKE,
                            activeBakeSubTab = BakeSubTab.TIMER,
                            statusMessage = "Started bake timer for ${session.formulaName}.",
                        )
                    }
                }
                is CrumbAction.MarkFoldDone -> {
                    val updated = repository.markCurrentStageDone()
                    if (updated != null && state.preferences.notificationsEnabled) {
                        BakeTimerNotificationManager.postActiveStageNotification(appContext, updated)
                    }
                }
                is CrumbAction.SnoozeFold15Min -> {
                    val updated = repository.snoozeActiveStageMinutes(15)
                    if (updated != null && state.preferences.notificationsEnabled) {
                        BakeTimerNotificationManager.postActiveStageNotification(appContext, updated)
                    }
                    _uiState.update { it.copy(statusMessage = "Extended active fold timer by +15 min.") }
                }
                is CrumbAction.TogglePauseBake -> repository.togglePauseActiveBake()
                is CrumbAction.ClearActiveBake -> {
                    repository.clearActiveBake()
                    BakeTimerNotificationManager.cancel(appContext)
                }
                is CrumbAction.LogStarterFeed -> {
                    val log =
                        StarterFeedLog(
                            id = "feed-${UUID.randomUUID().toString().take(8)}",
                            fedAtMs = System.currentTimeMillis(),
                            ratio = action.ratio,
                            starterG = action.starterG,
                            flourG = action.starterG * action.ratio.flourParts,
                            waterG = action.starterG * action.ratio.waterParts,
                            ambientTempC = action.ambientTempC,
                            notes = action.notes.trim(),
                        )
                    journalRepository.addStarterFeedLog(log)
                    _uiState.update { it.copy(statusMessage = "Logged ${action.ratio.label} starter feeding.") }
                }
                else -> Unit
            }
            runCatching { ActiveBakeGlanceWidget().updateAll(appContext) }
        }
    }

    private fun handleAsyncAction(action: CrumbAction) {
        when (action) {
            is CrumbAction.SaveCustomFormula -> {
                val custom = CrumbActionReducer.buildCustomFormula(_uiState.value, action)
                viewModelScope.launch {
                    repository.saveFormula(custom)
                    _uiState.update { it.copy(statusMessage = "Saved '${custom.name}' to library.") }
                }
            }
            is CrumbAction.ToggleFavorite ->
                viewModelScope.launch { repository.toggleFavorite(action.formulaId, action.favorite) }
            is CrumbAction.DeleteCustomFormula ->
                viewModelScope.launch { repository.deleteCustomFormula(action.formulaId) }
            is CrumbAction.SetSearchQuery -> _uiState.update { it.copy(formulaSearchQuery = action.query) }
            is CrumbAction.SetCategoryFilter -> _uiState.update { it.copy(selectedCategory = action.category) }
            is CrumbAction.ImportRecipePackJson ->
                viewModelScope.launch {
                    RecipePackCodec
                        .decodePack(action.rawJson)
                        .onSuccess { pack ->
                            val count = repository.importFormulas(pack.formulas)
                            _uiState.update { it.copy(statusMessage = "Imported $count formula(s) from recipe pack.") }
                        }.onFailure { err ->
                            _uiState.update { it.copy(statusMessage = "Import failed: ${err.message}") }
                        }
                }
            is CrumbAction.AddJournalEntry -> {
                val entry = CrumbActionReducer.buildJournalEntry(_uiState.value, action)
                viewModelScope.launch {
                    journalRepository.addJournalEntry(entry)
                    _uiState.update { it.copy(statusMessage = "Added bake to Crumb Journal.") }
                }
            }
            is CrumbAction.DeleteJournalEntry ->
                viewModelScope.launch { journalRepository.deleteJournalEntry(action.id) }
            is CrumbAction.SetCompareFormulas ->
                _uiState.update { it.copy(compareFormulaIdA = action.idA, compareFormulaIdB = action.idB) }
            is CrumbAction.SelectSymptom -> _uiState.update { it.copy(selectedSymptom = action.symptom) }
            is CrumbAction.AdjustDiagnosticBulkHours ->
                _uiState.update {
                    val raw = (it.diagnosticBulkHours + action.deltaHours).coerceIn(1.0, 18.0)
                    it.copy(diagnosticBulkHours = BakersPercentageEngine.round1(raw))
                }
            is CrumbAction.SetDiagnosticNotes -> _uiState.update { it.copy(diagnosticNotes = action.notes) }
            is CrumbAction.RunCrumbDiagnosis -> runDiagnosis()
            else -> handleSettingsAction(action)
        }
    }

    private fun handleSettingsAction(action: CrumbAction) {
        viewModelScope.launch {
            when (action) {
                is CrumbAction.SetPreviewTier -> {
                    entitlementRepository.setPreviewTier(action.tier)
                    _uiState.update { it.copy(statusMessage = "Switched tier to ${action.tier.name}.") }
                }
                is CrumbAction.SetUseCelsius -> preferencesRepository.setUseCelsius(action.useCelsius)
                is CrumbAction.SetDynamicColor -> preferencesRepository.setDynamicColor(action.enabled)
                is CrumbAction.SetThemeMode -> preferencesRepository.setThemeMode(action.mode)
                is CrumbAction.SetNotificationsEnabled -> preferencesRepository.setNotificationsEnabled(action.enabled)
                is CrumbAction.DismissOnboarding -> preferencesRepository.setOnboardingDismissed(true)
                else -> Unit
            }
        }
    }

    private fun runDiagnosis() {
        val state = _uiState.value
        _uiState.update { it.copy(isDiagnosing = true) }
        viewModelScope.launch {
            val request =
                CrumbDiagnosticRequest(
                    formulaName = state.activeFormula.name,
                    trueHydrationPercent = state.breakdown.trueHydrationPercent,
                    wholeGrainPercent = state.breakdown.wholeGrainPercent,
                    ambientTempC = state.ddtInput.ambientTempC,
                    bulkHours = state.diagnosticBulkHours,
                    starterRatio = state.reverseInput.starterRatio,
                    symptom = state.selectedSymptom,
                    notes = state.diagnosticNotes,
                )
            val report = aiAdvisorRepository.diagnose(request)
            _uiState.update { it.copy(diagnosticReport = report, isDiagnosing = false) }
        }
    }

    fun signInAccount(activity: Activity?) {
        viewModelScope.launch {
            accountAuthRepository
                .signIn(activity)
                .onSuccess { s -> _uiState.update { it.copy(statusMessage = "Signed in as ${s.displayName}.") } }
                .onFailure { e -> _uiState.update { it.copy(statusMessage = "Sign-in unavailable: ${e.message}") } }
        }
    }

    fun signOutAccount() {
        viewModelScope.launch {
            accountAuthRepository.signOut()
            _uiState.update { it.copy(statusMessage = "Signed out.") }
        }
    }

    fun exportCard(context: Context, format: String) {
        val state = _uiState.value
        viewModelScope.launch {
            runCatching {
                when (format) {
                    "pdf" -> {
                        val file =
                            RecipeCardExporter.exportPdfCard(
                                context,
                                state.activeFormula,
                                state.breakdown,
                                state.reversePlan,
                            )
                        RecipeCardExporter.shareFile(
                            context,
                            file,
                            "application/pdf",
                            "${state.activeFormula.name} PDF",
                        )
                        "Exported printable PDF card."
                    }
                    "png" -> {
                        val file =
                            RecipeCardExporter.exportPngCard(
                                context,
                                state.activeFormula,
                                state.breakdown,
                                state.reversePlan,
                            )
                        RecipeCardExporter.shareFile(context, file, "image/png", "${state.activeFormula.name} PNG")
                        "Exported printable PNG recipe card."
                    }
                    else -> {
                        val file = RecipeCardExporter.exportJsonPack(context, state.formulas)
                        RecipeCardExporter.shareFile(context, file, "application/json", "CrumbRatio Recipe Pack")
                        "Exported JSON recipe pack (${state.formulas.size} formulas)."
                    }
                }
            }.onSuccess { msg -> _uiState.update { it.copy(statusMessage = msg) } }
                .onFailure { err -> _uiState.update { it.copy(statusMessage = "Export error: ${err.message}") } }
        }
    }

    class Factory(
        private val container: AppContainer,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CrumbRatioViewModel(
                appContext = container.appContext,
                repository = container.repository,
                journalRepository = container.journalRepository,
                preferencesRepository = container.preferencesRepository,
                entitlementRepository = container.entitlementRepository,
                accountAuthRepository = container.accountAuthRepository,
                aiAdvisorRepository = container.aiAdvisorRepository,
            ) as T
    }
}
