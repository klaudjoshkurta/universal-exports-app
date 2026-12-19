package com.klaudjoshkurta.qlabs.feature.briefings.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.qlabs.core.data.model.MissionBriefing
import com.klaudjoshkurta.qlabs.core.data.model.MissionProgressEntity
import com.klaudjoshkurta.qlabs.core.designsystem.components.*
import com.klaudjoshkurta.qlabs.core.designsystem.theme.*
import com.klaudjoshkurta.qlabs.feature.briefings.BriefingsViewModel
import com.klaudjoshkurta.qlabs.feature.briefings.missions.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface BriefingsDestination {
    object List : BriefingsDestination
    object Create : BriefingsDestination
    data class Detail(val briefingId: Long) : BriefingsDestination
    data class Dossier(val missionId: String) : BriefingsDestination
}

private enum class BriefingsTab(val label: String) { Films("Films"), Novels("Novels"), Messages("Messages") }

@Composable
fun BriefingsScreen(
    viewModel: BriefingsViewModel,
    onNavigateBack: () -> Unit,
    openMissionId: String? = null
) {
    var currentDestination by remember {
        mutableStateOf(openMissionId?.let(BriefingsDestination::Dossier) ?: BriefingsDestination.List)
    }
    val briefings by viewModel.briefings.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(BriefingsTab.Films) }
    val listStates = BriefingsTab.entries.associateWith { rememberLazyListState() }

    // A mission opened from the dashboard goes back there, not to a list that was never seen.
    val goBack: () -> Unit = {
        val here = currentDestination
        if (here is BriefingsDestination.Dossier && here.missionId == openMissionId) {
            onNavigateBack()
        } else {
            currentDestination = BriefingsDestination.List
        }
    }
    BackHandler(enabled = currentDestination != BriefingsDestination.List, onBack = goBack)

    // A keyed list holds its place when a row is added above it, which would hide a new message.
    val newestId = briefings.maxOfOrNull { it.id }
    var newestSeenId by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(newestId) {
        val newest = newestId ?: return@LaunchedEffect
        val seen = newestSeenId
        if (seen == null || newest > seen) {
            if (seen != null) listStates.getValue(BriefingsTab.Messages).requestScrollToItem(0)
            newestSeenId = newest
        }
    }

    when (val dest = currentDestination) {
        is BriefingsDestination.List -> {
            BriefingsListContent(
                tab = tab,
                onTabChange = { tab = it },
                listState = listStates.getValue(tab),
                progress = progress,
                onMissionClick = { id -> currentDestination = BriefingsDestination.Dossier(id) },
                onAddExamples = { viewModel.addExampleMessages() },
                briefings = briefings,
                onBackClick = onNavigateBack,
                onCreateClick = { currentDestination = BriefingsDestination.Create },
                onBriefingClick = { id -> currentDestination = BriefingsDestination.Detail(id) },
                onDeleteClick = { id -> viewModel.deleteBriefing(id) }
            )
        }
        is BriefingsDestination.Create -> {
            CreateBriefingContent(
                onBackClick = { currentDestination = BriefingsDestination.List },
                onSave = { title, body, timerSeconds ->
                    viewModel.createBriefing(title, body, timerSeconds) {
                        currentDestination = BriefingsDestination.List
                    }
                }
            )
        }
        is BriefingsDestination.Detail -> {
            BriefingDetailContent(
                briefingId = dest.briefingId,
                viewModel = viewModel,
                onBackClick = { currentDestination = BriefingsDestination.List }
            )
        }
        is BriefingsDestination.Dossier -> {
            val mission = MissionArchive.find(dest.missionId)
            val loaded = progress
            if (mission != null && loaded != null) {
                MissionDossier(
                    mission = mission,
                    progress = loaded[mission.id],
                    onBack = goBack,
                    onAccept = { viewModel.acceptMission(mission.id) },
                    onToggleObjective = { viewModel.toggleObjective(mission.id, it) },
                    onSignalDecoded = { viewModel.markSignalDecoded(mission.id) },
                    onReset = { viewModel.resetMission(mission.id) }
                )
            } else {
                FieldSurface {}
            }
        }
    }
}

