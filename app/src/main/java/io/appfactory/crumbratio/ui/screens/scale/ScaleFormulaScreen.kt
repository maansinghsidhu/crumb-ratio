package io.appfactory.crumbratio.ui.screens.scale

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.domain.model.FlourType
import io.appfactory.crumbratio.domain.model.FormulaCategory
import io.appfactory.crumbratio.domain.model.PanPreset
import io.appfactory.crumbratio.domain.model.PrefermentType
import io.appfactory.crumbratio.domain.model.ScalingMode
import io.appfactory.crumbratio.ui.CrumbAction
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.components.EditorialSectionHeader
import io.appfactory.crumbratio.ui.components.HearthCard
import io.appfactory.crumbratio.ui.components.HydrationCompositionWheel
import io.appfactory.crumbratio.ui.components.LedgerIngredientRow
import io.appfactory.crumbratio.ui.components.MetricStepperRow
import io.appfactory.crumbratio.ui.theme.MonoMetricStyle

@Composable
fun ScaleFormulaScreen(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit, modifier: Modifier = Modifier) {
    var showAddFlourDialog by rememberSaveable { mutableStateOf(false) }
    var showSaveDialog by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("scale_formula_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (!state.preferences.onboardingDismissed) {
            item(key = "onboarding") {
                QuickStartBanner(onDismiss = { onAction(CrumbAction.DismissOnboarding) })
            }
        }

        item(key = "hero_wheel") {
            HeroFormulaWheelCard(
                state = state,
                onAction = onAction,
                onSaveClick = { showSaveDialog = true },
            )
        }

        item(key = "scaling_controls") {
            ScalingControlsCard(state = state, onAction = onAction)
        }

        item(key = "composition_controls") {
            HydrationAndFlourCard(
                state = state,
                onAction = onAction,
                onAddFlourClick = { showAddFlourDialog = true },
            )
        }

        item(key = "weights_ledger") {
            WeightsLedgerCard(state = state)
        }
    }

    if (showAddFlourDialog) {
        AddFlourDialog(
            onDismiss = { showAddFlourDialog = false },
            onConfirm = { name, type, pct ->
                onAction(CrumbAction.AddFlourToBlend(name, type, pct))
                showAddFlourDialog = false
            },
        )
    }

    if (showSaveDialog) {
        SaveFormulaDialog(
            defaultName = "${state.activeFormula.name} (Custom)",
            defaultCategory = state.activeFormula.category,
            onDismiss = { showSaveDialog = false },
            onConfirm = { name, category, desc ->
                onAction(CrumbAction.SaveCustomFormula(name, category, desc))
                showSaveDialog = false
            },
        )
    }
}

