package io.appfactory.crumbratio.ui.screens.auth

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.platform.AuthProvider
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.components.HearthCard
import io.appfactory.crumbratio.ui.components.HearthWheatEmblem

@Composable
fun AuthScreen(
    state: CrumbRatioUiState,
    onGoogleSignIn: (Activity?) -> Unit,
    onEmailSignIn: (String, String) -> Unit,
    onCreateAccount: (String, String, String) -> Unit,
    onSendPasswordReset: (String) -> Unit,
    onContinueOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var isCreateMode by rememberSaveable { mutableStateOf(false) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize().testTag("auth_screen"),
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AuthTopBar(onContinueOffline = onContinueOffline)
            AuthHeroHeader(isCreateMode = isCreateMode)
            AuthGoogleCard(isBusy = state.isAuthBusy, onGoogleSignIn = { onGoogleSignIn(activity) })
            AuthDivider()
            AuthEmailFormCard(
                isCreateMode = isCreateMode,
                onModeChange = { isCreateMode = it },
                displayName = displayName,
                onDisplayNameChange = { displayName = it },
                email = email,
                onEmailChange = { email = it },
                password = password,
                onPasswordChange = { password = it },
                passwordVisible = passwordVisible,
                onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                state = state,
                onSubmit = {
                    if (isCreateMode) {
                        onCreateAccount(displayName, email, password)
                    } else {
                        onEmailSignIn(email, password)
                    }
                },
                onForgotPassword = { showResetDialog = true },
            )
            TextButton(
                onClick = onContinueOffline,
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("auth_continue_offline_btn"),
            ) {
                Text(
                    text = stringResource(R.string.auth_continue_without_account),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    if (showResetDialog) {
        PasswordResetDialog(
            initialEmail = email,
            isBusy = state.isAuthBusy,
            onDismiss = { showResetDialog = false },
            onSend = { targetEmail ->
                onSendPasswordReset(targetEmail)
                showResetDialog = false
            },
        )
    }
}

@Composable
private fun AuthTopBar(onContinueOffline: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.auth_optional_backup),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
        )
        IconButton(
            onClick = onContinueOffline,
            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("auth_close_btn"),
        ) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_continue_offline))
        }
    }
}

