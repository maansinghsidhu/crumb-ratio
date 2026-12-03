package io.appfactory.crumbratio.platform

import androidx.annotation.StringRes
import io.appfactory.crumbratio.R
import kotlinx.coroutines.flow.StateFlow

enum class CloudSyncStatus(val label: String) {
    IDLE("Ready"),
    SYNCING("Syncing..."),
    SYNCED("Synced"),
    ERROR("Sync Paused"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                IDLE -> R.string.sync_status_idle
                SYNCING -> R.string.sync_status_syncing
                SYNCED -> R.string.sync_status_synced
                ERROR -> R.string.sync_status_error
            }
}

data class CloudSyncState(
    val status: CloudSyncStatus = CloudSyncStatus.IDLE,
    val lastSyncedAtMs: Long? = null,
    val syncedFormulaCount: Int = 0,
    val syncedJournalCount: Int = 0,
    val lastError: String? = null,
)

/**
 * Optional cloud backup repository.
 * `play` writes owner-scoped backups to the isolated `crumb-ratio` Named Firestore Database.
 * `foss` keeps all data 100% local on-device with zero network or Firebase dependencies.
 */
interface CloudSyncRepository {
    val syncState: StateFlow<CloudSyncState>
    val isCloudSyncSupported: Boolean

    suspend fun syncNow(uid: String): Result<CloudSyncState>

    suspend fun deleteUserCloudData(uid: String): Result<Unit>

    fun resetLocalSyncMetadata()
}
