package io.appfactory.crumbratio.ui

import android.app.Activity
import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.crumbratio.AppContainer
import io.appfactory.crumbratio.data.preferences.UserPreferencesRepository
import io.appfactory.crumbratio.data.repository.CrumbRatioRepository
import io.appfactory.crumbratio.domain.backup.RecipePackCodec
import io.appfactory.crumbratio.domain.engine.BakersPercentageEngine
import io.appfactory.crumbratio.domain.engine.DdtCalculatorEngine
import io.appfactory.crumbratio.domain.engine.FermentationScheduleEngine
import io.appfactory.crumbratio.domain.model.BakeJournalEntry
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticRequest
import io.appfactory.crumbratio.domain.model.FlourIngredient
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
        viewModelScope.launch {
            entitlementRepository.tier.collect { tier ->
                _uiState.update { it.copy(tier = tier) }
            }
        }
        viewModelScope.launch {
            entitlementRepository.source.collect { source ->
                _uiState.update { it.copy(entitlementSource = source) }
            }
        }
        viewModelScope.launch {
            accountAuthRepository.accountState.collect { account ->
                _uiState.update { it.copy(accountState = account) }
            }
        }
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
        viewModelScope.launch {
            repository.formulas.collect { formulas ->
                if (formulas.isNotEmpty()) {
                    _uiState.update { state ->
                        val updatedActive =
                            formulas.find { it.id == state.activeFormula.id }
                                ?: formulas.find { it.id == state.preferences.selectedFormulaId }
                                ?: formulas.first()
                        recalculate(state.copy(formulas = formulas, activeFormula = updatedActive))
                    }
                }
            }
        }
        viewModelScope.launch {
            repository.activeBake.collect { bake ->
                _uiState.update { it.copy(activeBake = bake) }
            }
        }
        viewModelScope.launch {
            repository.journalEntries.collect { entries ->
                _uiState.update { it.copy(journalEntries = entries) }
            }
        }
        viewModelScope.launch {
            repository.starterFeedLogs.collect { logs ->
                _uiState.update { it.copy(starterFeedLogs = logs) }
            }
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
            is CrumbAction.SelectFormula,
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
            -> handleScaleAction(action)
            is CrumbAction.SaveCustomFormula,
            is CrumbAction.ToggleFavorite,
            is CrumbAction.DeleteCustomFormula,
            is CrumbAction.SetSearchQuery,
            is CrumbAction.SetCategoryFilter,
            is CrumbAction.ImportRecipePackJson,
            -> handleFormulaLibraryAction(action)
            is CrumbAction.UpdateDdt,
            is CrumbAction.ApplyMixerPreset,
            is CrumbAction.StartActiveBake,
            is CrumbAction.MarkFoldDone,
            is CrumbAction.SnoozeFold15Min,
            is CrumbAction.TogglePauseBake,
            is CrumbAction.ClearActiveBake,
            is CrumbAction.UpdateReverseSchedule,
            is CrumbAction.LogStarterFeed,
            -> handleBakeAction(action)
            is CrumbAction.AddJournalEntry,
            is CrumbAction.DeleteJournalEntry,
            is CrumbAction.SetCompareFormulas,
            is CrumbAction.SelectSymptom,
            is CrumbAction.AdjustDiagnosticBulkHours,
            is CrumbAction.SetDiagnosticNotes,
            is CrumbAction.RunCrumbDiagnosis,
            -> handleJournalAndAiAction(action)
            is CrumbAction.SetPreviewTier,
            is CrumbAction.SetUseCelsius,
            is CrumbAction.SetDynamicColor,
            is CrumbAction.SetThemeMode,
            is CrumbAction.SetNotificationsEnabled,
            is CrumbAction.DismissOnboarding,
            -> handleSettingsAction(action)
        }
    }

    private fun handleScaleAction(action: CrumbAction) {
        when (action) {
            is CrumbAction.SelectFormula -> {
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
                    recalculate(next)
                }
                viewModelScope.launch { preferencesRepository.setSelectedFormulaId(found.id) }
            }
            is CrumbAction.SetScalingMode -> _uiState.update { recalculate(it.copy(scalingMode = action.mode)) }
            is CrumbAction.AdjustTotalWeight ->
                _uiState.update {
                    val nextWeight = (it.targetTotalWeightG + action.deltaG).coerceIn(200.0, 20000.0)
                    recalculate(it.copy(targetTotalWeightG = nextWeight))
                }
            is CrumbAction.SetTotalWeight ->
                _uiState.update {
                    recalculate(it.copy(targetTotalWeightG = action.weightG.coerceIn(200.0, 20000.0)))
                }
            is CrumbAction.AdjustLoafCount ->
                _uiState.update {
                    recalculate(it.copy(loafCount = (it.loafCount + action.delta).coerceIn(1, 24)))
                }
            is CrumbAction.AdjustWeightPerLoaf ->
                _uiState.update {
                    recalculate(it.copy(weightPerLoafG = (it.weightPerLoafG + action.deltaG).coerceIn(100.0, 3000.0)))
                }
            is CrumbAction.SelectPanPreset ->
                _uiState.update { recalculate(it.copy(selectedPanPreset = action.preset)) }
            is CrumbAction.AdjustHydration ->
                updateActiveFormula { f ->
                    f.copy(waterPercent = (f.waterPercent + action.deltaPercent).coerceIn(45.0, 110.0))
                }
            is CrumbAction.AdjustSalt ->
                updateActiveFormula { f ->
                    val clamped = (f.saltPercent + action.deltaPercent).coerceIn(0.0, 4.0)
                    f.copy(saltPercent = BakersPercentageEngine.round1(clamped))
                }
            is CrumbAction.SetPrefermentType ->
                updateActiveFormula { f ->
                    val none = io.appfactory.crumbratio.domain.model.PrefermentType.NONE
                    val share = if (action.type == none) 0.0 else 12.0
                    f.copy(
                        preferment =
                            f.preferment.copy(
                                type = action.type,
                                flourPercentOfTotal = share,
                                hydrationPercent = action.type.defaultHydrationPercent,
                            ),
                    )
                }
            is CrumbAction.AdjustPrefermentPercent ->
                updateActiveFormula { f ->
                    val nextPct = (f.preferment.flourPercentOfTotal + action.deltaPercent).coerceIn(2.0, 45.0)
                    f.copy(preferment = f.preferment.copy(flourPercentOfTotal = nextPct))
                }
            is CrumbAction.AdjustFlourShare ->
                updateActiveFormula { f ->
                    val updated =
                        f.flours.map { flour ->
                            if (flour.id == action.flourId) {
                                flour.copy(percentage = (flour.percentage + action.deltaPercent).coerceIn(5.0, 100.0))
                            } else {
                                flour
                            }
                        }
                    f.copy(flours = updated)
                }
            is CrumbAction.AddFlourToBlend ->
                updateActiveFormula { f ->
                    val newFlour =
                        FlourIngredient(
                            id = "fl-${UUID.randomUUID().toString().take(6)}",
                            name = action.name.ifBlank { action.flourType.displayName },
                            flourType = action.flourType,
                            percentage = action.percentage.coerceIn(5.0, 100.0),
                        )
                    f.copy(flours = f.flours + newFlour)
                }
            is CrumbAction.RemoveFlourFromBlend ->
                updateActiveFormula { f ->
                    if (f.flours.size <= 1) f else f.copy(flours = f.flours.filterNot { it.id == action.flourId })
                }
            else -> Unit
        }
    }

    private fun handleFormulaLibraryAction(action: CrumbAction) {
        when (action) {
            is CrumbAction.SaveCustomFormula -> {
                val base = _uiState.value.activeFormula
                val custom =
                    base.copy(
                        id = "custom-${UUID.randomUUID().toString().take(8)}",
                        name = action.name.trim().ifBlank { "Custom ${base.name}" },
                        category = action.category,
                        description = action.description.trim().ifBlank { "Custom saved artisan formula." },
                        defaultTotalWeightG = _uiState.value.breakdown.totalDoughWeightG,
                        defaultLoafCount = _uiState.value.breakdown.loafCount,
                        isBundled = false,
                        isFavorite = true,
                        createdAtMs = System.currentTimeMillis(),
                    )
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
            is CrumbAction.ImportRecipePackJson -> {
                viewModelScope.launch {
                    val decoded = RecipePackCodec.decodePack(action.rawJson)
                    decoded
                        .onSuccess { pack ->
                            val count = repository.importFormulas(pack.formulas)
                            _uiState.update { it.copy(statusMessage = "Imported $count formula(s) from recipe pack.") }
                        }.onFailure { err ->
                            _uiState.update { it.copy(statusMessage = "Import failed: ${err.message}") }
                        }
                }
            }
            else -> Unit
        }
    }

    private fun handleBakeAction(action: CrumbAction) {
        when (action) {
            is CrumbAction.UpdateDdt -> {
                _uiState.update { state ->
                    val nextInput = action.transform(state.ddtInput)
                    state.copy(ddtInput = nextInput, ddtResult = DdtCalculatorEngine.calculate(nextInput))
                }
            }
            is CrumbAction.ApplyMixerPreset -> {
                _uiState.update { state ->
                    val nextInput = state.ddtInput.copy(frictionFactorC = action.preset.frictionC)
                    state.copy(ddtInput = nextInput, ddtResult = DdtCalculatorEngine.calculate(nextInput))
                }
            }
            is CrumbAction.StartActiveBake -> {
                val state = _uiState.value
                viewModelScope.launch {
                    val session =
                        repository.startBakeSession(
                            formula = state.activeFormula,
                            targetTotalWeightG = state.breakdown.totalDoughWeightG,
                            ambientTempC = state.ddtInput.ambientTempC,
                        )
                    if (state.preferences.notificationsEnabled) {
                        BakeTimerNotificationManager.postActiveStageNotification(appContext, session)
                    }
                    runCatching { ActiveBakeGlanceWidget().updateAll(appContext) }
                    _uiState.update {
                        it.copy(
                            activeTab = CrumbTab.BAKE,
                            activeBakeSubTab = BakeSubTab.TIMER,
                            statusMessage = "Started bake timer for ${session.formulaName}.",
                        )
                    }
                }
            }
            is CrumbAction.MarkFoldDone -> {
                viewModelScope.launch {
                    val updated = repository.markCurrentStageDone()
                    if (updated != null && _uiState.value.preferences.notificationsEnabled) {
                        BakeTimerNotificationManager.postActiveStageNotification(appContext, updated)
                    }
                    runCatching { ActiveBakeGlanceWidget().updateAll(appContext) }
                }
            }
            is CrumbAction.SnoozeFold15Min -> {
                viewModelScope.launch {
                    val updated = repository.snoozeActiveStageMinutes(15)
                    if (updated != null && _uiState.value.preferences.notificationsEnabled) {
                        BakeTimerNotificationManager.postActiveStageNotification(appContext, updated)
                    }
                    runCatching { ActiveBakeGlanceWidget().updateAll(appContext) }
                    _uiState.update { it.copy(statusMessage = "Extended active fold timer by +15 min.") }
                }
            }
            is CrumbAction.TogglePauseBake -> {
                viewModelScope.launch {
                    repository.togglePauseActiveBake()
                    runCatching { ActiveBakeGlanceWidget().updateAll(appContext) }
                }
            }
            is CrumbAction.ClearActiveBake -> {
                viewModelScope.launch {
                    repository.clearActiveBake()
                    BakeTimerNotificationManager.cancel(appContext)
                    runCatching { ActiveBakeGlanceWidget().updateAll(appContext) }
                }
            }
            is CrumbAction.UpdateReverseSchedule -> {
                _uiState.update { state ->
                    val nextInput = action.transform(state.reverseInput)
                    val plan = FermentationScheduleEngine.computeReverseSchedule(nextInput)
                    val est =
                        FermentationScheduleEngine.estimateFermentationRate(
                            ambientTempC = nextInput.ambientTempC,
                            inoculationPercent = nextInput.inoculationPercent,
                            starterRatio = nextInput.starterRatio,
                        )
                    state.copy(reverseInput = nextInput, reversePlan = plan, fermentationEstimate = est)
                }
            }
            is CrumbAction.LogStarterFeed -> {
                val flourG = action.starterG * action.ratio.flourParts
                val waterG = action.starterG * action.ratio.waterParts
                val log =
                    StarterFeedLog(
                        id = "feed-${UUID.randomUUID().toString().take(8)}",
                        fedAtMs = System.currentTimeMillis(),
                        ratio = action.ratio,
                        starterG = action.starterG,
                        flourG = flourG,
                        waterG = waterG,
                        ambientTempC = action.ambientTempC,
                        notes = action.notes.trim(),
                    )
                viewModelScope.launch {
                    repository.addStarterFeedLog(log)
                    _uiState.update { it.copy(statusMessage = "Logged ${action.ratio.label} starter feeding.") }
                }
            }
            else -> Unit
        }
    }

    private fun handleJournalAndAiAction(action: CrumbAction) {
        when (action) {
            is CrumbAction.AddJournalEntry -> {
                val state = _uiState.value
                val entry =
                    BakeJournalEntry(
                        id = "journal-${UUID.randomUUID().toString().take(8)}",
                        formulaId = state.activeFormula.id,
                        formulaName = state.activeFormula.name,
                        bakedAtMs = System.currentTimeMillis(),
                        totalWeightG = state.breakdown.totalDoughWeightG,
                        trueHydrationPercent = state.breakdown.trueHydrationPercent,
                        ambientTempC = action.ambientTempC,
                        humidityPercent = action.humidityPercent.coerceIn(10, 100),
                        crumbRating = action.crumbRating.coerceIn(1, 5),
                        crustNotes = action.crustNotes.trim().ifBlank { "Caramelized blistered crust" },
                        crumbNotes = action.crumbNotes.trim().ifBlank { "Open, tender custard crumb" },
                        photoUri = action.photoUri,
                        formulaSnapshotJson = RecipePackCodec.encodeFormula(state.activeFormula),
                    )
                viewModelScope.launch {
                    repository.addJournalEntry(entry)
                    _uiState.update { it.copy(statusMessage = "Added bake to Crumb Journal.") }
                }
            }
            is CrumbAction.DeleteJournalEntry ->
                viewModelScope.launch { repository.deleteJournalEntry(action.id) }
            is CrumbAction.SetCompareFormulas ->
                _uiState.update { it.copy(compareFormulaIdA = action.idA, compareFormulaIdB = action.idB) }
            is CrumbAction.SelectSymptom -> _uiState.update { it.copy(selectedSymptom = action.symptom) }
            is CrumbAction.AdjustDiagnosticBulkHours ->
                _uiState.update {
                    val clamped = (it.diagnosticBulkHours + action.deltaHours).coerceIn(1.0, 18.0)
                    it.copy(diagnosticBulkHours = BakersPercentageEngine.round1(clamped))
                }
            is CrumbAction.SetDiagnosticNotes -> _uiState.update { it.copy(diagnosticNotes = action.notes) }
            is CrumbAction.RunCrumbDiagnosis -> runDiagnosis()
            else -> Unit
        }
    }

    private fun handleSettingsAction(action: CrumbAction) {
        when (action) {
            is CrumbAction.SetPreviewTier ->
                viewModelScope.launch {
                    entitlementRepository.setPreviewTier(action.tier)
                    _uiState.update { it.copy(statusMessage = "Switched tier to ${action.tier.name}.") }
                }
            is CrumbAction.SetUseCelsius ->
                viewModelScope.launch { preferencesRepository.setUseCelsius(action.useCelsius) }
            is CrumbAction.SetDynamicColor ->
                viewModelScope.launch { preferencesRepository.setDynamicColor(action.enabled) }
            is CrumbAction.SetThemeMode ->
                viewModelScope.launch { preferencesRepository.setThemeMode(action.mode) }
            is CrumbAction.SetNotificationsEnabled ->
                viewModelScope.launch { preferencesRepository.setNotificationsEnabled(action.enabled) }
            is CrumbAction.DismissOnboarding ->
                viewModelScope.launch { preferencesRepository.setOnboardingDismissed(true) }
            else -> Unit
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
                .onSuccess { signedIn ->
                    _uiState.update { it.copy(statusMessage = "Signed in as ${signedIn.displayName}.") }
                }.onFailure { err ->
                    _uiState.update { it.copy(statusMessage = "Sign-in unavailable: ${err.message}") }
                }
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
                                context = context,
                                formula = state.activeFormula,
                                breakdown = state.breakdown,
                                schedule = state.reversePlan,
                            )
                        RecipeCardExporter.shareFile(
                            context,
                            file,
                            "application/pdf",
                            "${state.activeFormula.name} PDF Card",
                        )
                        "Exported printable PDF card."
                    }
                    "png" -> {
                        val file =
                            RecipeCardExporter.exportPngCard(
                                context = context,
                                formula = state.activeFormula,
                                breakdown = state.breakdown,
                                schedule = state.reversePlan,
                            )
                        RecipeCardExporter.shareFile(
                            context,
                            file,
                            "image/png",
                            "${state.activeFormula.name} Kitchen Card",
                        )
                        "Exported printable PNG recipe card."
                    }
                    else -> {
                        val file = RecipeCardExporter.exportJsonPack(context, state.formulas)
                        RecipeCardExporter.shareFile(context, file, "application/json", "CrumbRatio Recipe Pack JSON")
                        "Exported JSON recipe pack (${state.formulas.size} formulas)."
                    }
                }
            }.onSuccess { msg ->
                _uiState.update { it.copy(statusMessage = msg) }
            }.onFailure { err ->
                _uiState.update { it.copy(statusMessage = "Export error: ${err.message}") }
            }
        }
    }

    private fun updateActiveFormula(transform: (BreadFormula) -> BreadFormula) {
        _uiState.update { state ->
            val updated = transform(state.activeFormula)
            recalculate(state.copy(activeFormula = updated))
        }
    }

    private fun recalculate(state: CrumbRatioUiState): CrumbRatioUiState {
        val breakdown =
            BakersPercentageEngine.calculate(
                formula = state.activeFormula,
                scalingMode = state.scalingMode,
                targetTotalWeightG = state.targetTotalWeightG,
                loafCount = state.loafCount,
                weightPerLoafG = state.weightPerLoafG,
                panPreset = state.selectedPanPreset,
            )
        return state.copy(breakdown = breakdown)
    }

    class Factory(
        private val container: AppContainer,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CrumbRatioViewModel(
                appContext = container.appContext,
                repository = container.repository,
                preferencesRepository = container.preferencesRepository,
                entitlementRepository = container.entitlementRepository,
                accountAuthRepository = container.accountAuthRepository,
                aiAdvisorRepository = container.aiAdvisorRepository,
            ) as T
    }
}