@Composable
private fun AuthHeroHeader(isCreateMode: Boolean) {
    HearthWheatEmblem(size = 88.dp)
    Text(
        text = stringResource(if (isCreateMode) R.string.auth_hero_create else R.string.auth_hero_signin),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
    )
    Text(
        text = stringResource(R.string.auth_hero_body),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun AuthGoogleCard(isBusy: Boolean, onGoogleSignIn: () -> Unit) {
    Button(
        onClick = onGoogleSignIn,
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 52.dp).testTag("auth_google_btn"),
    ) {
        if (isBusy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.size(8.dp))
        } else {
            Icon(Icons.Rounded.AccountCircle, contentDescription = null)
            Spacer(modifier = Modifier.size(8.dp))
        }
        Text(stringResource(R.string.auth_continue_google), maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AuthDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = stringResource(R.string.auth_or_with_email),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun AuthEmailFormCard(
    isCreateMode: Boolean,
    onModeChange: (Boolean) -> Unit,
    displayName: String,
    onDisplayNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    state: CrumbRatioUiState,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    HearthCard {
        AuthModeToggleRow(isCreateMode = isCreateMode, onModeChange = onModeChange)
        Spacer(modifier = Modifier.height(12.dp))
        AuthEmailInputFields(
            isCreateMode = isCreateMode,
            displayName = displayName,
            onDisplayNameChange = onDisplayNameChange,
            email = email,
            onEmailChange = onEmailChange,
            password = password,
            onPasswordChange = onPasswordChange,
            passwordVisible = passwordVisible,
            onTogglePasswordVisible = onTogglePasswordVisible,
        )
        AuthInlineFeedback(state = state)
        if (!isCreateMode) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(
                    onClick = onForgotPassword,
                    modifier = Modifier.testTag("auth_forgot_password_btn"),
                ) {
                    Text(stringResource(R.string.auth_forgot_password))
                }
            }
        } else {
            Spacer(modifier = Modifier.height(12.dp))
        }
        OutlinedButton(
            onClick = onSubmit,
            enabled = !state.isAuthBusy && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("auth_email_submit_btn"),
        ) {
            Text(
                text =
                stringResource(
                    if (isCreateMode) R.string.auth_action_create_account else R.string.auth_action_sign_in_email,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AuthModeToggleRow(isCreateMode: Boolean, onModeChange: (Boolean) -> Unit) {
    val signInLabel = stringResource(R.string.auth_action_sign_in)
    val createLabel = stringResource(R.string.auth_action_create_account)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!isCreateMode) {
            Button(
                onClick = { onModeChange(false) },
                modifier = Modifier.weight(1f).sizeIn(minHeight = 48.dp).testTag("auth_mode_signin"),
            ) {
                Text(signInLabel, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
            OutlinedButton(
                onClick = { onModeChange(true) },
                modifier = Modifier.weight(1f).sizeIn(minHeight = 48.dp).testTag("auth_mode_signup"),
            ) {
                Text(createLabel, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
        } else {
            OutlinedButton(
                onClick = { onModeChange(false) },
                modifier = Modifier.weight(1f).sizeIn(minHeight = 48.dp).testTag("auth_mode_signin"),
            ) {
                Text(signInLabel, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
            Button(
                onClick = { onModeChange(true) },
                modifier = Modifier.weight(1f).sizeIn(minHeight = 48.dp).testTag("auth_mode_signup"),
            ) {
                Text(createLabel, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun AuthEmailInputFields(
    isCreateMode: Boolean,
    displayName: String,
    onDisplayNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
) {
    if (isCreateMode) {
        OutlinedTextField(
            value = displayName,
            onValueChange = onDisplayNameChange,
            label = { Text(stringResource(R.string.auth_label_kitchen_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        label = { Text(stringResource(R.string.auth_label_email)) },
        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text(stringResource(R.string.auth_label_password)) },
        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(
                onClick = onTogglePasswordVisible,
                modifier = Modifier.testTag("auth_password_toggle"),
            ) {
                Icon(
                    imageVector =
                    if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription =
                    stringResource(if (passwordVisible) R.string.cd_hide_password else R.string.cd_show_password),
                )
            }
        },
        visualTransformation =
        if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
    )
}

@Composable
private fun AuthInlineFeedback(state: CrumbRatioUiState) {
    state.authErrorMessage?.let { errorMsg ->
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().testTag("auth_error_banner"),
        ) {
            Text(
                text = errorMsg,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
    state.passwordResetSentTo?.let { sentTo ->
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.auth_reset_sent_inline, sentTo),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun PasswordResetDialog(
    initialEmail: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit,
) {
    var resetEmail by rememberSaveable { mutableStateOf(initialEmail) }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_reset_password_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.dialog_reset_password_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = resetEmail,
                    onValueChange = { resetEmail = it },
                    label = { Text(stringResource(R.string.auth_label_email)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSend(resetEmail) },
                enabled = !isBusy && resetEmail.isNotBlank(),
            ) {
                Text(stringResource(R.string.action_send_reset_link))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
fun ReauthenticateDialog(
    provider: AuthProvider,
    isBusy: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onReauthGoogle: (Activity?) -> Unit,
    onReauthEmail: (String) -> Unit,
) {
    val activity = LocalContext.current as? Activity
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize().testTag("reauth_delete_dialog"),
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AuthTopBar(onContinueOffline = onDismiss)
            HearthWheatEmblem(size = 76.dp)
            Text(
                stringResource(R.string.reauth_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.reauth_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            ReauthErrorBanner(errorMessage = errorMessage)
            ReauthActionCard(
                provider = provider,
                isBusy = isBusy,
                password = password,
                passwordVisible = passwordVisible,
                onPasswordChange = { password = it },
                onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                onReauthGoogle = { onReauthGoogle(activity) },
                onReauthEmail = { onReauthEmail(password) },
            )
            TextButton(onClick = onDismiss, modifier = Modifier.sizeIn(minHeight = 48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    }
}

@Composable
private fun ReauthErrorBanner(errorMessage: String?) {
    if (errorMessage.isNullOrBlank()) return
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(10.dp),
        )
    }
}

@Composable
private fun ReauthActionCard(
    provider: AuthProvider,
    isBusy: Boolean,
    password: String,
    passwordVisible: Boolean,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onReauthGoogle: () -> Unit,
    onReauthEmail: () -> Unit,
) {
    HearthCard {
        if (provider == AuthProvider.GOOGLE) {
            Button(
                onClick = onReauthGoogle,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reauth_google_delete))
            }
        } else {
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text(stringResource(R.string.reauth_current_password)) },
                trailingIcon = {
                    IconButton(onClick = onTogglePasswordVisible) {
                        Icon(
                            imageVector =
                            if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription =
                            stringResource(
                                if (passwordVisible) R.string.cd_hide_password else R.string.cd_show_password,
                            ),
                        )
                    }
                },
                visualTransformation =
                if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onReauthEmail,
                enabled = !isBusy && password.length >= 6,
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reauth_verify_delete))
            }
        }
    }
}
