package com.klaudjoshkurta.qlabs.core.security.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.components.FieldSurface
import com.klaudjoshkurta.qlabs.core.designsystem.components.QLabsButton
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ash
import com.klaudjoshkurta.qlabs.core.security.AgentSetupViewModel

@Composable
fun AgentSetupScreen(
    viewModel: AgentSetupViewModel,
    onSetupComplete: () -> Unit
) {
    var agentPin by remember { mutableStateOf("007") }
    var duressPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    FieldSurface {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 48.dp)
        ) {
            Text("SET YOUR PINS", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                "From now on this app opens as a calculator. Type your PIN there, then press and hold = to get in.",
                style = MaterialTheme.typography.bodyLarge,
                color = Ash
            )
            Spacer(Modifier.height(36.dp))

            OutlinedTextField(
                value = agentPin,
                onValueChange = {
                    agentPin = it
                    errorMessage = null
                },
                label = { Text("Agent PIN") },
                supportingText = {
                    Text(errorMessage ?: "Opens the app. It starts as 007, so change it.")
                },
                isError = errorMessage != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = duressPin,
                onValueChange = { duressPin = it },
                label = { Text("Duress PIN (optional)") },
                supportingText = { Text("Use it instead to erase everything in the app.") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(36.dp))

            QLabsButton(
                onClick = {
                    if (agentPin.isBlank()) {
                        errorMessage = "Enter a PIN."
                    } else {
                        viewModel.saveSetup(agentPin, duressPin)
                        onSetupComplete()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save and continue")
            }
        }
    }
}
