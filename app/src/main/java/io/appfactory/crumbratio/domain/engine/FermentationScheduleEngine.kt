package io.appfactory.crumbratio.domain.engine

import io.appfactory.crumbratio.domain.model.BakeStage
import io.appfactory.crumbratio.domain.model.BakeStageStatus
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.FermentationEstimate
import io.appfactory.crumbratio.domain.model.ReverseScheduleInput
import io.appfactory.crumbratio.domain.model.ReverseSchedulePlan
import io.appfactory.crumbratio.domain.model.ReverseScheduleStep
import io.appfactory.crumbratio.domain.model.StarterRatioPreset
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.roundToInt

/**
 * Fermentation Kinetics, Stretch-and-Fold Stage Builder, and Reverse-Time Bake Planner.
 */
object FermentationScheduleEngine {
    private const val REFERENCE_TEMP_C = 24.0
    private const val MINUTES_PER_DAY = 1440

    /**
     * Q10-inspired fermentation speed multiplier relative to 24°C.
     * Wild yeast + LAB activity roughly doubles every 8°C rise within 14°C–32°C.
     */
    fun estimateFermentationRate(
        ambientTempC: Double,
        inoculationPercent: Double = 20.0,
        starterRatio: StarterRatioPreset = StarterRatioPreset.ONE_TWO_TWO,
        baseBulkHoursAt24C: Double = 4.0,
    ): FermentationEstimate {
        val clampedTemp = ambientTempC.coerceIn(12.0, 34.0)
        val clampedInoc = inoculationPercent.coerceIn(5.0, 40.0)
        val tempMultiplier = 2.0.pow((clampedTemp - REFERENCE_TEMP_C) / 8.0)
        val inocFactor = (clampedInoc / 20.0).pow(0.45)
        val combinedRate = (tempMultiplier * inocFactor).coerceIn(0.25, 3.2)

        val estimatedBulkH = round1((baseBulkHoursAt24C / combinedRate).coerceIn(1.5, 16.0))
        val estimatedPeakH = round1((starterRatio.basePeakHoursAt24C / tempMultiplier).coerceIn(2.0, 18.0))

        val guidance =
            when {
                clampedTemp < 18.0 ->
                    "Cool kitchen: extend bulk fermentation and aim for 70-75% aliquot rise before shaping."
                clampedTemp <= 22.0 ->
                    "Moderate cool fermentation: balanced lactic sweetness; shape around 60-65% rise."
                clampedTemp <= 26.0 ->
                    "Sweet-spot artisan zone: vigorous fermentation; shape around 45-55% rise."
                else ->
                    "Warm kitchen: dough accelerates fast — shape early at 30-40% rise and chill promptly."
            }

        return FermentationEstimate(
            ambientTempC = round1(clampedTemp),
            rateMultiplier = round2(combinedRate),
            estimatedBulkHours = estimatedBulkH,
            estimatedStarterPeakHours = estimatedPeakH,
            guidance = guidance,
        )
    }

