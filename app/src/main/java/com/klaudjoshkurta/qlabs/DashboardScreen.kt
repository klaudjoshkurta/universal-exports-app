package com.klaudjoshkurta.qlabs

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.qlabs.core.designsystem.components.DataStrip
import com.klaudjoshkurta.qlabs.core.designsystem.components.FieldCard
import com.klaudjoshkurta.qlabs.core.designsystem.components.FieldSurface
import com.klaudjoshkurta.qlabs.core.designsystem.components.SegmentBar
import com.klaudjoshkurta.qlabs.core.designsystem.components.drawSegmentedArc
import com.klaudjoshkurta.qlabs.core.designsystem.components.drawTicks
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ash
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Bone
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ember
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Gold
import com.klaudjoshkurta.qlabs.core.designsystem.theme.GoldDeep
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Hairline
import com.klaudjoshkurta.qlabs.core.designsystem.theme.NavyDial
import com.klaudjoshkurta.qlabs.feature.briefings.ActiveMission

private class MenuEntry(val title: String, val detail: String, val onOpen: () -> Unit)

@Composable
fun DashboardScreen(
    activeMission: ActiveMission?,
    onOpenMission: (String) -> Unit,
    onNavigateBriefings: () -> Unit,
    onNavigateDeadDrops: () -> Unit,
    onNavigateGadgets: () -> Unit,
    onNavigateMartini: () -> Unit
) {
    val entries = listOf(
        MenuEntry("Briefings", "Missions / Private messages", onNavigateBriefings),
        MenuEntry("Dead Drops", "Notes locked to a place", onNavigateDeadDrops),
        MenuEntry("Gadget Lab", "Five tools from Q Branch", onNavigateGadgets),
        MenuEntry("Martini", "Shaken, not stirred", onNavigateMartini)
    )
    // The flare rests on the last place visited, like a menu cursor.
    var cursor by rememberSaveable { mutableIntStateOf(0) }

    FieldSurface {
        Box(Modifier.fillMaxSize()) {
            BackdropDial(Modifier.fillMaxSize())
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(Modifier.padding(start = 32.dp, end = 24.dp, top = 40.dp)) {
                    Text(
                        text = "UNIVERSAL\nEXPORTS",
                        style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 7.sp),
                        color = Bone,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "Welcome back, agent.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Ash,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                if (activeMission != null) {
                    ActiveMissionCard(
                        mission = activeMission,
                        onOpen = { onOpenMission(activeMission.id) },
                        modifier = Modifier.padding(start = 32.dp, end = 32.dp, top = 32.dp, bottom = 24.dp)
                    )
                } else {
                    Spacer(Modifier.padding(top = 72.dp))
                }
                entries.forEachIndexed { index, entry ->
                    MenuRow(
                        entry = entry,
                        lit = index == cursor,
                        onPress = { cursor = index }
                    )
                }
                Spacer(Modifier.padding(top = 40.dp))
            }
        }
    }
}

@Composable
private fun ActiveMissionCard(mission: ActiveMission, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    FieldCard(modifier.fillMaxWidth(), selected = true, onClick = onOpen) {
        DataStrip(left = "Active mission", right = "${mission.done} of ${mission.total} done")
        Column(Modifier.padding(16.dp)) {
            Text(mission.title, style = MaterialTheme.typography.titleLarge, color = Gold)
            Text(
                "Next: ${mission.nextObjective}",
                style = MaterialTheme.typography.bodyMedium,
                color = Ash
            )
            SegmentBar(
                done = mission.done,
                total = mission.total,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun MenuRow(entry: MenuEntry, lit: Boolean, onPress: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    LaunchedEffect(pressed) { if (pressed) onPress() }
    val flare by animateFloatAsState(if (lit) 1f else 0f, label = "flare")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .drawBehind {
                if (flare > 0f) {
                    val source = Offset(0f, size.height / 2f)
                    val reach = 130.dp.toPx()
                    scale(scaleX = 1f, scaleY = 0.13f, pivot = source) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                0f to Gold.copy(alpha = flare),
                                0.12f to Ember.copy(alpha = 0.85f * flare),
                                1f to Color.Transparent,
                                center = source,
                                radius = reach
                            ),
                            radius = reach,
                            center = source
                        )
                    }
                    val mark = 6.dp.toPx()
                    drawRect(
                        color = Gold.copy(alpha = flare),
                        topLeft = Offset(16.dp.toPx(), (size.height - mark) / 2f),
                        size = Size(mark, mark)
                    )
                }
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = {
                    onPress()
                    entry.onOpen()
                }
            )
            .padding(start = 32.dp, end = 24.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = entry.title.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = if (lit) Gold else Bone.copy(alpha = 0.72f)
            )
            Text(
                text = entry.detail,
                style = MaterialTheme.typography.bodySmall,
                color = Ash
            )
        }
    }
}

/** Oversized watch dial, cropped by the right edge of the screen. */
@Composable
private fun BackdropDial(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val radius = size.minDimension * 0.72f
        translate(left = size.width * 0.88f, top = size.height * 0.1f) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(NavyDial.copy(alpha = 0.15f), NavyDial.copy(alpha = 0.75f)),
                    center = center,
                    radius = radius
                ),
                radius = radius
            )
            drawCircle(Hairline, radius, style = Stroke(1.dp.toPx()))
            drawTicks(120, 10, radius - 10.dp.toPx(), Hairline, Ash.copy(alpha = 0.5f))
            drawSegmentedArc(
                progress = 1f,
                segments = 9,
                startAngle = 196f,
                sweepAngle = 44f,
                radius = radius + 12.dp.toPx(),
                strokeWidth = 2.dp.toPx(),
                color = GoldDeep.copy(alpha = 0.6f),
                trackColor = Hairline
            )
        }
    }
}
