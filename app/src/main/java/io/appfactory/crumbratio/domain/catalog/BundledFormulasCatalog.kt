package io.appfactory.crumbratio.domain.catalog

import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.FlourIngredient
import io.appfactory.crumbratio.domain.model.FlourType
import io.appfactory.crumbratio.domain.model.FormulaCategory
import io.appfactory.crumbratio.domain.model.InclusionIngredient
import io.appfactory.crumbratio.domain.model.PrefermentSpec
import io.appfactory.crumbratio.domain.model.PrefermentType

/**
 * 26 bundled 100% offline classic artisan bread, sourdough, pizza, enriched, flatbread & rye formulas.
 */
object BundledFormulasCatalog {
    fun all(): List<BreadFormula> =
        sourdoughCore() +
            sourdoughSpecialty() +
            rusticCore() +
            rusticSpecialty() +
            BundledFormulasExtra.allExtra()

    internal fun flour(
        id: String,
        name: String,
        type: FlourType,
        pct: Double,
    ) = FlourIngredient(id = id, name = name, flourType = type, percentage = pct)

    internal fun inc(
        id: String,
        name: String,
        pct: Double,
    ) = InclusionIngredient(id = id, name = name, percentage = pct)

    private fun sourdoughCore(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "country-sourdough-boule",
                name = "Country Sourdough Boule",
                category = FormulaCategory.SOURDOUGH,
                description = "Balanced open-crumb hearth loaf with 15% whole wheat & 5% dark rye.",
                flours =
                    listOf(
                        flour("f1", "High-Protein Bread Flour", FlourType.BREAD, 80.0),
                        flour("f2", "Stone-Milled Whole Wheat", FlourType.WHOLE_WHEAT, 15.0),
                        flour("f3", "Dark Rye", FlourType.RYE, 5.0),
                    ),
                waterPercent = 75.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 10.0, 100.0),
                targetDdtC = 25.5,
                bakeTempC = 250,
                isFavorite = true,
            ),
            BreadFormula(
                id = "tartine-high-hydration-batard",
                name = "High-Hydration Country Batard",
                category = FormulaCategory.SOURDOUGH,
                description = "80% hydration custard-like crumb with blistered caramelized ear.",
                flours =
                    listOf(
                        flour("f1", "Artisan Bread Flour", FlourType.BREAD, 90.0),
                        flour("f2", "Whole Wheat", FlourType.WHOLE_WHEAT, 10.0),
                    ),
                waterPercent = 80.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 10.0, 100.0),
                saltPercent = 2.1,
                defaultTotalWeightG = 950.0,
                defaultBulkMinutes = 230,
                defaultFoldCount = 5,
                defaultColdRetardHours = 16,
                targetDdtC = 26.0,
                bakeTempC = 250,
            ),
            BreadFormula(
                id = "everyday-beginner-sourdough",
                name = "Everyday 68% Sourdough Loaf",
                category = FormulaCategory.SOURDOUGH,
                description = "Forgiving hydration ideal for tight scoring and daily sandwiches.",
                flours =
                    listOf(
                        flour("f1", "Bread Flour", FlourType.BREAD, 85.0),
                        flour("f2", "Whole Wheat", FlourType.WHOLE_WHEAT, 15.0),
                    ),
                waterPercent = 68.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 10.0, 100.0),
                defaultTotalWeightG = 850.0,
                defaultBulkMinutes = 260,
                defaultFoldCount = 3,
                defaultFoldIntervalMinutes = 35,
                defaultColdRetardHours = 12,
                bakeTempC = 240,
            ),
        )

    private fun sourdoughSpecialty(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "jalapeno-cheddar-sourdough",
                name = "Jalapeño Cheddar Sourdough",
                category = FormulaCategory.SOURDOUGH,
                description = "Savory laminated inclusions folded into a 72% country dough.",
                flours =
                    listOf(
                        flour("f1", "Bread Flour", FlourType.BREAD, 90.0),
                        flour("f2", "Whole Wheat", FlourType.WHOLE_WHEAT, 10.0),
                    ),
                waterPercent = 72.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 10.0, 100.0),
                inclusions =
                    listOf(
                        inc("i1", "Aged Sharp Cheddar Cubes", 16.0),
                        inc("i2", "Diced Pickled Jalapeños", 8.0),
                    ),
                defaultTotalWeightG = 1000.0,
                bakeTempC = 240,
            ),
            BreadFormula(
                id = "roasted-garlic-rosemary-boule",
                name = "Roasted Garlic & Rosemary Boule",
                category = FormulaCategory.SOURDOUGH,
                description = "Aromatic hearth sourdough studded with sweet roasted garlic cloves.",
                flours =
                    listOf(
                        flour("f1", "Bread Flour", FlourType.BREAD, 85.0),
                        flour("f2", "Spelt", FlourType.SPELT_EINKORN, 15.0),
                    ),
                waterPercent = 74.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 10.0, 100.0),
                inclusions =
                    listOf(
                        inc("i1", "Roasted Garlic Cloves", 10.0),
                        inc("i2", "Fresh Chopped Rosemary", 1.5),
                    ),
                defaultTotalWeightG = 920.0,
            ),
        )

    private fun rusticCore(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "ciabatta-biga-82",
                name = "Artisan Ciabatta (82% Biga)",
                category = FormulaCategory.RUSTIC,
                description = "Ultra-open honeycomb crumb and crisp thin crust powered by a stiff biga.",
                flours = listOf(flour("f1", "Strong Bread Flour", FlourType.BREAD, 100.0)),
                waterPercent = 82.0,
                preferment = PrefermentSpec(PrefermentType.BIGA, 25.0, 55.0),
                saltPercent = 2.1,
                instantYeastPercent = 0.4,
                oilButterPercent = 3.0,
                defaultLoafCount = 2,
                defaultBulkMinutes = 180,
                defaultColdRetardHours = 0,
                targetDdtC = 24.5,
                bakeTempC = 240,
            ),
            BreadFormula(
                id = "baguette-tradition-poolish",
                name = "Baguette de Tradition (Poolish)",
                category = FormulaCategory.RUSTIC,
                description = "Sweet nutty French baguette with liquid poolish and crackling crust.",
                flours =
                    listOf(
                        flour("f1", "T65 / Bread Flour", FlourType.BREAD, 95.0),
                        flour("f2", "Whole Wheat", FlourType.WHOLE_WHEAT, 5.0),
                    ),
                waterPercent = 72.0,
                preferment = PrefermentSpec(PrefermentType.POOLISH, 20.0, 100.0),
                instantYeastPercent = 0.3,
                defaultTotalWeightG = 1050.0,
                defaultLoafCount = 3,
                defaultBulkMinutes = 150,
                defaultFoldCount = 2,
                defaultFoldIntervalMinutes = 40,
                defaultColdRetardHours = 12,
                targetDdtC = 24.0,
                bakeTempC = 250,
            ),
            BreadFormula(
                id = "pain-de-campagne",
                name = "French Pain de Campagne",
                category = FormulaCategory.RUSTIC,
                description = "Hybrid levain + trace yeast farmhouse loaf with 25% whole grains.",
                flours =
                    listOf(
                        flour("f1", "Bread Flour", FlourType.BREAD, 75.0),
                        flour("f2", "Whole Wheat", FlourType.WHOLE_WHEAT, 18.0),
                        flour("f3", "Dark Rye", FlourType.RYE, 7.0),
                    ),
                waterPercent = 76.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 12.0, 100.0),
                instantYeastPercent = 0.1,
                defaultTotalWeightG = 1000.0,
                defaultBulkMinutes = 210,
                defaultFoldCount = 3,
                defaultFoldIntervalMinutes = 35,
            ),
        )

    private fun rusticSpecialty(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "olive-thyme-ciabatta",
                name = "Castelvetrano Olive & Thyme",
                category = FormulaCategory.RUSTIC,
                description = "Briny green olives folded into tender high-hydration olive-oil dough.",
                flours = listOf(flour("f1", "Bread Flour", FlourType.BREAD, 100.0)),
                waterPercent = 78.0,
                preferment = PrefermentSpec(PrefermentType.POOLISH, 20.0, 100.0),
                saltPercent = 1.9,
                instantYeastPercent = 0.35,
                oilButterPercent = 4.0,
                inclusions = listOf(inc("i1", "Pitted Green Olives", 20.0), inc("i2", "Fresh Thyme", 1.0)),
                defaultTotalWeightG = 950.0,
                defaultLoafCount = 2,
                defaultBulkMinutes = 180,
                defaultColdRetardHours = 0,
                targetDdtC = 24.5,
                bakeTempC = 240,
            ),
            BreadFormula(
                id = "ny-kettle-bagels",
                name = "NY Kettle-Boiled Bagels",
                category = FormulaCategory.RUSTIC,
                description = "Dense, chewy 57% hydration high-gluten bagels with malt sweetness.",
                flours = listOf(flour("f1", "High-Gluten Bread Flour", FlourType.BREAD, 100.0)),
                waterPercent = 57.0,
                preferment = PrefermentSpec(PrefermentType.NONE, 0.0, 100.0),
                instantYeastPercent = 0.6,
                sugarHoneyPercent = 4.0,
                defaultTotalWeightG = 1080.0,
                defaultLoafCount = 9,
                defaultBulkMinutes = 75,
                defaultFoldCount = 1,
                defaultColdRetardHours = 16,
                targetDdtC = 24.0,
                bakeTempC = 230,
            ),
        )
}
