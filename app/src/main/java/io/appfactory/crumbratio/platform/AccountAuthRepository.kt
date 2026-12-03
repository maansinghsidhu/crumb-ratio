package io.appfactory.crumbratio.platform

import android.app.Activity
import androidx.annotation.StringRes
import io.appfactory.crumbratio.R
import kotlinx.coroutines.flow.StateFlow

enum class AuthProvider(val label: String) {
    GOOGLE("Google"),
    EMAIL("Email & Password"),
    LOCAL_PREVIEW("Local Preview"),
    FOSS_LOCAL("Offline Device"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                GOOGLE -> R.string.auth_provider_google
                EMAIL -> R.string.auth_provider_email
                LOCAL_PREVIEW -> R.string.auth_provider_local_preview
                FOSS_LOCAL -> R.string.auth_provider_foss_local
            }
}

sealed interface AccountState {
    data object SignedOut : AccountState

    data class SignedIn(
        val uid: String,
        val displayName: String,
        val email: String,
        val provider: AuthProvider,
        val isPreviewSession: Boolean = false,
    ) : AccountState {
        val initials: String
            get() {
                val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                return when {
                    parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
                    parts.size == 1 -> parts[0].take(2).uppercase()
                    email.isNotBlank() -> email.take(2).uppercase()
                    else -> "CR"
                }
            }
    }
}

data class AuthCapabilities(
    val isSignInSupported: Boolean,
    val isEmailAuthSupported: Boolean,
    val isCloudSyncSupported: Boolean,
    val isLiveFirebaseConfigured: Boolean,
)

sealed interface DeleteAccountResult {
    data object Success : DeleteAccountResult

    data class RequiresRecentLogin(val message: String) : DeleteAccountResult

    data class Failure(val message: String) : DeleteAccountResult
}

/**
 * Optional Google OAuth + Email/Password + Firebase Auth abstraction.
 * Never blocks offline-first launch; `foss` operates 100% offline and
 * `play` uses Credential Manager + tenant-isolated Firebase Auth (with preview fallback until configured).
 */
interface AccountAuthRepository {
    val accountState: StateFlow<AccountState>
    val capabilities: AuthCapabilities
    val isFirebaseConfigured: Boolean

    suspend fun signInWithGoogle(activity: Activity? = null): Result<AccountState.SignedIn>

    suspend fun signInWithEmail(email: String, password: String): Result<AccountState.SignedIn>

    suspend fun createAccountWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn>

    suspend fun sendPasswordReset(email: String): Result<Unit>

    suspend fun reauthenticateWithGoogle(activity: Activity? = null): Result<Unit>

    suspend fun reauthenticateWithEmail(password: String): Result<Unit>

    suspend fun deleteAccount(onDeleteCloudData: suspend (uid: String) -> Result<Unit>): DeleteAccountResult

    suspend fun signOut()
}