private fun timerLabel(seconds: Int): String = when (seconds) {
    0 -> "Off"
    60 -> "1 min"
    else -> "$seconds sec"
}

@Composable
private fun BriefingsListContent(
    tab: BriefingsTab,
    onTabChange: (BriefingsTab) -> Unit,
    listState: LazyListState,
    progress: Map<String, MissionProgressEntity>?,
    onMissionClick: (String) -> Unit,
    onAddExamples: () -> Unit,
    briefings: List<MissionBriefing>,
    onBackClick: () -> Unit,
    onCreateClick: () -> Unit,
    onBriefingClick: (Long) -> Unit,
    onDeleteClick: (Long) -> Unit
) {
    FieldScaffold(crumb = "Universal Exports", title = "Briefings", onBack = onBackClick) {
        FieldTabs(
            options = BriefingsTab.entries.map { it to it.label },
            selected = tab,
            onSelect = onTabChange
        )
        if (tab != BriefingsTab.Messages) {
            MissionList(
                missions = MissionArchive.missions.filter {
                    it.medium == if (tab == BriefingsTab.Films) Medium.Film else Medium.Novel
                },
                progress = progress.orEmpty(),
                listState = listState,
                onMissionClick = onMissionClick,
                modifier = Modifier.weight(1f)
            )
            return@FieldScaffold
        }
        if (briefings.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GadgetSlot(Icons.Rounded.Lock, selected = false, size = 88.dp)
                Spacer(Modifier.height(20.dp))
                Text("NOTHING ON FILE", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Messages you write are encrypted on this phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ash
                )
                QLabsButton(
                    onClick = onAddExamples,
                    tone = ButtonTone.Quiet,
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text("Add example messages")
                }
            }
        } else {
            val dateFormat = remember { SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()) }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(briefings, key = { it.id }) { briefing ->
                    BriefingCard(
                        briefing = briefing,
                        created = dateFormat.format(Date(briefing.createdAt)),
                        onClick = { onBriefingClick(briefing.id) },
                        onDelete = { onDeleteClick(briefing.id) }
                    )
                }
            }
        }
        QLabsButton(
            onClick = onCreateClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Text("New message")
        }
    }
}

@Composable
private fun MissionList(
    missions: List<Mission>,
    progress: Map<String, MissionProgressEntity>,
    listState: LazyListState,
    onMissionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(missions, key = { it.id }) { mission ->
            MissionCard(mission, progress[mission.id]) { onMissionClick(mission.id) }
        }
    }
}

