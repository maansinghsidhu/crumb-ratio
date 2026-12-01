package io.appfactory.crumbratio.domain.engine

import io.appfactory.crumbratio.domain.model.CrumbDiagnosticReport
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticRequest
import io.appfactory.crumbratio.domain.model.CrumbSymptom
import kotlin.math.roundToInt

/**
 * 100% offline, deterministic Artisan Sourdough & Crumb Diagnostic Engine.
 * Used directly by the FOSS flavor and as the zero-latency fallback in the Play flavor
 * when Firebase AI Logic / Gemini is offline or unprovisioned.
 */
object CrumbHeuristicAdvisorEngine {
    fun diagnose(
        request: CrumbDiagnosticRequest,
        engineSource: String = "Offline Artisan Heuristic Engine",
    ): CrumbDiagnosticReport {
        val hyd = request.trueHydrationPercent.roundToInt()
        val wg = request.wholeGrainPercent.roundToInt()
        val temp = request.ambientTempC
        val bulk = request.bulkHours

        return when (request.symptom) {
            CrumbSymptom.GUMMY_CRUMB -> diagnoseGummy(request, engineSource, hyd, temp, bulk)
            CrumbSymptom.DENSE_FLAT -> diagnoseDenseFlat(request, engineSource, wg, temp, bulk)
            CrumbSymptom.FOOLS_CRUMB -> diagnoseFoolsCrumb(request, engineSource, temp, bulk)
            CrumbSymptom.OVERPROOFED_COLLAPSE -> diagnoseOverproofed(request, engineSource, hyd, temp, bulk)
            CrumbSymptom.NO_OVEN_SPRING -> diagnoseNoOvenSpring(request, engineSource, hyd, wg)
            CrumbSymptom.TOO_SOUR -> diagnoseTooSour(request, engineSource, temp, bulk)
            CrumbSymptom.STICKY_UNMANAGEABLE -> diagnoseSticky(request, engineSource, hyd, wg)
        }
    }

    private fun diagnoseGummy(
        req: CrumbDiagnosticRequest,
        source: String,
        hyd: Int,
        temp: Double,
        bulk: Double,
    ): CrumbDiagnosticReport {
        val highHyd = hyd >= 78
        val shortBulk = bulk < 4.0 && temp < 24.0
        val root =
            when {
                shortBulk ->
                    "Under-fermented starch gelatinization: ${bulk}h bulk at ${temp}°C left " +
                        "insufficient gas and enzymatic breakdown."
                highHyd ->
                    "Excess free water ($hyd% hydration) combined with cutting the loaf too " +
                        "early or under-baking the core."
                else ->
                    "Incomplete internal bake or slicing before the crumb set below 35°C."
            }
        return CrumbDiagnosticReport(
            engineSource = source,
            headline = "Moisture & Starch-Set Imbalance (${req.formulaName})",
            rootCause = root,
            immediateFixes =
                listOf(
                    "Verify internal loaf core reaches 98°C (208°F) before pulling from the oven.",
                    "Cool on an open wire rack for at least 90 minutes before slicing.",
                    "Bake the final 10 minutes with oven door cracked 2 cm to vent residual steam.",
                ),
            nextBakeAdjustments =
                listOf(
                    if (highHyd) {
                        "Drop true hydration by 4% (to ${hyd - 4}%) until gluten strength improves."
                    } else {
                        "Keep hydration at $hyd% and extend uncovered bake by 5 minutes."
                    },
                    "Extend bulk fermentation until dough rises 55-65% with domed edges.",
                ),
            confidenceLabel = "High Confidence (Rule Match)",
        )
    }

    private fun diagnoseDenseFlat(
        req: CrumbDiagnosticRequest,
        source: String,
        wg: Int,
        temp: Double,
        bulk: Double,
    ): CrumbDiagnosticReport =
        CrumbDiagnosticReport(
            engineSource = source,
            headline = "Low Gas Retention & Weak Lift (${req.formulaName})",
            rootCause =
                "Likely under-active levain or under-proofed bulk (${bulk}h at ${temp}°C) " +
                    if (wg >= 30) "amplified by $wg% bran cutting gluten strands." else "limiting oven expansion.",
            immediateFixes =
                listOf(
                    "Perform 2 consecutive peak-to-peak starter refreshments " +
                        "(${req.starterRatio.label}) before mixing.",
                    "Use the DDT calculator to target 25-26°C initial dough temperature.",
                ),
            nextBakeAdjustments =
                listOf(
                    "Wait until levain at least doubles and domes before mixing into autolyse.",
                    "Add 1 extra coil fold during the first 2 hours of bulk fermentation.",
                    if (wg >= 30) {
                        "Extend autolyse to 60 minutes so $wg% whole grain bran softens fully."
                    } else {
                        "Check aliquot jar for 60% volumetric rise before shaping."
                    },
                ),
            confidenceLabel = "High Confidence (Rule Match)",
        )

