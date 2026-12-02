package io.appfactory.crumbratio.platform

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Zero-GMS, 100% FOSS local-only account repository for F-Droid and GitHub Releases.
 */
@Suppress("UNUSED_PARAMETER")
class PlatformAccountAuthRepository(context: Context) : AccountAuthRepository {
    private val _accountState = MutableStateFlow<AccountState>(AccountState.SignedOut)
    override val accountState: StateFlow<AccountState> = _accountState.asStateFlow()
    override val isFirebaseConfigured: Boolean = false
    override val capabilities: AuthCapabilities =
        AuthCapabilities(
            isSignInSupported = false,
            isEmailAuthSupported = false,
            isCloudSyncSupported = false,
            isLiveFirebaseConfigured = false,
        )

    override suspend fun signInWithGoogle(activity: Activity?): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException("FOSS builds operate 100% offline with local JSON backups."))

    override suspend fun signInWithEmail(email: String, password: String): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException("FOSS builds operate 100% offline with local JSON backups."))

    override suspend fun createAccountWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException("FOSS builds operate 100% offline with local JSON backups."))

    override suspend fun sendPasswordReset(email: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("FOSS builds operate 100% offline."))

    override suspend fun reauthenticateWithGoogle(activity: Activity?): Result<Unit> = Result.success(Unit)

    override suspend fun reauthenticateWithEmail(password: String): Result<Unit> = Result.success(Unit)

    override suspend fun deleteAccount(onDeleteCloudData: suspend (uid: String) -> Result<Unit>): DeleteAccountResult {
        _accountState.value = AccountState.SignedOut
        return DeleteAccountResult.Success
    }

    override suspend fun signOut() {
        _accountState.value = AccountState.SignedOut
    }
}
