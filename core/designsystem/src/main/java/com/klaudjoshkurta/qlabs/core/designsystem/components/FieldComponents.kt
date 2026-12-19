package com.klaudjoshkurta.qlabs.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Alarm
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ash
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Bone
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ember
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Gold
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Hairline
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ice
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ink
import com.klaudjoshkurta.qlabs.core.designsystem.theme.InkHigh
import com.klaudjoshkurta.qlabs.core.designsystem.theme.InkRaised
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Teal

/** Page background that also sets the default content colour. */
@Composable
fun FieldSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .fieldBackground(),
        color = Color.Transparent,
        contentColor = Bone,
        content = content
    )
}

/** Standard inner page: back, breadcrumb, title, then content. */
@Composable
fun FieldScaffold(
    crumb: String,
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    FieldSurface(modifier) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Ash)
                }
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 4.dp)
                ) {
                    Text(
                        text = "$crumb /".uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ash
                    )
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                }
                actions()
            }
            HorizontalDivider(color = Hairline)
            content()
        }
    }
}

/** Thin header bar found on top of every panel. Both labels should say something true. */
@Composable
fun DataStrip(left: String, modifier: Modifier = Modifier, right: String = "") {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(InkHigh),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(22.dp)
                .background(Ice)
        )
        Text(
            text = left.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = Ash,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp)
        )
        Text(
            text = right.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = Ash,
            maxLines = 1,
            modifier = Modifier.padding(end = 10.dp)
        )
    }
}

/** Square panel. Lights its lower edge when selected or pressed. */
@Composable
fun FieldCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val intensity by animateFloatAsState(if (selected || pressed) 1f else 0f, label = "card")
    Column(
        modifier = modifier
            .background(InkRaised.copy(alpha = 0.92f))
            .border(1.dp, Hairline)
            .litEdge(intensity)
            .then(
                if (onClick != null) {
                    Modifier.clickable(interaction, ripple(color = Gold), onClick = onClick)
                } else Modifier
            ),
        content = content
    )
}

enum class TagTone { Gold, Ice, Teal, Alarm, Dark }

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, tone: TagTone = TagTone.Dark) {
    val (container, label) = when (tone) {
        TagTone.Gold -> Gold to Ink
        TagTone.Ice -> Ice to Ink
        TagTone.Teal -> Teal to Ink
        TagTone.Alarm -> Alarm to Ink
        TagTone.Dark -> InkHigh to Bone
    }
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = label,
        modifier = modifier
            .background(container)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, color: Color = Ash) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
    )
}

/** Row of short bars, one per step, lit as steps are completed. */
@Composable
fun SegmentBar(done: Int, total: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.semantics { contentDescription = "$done of $total done" },
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(total) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .background(if (index < done) Gold else Hairline)
            )
        }
    }
}

/** Teal diamond used for objectives and places on the map. */
@Composable
fun ObjectiveMarker(modifier: Modifier = Modifier, color: Color = Teal, size: Dp = 18.dp) {
    Canvas(modifier.size(size)) {
        val side = this.size.minDimension * 0.66f
        rotate(45f) {
            drawRect(
                color = color.copy(alpha = 0.25f),
                topLeft = center - Offset(side / 2, side / 2),
                size = Size(side, side)
            )
            drawRect(
                color = color,
                topLeft = center - Offset(side / 2, side / 2),
                size = Size(side, side),
                style = Stroke(1.5.dp.toPx())
            )
        }
        drawCircle(color, radius = side * 0.2f)
    }
}

/** Round equipment slot with a gold ring when active. */
@Composable
fun GadgetSlot(
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    contentDescription: String? = null
) {
    val glow by animateFloatAsState(if (selected) 1f else 0f, label = "slot")
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Ink)
            .background(
                Brush.verticalGradient(
                    0.45f to Color.Transparent,
                    1f to Ember.copy(alpha = 0.45f * glow)
                )
            )
            .border(if (selected) 2.dp else 1.dp, if (selected) Gold else Hairline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) Gold else Ash,
            modifier = Modifier.size(size * 0.38f)
        )
    }
}

/** Underlined tab row for picking one of a few options. */
@Composable
fun <T> FieldTabs(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .selectableGroup()
        ) {
            options.forEach { (value, label) ->
                val active = value == selected
                val intensity by animateFloatAsState(if (active) 1f else 0f, label = "tab")
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .litEdge(intensity)
                        .selectable(active, role = Role.RadioButton) { onSelect(value) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Gold else Ash
                    )
                }
            }
        }
        HorizontalDivider(color = Hairline)
    }
}

/** Label on the left, value on the right, rule underneath. */
@Composable
fun ReadoutRow(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Bone) {
    Column(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Ash)
            Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor)
        }
        HorizontalDivider(color = Hairline)
    }
}