    private fun diagnoseFoolsCrumb(
        req: CrumbDiagnosticRequest,
        source: String,
        temp: Double,
        bulk: Double,
    ): CrumbDiagnosticReport =
        CrumbDiagnosticReport(
            engineSource = source,
            headline = "Classic Under-Fermentation Tunneling (${req.formulaName})",
            rootCause =
                "Large cavernous tunnels near the top crust with a dense, gummy bottom band is " +
                    "the hallmark of cutting bulk short (${bulk}h at ${temp}°C).",
            immediateFixes =
                listOf(
                    "Do not judge bulk by clock alone — track a 50-70% volumetric rise in a straight-sided tub.",
                    "Verify starter peaks in under 5 hours at 24°C before baking.",
                ),
            nextBakeAdjustments =
                listOf(
                    "Extend bulk fermentation by +60 to +90 minutes at ${temp}°C.",
                    "Warm mix water via DDT calculator so dough enters bulk at 25.5°C.",
                ),
            confidenceLabel = "Very High Confidence",
        )

    private fun diagnoseOverproofed(
        req: CrumbDiagnosticRequest,
        source: String,
        hyd: Int,
        temp: Double,
        bulk: Double,
    ): CrumbDiagnosticReport =
        CrumbDiagnosticReport(
            engineSource = source,
            headline = "Gluten Proteolysis & Gas Collapse (${req.formulaName})",
            rootCause =
                "Extended bulk (${bulk}h at ${temp}°C) and high acidity weakened the gluten " +
                    "network at $hyd% hydration, causing the loaf to spread horizontally.",
            immediateFixes =
                listOf(
                    "Score gently and shallowly (45° angle) when baking a slightly overproofed dough.",
                    "Bake straight from a 4°C fridge inside a preheated Dutch oven for immediate crust set.",
                ),
            nextBakeAdjustments =
                listOf(
                    "Cut bulk time by 25-35% (shape around 35-40% rise when ambient is ${temp}°C).",
                    "Reduce levain inoculation to 15% or lower water temperature via DDT.",
                    "Verify refrigerator shelf temperature is <= 4°C so cold retard halts yeast activity.",
                ),
            confidenceLabel = "Very High Confidence",
        )

    private fun diagnoseNoOvenSpring(
        req: CrumbDiagnosticRequest,
        source: String,
        hyd: Int,
        wg: Int,
    ): CrumbDiagnosticReport =
        CrumbDiagnosticReport(
            engineSource = source,
            headline = "Insufficient Steam or Surface Tension (${req.formulaName})",
            rootCause =
                "Crust set too early in the oven before internal CO2 expanded, or loose final " +
                    "shaping let $hyd% dough relax outward.",
            immediateFixes =
                listOf(
                    "Preheat cast-iron Dutch oven for a full 45 minutes at 250°C.",
                    "Drop 1-2 ice cubes under the parchment edge before clamping the lid for instant steam.",
                ),
            nextBakeAdjustments =
                listOf(
                    "Perform a tighter preshape bench round + 20-minute bench rest before final stitch.",
                    "Score at a shallow 30-45° angle 1 cm deep to create a clean expansion ear.",
                    if (wg >= 25) {
                        "Increase high-protein bread flour ratio slightly to support $wg% whole grain."
                    } else {
                        "Keep covered steam bake at 20 full minutes before venting."
                    },
                ),
            confidenceLabel = "High Confidence (Rule Match)",
        )

    private fun diagnoseTooSour(
        req: CrumbDiagnosticRequest,
        source: String,
        temp: Double,
        bulk: Double,
    ): CrumbDiagnosticReport =
        CrumbDiagnosticReport(
            engineSource = source,
            headline = "Excess Acetic Acid Accumulation (${req.formulaName})",
            rootCause =
                "Long cool fermentation (${bulk}h at ${temp}°C) or using a past-peak starter " +
                    "shifted lactic/acetic balance toward sharp tang.",
            immediateFixes =
                listOf(
                    "Use your levain right as it reaches peak dome (before it begins falling).",
                    "Keep cold retard between 10-12 hours instead of 24+ hours.",
                ),
            nextBakeAdjustments =
                listOf(
                    "Feed starter at a higher ratio (1:3:3 or 1:5:5) to dilute carryover acidity.",
                    "Target a warmer 26°C DDT to favor mild, creamy lactic bacteria over acetic tang.",
                ),
            confidenceLabel = "High Confidence (Rule Match)",
        )

    private fun diagnoseSticky(
        req: CrumbDiagnosticRequest,
        source: String,
        hyd: Int,
        wg: Int,
    ): CrumbDiagnosticReport =
        CrumbDiagnosticReport(
            engineSource = source,
            headline = "Hydration Exceeds Flour Absorption (${req.formulaName}, $hyd%)",
            rootCause =
                "At $hyd% hydration ($wg% whole grain), flour protein may be saturated " +
                    "before gluten has fully organized.",
            immediateFixes =
                listOf(
                    "Use wet hands (never extra dry flour) during stretch-and-folds.",
                    "Hold back 5% of total water and bassinate (add slowly) only if the dough feels tight.",
                ),
            nextBakeAdjustments =
                listOf(
                    "Lower true hydration to ${(hyd - 5).coerceAtLeast(62)}% for effortless shaping.",
                    "Switch to a higher-protein bread flour (>= 12.5% protein) or add 10% whole wheat.",
                ),
            confidenceLabel = "Very High Confidence",
        )
}
