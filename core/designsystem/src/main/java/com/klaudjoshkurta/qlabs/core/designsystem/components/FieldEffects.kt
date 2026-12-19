package com.klaudjoshkurta.qlabs.core.designsystem.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ember
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Gold
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ink
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Khaki
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Near-black page with a soft khaki light falling from the top right. */
fun Modifier.fieldBackground(): Modifier = drawBehind {
    drawRect(Ink)
    drawRect(
        Brush.radialGradient(
            colors = listOf(Khaki.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(size.width, size.height * 0.08f),
            radius = size.maxDimension * 0.55f
        )
    )
}

/** The lit bottom edge that marks a selected card or an available action. */
fun Modifier.litEdge(
    intensity: Float,
    line: Color = Gold,
    glow: Color = Ember
): Modifier = clipToBounds().drawBehind {
    if (intensity <= 0f) return@drawBehind
    val base = Offset(size.width / 2f, size.height)
    val radius = size.width * 0.4f
    val squash = min(1f, size.height * 0.6f / radius)
    scale(scaleX = 1f, scaleY = squash, pivot = base) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(glow.copy(alpha = glow.alpha * 0.5f * intensity), Color.Transparent),
                center = base,
                radius = radius
            ),
            radius = radius,
            center = base
        )
    }
    val stroke = 2.dp.toPx()
    drawRect(
        color = line.copy(alpha = intensity),
        topLeft = Offset(0f, size.height - stroke),
        size = Size(size.width, stroke)
    )
}

/** Watch-bezel ticks. Every [majorEvery]th tick is longer and brighter. */
fun DrawScope.drawTicks(
    count: Int,
    majorEvery: Int,
    radius: Float,
    color: Color,
    majorColor: Color
) {
    repeat(count) { i ->
        val major = i % majorEvery == 0
        val angle = Math.toRadians(i * 360.0 / count - 90.0)
        val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
        val length = if (major) 12.dp.toPx() else 6.dp.toPx()
        drawLine(
            color = if (major) majorColor else color,
            start = center + direction * (radius - length),
            end = center + direction * radius,
            strokeWidth = if (major) 2.dp.toPx() else 1.dp.toPx()
        )
    }
}

/** Arc built from separate segments, like a magazine readout. */
fun DrawScope.drawSegmentedArc(
    progress: Float,
    segments: Int,
    startAngle: Float,
    sweepAngle: Float,
    radius: Float,
    strokeWidth: Float,
    color: Color,
    trackColor: Color
) {
    val step = sweepAngle / segments
    val gap = step * 0.22f
    repeat(segments) { i ->
        val fill = (progress * segments - i).coerceIn(0f, 1f)
        drawArc(
            color = if (fill > 0f) color.copy(alpha = color.alpha * (0.35f + 0.65f * fill)) else trackColor,
            startAngle = startAngle + i * step + gap / 2f,
            sweepAngle = step - gap,
            useCenter = false,
            topLeft = center - Offset(radius, radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(strokeWidth, cap = StrokeCap.Butt)
        )
    }
}
