package com.klaudjoshkurta.qlabs.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Bone
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ember
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Gold
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ink
import com.klaudjoshkurta.qlabs.core.designsystem.theme.InkHigh
import kotlin.random.Random

private const val BURN_DURATION_MS = 2500L

/** A lit edge climbs the page and consumes it, trailing embers. */
@Composable
fun BurnAnimationScreen(
    message: String = "Erase all traces, 007.",
    onAnimationFinished: () -> Unit
) {
    var progress by remember { mutableFloatStateOf(0f) }
    val finished by rememberUpdatedState(onAnimationFinished)

    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (progress < 1f) {
            withFrameMillis { progress = ((it - start).toFloat() / BURN_DURATION_MS).coerceIn(0f, 1f) }
        }
        finished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkHigh),
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val edge = size.height * (1f - progress)
            drawRect(Ink, topLeft = Offset(0f, edge), size = Size(size.width, size.height - edge))
            val glow = 160.dp.toPx()
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.5f to Ember.copy(alpha = 0.7f),
                    1f to Color.Transparent,
                    startY = edge - glow,
                    endY = edge + glow
                ),
                topLeft = Offset(0f, edge - glow),
                size = Size(size.width, glow * 2)
            )
            drawRect(Gold, topLeft = Offset(0f, edge), size = Size(size.width, 2.dp.toPx()))

            val random = Random(42)
            repeat(50) {
                val x = random.nextFloat() * size.width
                val rise = random.nextFloat() * size.height * 0.5f
                val radius = (1f + random.nextFloat() * 2f).dp.toPx()
                val life = (1f - rise / (size.height * 0.5f))
                drawCircle(Ember.copy(alpha = life * 0.9f), radius, Offset(x, edge - rise * progress))
            }
        }

        Column(
            modifier = Modifier.padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("BURN NOTICE", style = MaterialTheme.typography.headlineLarge, color = Gold)
            Text(message, style = MaterialTheme.typography.bodyLarge, color = Bone)
        }
    }
}
