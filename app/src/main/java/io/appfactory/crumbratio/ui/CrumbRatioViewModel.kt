package io.appfactory.crumbratio.ui

import android.content.Context
import android.os.Bundle
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.savedstate.SavedStateRegistryOwner
import io.appfactory.crumbratio.AppContainer
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.domain.backup.RecipePackCodec
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticRequest
import io.appfactory.crumbratio.domain.model.PanPreset
import io.appfactory.crumbratio.domain.model.ScalingMode
import io.appfactory.crumbratio.domain.model.StarterFeedLog
import io.appfactory.crumbratio.platform.ActiveBakeGlanceWidget
import io.appfactory.crumbratio.platform.BakeTimerNotificationManager
import io.appfactory.crumbratio.platform.RecipeCardExporter
import io.appfactory.crumbratio.platform.localizedString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class CrumbRatioViewModel(
    private val container: AppContainer,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(
            CrumbActionReducer.recalculate(
                restoreSavedUiState(
                    base =
                    CrumbRatioUiState(
                        isBillingLive = container.entitlementRepository.isBillingLive,
                        authCapabilities = container.accountAuthRepository.capabilities,
                        isFirebaseConfigured = container.accountAuthRepository.isFirebaseConfigured,
                        aiBackendLabel = container.aiAdvisorRepository.backendLabel,
                    ),
                    handle = savedStateHandle,
                ),
            ),
        )
    val uiState: StateFlow<CrumbRatioUiState> = _uiState.asStateFlow()
    val accountActions = CrumbAccountActions(container, viewModelScope, _uiState)

    private var hasRestoredSavedFormula = false
    private var hasUserEditedFormula = false

    init {
        viewModelScope.launch {
            runCatching { container.repository.ensureBundledFormulasSeeded() }
        }
        observeFlows()
    }

    private fun observeFlows() {
        viewModelScope.launch {
            container.entitlementRepository.tier.collect { t -> _uiState.update { it.copy(tier = t) } }
        }
        viewModelScope.launch {
            container.entitlementRepository.source.collect { s ->
                _uiState.update { it.copy(entitlementSource = s) }
            }
        }
        viewModelScope.launch {
            container.entitlementRepository.billingCatalog.collect { catalog ->
                _uiState.update { it.copy(billingCatalog = catalog) }
            }
        }
        viewModelScope.launch {
            container.accountAuthRepository.accountState.collect { a ->
                _uiState.update { it.copy(accountState = a) }
            }
        }
        viewModelScope.launch {
            container.cloudSyncRepository.syncState.collect { sync ->
                _uiState.update { it.copy(cloudSyncState = sync) }
            }
        }
        viewModelScope.launch {
            combine(
                container.preferencesRepository.preferences,
                container.repository.formulas,
            ) { prefs, formulas -> prefs to formulas }
                .catch { }
                .collect { (prefs, formulas) ->
                    _uiState.update { state ->
                        val withPrefs = state.copy(preferences = prefs)
                        if (formulas.isNotEmpty()) {
                            applyFormulaListUpdate(withPrefs, formulas)
                        } else {
                            withPrefs
                        }
                    }
                }
        }
        viewModelScope.launch {
            container.repository.activeBake.catch { }.collect { b -> _uiState.update { it.copy(activeBake = b) } }
        }
        viewModelScope.launch {
            container.journalRepository.journalEntries.catch { }.collect { j ->
                _uiState.update { it.copy(journalEntries = j) }
            }
        }
        viewModelScope.launch {
            container.journalRepository.starterFeedLogs.catch { }.collect { l ->
                _uiState.update { it.copy(starterFeedLogs = l) }
            }
        }
    }

    private fun applyFormulaListUpdate(
        state: CrumbRatioUiState,
        formulas: List<io.appfactory.crumbratio.domain.model.BreadFormula>,
    ): CrumbRatioUiState = if (!hasRestoredSavedFormula && !hasUserEditedFormula) {
        hasRestoredSavedFormula = true
        val restored = formulas.find { it.id == state.preferences.selectedFormulaId } ?: formulas.first()
        val hasSavedWeight = savedStateHandle.contains(KEY_TOTAL_WEIGHT)
        CrumbActionReducer.recalculate(
            state.copy(
                formulas = formulas,
                activeFormula = restored,
                targetTotalWeightG = if (hasSavedWeight) state.targetTotalWeightG else restored.defaultTotalWeightG,
                loafCount =
                if (savedStateHandle.contains(KEY_LOAF_COUNT)) {
                    state.loafCount
                } else {
                    restored.defaultLoafCount.coerceAtLeast(1)
                },
                weightPerLoafG =
                if (savedStateHandle.contains(KEY_WEIGHT_PER_LOAF)) {
                    state.weightPerLoafG
                } else {
                    restored.defaultTotalWeightG / restored.defaultLoafCount.coerceAtLeast(1)
                },
                reverseInput = state.reverseInput.copy(formulaName = restored.name),
            ),
        )
    } else if (hasUserEditedFormula) {
        val syncedFav = formulas.find { it.id == state.activeFormula.id }?.isFavorite
        val nextActive =
            if (syncedFav != null && syncedFav != state.activeFormula.isFavorite) {
                state.activeFormula.copy(isFavorite = syncedFav)
            } else {
                state.activeFormula
            }
        state.copy(formulas = formulas, activeFormula = nextActive)
    } else {
        val active = formulas.find { it.id == state.activeFormula.id } ?: formulas.first()
        CrumbActionReducer.recalculate(state.copy(formulas = formulas, activeFormula = active))
    }

    fun handleDeepLinkTab(tabKey: String?) {
        when (tabKey) {
            "scale" -> {
                savedStateHandle[KEY_ACTIVE_TAB] = CrumbTab.SCALE.name
                _uiState.update { it.copy(activeTab = CrumbTab.SCALE) }
            }
            "ddt" -> {
                savedStateHandle[KEY_ACTIVE_TAB] = CrumbTab.BAKE.name
                savedStateHandle[KEY_BAKE_SUBTAB] = BakeSubTab.DDT.name
                _uiState.update { it.copy(activeTab = CrumbTab.BAKE, activeBakeSubTab = BakeSubTab.DDT) }
            }
            "timer", "bake" -> {
                savedStateHandle[KEY_ACTIVE_TAB] = CrumbTab.BAKE.name
                savedStateHandle[KEY_BAKE_SUBTAB] = BakeSubTab.TIMER.name
                _uiState.update { it.copy(activeTab = CrumbTab.BAKE, activeBakeSubTab = BakeSubTab.TIMER) }
            }
        }
    }

    fun dispatch(action: CrumbAction) {
        when (action) {
            is CrumbAction.SelectTab -> {
                savedStateHandle[KEY_ACTIVE_TAB] = action.tab.name
                _uiState.update { it.copy(activeTab = action.tab) }
            }
            is CrumbAction.SelectBakeSubTab -> {
                savedStateHandle[KEY_BAKE_SUBTAB] = action.subTab.name
                _uiState.update { it.copy(activeBakeSubTab = action.subTab) }
            }
            is CrumbAction.SelectJournalSubTab -> {
                savedStateHandle[KEY_JOURNAL_SUBTAB] = action.subTab.name
                _uiState.update { it.copy(activeJournalSubTab = action.subTab) }
            }
            is CrumbAction.ClearStatusMessage -> _uiState.update { it.copy(statusMessage = null) }
            is CrumbAction.OpenAuthScreen ->
                _uiState.update {
                    it.copy(showAuthScreen = true, authErrorMessage = null, passwordResetSentTo = null)
                }
            is CrumbAction.CloseAuthScreen ->
                _uiState.update { it.copy(showAuthScreen = false, authErrorMessage = null) }
            is CrumbAction.OpenSubscriptionScreen -> _uiState.update { it.copy(showSubscriptionScreen = true) }
            is CrumbAction.CloseSubscriptionScreen -> _uiState.update { it.copy(showSubscriptionScreen = false) }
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
            -> {
                hasUserEditedFormula = true
                _uiState.update { current ->
                    val next = CrumbActionReducer.reduceScaling(current, action)
                    persistScalingState(savedStateHandle, next)
                    next
                }
            }
            is CrumbAction.UpdateDdt,
            is CrumbAction.ApplyMixerPreset,
            is CrumbAction.UpdateReverseSchedule,
            is CrumbAction.SetSearchQuery,
            is CrumbAction.SetCategoryFilter,
            is CrumbAction.SetCompareFormulas,
            is CrumbAction.SelectSymptom,
            is CrumbAction.AdjustDiagnosticBulkHours,
            is CrumbAction.SetDiagnosticNotes,
            -> _uiState.update { CrumbActionReducer.reduceBakeMath(it, action) }
            is CrumbAction.StartActiveBake,
            is CrumbAction.MarkFoldDone,
            is CrumbAction.SnoozeFold15Min,
            is CrumbAction.TogglePauseBake,
            is CrumbAction.ClearActiveBake,
            is CrumbAction.LogStarterFeed,
            -> handleBakeSessionAction(action)
            else -> handlePersistenceAndSettings(action)
        }
    }

    fun dismissReauthDialog() {
        _uiState.update { it.copy(requiresRecentLoginForDelete = false, authErrorMessage = null) }
    }

    private fun selectFormula(action: CrumbAction.SelectFormula) {
        val found = _uiState.value.formulas.find { it.id == action.formulaId } ?: return
        hasRestoredSavedFormula = true
        hasUserEditedFormula = false
        _uiState.update { state ->
            val next =
                state.copy(
                    activeFormula = found,
                    targetTotalWeightG = found.defaultTotalWeightG,
                    loafCount = found.defaultLoafCount.coerceAtLeast(1),
                    weightPerLoafG = found.defaultTotalWeightG / found.defaultLoafCount.coerceAtLeast(1),
                    reverseInput = state.reverseInput.copy(formulaName = found.name),
                    activeTab = if (action.switchToScale) CrumbTab.SCALE else state.activeTab,
                )
            savedStateHandle[KEY_ACTIVE_TAB] = next.activeTab.name
            persistScalingState(savedStateHandle, next)
            CrumbActionReducer.recalculate(next)
        }
        viewModelScope.launch {
            runCatching { container.preferencesRepository.setSelectedFormulaId(found.id) }
        }
    }

    private fun handleBakeSessionAction(action: CrumbAction) {
        viewModelScope.launch {
            val state = _uiState.value
            when (action) {
                is CrumbAction.StartActiveBake -> {
                    val session =
                        container.repository.startBakeSession(
                            formula = state.activeFormula,
                            targetTotalWeightG = state.breakdown.totalDoughWeightG,
                            ambientTempC = state.ddtInput.ambientTempC,
                        )
                    if (state.preferences.notificationsEnabled) {
                        BakeTimerNotificationManager.postActiveStageNotification(container.appContext, session)
                    }
                    _uiState.update {
                        it.copy(
                            activeTab = CrumbTab.BAKE,
                            activeBakeSubTab = BakeSubTab.TIMER,
                            statusMessage =
                            container.appContext.localizedString(
                                R.string.status_started_bake,
                                session.formulaName,
                            ),
                        )
                    }
                }
                is CrumbAction.MarkFoldDone -> {
                    val updated = container.repository.markCurrentStageDone()
                    if (updated != null && state.preferences.notificationsEnabled) {
                        BakeTimerNotificationManager.postActiveStageNotification(container.appContext, updated)
                    }
                }
                is CrumbAction.SnoozeFold15Min -> {
                    val updated = container.repository.snoozeActiveStageMinutes(15)
                    if (updated != null && state.preferences.notificationsEnabled) {
                        BakeTimerNotificationManager.postActiveStageNotification(container.appContext, updated)
                    }
                    _uiState.update {
                        it.copy(statusMessage = container.appContext.localizedString(R.string.status_extended_fold))
                    }
                }
                is CrumbAction.TogglePauseBake -> container.repository.togglePauseActiveBake()
                is CrumbAction.ClearActiveBake -> {
                    container.repository.clearActiveBake()
                    BakeTimerNotificationManager.cancel(container.appContext)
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
                    container.journalRepository.addStarterFeedLog(log)
                    _uiState.update {
                        it.copy(
                            statusMessage =
                            container.appContext.localizedString(
                                R.string.status_logged_starter,
                                action.ratio.label,
                            ),
                        )
                    }
                }
                else -> Unit
            }
            runCatching { ActiveBakeGlanceWidget().updateAll(container.appContext) }
        }
    }

    private fun handlePersistenceAndSettings(action: CrumbAction) {
        viewModelScope.launch {
            when (action) {
                is CrumbAction.SaveCustomFormula -> {
                    val custom = CrumbActionReducer.buildCustomFormula(_uiState.value, action)
                    container.repository.saveFormula(custom)
                    _uiState.update {
                        it.copy(
                            statusMessage =
                            container.appContext.localizedString(R.string.status_saved_formula, custom.name),
                        )
                    }
                }
                is CrumbAction.ToggleFavorite ->
                    container.repository.toggleFavorite(action.formulaId, action.favorite)
                is CrumbAction.DeleteCustomFormula ->
                    container.repository.deleteCustomFormula(action.formulaId)
                is CrumbAction.ImportRecipePackJson -> {
                    val trimmed = action.rawJson.trim()
                    if (trimmed.length > MAX_IMPORT_CHARS) {
                        _uiState.update {
                            it.copy(
                                statusMessage =
                                container.appContext.localizedString(
                                    R.string.status_import_failed,
                                    container.appContext.localizedString(R.string.status_import_too_large),
                                ),
                            )
                        }
                    } else {
                        withContext(Dispatchers.Default) { RecipePackCodec.decodePack(trimmed) }
                            .onSuccess { pack ->
                                val count = container.repository.importFormulas(pack.formulas)
                                _uiState.update {
                                    it.copy(
                                        statusMessage =
                                        container.appContext.localizedString(R.string.status_imported_formulas, count),
                                    )
                                }
                            }.onFailure { err ->
                                _uiState.update {
                                    it.copy(
                                        statusMessage =
                                        container.appContext.localizedString(
                                            R.string.status_import_failed,
                                            err.message.orEmpty(),
                                        ),
                                    )
                                }
                            }
                    }
                }
                is CrumbAction.AddJournalEntry -> {
                    val entry =
                        withContext(Dispatchers.Default) {
                            CrumbActionReducer.buildJournalEntry(_uiState.value, action)
                        }
                    container.journalRepository.addJournalEntry(entry)
                    _uiState.update {
                        it.copy(statusMessage = container.appContext.localizedString(R.string.status_added_journal))
                    }
                }
                is CrumbAction.DeleteJournalEntry -> container.journalRepository.deleteJournalEntry(action.id)
                is CrumbAction.RunCrumbDiagnosis -> runDiagnosis()
                else ->
                    applySettingsAction(container, action) { msg ->
                        _uiState.update { it.copy(statusMessage = msg) }
                    }
            }
        }
    }

    private suspend fun runDiagnosis() {
        val state = _uiState.value
        if (!state.isPro) {
            _uiState.update { it.copy(showSubscriptionScreen = true) }
            return
        }
        _uiState.update { it.copy(isDiagnosing = true) }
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
        val report = container.aiAdvisorRepository.diagnose(request)
        _uiState.update { it.copy(diagnosticReport = report, isDiagnosing = false) }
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
                        container.appContext.localizedString(R.string.status_exported_pdf)
                    }
                    "png" -> {
                        val file =
                            RecipeCardExporter.exportPngCard(
                                context,
                                state.activeFormula,
                                state.breakdown,
                                state.reversePlan,
                            )
                        RecipeCardExporter.shareFile(
                            context,
                            file,
                            "image/png",
                            "${state.activeFormula.name} PNG",
                        )
                        container.appContext.localizedString(R.string.status_exported_png)
                    }
                    else -> {
                        val file = RecipeCardExporter.exportJsonPack(context, state.formulas)
                        RecipeCardExporter.shareFile(context, file, "application/json", "CrumbRatio Recipe Pack")
                        container.appContext.localizedString(R.string.status_exported_json, state.formulas.size)
                    }
                }
            }.onSuccess { msg -> _uiState.update { it.copy(statusMessage = msg) } }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            statusMessage =
                            container.appContext.localizedString(R.string.status_export_error, err.message.orEmpty()),
                        )
                    }
                }
        }
    }

    class Factory(private val container: AppContainer, owner: SavedStateRegistryOwner, defaultArgs: Bundle? = null) :
        AbstractSavedStateViewModelFactory(owner, defaultArgs) {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(key: String, modelClass: Class<T>, handle: SavedStateHandle): T =
            CrumbRatioViewModel(container = container, savedStateHandle = handle) as T
    }

    companion object {
        private const val KEY_ACTIVE_TAB = "active_tab"
        private const val KEY_BAKE_SUBTAB = "bake_subtab"
        private const val KEY_JOURNAL_SUBTAB = "journal_subtab"
        private const val KEY_SCALING_MODE = "scaling_mode"
        private const val KEY_TOTAL_WEIGHT = "target_total_weight_g"
        private const val KEY_LOAF_COUNT = "loaf_count"
        private const val KEY_WEIGHT_PER_LOAF = "weight_per_loaf_g"
        private const val KEY_PAN_PRESET = "selected_pan_preset"
        private const val MAX_IMPORT_CHARS = 524_288
    }
}