    fun buildBakeStages(
        formula: BreadFormula,
        ambientTempC: Double = 22.0,
    ): List<BakeStage> {
        val estimate =
            estimateFermentationRate(
                ambientTempC = ambientTempC,
                inoculationPercent = (formula.preferment.flourPercentOfTotal * 2.0).coerceIn(10.0, 35.0),
                baseBulkHoursAt24C = (formula.defaultBulkMinutes / 60.0).coerceIn(1.5, 8.0),
            )
        val totalBulkMinutes = (estimate.estimatedBulkHours * 60.0).roundToInt().coerceAtLeast(60)
        val foldCount = formula.defaultFoldCount.coerceIn(0, 6)
        val foldInterval = formula.defaultFoldIntervalMinutes.coerceIn(15, 60)

        val stages = mutableListOf<BakeStage>()
        stages +=
            BakeStage(
                id = "autolyse",
                title = "Autolyse & Hydrate",
                subtitle = "Mix flour & direct water; rest to build extensibility",
                durationMinutes = 40,
                status = BakeStageStatus.ACTIVE,
                isFoldStage = false,
            )
        stages +=
            BakeStage(
                id = "mix_salt",
                title = "Incorporate Levain & Salt",
                subtitle = "Dimple in preferment and sea salt until smooth",
                durationMinutes = 20,
                status = BakeStageStatus.PENDING,
                isFoldStage = false,
            )

        repeat(foldCount) { idx ->
            val foldNum = idx + 1
            val style = if (foldNum <= 2) "Stretch & Fold" else "Gentle Coil Fold"
            stages +=
                BakeStage(
                    id = "fold_$foldNum",
                    title = "$style #$foldNum",
                    subtitle = "4-side turn to build gluten strength without tearing",
                    durationMinutes = foldInterval,
                    status = BakeStageStatus.PENDING,
                    isFoldStage = true,
                )
        }

        val foldTimeUsed = foldCount * foldInterval
        val remainingBulk = (totalBulkMinutes - foldTimeUsed).coerceAtLeast(30)
        stages +=
            BakeStage(
                id = "bulk_finish",
                title = "Bulk Rest & Preshape",
                subtitle = "Rest until domed, jiggly & aerated (${round1(ambientTempC)}°C)",
                durationMinutes = remainingBulk,
                status = BakeStageStatus.PENDING,
                isFoldStage = false,
            )
        stages +=
            BakeStage(
                id = "shape_retard",
                title = "Final Shape & Cold Retard",
                subtitle = "Stitch into banneton; chill ${formula.defaultColdRetardHours}h at 4°C",
                durationMinutes = (formula.defaultColdRetardHours * 60).coerceAtLeast(60),
                status = BakeStageStatus.PENDING,
                isFoldStage = false,
            )
        stages +=
            BakeStage(
                id = "bake",
                title = "Score & Bake (${formula.bakeTempC}°C)",
                subtitle = "20 min covered with steam, then 20-25 min uncovered to mahogany",
                durationMinutes = 45,
                status = BakeStageStatus.PENDING,
                isFoldStage = false,
            )
        return stages
    }

    private data class ScheduleBlock(
        val title: String,
        val detail: String,
        val durationMinutes: Int,
    )

    /**
     * Reverse-Time Bake Planner (PRO): works backward from desired oven-out clock time.
     */
    fun computeReverseSchedule(input: ReverseScheduleInput): ReverseSchedulePlan {
        val estimate =
            estimateFermentationRate(
                ambientTempC = input.ambientTempC,
                inoculationPercent = input.inoculationPercent,
                starterRatio = input.starterRatio,
            )
        val bulkMinutes = (estimate.estimatedBulkHours * 60.0).roundToInt().coerceAtLeast(90)
        val blocks = buildReverseBlocks(input, estimate, bulkMinutes)

        val targetMinuteOnDay0 = input.ovenOutHour.coerceIn(0, 23) * 60 + input.ovenOutMinute.coerceIn(0, 59)
        val totalLeadMinutes = blocks.sumOf { it.durationMinutes }
        var cursorMinute = targetMinuteOnDay0 - totalLeadMinutes

        val steps = mutableListOf<ReverseScheduleStep>()
        blocks.forEach { block ->
            val (dayOffset, hour, minute) = decomposeClockMinute(cursorMinute)
            steps +=
                ReverseScheduleStep(
                    title = block.title,
                    detail = block.detail,
                    dayOffset = dayOffset,
                    hourOfDay = hour,
                    minuteOfHour = minute,
                    durationMinutes = block.durationMinutes,
                )
            cursorMinute += block.durationMinutes
        }

        val (outDay, outH, outM) = decomposeClockMinute(targetMinuteOnDay0)
        steps +=
            ReverseScheduleStep(
                title = "Bread Out of Oven",
                detail = "Cool on wire rack at least 60 min before slicing",
                dayOffset = outDay,
                hourOfDay = outH,
                minuteOfHour = outM,
                durationMinutes = 0,
            )

        return ReverseSchedulePlan(
            formulaName = input.formulaName,
            steps = steps,
            totalLeadHours = round1(totalLeadMinutes / 60.0),
            estimatedBulkMinutes = bulkMinutes,
            estimatedStarterPeakHours = estimate.estimatedStarterPeakHours,
        )
    }

