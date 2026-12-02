package io.appfactory.crumbratio.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StarRate
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.BuildConfig
import io.appfactory.crumbratio.data.preferences.ThemeMode
import io.appfactory.crumbratio.platform.AccountState
import io.appfactory.crumbratio.platform.AppTier
import io.appfactory.crumbratio.platform.CloudSyncStatus
import io.appfactory.crumbratio.platform.DistributionInfo
import io.appfactory.crumbratio.ui.CrumbAction
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.components.EditorialSectionHeader
import io.appfactory.crumbratio.ui.components.HearthCard
import io.appfactory.crumbratio.ui.components.HearthWheatEmblem
import io.appfactory.crumbratio.ui.components.LegalDocumentDialog
import io.appfactory.crumbratio.ui.components.LegalDocumentType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SettingsDialogType {
    IMPORT_JSON,
    LOGOUT,
    DELETE_STEP_1,
    DELETE_STEP_2,
    CLEAR_CACHE,
}

@Composable
fun SettingsScreen(
    state: CrumbRatioUiState,
    onAction: (CrumbAction) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onClearCache: () -> Unit,
    onExport: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeDialog by rememberSaveable { mutableStateOf<SettingsDialogType?>(null) }
    var activeLegalDoc by rememberSaveable { mutableStateOf<LegalDocumentType?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "account_card") {
            AccountAndSyncCard(
                state = state,
                onOpenAuth = { onAction(CrumbAction.OpenAuthScreen) },
                onSyncNow = onSyncNow,
                onRequestLogout = { activeDialog = SettingsDialogType.LOGOUT },
                onRequestDelete = { activeDialog = SettingsDialogType.DELETE_STEP_1 },
                onExportJson = { onExport("json") },
                onImportJson = { activeDialog = SettingsDialogType.IMPORT_JSON },
            )
        }
        item(key = "subscription_card") {
            SubscriptionSummaryCard(
                state = state,
                onOpenSubscription = { onAction(CrumbAction.OpenSubscriptionScreen) },
            )
        }
        item(key = "prefs_card") { PreferencesCard(state = state, onAction = onAction) }
        item(key = "data_privacy_card") {
            DataAndPrivacyCard(
                state = state,
                onAction = onAction,
                onExport = onExport,
                onImportClick = { activeDialog = SettingsDialogType.IMPORT_JSON },
                onClearCacheClick = { activeDialog = SettingsDialogType.CLEAR_CACHE },
                onOpenLegal = { activeLegalDoc = it },
            )
        }
        item(key = "about_growth_card") { AboutAndGrowthCard(onOpenLegal = { activeLegalDoc = it }) }
        item(key = "developer_preview_card") { CollapsibleDeveloperPreviewCard(state = state, onAction = onAction) }
    }

    SettingsDialogsHost(
        activeDialog = activeDialog,
        activeLegalDoc = activeLegalDoc,
        onDismissDialog = { activeDialog = null },
        onAdvanceDeleteStep2 = { activeDialog = SettingsDialogType.DELETE_STEP_2 },
        onDismissLegal = { activeLegalDoc = null },
        onAction = onAction,
        onSignOut = onSignOut,
        onDeleteAccount = onDeleteAccount,
        onClearCache = onClearCache,
    )
}

