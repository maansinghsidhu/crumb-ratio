package io.appfactory.crumbratio.data.repository

import io.appfactory.crumbratio.data.local.CrumbRatioDatabase
import io.appfactory.crumbratio.data.local.toDomain
import io.appfactory.crumbratio.data.local.toEntity
import io.appfactory.crumbratio.domain.model.BakeJournalEntry
import io.appfactory.crumbratio.domain.model.StarterFeedLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class BakeJournalRepository(private val database: CrumbRatioDatabase) {
    val journalEntries: Flow<List<BakeJournalEntry>> =
        database.bakeJournalDao().observeAll().map { list -> list.map { it.toDomain() } }.flowOn(Dispatchers.Default)

    val starterFeedLogs: Flow<List<StarterFeedLog>> =
        database.starterFeedDao().observeRecent().map { list -> list.map { it.toDomain() } }.flowOn(Dispatchers.Default)

    suspend fun addJournalEntry(entry: BakeJournalEntry) = withContext(Dispatchers.IO) {
        database.bakeJournalDao().upsert(entry.toEntity())
    }

    suspend fun deleteJournalEntry(id: String) = withContext(Dispatchers.IO) {
        database.bakeJournalDao().deleteById(id)
    }

    suspend fun addStarterFeedLog(log: StarterFeedLog) = withContext(Dispatchers.IO) {
        database.starterFeedDao().upsert(log.toEntity())
    }
}
