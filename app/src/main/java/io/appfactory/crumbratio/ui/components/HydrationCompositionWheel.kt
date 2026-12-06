package io.appfactory.crumbratio.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.domain.model.FlourType
import io.appfactory.crumbratio.domain.model.FlourWheelSlice
import io.appfactory.crumbratio.domain.model.ScaledFormulaBreakdown
import io.appfactory.crumbratio.ui.theme.FlourSwatchAllPurpose
import io.appfactory.crumbratio.ui.theme.FlourSwatchBread
import io.appfactory.crumbratio.ui.theme.FlourSwatchRye
import io.appfactory.crumbratio.ui.theme.FlourSwatchSemolina
import io.appfactory.crumbratio.ui.theme.FlourSwatchSpelt
import io.appfactory.crumbratio.ui.theme.FlourSwatchTipo00
import io.appfactory.crumbratio.ui.theme.FlourSwatchWholeWheat
import io.appfactory.crumbratio.ui.theme.MonoHeroMetricStyle
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Signature interactive Canvas Hydration & Flour-Blend Radial Composition Wheel.
 */
@Composable
fun HydrationCompositionWheel(breakdown: ScaledFormulaBreakdown, modifier: Modifier = Modifier) {
    val haptic = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    var selectedSliceIndex by remember { mutableIntStateOf(-1) }
    val latestSlices by rememberUpdatedState(breakdown.flourSlices)
    val latestHapticsEnabled by rememberUpdatedState(hapticsEnabled)

    LaunchedEffect(breakdown.flourSlices.size) {
        selectedSliceIndex = -1
    }

    val targetHydrationSweep =
        ((breakdown.trueHydrationPercent.toFloat() - 40f) / 70f).coerceIn(0.08f, 1f) * 300f
    val animatedHydrationSweep by animateFloatAsState(
        targetValue = targetHydrationSweep,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f),
        label = "hydrationSweep",
    )

    Column(
        modifier = modifier.fillMaxWidth().testTag("hydration_composition_wheel"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val wheelDescription =
            stringResource(
                R.string.cd_hydration_wheel,
                breakdown.trueHydrationPercent.toString(),
                breakdown.flourSlices.size,
            )
        Box(
            modifier =
            Modifier
                .size(220.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val hit = hitTestSlice(offset, size.width / 2f, size.height / 2f, latestSlices)
                        if (hit >= 0) {
                            selectedSliceIndex = if (selectedSliceIndex == hit) -1 else hit
                            if (latestHapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        } else if (selectedSliceIndex != -1) {
                            selectedSliceIndex = -1
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            WheelCanvas(
                breakdown = breakdown,
                selectedSliceIndex = selectedSliceIndex,
                animatedHydrationSweep = animatedHydrationSweep,
                wheelDescription = wheelDescription,
            )
            WheelCenterReadout(
                breakdown = breakdown,
                inspectedSlice = breakdown.flourSlices.getOrNull(selectedSliceIndex),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        FlourSliceLegend(
            slices = breakdown.flourSlices,
            selectedIndex = selectedSliceIndex,
            onSelect = { idx ->
                selectedSliceIndex = if (selectedSliceIndex == idx) -1 else idx
                if (hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            },
        )
    }
}

@Composable
private fun WheelCanvas(
    breakdown: ScaledFormulaBreakdown,
    selectedSliceIndex: Int,
    animatedHydrationSweep: Float,
    wheelDescription: String,
) {
    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceWell = MaterialTheme.colorScheme.surfaceContainerLowest

    Canvas(
        modifier = Modifier.size(220.dp).clearAndSetSemantics { contentDescription = wheelDescription },
    ) {
        val outerStroke = 18.dp.toPx()
        val innerStroke = 11.dp.toPx()
        val outerInset = outerStroke / 2f + 6.dp.toPx()
        val innerInset = outerInset + outerStroke + 8.dp.toPx()

        drawCircle(color = surfaceWell, radius = (size.minDimension / 2f) - innerInset - innerStroke / 2f)

        var startAngle = -90f
        val gap = if (breakdown.flourSlices.size > 1) 3.5f else 0f
        breakdown.flourSlices.forEachIndexed { idx, slice ->
            val sweep = ((slice.sharePercent.toFloat() / 100f) * 360f - gap).coerceAtLeast(4f)
            val strokeW = if (selectedSliceIndex == idx) outerStroke + 4.dp.toPx() else outerStroke
            drawArc(
                color = swatchForFlour(slice.flourType),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(outerInset, outerInset),
                size = Size(size.width - outerInset * 2f, size.height - outerInset * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Butt),
            )
            startAngle += sweep + gap
        }

        val innerSize = Size(size.width - innerInset * 2f, size.height - innerInset * 2f)
        val innerTopLeft = Offset(innerInset, innerInset)
        drawArc(
            color = trackColor,
            startAngle = 120f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = innerTopLeft,
            size = innerSize,
            style = Stroke(width = innerStroke, cap = StrokeCap.Round),
        )
        drawArc(
            color = primaryColor,
            startAngle = 120f,
            sweepAngle = animatedHydrationSweep,
            useCenter = false,
            topLeft = innerTopLeft,
            size = innerSize,
            style = Stroke(width = innerStroke, cap = StrokeCap.Round),
        )
        if (breakdown.prefermentTotalG > 0.0) {
            val rad = Math.toRadians((120f + animatedHydrationSweep.coerceAtLeast(10f)).toDouble())
            val radius = (size.minDimension / 2f) - innerInset
            val dotCenter =
                Offset(
                    x = center.x + (radius * cos(rad)).toFloat(),
                    y = center.y + (radius * sin(rad)).toFloat(),
                )
            drawCircle(color = secondaryColor, radius = 6.dp.toPx(), center = dotCenter)
        }
    }
}

@Composable
private fun WheelCenterReadout(breakdown: ScaledFormulaBreakdown, inspectedSlice: FlourWheelSlice?) {
    val fontScale = LocalDensity.current.fontScale
    val heroStyle =
        if (fontScale > 1.25f) {
            MonoHeroMetricStyle.copy(fontSize = 22.sp, lineHeight = 26.sp)
        } else {
            MonoHeroMetricStyle
        }
    AnimatedContent(targetState = inspectedSlice, label = "wheelCenter") { slice ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 48.dp),
        ) {
            if (slice == null) {
                Text(
                    text = "${breakdown.trueHydrationPercent}%",
                    style = heroStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.wheel_true_hydration),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.unit_grams_value, breakdown.totalDoughWeightG.toInt()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                val localizedName =
                    if (slice.name == slice.flourType.displayName) {
                        stringResource(slice.flourType.displayNameRes)
                    } else {
                        slice.name
                    }
                Text(
                    text = "${slice.sharePercent}%",
                    style = heroStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = localizedName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.wheel_grams_total, slice.grams.toString()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun hitTestSlice(offset: Offset, cx: Float, cy: Float, slices: List<FlourWheelSlice>): Int {
    val dist = hypot((offset.x - cx).toDouble(), (offset.y - cy).toDouble())
    var hitIndex = -1
    // Ignore center readout taps; outer flour ring spans ~62%..104% of wheel radius
    if (dist in (cx * 0.62)..(cx * 1.04)) {
        val rawDeg = Math.toDegrees(atan2((offset.y - cy).toDouble(), (offset.x - cx).toDouble()))
        val angleDeg = (rawDeg + 90.0 + 360.0) % 360.0
        var running = 0.0
        slices.forEachIndexed { idx, slice ->
            val span = (slice.sharePercent / 100.0) * 360.0
            if (hitIndex == -1 && angleDeg >= running && angleDeg <= running + span) {
                hitIndex = idx
            }
            running += span
        }
    }
    return hitIndex
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlourSliceLegend(slices: List<FlourWheelSlice>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        slices.forEachIndexed { idx, slice ->
            val selected = idx == selectedIndex
            val localizedName =
                if (slice.name == slice.flourType.displayName) {
                    stringResource(slice.flourType.displayNameRes)
                } else {
                    slice.name
                }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier =
                Modifier
                    .sizeIn(minHeight = 48.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ).clickable { onSelect(idx) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("wheel_legend_chip_$idx"),
            ) {
                Box(
                    modifier = Modifier.size(9.dp).clip(CircleShape).background(swatchForFlour(slice.flourType)),
                )
                Text(
                    text = "$localizedName ${slice.sharePercent.toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

fun swatchForFlour(flourType: FlourType): Color = when (flourType) {
    FlourType.BREAD -> FlourSwatchBread
    FlourType.WHOLE_WHEAT -> FlourSwatchWholeWheat
    FlourType.RYE -> FlourSwatchRye
    FlourType.SPELT_EINKORN -> FlourSwatchSpelt
    FlourType.TIPO_00 -> FlourSwatchTipo00
    FlourType.ALL_PURPOSE -> FlourSwatchAllPurpose
    FlourType.SEMOLINA -> FlourSwatchSemolina
}
