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
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.R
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
            defaultName = stringResource(R.string.dialog_save_formula_default_name, state.activeFormula.name),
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
                    text = stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.onboarding_subtitle),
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
                    contentDescription = stringResource(R.string.cd_dismiss_welcome_tip),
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
                    stringResource(state.activeFormula.category.labelRes)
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
                    contentDescription = stringResource(R.string.cd_save_custom_formula),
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
                label = stringResource(R.string.stat_total_flour),
                value = stringResource(R.string.unit_grams_value, state.breakdown.totalFlourG.toInt()),
                modifier = Modifier.weight(1f),
            )
            SummaryStatPill(
                label = stringResource(R.string.stat_total_water),
                value = stringResource(R.string.unit_grams_value, state.breakdown.totalWaterG.toInt()),
                modifier = Modifier.weight(1f),
            )
            SummaryStatPill(
                label = stringResource(R.string.stat_per_loaf),
                value = stringResource(R.string.unit_grams_value, state.breakdown.weightPerLoafG.toInt()),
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
                text = " " + stringResource(R.string.cta_start_bake_timer),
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
                textAlign = TextAlign.Center,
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
            title = stringResource(R.string.scale_section_title),
            subtitle = stringResource(R.string.scale_section_subtitle),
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
                    label = {
                        Text(stringResource(mode.labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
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
                label = stringResource(R.string.label_target_total_dough),
                valueText = stringResource(R.string.unit_grams_value, state.breakdown.totalDoughWeightG.toInt()),
                onDecrement = { onAction(CrumbAction.AdjustTotalWeight(-50.0)) },
                onIncrement = { onAction(CrumbAction.AdjustTotalWeight(50.0)) },
                decrementTag = "weight_decrement_btn",
                incrementTag = "weight_increment_btn",
                valueTag = "scaled_total_weight_value",
            )
        }
        ScalingMode.LOAF_COUNT -> {
            MetricStepperRow(
                label = stringResource(R.string.label_loaf_ball_count),
                valueText = "${state.loafCount}",
                onDecrement = { onAction(CrumbAction.AdjustLoafCount(-1)) },
                onIncrement = { onAction(CrumbAction.AdjustLoafCount(1)) },
                decrementTag = "loaf_count_dec",
                incrementTag = "loaf_count_inc",
                valueTag = "loaf_count_value",
            )
            Spacer(modifier = Modifier.height(6.dp))
            MetricStepperRow(
                label = stringResource(R.string.label_weight_per_loaf),
                valueText = stringResource(R.string.unit_grams_value, state.weightPerLoafG.toInt()),
                onDecrement = { onAction(CrumbAction.AdjustWeightPerLoaf(-50.0)) },
                onIncrement = { onAction(CrumbAction.AdjustWeightPerLoaf(50.0)) },
                decrementTag = "weight_per_loaf_dec",
                incrementTag = "weight_per_loaf_inc",
                valueTag = "weight_per_loaf_value",
            )
        }
        ScalingMode.PAN_BANNETON -> {
            MetricStepperRow(
                label = stringResource(R.string.label_number_of_pans),
                valueText = "${state.loafCount}",
                onDecrement = { onAction(CrumbAction.AdjustLoafCount(-1)) },
                onIncrement = { onAction(CrumbAction.AdjustLoafCount(1)) },
                decrementTag = "pan_count_dec",
                incrementTag = "pan_count_inc",
                valueTag = "pan_count_value",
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
                                stringResource(
                                    R.string.pan_preset_chip_format,
                                    stringResource(preset.labelRes),
                                    preset.targetDoughG.toInt(),
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier.testTag("pan_preset_${preset.name.lowercase()}"),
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
            title = stringResource(R.string.hydration_section_title),
            subtitle = stringResource(R.string.hydration_section_subtitle),
        )
        Spacer(modifier = Modifier.height(10.dp))
        MetricStepperRow(
            label = stringResource(R.string.label_true_hydration),
            valueText = "${state.activeFormula.waterPercent.toInt()}%",
            onDecrement = { onAction(CrumbAction.AdjustHydration(-1.0)) },
            onIncrement = { onAction(CrumbAction.AdjustHydration(1.0)) },
            decrementTag = "hydration_decrement_btn",
            incrementTag = "hydration_increment_btn",
            valueTag = "hydration_value_text",
        )
        Spacer(modifier = Modifier.height(6.dp))
        MetricStepperRow(
            label = stringResource(R.string.label_sea_salt),
            valueText = "${state.activeFormula.saltPercent}%",
            onDecrement = { onAction(CrumbAction.AdjustSalt(-0.1)) },
            onIncrement = { onAction(CrumbAction.AdjustSalt(0.1)) },
            decrementTag = "salt_decrement_btn",
            incrementTag = "salt_increment_btn",
            valueTag = "salt_value_text",
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.label_preferment_type),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrefermentType.entries.forEach { type ->
                FilterChip(
                    selected = state.activeFormula.preferment.type == type,
                    onClick = { onAction(CrumbAction.SetPrefermentType(type)) },
                    label = { Text(stringResource(type.chipLabelRes), maxLines = 1) },
                    modifier = Modifier.testTag("preferment_chip_${type.name.lowercase()}"),
                )
            }
        }
        if (state.activeFormula.preferment.type != PrefermentType.NONE) {
            Spacer(modifier = Modifier.height(6.dp))
            MetricStepperRow(
                label = stringResource(R.string.label_preferment_flour_share),
                valueText = "${state.activeFormula.preferment.flourPercentOfTotal.toInt()}%",
                onDecrement = { onAction(CrumbAction.AdjustPrefermentPercent(-2.0)) },
                onIncrement = { onAction(CrumbAction.AdjustPrefermentPercent(2.0)) },
                decrementTag = "preferment_pct_dec",
                incrementTag = "preferment_pct_inc",
                valueTag = "preferment_pct_value",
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
            text = stringResource(R.string.label_flour_blend_count, state.activeFormula.flours.size),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        OutlinedButton(
            onClick = onAddFlourClick,
            modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("add_flour_btn"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Text(" " + stringResource(R.string.action_add_flour), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    Spacer(modifier = Modifier.height(6.dp))
    state.activeFormula.flours.forEachIndexed { index, flour ->
        val displayFlourName =
            if (flour.name == flour.flourType.displayName) {
                stringResource(flour.flourType.displayNameRes)
            } else {
                flour.name
            }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            MetricStepperRow(
                label = displayFlourName,
                valueText = "${flour.percentage.toInt()}%",
                onDecrement = {
                    if (flour.percentage <= 5.0 && state.activeFormula.flours.size > 1) {
                        onAction(CrumbAction.RemoveFlourFromBlend(flour.id))
                    } else {
                        onAction(CrumbAction.AdjustFlourShare(flour.id, -5.0))
                    }
                },
                onIncrement = { onAction(CrumbAction.AdjustFlourShare(flour.id, 5.0)) },
                decrementTag = "flour_dec_$index",
                incrementTag = "flour_inc_$index",
                valueTag = "flour_val_$index",
                modifier = Modifier.weight(1f),
            )
            if (state.activeFormula.flours.size > 1) {
                IconButton(
                    onClick = { onAction(CrumbAction.RemoveFlourFromBlend(flour.id)) },
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("remove_flour_$index"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_remove_flour, displayFlourName),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightsLedgerCard(state: CrumbRatioUiState) {
    HearthCard(modifier = Modifier.testTag("weights_ledger_card")) {
        EditorialSectionHeader(
            title = stringResource(R.string.weights_ledger_title),
            subtitle =
            stringResource(
                R.string.weights_ledger_subtitle,
                state.breakdown.totalBakerPercent.toString(),
                state.breakdown.wholeGrainPercent.toInt(),
            ),
        )
        Spacer(modifier = Modifier.height(8.dp))
        state.breakdown.rows.forEach { row ->
            LedgerIngredientRow(
                name = localizedLedgerRowLabel(row.label),
                grams = row.grams,
                percent = row.bakerPercent,
            )
        }
    }
}

@Composable
private fun localizedLedgerRowLabel(rawLabel: String): String {
    val exactMatch =
        when (rawLabel) {
            "Water (Direct Mix)" -> stringResource(R.string.ledger_water_direct)
            "  ↳ Preferment Flour" -> stringResource(R.string.ledger_preferment_flour)
            "  ↳ Preferment Water" -> stringResource(R.string.ledger_preferment_water)
            "Fine Sea Salt" -> stringResource(R.string.ledger_fine_sea_salt)
            "Instant Yeast" -> stringResource(R.string.ledger_instant_yeast)
            "Olive Oil / Butter" -> stringResource(R.string.ledger_olive_oil_butter)
            "Honey / Sugar" -> stringResource(R.string.ledger_honey_sugar)
            else -> null
        }
    if (exactMatch != null) return exactMatch

    val flourTypeMatch = FlourType.entries.firstOrNull { it.displayName == rawLabel }
    if (flourTypeMatch != null) return stringResource(flourTypeMatch.displayNameRes)

    val prefTypeMatch = PrefermentType.entries.firstOrNull { rawLabel.startsWith("${it.displayName} (") }
    if (prefTypeMatch != null) {
        val hydPart = rawLabel.substringAfter("(").substringBefore("%").trim()
        return stringResource(
            R.string.ledger_preferment_summary_format,
            stringResource(prefTypeMatch.displayNameRes),
            hydPart,
        )
    }
    return rawLabel
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun AddFlourDialog(onDismiss: () -> Unit, onConfirm: (String, FlourType, Double) -> Unit) {
    var selectedType by rememberSaveable { mutableStateOf(FlourType.WHOLE_WHEAT) }
    var customName by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("add_flour_dialog"),
        title = { Text(stringResource(R.string.dialog_add_flour_title)) },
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
                            label = { Text(stringResource(type.displayNameRes), maxLines = 1) },
                            modifier = Modifier.testTag("add_flour_type_${type.name.lowercase()}"),
                        )
                    }
                }
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text(stringResource(R.string.dialog_add_flour_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_flour_name_input"),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(customName, selectedType, 15.0) },
                modifier = Modifier.testTag("add_flour_confirm_btn"),
            ) {
                Text(stringResource(R.string.dialog_add_flour_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("add_flour_cancel_btn"),
            ) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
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
        modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("save_formula_dialog"),
        title = { Text(stringResource(R.string.dialog_save_formula_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.dialog_save_formula_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("save_formula_name_input"),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.dialog_save_formula_notes_label)) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("save_formula_notes_input"),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FormulaCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(stringResource(cat.labelRes), maxLines = 1) },
                            modifier = Modifier.testTag("save_formula_cat_${cat.name.lowercase()}"),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, category, description) },
                modifier = Modifier.testTag("save_formula_confirm_btn"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("save_formula_cancel_btn"),
            ) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
