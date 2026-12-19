package com.klaudjoshkurta.qlabs.feature.gadgets.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.*
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private class Gadget(
    val name: String,
    val summary: String,
    val uses: List<String>,
    val icon: ImageVector,
    val onOpen: () -> Unit
)

@Composable
fun GadgetsHubScreen(
    onNavigateCompass: () -> Unit,
    onNavigateSpiritLevel: () -> Unit,
    onNavigateLaserWatch: () -> Unit,
    onNavigateMorse: () -> Unit,
    onNavigateCipher: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val gadgets = listOf(
        Gadget(
            "Field Compass", "Shows your heading on a watch bezel. Hold the phone flat.",
            listOf("Magnetometer"), Icons.Rounded.Explore, onNavigateCompass
        ),
        Gadget(
            "Spirit Level", "Checks whether a surface is level, to within two degrees.",
            listOf("Motion sensor"), Icons.Rounded.Architecture, onNavigateSpiritLevel
        ),
        Gadget(
            "Laser Watch", "Steady beam, adjustable strobe or automatic SOS.",
            listOf("Flashlight"), Icons.Rounded.FlashlightOn, onNavigateLaserWatch
        ),
        Gadget(
            "Morse Sender", "Turns a message into flashes and vibration.",
            listOf("Flashlight", "Vibration"), Icons.Rounded.GraphicEq, onNavigateMorse
        ),
        Gadget(
            "Cipher Machine", "Scrambles a message with a keyword, and unscrambles it again.",
            listOf("A shared word"), Icons.Rounded.VpnKey, onNavigateCipher
        )
    )
    var selected by rememberSaveable { mutableIntStateOf(0) }

    FieldScaffold(crumb = "Q-Branch", title = "Gadget Lab", onBack = onNavigateBack) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (maxWidth > maxHeight) {
                Row(Modifier.fillMaxSize()) {
                    GadgetDial(gadgets, selected, { selected = it }, Modifier.weight(1f).fillMaxHeight())
                    GadgetDetail(
                        gadgets[selected],
                        Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)
                    )
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    GadgetDial(gadgets, selected, { selected = it }, Modifier.weight(1f).fillMaxWidth())
                    GadgetDetail(gadgets[selected], Modifier.padding(20.dp))
                }
            }
        }
    }
}

/** Slots ride the rim of a dial that sits mostly off the left edge. Tap or drag to turn it. */
@Composable
private fun GadgetDial(
    gadgets: List<Gadget>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val position = remember { Animatable(selected.toFloat()) }
    LaunchedEffect(selected) { position.animateTo(selected.toFloat(), spring(stiffness = 300f)) }

    val density = LocalDensity.current
    val radius = with(density) { 290.dp.toPx() }
    val hub = with(density) { (-170).dp.toPx() }
    val slot = with(density) { 76.dp.toPx() }
    val stepDegrees = 19f
    val dragPerStep = with(density) { 92.dp.toPx() }

    BoxWithConstraints(
        modifier
            .clipToBounds()
            .draggable(
                state = rememberDraggableState { delta ->
                    scope.launch {
                        position.snapTo((position.value - delta / dragPerStep).coerceIn(-0.4f, gadgets.lastIndex + 0.4f))
                    }
                },
                orientation = Orientation.Vertical,
                onDragStopped = {
                    val target = position.value.roundToInt().coerceIn(gadgets.indices)
                    onSelect(target)
                    position.animateTo(target.toFloat(), spring(stiffness = 300f))
                }
            )
    ) {
        val middle = constraints.maxHeight / 2f

        Canvas(Modifier.fillMaxSize()) {
            val centre = Offset(hub, middle)
            val rim = radius - 62.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    0.55f to Ink, 1f to NavyDial,
                    center = centre, radius = rim
                ),
                radius = rim,
                center = centre
            )
            drawCircle(GoldDeep.copy(alpha = 0.5f), rim, centre, style = Stroke(1.dp.toPx()))
            for (i in -24..24) {
                val angle = Math.toRadians(i * 4.75 - (position.value * stepDegrees) % 4.75)
                val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                drawLine(
                    Hairline,
                    centre + direction * (rim - 10.dp.toPx()),
                    centre + direction * (rim - 4.dp.toPx()),
                    1.dp.toPx()
                )
            }
            val mark = 6.dp.toPx()
            drawRect(
                Gold,
                Offset(hub + rim - mark / 2, middle - mark / 2),
                Size(mark, mark)
            )
        }

        Text(
            text = "%02d / %02d".format(selected + 1, gadgets.size),
            style = MaterialTheme.typography.labelSmall,
            color = GoldDeep,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 6.dp)
        )

        gadgets.forEachIndexed { index, gadget ->
            val isSelected = index == selected
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .offset {
                        val angle = Math.toRadians(((index - position.value) * stepDegrees).toDouble())
                        IntOffset(
                            (hub + radius * cos(angle) - slot / 2f).roundToInt(),
                            (middle + radius * sin(angle) - slot / 2f).roundToInt()
                        )
                    }
                    .alpha((1.15f - abs(index - position.value) * 0.25f).coerceIn(0.55f, 1f))
                    .semantics { this.selected = isSelected }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button
                    ) { if (isSelected) gadget.onOpen() else onSelect(index) }
            ) {
                GadgetSlot(gadget.icon, isSelected, size = 76.dp)
                Text(
                    text = gadget.name.uppercase(),
                    style = if (isSelected) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
                    color = if (isSelected) Gold else Ash,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun GadgetDetail(gadget: Gadget, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        DataStrip(left = "Uses", right = gadget.uses.joinToString(" + "))
        Spacer(Modifier.height(14.dp))
        Text(
            gadget.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = Ash,
            minLines = 2
        )
        Spacer(Modifier.height(18.dp))
        QLabsButton(onClick = gadget.onOpen, modifier = Modifier.fillMaxWidth()) {
            Text("Open ${gadget.name}")
        }
    }
}
