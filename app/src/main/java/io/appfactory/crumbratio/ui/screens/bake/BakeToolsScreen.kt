package io.appfactory.crumbratio.ui.screens.bake

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.domain.engine.DdtCalculatorEngine
import io.appfactory.crumbratio.domain.engine.FermentationScheduleEngine
import io.appfactory.crumbratio.domain.model.ActiveBakeSession
import io.appfactory.crumbratio.domain.model.BakeStage
import io.appfactory.crumbratio.domain.model.BakeStageStatus
import io.appfactory.crumbratio.domain.model.MixerFrictionPreset
import io.appfactory.crumbratio.domain.model.StarterRatioPreset
import io.appfactory.crumbratio.domain.model.WaterTempStatus
import io.appfactory.crumbratio.platform.AppTier
import io.appfactory.crumbratio.ui.BakeSubTab
import io.appfactory.crumbratio.ui.CrumbAction
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.components.EditorialSectionHeader
import io.appfactory.crumbratio.ui.components.HearthCard
import io.appfactory.crumbratio.ui.components.LocalHapticsEnabled
import io.appfactory.crumbratio.ui.components.MetricStepperRow
import io.appfactory.crumbratio.ui.components.ProPreviewGateCard
import io.appfactory.crumbratio.ui.theme.MonoHeroMetricStyle
import io.appfactory.crumbratio.ui.theme.MonoMetricStyle
import kotlinx.coroutines.delay

@Composable
fun BakeToolsScreen(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().testTag("bake_tools_screen")) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            BakeSubTab.entries.forEachIndexed { index, subTab ->
                val tag =
                    when (subTab) {
                        BakeSubTab.DDT -> "bake_subtab_ddt"
                        BakeSubTab.TIMER -> "bake_subtab_timer"
                        BakeSubTab.REVERSE -> "bake_subtab_reverse"
                    }
                SegmentedButton(
                    selected = state.activeBakeSubTab == subTab,
                    onClick = { onAction(CrumbAction.SelectBakeSubTab(subTab)) },
                    shape = SegmentedButtonDefaults.itemShape(index, BakeSubTab.entries.size),
                    icon = {},
                    modifier = Modifier.testTag(tag),
                ) {
                    Text(stringResource(subTab.labelRes), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        when (state.activeBakeSubTab) {
            BakeSubTab.DDT -> DdtCalculatorSection(state = state, onAction = onAction)
            BakeSubTab.TIMER -> FoldTimerSection(state = state, onAction = onAction)
            BakeSubTab.REVERSE -> ReverseScheduleSection(state = state, onAction = onAction)
        }
    }
}

@Composable
private fun DdtCalculatorSection(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "ddt_result") { DdtResultCard(state = state) }
        item(key = "ddt_inputs") { DdtInputsCard(state = state, onAction = onAction) }
    }
}

