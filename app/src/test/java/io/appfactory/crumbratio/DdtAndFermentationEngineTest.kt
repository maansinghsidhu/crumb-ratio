package io.appfactory.crumbratio

import io.appfactory.crumbratio.domain.backup.RecipePackCodec
import io.appfactory.crumbratio.domain.catalog.BundledFormulasCatalog
import io.appfactory.crumbratio.domain.engine.CrumbHeuristicAdvisorEngine
import io.appfactory.crumbratio.domain.engine.DdtCalculatorEngine
import io.appfactory.crumbratio.domain.engine.FermentationScheduleEngine
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticRequest
import io.appfactory.crumbratio.domain.model.CrumbSymptom
import io.appfactory.crumbratio.domain.model.DdtInput
import io.appfactory.crumbratio.domain.model.ReverseScheduleInput
import io.appfactory.crumbratio.domain.model.StarterRatioPreset
import io.appfactory.crumbratio.domain.model.WaterTempStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DdtAndFermentationEngineTest {
    @Test
    fun fourFactorAndThreeFactorDdtFormulasComputeAccurateWaterTemps() {
        val withStarter =
            DdtCalculatorEngine.calculate(
                DdtInput(
                    desiredDoughTempC = 25.0,
                    ambientTempC = 22.0,
                    flourTempC = 21.0,
                    starterTempC = 23.0,
                    frictionFactorC = 1.0,
                    includeStarter = true,
                ),
            )
        assertEquals(4, withStarter.factorMultiplier)
        assertEquals(33.0, withStarter.requiredWaterTempC, 0.1)
        assertEquals(WaterTempStatus.WARM, withStarter.status)

        val directDough =
            DdtCalculatorEngine.calculate(
                DdtInput(
                    desiredDoughTempC = 25.0,
                    ambientTempC = 22.0,
                    flourTempC = 21.0,
                    starterTempC = 23.0,
                    frictionFactorC = 1.0,
                    includeStarter = false,
                ),
            )
        assertEquals(3, directDough.factorMultiplier)
        assertEquals(31.0, directDough.requiredWaterTempC, 0.1)
        assertEquals(WaterTempStatus.WARM, directDough.status)
    }

    @Test
    fun ddtTemperatureConversionsAndFormattingAreConsistent() {
        assertEquals(32.0, DdtCalculatorEngine.celsiusToFahrenheit(0.0), 0.1)
        assertEquals(77.0, DdtCalculatorEngine.celsiusToFahrenheit(25.0), 0.1)
        assertEquals(212.0, DdtCalculatorEngine.celsiusToFahrenheit(100.0), 0.1)

        assertEquals(0.0, DdtCalculatorEngine.fahrenheitToCelsius(32.0), 0.1)
        assertEquals(25.0, DdtCalculatorEngine.fahrenheitToCelsius(77.0), 0.1)
        assertEquals(100.0, DdtCalculatorEngine.fahrenheitToCelsius(212.0), 0.1)

        assertEquals("25.0°C", DdtCalculatorEngine.formatTemp(25.0, useCelsius = true))
        assertEquals("77.0°F", DdtCalculatorEngine.formatTemp(25.0, useCelsius = false))
    }

    @Test
    fun ddtEmitsIceWaterAndHotCautionAdvisoriesAtExtremes() {
        val iceCase =
            DdtCalculatorEngine.calculate(
                DdtInput(
                    desiredDoughTempC = 20.0,
                    ambientTempC = 32.0,
                    flourTempC = 30.0,
                    starterTempC = 30.0,
                    frictionFactorC = 10.0,
                    includeStarter = true,
                ),
            )
        assertEquals(WaterTempStatus.ICE_WATER, iceCase.status)
        assertTrue(iceCase.requiredWaterTempC < 4.0)
        assertTrue(iceCase.advisory.contains("ice", ignoreCase = true))

        val hotCase =
            DdtCalculatorEngine.calculate(
                DdtInput(
                    desiredDoughTempC = 28.0,
                    ambientTempC = 12.0,
                    flourTempC = 12.0,
                    starterTempC = 12.0,
                    frictionFactorC = 1.0,
                    includeStarter = true,
                ),
            )
        assertEquals(WaterTempStatus.HOT_CAUTION, hotCase.status)
        assertTrue(hotCase.requiredWaterTempC > 42.0)
        assertTrue(hotCase.advisory.contains("42°C"))
    }

    @Test
    fun fermentationRateScalesWithAmbientTemperatureAndStarterRatio() {
        val cool =
            FermentationScheduleEngine.estimateFermentationRate(
                ambientTempC = 17.0,
                starterRatio = StarterRatioPreset.ONE_ONE_ONE,
            )
        val warm =
            FermentationScheduleEngine.estimateFermentationRate(
                ambientTempC = 28.0,
                starterRatio = StarterRatioPreset.ONE_ONE_ONE,
            )
        assertTrue(warm.rateMultiplier > cool.rateMultiplier)
        assertTrue(warm.estimatedBulkHours < cool.estimatedBulkHours)
        assertTrue(warm.estimatedStarterPeakHours < cool.estimatedStarterPeakHours)

        val fastRatio =
            FermentationScheduleEngine.estimateFermentationRate(
                ambientTempC = 24.0,
                starterRatio = StarterRatioPreset.ONE_ONE_ONE,
            )
        val slowRatio =
            FermentationScheduleEngine.estimateFermentationRate(
                ambientTempC = 24.0,
                starterRatio = StarterRatioPreset.ONE_FIVE_FIVE,
            )
        assertTrue(slowRatio.estimatedStarterPeakHours > fastRatio.estimatedStarterPeakHours)
    }

    @Test
    fun reverseScheduleEndsAtTargetOvenOutAndIsStrictlyChronological() {
        val plan =
            FermentationScheduleEngine.computeReverseSchedule(
                ReverseScheduleInput(
                    formulaName = "Country Sourdough Boule",
                    ovenOutHour = 8,
                    ovenOutMinute = 0,
                    ambientTempC = 22.0,
                    starterRatio = StarterRatioPreset.ONE_TWO_TWO,
                    autolyseMinutes = 45,
                    foldCount = 4,
                    foldIntervalMinutes = 30,
                    coldRetardHours = 14,
                    preheatAndBakeMinutes = 75,
                ),
            )

        val last = plan.steps.last()
        assertEquals("Bread Out of Oven", last.title)
        assertEquals(0, last.dayOffset)
        assertEquals(8, last.hourOfDay)
        assertEquals(0, last.minuteOfHour)
        assertEquals("Bake Day · 8:00 AM", FermentationScheduleEngine.formatStepTime(last))

        val titles = plan.steps.map { it.title }
        assertTrue(titles.first().startsWith("Feed Starter"))
        assertTrue(titles.any { it.contains("Autolyse") })
        assertTrue(titles.any { it.contains("Fold") })
        assertTrue(titles.any { it.contains("Cold Retard") })
        assertTrue(titles.any { it.contains("Bake") })

        val absoluteStarts =
            plan.steps.map { step -> (step.dayOffset * 1440) + (step.hourOfDay * 60) + step.minuteOfHour }
        for (idx in 0 until absoluteStarts.lastIndex) {
            assertTrue(absoluteStarts[idx] < absoluteStarts[idx + 1])
            assertEquals(absoluteStarts[idx] + plan.steps[idx].durationMinutes, absoluteStarts[idx + 1])
        }
    }

    @Test
    fun heuristicAdvisorProducesActionableReportForAllCrumbSymptoms() {
        CrumbSymptom.entries.forEach { symptom ->
            val report =
                CrumbHeuristicAdvisorEngine.diagnose(
                    request =
                        CrumbDiagnosticRequest(
                            formulaName = "Country Sourdough Boule",
                            trueHydrationPercent = 79.0,
                            wholeGrainPercent = 30.0,
                            ambientTempC = 21.0,
                            bulkHours = 3.5,
                            starterRatio = StarterRatioPreset.ONE_TWO_TWO,
                            symptom = symptom,
                            notes = "Test note",
                        ),
                    engineSource = "Unit Test Heuristic",
                )
            assertEquals("Unit Test Heuristic", report.engineSource)
            assertTrue(report.headline.isNotBlank())
            assertTrue(report.rootCause.isNotBlank())
            assertTrue(report.immediateFixes.isNotEmpty())
            assertTrue(report.nextBakeAdjustments.isNotEmpty())
            assertTrue(report.confidenceLabel.isNotBlank())
        }
    }

    @Test
    fun recipePackCodecRoundTripsAndRejectsInvalidOrEmptyJson() {
        val sample = BundledFormulasCatalog.all().take(3)
        val encodedPack = RecipePackCodec.encodePack(sample, exportedAtMs = 1_700_000_000_000L)
        val decodedPack = RecipePackCodec.decodePack(encodedPack).getOrThrow()

        assertEquals(1, decodedPack.formatVersion)
        assertEquals("CrumbRatio", decodedPack.app)
        assertEquals(1_700_000_000_000L, decodedPack.exportedAtMs)
        assertEquals(sample, decodedPack.formulas)

        val singleEncoded = RecipePackCodec.encodeFormula(sample.first())
        val singleDecoded = RecipePackCodec.decodeFormula(singleEncoded).getOrThrow()
        assertEquals(sample.first(), singleDecoded)

        assertTrue(RecipePackCodec.decodePack("{not valid json").isFailure)
        assertTrue(RecipePackCodec.decodePack("""{"exportedAtMs":1,"formulas":[]}""").isFailure)
        assertTrue(RecipePackCodec.decodeFormula("invalid").isFailure)
    }
}
