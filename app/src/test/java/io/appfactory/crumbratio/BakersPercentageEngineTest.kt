package io.appfactory.crumbratio

import io.appfactory.crumbratio.domain.catalog.BundledFormulasCatalog
import io.appfactory.crumbratio.domain.engine.BakersPercentageEngine
import io.appfactory.crumbratio.domain.engine.ScaleRequest
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.FlourIngredient
import io.appfactory.crumbratio.domain.model.FlourType
import io.appfactory.crumbratio.domain.model.FormulaCategory
import io.appfactory.crumbratio.domain.model.InclusionIngredient
import io.appfactory.crumbratio.domain.model.PanPreset
import io.appfactory.crumbratio.domain.model.PrefermentSpec
import io.appfactory.crumbratio.domain.model.PrefermentType
import io.appfactory.crumbratio.domain.model.ScalingMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BakersPercentageEngineTest {
    @Test
    fun multiFlourBlendAndLevainDecomposesTrueHydration() {
        val boule = BundledFormulasCatalog.all().first { it.id == "country-sourdough-boule" }
        val result = BakersPercentageEngine.calculate(boule, ScaleRequest(ScalingMode.TOTAL_WEIGHT, 900.0))

        val flourShareSum = result.flourSlices.sumOf { it.sharePercent }
        assertEquals(100.0, flourShareSum, 0.2)
        assertEquals(75.0, result.trueHydrationPercent, 0.1)
        assertEquals(20.0, result.wholeGrainPercent, 0.1)
        assertEquals(result.totalFlourG, result.directFlourG + result.prefermentFlourG, 0.2)
        assertEquals(result.totalWaterG, result.directWaterG + result.prefermentWaterG, 0.2)
        assertEquals(1.0, result.prefermentWaterG / result.prefermentFlourG, 0.02)
        val computedHydration = (result.totalWaterG / result.totalFlourG) * 100.0
        assertEquals(result.trueHydrationPercent, computedHydration, 0.2)
    }

    @Test
    fun stiffBigaPrefermentUses55PercentHydrationAndPreservesTotalWater() {
        val ciabatta = BundledFormulasCatalog.all().first { it.id == "ciabatta-biga-82" }
        val result = BakersPercentageEngine.calculate(ciabatta, ScaleRequest(ScalingMode.TOTAL_WEIGHT, 1000.0))

        assertEquals(82.0, result.trueHydrationPercent, 0.1)
        assertEquals(100.0, result.flourSlices.sumOf { it.sharePercent }, 0.2)
        assertEquals(0.55, result.prefermentWaterG / result.prefermentFlourG, 0.02)
        assertEquals(result.totalFlourG, result.directFlourG + result.prefermentFlourG, 0.2)
        assertEquals(result.totalWaterG, result.directWaterG + result.prefermentWaterG, 0.2)
        val computedHydration = (result.totalWaterG / result.totalFlourG) * 100.0
        assertEquals(result.trueHydrationPercent, computedHydration, 0.2)
    }

    @Test
    fun unnormalizedMultiFlourPercentagesNormalizeTo100Percent() {
        val custom =
            BreadFormula(
                id = "custom-blend",
                name = "Three Flour Blend",
                category = FormulaCategory.SOURDOUGH,
                description = "Test normalization",
                flours =
                    listOf(
                        FlourIngredient("1", "Bread", FlourType.BREAD, 60.0),
                        FlourIngredient("2", "Whole Wheat", FlourType.WHOLE_WHEAT, 30.0),
                        FlourIngredient("3", "Rye", FlourType.RYE, 30.0),
                    ),
                waterPercent = 76.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 15.0, 100.0),
            )

        val result = BakersPercentageEngine.calculate(custom)
        assertEquals(3, result.flourSlices.size)
        assertEquals(50.0, result.flourSlices[0].sharePercent, 0.1)
        assertEquals(25.0, result.flourSlices[1].sharePercent, 0.1)
        assertEquals(25.0, result.flourSlices[2].sharePercent, 0.1)
        assertEquals(50.0, result.wholeGrainPercent, 0.1)
    }

    @Test
    fun scalingModesComputeExpectedTotalAndPerLoafWeights() {
        val boule = BundledFormulasCatalog.all().first { it.id == "country-sourdough-boule" }

        val byTotal =
            BakersPercentageEngine.calculate(
                formula = boule,
                request = ScaleRequest(ScalingMode.TOTAL_WEIGHT, targetTotalWeightG = 1800.0, loafCount = 2),
            )
        assertEquals(1800.0, byTotal.totalDoughWeightG, 0.1)
        assertEquals(900.0, byTotal.weightPerLoafG, 0.1)

        val byCount =
            BakersPercentageEngine.calculate(
                formula = boule,
                request = ScaleRequest(ScalingMode.LOAF_COUNT, loafCount = 3, weightPerLoafG = 350.0),
            )
        assertEquals(1050.0, byCount.totalDoughWeightG, 0.1)
        assertEquals(3, byCount.loafCount)
        assertEquals(350.0, byCount.weightPerLoafG, 0.1)

        val byBanneton =
            BakersPercentageEngine.calculate(
                formula = boule,
                request = ScaleRequest(ScalingMode.PAN_BANNETON, loafCount = 2, panPreset = PanPreset.BANNETON_9_ROUND),
            )
        assertEquals(1700.0, byBanneton.totalDoughWeightG, 0.1)
        assertEquals(850.0, byBanneton.weightPerLoafG, 0.1)

        val byPizzaPan =
            BakersPercentageEngine.calculate(
                formula = boule,
                request =
                    ScaleRequest(
                        ScalingMode.PAN_BANNETON,
                        loafCount = 4,
                        panPreset = PanPreset.PIZZA_12_NEAPOLITAN,
                    ),
            )
        assertEquals(1040.0, byPizzaPan.totalDoughWeightG, 0.1)
        assertEquals(260.0, byPizzaPan.weightPerLoafG, 0.1)
    }

    @Test
    fun emptyFlourListFallsBackToBreadFlourAndZeroPrefermentWorks() {
        val directEmptyFlour =
            BreadFormula(
                id = "fallback",
                name = "Fallback Direct",
                category = FormulaCategory.RUSTIC,
                description = "Empty flour list",
                flours = emptyList(),
                waterPercent = 70.0,
                preferment = PrefermentSpec(PrefermentType.NONE, 20.0, 100.0),
                saltPercent = 2.0,
            )

        val result = BakersPercentageEngine.calculate(directEmptyFlour, ScaleRequest(ScalingMode.TOTAL_WEIGHT, 860.0))
        assertEquals(1, result.flourSlices.size)
        assertEquals("Bread Flour", result.flourSlices.first().name)
        assertEquals(100.0, result.flourSlices.first().sharePercent, 0.1)
        assertEquals(0.0, result.prefermentFlourG, 0.01)
        assertEquals(0.0, result.prefermentWaterG, 0.01)
        assertEquals(0.0, result.prefermentTotalG, 0.01)
        assertEquals(0.0, result.effectivePrefermentPercent, 0.01)
        assertEquals(result.totalFlourG, result.directFlourG, 0.1)
        assertEquals(result.totalWaterG, result.directWaterG, 0.1)
    }

    @Test
    fun doughWeightsClampToMinAndMaxBounds() {
        val boule = BundledFormulasCatalog.all().first()

        val minResult = BakersPercentageEngine.calculate(boule, ScaleRequest(ScalingMode.TOTAL_WEIGHT, 15.0))
        assertEquals(100.0, minResult.totalDoughWeightG, 0.1)

        val maxResult = BakersPercentageEngine.calculate(boule, ScaleRequest(ScalingMode.TOTAL_WEIGHT, 120000.0))
        assertEquals(50000.0, maxResult.totalDoughWeightG, 0.1)
    }

    @Test
    fun inclusionsAreIncludedInTotalBakerPercentAndTableRows() {
        val jalapenoCheddar =
            BreadFormula(
                id = "inc-test",
                name = "Inclusion Loaf",
                category = FormulaCategory.SOURDOUGH,
                description = "With inclusions",
                flours = listOf(FlourIngredient("f1", "Bread Flour", FlourType.BREAD, 100.0)),
                waterPercent = 72.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 10.0, 100.0),
                saltPercent = 2.0,
                inclusions =
                    listOf(
                        InclusionIngredient("i1", "Cheddar Cubes", 16.0),
                        InclusionIngredient("i2", "Jalapenos", 8.0),
                    ),
            )

        val result = BakersPercentageEngine.calculate(jalapenoCheddar, ScaleRequest(ScalingMode.TOTAL_WEIGHT, 990.0))
        assertEquals(198.0, result.totalBakerPercent, 0.1)
        assertEquals(500.0, result.totalFlourG, 0.1)
        assertEquals(120.0, result.inclusionsG, 0.1)

        val inclusionRows = result.rows.filter { it.section == "Inclusions" }
        assertEquals(2, inclusionRows.size)
        assertEquals(120.0, inclusionRows.sumOf { it.grams }, 0.2)
    }

    @Test
    fun bundledCatalogContainsAtLeast25ValidUniqueFormulas() {
        val all = BundledFormulasCatalog.all()
        assertTrue(all.size >= 25)
        assertEquals(all.size, all.map { it.id }.distinct().size)

        all.forEach { formula ->
            val breakdown = BakersPercentageEngine.calculate(formula)
            assertTrue(breakdown.totalFlourG > 0.0)
            assertTrue(breakdown.trueHydrationPercent in 35.0..125.0)
        }
    }
}
