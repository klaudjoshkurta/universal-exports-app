package com.klaudjoshkurta.qlabs.feature.gadgets.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.*

private val directions = listOf(
    "North", "North-east", "East", "South-east", "South", "South-west", "West", "North-west"
)

@Composable
fun CompassScreen(
    heading: Float,
    onNavigateBack: () -> Unit
) {
    val degrees = ((heading.toInt() % 360) + 360) % 360
    val direction = directions[(((degrees + 22.5f) / 45f).toInt()) % 8]

    FieldScaffold(crumb = "Gadget Lab", title = "Field Compass", onBack = onNavigateBack) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            CompassDial(heading, Modifier.sizeIn(maxWidth = 380.dp, maxHeight = 380.dp).aspectRatio(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("%03d°".format(degrees), style = MaterialTheme.typography.displayLarge)
                SectionLabel(direction, color = Teal)
            }
        }
        Column(Modifier.padding(20.dp)) {
            DataStrip(left = "Bearing", right = "Magnetic north")
            Text(
                text = "Hold the phone flat and away from metal. The gold pointer shows where the top of the phone is facing.",
                style = MaterialTheme.typography.bodyMedium,
                color = Ash,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun CompassDial(heading: Float, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val cardinal = MaterialTheme.typography.titleLarge
    val number = MaterialTheme.typography.labelSmall

    Canvas(modifier) {
        val outer = size.minDimension / 2f - 14.dp.toPx()
        val labels = outer - 32.dp.toPx()

        drawCircle(
            Brush.radialGradient(0.5f to Ink, 1f to NavyDial, center = center, radius = outer),
            outer
        )
        drawCircle(Hairline, outer, style = Stroke(1.dp.toPx()))
        drawCircle(Hairline, outer * 0.6f, style = Stroke(1.dp.toPx()))

        rotate(-heading) {
            drawTicks(72, 6, outer - 4.dp.toPx(), Ash.copy(alpha = 0.5f), Bone)
            for (angle in 0 until 360 step 30) {
                val isCardinal = angle % 90 == 0
                val label = when (angle) {
                    0 -> "N"
                    90 -> "E"
                    180 -> "S"
                    270 -> "W"
                    else -> angle.toString()
                }
                val text = measurer.measure(label, if (isCardinal) cardinal else number)
                rotate(angle.toFloat()) {
                    drawText(
                        text,
                        color = if (angle == 0) Teal else if (isCardinal) Bone else Ash,
                        topLeft = Offset(
                            center.x - text.size.width / 2f,
                            center.y - labels - text.size.height / 2f
                        )
                    )
                }
            }
        }

        val tip = center.y - outer + 2.dp.toPx()
        val half = 7.dp.toPx()
        drawPath(
            Path().apply {
                moveTo(center.x, tip)
                lineTo(center.x - half, tip - half * 1.6f)
                lineTo(center.x + half, tip - half * 1.6f)
                close()
            },
            Gold
        )
        drawArc(
            color = Ember,
            startAngle = -98f,
            sweepAngle = 16f,
            useCenter = false,
            topLeft = center - Offset(outer, outer),
            size = Size(outer * 2, outer * 2),
            style = Stroke(3.dp.toPx())
        )
    }
}