    private fun buildReverseBlocks(
        input: ReverseScheduleInput,
        estimate: FermentationEstimate,
        bulkMinutes: Int,
    ): List<ScheduleBlock> {
        val starterMinutes = (estimate.estimatedStarterPeakHours * 60.0).roundToInt().coerceAtLeast(120)
        val coldRetardMinutes = input.coldRetardHours.coerceIn(0, 48) * 60
        val foldCount = input.foldCount.coerceIn(0, 6)
        val foldInterval = input.foldIntervalMinutes.coerceIn(15, 60)
        val remainingBulkMinutes = (bulkMinutes - foldCount * foldInterval).coerceAtLeast(30)

        val blocks = mutableListOf<ScheduleBlock>()
        blocks +=
            ScheduleBlock(
                title = "Feed Starter (${input.starterRatio.label})",
                detail =
                    "Build active levain (~${estimate.estimatedStarterPeakHours}h to peak " +
                        "at ${round1(input.ambientTempC)}°C)",
                durationMinutes = starterMinutes,
            )
        if (input.autolyseMinutes > 0) {
            blocks +=
                ScheduleBlock(
                    title = "Autolyse Flour & Water",
                    detail = "Hydrate flour blend before adding levain",
                    durationMinutes = input.autolyseMinutes,
                )
        }
        blocks += ScheduleBlock("Mix Levain & Salt", "Target DDT water temp & incorporate evenly", 20)
        repeat(foldCount) { index ->
            val n = index + 1
            blocks +=
                ScheduleBlock(
                    title = if (n <= 2) "Stretch & Fold #$n" else "Coil Fold #$n",
                    detail = "Strengthen dough structure (${foldInterval}m interval)",
                    durationMinutes = foldInterval,
                )
        }
        blocks +=
            ScheduleBlock(
                title = "Finish Bulk & Shape",
                detail = "Wait for aerated dome, preshape & stitch into banneton",
                durationMinutes = remainingBulkMinutes,
            )
        if (coldRetardMinutes > 0) {
            blocks +=
                ScheduleBlock(
                    title = "Cold Retard (4°C Fridge)",
                    detail = "Develop blistered crust & complex organic acids (${input.coldRetardHours}h)",
                    durationMinutes = coldRetardMinutes,
                )
        }
        blocks +=
            ScheduleBlock(
                title = "Preheat Dutch Oven & Bake",
                detail = "Preheat 30m, score cold dough, bake covered + uncovered",
                durationMinutes = input.preheatAndBakeMinutes.coerceIn(30, 120),
            )
        return blocks
    }

    fun formatStepTime(step: ReverseScheduleStep): String {
        val dayPrefix =
            when (step.dayOffset) {
                0 -> "Bake Day"
                -1 -> "Day -1"
                else -> "Day ${step.dayOffset}"
            }
        val hour12 =
            when {
                step.hourOfDay == 0 -> 12
                step.hourOfDay > 12 -> step.hourOfDay - 12
                else -> step.hourOfDay
            }
        val amPm = if (step.hourOfDay < 12) "AM" else "PM"
        val minStr = step.minuteOfHour.toString().padStart(2, '0')
        return "$dayPrefix · $hour12:$minStr $amPm"
    }

    private fun decomposeClockMinute(absoluteMinute: Int): Triple<Int, Int, Int> {
        val dayOffset = Math.floorDiv(absoluteMinute, MINUTES_PER_DAY)
        val minuteInDay = Math.floorMod(absoluteMinute, MINUTES_PER_DAY)
        return Triple(dayOffset, minuteInDay / 60, minuteInDay % 60)
    }

    private fun round1(value: Double): Double = round(value * 10.0) / 10.0

    private fun round2(value: Double): Double = round(value * 100.0) / 100.0
}
