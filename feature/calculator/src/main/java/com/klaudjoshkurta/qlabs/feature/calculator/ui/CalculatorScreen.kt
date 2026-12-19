package com.klaudjoshkurta.qlabs.feature.calculator.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.qlabs.feature.calculator.CalculatorEvent
import com.klaudjoshkurta.qlabs.feature.calculator.CalculatorNavigation
import com.klaudjoshkurta.qlabs.feature.calculator.CalculatorViewModel

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onUnlockSuccess: () -> Unit,
    onTriggerBiometric: () -> Unit,
    onTriggerDuress: () -> Unit
) {
    val displayValue by viewModel.displayValue.collectAsState()
    val navigation by viewModel.navigation.collectAsState()

    LaunchedEffect(navigation) {
        when (navigation) {
            CalculatorNavigation.TriggerBiometric -> {
                onTriggerBiometric()
                viewModel.resetNavigation()
            }
            CalculatorNavigation.TriggerDuress -> {
                onTriggerDuress()
                viewModel.resetNavigation()
            }
            CalculatorNavigation.None -> {}
        }
    }

    PlainCalculatorTheme {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Text(
                    text = displayValue,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.End,
                    maxLines = 2
                )
            }

            val buttonModifier = Modifier
                .size(72.dp)
                .clip(CircleShape)

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CalcButton("C", buttonModifier.weight(1f), MaterialTheme.colorScheme.errorContainer) {
                        viewModel.onEvent(CalculatorEvent.OnClear)
                    }
                    CalcButton("⌫", buttonModifier.weight(1f), MaterialTheme.colorScheme.surfaceVariant) {
                        viewModel.onEvent(CalculatorEvent.OnDelete)
                    }
                    CalcButton("÷", buttonModifier.weight(1f), MaterialTheme.colorScheme.primaryContainer) {
                        viewModel.onEvent(CalculatorEvent.OnOperator("÷"))
                    }
                    CalcButton("×", buttonModifier.weight(1f), MaterialTheme.colorScheme.primaryContainer) {
                        viewModel.onEvent(CalculatorEvent.OnOperator("×"))
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CalcButton("7", buttonModifier.weight(1f)) { viewModel.onEvent(CalculatorEvent.OnNumber("7")) }
                    CalcButton("8", buttonModifier.weight(1f)) { viewModel.onEvent(CalculatorEvent.OnNumber("8")) }
                    CalcButton("9", buttonModifier.weight(1f)) { viewModel.onEvent(CalculatorEvent.OnNumber("9")) }
                    CalcButton("-", buttonModifier.weight(1f), MaterialTheme.colorScheme.primaryContainer) {
                        viewModel.onEvent(CalculatorEvent.OnOperator("-"))
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CalcButton("4", buttonModifier.weight(1f)) { viewModel.onEvent(CalculatorEvent.OnNumber("4")) }
                    CalcButton("5", buttonModifier.weight(1f)) { viewModel.onEvent(CalculatorEvent.OnNumber("5")) }
                    CalcButton("6", buttonModifier.weight(1f)) { viewModel.onEvent(CalculatorEvent.OnNumber("6")) }
                    CalcButton("+", buttonModifier.weight(1f), MaterialTheme.colorScheme.primaryContainer) {
                        viewModel.onEvent(CalculatorEvent.OnOperator("+"))
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CalcButton("1", buttonModifier.weight(1f)) { viewModel.onEvent(CalculatorEvent.OnNumber("1")) }
                    CalcButton("2", buttonModifier.weight(1f)) { viewModel.onEvent(CalculatorEvent.OnNumber("2")) }
                    CalcButton("3", buttonModifier.weight(1f)) { viewModel.onEvent(CalculatorEvent.OnNumber("3")) }
                    CalcButton(
                        text = "=",
                        modifier = buttonModifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.primary,
                        onLongClick = { viewModel.onEvent(CalculatorEvent.OnLongEquals) }
                    ) {
                        viewModel.onEvent(CalculatorEvent.OnEquals)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CalcButton("0", modifier = Modifier
                        .height(72.dp)
                        .weight(2f)
                        .clip(CircleShape)) {
                        viewModel.onEvent(CalculatorEvent.OnNumber("0"))
                    }
                    CalcButton(".", buttonModifier.weight(1f)) {
                        viewModel.onEvent(CalculatorEvent.OnDecimal)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
    }
}

/** Deliberately ordinary. The disguise fails if this looks like the rest of the app. */
@Composable
private fun PlainCalculatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF4A6FA5),
            primaryContainer = Color(0xFF3A3D42),
            background = Color(0xFF111111),
            onBackground = Color.White,
            surface = Color(0xFF232323),
            onSurface = Color.White,
            surfaceVariant = Color(0xFF2E2E2E),
            errorContainer = Color(0xFF2E2E2E)
        ),
        typography = Typography(),
        shapes = Shapes(),
        content = content
    )
}

@Composable
fun CalcButton(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
