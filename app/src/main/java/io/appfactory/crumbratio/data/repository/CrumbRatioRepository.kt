package io.appfactory.crumbratio.data.repository

import androidx.room.withTransaction
import io.appfactory.crumbratio.data.local.CrumbRatioDatabase
import io.appfactory.crumbratio.data.local.toDomain
import io.appfactory.crumbratio.data.local.toEntity
import io.appfactory.crumbratio.domain.catalog.BundledFormulasCatalog
import io.appfactory.crumbratio.domain.engine.FermentationScheduleEngine
import io.appfactory.crumbratio.domain.model.ActiveBakeSession
import io.appfactory.crumbratio.domain.model.BakeStageStatus
import io.appfactory.crumbratio.domain.model.BreadFormula
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class CrumbRatioRepository(private val database: CrumbRatioDatabase) {
    private val bundledIds: Set<String> by lazy { BundledFormulasCatalog.all().map { it.id }.toSet() }

    val formulas: Flow<List<BreadFormula>> =
        database.formulaDao().observeAll().map { list -> list.map { it.toDomain() } }.flowOn(Dispatchers.Default)

    val activeBake: Flow<ActiveBakeSession?> =
        database.activeBakeDao().observeLatest().map { it?.toDomain() }.flowOn(Dispatchers.Default)

    suspend fun ensureBundledFormulasSeeded() = withContext(Dispatchers.IO) {
        val entities = BundledFormulasCatalog.all().map { it.toEntity() }
        database.formulaDao().insertAllIgnore(entities)
    }

    suspend fun saveFormula(formula: BreadFormula) = withContext(Dispatchers.IO) {
        database.formulaDao().upsert(formula.toEntity())
    }

    suspend fun importFormulas(formulas: List<BreadFormula>): Int = withContext(Dispatchers.IO) {
        val valid =
            formulas
                .take(MAX_IMPORT_FORMULAS)
                .mapNotNull { sanitizeImportedFormula(it, bundledIds) }
        database.withTransaction {
            valid.forEach { clean ->
                database.formulaDao().upsert(clean.toEntity())
            }
        }
        valid.size
    }

    suspend fun toggleFavorite(id: String, favorite: Boolean) = withContext(Dispatchers.IO) {
        database.formulaDao().setFavorite(id, favorite)
    }

    suspend fun deleteCustomFormula(id: String) = withContext(Dispatchers.IO) {
        database.formulaDao().deleteCustomById(id)
    }

    suspend fun startBakeSession(
        formula: BreadFormula,
        targetTotalWeightG: Double,
        ambientTempC: Double,
        nowMs: Long = System.currentTimeMillis(),
    ): ActiveBakeSession = withContext(Dispatchers.IO) {
        val stages = FermentationScheduleEngine.buildBakeStages(formula, ambientTempC)
        val firstDurationMs = (stages.firstOrNull()?.durationMinutes ?: 30) * 60_000L
        val session =
            ActiveBakeSession(
                id = "bake-${UUID.randomUUID()}",
                formulaId = formula.id,
                formulaName = formula.name,
                startedAtMs = nowMs,
                targetTotalWeightG = targetTotalWeightG,
                ambientTempC = ambientTempC,
                stages = stages,
                currentStageIndex = 0,
                nextStageTriggerMs = nowMs + firstDurationMs,
                isPaused = false,
                remainingSecondsWhenPaused = 0,
            )
        database.withTransaction {
            database.activeBakeDao().clearAll()
            database.activeBakeDao().upsert(session.toEntity())
        }
        session
    }

    suspend fun markCurrentStageDone(nowMs: Long = System.currentTimeMillis()): ActiveBakeSession? =
        withContext(Dispatchers.IO) {
            val current = database.activeBakeDao().getLatestSnapshot()?.toDomain() ?: return@withContext null
            if (current.stages.isEmpty() || current.currentStageIndex >= current.stages.size) {
                return@withContext current
            }
            val idx = current.currentStageIndex.coerceIn(0, current.stages.size - 1)
            val nextIdx = (idx + 1).coerceAtMost(current.stages.size)
            val updatedStages =
                current.stages.mapIndexed { i, stage ->
                    when {
                        i <= idx -> stage.copy(status = BakeStageStatus.DONE)
                        i == nextIdx -> stage.copy(status = BakeStageStatus.ACTIVE)
                        else -> stage
                    }
                }
            val nextDurationMs =
                updatedStages.getOrNull(nextIdx)?.durationMinutes?.times(60_000L) ?: 0L
            val updated =
                current.copy(
                    stages = updatedStages,
                    currentStageIndex = nextIdx,
                    nextStageTriggerMs = if (nextDurationMs > 0L) nowMs + nextDurationMs else nowMs,
                    isPaused = false,
                    remainingSecondsWhenPaused = 0,
                )
            database.activeBakeDao().upsert(updated.toEntity())
            updated
        }

    suspend fun snoozeActiveStageMinutes(
        minutes: Int = 15,
        nowMs: Long = System.currentTimeMillis(),
    ): ActiveBakeSession? = withContext(Dispatchers.IO) {
        val current = database.activeBakeDao().getLatestSnapshot()?.toDomain() ?: return@withContext null
        val addMs = minutes * 60_000L
        val updated =
            if (current.isPaused) {
                current.copy(remainingSecondsWhenPaused = current.remainingSecondsWhenPaused + minutes * 60)
            } else {
                val base = maxOf(current.nextStageTriggerMs, nowMs)
                current.copy(nextStageTriggerMs = base + addMs)
            }
        database.activeBakeDao().upsert(updated.toEntity())
        updated
    }

    suspend fun togglePauseActiveBake(nowMs: Long = System.currentTimeMillis()): ActiveBakeSession? =
        withContext(Dispatchers.IO) {
            val current = database.activeBakeDao().getLatestSnapshot()?.toDomain() ?: return@withContext null
            val updated =
                if (current.isPaused) {
                    current.copy(
                        isPaused = false,
                        nextStageTriggerMs = nowMs + current.remainingSecondsWhenPaused * 1000L,
                        remainingSecondsWhenPaused = 0,
                    )
                } else {
                    val remSec = ((current.nextStageTriggerMs - nowMs) / 1000L).coerceAtLeast(0L).toInt()
                    current.copy(isPaused = true, remainingSecondsWhenPaused = remSec)
                }
            database.activeBakeDao().upsert(updated.toEntity())
            updated
        }

    suspend fun clearActiveBake() = withContext(Dispatchers.IO) {
        database.activeBakeDao().clearAll()
    }

    companion object {
        private const val MAX_IMPORT_FORMULAS = 500
    }
}

private fun sanitizeImportedFormula(formula: BreadFormula, bundledIds: Set<String>): BreadFormula? {
    val cleanName = formula.name.trim().take(120)
    if (cleanName.isBlank()) return null
    val safeId =
        if (formula.id.isBlank() || formula.id in bundledIds) {
            "custom-${UUID.randomUUID().toString().take(8)}"
        } else {
            formula.id.take(120)
        }
    return formula.copy(
        id = safeId,
        name = cleanName,
        description = formula.description.trim().take(500),
        waterPercent = formula.waterPercent.takeIf { it.isFinite() }?.coerceIn(35.0, 125.0) ?: 75.0,
        saltPercent = formula.saltPercent.takeIf { it.isFinite() }?.coerceIn(0.0, 5.0) ?: 2.0,
        defaultTotalWeightG =
        formula.defaultTotalWeightG.takeIf { it.isFinite() }?.coerceIn(100.0, 50000.0) ?: 900.0,
        defaultLoafCount = formula.defaultLoafCount.coerceIn(1, 48),
        isBundled = false,
    )
}
