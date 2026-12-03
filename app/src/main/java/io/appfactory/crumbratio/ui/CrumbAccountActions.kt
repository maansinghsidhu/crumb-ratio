package io.appfactory.crumbratio.ui

import android.app.Activity
import android.content.Context
import io.appfactory.crumbratio.AppContainer
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.platform.AccountState
import io.appfactory.crumbratio.platform.DeleteAccountResult
import io.appfactory.crumbratio.platform.RecipeCardExporter
import io.appfactory.crumbratio.platform.localizedString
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
                            statusMessage =
                            container.appContext.localizedString(R.string.status_signed_in_as, signedIn.displayName),
                        )
                    }
                }.onFailure { err ->
                    uiState.applyAuthError(err, container.appContext.localizedString(R.string.status_generic_error))
                }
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
                            statusMessage =
                            container.appContext.localizedString(R.string.status_welcome_back, signedIn.displayName),
                        )
                    }
                }.onFailure { err ->
                    uiState.applyAuthError(err, container.appContext.localizedString(R.string.status_generic_error))
                }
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
                            statusMessage =
                            container.appContext.localizedString(
                                R.string.status_account_created,
                                signedIn.displayName,
                            ),
                        )
                    }
                }.onFailure { err ->
                    uiState.applyAuthError(err, container.appContext.localizedString(R.string.status_generic_error))
                }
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
                            statusMessage =
                            container.appContext.localizedString(R.string.status_password_reset_sent, email.trim()),
                        )
                    }
                }.onFailure { err ->
                    uiState.applyAuthError(err, container.appContext.localizedString(R.string.status_generic_error))
                }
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
                            container.appContext.localizedString(
                                R.string.status_cloud_synced,
                                synced.syncedFormulaCount,
                                synced.syncedJournalCount,
                            ),
                        )
                    }
                }.onFailure { err ->
                    uiState.update {
                        it.copy(
                            statusMessage =
                            err.message ?: container.appContext.localizedString(R.string.status_cloud_sync_paused),
                        )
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
                    statusMessage = container.appContext.localizedString(R.string.status_signed_out),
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
                            statusMessage = container.appContext.localizedString(R.string.status_account_deleted),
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
                .onFailure { err ->
                    uiState.applyAuthError(err, container.appContext.localizedString(R.string.status_generic_error))
                }
        }
    }

    fun reauthenticateAndDeleteWithEmail(password: String) {
        launchAuthCall(scope, uiState) {
            container.accountAuthRepository
                .reauthenticateWithEmail(password)
                .onSuccess { deleteAccount() }
                .onFailure { err ->
                    uiState.applyAuthError(err, container.appContext.localizedString(R.string.status_generic_error))
                }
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
            uiState.update {
                it.copy(statusMessage = container.appContext.localizedString(R.string.status_cache_cleared, label))
            }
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

private fun MutableStateFlow<CrumbRatioUiState>.applyAuthError(err: Throwable, fallback: String) {
    val message = err.message ?: fallback
    update {
        it.copy(
            isAuthBusy = false,
            authErrorMessage = message,
        )
    }
}
