package com.klaudjoshkurta.qlabs.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Alarm
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ash
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ember
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Gold
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Hairline
import com.klaudjoshkurta.qlabs.core.designsystem.theme.InkHigh

enum class ButtonTone { Primary, Quiet, Danger }

/** Action with a glowing lower edge. Quiet actions get a plain rule instead. */
@Composable
fun QLabsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tone: ButtonTone = ButtonTone.Primary,
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val rest = if (tone == ButtonTone.Quiet) 0f else 0.75f
    val intensity by animateFloatAsState(
        targetValue = if (!enabled) 0f else if (pressed) 1f else rest,
        label = "edge"
    )
    val accent = if (tone == ButtonTone.Danger) Alarm else Gold
    val contentColor = when {
        !enabled -> Ash
        tone == ButtonTone.Quiet -> MaterialTheme.colorScheme.onSurface
        else -> accent
    }

    Row(
        modifier = modifier
            .heightIn(min = 54.dp)
            .background(InkHigh.copy(alpha = if (tone == ButtonTone.Quiet) 0f else 0.8f))
            .litEdge(1f, line = Hairline, glow = Hairline.copy(alpha = 0f))
            .litEdge(intensity, line = accent, glow = if (tone == ButtonTone.Danger) Alarm else Ember)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = accent),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) { content() }
        }
    }
}
