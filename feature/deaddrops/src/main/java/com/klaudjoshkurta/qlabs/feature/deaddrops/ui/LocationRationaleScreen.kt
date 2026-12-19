package com.klaudjoshkurta.qlabs.feature.deaddrops.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Ash

@Composable
fun LocationRationaleScreen(
    onRequestPermission: () -> Unit,
    onAbort: () -> Unit,
    modifier: Modifier = Modifier
) {
    FieldScaffold(crumb = "Universal Exports", title = "Dead Drops", onBack = onAbort, modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(28.dp),
            verticalArrangement = Arrangement.Center
        ) {
            GadgetSlot(Icons.Rounded.GpsFixed, selected = true, size = 88.dp)
            Spacer(Modifier.height(24.dp))
            Text("WE NEED YOUR LOCATION", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(10.dp))
            Text(
                "A dead drop is a note locked to a place. It opens only when you're within 50 metres, so the app needs your precise location.",
                style = MaterialTheme.typography.bodyLarge,
                color = Ash
            )
        }
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QLabsButton(onClick = onRequestPermission, modifier = Modifier.fillMaxWidth()) {
                Text("Allow location")
            }
            QLabsButton(onClick = onAbort, tone = ButtonTone.Quiet, modifier = Modifier.fillMaxWidth()) {
                Text("Not now")
            }
        }
    }
}
