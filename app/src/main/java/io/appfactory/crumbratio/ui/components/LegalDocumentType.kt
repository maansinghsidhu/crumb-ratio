package io.appfactory.crumbratio.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.platform.DistributionInfo

enum class LegalDocumentType(val title: String) {
    PRIVACY("Privacy Policy"),
    TERMS("Terms of Service"),
    LICENSES("Open-Source Licenses"),
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LegalDocumentDialog(type: LegalDocumentType, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("legal_document_dialog"),
        title = {
            Text(
                text = type.title,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (type) {
                    LegalDocumentType.PRIVACY -> PrivacyPolicyContent()
                    LegalDocumentType.TERMS -> TermsOfServiceContent()
                    LegalDocumentType.LICENSES -> OpenSourceLicensesContent()
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
private fun PrivacyPolicyContent() {
    Text(
        text =
            "CrumbRatio is designed offline-first. Your baker's formulas, DDT math, fermentation timers, " +
                "and crumb journal entries are stored locally on your device in an encrypted-at-rest Android Room " +
                "database.",
        style = MaterialTheme.typography.bodySmall,
    )
    if (DistributionInfo.IS_FOSS) {
        Text(
            text =
                "FOSS Edition Guarantee: This build contains zero analytics, zero advertising SDKs, zero Google Play " +
                    "Services, and makes zero background network connections.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.tertiary,
        )
    } else {
        Text(
            text =
                "Optional Cloud Sync (Google Play Edition): Account sign-in is strictly optional. If you choose to " +
                    "sign in with Google or Email/Password, only your account identifier and the formulas, journal " +
                    "entries, and bench preferences you sync are stored in CrumbRatio's isolated cloud database.",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text =
                "Account Deletion: You can permanently delete your cloud account and all synced cloud records at any " +
                    "time from Settings → Account & Cloud Sync → Delete Account.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
    Text(
        text =
            "No Personal Data Sold: CrumbRatio never sells, rents, or shares your recipes or personal information " +
                "with third-party data brokers or advertisers.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun TermsOfServiceContent() {
    Text(
        text =
            "1. Purpose: CrumbRatio provides baking math, hydration calculations, fermentation timelines, and " +
                "optional AI crumb diagnostics for informational and culinary use.",
        style = MaterialTheme.typography.bodySmall,
    )
    Text(
        text =
            "2. Your Formulas & Content: You retain full ownership of every custom bread formula, tasting note, " +
                "and bake journal entry you create or export.",
        style = MaterialTheme.typography.bodySmall,
    )
    Text(
        text =
            "3. Subscriptions & Previews: Core scaling, DDT water temperature, 26+ bundled recipes, and the " +
                "fold timer are free forever. Optional Pro upgrades unlock advanced planning and export tools.",
        style = MaterialTheme.typography.bodySmall,
    )
    Text(
        text =
            "4. Food Safety: Always verify internal bread temperatures and kitchen food-safety practices " +
                "independently when baking.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun OpenSourceLicensesContent() {
    val libraries =
        listOf(
            "Kotlin & Kotlin Coroutines" to "Apache License 2.0",
            "AndroidX Jetpack Compose, Material 3 & Glance" to "Apache License 2.0",
            "AndroidX Room & DataStore" to "Apache License 2.0",
            "Kotlinx Serialization" to "Apache License 2.0",
            "Newsreader, Plus Jakarta Sans & DM Mono Fonts" to "SIL Open Font License 1.1",
        )
    libraries.forEach { (name, license) ->
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = name, style = MaterialTheme.typography.titleSmall)
            Text(
                text = license,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
    }
}