@Composable
private fun MissionCard(mission: Mission, progress: MissionProgressEntity?, onClick: () -> Unit) {
    val status = mission.status(progress)
    val done = mission.objectivesDone(progress)
    FieldCard(Modifier.fillMaxWidth(), selected = status == MissionStatus.Active, onClick = onClick) {
        DataStrip(
            left = mission.year.toString(),
            right = when (status) {
                MissionStatus.New -> "Not started"
                MissionStatus.Active -> "$done of ${mission.objectives.size} done"
                MissionStatus.Closed -> "Closed"
            }
        )
        Column(Modifier.padding(16.dp)) {
            Text(
                mission.title,
                style = MaterialTheme.typography.headlineSmall,
                color = if (status == MissionStatus.Active) Gold else Bone
            )
            Text(mission.region, style = MaterialTheme.typography.bodyMedium, color = Ash)
            Spacer(Modifier.height(12.dp))
            Tag(mission.threat)
            if (status != MissionStatus.New) {
                SegmentBar(
                    done = done,
                    total = mission.objectives.size,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun BriefingCard(
    briefing: MissionBriefing,
    created: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    FieldCard(Modifier.fillMaxWidth(), onClick = onClick) {
        DataStrip(left = "File %03d".format(briefing.id), right = created)
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    briefing.title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (briefing.selfDestructTimerSeconds > 0) {
                        Tag("Burns in ${timerLabel(briefing.selfDestructTimerSeconds)}", tone = TagTone.Gold)
                    }
                    Tag("Encrypted")
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete ${briefing.title}", tint = Ash)
            }
        }
    }
}

@Composable
private fun CreateBriefingContent(
    onBackClick: () -> Unit,
    onSave: (String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var selectedTimer by remember { mutableIntStateOf(0) }

    FieldScaffold(crumb = "Briefings", title = "New message", onBack = onBackClick) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Message") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp)
            )
            Column(Modifier.padding(top = 8.dp)) {
                SectionLabel("Self-destruct")
                FieldTabs(
                    options = listOf(0, 5, 30, 60).map { it to timerLabel(it) },
                    selected = selectedTimer,
                    onSelect = { selectedTimer = it }
                )
                Text(
                    text = if (selectedTimer == 0) {
                        "The message stays until you delete it."
                    } else {
                        "The message is destroyed ${timerLabel(selectedTimer)} after it's opened."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Ash,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }
        QLabsButton(
            onClick = { onSave(title, body, selectedTimer) },
            enabled = title.isNotBlank() && body.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text("Encrypt and save")
        }
    }
}

@Composable
private fun BriefingDetailContent(
    briefingId: Long,
    viewModel: BriefingsViewModel,
    onBackClick: () -> Unit
) {
    var briefing by remember { mutableStateOf<MissionBriefing?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var timeLeftSeconds by remember { mutableFloatStateOf(0f) }
    var isBurning by remember { mutableStateOf(false) }

    LaunchedEffect(briefingId) {
        val fetched = viewModel.getBriefingById(briefingId)
        briefing = fetched
        if (fetched != null && fetched.selfDestructTimerSeconds > 0) {
            timeLeftSeconds = fetched.selfDestructTimerSeconds.toFloat()
        }
        isLoading = false
    }

    LaunchedEffect(briefing) {
        val b = briefing
        if (b != null && b.selfDestructTimerSeconds > 0) {
            while (timeLeftSeconds > 0f && !isBurning) {
                delay(100)
                timeLeftSeconds = (timeLeftSeconds - 0.1f).coerceAtLeast(0f)
                if (timeLeftSeconds <= 0f) {
                    isBurning = true
                    viewModel.deleteBriefing(b.id)
                }
            }
        }
    }

    if (isBurning) {
        BurnAnimationScreen(message = "This message no longer exists.") { onBackClick() }
        return
    }

    val burn: (MissionBriefing) -> Unit = {
        isBurning = true
        viewModel.deleteBriefing(it.id)
    }

    FieldScaffold(crumb = "Briefings", title = briefing?.title ?: "Message", onBack = onBackClick) {
        val current = briefing
        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Gold)
            }

            current == null -> Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("This message has already been destroyed.", color = Ash)
            }

            else -> {
                if (current.selfDestructTimerSeconds > 0) {
                    BurnTimer(
                        secondsLeft = timeLeftSeconds,
                        total = current.selfDestructTimerSeconds,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 20.dp)
                    )
                }
                FieldCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    DataStrip(left = "File %03d".format(current.id), right = "Decrypted")
                    Text(
                        text = current.body,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    )
                }
                QLabsButton(
                    onClick = { burn(current) },
                    tone = ButtonTone.Danger,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null)
                    Text("Burn now")
                }
            }
        }
    }
}

/** Countdown drawn as a segmented arc that empties as the fuse runs down. */
@Composable
private fun BurnTimer(secondsLeft: Float, total: Int, modifier: Modifier = Modifier) {
    val urgent = secondsLeft <= 5f
    Box(modifier.size(150.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawSegmentedArc(
                progress = (secondsLeft / total).coerceIn(0f, 1f),
                segments = 30,
                startAngle = 135f,
                sweepAngle = 270f,
                radius = size.minDimension / 2f - 6.dp.toPx(),
                strokeWidth = 7.dp.toPx(),
                color = if (urgent) Alarm else Gold,
                trackColor = Hairline
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "%.1f".format(secondsLeft),
                style = MaterialTheme.typography.displaySmall,
                color = if (urgent) Alarm else Bone
            )
            SectionLabel("Seconds")
        }
    }
}
