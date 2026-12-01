package io.appfactory.crumbratio.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.appfactory.crumbratio.domain.model.ActiveBakeSession
import io.appfactory.crumbratio.domain.model.BakeJournalEntry
import io.appfactory.crumbratio.domain.model.BakeStage
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.FlourIngredient
import io.appfactory.crumbratio.domain.model.FormulaCategory
import io.appfactory.crumbratio.domain.model.InclusionIngredient
import io.appfactory.crumbratio.domain.model.PrefermentSpec
import io.appfactory.crumbratio.domain.model.StarterFeedLog
import io.appfactory.crumbratio.domain.model.StarterRatioPreset
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val roomJson =
    Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

@Entity(tableName = "formulas")
data class FormulaEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val description: String,
    val floursJson: String,
    val waterPercent: Double,
    val prefermentJson: String,
    val saltPercent: Double,
    val instantYeastPercent: Double,
    val oilButterPercent: Double,
    val sugarHoneyPercent: Double,
    val inclusionsJson: String,
    val defaultTotalWeightG: Double,
    val defaultLoafCount: Int,
    val defaultBulkMinutes: Int,
    val defaultFoldCount: Int,
    val defaultFoldIntervalMinutes: Int,
    val defaultColdRetardHours: Int,
    val targetDdtC: Double,
    val bakeTempC: Int,
    val isBundled: Boolean,
    val isFavorite: Boolean,
    val createdAtMs: Long,
)

@Entity(tableName = "active_bake_sessions")
data class ActiveBakeEntity(
    @PrimaryKey val id: String,
    val formulaId: String,
    val formulaName: String,
    val startedAtMs: Long,
    val targetTotalWeightG: Double,
    val ambientTempC: Double,
    val stagesJson: String,
    val currentStageIndex: Int,
    val nextStageTriggerMs: Long,
    val isPaused: Boolean,
    val remainingSecondsWhenPaused: Int,
)

@Entity(tableName = "bake_journal_entries")
data class BakeJournalEntity(
    @PrimaryKey val id: String,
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
    val photoUri: String,
    val formulaSnapshotJson: String,
)

@Entity(tableName = "starter_feed_logs")
data class StarterFeedEntity(
    @PrimaryKey val id: String,
    val fedAtMs: Long,
    val ratioName: String,
    val starterG: Double,
    val flourG: Double,
    val waterG: Double,
    val ambientTempC: Double,
    val notes: String,
)

fun BreadFormula.toEntity(): FormulaEntity =
    FormulaEntity(
        id = id,
        name = name,
        category = category.name,
        description = description,
        floursJson = roomJson.encodeToString(flours),
        waterPercent = waterPercent,
        prefermentJson = roomJson.encodeToString(preferment),
        saltPercent = saltPercent,
        instantYeastPercent = instantYeastPercent,
        oilButterPercent = oilButterPercent,
        sugarHoneyPercent = sugarHoneyPercent,
        inclusionsJson = roomJson.encodeToString(inclusions),
        defaultTotalWeightG = defaultTotalWeightG,
        defaultLoafCount = defaultLoafCount,
        defaultBulkMinutes = defaultBulkMinutes,
        defaultFoldCount = defaultFoldCount,
        defaultFoldIntervalMinutes = defaultFoldIntervalMinutes,
        defaultColdRetardHours = defaultColdRetardHours,
        targetDdtC = targetDdtC,
        bakeTempC = bakeTempC,
        isBundled = isBundled,
        isFavorite = isFavorite,
        createdAtMs = createdAtMs,
    )