@Composable
private fun DdtResultCard(state: CrumbRatioUiState) {
    val useC = state.preferences.useCelsius
    val statusColor =
        when (state.ddtResult.status) {
            WaterTempStatus.HOT_CAUTION -> MaterialTheme.colorScheme.error
            WaterTempStatus.ICE_WATER, WaterTempStatus.CHILLED -> MaterialTheme.colorScheme.secondary
            else -> MaterialTheme.colorScheme.tertiary
        }
    HearthCard {
        Text(
            text = stringResource(R.string.ddt_result_header, state.ddtResult.factorMultiplier),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = DdtCalculatorEngine.formatTemp(state.ddtResult.requiredWaterTempC, useC),
                style = MonoHeroMetricStyle,
                color = statusColor,
                maxLines = 1,
                modifier = Modifier.testTag("ddt_required_water_value"),
            )
            Surface(
                color = statusColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = stringResource(state.ddtResult.status.labelRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(state.ddtResult.status.advisoryRes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DdtInputsCard(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    val useC = state.preferences.useCelsius
    HearthCard {
        EditorialSectionHeader(
            title = stringResource(R.string.ddt_inputs_title),
            subtitle = stringResource(R.string.ddt_inputs_subtitle),
        )
        Spacer(modifier = Modifier.height(10.dp))
        MetricStepperRow(
            label = stringResource(R.string.label_desired_dough_temp),
            valueText = DdtCalculatorEngine.formatTemp(state.ddtInput.desiredDoughTempC, useC),
            onDecrement = {
                onAction(
                    CrumbAction.UpdateDdt {
                        it.copy(desiredDoughTempC = (it.desiredDoughTempC - 0.5).coerceIn(18.0, 32.0))
                    },
                )
            },
            onIncrement = {
                onAction(
                    CrumbAction.UpdateDdt {
                        it.copy(desiredDoughTempC = (it.desiredDoughTempC + 0.5).coerceIn(18.0, 32.0))
                    },
                )
            },
            decrementTag = "ddt_target_dec",
            incrementTag = "ddt_target_inc",
        )
        Spacer(modifier = Modifier.height(6.dp))
        MetricStepperRow(
            label = stringResource(R.string.label_ambient_room_temp),
            valueText = DdtCalculatorEngine.formatTemp(state.ddtInput.ambientTempC, useC),
            onDecrement = {
                onAction(CrumbAction.UpdateDdt { it.copy(ambientTempC = (it.ambientTempC - 1.0).coerceIn(10.0, 38.0)) })
            },
            onIncrement = {
                onAction(CrumbAction.UpdateDdt { it.copy(ambientTempC = (it.ambientTempC + 1.0).coerceIn(10.0, 38.0)) })
            },
            decrementTag = "ddt_ambient_dec",
            incrementTag = "ddt_ambient_inc",
        )
        Spacer(modifier = Modifier.height(6.dp))
        MetricStepperRow(
            label = stringResource(R.string.label_flour_temperature),
            valueText = DdtCalculatorEngine.formatTemp(state.ddtInput.flourTempC, useC),
            onDecrement = {
                onAction(CrumbAction.UpdateDdt { it.copy(flourTempC = (it.flourTempC - 1.0).coerceIn(10.0, 35.0)) })
            },
            onIncrement = {
                onAction(CrumbAction.UpdateDdt { it.copy(flourTempC = (it.flourTempC + 1.0).coerceIn(10.0, 35.0)) })
            },
            decrementTag = "ddt_flour_dec",
            incrementTag = "ddt_flour_inc",
        )
        Spacer(modifier = Modifier.height(8.dp))
        DdtStarterAndFrictionSection(state = state, onAction = onAction)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DdtStarterAndFrictionSection(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    val useC = state.preferences.useCelsius
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.label_include_levain_starter),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(end = 10.dp),
        )
        Switch(
            checked = state.ddtInput.includeStarter,
            onCheckedChange = { checked ->
                onAction(CrumbAction.UpdateDdt { it.copy(includeStarter = checked) })
            },
            modifier = Modifier.testTag("ddt_include_starter_switch"),
        )
    }
    if (state.ddtInput.includeStarter) {
        MetricStepperRow(
            label = stringResource(R.string.label_starter_levain_temp),
            valueText = DdtCalculatorEngine.formatTemp(state.ddtInput.starterTempC, useC),
            onDecrement = {
                onAction(
                    CrumbAction.UpdateDdt {
                        it.copy(starterTempC = (it.starterTempC - 1.0).coerceIn(4.0, 35.0))
                    },
                )
            },
            onIncrement = {
                onAction(
                    CrumbAction.UpdateDdt {
                        it.copy(starterTempC = (it.starterTempC + 1.0).coerceIn(4.0, 35.0))
                    },
                )
            },
            decrementTag = "ddt_starter_dec",
            incrementTag = "ddt_starter_inc",
        )
    }
    Spacer(modifier = Modifier.height(10.dp))
    val frictionLabel =
        if (useC) {
            "+${state.ddtInput.frictionFactorC}°C"
        } else {
            val deltaF = kotlin.math.round((state.ddtInput.frictionFactorC * 9.0 / 5.0) * 10.0) / 10.0
            "+$deltaF°F"
        }
    Text(
        text = stringResource(R.string.label_mixer_friction_factor, frictionLabel),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(6.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MixerFrictionPreset.entries.forEach { preset ->
            FilterChip(
                selected = state.ddtInput.frictionFactorC == preset.frictionC,
                onClick = { onAction(CrumbAction.ApplyMixerPreset(preset)) },
                label = { Text(stringResource(preset.labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("mixer_preset_${preset.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun FoldTimerSection(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.activeBake?.id, state.activeBake?.isPaused) {
        while (state.activeBake != null && !state.activeBake.isPaused) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val session = state.activeBake
        if (session == null) {
            item(key = "empty_timer") {
                EmptyFoldTimerCard(
                    formulaName = state.activeFormula.name,
                    onStart = { onAction(CrumbAction.StartActiveBake) },
                )
            }
        } else {
            item(key = "active_timer_card") {
                ActiveFoldTimerCard(session = session, nowMs = nowMs, onAction = onAction)
            }
            item(key = "stage_rail") {
                StageRailCard(stages = session.stages)
            }
        }
    }
}

@Composable
private fun EmptyFoldTimerCard(formulaName: String, onStart: () -> Unit) {
    HearthCard {
        EditorialSectionHeader(
            title = stringResource(R.string.fold_timer_empty_title),
            subtitle = stringResource(R.string.fold_timer_empty_subtitle, formulaName),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("start_fold_timer_btn"),
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Text(
                " " + stringResource(R.string.action_start_formula, formulaName),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ActiveFoldTimerCard(session: ActiveBakeSession, nowMs: Long, onAction: (CrumbAction) -> Unit) {
    val activeStage = session.stages.getOrNull(session.currentStageIndex)
    val remainingSec =
        if (session.isPaused) {
            session.remainingSecondsWhenPaused.coerceAtLeast(0)
        } else {
            ((session.nextStageTriggerMs - nowMs) / 1000L).coerceAtLeast(0L).toInt()
        }
    val countdownText = "%02d:%02d".format(remainingSec / 60, remainingSec % 60)

    HearthCard {
        Text(
            text = session.formulaName.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = activeStage?.title ?: stringResource(R.string.fold_timer_bake_complete),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("active_stage_title"),
        )
        if (activeStage != null) {
            Text(
                text = activeStage.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            AnimatedContent(targetState = countdownText, label = "foldCountdown") { display ->
                Text(
                    text = display,
                    style = MonoHeroMetricStyle,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("fold_timer_countdown"),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            ActiveFoldActionButtons(isPaused = session.isPaused, onAction = onAction)
        } else {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { onAction(CrumbAction.ClearActiveBake) },
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("finish_clear_bake_btn"),
            ) {
                Text(stringResource(R.string.action_finish_clear_bake))
            }
        }
    }
}

@Composable
private fun ActiveFoldActionButtons(isPaused: Boolean, onAction: (CrumbAction) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = {
                if (hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                onAction(CrumbAction.MarkFoldDone)
            },
            modifier = Modifier.weight(1f).sizeIn(minHeight = 48.dp).testTag("mark_fold_done_btn"),
        ) {
            Text(stringResource(R.string.action_mark_fold_done), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = { onAction(CrumbAction.SnoozeFold15Min) },
            modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("snooze_15_min_btn"),
        ) {
            Text(stringResource(R.string.action_snooze_15m), maxLines = 1)
        }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(
            onClick = { onAction(CrumbAction.TogglePauseBake) },
            modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("toggle_pause_bake_btn"),
        ) {
            val icon = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause
            Icon(imageVector = icon, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                stringResource(if (isPaused) R.string.action_resume else R.string.action_pause),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TextButton(
            onClick = { onAction(CrumbAction.ClearActiveBake) },
            modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("end_bake_btn"),
        ) {
            Text(
                stringResource(R.string.action_end_bake),
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StageRailCard(stages: List<BakeStage>) {
    HearthCard {
        EditorialSectionHeader(title = stringResource(R.string.stage_rail_title))
        Spacer(modifier = Modifier.height(8.dp))
        stages.forEach { stage ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val statusCd =
                    stringResource(
                        when (stage.status) {
                            BakeStageStatus.DONE -> R.string.stage_status_done
                            BakeStageStatus.ACTIVE -> R.string.stage_status_active
                            BakeStageStatus.PENDING -> R.string.stage_status_pending
                        },
                    )
                Icon(
                    imageVector =
                    when (stage.status) {
                        BakeStageStatus.DONE -> Icons.Rounded.CheckCircle
                        BakeStageStatus.ACTIVE -> Icons.Rounded.Schedule
                        BakeStageStatus.PENDING -> Icons.Rounded.RadioButtonUnchecked
                    },
                    contentDescription = statusCd,
                    tint =
                    when (stage.status) {
                        BakeStageStatus.DONE -> MaterialTheme.colorScheme.tertiary
                        BakeStageStatus.ACTIVE -> MaterialTheme.colorScheme.primary
                        BakeStageStatus.PENDING -> MaterialTheme.colorScheme.outline
                    },
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stage.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stage.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = stringResource(R.string.duration_minutes_short, stage.durationMinutes),
                    style = MonoMetricStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun ReverseScheduleSection(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.testTag("reverse_schedule_list"),
    ) {
        if (!state.isPro) {
            item(key = "pro_gate") {
                ProPreviewGateCard(
                    featureTitle = stringResource(R.string.reverse_pro_title),
                    featureSummary = stringResource(R.string.reverse_pro_summary),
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
            return@LazyColumn
        }
        item(key = "reverse_inputs") { ReverseInputsCard(state = state, onAction = onAction) }
        item(key = "reverse_steps") { ReverseTimelineCard(state = state) }
        item(key = "starter_tracker") { StarterTrackerCard(state = state, onAction = onAction) }
    }
}

@Composable
private fun ReverseInputsCard(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    val lead = state.reversePlan.totalLeadHours
    val bulkH = state.fermentationEstimate.estimatedBulkHours
    val outLabel = "%02d:%02d".format(state.reverseInput.ovenOutHour, state.reverseInput.ovenOutMinute)

    HearthCard {
        EditorialSectionHeader(
            title = stringResource(R.string.reverse_planner_title),
            subtitle = stringResource(R.string.reverse_planner_subtitle, lead.toString(), bulkH.toString()),
        )
        Spacer(modifier = Modifier.height(10.dp))
        MetricStepperRow(
            label = stringResource(R.string.label_target_oven_out_hour),
            valueText = outLabel,
            onDecrement = {
                onAction(CrumbAction.UpdateReverseSchedule { it.copy(ovenOutHour = (it.ovenOutHour + 23) % 24) })
            },
            onIncrement = {
                onAction(CrumbAction.UpdateReverseSchedule { it.copy(ovenOutHour = (it.ovenOutHour + 1) % 24) })
            },
            decrementTag = "reverse_oven_hour_dec",
            incrementTag = "reverse_oven_hour_inc",
            valueTag = "reverse_oven_out_value",
        )
        Spacer(modifier = Modifier.height(6.dp))
        MetricStepperRow(
            label = stringResource(R.string.label_kitchen_ambient_temp),
            valueText = DdtCalculatorEngine.formatTemp(state.reverseInput.ambientTempC, state.preferences.useCelsius),
            onDecrement = {
                onAction(
                    CrumbAction.UpdateReverseSchedule {
                        it.copy(ambientTempC = (it.ambientTempC - 1.0).coerceIn(14.0, 32.0))
                    },
                )
            },
            onIncrement = {
                onAction(
                    CrumbAction.UpdateReverseSchedule {
                        it.copy(ambientTempC = (it.ambientTempC + 1.0).coerceIn(14.0, 32.0))
                    },
                )
            },
            decrementTag = "reverse_ambient_dec",
            incrementTag = "reverse_ambient_inc",
        )
        Spacer(modifier = Modifier.height(6.dp))
        MetricStepperRow(
            label = stringResource(R.string.label_cold_retard_fridge),
            valueText = stringResource(R.string.duration_hours_short, state.reverseInput.coldRetardHours),
            onDecrement = {
                onAction(
                    CrumbAction.UpdateReverseSchedule {
                        it.copy(coldRetardHours = (it.coldRetardHours - 2).coerceIn(0, 36))
                    },
                )
            },
            onIncrement = {
                onAction(
                    CrumbAction.UpdateReverseSchedule {
                        it.copy(coldRetardHours = (it.coldRetardHours + 2).coerceIn(0, 36))
                    },
                )
            },
            decrementTag = "reverse_retard_dec",
            incrementTag = "reverse_retard_inc",
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text =
            stringResource(
                R.string.reverse_rate_line,
                state.fermentationEstimate.rateMultiplier.toString(),
                state.fermentationEstimate.guidance,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.tertiary,
        )
    }
}

@Composable
private fun ReverseTimelineCard(state: CrumbRatioUiState) {
    HearthCard {
        EditorialSectionHeader(title = stringResource(R.string.reverse_timeline_title))
        Spacer(modifier = Modifier.height(8.dp))
        state.reversePlan.steps.forEach { step ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = step.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = FermentationScheduleEngine.formatStepTime(step),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StarterTrackerCard(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    val selectedFeedRatio = state.reverseInput.starterRatio
    val flourG = 25 * selectedFeedRatio.flourParts
    val waterG = 25 * selectedFeedRatio.waterParts
    val peakNote =
        stringResource(
            R.string.starter_peak_note,
            state.fermentationEstimate.estimatedStarterPeakHours.toString(),
        )

    HearthCard {
        EditorialSectionHeader(
            title = stringResource(R.string.starter_tracker_title),
            subtitle = stringResource(R.string.starter_tracker_subtitle),
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            StarterRatioPreset.entries.forEach { preset ->
                FilterChip(
                    selected = selectedFeedRatio == preset,
                    onClick = {
                        onAction(CrumbAction.UpdateReverseSchedule { it.copy(starterRatio = preset) })
                    },
                    label = { Text(preset.label, maxLines = 1) },
                    modifier = Modifier.testTag("starter_ratio_${preset.name.lowercase()}"),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                onAction(
                    CrumbAction.LogStarterFeed(
                        ratio = selectedFeedRatio,
                        starterG = 25.0,
                        ambientTempC = state.reverseInput.ambientTempC,
                        notes = peakNote,
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).testTag("log_starter_feed_btn"),
        ) {
            Text(
                text = stringResource(R.string.action_log_starter_feed, selectedFeedRatio.label, flourG, waterG),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (state.starterFeedLogs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            state.starterFeedLogs.take(4).forEach { log ->
                Text(
                    text =
                    stringResource(
                        R.string.starter_log_row,
                        log.ratio.label,
                        log.starterG.toInt(),
                        log.flourG.toInt(),
                        log.notes,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 2.dp),
                )
            }
        }
    }
}
