package com.klaudjoshkurta.qlabs.feature.martini.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.*
import com.klaudjoshkurta.qlabs.feature.martini.MartiniViewModel
import com.klaudjoshkurta.qlabs.feature.martini.model.Cocktail

@Composable
fun MartiniScreen(
    viewModel: MartiniViewModel,
    onNavigateBack: () -> Unit
) {
    val selectedCocktail by viewModel.selectedCocktail.collectAsStateWithLifecycle()
    val isShaking by viewModel.isShaking.collectAsStateWithLifecycle()

    FieldScaffold(crumb = "Universal Exports", title = "Martini", onBack = onNavigateBack) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Shaker(isShaking)
            Spacer(Modifier.height(20.dp))
            selectedCocktail?.let { cocktail ->
                CocktailCard(cocktail, Modifier.alpha(if (isShaking) 0.35f else 1f))
            }
        }
        QLabsButton(
            onClick = { viewModel.triggerShakeOrStir() },
            enabled = !isShaking,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(if (isShaking) "Shaking…" else "Shake another")
        }
    }
}

@Composable
private fun Shaker(isShaking: Boolean) {
    val fill by animateFloatAsState(
        targetValue = if (isShaking) 1f else 0f,
        animationSpec = tween(if (isShaking) 1500 else 300, easing = LinearEasing),
        label = "mix"
    )
    Box(Modifier.size(132.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawSegmentedArc(
                progress = fill,
                segments = 24,
                startAngle = -90f,
                sweepAngle = 360f,
                radius = size.minDimension / 2f - 4.dp.toPx(),
                strokeWidth = 5.dp.toPx(),
                color = Gold,
                trackColor = Hairline
            )
        }
        GadgetSlot(
            Icons.Rounded.LocalBar,
            selected = true,
            size = 100.dp,
            modifier = Modifier.rotate(if (isShaking) shakeAngle() else 0f)
        )
    }
}

@Composable
private fun shakeAngle(): Float {
    val transition = rememberInfiniteTransition(label = "shaker")
    val angle by transition.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(tween(100, easing = LinearEasing), RepeatMode.Reverse),
        label = "rotation"
    )
    return angle
}

@Composable
private fun CocktailCard(cocktail: Cocktail, modifier: Modifier = Modifier) {
    FieldCard(modifier.fillMaxWidth()) {
        DataStrip(left = "Tonight", right = "${cocktail.ingredients.size} ingredients")
        Column(Modifier.padding(16.dp)) {
            Text(cocktail.name, style = MaterialTheme.typography.headlineMedium, color = Gold)
            Spacer(Modifier.height(4.dp))
            Text(cocktail.description, style = MaterialTheme.typography.bodyMedium, color = Ash)
            Spacer(Modifier.height(18.dp))
            SectionLabel("Ingredients")
            cocktail.ingredients.forEach { ingredient ->
                Text(
                    ingredient,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                HorizontalDivider(color = Hairline)
            }
            Spacer(Modifier.height(18.dp))
            SectionLabel("Method")
            Text(
                cocktail.preparation,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
            Spacer(Modifier.height(18.dp))
            SectionLabel("Garnish")
            Text(
                cocktail.garnish,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}