fun FormulaEntity.toDomain(): BreadFormula =
    BreadFormula(
        id = id,
        name = name,
        category = runCatching { FormulaCategory.valueOf(category) }.getOrDefault(FormulaCategory.SOURDOUGH),
        description = description,
        flours = runCatching { roomJson.decodeFromString<List<FlourIngredient>>(floursJson) }.getOrDefault(emptyList()),
        waterPercent = waterPercent,
        preferment =
            runCatching { roomJson.decodeFromString<PrefermentSpec>(prefermentJson) }
                .getOrDefault(PrefermentSpec()),
        saltPercent = saltPercent,
        instantYeastPercent = instantYeastPercent,
        oilButterPercent = oilButterPercent,
        sugarHoneyPercent = sugarHoneyPercent,
        inclusions =
            runCatching { roomJson.decodeFromString<List<InclusionIngredient>>(inclusionsJson) }
                .getOrDefault(emptyList()),
        defaultTotalWeightG = defaultTotalWeightG,
        defaultLoafCount = defaultLoafCount,
        defaultBulkMinutes = defaultBulkMinutes,
        defaultFoldCount = defaultFoldCount,
        defaultFoldIntervalMinutes = defaultFoldIntervalMinutes,
        defaultColdRetardHours = defaultColdRetardHours,
        targetDdtC = targetDdtC,
        bakeTempC = bakeTempC,
        isBundled = isBundled,
        isFavorite = isFavorite,
        createdAtMs = createdAtMs,
    )

fun ActiveBakeSession.toEntity(): ActiveBakeEntity =
    ActiveBakeEntity(
        id = id,
        formulaId = formulaId,
        formulaName = formulaName,
        startedAtMs = startedAtMs,
        targetTotalWeightG = targetTotalWeightG,
        ambientTempC = ambientTempC,
        stagesJson = roomJson.encodeToString(stages),
        currentStageIndex = currentStageIndex,
        nextStageTriggerMs = nextStageTriggerMs,
        isPaused = isPaused,
        remainingSecondsWhenPaused = remainingSecondsWhenPaused,
    )

fun ActiveBakeEntity.toDomain(): ActiveBakeSession =
    ActiveBakeSession(
        id = id,
        formulaId = formulaId,
        formulaName = formulaName,
        startedAtMs = startedAtMs,
        targetTotalWeightG = targetTotalWeightG,
        ambientTempC = ambientTempC,
        stages = runCatching { roomJson.decodeFromString<List<BakeStage>>(stagesJson) }.getOrDefault(emptyList()),
        currentStageIndex = currentStageIndex,
        nextStageTriggerMs = nextStageTriggerMs,
        isPaused = isPaused,
        remainingSecondsWhenPaused = remainingSecondsWhenPaused,
    )

fun BakeJournalEntry.toEntity(): BakeJournalEntity =
    BakeJournalEntity(
        id = id,
        formulaId = formulaId,
        formulaName = formulaName,
        bakedAtMs = bakedAtMs,
        totalWeightG = totalWeightG,
        trueHydrationPercent = trueHydrationPercent,
        ambientTempC = ambientTempC,
        humidityPercent = humidityPercent,
        crumbRating = crumbRating,
        crustNotes = crustNotes,
        crumbNotes = crumbNotes,
        photoUri = photoUri,
        formulaSnapshotJson = formulaSnapshotJson,
    )

fun BakeJournalEntity.toDomain(): BakeJournalEntry =
    BakeJournalEntry(
        id = id,
        formulaId = formulaId,
        formulaName = formulaName,
        bakedAtMs = bakedAtMs,
        totalWeightG = totalWeightG,
        trueHydrationPercent = trueHydrationPercent,
        ambientTempC = ambientTempC,
        humidityPercent = humidityPercent,
        crumbRating = crumbRating,
        crustNotes = crustNotes,
        crumbNotes = crumbNotes,
        photoUri = photoUri,
        formulaSnapshotJson = formulaSnapshotJson,
    )

fun StarterFeedLog.toEntity(): StarterFeedEntity =
    StarterFeedEntity(
        id = id,
        fedAtMs = fedAtMs,
        ratioName = ratio.name,
        starterG = starterG,
        flourG = flourG,
        waterG = waterG,
        ambientTempC = ambientTempC,
        notes = notes,
    )

fun StarterFeedEntity.toDomain(): StarterFeedLog =
    StarterFeedLog(
        id = id,
        fedAtMs = fedAtMs,
        ratio = runCatching { StarterRatioPreset.valueOf(ratioName) }.getOrDefault(StarterRatioPreset.ONE_TWO_TWO),
        starterG = starterG,
        flourG = flourG,
        waterG = waterG,
        ambientTempC = ambientTempC,
        notes = notes,
    )
