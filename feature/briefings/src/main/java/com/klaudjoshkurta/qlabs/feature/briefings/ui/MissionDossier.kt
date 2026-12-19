package com.klaudjoshkurta.qlabs.feature.briefings.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.qlabs.core.data.model.MissionProgressEntity
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.*
import com.klaudjoshkurta.qlabs.core.security.VigenereCipher
import com.klaudjoshkurta.qlabs.feature.briefings.missions.*
import java.util.Locale
import kotlin.math.abs

private enum class DossierPage(val label: String) {
    Orders("Orders"), People("People"), Route("Route"), Signal("Signal")
}

@Composable
internal fun MissionDossier(
    mission: Mission,
    progress: MissionProgressEntity?,
    onBack: () -> Unit,
    onAccept: () -> Unit,
    onToggleObjective: (Int) -> Unit,
    onSignalDecoded: () -> Unit,
    onReset: () -> Unit
) {
    var page by rememberSaveable { mutableStateOf(DossierPage.Orders) }

    FieldScaffold(crumb = "Briefings", title = mission.title, onBack = onBack) {
        DataStrip(left = mission.threat, right = "${mission.medium.label}, ${mission.year}")
        FieldTabs(
            options = DossierPage.entries.map { it to it.label },
            selected = page,
            onSelect = { page = it }
        )
        key(page) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                when (page) {
                    DossierPage.Orders -> OrdersPage(mission, progress, onToggleObjective, onReset)
                    DossierPage.People -> PeoplePage(mission.people)
                    DossierPage.Route -> RoutePage(mission.route)
                    DossierPage.Signal -> SignalPage(mission.signal, progress?.signalDecoded == true, onSignalDecoded)
                }
            }
        }
        if (progress == null) {
            QLabsButton(
                onClick = onAccept,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text("Accept mission")
            }
        }
    }
}

