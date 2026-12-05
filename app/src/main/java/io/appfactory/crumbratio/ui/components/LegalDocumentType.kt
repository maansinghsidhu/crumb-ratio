package io.appfactory.crumbratio.ui.components

import androidx.annotation.StringRes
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.platform.DistributionInfo

enum class LegalDocumentType(val title: String) {
    PRIVACY("Privacy Policy"),
    TERMS("Terms of Service"),
    LICENSES("Open-Source Licenses"),
    ;

    @get:StringRes
    val titleRes: Int
        get() =
            when (this) {
                PRIVACY -> R.string.legal_privacy_title
                TERMS -> R.string.legal_terms_title
                LICENSES -> R.string.legal_licenses_title
            }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LegalDocumentDialog(type: LegalDocumentType, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("legal_document_dialog"),
        title = {
            Text(
                text = stringResource(type.titleRes),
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
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("legal_dialog_close_btn"),
            ) {
                Text(stringResource(R.string.action_close))
            }
        },
    )
}

@Composable
private fun PrivacyPolicyContent() {
    Text(
        text = stringResource(R.string.legal_privacy_p1),
        style = MaterialTheme.typography.bodySmall,
    )
    if (DistributionInfo.IS_FOSS) {
        Text(
            text = stringResource(R.string.legal_privacy_foss),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.tertiary,
        )
    } else {
        Text(
            text = stringResource(R.string.legal_privacy_play_sync),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = stringResource(R.string.legal_privacy_play_delete),
            style = MaterialTheme.typography.bodySmall,
        )
    }
    Text(
        text = stringResource(R.string.legal_privacy_no_sell),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun TermsOfServiceContent() {
    Text(
        text = stringResource(R.string.legal_terms_p1),
        style = MaterialTheme.typography.bodySmall,
    )
    Text(
        text = stringResource(R.string.legal_terms_p2),
        style = MaterialTheme.typography.bodySmall,
    )
    Text(
        text = stringResource(R.string.legal_terms_p3),
        style = MaterialTheme.typography.bodySmall,
    )
    Text(
        text = stringResource(R.string.legal_terms_p4),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun OpenSourceLicensesContent() {
    val apache2 = stringResource(R.string.license_apache_2)
    val silOfl = stringResource(R.string.license_sil_ofl)
    val libraries =
        listOf(
            "Kotlin & Kotlin Coroutines" to apache2,
            "AndroidX Jetpack Compose, Material 3 & Glance" to apache2,
            "AndroidX Room & DataStore" to apache2,
            "Kotlinx Serialization" to apache2,
            "Newsreader, Plus Jakarta Sans & DM Mono Fonts" to silOfl,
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
