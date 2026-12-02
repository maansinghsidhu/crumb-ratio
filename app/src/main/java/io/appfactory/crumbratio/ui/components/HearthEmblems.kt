package io.appfactory.crumbratio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Bespoke Hearth Bakery & Stone-Milled Einkorn Wheat Emblem for CrumbRatio.
 * Draws a concentric flour-sieve halo, scored sourdough boule silhouette, and flanking wheat ears.
 */
@Composable
fun HearthWheatEmblem(modifier: Modifier = Modifier, size: Dp = 96.dp) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceContainer = MaterialTheme.colorScheme.primaryContainer
    val outlineHairline = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension / 2f

        // Outer parchment proofing halo
        drawCircle(
            color = surfaceContainer.copy(alpha = 0.65f),
            radius = r * 0.92f,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = outlineHairline,
            radius = r * 0.92f,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.03f),
        )

        // Subtle hydration arc on the top-right rim
        drawArc(
            color = primaryColor,
            startAngle = -140f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.80f, cy - r * 0.80f),
            size = Size(r * 1.60f, r * 1.60f),
            style = Stroke(width = r * 0.055f, cap = StrokeCap.Round),
        )

        // Scored sourdough boule dome
        val domePath =
            Path().apply {
                moveTo(cx - r * 0.48f, cy + r * 0.24f)
                cubicTo(
                    cx - r * 0.50f,
                    cy - r * 0.26f,
                    cx + r * 0.50f,
                    cy - r * 0.26f,
                    cx + r * 0.48f,
                    cy + r * 0.24f,
                )
                close()
            }
        drawPath(path = domePath, color = primaryColor.copy(alpha = 0.92f))

        // Caramelized ear slash on the boule
        val earPath =
            Path().apply {
                moveTo(cx - r * 0.22f, cy - r * 0.04f)
                quadraticTo(cx, cy - r * 0.19f, cx + r * 0.24f, cy - r * 0.02f)
            }
        drawPath(
            path = earPath,
            color = surfaceContainer,
            style = Stroke(width = r * 0.065f, cap = StrokeCap.Round),
        )

        // Flanking einkorn wheat grains
        drawWheatEar(
            cx = cx - r * 0.46f,
            baseY = cy + r * 0.38f,
            tipX = cx - r * 0.64f,
            tipY = cy - r * 0.26f,
            color = secondaryColor,
            grainRadius = r * 0.055f,
        )
        drawWheatEar(
            cx = cx + r * 0.46f,
            baseY = cy + r * 0.38f,
            tipX = cx + r * 0.64f,
            tipY = cy - r * 0.26f,
            color = tertiaryColor,
            grainRadius = r * 0.055f,
        )
    }
}

private fun DrawScope.drawWheatEar(
    cx: Float,
    baseY: Float,
    tipX: Float,
    tipY: Float,
    color: Color,
    grainRadius: Float,
) {
    drawLine(
        color = color.copy(alpha = 0.85f),
        start = Offset(cx, baseY),
        end = Offset(tipX, tipY),
        strokeWidth = grainRadius * 0.45f,
        cap = StrokeCap.Round,
    )
    listOf(0.35f, 0.58f, 0.80f).forEach { t ->
        val px = cx + (tipX - cx) * t
        val py = baseY + (tipY - baseY) * t
        drawOval(
            color = color,
            topLeft = Offset(px - grainRadius, py - grainRadius * 0.75f),
            size = Size(grainRadius * 2f, grainRadius * 1.5f),
        )
    }
}