@Composable
private fun OrdersPage(
    mission: Mission,
    progress: MissionProgressEntity?,
    onToggleObjective: (Int) -> Unit,
    onReset: () -> Unit
) {
    val status = mission.status(progress)

    SectionLabel("From M")
    Spacer(Modifier.height(10.dp))
    OrdersText(mission.orders, reveal = progress == null)

    Spacer(Modifier.height(28.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        SectionLabel("Objectives", Modifier.weight(1f))
        SegmentBar(
            done = mission.objectivesDone(progress),
            total = mission.objectives.size,
            modifier = Modifier.width(96.dp)
        )
    }
    if (progress == null) {
        Text(
            "Accept the mission to tick these off.",
            style = MaterialTheme.typography.bodySmall,
            color = Ash,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
    Spacer(Modifier.height(6.dp))
    mission.objectives.forEachIndexed { index, objective ->
        ObjectiveRow(
            text = objective,
            done = isDone(index, progress),
            enabled = progress != null,
            onToggle = { onToggleObjective(index) }
        )
    }

    Spacer(Modifier.height(28.dp))
    SectionLabel("Equipment")
    mission.kit.forEach { item ->
        Column(Modifier.padding(vertical = 12.dp)) {
            Text(item.name, style = MaterialTheme.typography.titleSmall)
            Text(item.use, style = MaterialTheme.typography.bodyMedium, color = Ash)
        }
        HorizontalDivider(color = Hairline)
    }

    Spacer(Modifier.height(28.dp))
    Debrief(mission.debrief, unsealed = status == MissionStatus.Closed)

    Text(
        text = if (mission.medium == Medium.Film) {
            "Retold from the ${mission.year} film."
        } else {
            "Retold from Ian Fleming's novel, ${mission.year}."
        },
        style = MaterialTheme.typography.bodySmall,
        color = Ash,
        modifier = Modifier.padding(top = 16.dp)
    )
    if (progress != null) {
        QLabsButton(
            onClick = onReset,
            tone = ButtonTone.Quiet,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
        ) {
            Text("Clear my progress")
        }
    }
}

/** Types the orders out the first time. Tap to skip; the full text is always there for screen readers. */
@Composable
private fun OrdersText(paragraphs: List<String>, reveal: Boolean) {
    val total = paragraphs.sumOf { it.length }
    var shown by rememberSaveable { mutableIntStateOf(if (reveal) 0 else total) }
    var skipped by remember { mutableStateOf(false) }
    LaunchedEffect(skipped) {
        if (skipped) {
            shown = total
        } else if (shown < total) {
            animate(
                initialValue = shown.toFloat(),
                targetValue = total.toFloat(),
                animationSpec = tween((total - shown) * 11, easing = LinearEasing)
            ) { value, _ -> shown = value.toInt() }
            shown = total
        }
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = if (shown < total) {
            Modifier.clickable(remember { MutableInteractionSource() }, indication = null) { skipped = true }
        } else Modifier
    ) {
        var start = 0
        paragraphs.forEach { paragraph ->
            val visible = (shown - start).coerceIn(0, paragraph.length)
            start += paragraph.length
            Text(
                text = buildAnnotatedString {
                    append(paragraph.take(visible))
                    withStyle(SpanStyle(color = Color.Transparent)) { append(paragraph.drop(visible)) }
                },
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun ObjectiveRow(text: String, done: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(done, enabled = enabled, role = Role.Checkbox) { onToggle() }
                .heightIn(min = 54.dp)
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                if (done) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Gold)
                } else {
                    ObjectiveMarker(color = if (enabled) Teal else Ash)
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (done) Ash else Bone,
                textDecoration = if (done) TextDecoration.LineThrough else null,
                modifier = Modifier.padding(start = 14.dp)
            )
        }
        HorizontalDivider(color = Hairline)
    }
}

@Composable
private fun Debrief(text: String, unsealed: Boolean) {
    var openedEarly by rememberSaveable { mutableStateOf(false) }
    val open = unsealed || openedEarly
    FieldCard(Modifier.fillMaxWidth(), selected = unsealed) {
        DataStrip(left = "Debrief", right = if (open) "Open" else "Sealed")
        if (open) {
            Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
        } else {
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = Ash)
                Text(
                    "Opens when every objective is done. It gives away the ending.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ash,
                    modifier = Modifier.padding(start = 14.dp)
                )
            }
            QLabsButton(
                onClick = { openedEarly = true },
                tone = ButtonTone.Quiet,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Read it now")
            }
        }
    }
}

@Composable
private fun PeoplePage(people: List<Person>) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        people.forEach { person ->
            FieldCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            person.name,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        )
                        Tag(
                            text = person.allegiance.label,
                            tone = when (person.allegiance) {
                                Allegiance.Ally -> TagTone.Teal
                                Allegiance.Unknown -> TagTone.Ice
                                Allegiance.Hostile -> TagTone.Alarm
                            }
                        )
                    }
                    Text(person.role, style = MaterialTheme.typography.titleSmall, color = GoldDeep)
                    Text(
                        person.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Ash,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutePage(route: List<Stop>) {
    route.forEachIndexed { index, stop ->
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(24.dp)
                    .fillMaxHeight(),
                contentAlignment = Alignment.TopCenter
            ) {
                if (index < route.lastIndex) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawLine(
                            Hairline,
                            Offset(size.width / 2, 26.dp.toPx()),
                            Offset(size.width / 2, size.height),
                            1.5.dp.toPx()
                        )
                    }
                }
                ObjectiveMarker(Modifier.padding(top = 4.dp))
            }
            Column(Modifier.padding(start = 16.dp, bottom = 28.dp)) {
                Text(stop.place, style = MaterialTheme.typography.titleMedium)
                Text(stop.task, style = MaterialTheme.typography.bodyMedium, color = Ash)
                Text(
                    text = coordinates(stop) ?: "No position on file",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (stop.latitude != null) Teal else Ash,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

private fun coordinates(stop: Stop): String? {
    val latitude = stop.latitude ?: return null
    val longitude = stop.longitude ?: return null
    return "%.4f %s  %.4f %s".format(
        Locale.ROOT,
        abs(latitude), if (latitude >= 0) "N" else "S",
        abs(longitude), if (longitude >= 0) "E" else "W"
    )
}

@Composable
private fun SignalPage(signal: Signal, alreadyDecoded: Boolean, onDecoded: () -> Unit) {
    var guess by rememberSaveable { mutableStateOf("") }
    val decoded = alreadyDecoded || signal.opensWith(guess)
    LaunchedEffect(decoded) { if (decoded && !alreadyDecoded) onDecoded() }
    val mono = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.sp, lineHeight = 30.sp)

    FieldCard(Modifier.fillMaxWidth()) {
        DataStrip(left = "Intercepted", right = "Keyword cipher")
        Text(signal.coded, style = mono, color = Ash, modifier = Modifier.padding(16.dp))
    }
    Spacer(Modifier.height(16.dp))
    FieldCard(Modifier.fillMaxWidth(), selected = decoded) {
        DataStrip(left = "Plain text", right = if (decoded) "Decoded" else "Waiting for key")
        Text(
            text = when {
                decoded -> signal.message
                VigenereCipher.normalizeKey(guess).isEmpty() -> "Enter the key to read this message."
                else -> VigenereCipher.decode(signal.coded, guess)
            },
            style = if (decoded) MaterialTheme.typography.bodyLarge else mono,
            color = if (decoded) Gold else Ash,
            modifier = Modifier
                .padding(16.dp)
                .semantics { if (decoded) liveRegion = LiveRegionMode.Polite }
        )
    }
    Spacer(Modifier.height(24.dp))
    if (decoded) {
        ReadoutRow("Key", signal.key)
    } else {
        SectionLabel("Clue")
        Text(
            "${signal.clue} The word is somewhere in this file.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
        )
        OutlinedTextField(
            value = guess,
            onValueChange = { guess = it },
            label = { Text("Key") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                autoCorrectEnabled = false
            ),
            modifier = Modifier.fillMaxWidth()
        )
        QLabsButton(
            onClick = { guess = signal.key },
            tone = ButtonTone.Quiet,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Text("Use the key for me")
        }
    }
}
