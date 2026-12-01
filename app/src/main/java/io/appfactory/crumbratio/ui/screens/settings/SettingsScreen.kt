package io.appfactory.crumbratio.ui.screens.settings

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.data.preferences.ThemeMode
import io.appfactory.crumbratio.platform.AccountState
import io.appfactory.crumbratio.platform.AppTier
import io.appfactory.crumbratio.platform.DistributionInfo
import io.appfactory.crumbratio.ui.CrumbAction
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.components.EditorialSectionHeader
import io.appfactory.crumbratio.ui.components.HearthCard

@Composable
fun SettingsScreen(
    state: CrumbRatioUiState,
    onAction: (CrumbAction) -> Unit,
    onSignIn: (Activity?) -> Unit,
    onSignOut: () -> Unit,
    onExport: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showImportDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "tier_card") {
            TierPreviewCard(state = state, onAction = onAction)
        }
        item(key = "export_card") {
            ExportAndBackupCard(
                state = state,
                onAction = onAction,
                onExport = onExport,
                onImportClick = { showImportDialog = true },
            )
        }
        item(key = "prefs_card") {
            PreferencesCard(state = state, onAction = onAction)
        }
        item(key = "account_card") {
            AccountAndDistributionCard(
                state = state,
                onSignIn = onSignIn,
                onSignOut = onSignOut,
            )
        }
    }

    if (showImportDialog) {
        ImportJsonDialog(
            onDismiss = { showImportDialog = false },
            onImport = { raw ->
                onAction(CrumbAction.ImportRecipePackJson(raw))
                showImportDialog = false
            },
        )
    }
}

@Composable
private fun TierPreviewCard(
    state: CrumbRatioUiState,
    onAction: (CrumbAction) -> Unit,
) {
    HearthCard {
        EditorialSectionHeader(
            title = "Free ↔ Pro Preview Switcher",
            subtitle = "Test all Free & Pro features locally before Play Billing goes live",
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    text = if (state.isPro) "Active Tier: PRO PREVIEW" else "Active Tier: FREE",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (state.isPro) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("active_tier_label"),
                )
                Text(
                    text = "Source: ${state.entitlementSource.name} · Billing Live: ${state.isBillingLive}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExportAndBackupCard(
    state: CrumbRatioUiState,
    onAction: (CrumbAction) -> Unit,
    onExport: (String) -> Unit,
    onImportClick: () -> Unit,
) {
    HearthCard {
        EditorialSectionHeader(
            title = "Kitchen Card & Recipe Pack Export",
            subtitle = "Printable PDF/PNG bench cards & portable JSON recipe packs",
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (!state.isPro) {
            Text(
                text = "Enable Pro Preview above to export Printable Kitchen Recipe Cards (PDF/PNG) & JSON packs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onAction(CrumbAction.SetPreviewTier(AppTier.PRO)) },
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp),
            ) {
                Text("Unlock Export with Pro Preview")
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onExport("pdf") },
                    modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("export_pdf_btn"),
                ) {
                    Text("Export PDF Card")
                }
                OutlinedButton(
                    onClick = { onExport("png") },
                    modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("export_png_btn"),
                ) {
                    Text("Export PNG Card")
                }
                OutlinedButton(
                    onClick = { onExport("json") },
                    modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("export_json_btn"),
                ) {
                    Text("Share JSON Pack")
                }
                OutlinedButton(
                    onClick = onImportClick,
                    modifier = Modifier.sizeIn(minHeight = 48.dp),
                ) {
                    Text("Import JSON")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreferencesCard(
    state: CrumbRatioUiState,
    onAction: (CrumbAction) -> Unit,
) {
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
            Text(title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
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

@Composable
private fun AccountAndDistributionCard(
    state: CrumbRatioUiState,
    onSignIn: (Activity?) -> Unit,
    onSignOut: () -> Unit,
) {
    val activity = LocalContext.current as? Activity
    HearthCard {
        EditorialSectionHeader(
            title = "Optional Profile & Distribution",
            subtitle = "Channel: ${DistributionInfo.CHANNEL} · AI: ${state.aiBackendLabel}",
        )
        Spacer(modifier = Modifier.height(10.dp))
        when (val account = state.accountState) {
            AccountState.SignedOut -> {
                Text(
                    text = "100% offline-first. Sign-in is completely optional.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onSignIn(activity) },
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp),
                ) {
                    val signInLabel =
                        if (DistributionInfo.IS_FOSS) {
                            "Activate Local Baker Profile"
                        } else {
                            "Sign In (Optional Google Preview)"
                        }
                    Text(signInLabel)
                }
            }
            is AccountState.SignedIn -> {
                Text(text = account.displayName, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "${account.email} · ${account.provider}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp),
                ) {
                    Text("Sign Out")
                }
            }
        }
    }
}

@Composable
private fun ImportJsonDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit,
) {
    var rawJson by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import Recipe Pack JSON") },
        text = {
            OutlinedTextField(
                value = rawJson,
                onValueChange = { rawJson = it },
                label = { Text("Paste CrumbRatio JSON pack") },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onImport(rawJson) }, enabled = rawJson.isNotBlank()) { Text("Import") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