private fun restoreSavedUiState(base: CrumbRatioUiState, handle: SavedStateHandle): CrumbRatioUiState {
    val tab = handle.get<String>(KEY_ACTIVE_TAB)?.let { runCatching { CrumbTab.valueOf(it) }.getOrNull() }
    val bakeSub = handle.get<String>(KEY_BAKE_SUBTAB)?.let { runCatching { BakeSubTab.valueOf(it) }.getOrNull() }
    val journalSub =
        handle.get<String>(KEY_JOURNAL_SUBTAB)?.let { runCatching { JournalSubTab.valueOf(it) }.getOrNull() }
    val mode = handle.get<String>(KEY_SCALING_MODE)?.let { runCatching { ScalingMode.valueOf(it) }.getOrNull() }
    val pan = handle.get<String>(KEY_PAN_PRESET)?.let { runCatching { PanPreset.valueOf(it) }.getOrNull() }
    return base.copy(
        activeTab = tab ?: base.activeTab,
        activeBakeSubTab = bakeSub ?: base.activeBakeSubTab,
        activeJournalSubTab = journalSub ?: base.activeJournalSubTab,
        scalingMode = mode ?: base.scalingMode,
        targetTotalWeightG = handle.get<Double>(KEY_TOTAL_WEIGHT) ?: base.targetTotalWeightG,
        loafCount = handle.get<Int>(KEY_LOAF_COUNT) ?: base.loafCount,
        weightPerLoafG = handle.get<Double>(KEY_WEIGHT_PER_LOAF) ?: base.weightPerLoafG,
        selectedPanPreset = pan ?: base.selectedPanPreset,
    )
}

