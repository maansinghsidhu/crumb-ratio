package io.appfactory.crumbratio.ui

import io.appfactory.crumbratio.domain.backup.RecipePackCodec
import io.appfactory.crumbratio.domain.engine.BakersPercentageEngine
import io.appfactory.crumbratio.domain.engine.DdtCalculatorEngine
import io.appfactory.crumbratio.domain.engine.FermentationScheduleEngine
import io.appfactory.crumbratio.domain.engine.ScaleRequest
import io.appfactory.crumbratio.domain.model.BakeJournalEntry
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.FlourIngredient
import io.appfactory.crumbratio.domain.model.PrefermentType
import java.util.UUID

/**
 * Pure synchronous state reducers extracted from [CrumbRatioViewModel] to keep
 * complexity low and make state transitions straightforward to test.
 */
internal object CrumbActionReducer {
    fun recalculate(state: CrumbRatioUiState): CrumbRatioUiState {
        val breakdown =
            BakersPercentageEngine.calculate(
                formula = state.activeFormula,
                request =
                    ScaleRequest(
                        scalingMode = state.scalingMode,
                        targetTotalWeightG = state.targetTotalWeightG,
                        loafCount = state.loafCount,
                        weightPerLoafG = state.weightPerLoafG,
                        panPreset = state.selectedPanPreset,
                    ),
            )
        return state.copy(breakdown = breakdown)
    }

    fun reduceScaling(
        state: CrumbRatioUiState,
        action: CrumbAction,
    ): CrumbRatioUiState =
        when (action) {
            is CrumbAction.SetScalingMode -> recalculate(state.copy(scalingMode = action.mode))
            is CrumbAction.AdjustTotalWeight -> {
                val nextWeight = (state.targetTotalWeightG + action.deltaG).coerceIn(200.0, 20000.0)
                recalculate(state.copy(targetTotalWeightG = nextWeight))
            }
            is CrumbAction.SetTotalWeight -> {
                recalculate(state.copy(targetTotalWeightG = action.weightG.coerceIn(200.0, 20000.0)))
            }
            is CrumbAction.AdjustLoafCount -> {
                recalculate(state.copy(loafCount = (state.loafCount + action.delta).coerceIn(1, 24)))
            }
            is CrumbAction.AdjustWeightPerLoaf -> {
                val nextPer = (state.weightPerLoafG + action.deltaG).coerceIn(100.0, 3000.0)
                recalculate(state.copy(weightPerLoafG = nextPer))
            }
            is CrumbAction.SelectPanPreset -> recalculate(state.copy(selectedPanPreset = action.preset))
            else -> reduceFormulaComposition(state, action)
        }

    private fun reduceFormulaComposition(
        state: CrumbRatioUiState,
        action: CrumbAction,
    ): CrumbRatioUiState {
        val updated: BreadFormula =
            when (action) {
                is CrumbAction.AdjustHydration ->
                    state.activeFormula.copy(
                        waterPercent = (state.activeFormula.waterPercent + action.deltaPercent).coerceIn(45.0, 110.0),
                    )
                is CrumbAction.AdjustSalt -> {
                    val salt = (state.activeFormula.saltPercent + action.deltaPercent).coerceIn(0.0, 4.0)
                    state.activeFormula.copy(saltPercent = BakersPercentageEngine.round1(salt))
                }
                is CrumbAction.SetPrefermentType -> {
                    val share = if (action.type == PrefermentType.NONE) 0.0 else 12.0
                    state.activeFormula.copy(
                        preferment =
                            state.activeFormula.preferment.copy(
                                type = action.type,
                                flourPercentOfTotal = share,
                                hydrationPercent = action.type.defaultHydrationPercent,
                            ),
                    )
                }
                is CrumbAction.AdjustPrefermentPercent -> {
                    val raw = state.activeFormula.preferment.flourPercentOfTotal + action.deltaPercent
                    val pct = raw.coerceIn(2.0, 45.0)
                    val pref = state.activeFormula.preferment.copy(flourPercentOfTotal = pct)
                    state.activeFormula.copy(preferment = pref)
                }
                is CrumbAction.AdjustFlourShare -> reduceFlourShare(state.activeFormula, action)
                is CrumbAction.AddFlourToBlend -> {
                    val added =
                        FlourIngredient(
                            id = "fl-${UUID.randomUUID().toString().take(6)}",
                            name = action.name.ifBlank { action.flourType.displayName },
                            flourType = action.flourType,
                            percentage = action.percentage.coerceIn(5.0, 100.0),
                        )
                    state.activeFormula.copy(flours = state.activeFormula.flours + added)
                }
                is CrumbAction.RemoveFlourFromBlend -> {
                    if (state.activeFormula.flours.size <= 1) {
                        state.activeFormula
                    } else {
                        val remaining = state.activeFormula.flours.filterNot { it.id == action.flourId }
                        state.activeFormula.copy(flours = remaining)
                    }
                }
                else -> return state
            }
        return recalculate(state.copy(activeFormula = updated))
    }

