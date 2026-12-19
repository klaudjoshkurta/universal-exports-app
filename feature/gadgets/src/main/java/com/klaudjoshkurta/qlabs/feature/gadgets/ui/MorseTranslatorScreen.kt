package com.klaudjoshkurta.qlabs.feature.gadgets.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.*

private val morseMap = mapOf(
    'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".", 'F' to "..-.",
    'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---", 'K' to "-.-", 'L' to ".-..",
    'M' to "--", 'N' to "-.", 'O' to "---", 'P' to ".--.", 'Q' to "--.-", 'R' to ".-.",
    'S' to "...", 'T' to "-", 'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-",
    'Y' to "-.--", 'Z' to "--..", '1' to ".----", '2' to "..---", '3' to "...--",
    '4' to "....-", '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..",
    '9' to "----.", '0' to "-----"
)

@Composable
fun MorseTranslatorScreen(
    input: String,
    isTranslating: Boolean,
    onInputChange: (String) -> Unit,
    onTransmitClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val canSend = input.uppercase().any { it in morseMap }

    FieldScaffold(crumb = "Gadget Lab", title = "Morse Sender", onBack = onNavigateBack) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                label = { Text("Message") },
                supportingText = { Text("Letters and numbers only. Anything else is skipped.") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4,
                enabled = !isTranslating
            )

            FieldCard(Modifier.fillMaxWidth(), selected = isTranslating) {
                DataStrip(left = "Signal", right = if (isTranslating) "Sending" else "Ready")
                MorseSignal(
                    input,
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                        .padding(16.dp)
                )
            }
        }
        QLabsButton(
            onClick = onTransmitClick,
            enabled = isTranslating || canSend,
            tone = if (isTranslating) ButtonTone.Danger else ButtonTone.Primary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Icon(if (isTranslating) Icons.Rounded.Stop else Icons.Rounded.Bolt, contentDescription = null)
            Text(if (isTranslating) "Stop sending" else "Send by flash and vibration")
        }
    }
}

/** Each letter above its pulses: short bars for dots, long bars for dashes. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MorseSignal(input: String, modifier: Modifier = Modifier) {
    if (input.isBlank()) {
        Text(
            "Type a message to see its signal.",
            style = MaterialTheme.typography.bodyMedium,
            color = Ash,
            modifier = modifier
        )
        return
    }
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        input.uppercase().forEach { char ->
            val code = morseMap[char]
            if (code == null) {
                if (char.isWhitespace()) Spacer(Modifier.width(14.dp))
                return@forEach
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.clearAndSetSemantics { contentDescription = "$char $code" }
            ) {
                Text(char.toString(), style = MaterialTheme.typography.labelMedium, color = Ash)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    code.forEach { symbol ->
                        Box(
                            Modifier
                                .size(width = if (symbol == '.') 6.dp else 20.dp, height = 6.dp)
                                .background(Teal)
                        )
                    }
                }
            }
        }
    }
}