@Composable
private fun SettingsDialogsHost(
    activeDialog: SettingsDialogType?,
    activeLegalDoc: LegalDocumentType?,
    onDismissDialog: () -> Unit,
    onAdvanceDeleteStep2: () -> Unit,
    onDismissLegal: () -> Unit,
    onAction: (CrumbAction) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onClearCache: () -> Unit,
) {
    when (activeDialog) {
        SettingsDialogType.IMPORT_JSON ->
            ImportJsonDialog(
                onDismiss = onDismissDialog,
                onImport = { raw ->
                    onAction(CrumbAction.ImportRecipePackJson(raw))
                    onDismissDialog()
                },
            )
        SettingsDialogType.LOGOUT ->
            LogoutConfirmationDialog(
                onDismiss = onDismissDialog,
                onConfirmLogout = {
                    onDismissDialog()
                    onSignOut()
                },
            )
        SettingsDialogType.DELETE_STEP_1 ->
            DeleteAccountStep1Dialog(onDismiss = onDismissDialog, onContinue = onAdvanceDeleteStep2)
        SettingsDialogType.DELETE_STEP_2 ->
            DeleteAccountStep2Dialog(
                onDismiss = onDismissDialog,
                onConfirmPermanentDelete = {
                    onDismissDialog()
                    onDeleteAccount()
                },
            )
        SettingsDialogType.CLEAR_CACHE ->
            ClearCacheConfirmationDialog(
                onDismiss = onDismissDialog,
                onConfirmClear = {
                    onDismissDialog()
                    onClearCache()
                },
            )
        null -> Unit
    }
    activeLegalDoc?.let { doc -> LegalDocumentDialog(type = doc, onDismiss = onDismissLegal) }
}

@Composable
private fun AccountAndSyncCard(
    state: CrumbRatioUiState,
    onOpenAuth: () -> Unit,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDelete: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
) {
    HearthCard {
        if (!state.authCapabilities.isSignInSupported) {
            FossOfflineAccountContent(onExportJson = onExportJson, onImportJson = onImportJson)
        } else {
            PlayAccountAndSyncContent(
                state = state,
                onOpenAuth = onOpenAuth,
                onSyncNow = onSyncNow,
                onRequestLogout = onRequestLogout,
                onRequestDelete = onRequestDelete,
            )
        }
    }
}

