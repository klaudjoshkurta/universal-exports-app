package com.klaudjoshkurta.qlabs.feature.gadgets.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.*
import com.klaudjoshkurta.qlabs.core.security.hardware.SpiritLevelData
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@Composable
fun SpiritLevelScreen(
    spiritLevelData: SpiritLevelData,
    onNavigateBack: () -> Unit
) {
    val pitch = spiritLevelData.pitch
    val roll = spiritLevelData.roll
    val isLevel = pitch.absoluteValue <= 2f && roll.absoluteValue <= 2f
    val accent by animateColorAsState(if (isLevel) Teal else Gold, label = "accent")

    // Bubble position as a fraction of its travel; full travel is 45 degrees of tilt.
    val bubble by animateOffsetAsState(
        targetValue = Offset((roll / 45f).coerceIn(-1f, 1f), (pitch / 45f).coerceIn(-1f, 1f)),
        label = "bubble"
    )

    FieldScaffold(crumb = "Gadget Lab", title = "Spirit Level", onBack = onNavigateBack) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isLevel) "LEVEL" else "TILTED",
                style = MaterialTheme.typography.headlineLarge,
                color = accent
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.sizeIn(maxWidth = 360.dp, maxHeight = 360.dp).aspectRatio(1f)) {
                val outer = size.minDimension / 2f - 4.dp.toPx()
                val target = 34.dp.toPx()
                val bubbleRadius = 24.dp.toPx()
                val travel = outer - bubbleRadius - 20.dp.toPx()

                drawCircle(
                    Brush.radialGradient(0.4f to Ink, 1f to NavyDial, center = center, radius = outer),
                    outer
                )
                drawCircle(Hairline, outer, style = Stroke(1.dp.toPx()))
                drawTicks(72, 18, outer - 4.dp.toPx(), Ash.copy(alpha = 0.5f), Bone)
                drawCircle(Hairline, travel * 0.66f, style = Stroke(1.dp.toPx()))
                drawLine(Hairline, center - Offset(travel, 0f), center + Offset(travel, 0f), 1.dp.toPx())
                drawLine(Hairline, center - Offset(0f, travel), center + Offset(0f, travel), 1.dp.toPx())
                drawCircle(accent, target, style = Stroke(2.dp.toPx()))

                val at = center + bubble * travel
                drawCircle(accent.copy(alpha = 0.25f), bubbleRadius, at)
                drawCircle(accent, bubbleRadius, at, style = Stroke(1.5.dp.toPx()))
                drawCircle(accent, 3.dp.toPx(), at)
            }
        }
        Column(Modifier.padding(20.dp)) {
            DataStrip(left = "Tilt", right = "Level within 2°")
            ReadoutRow("Pitch", tiltLabel(pitch))
            ReadoutRow("Roll", tiltLabel(roll))
        }
    }
}

// Rounding first and adding zero avoids showing "-0.0°".
private fun tiltLabel(degrees: Float): String = "%.1f°".format((degrees * 10).roundToInt() / 10f + 0f)
