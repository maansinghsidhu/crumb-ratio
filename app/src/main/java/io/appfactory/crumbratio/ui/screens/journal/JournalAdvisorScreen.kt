package io.appfactory.crumbratio.ui.screens.journal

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
                    Text(subTab.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        if (!state.isPro) {
            LazyColumn(contentPadding = PaddingValues(16.dp)) {
                item {
                    ProPreviewGateCard(
                        featureTitle = "Crumb Journal, Comparison & AI Crumb Lab",
                        featureSummary =
                        "Log crumb ratings, kitchen temp/humidity, compare formulas side-by-side, and run the " +
                            "AI Sourdough & Crumb Troubleshooter (${state.aiBackendLabel}).",
                        onUnlockProPreview = { onAction(CrumbAction.SetPreviewTier(AppTier.PRO)) },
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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "add_cta") {
            HearthCard {
                EditorialSectionHeader(
                    title = "Crumb & Bake Journal",
                    subtitle = "Track crumb openness, crust blister, kitchen temp & humidity per bake",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("add_journal_entry_btn"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text(" Log Bake for ${state.activeFormula.name}", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                        text = "Your baking journal is ready",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text =
                        "Record your first bake above to build a searchable timeline of " +
                            "hydration, crumb & ambient conditions.",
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
                    "${entry.trueHydrationPercent}% hyd · ${entry.totalWeightG.toInt()}g · " +
                        "${DdtCalculatorEngine.formatTemp(entry.ambientTempC, useCelsius)} · " +
                        "${entry.humidityPercent}% RH",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete journal entry")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(entry.crumbRating) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Crust: ${entry.crustNotes}", style = MaterialTheme.typography.bodySmall)
        Text(
            "Crumb: ${entry.crumbNotes}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (entry.photoUri.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Photo Ref: ${entry.photoUri}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
            title = "Side-by-Side Formula Comparison",
            subtitle = "Compare hydration, fermentation & bake temp across two formulas",
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FormulaCycleChip(
                label = "A: ${formulaA.name}",
                onClick = {
                    val idx = state.formulas.indexOfFirst { it.id == formulaA.id }.coerceAtLeast(0)
                    val next = state.formulas[(idx + 1) % state.formulas.size]
                    onAction(CrumbAction.SetCompareFormulas(next.id, formulaB.id))
                },
                modifier = Modifier.weight(1f),
            )
            FormulaCycleChip(
                label = "B: ${formulaB.name}",
                onClick = {
                    val idx = state.formulas.indexOfFirst { it.id == formulaB.id }.coerceAtLeast(0)
                    val next = state.formulas[(idx + 1) % state.formulas.size]
                    onAction(CrumbAction.SetCompareFormulas(formulaA.id, next.id))
                },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        CompareMetricRow("Hydration", "${formulaA.waterPercent.toInt()}%", "${formulaB.waterPercent.toInt()}%")
        CompareMetricRow("Salt", "${formulaA.saltPercent}%", "${formulaB.saltPercent}%")
        CompareMetricRow("Bulk Time", "${formulaA.defaultBulkMinutes}m", "${formulaB.defaultBulkMinutes}m")
        CompareMetricRow("Cold Retard", "${formulaA.defaultColdRetardHours}h", "${formulaB.defaultColdRetardHours}h")
        CompareMetricRow(
            "Bake Temp",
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
                    title = "AI Sourdough & Crumb Troubleshooter",
                    subtitle = "Engine: ${state.aiBackendLabel}",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Observed Bake Symptom",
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
                            label = { Text(symptom.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                MetricStepperRow(
                    label = "Actual Bulk Fermentation",
                    valueText = "${state.diagnosticBulkHours} h",
                    onDecrement = { onAction(CrumbAction.AdjustDiagnosticBulkHours(-0.5)) },
                    onIncrement = { onAction(CrumbAction.AdjustDiagnosticBulkHours(0.5)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.diagnosticNotes,
                    onValueChange = { onAction(CrumbAction.SetDiagnosticNotes(it)) },
                    label = { Text("Optional Bake Notes (scoring, flour brand, oven)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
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
                        Text(" Diagnose ${state.activeFormula.name}", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                text = "${report.engineSource} · ${report.confidenceLabel}",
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
        Text("Immediate Fixes", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        report.immediateFixes.forEach { fix ->
            Text("• $fix", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 3.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Next Bake Adjustments",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.secondary,
        )
        report.nextBakeAdjustments.forEach { adj ->
            Text("• $adj", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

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
        title = { Text("Log Crumb & Bake Entry") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricStepperRow(
                    label = "Crumb Rating",
                    valueText = "$rating / 5",
                    onDecrement = { rating = (rating - 1).coerceAtLeast(1) },
                    onIncrement = { rating = (rating + 1).coerceAtMost(5) },
                )
                MetricStepperRow(
                    label = "Kitchen Humidity",
                    valueText = "$humidity%",
                    onDecrement = { humidity = (humidity - 5).coerceAtLeast(15) },
                    onIncrement = { humidity = (humidity + 5).coerceAtMost(95) },
                )
                OutlinedTextField(
                    value = crustNotes,
                    onValueChange = { crustNotes = it },
                    label = { Text("Crust & Ear Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = crumbNotes,
                    onValueChange = { crumbNotes = it },
                    label = { Text("Crumb Structure & Flavor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = photoLabel,
                    onValueChange = { photoLabel = it },
                    label = { Text("Photo Tag / File Ref (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(defaultTempC, humidity, rating, crustNotes, crumbNotes, photoLabel) }) {
                Text("Save Entry")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
