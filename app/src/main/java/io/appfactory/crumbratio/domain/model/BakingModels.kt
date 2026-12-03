package io.appfactory.crumbratio.domain.model

import androidx.annotation.StringRes
import io.appfactory.crumbratio.R
import kotlinx.serialization.Serializable

@Serializable
enum class FlourType(val displayName: String, val absorptionBiasPercent: Double) {
    BREAD("Bread Flour", 0.0),
    ALL_PURPOSE("All-Purpose", -3.0),
    WHOLE_WHEAT("Whole Wheat", 6.0),
    RYE("Dark Rye", 8.0),
    SPELT_EINKORN("Spelt / Einkorn", -2.0),
    TIPO_00("Tipo 00", -4.0),
    SEMOLINA("Semolina", 2.0),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                BREAD -> R.string.flour_type_bread
                ALL_PURPOSE -> R.string.flour_type_all_purpose
                WHOLE_WHEAT -> R.string.flour_type_whole_wheat
                RYE -> R.string.flour_type_rye
                SPELT_EINKORN -> R.string.flour_type_spelt_einkorn
                TIPO_00 -> R.string.flour_type_tipo_00
                SEMOLINA -> R.string.flour_type_semolina
            }
}

@Serializable
enum class PrefermentType(val displayName: String, val defaultHydrationPercent: Double) {
    NONE("Direct Dough (No Preferment)", 100.0),
    LEVAIN("Sourdough Levain", 100.0),
    POOLISH("Poolish", 100.0),
    BIGA("Biga", 55.0),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                NONE -> R.string.preferment_none_full
                LEVAIN -> R.string.preferment_levain_full
                POOLISH -> R.string.preferment_poolish_full
                BIGA -> R.string.preferment_biga_full
            }

    @get:StringRes
    val chipLabelRes: Int
        get() =
            when (this) {
                NONE -> R.string.preferment_chip_none
                LEVAIN -> R.string.preferment_chip_levain
                POOLISH -> R.string.preferment_chip_poolish
                BIGA -> R.string.preferment_chip_biga
            }
}

@Serializable
enum class FormulaCategory(val label: String) {
    SOURDOUGH("Sourdough"),
    RUSTIC("Rustic"),
    PIZZA("Pizza"),
    ENRICHED("Enriched"),
    FLATBREAD("Flatbread"),
    RYE_GRAIN("Rye & Grain"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                SOURDOUGH -> R.string.category_sourdough
                RUSTIC -> R.string.category_rustic
                PIZZA -> R.string.category_pizza
                ENRICHED -> R.string.category_enriched
                FLATBREAD -> R.string.category_flatbread
                RYE_GRAIN -> R.string.category_rye_grain
            }
}

@Serializable
enum class ScalingMode(val label: String) {
    TOTAL_WEIGHT("Total Weight"),
    LOAF_COUNT("Loaf Count"),
    PAN_BANNETON("Pan / Banneton"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                TOTAL_WEIGHT -> R.string.scaling_mode_total_weight
                LOAF_COUNT -> R.string.scaling_mode_loaf_count
                PAN_BANNETON -> R.string.scaling_mode_pan_banneton
            }
}

@Serializable
enum class PanPreset(val label: String, val targetDoughG: Double, val shapeNote: String) {
    BANNETON_9_ROUND("9\" Round Banneton", 850.0, "Classic country boule"),
    BANNETON_10_OVAL("10\" Oval Batard", 950.0, "Artisan batard basket"),
    LOAF_TIN_9X5("9x5\" Loaf Tin", 900.0, "Sandwich / whole-wheat tin"),
    FOCACCIA_13X9("13x9\" Focaccia Pan", 1100.0, "Quarter-sheet olive oil pan"),
    PIZZA_12_NEAPOLITAN("12\" Neapolitan Ball", 260.0, "Single 60-90s deck pizza"),
    PIZZA_DETROIT_10X14("10x14\" Detroit Pan", 650.0, "Thick caramelized-edge pan"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                BANNETON_9_ROUND -> R.string.pan_banneton_9_round
                BANNETON_10_OVAL -> R.string.pan_banneton_10_oval
                LOAF_TIN_9X5 -> R.string.pan_loaf_tin_9x5
                FOCACCIA_13X9 -> R.string.pan_focaccia_13x9
                PIZZA_12_NEAPOLITAN -> R.string.pan_pizza_12_neapolitan
                PIZZA_DETROIT_10X14 -> R.string.pan_pizza_detroit_10x14
            }
}

@Serializable
data class FlourIngredient(val id: String, val name: String, val flourType: FlourType, val percentage: Double)

