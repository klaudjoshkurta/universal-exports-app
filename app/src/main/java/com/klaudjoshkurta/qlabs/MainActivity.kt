package com.klaudjoshkurta.qlabs

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.qlabs.core.designsystem.components.BurnAnimationScreen
import com.klaudjoshkurta.qlabs.core.designsystem.components.litEdge
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Alarm
import com.klaudjoshkurta.qlabs.core.designsystem.theme.Bone
import com.klaudjoshkurta.qlabs.core.designsystem.theme.InkHigh
import com.klaudjoshkurta.qlabs.core.security.AgentSetupViewModel
import com.klaudjoshkurta.qlabs.core.security.BiometricAuthManager
import com.klaudjoshkurta.qlabs.core.security.BurnNoticeManager
import com.klaudjoshkurta.qlabs.core.security.SecurityPreferences
import com.klaudjoshkurta.qlabs.core.security.ShakeDetector
import com.klaudjoshkurta.qlabs.core.security.ui.AgentSetupScreen
import com.klaudjoshkurta.qlabs.feature.briefings.BriefingsViewModel
import com.klaudjoshkurta.qlabs.feature.briefings.ui.BriefingsScreen
import com.klaudjoshkurta.qlabs.feature.calculator.CalculatorViewModel
import com.klaudjoshkurta.qlabs.feature.calculator.ui.CalculatorScreen
import com.klaudjoshkurta.qlabs.feature.deaddrops.DeadDropsViewModel
import com.klaudjoshkurta.qlabs.feature.deaddrops.ui.DeadDropsScreen
import com.klaudjoshkurta.qlabs.feature.gadgets.GadgetsViewModel
import com.klaudjoshkurta.qlabs.feature.gadgets.ui.CipherScreen
import com.klaudjoshkurta.qlabs.feature.gadgets.ui.CompassScreen
import com.klaudjoshkurta.qlabs.feature.gadgets.ui.GadgetsHubScreen
import com.klaudjoshkurta.qlabs.feature.gadgets.ui.LaserWatchScreen
import com.klaudjoshkurta.qlabs.feature.gadgets.ui.MorseTranslatorScreen
import com.klaudjoshkurta.qlabs.feature.gadgets.ui.SpiritLevelScreen
import com.klaudjoshkurta.qlabs.feature.martini.MartiniViewModel
import com.klaudjoshkurta.qlabs.feature.martini.ui.MartiniScreen
import com.klaudjoshkurta.qlabs.core.designsystem.theme.QLabsTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
sealed interface QLabsRoute {
    @Serializable data object Dashboard : QLabsRoute
    @Serializable data class Briefings(val missionId: String? = null) : QLabsRoute
    @Serializable data object DeadDrops : QLabsRoute
    @Serializable data object GadgetsHub : QLabsRoute
    @Serializable data object Compass : QLabsRoute
    @Serializable data object SpiritLevel : QLabsRoute
    @Serializable data object LaserWatch : QLabsRoute
    @Serializable data object Morse : QLabsRoute
    @Serializable data object Cipher : QLabsRoute
    @Serializable data object Martini : QLabsRoute
}

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var securityPreferences: SecurityPreferences

    @Inject
    lateinit var burnNoticeManager: BurnNoticeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)

        setContent {
            QLabsTheme {
                val setupCompleted by securityPreferences.setupCompleted.collectAsStateWithLifecycle<Boolean?>(initialValue = null)
                var isUnlocked by remember { mutableStateOf(false) }
                var showPinFallbackDialog by remember { mutableStateOf(false) }
                var pinFallbackInput by remember { mutableStateOf("") }
                var pinError by remember { mutableStateOf<String?>(null) }
                var isBurning by remember { mutableStateOf(false) }
                var showShakeConfirmDialog by remember { mutableStateOf(false) }

                DisposableEffect(isUnlocked) {
                    if (isUnlocked) {
                        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                    onDispose {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }

                val biometricAuthManager = remember { BiometricAuthManager(this) }

                val executeBurnAndReset: () -> Unit = {
                    isBurning = true
                    showShakeConfirmDialog = false
                    CoroutineScope(Dispatchers.IO).launch {
                        burnNoticeManager.executeBurn()
                    }
                }

                DisposableEffect(isUnlocked) {
                    val shakeDetector = ShakeDetector(this@MainActivity) {
                        if (isUnlocked) {
                            showShakeConfirmDialog = true
                        }
                    }
                    if (isUnlocked) {
                        shakeDetector.start()
                    }
                    onDispose {
                        shakeDetector.stop()
                    }
                }

                val triggerBiometric: () -> Unit = {
                    biometricAuthManager.authenticate(
                        onSuccess = {
                            isUnlocked = true
                        },
                        onError = { _, _ ->
                            showPinFallbackDialog = true
                        },
                        onFailed = {
                            showPinFallbackDialog = true
                        }
                    )
                }

                if (isBurning) {
                    BurnAnimationScreen(
                        message = getString(R.string.q_voice_burn_notice)
                    ) {
                        isBurning = false
                        isUnlocked = false
                    }
                } else if (setupCompleted == null) {
                    // Still loading. Showing setup here would flash it on every launch and blow the disguise.
                    Box(Modifier.fillMaxSize())
                } else if (setupCompleted == false) {
                    val setupViewModel: AgentSetupViewModel = viewModel()
                    AgentSetupScreen(
                        viewModel = setupViewModel,
                        onSetupComplete = {
                            // Setup completed
                        }
                    )
                } else if (!isUnlocked) {
                    val calcViewModel: CalculatorViewModel = viewModel()
                    CalculatorScreen(
                        viewModel = calcViewModel,
                        onUnlockSuccess = {
                            isUnlocked = true
                        },
                        onTriggerBiometric = {
                            triggerBiometric()
                        },
                        onTriggerDuress = {
                            executeBurnAndReset()
                        }
                    )
                } else {
                    val backStack = remember { mutableStateListOf<Any>(QLabsRoute.Dashboard) }

                    NavDisplay(
                        backStack = backStack,
                        onBack = {
                            if (backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                        },
                        entryProvider = { key ->
                            when (key) {
                                is QLabsRoute.Dashboard -> NavEntry(key) {
                                    val briefingsViewModel: BriefingsViewModel = viewModel()
                                    val activeMission by briefingsViewModel.activeMission.collectAsStateWithLifecycle()
                                    DashboardScreen(
                                        activeMission = activeMission,
                                        onOpenMission = { backStack.add(QLabsRoute.Briefings(it)) },
                                        onNavigateBriefings = { backStack.add(QLabsRoute.Briefings()) },
                                        onNavigateDeadDrops = { backStack.add(QLabsRoute.DeadDrops) },
                                        onNavigateGadgets = { backStack.add(QLabsRoute.GadgetsHub) },
                                        onNavigateMartini = { backStack.add(QLabsRoute.Martini) }
                                    )
                                }
                                is QLabsRoute.Briefings -> NavEntry(key) {
                                    val briefingsViewModel: BriefingsViewModel = viewModel()
                                    BriefingsScreen(
                                        viewModel = briefingsViewModel,
                                        onNavigateBack = { backStack.removeLastOrNull() },
                                        openMissionId = key.missionId
                                    )
                                }
                                is QLabsRoute.DeadDrops -> NavEntry(key) {
                                    val deadDropsViewModel: DeadDropsViewModel = viewModel()
                                    DeadDropsScreen(
                                        viewModel = deadDropsViewModel,
                                        onNavigateBack = { backStack.removeLastOrNull() }
                                    )
                                }
                                is QLabsRoute.GadgetsHub -> NavEntry(key) {
                                    GadgetsHubScreen(
                                        onNavigateCompass = { backStack.add(QLabsRoute.Compass) },
                                        onNavigateSpiritLevel = { backStack.add(QLabsRoute.SpiritLevel) },
                                        onNavigateLaserWatch = { backStack.add(QLabsRoute.LaserWatch) },
                                        onNavigateMorse = { backStack.add(QLabsRoute.Morse) },
                                        onNavigateCipher = { backStack.add(QLabsRoute.Cipher) },
                                        onNavigateBack = { backStack.removeLastOrNull() }
                                    )
                                }
                                is QLabsRoute.Compass -> NavEntry(key) {
                                    val vm: GadgetsViewModel = viewModel()
                                    val heading by vm.compassHeading.collectAsStateWithLifecycle()
                                    CompassScreen(
                                        heading = heading,
                                        onNavigateBack = { backStack.removeLastOrNull() }
                                    )
                                }
                                is QLabsRoute.SpiritLevel -> NavEntry(key) {
                                    val vm: GadgetsViewModel = viewModel()
                                    val spiritLevelData by vm.spiritLevelData.collectAsStateWithLifecycle()
                                    SpiritLevelScreen(
                                        spiritLevelData = spiritLevelData,
                                        onNavigateBack = { backStack.removeLastOrNull() }
                                    )
                                }
                                is QLabsRoute.LaserWatch -> NavEntry(key) {
                                    val vm: GadgetsViewModel = viewModel()
                                    val currentMode by vm.flashlightMode.collectAsStateWithLifecycle()
                                    val strobeFreq by vm.strobeFrequency.collectAsStateWithLifecycle()
                                    LaserWatchScreen(
                                        isSupported = vm.isFlashlightSupported,
                                        currentMode = currentMode,
                                        strobeFrequency = strobeFreq,
                                        onModeSelected = { mode -> vm.setFlashlightMode(mode) },
                                        onFrequencyChanged = { freq -> vm.setStrobeFrequency(freq) },
                                        onNavigateBack = { backStack.removeLastOrNull() }
                                    )
                                }
                                is QLabsRoute.Morse -> NavEntry(key) {
                                    val vm: GadgetsViewModel = viewModel()
                                    val input by vm.morseInput.collectAsStateWithLifecycle()
                                    val isTranslating by vm.isMorsePlaying.collectAsStateWithLifecycle()
                                    MorseTranslatorScreen(
                                        input = input,
                                        isTranslating = isTranslating,
                                        onInputChange = { vm.updateMorseInput(it) },
                                        onTransmitClick = {
                                            if (isTranslating) {
                                                vm.stopMorse()
                                            } else {
                                                vm.translateAndPlayMorse(input)
                                            }
                                        },
                                        onNavigateBack = { backStack.removeLastOrNull() }
                                    )
                                }
                                is QLabsRoute.Cipher -> NavEntry(key) {
                                    CipherScreen(onNavigateBack = { backStack.removeLastOrNull() })
                                }
                                is QLabsRoute.Martini -> NavEntry(key) {
                                    val martiniViewModel: MartiniViewModel = viewModel()
                                    MartiniScreen(
                                        viewModel = martiniViewModel,
                                        onNavigateBack = { backStack.removeLastOrNull() }
                                    )
                                }
                                else -> error("Unknown route: $key")
                            }
                        }
                    )
                }

                if (showPinFallbackDialog) {
                    AlertDialog(
                        onDismissRequest = { showPinFallbackDialog = false },
                        title = { Text("AGENT PIN") },
                        text = {
                            Column {
                                OutlinedTextField(
                                    label = { Text("PIN") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    isError = pinError != null,
                                    value = pinFallbackInput,
                                    onValueChange = { pinFallbackInput = it },
                                    singleLine = true,
                                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                                )
                                if (pinError != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = pinError!!, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    runBlocking {
                                        val expectedPin = securityPreferences.agentPin.first()
                                        if (pinFallbackInput == expectedPin) {
                                            isUnlocked = true
                                            showPinFallbackDialog = false
                                            pinFallbackInput = ""
                                            pinError = null
                                        } else {
                                            pinError = "That PIN isn't right. Try again."
                                        }
                                    }
                                }
                            ) {
                                Text("Unlock")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showPinFallbackDialog = false
                                    pinFallbackInput = ""
                                    pinError = null
                                }
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                if (showShakeConfirmDialog) {
                    var holdProgress by remember { mutableStateOf(0f) }
                    var isHolding by remember { mutableStateOf(false) }

                    LaunchedEffect(isHolding) {
                        if (isHolding) {
                            val startTime = System.currentTimeMillis()
                            while (isHolding) {
                                val elapsed = System.currentTimeMillis() - startTime
                                holdProgress = (elapsed.toFloat() / 3000f).coerceIn(0f, 1f)
                                if (holdProgress >= 1f) {
                                    executeBurnAndReset()
                                    break
                                }
                                delay(30)
                            }
                        } else {
                            holdProgress = 0f
                        }
                    }

                    AlertDialog(
                        onDismissRequest = { showShakeConfirmDialog = false },
                        title = { Text("BURN EVERYTHING?") },
                        text = {
                            Column(Modifier.fillMaxWidth()) {
                                Text("You shook the phone three times. Burning deletes your messages, dead drops, mission progress and PINs. This can't be undone.")
                                Spacer(modifier = Modifier.height(24.dp))
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .pointerInput(Unit) {
                                            detectTapGestures(
                                                onPress = {
                                                    isHolding = true
                                                    tryAwaitRelease()
                                                    isHolding = false
                                                }
                                            )
                                        },
                                    color = InkHigh
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            Modifier
                                                .align(Alignment.CenterStart)
                                                .fillMaxHeight()
                                                .fillMaxWidth(holdProgress)
                                                .background(Alarm.copy(alpha = 0.35f))
                                        )
                                        Box(
                                            Modifier
                                                .fillMaxSize()
                                                .litEdge(1f, line = Alarm, glow = Alarm)
                                        )
                                        Text(
                                            text = if (isHolding) "Keep holding… ${(3 - (holdProgress * 3).toInt()).coerceAtLeast(0)}" else "Hold for 3 seconds to burn",
                                            color = if (isHolding) Bone else Alarm,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        },
                        confirmButton = {},
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showShakeConfirmDialog = false
                                    isHolding = false
                                }
                            ) {
                                Text("Keep my data")
                            }
                        }
                    )
                }
            }
        }
    }
}

