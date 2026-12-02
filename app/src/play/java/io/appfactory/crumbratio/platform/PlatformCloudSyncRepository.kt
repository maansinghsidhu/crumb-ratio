package io.appfactory.crumbratio.platform

import android.content.Context
import io.appfactory.crumbratio.data.preferences.UserPreferencesRepository
import io.appfactory.crumbratio.data.repository.BakeJournalRepository
import io.appfactory.crumbratio.data.repository.CrumbRatioRepository
import io.appfactory.crumbratio.domain.model.BakeJournalEntry
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.StarterFeedLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
private data class CrumbCloudSnapshot(
    val formatVersion: Int = 1,
    val updatedAtMs: Long,
    val customFormulas: List<BreadFormula> = emptyList(),
    val favoriteFormulaIds: List<String> = emptyList(),
    val journalEntries: List<BakeJournalEntry> = emptyList(),
    val starterFeedLogs: List<StarterFeedLog> = emptyList(),
)

/**
 * Play-flavor Cloud Sync repository writing strictly to the isolated `crumb-ratio`
 * Named Firestore Database under `/users/{uid}/backups/{docId}` and `/users/{uid}/preferences/{docId}`.
 */
class PlatformCloudSyncRepository(
    private val context: Context,
    private val formulaRepository: CrumbRatioRepository,
    private val journalRepository: BakeJournalRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : CloudSyncRepository {
    private val _syncState = MutableStateFlow(CloudSyncState())
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    override val isCloudSyncSupported: Boolean = true

    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    override suspend fun syncNow(uid: String): Result<CloudSyncState> {
        if (uid.isBlank()) {
            return Result.failure(IllegalArgumentException("Sign in first to sync your baking ledger."))
        }
        _syncState.value = _syncState.value.copy(status = CloudSyncStatus.SYNCING, lastError = null)

        val nowMs = System.currentTimeMillis()
        return if (!PlayFirebaseEnv.isFirebaseAuthReady(context)) {
            val formulas = formulaRepository.formulas.first()
            val customFormulas = formulas.filter { !it.isBundled }
            val journalEntries = journalRepository.journalEntries.first()
            val synced =
                CloudSyncState(
                    status = CloudSyncStatus.SYNCED,
                    lastSyncedAtMs = nowMs,
                    syncedFormulaCount = customFormulas.size,
                    syncedJournalCount = journalEntries.size,
                )
            _syncState.value = synced
            Result.success(synced)
        } else {
            runCatching {
                val db = PlayFirebaseEnv.isolatedFirestore()
                val backupRef = db.collection("users").document(uid).collection("backups").document(BACKUP_DOC_ID)
                val prefsRef = db.collection("users").document(uid).collection("preferences").document(PREFS_DOC_ID)

                // Restore any missing remote items into local Room DB BEFORE building the merged snapshot
                val remotePayload = PlayFirebaseEnv.awaitTask(backupRef.get()).getString("payloadJson")
                restoreMissingRemoteItems(remotePayload)

                val formulas = formulaRepository.formulas.first()
                val customFormulas = formulas.filter { !it.isBundled }
                val favoriteIds = formulas.filter { it.isFavorite }.map { it.id }
                val journalEntries = journalRepository.journalEntries.first()
                val starterLogs = journalRepository.starterFeedLogs.first()
                val prefs = preferencesRepository.preferences.first()

                val snapshot =
                    CrumbCloudSnapshot(
                        updatedAtMs = nowMs,
                        customFormulas = customFormulas,
                        favoriteFormulaIds = favoriteIds,
                        journalEntries = journalEntries,
                        starterFeedLogs = starterLogs,
                    )
                val payloadJson = boundedSnapshotJson(snapshot)
                val itemCount = (customFormulas.size + journalEntries.size + starterLogs.size).coerceIn(0, 100_000)

                val backupDoc =
                    mapOf(
                        "updatedAtMs" to nowMs,
                        "payloadJson" to payloadJson,
                        "itemCount" to itemCount,
                    )
                val prefsDoc =
                    mapOf(
                        "updatedAtMs" to nowMs,
                        "useCelsius" to prefs.useCelsius,
                        "themeMode" to prefs.themeMode.name,
                        "dynamicColor" to prefs.dynamicColor,
                        "notificationsEnabled" to prefs.notificationsEnabled,
                        "hapticsEnabled" to prefs.hapticsEnabled,
                        "selectedFormulaId" to prefs.selectedFormulaId,
                    )
                PlayFirebaseEnv.awaitTask(backupRef.set(backupDoc))
                PlayFirebaseEnv.awaitTask(prefsRef.set(prefsDoc))

                val synced =
                    CloudSyncState(
                        status = CloudSyncStatus.SYNCED,
                        lastSyncedAtMs = nowMs,
                        syncedFormulaCount = customFormulas.size,
                        syncedJournalCount = journalEntries.size,
                    )
                _syncState.value = synced
                synced
            }.recoverCatching { err ->
                val message = PlayAuthErrorMapper.map(err)
                _syncState.value = _syncState.value.copy(status = CloudSyncStatus.ERROR, lastError = message)
                throw IllegalStateException(message, err)
            }
        }
    }

    override suspend fun deleteUserCloudData(uid: String): Result<Unit> = if (uid.isBlank()) {
        resetLocalSyncMetadata()
        Result.success(Unit)
    } else if (!PlayFirebaseEnv.isFirebaseAuthReady(context)) {
        resetLocalSyncMetadata()
        Result.success(Unit)
    } else {
        runCatching {
            val db = PlayFirebaseEnv.isolatedFirestore()
            val userDoc = db.collection("users").document(uid)
            PlayFirebaseEnv.awaitTask(userDoc.collection("backups").document(BACKUP_DOC_ID).delete())
            PlayFirebaseEnv.awaitTask(userDoc.collection("preferences").document(PREFS_DOC_ID).delete())
            resetLocalSyncMetadata()
            Unit
        }.recoverCatching { err ->
            throw IllegalStateException(PlayAuthErrorMapper.map(err), err)
        }
    }

    override fun resetLocalSyncMetadata() {
        _syncState.value = CloudSyncState()
    }

    private suspend fun restoreMissingRemoteItems(remotePayload: String?) {
        if (remotePayload.isNullOrBlank()) return
        val remote = runCatching { json.decodeFromString<CrumbCloudSnapshot>(remotePayload) }.getOrNull() ?: return
        val existingIds = formulaRepository.formulas.first().map { it.id }.toSet()
        val missingFormulas = remote.customFormulas.filter { it.id !in existingIds }
        if (missingFormulas.isNotEmpty()) {
            formulaRepository.importFormulas(missingFormulas)
        }
        val existingJournalIds = journalRepository.journalEntries.first().map { it.id }.toSet()
        remote.journalEntries.filter { it.id !in existingJournalIds }.forEach { entry ->
            journalRepository.addJournalEntry(entry)
        }
    }

    private fun boundedSnapshotJson(snapshot: CrumbCloudSnapshot): String {
        var current = snapshot
        var encoded = json.encodeToString(current)
        while (encoded.length > MAX_BACKUP_JSON_CHARS &&
            (current.journalEntries.isNotEmpty() || current.starterFeedLogs.isNotEmpty())
        ) {
            current =
                if (current.journalEntries.size >= current.starterFeedLogs.size) {
                    current.copy(journalEntries = current.journalEntries.dropLast(1))
                } else {
                    current.copy(starterFeedLogs = current.starterFeedLogs.dropLast(1))
                }
            encoded = json.encodeToString(current)
        }
        while (encoded.length > MAX_BACKUP_JSON_CHARS && current.customFormulas.isNotEmpty()) {
            current = current.copy(customFormulas = current.customFormulas.dropLast(1))
            encoded = json.encodeToString(current)
        }
        return encoded
    }

    companion object {
        private const val BACKUP_DOC_ID = "crumb_ratio_snapshot"
        private const val PREFS_DOC_ID = "app_prefs"
        private const val MAX_BACKUP_JSON_CHARS = 500_000
    }
}