private fun persistScalingState(handle: SavedStateHandle, state: CrumbRatioUiState) {
    handle[KEY_SCALING_MODE] = state.scalingMode.name
    handle[KEY_TOTAL_WEIGHT] = state.targetTotalWeightG
    handle[KEY_LOAF_COUNT] = state.loafCount
    handle[KEY_WEIGHT_PER_LOAF] = state.weightPerLoafG
    handle[KEY_PAN_PRESET] = state.selectedPanPreset.name
}

private const val KEY_ACTIVE_TAB = "active_tab"
private const val KEY_BAKE_SUBTAB = "bake_subtab"
private const val KEY_JOURNAL_SUBTAB = "journal_subtab"
private const val KEY_SCALING_MODE = "scaling_mode"
private const val KEY_TOTAL_WEIGHT = "target_total_weight_g"
private const val KEY_LOAF_COUNT = "loaf_count"
private const val KEY_WEIGHT_PER_LOAF = "weight_per_loaf_g"
private const val KEY_PAN_PRESET = "selected_pan_preset"

private suspend fun applySettingsAction(container: AppContainer, action: CrumbAction, onStatus: (String) -> Unit) {
    if (applyBillingAction(container, action, onStatus)) return
    when (action) {
        is CrumbAction.SetUseCelsius -> container.preferencesRepository.setUseCelsius(action.useCelsius)
        is CrumbAction.SetDynamicColor -> container.preferencesRepository.setDynamicColor(action.enabled)
        is CrumbAction.SetThemeMode -> container.preferencesRepository.setThemeMode(action.mode)
        is CrumbAction.SetNotificationsEnabled ->
            container.preferencesRepository.setNotificationsEnabled(action.enabled)
        is CrumbAction.SetHapticsEnabled -> container.preferencesRepository.setHapticsEnabled(action.enabled)
        is CrumbAction.DismissOnboarding -> container.preferencesRepository.setOnboardingDismissed(true)
        else -> Unit
    }
}

