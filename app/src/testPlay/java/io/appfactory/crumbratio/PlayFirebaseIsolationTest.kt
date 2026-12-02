package io.appfactory.crumbratio

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import io.appfactory.crumbratio.data.local.CrumbRatioDatabase
import io.appfactory.crumbratio.data.preferences.UserPreferencesRepository
import io.appfactory.crumbratio.data.repository.BakeJournalRepository
import io.appfactory.crumbratio.data.repository.CrumbRatioRepository
import io.appfactory.crumbratio.platform.AccountState
import io.appfactory.crumbratio.platform.CloudSyncState
import io.appfactory.crumbratio.platform.CloudSyncStatus
import io.appfactory.crumbratio.platform.DeleteAccountResult
import io.appfactory.crumbratio.platform.DistributionInfo
import io.appfactory.crumbratio.platform.PlatformAccountAuthRepository
import io.appfactory.crumbratio.platform.PlatformCloudSyncRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
class PlayFirebaseIsolationTest {
    @Test
    fun playFlavorBuildConfigAndDistributionMatchIsolatedFirebaseResources() {
        assertFalse(DistributionInfo.IS_FOSS)
        assertEquals("Google Play", DistributionInfo.CHANNEL)
        assertEquals("crumb-ratio-6wozd", BuildConfig.FIREBASE_TENANT_ID)
        assertEquals("crumb-ratio", BuildConfig.FIRESTORE_DATABASE_ID)
    }

    @Test
    fun platformAccountAuthRepositoryPreviewFallbackHandlesAllAccountFlows() = runTest {
        val repo = PlatformAccountAuthRepository(RuntimeEnvironment.getApplication())
        assertFalse(repo.isFirebaseConfigured)
        assertTrue(repo.capabilities.isSignInSupported)
        assertEquals(AccountState.SignedOut, repo.accountState.value)

        val googleResult = repo.signInWithGoogle()
        assertTrue(googleResult.isSuccess)
        assertTrue(repo.accountState.value is AccountState.SignedIn)

        repo.signOut()
        assertEquals(AccountState.SignedOut, repo.accountState.value)

        assertTrue(repo.signInWithEmail("invalid-email", "secret123").isFailure)
        val emailResult = repo.signInWithEmail("baker@crumbratio.app", "secret123")
        assertTrue(emailResult.isSuccess)
        assertEquals("baker@crumbratio.app", emailResult.getOrThrow().email)

        val created = repo.createAccountWithEmail("Clara Hearth", "clara@crumbratio.app", "secret123")
        assertTrue(created.isSuccess)
        val signedIn = created.getOrThrow()
        assertEquals("Clara Hearth", signedIn.displayName)

        assertTrue(repo.sendPasswordReset("bad").isFailure)
        assertTrue(repo.sendPasswordReset("clara@crumbratio.app").isSuccess)
        assertTrue(repo.reauthenticateWithGoogle().isSuccess)
        assertTrue(repo.reauthenticateWithEmail("123").isFailure)
        assertTrue(repo.reauthenticateWithEmail("secret123").isSuccess)

        var deletedUid: String? = null
        val deleteResult =
            repo.deleteAccount { uid ->
                deletedUid = uid
                Result.success(Unit)
            }
        assertEquals(DeleteAccountResult.Success, deleteResult)
        assertEquals(signedIn.uid, deletedUid)
        assertEquals(AccountState.SignedOut, repo.accountState.value)
    }

    @Test
    fun platformCloudSyncRepositorySyncsDeletesAndResetsMetadata() = runTest {
        val context = RuntimeEnvironment.getApplication()
        val database =
            Room
                .inMemoryDatabaseBuilder(context, CrumbRatioDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(Files.createTempDirectory("ds-play-sync").toFile(), "prefs.preferences_pb")
            }

        try {
            val syncRepo =
                PlatformCloudSyncRepository(
                    context = context,
                    formulaRepository = CrumbRatioRepository(database),
                    journalRepository = BakeJournalRepository(database),
                    preferencesRepository = UserPreferencesRepository(dataStore),
                )

            assertTrue(syncRepo.syncNow("").isFailure)

            val synced = syncRepo.syncNow("preview-baker-1").getOrThrow()
            assertEquals(CloudSyncStatus.SYNCED, synced.status)
            assertNotNull(synced.lastSyncedAtMs)
            assertEquals(CloudSyncStatus.SYNCED, syncRepo.syncState.value.status)

            assertTrue(syncRepo.deleteUserCloudData("preview-baker-1").isSuccess)
            assertEquals(CloudSyncStatus.IDLE, syncRepo.syncState.value.status)
            assertNull(syncRepo.syncState.value.lastSyncedAtMs)

            assertTrue(syncRepo.syncNow("preview-baker-1").isSuccess)
            assertEquals(CloudSyncStatus.SYNCED, syncRepo.syncState.value.status)
            syncRepo.resetLocalSyncMetadata()
            assertEquals(CloudSyncState(), syncRepo.syncState.value)
        } finally {
            database.close()
        }
    }
}