@Serializable
data class PrefermentSpec(
    val type: PrefermentType = PrefermentType.LEVAIN,
    val flourPercentOfTotal: Double = 10.0,
    val hydrationPercent: Double = 100.0,
)

@Serializable
data class InclusionIngredient(val id: String, val name: String, val percentage: Double)

@Serializable
data class BreadFormula(
    val id: String,
    val name: String,
    val category: FormulaCategory,
    val description: String,
    val flours: List<FlourIngredient>,
    val waterPercent: Double,
    val preferment: PrefermentSpec = PrefermentSpec(),
    val saltPercent: Double = 2.0,
    val instantYeastPercent: Double = 0.0,
    val oilButterPercent: Double = 0.0,
    val sugarHoneyPercent: Double = 0.0,
    val inclusions: List<InclusionIngredient> = emptyList(),
    val defaultTotalWeightG: Double = 900.0,
    val defaultLoafCount: Int = 1,
    val defaultBulkMinutes: Int = 240,
    val defaultFoldCount: Int = 4,
    val defaultFoldIntervalMinutes: Int = 30,
    val defaultColdRetardHours: Int = 14,
    val targetDdtC: Double = 25.0,
    val bakeTempC: Int = 245,
    val isBundled: Boolean = true,
    val isFavorite: Boolean = false,
    val createdAtMs: Long = 0L,
)

data class FlourWheelSlice(val name: String, val flourType: FlourType, val sharePercent: Double, val grams: Double)

data class IngredientTableRow(val label: String, val section: String, val grams: Double, val bakerPercent: Double)

data class ScaledFormulaBreakdown(
    val totalDoughWeightG: Double,
    val loafCount: Int,
    val weightPerLoafG: Double,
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
    val trueHydrationPercent: Double,
    val wholeGrainPercent: Double,
    val effectivePrefermentPercent: Double,
    val totalBakerPercent: Double,
    val flourSlices: List<FlourWheelSlice>,
    val rows: List<IngredientTableRow>,
)

enum class MixerFrictionPreset(val label: String, val frictionC: Double) {
    HAND_MIX("Hand Mix / Rubaud", 1.0),
    SPIRAL_MIXER("Spiral Mixer", 4.5),
    PLANETARY_STAND("Stand Mixer (Hook)", 7.0),
    INTENSIVE_MIX("Intensive High-Speed", 10.0),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                HAND_MIX -> R.string.mixer_hand_mix
                SPIRAL_MIXER -> R.string.mixer_spiral
                PLANETARY_STAND -> R.string.mixer_stand
                INTENSIVE_MIX -> R.string.mixer_intensive
            }
}

enum class WaterTempStatus(val label: String) {
    ICE_WATER("Use Ice Water"),
    CHILLED("Chilled Water"),
    COOL("Cool Tap Water"),
    ROOM("Room Temp Water"),
    WARM("Warm Water"),
    HOT_CAUTION("Too Hot — Lower DDT"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                ICE_WATER -> R.string.water_status_ice
                CHILLED -> R.string.water_status_chilled
                COOL -> R.string.water_status_cool
                ROOM -> R.string.water_status_room
                WARM -> R.string.water_status_warm
                HOT_CAUTION -> R.string.water_status_hot
            }

    @get:StringRes
    val advisoryRes: Int
        get() =
            when (this) {
                ICE_WATER -> R.string.water_advisory_ice
                CHILLED -> R.string.water_advisory_chilled
                COOL -> R.string.water_advisory_cool
                ROOM -> R.string.water_advisory_room
                WARM -> R.string.water_advisory_warm
                HOT_CAUTION -> R.string.water_advisory_hot
            }
}

data class DdtInput(
    val desiredDoughTempC: Double = 25.0,
    val ambientTempC: Double = 22.0,
    val flourTempC: Double = 21.0,
    val starterTempC: Double = 23.0,
    val frictionFactorC: Double = 1.0,
    val includeStarter: Boolean = true,
)

data class DdtResult(
    val requiredWaterTempC: Double,
    val status: WaterTempStatus,
    val factorMultiplier: Int,
    val advisory: String,
)

@Serializable
enum class BakeStageStatus {
    PENDING,
    ACTIVE,
    DONE,
}

@Serializable
data class BakeStage(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationMinutes: Int,
    val status: BakeStageStatus = BakeStageStatus.PENDING,
    val isFoldStage: Boolean = false,
)

