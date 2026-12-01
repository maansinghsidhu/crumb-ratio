package io.appfactory.crumbratio.data.repository

import io.appfactory.crumbratio.data.local.CrumbRatioDatabase
import io.appfactory.crumbratio.data.local.toDomain
import io.appfactory.crumbratio.data.local.toEntity
import io.appfactory.crumbratio.domain.catalog.BundledFormulasCatalog
import io.appfactory.crumbratio.domain.engine.FermentationScheduleEngine
import io.appfactory.crumbratio.domain.model.ActiveBakeSession
import io.appfactory.crumbratio.domain.model.BakeJournalEntry
import io.appfactory.crumbratio.domain.model.BakeStageStatus
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.StarterFeedLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class CrumbRatioRepository(
    private val database: CrumbRatioDatabase,
) {
    val formulas: Flow<List<BreadFormula>> =
        database.formulaDao().observeAll().map { list -> list.map { it.toDomain() } }

    val activeBake: Flow<ActiveBakeSession?> =
        database.activeBakeDao().observeLatest().map { it?.toDomain() }

    val journalEntries: Flow<List<BakeJournalEntry>> =
        database.bakeJournalDao().observeAll().map { list -> list.map { it.toDomain() } }

    val starterFeedLogs: Flow<List<StarterFeedLog>> =
        database.starterFeedDao().observeRecent().map { list -> list.map { it.toDomain() } }

    suspend fun ensureBundledFormulasSeeded() = withContext(Dispatchers.IO) {
        val entities = BundledFormulasCatalog.all().map { it.toEntity() }
        database.formulaDao().insertAllIgnore(entities)
    }

    suspend fun saveFormula(formula: BreadFormula) = withContext(Dispatchers.IO) {
        database.formulaDao().upsert(formula.toEntity())
    }

    suspend fun importFormulas(formulas: List<BreadFormula>): Int = withContext(Dispatchers.IO) {
        var imported = 0
        formulas.forEach { formula ->
            val clean =
                if (formula.id.isBlank()) {
                    formula.copy(id = "custom-${UUID.randomUUID()}", isBundled = false)
                } else {
                    formula.copy(isBundled = false)
                }
            database.formulaDao().upsert(clean.toEntity())
            imported++
        }
        imported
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
        database.activeBakeDao().clearAll()
        database.activeBakeDao().upsert(session.toEntity())
        session
    }

    suspend fun markCurrentStageDone(nowMs: Long = System.currentTimeMillis()): ActiveBakeSession? =
        withContext(Dispatchers.IO) {
            val current = database.activeBakeDao().getLatestSnapshot()?.toDomain() ?: return@withContext null
            val idx = current.currentStageIndex.coerceIn(0, (current.stages.size - 1).coerceAtLeast(0))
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

    suspend fun addJournalEntry(entry: BakeJournalEntry) = withContext(Dispatchers.IO) {
        database.bakeJournalDao().upsert(entry.toEntity())
    }

    suspend fun deleteJournalEntry(id: String) = withContext(Dispatchers.IO) {
        database.bakeJournalDao().deleteById(id)
    }

    suspend fun addStarterFeedLog(log: StarterFeedLog) = withContext(Dispatchers.IO) {
        database.starterFeedDao().upsert(log.toEntity())
    }

    suspend fun deleteStarterFeedLog(id: String) = withContext(Dispatchers.IO) {
        database.starterFeedDao().deleteById(id)
    }
}
