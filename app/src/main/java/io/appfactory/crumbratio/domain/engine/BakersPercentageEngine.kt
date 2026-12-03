package io.appfactory.crumbratio.domain.engine

import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.FlourType
import io.appfactory.crumbratio.domain.model.FlourWheelSlice
import io.appfactory.crumbratio.domain.model.IngredientTableRow
import io.appfactory.crumbratio.domain.model.PanPreset
import io.appfactory.crumbratio.domain.model.PrefermentType
import io.appfactory.crumbratio.domain.model.ScaledFormulaBreakdown
import io.appfactory.crumbratio.domain.model.ScalingMode
import kotlin.math.max
import kotlin.math.round

data class ScaleRequest(
    val scalingMode: ScalingMode = ScalingMode.TOTAL_WEIGHT,
    val targetTotalWeightG: Double = 900.0,
    val loafCount: Int = 1,
    val weightPerLoafG: Double = 900.0,
    val panPreset: PanPreset = PanPreset.BANNETON_9_ROUND,
)

private data class ComputedWeights(
    val totalFlourG: Double,
    val directFlourG: Double,
    val prefermentFlourG: Double,
    val totalWaterG: Double,
    val directWaterG: Double,
    val prefermentWaterG: Double,
    val prefermentTotalG: Double,
    val saltG: Double,
    val yeastG: Double,
    val fatG: Double,
    val sweetenerG: Double,
    val inclusionsG: Double,
    val totalBakerPercent: Double,
)

/**
 * Pure-Kotlin Baker's Percentage & True Total-Hydration Engine.
 */
object BakersPercentageEngine {
    private const val MIN_DOUGH_WEIGHT_G = 100.0
    private const val MAX_DOUGH_WEIGHT_G = 50000.0

    fun calculate(
        formula: BreadFormula,
        request: ScaleRequest =
            ScaleRequest(
                targetTotalWeightG = formula.defaultTotalWeightG,
                loafCount = formula.defaultLoafCount,
                weightPerLoafG = formula.defaultTotalWeightG / max(1, formula.defaultLoafCount),
            ),
    ): ScaledFormulaBreakdown {
        val safeLoafCount = request.loafCount.coerceIn(1, 48)
        val rawTotalTargetG =
            when (request.scalingMode) {
                ScalingMode.TOTAL_WEIGHT -> request.targetTotalWeightG.finiteOr(900.0)
                ScalingMode.LOAF_COUNT -> safeLoafCount * request.weightPerLoafG.finiteOr(900.0)
                ScalingMode.PAN_BANNETON -> safeLoafCount * request.panPreset.targetDoughG
            }
        val clampedTotalG = rawTotalTargetG.coerceIn(MIN_DOUGH_WEIGHT_G, MAX_DOUGH_WEIGHT_G)
        val normalizedFlours = normalizeFlours(formula)
        val w = computeWeights(formula, clampedTotalG)

        val trueHydration = if (w.totalFlourG > 0.0) (w.totalWaterG / w.totalFlourG) * 100.0 else 0.0
        val effPref = if (w.totalFlourG > 0.0) (w.prefermentTotalG / w.totalFlourG) * 100.0 else 0.0
        val wholeGrainPct =
            normalizedFlours
                .filter {
                    it.second == FlourType.WHOLE_WHEAT ||
                        it.second == FlourType.RYE ||
                        it.second == FlourType.SPELT_EINKORN
                }.sumOf { it.third }

        val flourSlices =
            normalizedFlours.map { (name, type, sharePct) ->
                FlourWheelSlice(
                    name = name,
                    flourType = type,
                    sharePercent = round1(sharePct),
                    grams = round1(w.totalFlourG * (sharePct / 100.0)),
                )
            }

        return ScaledFormulaBreakdown(
            totalDoughWeightG = round1(clampedTotalG),
            loafCount = safeLoafCount,
            weightPerLoafG = round1(clampedTotalG / safeLoafCount),
            totalFlourG = round1(w.totalFlourG),
            directFlourG = round1(w.directFlourG),
            prefermentFlourG = round1(w.prefermentFlourG),
            totalWaterG = round1(w.totalWaterG),
            directWaterG = round1(w.directWaterG),
            prefermentWaterG = round1(w.prefermentWaterG),
            prefermentTotalG = round1(w.prefermentTotalG),
            saltG = round1(w.saltG),
            yeastG = round1(w.yeastG),
            fatG = round1(w.fatG),
            sweetenerG = round1(w.sweetenerG),
            inclusionsG = round1(w.inclusionsG),
            trueHydrationPercent = round1(trueHydration),
            wholeGrainPercent = round1(wholeGrainPct),
            effectivePrefermentPercent = round1(effPref),
            totalBakerPercent = round1(w.totalBakerPercent),
            flourSlices = flourSlices,
            rows = buildTableRows(formula, flourSlices, w),
        )
    }