@Serializable
data class ActiveBakeSession(
    val id: String,
    val formulaId: String,
    val formulaName: String,
    val startedAtMs: Long,
    val targetTotalWeightG: Double,
    val ambientTempC: Double,
    val stages: List<BakeStage>,
    val currentStageIndex: Int,
    val nextStageTriggerMs: Long,
    val isPaused: Boolean = false,
    val remainingSecondsWhenPaused: Int = 0,
)

@Serializable
enum class StarterRatioPreset(
    val label: String,
    val starterParts: Int,
    val flourParts: Int,
    val waterParts: Int,
    val basePeakHoursAt24C: Double,
) {
    ONE_ONE_ONE("1:1:1", 1, 1, 1, 3.5),
    ONE_TWO_TWO("1:2:2", 1, 2, 2, 5.0),
    ONE_THREE_THREE("1:3:3", 1, 3, 3, 6.5),
    ONE_FOUR_FOUR("1:4:4", 1, 4, 4, 8.0),
    ONE_FIVE_FIVE("1:5:5", 1, 5, 5, 9.5),
}

data class ReverseScheduleInput(
    val formulaName: String,
    val ovenOutHour: Int = 8,
    val ovenOutMinute: Int = 0,
    val ambientTempC: Double = 22.0,
    val starterRatio: StarterRatioPreset = StarterRatioPreset.ONE_TWO_TWO,
    val autolyseMinutes: Int = 45,
    val foldCount: Int = 4,
    val foldIntervalMinutes: Int = 30,
    val coldRetardHours: Int = 14,
    val preheatAndBakeMinutes: Int = 75,
    val inoculationPercent: Double = 20.0,
)

data class ReverseScheduleStep(
    val title: String,
    val detail: String,
    val dayOffset: Int,
    val hourOfDay: Int,
    val minuteOfHour: Int,
    val durationMinutes: Int,
)

data class ReverseSchedulePlan(
    val formulaName: String,
    val steps: List<ReverseScheduleStep>,
    val totalLeadHours: Double,
    val estimatedBulkMinutes: Int,
    val estimatedStarterPeakHours: Double,
)

data class FermentationEstimate(
    val ambientTempC: Double,
    val rateMultiplier: Double,
    val estimatedBulkHours: Double,
    val estimatedStarterPeakHours: Double,
    val guidance: String,
)

@Serializable
data class StarterFeedLog(
    val id: String,
    val fedAtMs: Long,
    val ratio: StarterRatioPreset,
    val starterG: Double,
    val flourG: Double,
    val waterG: Double,
    val ambientTempC: Double,
    val notes: String = "",
)

@Serializable
data class BakeJournalEntry(
    val id: String,
    val formulaId: String,
    val formulaName: String,
    val bakedAtMs: Long,
    val totalWeightG: Double,
    val trueHydrationPercent: Double,
    val ambientTempC: Double,
    val humidityPercent: Int,
    val crumbRating: Int,
    val crustNotes: String,
    val crumbNotes: String,
    val photoUri: String = "",
    val formulaSnapshotJson: String = "",
)

@Serializable
enum class CrumbSymptom(val label: String) {
    GUMMY_CRUMB("Gummy / Wet Crumb"),
    DENSE_FLAT("Dense & Flat Loaf"),
    FOOLS_CRUMB("Fool's Crumb (Big Tunnels + Dense Base)"),
    OVERPROOFED_COLLAPSE("Overproofed / Pancaked"),
    NO_OVEN_SPRING("Weak Oven Spring / No Ear"),
    TOO_SOUR("Overly Sour / Acetic"),
    STICKY_UNMANAGEABLE("Too Sticky to Shape"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                GUMMY_CRUMB -> R.string.symptom_gummy_crumb
                DENSE_FLAT -> R.string.symptom_dense_flat
                FOOLS_CRUMB -> R.string.symptom_fools_crumb
                OVERPROOFED_COLLAPSE -> R.string.symptom_overproofed_collapse
                NO_OVEN_SPRING -> R.string.symptom_no_oven_spring
                TOO_SOUR -> R.string.symptom_too_sour
                STICKY_UNMANAGEABLE -> R.string.symptom_sticky_unmanageable
            }
}

data class CrumbDiagnosticRequest(
    val formulaName: String,
    val trueHydrationPercent: Double,
    val wholeGrainPercent: Double,
    val ambientTempC: Double,
    val bulkHours: Double,
    val starterRatio: StarterRatioPreset,
    val symptom: CrumbSymptom,
    val notes: String = "",
)

data class CrumbDiagnosticReport(
    val engineSource: String,
    val headline: String,
    val rootCause: String,
    val immediateFixes: List<String>,
    val nextBakeAdjustments: List<String>,
    val confidenceLabel: String,
)
