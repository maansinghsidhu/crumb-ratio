package io.appfactory.crumbratio.platform

import android.content.Context
import io.appfactory.crumbratio.data.preferences.UserPreferencesRepository
import io.appfactory.crumbratio.data.repository.BakeJournalRepository
import io.appfactory.crumbratio.data.repository.CrumbRatioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Zero-GMS, 100% FOSS no-op cloud sync repository.
 */
@Suppress("UNUSED_PARAMETER")
class PlatformCloudSyncRepository(
    context: Context,
    formulaRepository: CrumbRatioRepository,
    journalRepository: BakeJournalRepository,
    preferencesRepository: UserPreferencesRepository,
) : CloudSyncRepository {
    private val _syncState = MutableStateFlow(CloudSyncState())
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()
    override val isCloudSyncSupported: Boolean = false

    override suspend fun syncNow(uid: String): Result<CloudSyncState> =
        Result.failure(UnsupportedOperationException("FOSS builds use local JSON backup instead of cloud sync."))

    override suspend fun deleteUserCloudData(uid: String): Result<Unit> = Result.success(Unit)

    override fun resetLocalSyncMetadata() {
        _syncState.value = CloudSyncState()
    }
}