    private fun computeWeights(formula: BreadFormula, clampedTotalG: Double): ComputedWeights {
        val inclusionsPct = formula.inclusions.sumOf { it.percentage.finiteOr(0.0).coerceAtLeast(0.0) }
        val waterPct = formula.waterPercent.finiteOr(75.0).coerceIn(35.0, 125.0)
        val saltPct = formula.saltPercent.finiteOr(2.0).coerceIn(0.0, 5.0)
        val yeastPct = formula.instantYeastPercent.finiteOr(0.0).coerceIn(0.0, 5.0)
        val fatPct = formula.oilButterPercent.finiteOr(0.0).coerceIn(0.0, 60.0)
        val sweetPct = formula.sugarHoneyPercent.finiteOr(0.0).coerceIn(0.0, 40.0)
        val totalBakerPct = 100.0 + waterPct + saltPct + yeastPct + fatPct + sweetPct + inclusionsPct

        val totalFlourG = clampedTotalG * (100.0 / totalBakerPct)
        val totalWaterG = totalFlourG * (waterPct / 100.0)
        val rawPrefFlourShare = formula.preferment.flourPercentOfTotal.finiteOr(0.0)
        val hasPref =
            formula.preferment.type != PrefermentType.NONE &&
                rawPrefFlourShare > 0.0
        val prefFlourShare = if (hasPref) rawPrefFlourShare.coerceIn(1.0, 50.0) else 0.0
        val prefHyd = formula.preferment.hydrationPercent.finiteOr(100.0).coerceIn(45.0, 150.0)
        val prefFlourG = totalFlourG * (prefFlourShare / 100.0)
        val prefWaterG = (prefFlourG * (prefHyd / 100.0)).coerceAtMost(totalWaterG)

        return ComputedWeights(
            totalFlourG = totalFlourG,
            directFlourG = (totalFlourG - prefFlourG).coerceAtLeast(0.0),
            prefermentFlourG = prefFlourG,
            totalWaterG = totalWaterG,
            directWaterG = (totalWaterG - prefWaterG).coerceAtLeast(0.0),
            prefermentWaterG = prefWaterG,
            prefermentTotalG = prefFlourG + prefWaterG,
            saltG = totalFlourG * (saltPct / 100.0),
            yeastG = totalFlourG * (yeastPct / 100.0),
            fatG = totalFlourG * (fatPct / 100.0),
            sweetenerG = totalFlourG * (sweetPct / 100.0),
            inclusionsG = totalFlourG * (inclusionsPct / 100.0),
            totalBakerPercent = totalBakerPct,
        )
    }

    private fun normalizeFlours(formula: BreadFormula): List<Triple<String, FlourType, Double>> {
        val valid = formula.flours.filter { it.percentage.isFinite() && it.percentage > 0.0 }
        if (valid.isEmpty()) return listOf(Triple("Bread Flour", FlourType.BREAD, 100.0))
        val sum = valid.sumOf { it.percentage }
        return valid.map { flour -> Triple(flour.name, flour.flourType, (flour.percentage / sum) * 100.0) }
    }

    private fun buildTableRows(
        formula: BreadFormula,
        flourSlices: List<FlourWheelSlice>,
        w: ComputedWeights,
    ): List<IngredientTableRow> {
        val rows = mutableListOf<IngredientTableRow>()
        val directRatio = if (w.totalFlourG > 0.0) w.directFlourG / w.totalFlourG else 1.0
        flourSlices.forEach { slice ->
            val directSliceG = round1(slice.grams * directRatio)
            val pct = if (w.totalFlourG > 0.0) round1((directSliceG / w.totalFlourG) * 100.0) else 0.0
            rows += IngredientTableRow(slice.name, "Main Dough", directSliceG, pct)
        }
        val directWaterPct = if (w.totalFlourG > 0.0) round1((w.directWaterG / w.totalFlourG) * 100.0) else 0.0
        rows += IngredientTableRow("Water (Direct Mix)", "Main Dough", round1(w.directWaterG), directWaterPct)

        if (w.prefermentTotalG > 0.0) {
            val prefLabel =
                "${formula.preferment.type.displayName} (${round1(formula.preferment.hydrationPercent)}% hyd)"
            val prefPct = if (w.totalFlourG > 0.0) round1((w.prefermentTotalG / w.totalFlourG) * 100.0) else 0.0
            rows += IngredientTableRow(prefLabel, "Preferment", round1(w.prefermentTotalG), prefPct)
            rows +=
                IngredientTableRow(
                    "  ↳ Preferment Flour",
                    "Preferment",
                    round1(w.prefermentFlourG),
                    if (w.totalFlourG > 0.0) round1((w.prefermentFlourG / w.totalFlourG) * 100.0) else 0.0,
                )
            rows +=
                IngredientTableRow(
                    "  ↳ Preferment Water",
                    "Preferment",
                    round1(w.prefermentWaterG),
                    if (w.totalFlourG > 0.0) round1((w.prefermentWaterG / w.totalFlourG) * 100.0) else 0.0,
                )
        }
        appendEnrichments(rows, formula, w)
        return rows
    }

    private fun appendEnrichments(rows: MutableList<IngredientTableRow>, formula: BreadFormula, w: ComputedWeights) {
        if (w.saltG > 0.0) {
            rows += IngredientTableRow("Fine Sea Salt", "Seasoning", round1(w.saltG), round1(formula.saltPercent))
        }
        if (w.yeastG > 0.0) {
            rows +=
                IngredientTableRow("Instant Yeast", "Seasoning", round1(w.yeastG), round1(formula.instantYeastPercent))
        }
        if (w.fatG > 0.0) {
            rows +=
                IngredientTableRow("Olive Oil / Butter", "Seasoning", round1(w.fatG), round1(formula.oilButterPercent))
        }
        if (w.sweetenerG > 0.0) {
            rows +=
                IngredientTableRow(
                    "Honey / Sugar",
                    "Seasoning",
                    round1(w.sweetenerG),
                    round1(formula.sugarHoneyPercent),
                )
        }
        formula.inclusions.filter { it.percentage > 0.0 }.forEach { inclusion ->
            val grams = round1(w.totalFlourG * (inclusion.percentage / 100.0))
            rows += IngredientTableRow(inclusion.name, "Inclusions", grams, round1(inclusion.percentage))
        }
    }

    fun round1(value: Double): Double = if (value.isFinite()) round(value * 10.0) / 10.0 else 0.0

    private fun Double.finiteOr(fallback: Double): Double = if (isFinite()) this else fallback
}
