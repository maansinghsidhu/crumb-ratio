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

/**
 * Pure-Kotlin Baker's Percentage & True Total-Hydration Engine.
 *
 * Decomposes multi-flour blends + levain/poolish/biga preferments so that total flour always
 * equals 100%, and true hydration accounts for water inside both the direct mix and preferment.
 */
object BakersPercentageEngine {
    private const val MIN_DOUGH_WEIGHT_G = 100.0
    private const val MAX_DOUGH_WEIGHT_G = 50000.0

    fun calculate(
        formula: BreadFormula,
        scalingMode: ScalingMode = ScalingMode.TOTAL_WEIGHT,
        targetTotalWeightG: Double = formula.defaultTotalWeightG,
        loafCount: Int = formula.defaultLoafCount,
        weightPerLoafG: Double = formula.defaultTotalWeightG / max(1, formula.defaultLoafCount),
        panPreset: PanPreset = PanPreset.BANNETON_9_ROUND,
    ): ScaledFormulaBreakdown {
        val safeLoafCount = loafCount.coerceIn(1, 48)
        val rawTotalTargetG =
            when (scalingMode) {
                ScalingMode.TOTAL_WEIGHT -> targetTotalWeightG
                ScalingMode.LOAF_COUNT -> safeLoafCount * weightPerLoafG
                ScalingMode.PAN_BANNETON -> safeLoafCount * panPreset.targetDoughG
            }
        val clampedTotalWeightG = rawTotalTargetG.coerceIn(MIN_DOUGH_WEIGHT_G, MAX_DOUGH_WEIGHT_G)

        val normalizedFlours = normalizeFlours(formula)
        val inclusionsPercent = formula.inclusions.sumOf { it.percentage.coerceAtLeast(0.0) }
        val safeWaterPercent = formula.waterPercent.coerceIn(35.0, 125.0)
        val safeSaltPercent = formula.saltPercent.coerceIn(0.0, 5.0)
        val safeYeastPercent = formula.instantYeastPercent.coerceIn(0.0, 5.0)
        val safeFatPercent = formula.oilButterPercent.coerceIn(0.0, 60.0)
        val safeSweetenerPercent = formula.sugarHoneyPercent.coerceIn(0.0, 40.0)

        // Total Baker's % = 100% total flour + water% + salt% + yeast% + fat% + sweetener% + inclusions%
        // Preferment flour & water are subsets of the 100% total flour and total water% so true hydration is exact.
        val totalBakerPercent =
            100.0 + safeWaterPercent + safeSaltPercent + safeYeastPercent +
                safeFatPercent + safeSweetenerPercent + inclusionsPercent

        val totalFlourG = clampedTotalWeightG * (100.0 / totalBakerPercent)
        val totalWaterG = totalFlourG * (safeWaterPercent / 100.0)

        val hasPreferment =
            formula.preferment.type != PrefermentType.NONE &&
                formula.preferment.flourPercentOfTotal > 0.0
        val prefFlourShare =
            if (hasPreferment) {
                formula.preferment.flourPercentOfTotal.coerceIn(1.0, 50.0)
            } else {
                0.0
            }
        val prefHydration = formula.preferment.hydrationPercent.coerceIn(45.0, 150.0)
        val prefermentFlourG = totalFlourG * (prefFlourShare / 100.0)
        val rawPrefermentWaterG = prefermentFlourG * (prefHydration / 100.0)
        val prefermentWaterG = rawPrefermentWaterG.coerceAtMost(totalWaterG)
        val prefermentTotalG = prefermentFlourG + prefermentWaterG

        val directFlourG = (totalFlourG - prefermentFlourG).coerceAtLeast(0.0)
        val directWaterG = (totalWaterG - prefermentWaterG).coerceAtLeast(0.0)

        val saltG = totalFlourG * (safeSaltPercent / 100.0)
        val yeastG = totalFlourG * (safeYeastPercent / 100.0)
        val fatG = totalFlourG * (safeFatPercent / 100.0)
        val sweetenerG = totalFlourG * (safeSweetenerPercent / 100.0)
        val inclusionsG = totalFlourG * (inclusionsPercent / 100.0)

        val trueHydrationPercent =
            if (totalFlourG > 0.0) (totalWaterG / totalFlourG) * 100.0 else 0.0
        val effectivePrefermentPercent =
            if (totalFlourG > 0.0) (prefermentTotalG / totalFlourG) * 100.0 else 0.0

        val wholeGrainPercent =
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
                    grams = round1(totalFlourG * (sharePct / 100.0)),
                )
            }

        val rows =
            buildTableRows(
                formula = formula,
                flourSlices = flourSlices,
                directFlourG = directFlourG,
                directWaterG = directWaterG,
                totalFlourG = totalFlourG,
                prefermentFlourG = prefermentFlourG,
                prefermentWaterG = prefermentWaterG,
                prefermentTotalG = prefermentTotalG,
                saltG = saltG,
                yeastG = yeastG,
                fatG = fatG,
                sweetenerG = sweetenerG,
            )

        return ScaledFormulaBreakdown(
            totalDoughWeightG = round1(clampedTotalWeightG),
            loafCount = safeLoafCount,
            weightPerLoafG = round1(clampedTotalWeightG / safeLoafCount),
            totalFlourG = round1(totalFlourG),
            directFlourG = round1(directFlourG),
            prefermentFlourG = round1(prefermentFlourG),
            totalWaterG = round1(totalWaterG),
            directWaterG = round1(directWaterG),
            prefermentWaterG = round1(prefermentWaterG),
            prefermentTotalG = round1(prefermentTotalG),
            saltG = round1(saltG),
            yeastG = round1(yeastG),
            fatG = round1(fatG),
            sweetenerG = round1(sweetenerG),
            inclusionsG = round1(inclusionsG),
            trueHydrationPercent = round1(trueHydrationPercent),
            wholeGrainPercent = round1(wholeGrainPercent),
            effectivePrefermentPercent = round1(effectivePrefermentPercent),
            totalBakerPercent = round1(totalBakerPercent),
            flourSlices = flourSlices,
            rows = rows,
        )
    }

    private fun normalizeFlours(formula: BreadFormula): List<Triple<String, FlourType, Double>> {
        val valid = formula.flours.filter { it.percentage > 0.0 }
        if (valid.isEmpty()) {
            return listOf(Triple("Bread Flour", FlourType.BREAD, 100.0))
        }
        val sum = valid.sumOf { it.percentage }
        return valid.map { flour ->
            Triple(flour.name, flour.flourType, (flour.percentage / sum) * 100.0)
        }
    }

    private fun buildTableRows(
        formula: BreadFormula,
        flourSlices: List<FlourWheelSlice>,
        directFlourG: Double,
        directWaterG: Double,
        totalFlourG: Double,
        prefermentFlourG: Double,
        prefermentWaterG: Double,
        prefermentTotalG: Double,
        saltG: Double,
        yeastG: Double,
        fatG: Double,
        sweetenerG: Double,
    ): List<IngredientTableRow> {
        val rows = mutableListOf<IngredientTableRow>()
        val directRatio = if (totalFlourG > 0.0) directFlourG / totalFlourG else 1.0

        flourSlices.forEach { slice ->
            val directSliceG = round1(slice.grams * directRatio)
            val pct = if (totalFlourG > 0.0) round1((directSliceG / totalFlourG) * 100.0) else 0.0
            rows += IngredientTableRow(slice.name, "Main Dough", directSliceG, pct)
        }

        val directWaterPct = if (totalFlourG > 0.0) round1((directWaterG / totalFlourG) * 100.0) else 0.0
        rows += IngredientTableRow("Water (Direct Mix)", "Main Dough", round1(directWaterG), directWaterPct)

        if (prefermentTotalG > 0.0) {
            val prefLabel =
                "${formula.preferment.type.displayName} (${round1(formula.preferment.hydrationPercent)}% hyd)"
            val prefPct = if (totalFlourG > 0.0) round1((prefermentTotalG / totalFlourG) * 100.0) else 0.0
            rows += IngredientTableRow(prefLabel, "Preferment", round1(prefermentTotalG), prefPct)
            rows +=
                IngredientTableRow(
                    "  ↳ Preferment Flour",
                    "Preferment",
                    round1(prefermentFlourG),
                    if (totalFlourG > 0.0) round1((prefermentFlourG / totalFlourG) * 100.0) else 0.0,
                )
            rows +=
                IngredientTableRow(
                    "  ↳ Preferment Water",
                    "Preferment",
                    round1(prefermentWaterG),
                    if (totalFlourG > 0.0) round1((prefermentWaterG / totalFlourG) * 100.0) else 0.0,
                )
        }

        if (saltG > 0.0) {
            rows +=
                IngredientTableRow(
                    "Fine Sea Salt",
                    "Seasoning & Enrichments",
                    round1(saltG),
                    round1(formula.saltPercent),
                )
        }
        if (yeastG > 0.0) {
            rows +=
                IngredientTableRow(
                    "Instant Yeast",
                    "Seasoning & Enrichments",
                    round1(yeastG),
                    round1(formula.instantYeastPercent),
                )
        }
        if (fatG > 0.0) {
            rows +=
                IngredientTableRow(
                    "Olive Oil / Butter",
                    "Seasoning & Enrichments",
                    round1(fatG),
                    round1(formula.oilButterPercent),
                )
        }
        if (sweetenerG > 0.0) {
            rows +=
                IngredientTableRow(
                    "Honey / Sugar",
                    "Seasoning & Enrichments",
                    round1(sweetenerG),
                    round1(formula.sugarHoneyPercent),
                )
        }

        formula.inclusions.filter { it.percentage > 0.0 }.forEach { inclusion ->
            val grams = round1(totalFlourG * (inclusion.percentage / 100.0))
            rows += IngredientTableRow(inclusion.name, "Inclusions", grams, round1(inclusion.percentage))
        }

        return rows
    }

    fun round1(value: Double): Double = round(value * 10.0) / 10.0
}