    private fun reduceFlourShare(
        formula: BreadFormula,
        action: CrumbAction.AdjustFlourShare,
    ): BreadFormula {
        val updated =
            formula.flours.map { flour ->
                if (flour.id == action.flourId) {
                    flour.copy(percentage = (flour.percentage + action.deltaPercent).coerceIn(5.0, 100.0))
                } else {
                    flour
                }
            }
        return formula.copy(flours = updated)
    }

    fun reduceBakeMath(
        state: CrumbRatioUiState,
        action: CrumbAction,
    ): CrumbRatioUiState =
        when (action) {
            is CrumbAction.UpdateDdt -> {
                val next = action.transform(state.ddtInput)
                state.copy(ddtInput = next, ddtResult = DdtCalculatorEngine.calculate(next))
            }
            is CrumbAction.ApplyMixerPreset -> {
                val next = state.ddtInput.copy(frictionFactorC = action.preset.frictionC)
                state.copy(ddtInput = next, ddtResult = DdtCalculatorEngine.calculate(next))
            }
            is CrumbAction.UpdateReverseSchedule -> {
                val next = action.transform(state.reverseInput)
                val plan = FermentationScheduleEngine.computeReverseSchedule(next)
                val est =
                    FermentationScheduleEngine.estimateFermentationRate(
                        ambientTempC = next.ambientTempC,
                        inoculationPercent = next.inoculationPercent,
                        starterRatio = next.starterRatio,
                    )
                state.copy(reverseInput = next, reversePlan = plan, fermentationEstimate = est)
            }
            is CrumbAction.SetSearchQuery -> state.copy(formulaSearchQuery = action.query)
            is CrumbAction.SetCategoryFilter -> state.copy(selectedCategory = action.category)
            is CrumbAction.SetCompareFormulas ->
                state.copy(compareFormulaIdA = action.idA, compareFormulaIdB = action.idB)
            is CrumbAction.SelectSymptom -> state.copy(selectedSymptom = action.symptom)
            is CrumbAction.AdjustDiagnosticBulkHours -> {
                val raw = (state.diagnosticBulkHours + action.deltaHours).coerceIn(1.0, 18.0)
                state.copy(diagnosticBulkHours = BakersPercentageEngine.round1(raw))
            }
            is CrumbAction.SetDiagnosticNotes -> state.copy(diagnosticNotes = action.notes)
            else -> state
        }

    fun buildCustomFormula(
        state: CrumbRatioUiState,
        action: CrumbAction.SaveCustomFormula,
    ): BreadFormula {
        val base = state.activeFormula
        return base.copy(
            id = "custom-${UUID.randomUUID().toString().take(8)}",
            name = action.name.trim().ifBlank { "Custom ${base.name}" },
            category = action.category,
            description = action.description.trim().ifBlank { "Custom saved artisan formula." },
            defaultTotalWeightG = state.breakdown.totalDoughWeightG,
            defaultLoafCount = state.breakdown.loafCount,
            isBundled = false,
            isFavorite = true,
            createdAtMs = System.currentTimeMillis(),
        )
    }

    fun buildJournalEntry(
        state: CrumbRatioUiState,
        action: CrumbAction.AddJournalEntry,
    ): BakeJournalEntry =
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
}
