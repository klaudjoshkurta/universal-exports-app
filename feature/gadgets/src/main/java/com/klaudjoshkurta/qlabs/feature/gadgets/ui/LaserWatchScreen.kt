package com.klaudjoshkurta.qlabs.feature.gadgets.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.*
import com.klaudjoshkurta.qlabs.core.security.hardware.FlashlightMode
import kotlin.math.roundToInt

private class Beam(val mode: FlashlightMode, val label: String, val detail: String, val icon: ImageVector)

private val beams = listOf(
    Beam(FlashlightMode.OFF, "Off", "The light is off.", Icons.Rounded.PowerSettingsNew),
    Beam(FlashlightMode.STEADY, "Steady", "A continuous beam.", Icons.Rounded.Highlight),
    Beam(FlashlightMode.STROBE, "Strobe", "Rapid pulses. Set the rate below.", Icons.Rounded.FlashOn),
    Beam(FlashlightMode.SOS, "SOS", "Repeats the distress signal: three short, three long, three short.", Icons.Rounded.Sos)
)

@Composable
fun LaserWatchScreen(
    isSupported: Boolean,
    currentMode: FlashlightMode,
    strobeFrequency: Float,
    onModeSelected: (FlashlightMode) -> Unit,
    onFrequencyChanged: (Float) -> Unit,
    onNavigateBack: () -> Unit
) {
    val beam = beams.first { it.mode == currentMode }
    val isOn = currentMode != FlashlightMode.OFF
    val charge = when (currentMode) {
        FlashlightMode.OFF -> 0f
        FlashlightMode.STROBE -> strobeFrequency / 30f
        else -> 1f
    }

    FieldScaffold(crumb = "Gadget Lab", title = "Laser Watch", onBack = onNavigateBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(260.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val outer = size.minDimension / 2f - 8.dp.toPx()
                    drawCircle(
                        Brush.radialGradient(
                            0f to if (isOn) Ember.copy(alpha = 0.35f) else Ink,
                            0.7f to Ink,
                            1f to NavyDial,
                            center = center,
                            radius = outer
                        ),
                        outer
                    )
                    drawCircle(Hairline, outer - 16.dp.toPx(), style = Stroke(1.dp.toPx()))
                    drawTicks(60, 5, outer - 22.dp.toPx(), Hairline, Ash)
                    drawSegmentedArc(
                        progress = charge,
                        segments = 30,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        radius = outer - 4.dp.toPx(),
                        strokeWidth = 6.dp.toPx(),
                        color = Gold,
                        trackColor = Hairline
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (currentMode == FlashlightMode.STROBE) {
                        Text("${strobeFrequency.roundToInt()}", style = MaterialTheme.typography.displayLarge)
                        SectionLabel("Flashes / sec", color = Gold)
                    } else {
                        Text(
                            beam.label.uppercase(),
                            style = MaterialTheme.typography.headlineLarge,
                            color = if (isOn) Gold else Ash
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                beams.forEach { option ->
                    val selected = option.mode == currentMode
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.selectable(
                            selected = selected,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.RadioButton
                        ) { onModeSelected(option.mode) }
                    ) {
                        GadgetSlot(option.icon, selected, size = 68.dp)
                        SectionLabel(option.label, color = if (selected) Gold else Ash)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            DataStrip(left = "Beam", right = beam.label)
            Text(
                beam.detail,
                style = MaterialTheme.typography.bodyMedium,
                color = Ash,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )

            if (currentMode == FlashlightMode.STROBE) {
                Slider(
                    value = strobeFrequency,
                    onValueChange = onFrequencyChanged,
                    valueRange = 1f..30f,
                    steps = 28,
                    colors = SliderDefaults.colors(
                        thumbColor = Gold,
                        activeTrackColor = GoldDeep,
                        inactiveTrackColor = InkHigh,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    )
                )
            }

            if (!isSupported) {
                Text(
                    "This device has no flashlight, so the beam won't light.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Alarm,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