@Composable
private fun QuickStartBanner(onDismiss: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("onboarding_banner"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Offline Hearth Baker's Bench",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Tap the wheel to inspect flours, scale by weight or banneton, then launch your fold timer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("dismiss_onboarding_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss welcome tip",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun HeroFormulaWheelCard(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit, onSaveClick: () -> Unit) {
    HearthCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text =
                    state.activeFormula.category.label
                        .uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                )
                Text(
                    text = state.activeFormula.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("active_formula_title"),
                )
            }
            IconButton(
                onClick = onSaveClick,
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("save_formula_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.BookmarkAdd,
                    contentDescription = "Save custom formula",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        HydrationCompositionWheel(breakdown = state.breakdown)
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SummaryStatPill(
                label = "Total Flour",
                value = "${state.breakdown.totalFlourG.toInt()} g",
                modifier = Modifier.weight(1f),
            )
            SummaryStatPill(
                label = "Total Water",
                value = "${state.breakdown.totalWaterG.toInt()} g",
                modifier = Modifier.weight(1f),
            )
            SummaryStatPill(
                label = "Per Loaf",
                value = "${state.breakdown.weightPerLoafG.toInt()} g",
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { onAction(CrumbAction.StartActiveBake) },
            modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("start_bake_cta"),
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Text(
                text = " Start Bake & Fold Timer",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SummaryStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScalingControlsCard(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    HearthCard {
        EditorialSectionHeader(
            title = "Instant Dough Scaling",
            subtitle = "Scale by total dough weight, loaf count, or banneton/pan size",
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScalingMode.entries.forEach { mode ->
                val tag =
                    when (mode) {
                        ScalingMode.TOTAL_WEIGHT -> "scale_mode_total"
                        ScalingMode.LOAF_COUNT -> "scale_mode_loaves"
                        ScalingMode.PAN_BANNETON -> "scale_mode_pan"
                    }
                FilterChip(
                    selected = state.scalingMode == mode,
                    onClick = { onAction(CrumbAction.SetScalingMode(mode)) },
                    label = { Text(mode.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag(tag),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        ScalingModeBody(state = state, onAction = onAction)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScalingModeBody(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    when (state.scalingMode) {
        ScalingMode.TOTAL_WEIGHT -> {
            MetricStepperRow(
                label = "Target Total Dough",
                valueText = "${state.breakdown.totalDoughWeightG.toInt()} g",
                onDecrement = { onAction(CrumbAction.AdjustTotalWeight(-50.0)) },
                onIncrement = { onAction(CrumbAction.AdjustTotalWeight(50.0)) },
                decrementTag = "weight_decrement_btn",
                incrementTag = "weight_increment_btn",
                valueTag = "scaled_total_weight_value",
            )
        }
        ScalingMode.LOAF_COUNT -> {
            MetricStepperRow(
                label = "Loaf / Ball Count",
                valueText = "${state.loafCount}",
                onDecrement = { onAction(CrumbAction.AdjustLoafCount(-1)) },
                onIncrement = { onAction(CrumbAction.AdjustLoafCount(1)) },
                decrementTag = "loaf_count_dec",
                incrementTag = "loaf_count_inc",
                valueTag = "loaf_count_value",
            )
            Spacer(modifier = Modifier.height(6.dp))
            MetricStepperRow(
                label = "Weight per Loaf",
                valueText = "${state.weightPerLoafG.toInt()} g",
                onDecrement = { onAction(CrumbAction.AdjustWeightPerLoaf(-50.0)) },
                onIncrement = { onAction(CrumbAction.AdjustWeightPerLoaf(50.0)) },
            )
        }
        ScalingMode.PAN_BANNETON -> {
            MetricStepperRow(
                label = "Number of Pans",
                valueText = "${state.loafCount}",
                onDecrement = { onAction(CrumbAction.AdjustLoafCount(-1)) },
                onIncrement = { onAction(CrumbAction.AdjustLoafCount(1)) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PanPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = state.selectedPanPreset == preset,
                        onClick = { onAction(CrumbAction.SelectPanPreset(preset)) },
                        label = {
                            Text(
                                "${preset.label} (${preset.targetDoughG.toInt()}g)",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HydrationAndFlourCard(
    state: CrumbRatioUiState,
    onAction: (CrumbAction) -> Unit,
    onAddFlourClick: () -> Unit,
) {
    HearthCard {
        EditorialSectionHeader(
            title = "Hydration, Levain & Flour Blend",
            subtitle = "True total hydration accounts for preferment flour & water",
        )
        Spacer(modifier = Modifier.height(10.dp))
        MetricStepperRow(
            label = "True Hydration",
            valueText = "${state.activeFormula.waterPercent.toInt()}%",
            onDecrement = { onAction(CrumbAction.AdjustHydration(-1.0)) },
            onIncrement = { onAction(CrumbAction.AdjustHydration(1.0)) },
            decrementTag = "hydration_decrement_btn",
            incrementTag = "hydration_increment_btn",
            valueTag = "hydration_value_text",
        )
        Spacer(modifier = Modifier.height(6.dp))
        MetricStepperRow(
            label = "Sea Salt",
            valueText = "${state.activeFormula.saltPercent}%",
            onDecrement = { onAction(CrumbAction.AdjustSalt(-0.1)) },
            onIncrement = { onAction(CrumbAction.AdjustSalt(0.1)) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Preferment Type",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrefermentType.entries.forEach { type ->
                FilterChip(
                    selected = state.activeFormula.preferment.type == type,
                    onClick = { onAction(CrumbAction.SetPrefermentType(type)) },
                    label = { Text(type.name.lowercase().replaceFirstChar { it.uppercase() }, maxLines = 1) },
                )
            }
        }
        if (state.activeFormula.preferment.type != PrefermentType.NONE) {
            Spacer(modifier = Modifier.height(6.dp))
            MetricStepperRow(
                label = "Preferment Flour Share",
                valueText = "${state.activeFormula.preferment.flourPercentOfTotal.toInt()}%",
                onDecrement = { onAction(CrumbAction.AdjustPrefermentPercent(-2.0)) },
                onIncrement = { onAction(CrumbAction.AdjustPrefermentPercent(2.0)) },
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        FlourBlendEditorSection(state = state, onAction = onAction, onAddFlourClick = onAddFlourClick)
    }
}

@Composable
private fun FlourBlendEditorSection(
    state: CrumbRatioUiState,
    onAction: (CrumbAction) -> Unit,
    onAddFlourClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "Flour Blend (${state.activeFormula.flours.size})",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        OutlinedButton(
            onClick = onAddFlourClick,
            modifier = Modifier.sizeIn(minHeight = 48.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Text(" Add Flour", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    Spacer(modifier = Modifier.height(6.dp))
    state.activeFormula.flours.forEach { flour ->
        MetricStepperRow(
            label = flour.name,
            valueText = "${flour.percentage.toInt()}%",
            onDecrement = {
                if (flour.percentage <= 5.0 && state.activeFormula.flours.size > 1) {
                    onAction(CrumbAction.RemoveFlourFromBlend(flour.id))
                } else {
                    onAction(CrumbAction.AdjustFlourShare(flour.id, -5.0))
                }
            },
            onIncrement = { onAction(CrumbAction.AdjustFlourShare(flour.id, 5.0)) },
        )
    }
}

@Composable
private fun WeightsLedgerCard(state: CrumbRatioUiState) {
    HearthCard(modifier = Modifier.testTag("weights_ledger_card")) {
        EditorialSectionHeader(
            title = "Baker's Weight Ledger",
            subtitle =
            "Total Baker's %: ${state.breakdown.totalBakerPercent}% · " +
                "Whole Grain: ${state.breakdown.wholeGrainPercent.toInt()}%",
        )
        Spacer(modifier = Modifier.height(8.dp))
        state.breakdown.rows.forEach { row ->
            LedgerIngredientRow(
                name = row.label,
                grams = row.grams,
                percent = row.bakerPercent,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddFlourDialog(onDismiss: () -> Unit, onConfirm: (String, FlourType, Double) -> Unit) {
    var selectedType by rememberSaveable { mutableStateOf(FlourType.WHOLE_WHEAT) }
    var customName by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Flour to Blend") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FlourType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.displayName, maxLines = 1) },
                        )
                    }
                }
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text("Optional Mill / Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(customName, selectedType, 15.0) }) {
                Text("Add (15%)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SaveFormulaDialog(
    defaultName: String,
    defaultCategory: FormulaCategory,
    onDismiss: () -> Unit,
    onConfirm: (String, FormulaCategory, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(defaultName) }
    var description by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(defaultCategory) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Custom Formula") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Formula Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Tasting / Method Notes") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FormulaCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, maxLines = 1) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, category, description) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
