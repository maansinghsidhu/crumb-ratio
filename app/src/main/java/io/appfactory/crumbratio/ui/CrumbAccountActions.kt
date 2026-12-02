package io.appfactory.crumbratio.ui

import android.app.Activity
import android.content.Context
import io.appfactory.crumbratio.AppContainer
import io.appfactory.crumbratio.platform.AccountState
import io.appfactory.crumbratio.platform.DeleteAccountResult
import io.appfactory.crumbratio.platform.RecipeCardExporter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Coordinates optional account auth, cloud sync, re-authentication, and
 * Play-compliant delete-account operations for [CrumbRatioViewModel].
 */
class CrumbAccountActions(
    private val container: AppContainer,
    private val scope: CoroutineScope,
    private val uiState: MutableStateFlow<CrumbRatioUiState>,
) {
    fun signInWithGoogle(activity: Activity?) {
        launchAuthCall(scope, uiState) {
            container.accountAuthRepository
                .signInWithGoogle(activity)
                .onSuccess { signedIn ->
                    uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            showAuthScreen = false,
                            authErrorMessage = null,
                            statusMessage = "Signed in as ${signedIn.displayName}.",
                        )
                    }
                }.onFailure { err -> uiState.applyAuthError(err) }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        launchAuthCall(scope, uiState) {
            container.accountAuthRepository
                .signInWithEmail(email, password)
                .onSuccess { signedIn ->
                    uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            showAuthScreen = false,
                            authErrorMessage = null,
                            statusMessage = "Welcome back, ${signedIn.displayName}.",
                        )
                    }
                }.onFailure { err -> uiState.applyAuthError(err) }
        }
    }

    fun createAccountWithEmail(displayName: String, email: String, password: String) {
        launchAuthCall(scope, uiState) {
            container.accountAuthRepository
                .createAccountWithEmail(displayName, email, password)
                .onSuccess { signedIn ->
                    uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            showAuthScreen = false,
                            authErrorMessage = null,
                            statusMessage = "Account created for ${signedIn.displayName}.",
                        )
                    }
                }.onFailure { err -> uiState.applyAuthError(err) }
        }
    }

    fun sendPasswordReset(email: String) {
        launchAuthCall(scope, uiState) {
            container.accountAuthRepository
                .sendPasswordReset(email)
                .onSuccess {
                    uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            authErrorMessage = null,
                            passwordResetSentTo = email.trim(),
                            statusMessage = "Password reset link sent to ${email.trim()}.",
                        )
                    }
                }.onFailure { err -> uiState.applyAuthError(err) }
        }
    }

    fun syncCloudNow() {
        val account = uiState.value.accountState as? AccountState.SignedIn
        if (account == null) {
            uiState.update { it.copy(showAuthScreen = true) }
            return
        }
        scope.launch {
            container.cloudSyncRepository
                .syncNow(account.uid)
                .onSuccess { synced ->
                    uiState.update {
                        it.copy(
                            statusMessage =
                            "Cloud backup synced (${synced.syncedFormulaCount} custom, " +
                                "${synced.syncedJournalCount} journal).",
                        )
                    }
                }.onFailure { err ->
                    uiState.update {
                        it.copy(statusMessage = err.message ?: "Cloud sync paused. Local data is safe.")
                    }
                }
        }
    }

    fun signOut() {
        scope.launch {
            container.accountAuthRepository.signOut()
            container.cloudSyncRepository.resetLocalSyncMetadata()
            uiState.update {
                it.copy(
                    requiresRecentLoginForDelete = false,
                    authErrorMessage = null,
                    statusMessage = "Signed out. Your local formulas and bake journal remain safe on this device.",
                )
            }
        }
    }

    fun deleteAccount() {
        launchAuthCall(scope, uiState) {
            when (
                val result =
                    container.accountAuthRepository.deleteAccount { uid ->
                        container.cloudSyncRepository.deleteUserCloudData(uid)
                    }
            ) {
                DeleteAccountResult.Success -> {
                    container.cloudSyncRepository.resetLocalSyncMetadata()
                    uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            requiresRecentLoginForDelete = false,
                            authErrorMessage = null,
                            statusMessage = "Cloud account deleted. Returned to offline guest mode.",
                        )
                    }
                }
                is DeleteAccountResult.RequiresRecentLogin -> {
                    uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            requiresRecentLoginForDelete = true,
                            authErrorMessage = result.message,
                        )
                    }
                }
                is DeleteAccountResult.Failure -> {
                    uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            authErrorMessage = result.message,
                            statusMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun reauthenticateAndDeleteWithGoogle(activity: Activity?) {
        launchAuthCall(scope, uiState) {
            container.accountAuthRepository
                .reauthenticateWithGoogle(activity)
                .onSuccess { deleteAccount() }
                .onFailure { err -> uiState.applyAuthError(err) }
        }
    }

    fun reauthenticateAndDeleteWithEmail(password: String) {
        launchAuthCall(scope, uiState) {
            container.accountAuthRepository
                .reauthenticateWithEmail(password)
                .onSuccess { deleteAccount() }
                .onFailure { err -> uiState.applyAuthError(err) }
        }
    }

    fun clearExportCache(context: Context) {
        scope.launch {
            val freed = RecipeCardExporter.clearExportCache(context)
            val label =
                if (freed >= 1024L) {
                    "${freed / 1024L} KB"
                } else {
                    "$freed B"
                }
            uiState.update { it.copy(statusMessage = "Cleared temporary export cache ($label freed).") }
        }
    }
}

private fun launchAuthCall(
    scope: CoroutineScope,
    uiState: MutableStateFlow<CrumbRatioUiState>,
    block: suspend () -> Unit,
) {
    uiState.update { it.copy(isAuthBusy = true, authErrorMessage = null, passwordResetSentTo = null) }
    scope.launch { block() }
}

private fun MutableStateFlow<CrumbRatioUiState>.applyAuthError(err: Throwable) {
    val message = err.message ?: "Unable to complete request. Please try again."
    update {
        it.copy(
            isAuthBusy = false,
            authErrorMessage = message,
        )
    }
}