@Composable
private fun FossOfflineAccountContent(onExportJson: () -> Unit, onImportJson: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().testTag("foss_offline_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HearthWheatEmblem(size = 48.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text("100% Offline Baker Bench", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "FOSS edition stores all formulas and logs privately on your device with zero trackers.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onExportJson,
            modifier = Modifier.weight(1f).sizeIn(minHeight = 48.dp),
        ) {
            Text("Export Backup", maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = onImportJson,
            modifier = Modifier.weight(1f).sizeIn(minHeight = 48.dp),
        ) {
            Text("Import Backup", maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PlayAccountAndSyncContent(
    state: CrumbRatioUiState,
    onOpenAuth: () -> Unit,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    EditorialSectionHeader(
        title = "Account & Cloud Sync",
        subtitle = "Optional backup for custom formulas, starter logs & bake journal",
    )
    Spacer(modifier = Modifier.height(10.dp))
    when (val account = state.accountState) {
        AccountState.SignedOut -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HearthWheatEmblem(size = 48.dp)
                Text(
                    text =
                        "CrumbRatio works offline without an account. Sign in anytime to back up " +
                            "your custom recipes across devices.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onOpenAuth,
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("open_auth_btn"),
            ) {
                Text("Sign In / Create Account", maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        is AccountState.SignedIn -> {
            SignedInAccountDetails(
                account = account,
                state = state,
                onSyncNow = onSyncNow,
                onRequestLogout = onRequestLogout,
                onRequestDelete = onRequestDelete,
            )
        }
    }
}

@Composable
private fun SignedInAccountDetails(
    account: AccountState.SignedIn,
    state: CrumbRatioUiState,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    AccountIdentityRow(account = account)
    Spacer(modifier = Modifier.height(10.dp))
    CloudSyncStatusBanner(state = state, onSyncNow = onSyncNow)
    Spacer(modifier = Modifier.height(10.dp))
    AccountManagementActions(onRequestLogout = onRequestLogout, onRequestDelete = onRequestDelete)
}

@Composable
private fun AccountIdentityRow(account: AccountState.SignedIn) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = account.initials,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.displayName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${account.email} · ${account.provider.label}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudSyncStatusBanner(state: CrumbRatioUiState, onSyncNow: () -> Unit) {
    val sync = state.cloudSyncState
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint =
                        if (sync.status == CloudSyncStatus.ERROR) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.tertiary
                        },
                )
                val timeLabel =
                    sync.lastSyncedAtMs?.let { ts ->
                        val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                        "Synced ${fmt.format(Date(ts))}"
                    } ?: "Not synced yet"
                Text(
                    text = "${sync.status.label} · $timeLabel",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(
                onClick = onSyncNow,
                enabled = sync.status != CloudSyncStatus.SYNCING,
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("sync_now_btn"),
            ) {
                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Sync Now", maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountManagementActions(onRequestLogout: () -> Unit, onRequestDelete: () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onRequestLogout,
            modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("logout_btn"),
        ) {
            Text("Log Out", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        TextButton(
            onClick = onRequestDelete,
            modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("delete_account_btn"),
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteForever,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = "Delete Account",
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SubscriptionSummaryCard(state: CrumbRatioUiState, onOpenSubscription: () -> Unit) {
    HearthCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    text = if (state.isPro) "CrumbRatio Pro" else "CrumbRatio Free",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (state.isPro) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                )
                Text(
                    text =
                        if (state.isPro) {
                            "Reverse bake planner, crumb journal, printable cards & AI crumb lab active."
                        } else {
                            "Compare Free vs Pro for reverse scheduling, crumb journal & printable bench cards."
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = if (state.isPro) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onOpenSubscription,
            modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("open_subscription_btn"),
        ) {
            Text(
                text = if (state.isPro) "Manage Plan & Benefits" else "View Pro Plans & Benefits",
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DataAndPrivacyCard(
    state: CrumbRatioUiState,
    onAction: (CrumbAction) -> Unit,
    onExport: (String) -> Unit,
    onImportClick: () -> Unit,
    onClearCacheClick: () -> Unit,
    onOpenLegal: (LegalDocumentType) -> Unit,
) {
    HearthCard {
        EditorialSectionHeader(
            title = "Data, Exports & Privacy",
            subtitle = "Portable JSON formula packs, printable bench cards & legal notices",
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { onExport("json") },
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("export_json_btn"),
            ) { Text("Export JSON Pack") }
            OutlinedButton(
                onClick = onImportClick,
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("import_json_btn"),
            ) { Text("Import JSON") }
            if (state.isPro) {
                Button(
                    onClick = { onExport("pdf") },
                    modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("export_pdf_btn"),
                ) { Text("Export PDF Card") }
                OutlinedButton(
                    onClick = { onExport("png") },
                    modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("export_png_btn"),
                ) { Text("Export PNG Card") }
            } else {
                OutlinedButton(
                    onClick = { onAction(CrumbAction.OpenSubscriptionScreen) },
                    modifier = Modifier.sizeIn(minHeight = 48.dp),
                ) { Text("PDF / PNG Cards (Pro)") }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TextButton(
                onClick = onClearCacheClick,
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("clear_cache_btn"),
            ) { Text("Clear Export Cache") }
            TextButton(
                onClick = { onOpenLegal(LegalDocumentType.PRIVACY) },
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("privacy_policy_btn"),
            ) { Text("Privacy Policy") }
            TextButton(
                onClick = { onOpenLegal(LegalDocumentType.TERMS) },
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("terms_of_service_btn"),
            ) { Text("Terms of Service") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreferencesCard(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    HearthCard {
        EditorialSectionHeader(title = "Bench Preferences")
        Spacer(modifier = Modifier.height(10.dp))
        ToggleRow(
            title = "Use Celsius (°C)",
            subtitle = "Switch off for Fahrenheit (°F) in DDT & fermentation tools",
            checked = state.preferences.useCelsius,
            onCheckedChange = { onAction(CrumbAction.SetUseCelsius(it)) },
            tag = "temp_unit_switch",
        )
        ToggleRow(
            title = "Local Fold Notifications",
            subtitle = "Show 'Mark Fold Done' & '+15 min' actions during active bakes",
            checked = state.preferences.notificationsEnabled,
            onCheckedChange = { onAction(CrumbAction.SetNotificationsEnabled(it)) },
            tag = "notifications_switch",
        )
        ToggleRow(
            title = "Tactile Haptics",
            subtitle = "Subtle detents on hydration steppers & fold completion",
            checked = state.preferences.hapticsEnabled,
            onCheckedChange = { onAction(CrumbAction.SetHapticsEnabled(it)) },
            tag = "haptics_switch",
        )
        ToggleRow(
            title = "Material You Dynamic Color",
            subtitle = "Off by default to preserve Hearth Bakery flour & crust palette",
            checked = state.preferences.dynamicColor,
            onCheckedChange = { onAction(CrumbAction.SetDynamicColor(it)) },
            tag = "dynamic_color_switch",
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Theme Mode",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.preferences.themeMode == mode,
                    onClick = { onAction(CrumbAction.SetThemeMode(mode)) },
                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }, maxLines = 1) },
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutAndGrowthCard(onOpenLegal: (LegalDocumentType) -> Unit) {
    val context = LocalContext.current
    val versionLine =
        "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · ${DistributionInfo.CHANNEL}"
    HearthCard {
        EditorialSectionHeader(title = "About CrumbRatio", subtitle = versionLine)
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { openRateStore(context) },
                modifier = Modifier.sizeIn(minHeight = 48.dp),
            ) {
                Icon(Icons.Rounded.StarRate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Rate App")
            }
            OutlinedButton(
                onClick = { shareCrumbRatio(context) },
                modifier = Modifier.sizeIn(minHeight = 48.dp),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Share")
            }
            OutlinedButton(
                onClick = { sendFeedbackEmail(context) },
                modifier = Modifier.sizeIn(minHeight = 48.dp),
            ) {
                Icon(Icons.Rounded.Feedback, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Feedback")
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        TextButton(
            onClick = { onOpenLegal(LegalDocumentType.LICENSES) },
            modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("oss_licenses_btn"),
        ) {
            Text("Open-Source Licenses")
        }
    }
}

@Composable
private fun CollapsibleDeveloperPreviewCard(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    HearthCard {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 48.dp)
                    .clickable { expanded = !expanded }
                    .padding(vertical = 6.dp)
                    .testTag("developer_preview_header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text("Developer / Preview", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Preview Free & Pro features locally",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = if (state.isPro) "Active Tier: PRO PREVIEW" else "Active Tier: FREE",
                            style = MaterialTheme.typography.titleSmall,
                            color =
                                if (state.isPro) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            modifier = Modifier.testTag("active_tier_label"),
                        )
                        Text(
                            text = "Channel: ${DistributionInfo.CHANNEL} · AI: ${state.aiBackendLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Switch(
                        checked = state.isPro,
                        onCheckedChange = { checked ->
                            onAction(CrumbAction.SetPreviewTier(if (checked) AppTier.PRO else AppTier.FREE))
                        },
                        modifier = Modifier.testTag("pro_preview_toggle_switch"),
                    )
                }
            }
        }
    }
}

private fun openRateStore(context: Context) {
    val url =
        if (DistributionInfo.IS_FOSS) {
            "https://github.com/maansinghsidhu/crumb-ratio"
        } else {
            "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
        }
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun shareCrumbRatio(context: Context) {
    val share =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "CrumbRatio — Offline Sourdough & Baker's % Calculator")
            putExtra(
                Intent.EXTRA_TEXT,
                "Bake consistent sourdough offline with CrumbRatio (baker's %, DDT water temp, & fold timer): " +
                    "https://github.com/maansinghsidhu/crumb-ratio",
            )
        }
    runCatching { context.startActivity(Intent.createChooser(share, "Share CrumbRatio")) }
}

private fun sendFeedbackEmail(context: Context) {
    val intent =
        Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_SUBJECT, "CrumbRatio v${BuildConfig.VERSION_NAME} Feedback")
        }
    runCatching { context.startActivity(Intent.createChooser(intent, "Send Feedback")) }
}
