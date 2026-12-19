package com.klaudjoshkurta.qlabs.feature.gadgets.ui

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.*
import com.klaudjoshkurta.qlabs.core.security.VigenereCipher
import kotlinx.coroutines.delay

@Composable
fun CipherScreen(onNavigateBack: () -> Unit) {
    var decoding by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }
    var key by rememberSaveable { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val hasKey = VigenereCipher.normalizeKey(key).isNotEmpty()
    val ready = hasKey && message.isNotBlank()
    val output = when {
        !ready -> ""
        decoding -> VigenereCipher.decode(message, key)
        else -> VigenereCipher.encode(message, key)
    }
    LaunchedEffect(output) { copied = false }
    LaunchedEffect(copied) {
        if (copied) {
            delay(2000)
            copied = false
        }
    }

    FieldScaffold(crumb = "Gadget Lab", title = "Cipher Machine", onBack = onNavigateBack) {
        FieldTabs(
            options = listOf(false to "Encode", true to "Decode"),
            selected = decoding,
            onSelect = { decoding = it }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = key,
                onValueChange = { key = it },
                label = { Text("Key") },
                supportingText = { Text("A word you both know. Only the letters A to Z count.") },
                isError = key.isNotEmpty() && !hasKey,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    autoCorrectEnabled = false
                ),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text(if (decoding) "Coded message" else "Message") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            FieldCard(Modifier.fillMaxWidth(), selected = ready) {
                DataStrip(left = if (decoding) "Plain text" else "Coded", right = if (ready) "Ready" else "Waiting")
                SelectionContainer {
                    Text(
                        text = output.ifEmpty { "Enter a key and a message." },
                        style = if (ready) {
                            MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.5.sp, lineHeight = 28.sp)
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        color = if (ready) Gold else Ash,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            Text(
                "A puzzle cipher, fun to share but easy to break. Keep real secrets in Briefings.",
                style = MaterialTheme.typography.bodySmall,
                color = Ash
            )
        }
        QLabsButton(
            onClick = {
                context.getSystemService(ClipboardManager::class.java)
                    ?.setPrimaryClip(ClipData.newPlainText("Message", output))
                copied = true
            },
            enabled = ready,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null)
            Text(if (copied) "Copied" else "Copy result")
        }
    }
}
