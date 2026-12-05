package io.appfactory.crumbratio.ui.screens.journal

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.domain.engine.DdtCalculatorEngine
import io.appfactory.crumbratio.domain.model.BakeJournalEntry
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticReport
import io.appfactory.crumbratio.domain.model.CrumbSymptom
import io.appfactory.crumbratio.platform.AppTier
import io.appfactory.crumbratio.ui.CrumbAction
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.JournalSubTab
import io.appfactory.crumbratio.ui.components.EditorialSectionHeader
import io.appfactory.crumbratio.ui.components.HearthCard
import io.appfactory.crumbratio.ui.components.MetricStepperRow
import io.appfactory.crumbratio.ui.components.ProPreviewGateCard
import io.appfactory.crumbratio.ui.theme.MonoMetricStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun JournalAdvisorScreen(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().testTag("journal_advisor_screen")) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            JournalSubTab.entries.forEachIndexed { index, subTab ->
                val tag = if (subTab == JournalSubTab.LOG) "journal_subtab_log" else "journal_subtab_ai"
                SegmentedButton(
                    selected = state.activeJournalSubTab == subTab,
                    onClick = { onAction(CrumbAction.SelectJournalSubTab(subTab)) },
                    shape = SegmentedButtonDefaults.itemShape(index, JournalSubTab.entries.size),
                    icon = {},
                    modifier = Modifier.testTag(tag),
                ) {
                    Text(stringResource(subTab.labelRes), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        if (!state.isPro) {
            LazyColumn(contentPadding = PaddingValues(16.dp)) {
                item {
                    ProPreviewGateCard(
                        featureTitle = stringResource(R.string.journal_pro_title),
                        featureSummary = stringResource(R.string.journal_pro_summary, state.aiBackendLabel),
                        isBillingLive = state.isBillingLive,
                        onUnlockProPreview = {
                            if (state.isBillingLive) {
                                onAction(CrumbAction.OpenSubscriptionScreen)
                            } else {
                                onAction(CrumbAction.SetPreviewTier(AppTier.PRO))
                            }
                        },
                    )
                }
            }
            return
        }

        when (state.activeJournalSubTab) {
            JournalSubTab.LOG -> BakeJournalSection(state = state, onAction = onAction)
            JournalSubTab.AI_LAB -> AiCrumbLabSection(state = state, onAction = onAction)
        }
    }
}

@Composable
private fun BakeJournalSection(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.testTag("bake_journal_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "add_cta") {
            HearthCard {
                EditorialSectionHeader(
                    title = stringResource(R.string.journal_header_title),
                    subtitle = stringResource(R.string.journal_header_subtitle),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("add_journal_entry_btn"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text(
                        " " + stringResource(R.string.action_log_bake_for, state.activeFormula.name),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        item(key = "compare_card") {
            FormulaComparisonCard(state = state, onAction = onAction)
        }

        if (state.journalEntries.isEmpty()) {
            item(key = "empty_journal") {
                HearthCard {
                    Text(
                        text = stringResource(R.string.journal_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.journal_empty_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(items = state.journalEntries, key = { it.id }) { entry ->
                JournalEntryCard(
                    entry = entry,
                    useCelsius = state.preferences.useCelsius,
                    onDelete = { onAction(CrumbAction.DeleteJournalEntry(entry.id)) },
                )
            }
        }
    }

    if (showAddDialog) {
        AddJournalEntryDialog(
            defaultTempC = state.ddtInput.ambientTempC,
            onDismiss = { showAddDialog = false },
            onConfirm = { tempC, hum, rating, crust, crumb, photo ->
                onAction(CrumbAction.AddJournalEntry(tempC, hum, rating, crust, crumb, photo))
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun JournalEntryCard(entry: BakeJournalEntry, useCelsius: Boolean, onDelete: () -> Unit) {
    HearthCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.formulaName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                    stringResource(
                        R.string.journal_meta_format,
                        entry.trueHydrationPercent.toString(),
                        entry.totalWeightG.toInt(),
                        DdtCalculatorEngine.formatTemp(entry.ambientTempC, useCelsius),
                        entry.humidityPercent,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier =
                Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("delete_journal_entry_${entry.id}"),
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.cd_delete_journal_entry))
            }
        }
        val ratingCd = stringResource(R.string.cd_crumb_rating, entry.crumbRating)
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.clearAndSetSemantics { contentDescription = ratingCd },
        ) {
            repeat(entry.crumbRating) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.journal_crust_prefix, entry.crustNotes),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            stringResource(R.string.journal_crumb_prefix, entry.crumbNotes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (entry.photoUri.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            CrumbPhotoThumbnail(
                uriOrTag = entry.photoUri,
                formulaName = entry.formulaName,
            )
        }
    }
}

@Composable
private fun FormulaComparisonCard(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    val formulaA = state.formulas.find { it.id == state.compareFormulaIdA } ?: state.activeFormula
    val formulaB =
        state.formulas.find { it.id == state.compareFormulaIdB }
            ?: state.formulas.getOrNull(1)
            ?: state.activeFormula

    HearthCard {
        EditorialSectionHeader(
            title = stringResource(R.string.compare_title),
            subtitle = stringResource(R.string.compare_subtitle),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FormulaCycleChip(
                label = stringResource(R.string.compare_chip_a, formulaA.name),
                onClick = {
                    if (state.formulas.isNotEmpty()) {
                        val idx = state.formulas.indexOfFirst { it.id == formulaA.id }.coerceAtLeast(0)
                        val next = state.formulas[(idx + 1) % state.formulas.size]
                        onAction(CrumbAction.SetCompareFormulas(next.id, formulaB.id))
                    }
                },
                modifier = Modifier.weight(1f).testTag("compare_chip_a"),
            )
            FormulaCycleChip(
                label = stringResource(R.string.compare_chip_b, formulaB.name),
                onClick = {
                    if (state.formulas.isNotEmpty()) {
                        val idx = state.formulas.indexOfFirst { it.id == formulaB.id }.coerceAtLeast(0)
                        val next = state.formulas[(idx + 1) % state.formulas.size]
                        onAction(CrumbAction.SetCompareFormulas(formulaA.id, next.id))
                    }
                },
                modifier = Modifier.weight(1f).testTag("compare_chip_b"),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        CompareMetricRow(
            stringResource(R.string.compare_metric_hydration),
            "${formulaA.waterPercent.toInt()}%",
            "${formulaB.waterPercent.toInt()}%",
        )
        CompareMetricRow(
            stringResource(R.string.compare_metric_salt),
            "${formulaA.saltPercent}%",
            "${formulaB.saltPercent}%",
        )
        CompareMetricRow(
            stringResource(R.string.compare_metric_bulk_time),
            stringResource(R.string.duration_minutes_short, formulaA.defaultBulkMinutes),
            stringResource(R.string.duration_minutes_short, formulaB.defaultBulkMinutes),
        )
        CompareMetricRow(
            stringResource(R.string.compare_metric_cold_retard),
            stringResource(R.string.duration_hours_short, formulaA.defaultColdRetardHours),
            stringResource(R.string.duration_hours_short, formulaB.defaultColdRetardHours),
        )
        CompareMetricRow(
            stringResource(R.string.compare_metric_bake_temp),
            DdtCalculatorEngine.formatTemp(formulaA.bakeTempC.toDouble(), state.preferences.useCelsius),
            DdtCalculatorEngine.formatTemp(formulaB.bakeTempC.toDouble(), state.preferences.useCelsius),
        )
    }
}

@Composable
private fun FormulaCycleChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilterChip(
        selected = true,
        onClick = onClick,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier,
    )
}

@Composable
private fun CompareMetricRow(metric: String, valA: String, valB: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(metric, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Text(
            text = valA,
            style = MonoMetricStyle,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(end = 16.dp),
        )
        Text(valB, style = MonoMetricStyle, color = MaterialTheme.colorScheme.secondary)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiCrumbLabSection(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    LazyColumn(
        modifier = Modifier.imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "ai_inputs") {
            HearthCard {
                EditorialSectionHeader(
                    title = stringResource(R.string.ai_lab_title),
                    subtitle = stringResource(R.string.ai_lab_subtitle, state.aiBackendLabel),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.ai_symptom_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    CrumbSymptom.entries.forEach { symptom ->
                        FilterChip(
                            selected = state.selectedSymptom == symptom,
                            onClick = { onAction(CrumbAction.SelectSymptom(symptom)) },
                            label = {
                                Text(
                                    stringResource(symptom.labelRes),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag("symptom_chip_${symptom.name.lowercase()}"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                MetricStepperRow(
                    label = stringResource(R.string.ai_actual_bulk_label),
                    valueText = stringResource(R.string.ai_actual_bulk_value, state.diagnosticBulkHours.toString()),
                    onDecrement = { onAction(CrumbAction.AdjustDiagnosticBulkHours(-0.5)) },
                    onIncrement = { onAction(CrumbAction.AdjustDiagnosticBulkHours(0.5)) },
                    decrementTag = "ai_bulk_dec",
                    incrementTag = "ai_bulk_inc",
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.diagnosticNotes,
                    onValueChange = { onAction(CrumbAction.SetDiagnosticNotes(it)) },
                    label = { Text(stringResource(R.string.ai_notes_label)) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("ai_notes_input"),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onAction(CrumbAction.RunCrumbDiagnosis) },
                    enabled = !state.isDiagnosing,
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("run_ai_diagnosis_btn"),
                ) {
                    if (state.isDiagnosing) {
                        CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Text(
                            " " + stringResource(R.string.action_diagnose_formula, state.activeFormula.name),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        state.diagnosticReport?.let { report ->
            item(key = "ai_report") {
                DiagnosticReportCard(report = report)
            }
        }
    }
}

@Composable
private fun DiagnosticReportCard(report: CrumbDiagnosticReport) {
    HearthCard(modifier = Modifier.testTag("ai_diagnosis_report_card")) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(8.dp),
        ) {
            Text(
                text = stringResource(R.string.ai_report_badge, report.engineSource, report.confidenceLabel),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = report.headline, style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = report.rootCause,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            stringResource(R.string.ai_immediate_fixes),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        report.immediateFixes.forEach { fix ->
            Text(
                stringResource(R.string.ai_bullet_item, fix),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.ai_next_bake_adjustments),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.secondary,
        )
        report.nextBakeAdjustments.forEach { adj ->
            Text(
                stringResource(R.string.ai_bullet_item, adj),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AddJournalEntryDialog(
    defaultTempC: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double, Int, Int, String, String, String) -> Unit,
) {
    var humidity by rememberSaveable { mutableIntStateOf(55) }
    var rating by rememberSaveable { mutableIntStateOf(5) }
    var crustNotes by rememberSaveable { mutableStateOf("") }
    var crumbNotes by rememberSaveable { mutableStateOf("") }
    var photoLabel by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("add_journal_dialog"),
        title = { Text(stringResource(R.string.dialog_journal_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricStepperRow(
                    label = stringResource(R.string.dialog_journal_rating),
                    valueText = stringResource(R.string.dialog_journal_rating_value, rating),
                    onDecrement = { rating = (rating - 1).coerceAtLeast(1) },
                    onIncrement = { rating = (rating + 1).coerceAtMost(5) },
                    decrementTag = "journal_rating_dec",
                    incrementTag = "journal_rating_inc",
                )
                MetricStepperRow(
                    label = stringResource(R.string.dialog_journal_humidity),
                    valueText = stringResource(R.string.dialog_journal_humidity_value, humidity),
                    onDecrement = { humidity = (humidity - 5).coerceAtLeast(15) },
                    onIncrement = { humidity = (humidity + 5).coerceAtMost(95) },
                    decrementTag = "journal_humidity_dec",
                    incrementTag = "journal_humidity_inc",
                )
                OutlinedTextField(
                    value = crustNotes,
                    onValueChange = { crustNotes = it },
                    label = { Text(stringResource(R.string.dialog_journal_crust_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("journal_crust_input"),
                )
                OutlinedTextField(
                    value = crumbNotes,
                    onValueChange = { crumbNotes = it },
                    label = { Text(stringResource(R.string.dialog_journal_crumb_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("journal_crumb_input"),
                )
                CrumbPhotoPickerSection(
                    photoLabel = photoLabel,
                    onPhotoLabelChange = { photoLabel = it },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(defaultTempC, humidity, rating, crustNotes, crumbNotes, photoLabel) },
                modifier = Modifier.testTag("save_journal_entry_btn"),
            ) {
                Text(stringResource(R.string.action_save_entry))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_journal_entry_btn"),
            ) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun CrumbPhotoPickerSection(photoLabel: String, onPhotoLabelChange: (String) -> Unit) {
    val context = LocalContext.current
    val photoPickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                }
                onPhotoLabelChange(uri.toString())
            }
        }
    OutlinedButton(
        onClick = {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        },
        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("pick_crumb_photo_button"),
    ) {
        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
        Spacer(modifier = Modifier.sizeIn(minWidth = 8.dp))
        Text(stringResource(R.string.action_pick_crumb_photo))
    }
    if (photoLabel.isNotBlank()) {
        CrumbPhotoThumbnail(uriOrTag = photoLabel, formulaName = stringResource(R.string.dialog_journal_title))
    }
    OutlinedTextField(
        value = if (photoLabel.startsWith("content://") || photoLabel.startsWith("file://")) "" else photoLabel,
        onValueChange = onPhotoLabelChange,
        label = { Text(stringResource(R.string.dialog_journal_photo_label)) },
        placeholder = {
            if (photoLabel.startsWith("content://") || photoLabel.startsWith("file://")) {
                Text(stringResource(R.string.journal_photo_attached))
            }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("journal_photo_input"),
    )
}

@Composable
private fun CrumbPhotoThumbnail(uriOrTag: String, formulaName: String) {
    val context = LocalContext.current
    val isUri = uriOrTag.startsWith("content://") || uriOrTag.startsWith("file://")
    var bitmap by remember(uriOrTag) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(uriOrTag) {
        bitmap =
            if (!isUri) {
                null
            } else {
                withContext(Dispatchers.IO) {
                    runCatching {
                        val parsed = Uri.parse(uriOrTag)
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        context.contentResolver.openInputStream(parsed)?.use {
                            BitmapFactory.decodeStream(it, null, bounds)
                        }
                        val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                        var sample = 1
                        while (maxDim / sample > 480) {
                            sample *= 2
                        }
                        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                        context.contentResolver.openInputStream(parsed)?.use {
                            BitmapFactory.decodeStream(it, null, decodeOpts)?.asImageBitmap()
                        }
                    }.getOrNull()
                }
            }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = stringResource(R.string.cd_crumb_photo_preview, formulaName),
            contentScale = ContentScale.Crop,
            modifier =
            Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(10.dp))
                .testTag("crumb_photo_thumbnail"),
        )
    } else {
        Text(
            text =
            if (isUri) {
                stringResource(R.string.journal_photo_attached)
            } else {
                stringResource(R.string.journal_photo_ref_prefix, uriOrTag)
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("crumb_photo_thumbnail"),
        )
    }
}
