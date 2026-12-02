package io.appfactory.crumbratio.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun LogoutConfirmationDialog(onDismiss: () -> Unit, onConfirmLogout: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier =
        Modifier
            .semantics { testTagsAsResourceId = true }
            .testTag("logout_confirm_dialog"),
        title = { Text("Log Out of Cloud Sync?") },
        text = {
            Text(
                text =
                "Your formulas, starter feed logs, and bake journal entries stay safely saved on this " +
                    "device. Cloud backup will pause until you sign back in.",
                style = MaterialTheme.typography.bodySmall,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmLogout,
                modifier = Modifier.testTag("confirm_logout_btn"),
            ) {
                Text("Log Out")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun DeleteAccountStep1Dialog(onDismiss: () -> Unit, onContinue: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier =
        Modifier
            .semantics { testTagsAsResourceId = true }
            .testTag("delete_account_step1_dialog"),
        title = { Text("Delete Cloud Account?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text =
                    "This permanently deletes your CrumbRatio cloud account and removes all synced cloud " +
                        "backups and preferences.",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "Local formulas and journal entries on this device are preserved.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("delete_step1_continue_btn"),
            ) {
                Text("Continue")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Account")
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun DeleteAccountStep2Dialog(onDismiss: () -> Unit, onConfirmPermanentDelete: () -> Unit) {
    var acknowledged by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier =
        Modifier
            .semantics { testTagsAsResourceId = true }
            .testTag("delete_account_step2_dialog"),
        title = { Text("Final Confirmation") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text =
                    "Cloud credentials and all synced formulas, preferences, and journal backups " +
                        "will be permanently erased.",
                    style = MaterialTheme.typography.bodySmall,
                )
                Row(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = 48.dp)
                        .clickable { acknowledged = !acknowledged }
                        .padding(vertical = 4.dp)
                        .testTag("delete_confirm_checkbox"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = acknowledged,
                        onCheckedChange = null,
                    )
                    Text(
                        text = "I understand this cloud deletion cannot be undone.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmPermanentDelete,
                enabled = acknowledged,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("delete_step2_confirm_btn"),
            ) {
                Text("Delete Permanently")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun ClearCacheConfirmationDialog(onDismiss: () -> Unit, onConfirmClear: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier =
        Modifier
            .semantics { testTagsAsResourceId = true }
            .testTag("clear_cache_dialog"),
        title = { Text("Clear Export Cache?") },
        text = {
            Text(
                text =
                "Removes temporary PDF, PNG, and JSON export files from app cache. Your saved " +
                    "formulas and journal entries are not affected.",
                style = MaterialTheme.typography.bodySmall,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmClear,
                modifier = Modifier.testTag("confirm_clear_cache_btn"),
            ) {
                Text("Clear Cache")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun ImportJsonDialog(onDismiss: () -> Unit, onImport: (String) -> Unit) {
    var rawJson by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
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
