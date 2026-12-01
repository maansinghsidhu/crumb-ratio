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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import kotlin.math.sin

/**
 * Signature interactive Canvas Hydration & Flour-Blend Radial Composition Wheel.
 * Outer segmented ring: multi-flour blend proportions (tap any segment or legend chip to inspect).
 * Inner amber arc: true total hydration (50%–100%+) with preferment contribution indicator.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HydrationCompositionWheel(
    breakdown: ScaledFormulaBreakdown,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var selectedSliceIndex by remember(breakdown.flourSlices.size) { mutableIntStateOf(-1) }
    val latestSlices by rememberUpdatedState(breakdown.flourSlices)

    val targetHydrationSweep =
        ((breakdown.trueHydrationPercent.toFloat() - 40f) / 70f).coerceIn(0.08f, 1f) * 300f
    val animatedHydrationSweep by animateFloatAsState(
        targetValue = targetHydrationSweep,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f),
        label = "hydrationSweep",
    )

    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceWell = MaterialTheme.colorScheme.surfaceContainerLowest

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("hydration_composition_wheel"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .size(220.dp)
                    .semantics {
                        contentDescription =
                            "Hydration wheel ${breakdown.trueHydrationPercent}% across " +
                                "${breakdown.flourSlices.size} flours"
                    }.pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val rawDeg =
                                Math.toDegrees(
                                    atan2((offset.y - cy).toDouble(), (offset.x - cx).toDouble()),
                                )
                            val angleDeg = (rawDeg + 90.0 + 360.0) % 360.0
                            val slices = latestSlices
                            var running = 0.0
                            var hit = -1
                            slices.forEachIndexed { idx, slice ->
                                val span = (slice.sharePercent / 100.0) * 360.0
                                if (angleDeg >= running && angleDeg <= running + span) {
                                    hit = idx
                                }
                                running += span
                            }
                            selectedSliceIndex = if (selectedSliceIndex == hit) -1 else hit
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(220.dp)) {
                val outerStroke = 18.dp.toPx()
                val innerStroke = 11.dp.toPx()
                val outerInset = outerStroke / 2f + 6.dp.toPx()
                val innerInset = outerInset + outerStroke + 8.dp.toPx()

                // Recessed well circle
                drawCircle(
                    color = surfaceWell,
                    radius = (size.minDimension / 2f) - innerInset - innerStroke / 2f,
                )

                // Outer flour-blend segments
                var startAngle = -90f
                val gap = if (breakdown.flourSlices.size > 1) 3.5f else 0f
                breakdown.flourSlices.forEachIndexed { idx, slice ->
                    val sweep = ((slice.sharePercent.toFloat() / 100f) * 360f - gap).coerceAtLeast(4f)
                    val isSelected = selectedSliceIndex == idx
                    val strokeW = if (isSelected) outerStroke + 4.dp.toPx() else outerStroke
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

                // Inner hydration track (300 deg gauge)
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

                // Inner animated hydration arc
                drawArc(
                    color = primaryColor,
                    startAngle = 120f,
                    sweepAngle = animatedHydrationSweep,
                    useCenter = false,
                    topLeft = innerTopLeft,
                    size = innerSize,
                    style = Stroke(width = innerStroke, cap = StrokeCap.Round),
                )

                // Preferment notch marker on inner ring when preferment active
                if (breakdown.prefermentTotalG > 0.0) {
                    val prefAngleDeg = 120f + animatedHydrationSweep.coerceAtLeast(10f)
                    val rad = Math.toRadians(prefAngleDeg.toDouble())
                    val radius = (size.minDimension / 2f) - innerInset
                    val dotCenter =
                        Offset(
                            x = center.x + (radius * cos(rad)).toFloat(),
                            y = center.y + (radius * sin(rad)).toFloat(),
                        )
                    drawCircle(color = secondaryColor, radius = 6.dp.toPx(), center = dotCenter)
                }
            }

            // Center editorial readout
            val inspectedSlice = breakdown.flourSlices.getOrNull(selectedSliceIndex)
            AnimatedContent(targetState = inspectedSlice, label = "wheelCenter") { slice ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp),
                ) {
                    if (slice == null) {
                        Text(
                            text = "${breakdown.trueHydrationPercent}%",
                            style = MonoHeroMetricStyle,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = "TRUE HYDRATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${breakdown.totalDoughWeightG.toInt()} g",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    } else {
                        Text(
                            text = "${slice.sharePercent}%",
                            style = MonoHeroMetricStyle,
                            color = swatchForFlour(slice.flourType),
                            maxLines = 1,
                        )
                        Text(
                            text = slice.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${slice.grams} g total",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        FlourSliceLegend(
            slices = breakdown.flourSlices,
            selectedIndex = selectedSliceIndex,
            onSelect = { idx ->
                selectedSliceIndex = if (selectedSliceIndex == idx) -1 else idx
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlourSliceLegend(
    slices: List<FlourWheelSlice>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        slices.forEachIndexed { idx, slice ->
            val selected = idx == selectedIndex
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                        ).clickable { onSelect(idx) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(swatchForFlour(slice.flourType)),
                )
                Text(
                    text = "${slice.name} ${slice.sharePercent.toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

fun swatchForFlour(flourType: FlourType): Color =
    when (flourType) {
        FlourType.BREAD -> FlourSwatchBread
        FlourType.WHOLE_WHEAT -> FlourSwatchWholeWheat
        FlourType.RYE -> FlourSwatchRye
        FlourType.SPELT_EINKORN -> FlourSwatchSpelt
        FlourType.TIPO_00 -> FlourSwatchTipo00
        FlourType.ALL_PURPOSE -> FlourSwatchAllPurpose
        FlourType.SEMOLINA -> FlourSwatchSemolina
    }