private suspend fun applyBillingAction(
    container: AppContainer,
    action: CrumbAction,
    onStatus: (String) -> Unit,
): Boolean = when (action) {
    is CrumbAction.RefreshEntitlements -> {
        if (container.entitlementRepository.isBillingLive) {
            container.entitlementRepository.refreshEntitlements()
        }
        true
    }
    is CrumbAction.PurchaseSubscription -> {
        container.entitlementRepository
            .launchSubscriptionPurchase(action.activity, action.plan)
            .onSuccess(onStatus)
            .onFailure { err ->
                onStatus(err.message ?: container.appContext.localizedString(R.string.status_generic_error))
            }
        true
    }
    is CrumbAction.RestorePurchases -> {
        container.entitlementRepository.refreshEntitlements()
        val activeTier = container.entitlementRepository.tier.value
        onStatus(
            if (activeTier == io.appfactory.crumbratio.platform.AppTier.PRO) {
                container.appContext.localizedString(R.string.status_pro_restored)
            } else {
                container.appContext.localizedString(R.string.status_no_prior_pro)
            },
        )
        true
    }
    is CrumbAction.SetPreviewTier -> {
        if (!container.entitlementRepository.isBillingLive || io.appfactory.crumbratio.BuildConfig.DEBUG) {
            container.entitlementRepository.setPreviewTier(action.tier)
            onStatus(container.appContext.localizedString(R.string.status_switched_tier, action.tier.name))
        }
        true
    }
    else -> false
}
