package io.appfactory.crumbratio.domain.catalog

import io.appfactory.crumbratio.domain.catalog.BundledFormulasCatalog.flour
import io.appfactory.crumbratio.domain.catalog.BundledFormulasCatalog.inc
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.FlourType
import io.appfactory.crumbratio.domain.model.FormulaCategory
import io.appfactory.crumbratio.domain.model.PrefermentSpec
import io.appfactory.crumbratio.domain.model.PrefermentType

internal object BundledFormulasExtra {
    fun allExtra(): List<BreadFormula> =
        pizzaDeck() +
            pizzaPan() +
            enrichedLoaves() +
            enrichedSmall() +
            flatbreadFormulas() +
            ryeCore() +
            ancientGrainFormulas()

    private fun pizzaDeck(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "neapolitan-pizza-65",
                name = "Neapolitan Pizza (Tipo 00)",
                category = FormulaCategory.PIZZA,
                description = "Classic 65% hydration dough for leopard-spotted high-heat deck bakes.",
                flours = listOf(flour("f1", "Italian Tipo 00", FlourType.TIPO_00, 100.0)),
                waterPercent = 65.0,
                preferment = PrefermentSpec(PrefermentType.NONE, 0.0, 100.0),
                saltPercent = 2.8,
                instantYeastPercent = 0.15,
                defaultTotalWeightG = 1040.0,
                defaultLoafCount = 4,
                defaultBulkMinutes = 120,
                defaultFoldCount = 2,
                defaultColdRetardHours = 24,
                targetDdtC = 23.0,
                bakeTempC = 280,
                isFavorite = true,
            ),
            BreadFormula(
                id = "sourdough-neapolitan-pizza",
                name = "Naturally Leavened Pizza",
                category = FormulaCategory.PIZZA,
                description = "68% hydration levain-only pizza balls with airy blistered cornicione.",
                flours =
                    listOf(
                        flour("f1", "Tipo 00 Flour", FlourType.TIPO_00, 80.0),
                        flour("f2", "Bread Flour", FlourType.BREAD, 20.0),
                    ),
                waterPercent = 68.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 10.0, 100.0),
                saltPercent = 2.6,
                oilButterPercent = 1.5,
                defaultTotalWeightG = 1080.0,
                defaultLoafCount = 4,
                defaultFoldCount = 3,
                defaultColdRetardHours = 24,
                targetDdtC = 24.5,
                bakeTempC = 280,
            ),
        )

    private fun pizzaPan(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "roman-pizza-al-taglio",
                name = "Roman Pizza al Taglio (80%)",
                category = FormulaCategory.PIZZA,
                description = "Crisp-bottomed, airy rectangular Roman sheet pizza with 36h cold ferment.",
                flours =
                    listOf(
                        flour("f1", "Strong Bread Flour", FlourType.BREAD, 85.0),
                        flour("f2", "Fine Semolina", FlourType.SEMOLINA, 15.0),
                    ),
                waterPercent = 80.0,
                preferment = PrefermentSpec(PrefermentType.BIGA, 20.0, 55.0),
                saltPercent = 2.5,
                instantYeastPercent = 0.4,
                oilButterPercent = 3.0,
                defaultBulkMinutes = 150,
                defaultFoldIntervalMinutes = 25,
                defaultColdRetardHours = 36,
                targetDdtC = 23.5,
                bakeTempC = 260,
            ),
            BreadFormula(
                id = "detroit-style-pan-pizza",
                name = "Detroit-Style Pan Pizza",
                category = FormulaCategory.PIZZA,
                description = "73% hydration pillowy pan crust engineered for caramelized frico edges.",
                flours = listOf(flour("f1", "Bread Flour", FlourType.BREAD, 100.0)),
                waterPercent = 73.0,
                preferment = PrefermentSpec(PrefermentType.NONE, 0.0, 100.0),
                saltPercent = 2.4,
                instantYeastPercent = 0.6,
                oilButterPercent = 3.0,
                defaultTotalWeightG = 650.0,
                defaultBulkMinutes = 120,
                defaultFoldCount = 3,
                defaultFoldIntervalMinutes = 25,
                defaultColdRetardHours = 18,
                targetDdtC = 24.5,
                bakeTempC = 250,
            ),
        )

    private fun enrichedLoaves(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "brioche-a-tete",
                name = "Classic French Brioche",
                category = FormulaCategory.ENRICHED,
                description = "Rich feather-light butter brioche with 45% butter & golden tender shred.",
                flours = listOf(flour("f1", "Bread Flour", FlourType.BREAD, 100.0)),
                waterPercent = 62.0,
                preferment = PrefermentSpec(PrefermentType.NONE, 0.0, 100.0),
                instantYeastPercent = 1.4,
                oilButterPercent = 45.0,
                sugarHoneyPercent = 12.0,
                defaultBulkMinutes = 120,
                defaultFoldCount = 2,
                defaultColdRetardHours = 12,
                targetDdtC = 24.0,
                bakeTempC = 190,
            ),
            BreadFormula(
                id = "hokkaido-shokupan",
                name = "Hokkaido Milk Bread (Shokupan)",
                category = FormulaCategory.ENRICHED,
                description = "Cloud-soft Japanese Pullman loaf with milk hydration and silky crumb.",
                flours = listOf(flour("f1", "Bread Flour", FlourType.BREAD, 100.0)),
                waterPercent = 72.0,
                preferment = PrefermentSpec(PrefermentType.NONE, 0.0, 100.0),
                saltPercent = 1.8,
                instantYeastPercent = 1.0,
                oilButterPercent = 10.0,
                sugarHoneyPercent = 9.0,
                defaultBulkMinutes = 100,
                defaultFoldCount = 1,
                defaultColdRetardHours = 0,
                targetDdtC = 26.0,
                bakeTempC = 185,
            ),
            BreadFormula(
                id = "cinnamon-raisin-swirl",
                name = "Cinnamon Raisin Swirl Loaf",
                category = FormulaCategory.ENRICHED,
                description = "Warm breakfast tin loaf studded with plump raisins and cinnamon.",
                flours =
                    listOf(
                        flour("f1", "Bread Flour", FlourType.BREAD, 85.0),
                        flour("f2", "Whole Wheat", FlourType.WHOLE_WHEAT, 15.0),
                    ),
                waterPercent = 66.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 10.0, 100.0),
                saltPercent = 1.9,
                oilButterPercent = 8.0,
                sugarHoneyPercent = 8.0,
                inclusions = listOf(inc("i1", "Golden Raisins", 22.0), inc("i2", "Ceylon Cinnamon", 1.5)),
                defaultTotalWeightG = 950.0,
                defaultBulkMinutes = 210,
                defaultFoldCount = 3,
                defaultColdRetardHours = 12,
                targetDdtC = 26.0,
                bakeTempC = 195,
            ),
        )

    private fun enrichedSmall(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "pretzel-lye-rolls",
                name = "Bavarian Pretzel Rolls",
                category = FormulaCategory.ENRICHED,
                description = "55% hydration stiff butter-enriched dough for mahogany blistered crust.",
                flours = listOf(flour("f1", "Bread Flour", FlourType.BREAD, 100.0)),
                waterPercent = 55.0,
                preferment = PrefermentSpec(PrefermentType.NONE, 0.0, 100.0),
                instantYeastPercent = 0.8,
                oilButterPercent = 6.0,
                sugarHoneyPercent = 2.0,
                defaultTotalWeightG = 960.0,
                defaultLoafCount = 10,
                defaultBulkMinutes = 70,
                defaultFoldCount = 1,
                defaultColdRetardHours = 10,
                targetDdtC = 24.0,
                bakeTempC = 220,
            ),
            BreadFormula(
                id = "sourdough-english-muffins",
                name = "Griddle Sourdough English Muffins",
                category = FormulaCategory.ENRICHED,
                description = "Nook-and-cranny cast-iron skillet muffins cooked on medium-low heat.",
                flours =
                    listOf(
                        flour("f1", "All-Purpose Flour", FlourType.ALL_PURPOSE, 85.0),
                        flour("f2", "Whole Wheat", FlourType.WHOLE_WHEAT, 15.0),
                    ),
                waterPercent = 70.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 12.0, 100.0),
                oilButterPercent = 5.0,
                sugarHoneyPercent = 4.0,
                defaultTotalWeightG = 960.0,
                defaultLoafCount = 12,
                defaultBulkMinutes = 210,
                defaultFoldCount = 2,
                defaultFoldIntervalMinutes = 35,
                defaultColdRetardHours = 12,
                bakeTempC = 175,
            ),
        )

    private fun flatbreadFormulas(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "focaccia-genovese",
                name = "Focaccia Genovese (84%)",
                category = FormulaCategory.FLATBREAD,
                description = "Dimpled Ligurian olive-oil slab with crisp golden base and bubbly crumb.",
                flours = listOf(flour("f1", "Strong Bread Flour", FlourType.BREAD, 100.0)),
                waterPercent = 84.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 10.0, 100.0),
                saltPercent = 2.2,
                oilButterPercent = 6.0,
                defaultTotalWeightG = 1100.0,
                defaultBulkMinutes = 220,
                defaultColdRetardHours = 16,
                targetDdtC = 25.5,
                bakeTempC = 230,
                isFavorite = true,
            ),
            BreadFormula(
                id = "pita-pocket-flatbread",
                name = "Blistered Pita Pockets",
                category = FormulaCategory.FLATBREAD,
                description = "Puffs into clean hollow pockets on a blazing baking steel in 3 minutes.",
                flours =
                    listOf(
                        flour("f1", "All-Purpose Flour", FlourType.ALL_PURPOSE, 80.0),
                        flour("f2", "Whole Wheat", FlourType.WHOLE_WHEAT, 20.0),
                    ),
                waterPercent = 64.0,
                preferment = PrefermentSpec(PrefermentType.NONE, 0.0, 100.0),
                instantYeastPercent = 0.8,
                oilButterPercent = 4.0,
                defaultTotalWeightG = 720.0,
                defaultLoafCount = 8,
                defaultBulkMinutes = 90,
                defaultFoldCount = 1,
                defaultColdRetardHours = 0,
                bakeTempC = 260,
            ),
            BreadFormula(
                id = "yogurt-garlic-naan",
                name = "Blistered Yogurt Naan",
                category = FormulaCategory.FLATBREAD,
                description = "Supple yogurt-enriched skillet flatbread with charred bubbles.",
                flours = listOf(flour("f1", "All-Purpose Flour", FlourType.ALL_PURPOSE, 100.0)),
                waterPercent = 66.0,
                preferment = PrefermentSpec(PrefermentType.NONE, 0.0, 100.0),
                instantYeastPercent = 1.0,
                oilButterPercent = 5.0,
                sugarHoneyPercent = 3.0,
                defaultTotalWeightG = 720.0,
                defaultLoafCount = 8,
                defaultBulkMinutes = 90,
                defaultFoldCount = 1,
                defaultColdRetardHours = 0,
                targetDdtC = 26.0,
                bakeTempC = 250,
            ),
        )

    private fun ryeCore(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "whole-wheat-tin-loaf",
                name = "100% Whole Wheat Tin Loaf",
                category = FormulaCategory.RYE_GRAIN,
                description = "High-hydration 86% stone-milled whole grain pan loaf with honey warmth.",
                flours = listOf(flour("f1", "Stone-Milled Whole Wheat", FlourType.WHOLE_WHEAT, 100.0)),
                waterPercent = 86.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 12.0, 100.0),
                saltPercent = 2.1,
                oilButterPercent = 3.0,
                sugarHoneyPercent = 4.0,
                defaultBulkMinutes = 195,
                defaultFoldCount = 3,
                defaultColdRetardHours = 12,
                targetDdtC = 26.0,
                bakeTempC = 225,
            ),
            BreadFormula(
                id = "seeded-danish-rugbrod",
                name = "Seeded Danish Rugbrød",
                category = FormulaCategory.RYE_GRAIN,
                description = "Traditional dark rye pan bread packed with cracked rye & sunflower seeds.",
                flours =
                    listOf(
                        flour("f1", "Dark Whole Rye", FlourType.RYE, 75.0),
                        flour("f2", "Bread Flour", FlourType.BREAD, 25.0),
                    ),
                waterPercent = 88.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 18.0, 100.0),
                saltPercent = 2.2,
                inclusions =
                    listOf(
                        inc("i1", "Sunflower & Pumpkin Seeds", 20.0),
                        inc("i2", "Cracked Rye & Flax Soaker", 18.0),
                    ),
                defaultTotalWeightG = 1200.0,
                defaultBulkMinutes = 150,
                defaultFoldCount = 0,
                defaultColdRetardHours = 0,
                targetDdtC = 28.0,
                bakeTempC = 200,
            ),
        )

    private fun ancientGrainFormulas(): List<BreadFormula> =
        listOf(
            BreadFormula(
                id = "bavarian-50-rye-miche",
                name = "50% Bavarian Rye Miche",
                category = FormulaCategory.RYE_GRAIN,
                description = "Deep earthy rye aroma with crackled flour-dusted crust and caraway.",
                flours =
                    listOf(
                        flour("f1", "Dark Rye", FlourType.RYE, 50.0),
                        flour("f2", "Bread Flour", FlourType.BREAD, 50.0),
                    ),
                waterPercent = 78.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 15.0, 100.0),
                saltPercent = 2.1,
                inclusions = listOf(inc("i1", "Toasted Caraway Seeds", 1.5)),
                defaultTotalWeightG = 1000.0,
                defaultBulkMinutes = 180,
                defaultFoldCount = 2,
                defaultColdRetardHours = 12,
                targetDdtC = 27.0,
                bakeTempC = 240,
            ),
            BreadFormula(
                id = "einkorn-honey-hearth",
                name = "Ancient Einkorn & Honey Hearth",
                category = FormulaCategory.RYE_GRAIN,
                description = "Golden carotenoid-rich einkorn blend with delicate nutty sweetness.",
                flours =
                    listOf(
                        flour("f1", "Bread Flour", FlourType.BREAD, 60.0),
                        flour("f2", "Stone-Milled Einkorn", FlourType.SPELT_EINKORN, 40.0),
                    ),
                waterPercent = 71.0,
                preferment = PrefermentSpec(PrefermentType.LEVAIN, 10.0, 100.0),
                sugarHoneyPercent = 3.5,
                defaultTotalWeightG = 880.0,
                defaultBulkMinutes = 200,
                defaultFoldCount = 3,
                defaultColdRetardHours = 12,
                bakeTempC = 240,
            ),
        )
}
