package com.omniremote.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omniremote.app.BuildConfig
import com.omniremote.app.data.Library
import com.omniremote.app.data.RemoteStore
import com.omniremote.app.ir.IrProtocol
import com.omniremote.app.ir.IrTransmitter
import com.omniremote.app.model.IrDevice
import com.omniremote.app.model.IrKey
import com.omniremote.app.update.AppUpdater
import com.omniremote.app.update.UpdateChecker
import com.omniremote.app.update.UpdateInfo
import com.omniremote.app.update.UpdateStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6FD3FF),
    onPrimary = Color(0xFF00202E),
    primaryContainer = Color(0xFF0E3A4E),
    onPrimaryContainer = Color(0xFFBDE9FF),
    secondary = Color(0xFF9CD67D),
    background = Color(0xFF0B0F14),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF121820),
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = Color(0xFF1B2430),
    onSurfaceVariant = Color(0xFFA9B7C6),
)

sealed interface Screen {
    data object Home : Screen
    data class Remote(val device: IrDevice) : Screen
    data object Fuzzer : Screen
    data object Wizard : Screen
    data object Settings : Screen
}

@Composable
fun App() {
    val context = LocalContext.current
    val transmitter = remember { IrTransmitter(context) }
    val store = remember { RemoteStore(context) }
    val updateStore = remember { UpdateStore(context) }
    val library = remember { Library.load(context) }
    val scope = rememberCoroutineScope()

    var discovered by remember { mutableStateOf(store.loadDiscovered()) }
    var activePackId by remember { mutableStateOf(store.activePackId) }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    val snackbarHostState = remember { SnackbarHostState() }
    var message by remember { mutableStateOf<String?>(null) }

    var checking by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    fun checkForUpdates(showResult: Boolean) {
        if (!updateStore.isConfigured()) {
            if (showResult) message = "Set your GitHub owner/repo in Settings first."
            return
        }
        if (checking) return
        checking = true
        val owner = updateStore.owner
        val repo = updateStore.repo
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { UpdateChecker.fetchLatest(owner, repo) }
            }
            checking = false
            result.onSuccess { info ->
                if (info != null && UpdateChecker.isNewer(info.version, BuildConfig.VERSION_NAME)) {
                    updateInfo = info
                    showUpdateDialog = true
                } else if (showResult) {
                    message = "You're up to date (v${BuildConfig.VERSION_NAME})."
                }
            }.onFailure { e ->
                if (showResult) message = "Update check failed: ${e.message}"
            }
        }
    }

    LaunchedEffect(Unit) {
        if (updateStore.isConfigured()) checkForUpdates(showResult = false)
    }

    LaunchedEffect(message) {
        val m = message
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            message = null
        }
    }

    MaterialTheme(colorScheme = DarkColors) {
        val devices = buildList {
            addAll(library)
            if (discovered.isNotEmpty()) add(Library.discoveredDevice(discovered))
        }
        when (val s = screen) {
            is Screen.Home -> HomeScreen(
                devices = devices,
                hasEmitter = transmitter.hasEmitter,
                checking = checking,
                activePackId = activePackId,
                snackbarHostState = snackbarHostState,
                onOpen = { screen = Screen.Remote(it) },
                onFuzzer = { screen = Screen.Fuzzer },
                onWizard = { screen = Screen.Wizard },
                onCheckUpdates = { checkForUpdates(showResult = true) },
                onSettings = { screen = Screen.Settings },
            )
            is Screen.Remote -> RemoteScreen(
                device = s.device,
                transmitter = transmitter,
                snackbarHostState = snackbarHostState,
                onMessage = { message = it },
                onBack = { screen = Screen.Home },
            )
            is Screen.Wizard -> WizardScreen(
                devices = library,
                transmitter = transmitter,
                snackbarHostState = snackbarHostState,
                onMessage = { message = it },
                onPicked = { device ->
                    store.activePackId = device.id
                    activePackId = device.id
                    screen = Screen.Remote(device)
                },
                onBack = { screen = Screen.Home },
            )
            is Screen.Fuzzer -> FuzzerScreen(
                transmitter = transmitter,
                store = store,
                snackbarHostState = snackbarHostState,
                onMessage = { message = it },
                onSaved = { discovered = store.loadDiscovered() },
                onBack = { screen = Screen.Home },
            )
            is Screen.Settings -> SettingsScreen(
                store = updateStore,
                snackbarHostState = snackbarHostState,
                onBack = { screen = Screen.Home },
                onCheck = { checkForUpdates(showResult = true) },
                onMessage = { message = it },
            )
        }

        if (showUpdateDialog) {
            val info = updateInfo
            if (info != null) {
                AlertDialog(
                    onDismissRequest = { showUpdateDialog = false },
                    title = { Text("Update available — v${info.version}") },
                    text = {
                        Column(
                            modifier = Modifier
                                .heightIn(max = 320.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (info.notes.isNotBlank()) {
                                Text(info.notes.take(1200), style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                "Download now? The installer opens automatically when it finishes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            AppUpdater.download(context, info)
                            showUpdateDialog = false
                            message = "Downloading update…"
                        }) { Text("Download") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showUpdateDialog = false }) { Text("Later") }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    devices: List<IrDevice>,
    hasEmitter: Boolean,
    checking: Boolean,
    activePackId: String?,
    snackbarHostState: SnackbarHostState,
    onOpen: (IrDevice) -> Unit,
    onFuzzer: () -> Unit,
    onWizard: () -> Unit,
    onCheckUpdates: () -> Unit,
    onSettings: () -> Unit,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("OmniRemote", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onCheckUpdates, enabled = !checking) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Check for updates")
                    }
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onFuzzer,
                icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                text = { Text("Discover a code") },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            item { StatusCard(hasEmitter) }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onWizard() },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Find my remote",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                "Auto-tests every pack and keeps the one your TV reacts to.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Icon(
                            Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
            item {
                Text(
                    "Code packs",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            items(devices.size) { i ->
                val d = devices[i]
                DeviceCard(d, active = d.id == activePackId) { onOpen(d) }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun StatusCard(hasEmitter: Boolean) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (hasEmitter) Color(0xFF12301C) else Color(0xFF3A1F1F),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (hasEmitter) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = null,
                tint = if (hasEmitter) Color(0xFF7EE2A8) else Color(0xFFFF8A8A),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    if (hasEmitter) "IR blaster ready" else "No IR blaster detected",
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    if (hasEmitter) "Point the top edge of your phone at the device."
                    else "This phone cannot send infrared signals.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DeviceCard(device: IrDevice, active: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (active) Color(0xFF12301C) else MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(device.name, fontWeight = FontWeight.SemiBold)
                    if (active) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "ACTIVE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7EE2A8),
                        )
                    }
                }
                Text(
                    "${device.category} · ${device.keys.size} buttons",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RemoteScreen(
    device: IrDevice,
    transmitter: IrTransmitter,
    snackbarHostState: SnackbarHostState,
    onMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(device.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(device.keys.size) { index ->
                    val key = device.keys[index]
                    RemoteKey(
                        label = key.label,
                        onSend = { announce ->
                            val ok = transmitter.send(
                                key.protocol, key.address, key.command, key.subdevice,
                                key.rawFrequency, key.rawPattern,
                            )
                            if (announce) {
                                onMessage(if (ok) "${key.label} sent" else "No IR emitter")
                            }
                        },
                    )
                }
            }
            Text(
                "Hold a button to repeat it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            )
        }
    }
}

/**
 * A remote key that fires once on tap and keeps repeating while held,
 * which is what volume and channel keys need on most TVs.
 */
@Composable
private fun RemoteKey(
    label: String,
    onSend: (announce: Boolean) -> Unit,
) {
    val scope = rememberCoroutineScope()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .pointerInput(label) {
                detectTapGestures(
                    onPress = {
                        val job = scope.launch {
                            onSend(true)
                            delay(450)
                            var repeats = 0
                            while (isActive && repeats < 40) {
                                onSend(false)
                                repeats++
                                delay(110)
                            }
                        }
                        tryAwaitRelease()
                        job.cancel()
                    },
                )
            },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
            Text(
                label,
                maxLines = 1,
                textAlign = TextAlign.Center,
                fontSize = 13.sp,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WizardScreen(
    devices: List<IrDevice>,
    transmitter: IrTransmitter,
    snackbarHostState: SnackbarHostState,
    onMessage: (String) -> Unit,
    onPicked: (IrDevice) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val candidates = remember(devices) { orderCandidates(devices) }
    var index by remember { mutableStateOf(0) }
    var lastSentOk by remember { mutableStateOf<Boolean?>(null) }

    // Auto-test state: cycles through every candidate pack and its test keys by itself.
    var autoRunning by remember { mutableStateOf(false) }
    var autoFinished by remember { mutableStateOf(false) }
    var autoPackIndex by remember { mutableStateOf(0) }
    var nowSending by remember { mutableStateOf<Pair<IrDevice, IrKey>?>(null) }
    var autoJob by remember { mutableStateOf<Job?>(null) }

    val device = candidates.getOrNull(index)

    fun stopAuto() {
        autoJob?.cancel()
        autoJob = null
        autoRunning = false
    }

    fun startAuto() {
        stopAuto()
        if (candidates.isEmpty()) return
        autoRunning = true
        autoFinished = false
        autoPackIndex = 0
        lastSentOk = null
        autoJob = scope.launch {
            var allOk = true
            outer@ for (i in candidates.indices) {
                val d = candidates[i]
                autoPackIndex = i
                index = i
                for (key in pickTestKeys(d)) {
                    if (!autoRunning) break@outer
                    val ok = transmitter.send(
                        key.protocol, key.address, key.command, key.subdevice,
                        key.rawFrequency, key.rawPattern,
                    )
                    allOk = ok
                    lastSentOk = ok
                    nowSending = d to key
                    // Give the TV time to react before moving on.
                    delay(2200)
                }
            }
            if (autoRunning) {
                autoRunning = false
                autoFinished = true
                if (!allOk) onMessage("No IR emitter on this phone")
            }
            autoJob = null
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Find my remote") },
                navigationIcon = {
                    IconButton(onClick = { stopAuto(); onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (device == null) {
                Text(
                    "None of the bundled packs worked",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Use Discover a code to sweep the command byte and save the buttons that " +
                        "make your device react. A saved button shows up under My Discovered Buttons.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back to home") }
                return@Column
            }

            if (autoRunning) {
                val current = nowSending
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            "AUTO-TESTING · PACK ${autoPackIndex + 1} OF ${candidates.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            current?.first?.name ?: "…",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            "Sending ${current?.second?.label ?: "…"}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            "It moves to the next test every 2 seconds. Tap the green button the " +
                                "instant the TV reacts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                Button(
                    onClick = {
                        val current = nowSending
                        stopAuto()
                        if (current != null) onPicked(current.first)
                    },
                    enabled = nowSending != null,
                    modifier = Modifier.fillMaxWidth().height(76.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                ) {
                    Text("IT WORKED — use this pack", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { stopAuto() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Text("Stop auto test")
                }
                return@Column
            }

            Text(
                "Pack ${index + 1} of ${candidates.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                device.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "${device.category} · ${device.keys.size} buttons",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Point the top edge of your phone at the TV from about a metre away. " +
                    "Let the app test each pack for you, and tap the green button when the TV reacts.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = { startAuto() },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            ) {
                Text("Auto-test all packs", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }

            if (autoFinished) {
                Text(
                    "Auto-test finished without a hit. Try the manual checks below, or use " +
                        "Discover a code to sweep every command.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFFC46B),
                )
            }

            Text("Or test this pack by hand", style = MaterialTheme.typography.labelLarge)

            val testKeys = remember(device) { pickTestKeys(device) }
            testKeys.forEach { key ->
                OutlinedButton(
                    onClick = {
                        val ok = transmitter.send(
                            key.protocol, key.address, key.command, key.subdevice,
                            key.rawFrequency, key.rawPattern,
                        )
                        lastSentOk = ok
                        onMessage(if (ok) "Sent ${key.label}" else "No IR emitter on this phone")
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    Text("Send ${key.label}", fontWeight = FontWeight.SemiBold)
                }
            }

            if (lastSentOk == false) {
                Text(
                    "This phone reported no IR emitter, so nothing was transmitted.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFF8A8A),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onPicked(device) },
                    modifier = Modifier.weight(1f).height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                ) {
                    Text("It worked")
                }
                OutlinedButton(
                    onClick = {
                        index++
                        lastSentOk = null
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                ) {
                    Text("Nothing happened")
                }
            }

            if (index > 0) {
                TextButton(onClick = {
                    index--
                    lastSentOk = null
                }) { Text("Try the previous pack") }
            }
        }
    }
}

/** Most likely packs for the BPL / Konka family first, everything else after. */
private fun orderCandidates(devices: List<IrDevice>): List<IrDevice> {
    val priority = listOf(
        "Konka KK-Y199",
        "Konka KK-Y250A",
        "SOYO TV Konka2",
        "Android TV MXQ",
        "BPL TV-Code1",
        "VIDEOCON TV",
        "VIDEOCON SAT",
    )
    return devices
        .filter { it.id != "discovered" }
        .sortedBy { d ->
            val i = priority.indexOfFirst { it.equals(d.name, ignoreCase = true) }
            if (i >= 0) i else 100
        }
}

/** Picks POWER and VOL+ from a pack, falling back to its first two keys. */
private fun pickTestKeys(device: IrDevice): List<IrKey> {
    fun find(vararg needles: String): IrKey? = device.keys.firstOrNull { k ->
        val l = k.label.uppercase()
        needles.any { l.contains(it) }
    }
    val power = find("POWER", "PWR", "ON/OFF", "STANDBY") ?: device.keys.firstOrNull()
    val volUp = find("VOL+", "VOL +", "VOL_UP", "VOLUME+", "VOLUME UP", "VOLUME_UP", "VOL UP")
    val picked = listOfNotNull(power, volUp).distinctBy { it.label + it.command }
    return picked.ifEmpty { device.keys.take(2) }
}

private data class AddressPreset(
    val label: String,
    val protocol: IrProtocol,
    val address: String,
)

/** Known candidate protocol/address combinations for the BPL / Konka family. */
private val ADDRESS_PRESETS = listOf(
    AddressPreset("Konka 0119", IrProtocol.NECEXT, "0119"),
    AddressPreset("Konka 0109", IrProtocol.NECEXT, "0109"),
    AddressPreset("Konka 011B", IrProtocol.NECEXT, "011B"),
    AddressPreset("Konka 0101", IrProtocol.NECEXT, "0101"),
    AddressPreset("AndroidTV 01", IrProtocol.NEC, "01"),
    AddressPreset("BPL RC5 18", IrProtocol.RC5, "18"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FuzzerScreen(
    transmitter: IrTransmitter,
    store: RemoteStore,
    snackbarHostState: SnackbarHostState,
    onMessage: (String) -> Unit,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var protocol by remember { mutableStateOf(IrProtocol.NECEXT) }
    var addressText by remember { mutableStateOf("0119") }
    var subdeviceText by remember { mutableStateOf("00") }
    var commandText by remember { mutableStateOf("%02X".format(store.fuzzerCommand and 0xFF)) }
    var delayText by remember { mutableStateOf("500") }
    var running by remember { mutableStateOf(false) }
    var lastSent by remember { mutableStateOf<IrKey?>(null) }
    var showSave by remember { mutableStateOf(false) }
    var saveName by remember { mutableStateOf("") }
    var job by remember { mutableStateOf<Job?>(null) }
    var protocolMenu by remember { mutableStateOf(false) }

    fun buildKey(cmd: Int): IrKey = IrKey(
        label = "cmd %02X".format(cmd),
        protocol = protocol,
        address = addressText.toIntOrNull(16) ?: 0,
        command = cmd,
        subdevice = subdeviceText.toIntOrNull(16) ?: 0,
    )

    fun sendOnce() {
        val cmd = commandText.toIntOrNull(16) ?: 0
        val key = buildKey(cmd)
        val ok = transmitter.send(key.protocol, key.address, key.command, key.subdevice)
        lastSent = key
        onMessage(
            if (ok) "Sent ${key.protocol.label} addr 0x%04X cmd 0x%02X".format(key.address, key.command)
            else "No IR emitter",
        )
    }

    fun stopSweep() {
        job?.cancel()
        job = null
        running = false
    }

    fun startSweep() {
        stopSweep()
        running = true
        val addr = addressText.toIntOrNull(16) ?: 0
        val sub = subdeviceText.toIntOrNull(16) ?: 0
        val d = (delayText.toLongOrNull() ?: 500L).coerceAtLeast(150L)
        var cmd = commandText.toIntOrNull(16) ?: 0
        val proto = protocol
        job = scope.launch {
            while (running && cmd <= 0xFF) {
                val key = IrKey("cmd %02X".format(cmd), proto, addr, cmd, sub)
                transmitter.send(proto, addr, cmd, sub)
                lastSent = key
                commandText = "%02X".format(cmd)
                store.fuzzerCommand = cmd
                cmd++
                delay(d)
            }
            running = false
        }
    }

    /** Sweeps every command (0x00–0xFF) of every built-in preset by itself. */
    fun startAllSweep() {
        stopSweep()
        running = true
        val d = (delayText.toLongOrNull() ?: 500L).coerceAtLeast(150L)
        val sub = subdeviceText.toIntOrNull(16) ?: 0
        job = scope.launch {
            outer@ for (preset in ADDRESS_PRESETS) {
                protocol = preset.protocol
                addressText = preset.address
                val addr = preset.address.toIntOrNull(16) ?: 0
                for (cmd in 0..0xFF) {
                    if (!running) break@outer
                    val key = IrKey("cmd %02X".format(cmd), preset.protocol, addr, cmd, sub)
                    transmitter.send(preset.protocol, addr, cmd, sub)
                    lastSent = key
                    commandText = "%02X".format(cmd)
                    store.fuzzerCommand = cmd
                    delay(d)
                }
            }
            running = false
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Discover a code") },
                navigationIcon = {
                    IconButton(onClick = { stopSweep(); onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Sweep the command byte and tap “It worked” the moment your TV reacts. " +
                    "This is how you find the missing buttons on an unknown model.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text("Presets", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ADDRESS_PRESETS.forEach { preset ->
                    AssistChip(
                        onClick = { protocol = preset.protocol; addressText = preset.address },
                        label = { Text(preset.label) },
                    )
                }
            }

            Text("Protocol", style = MaterialTheme.typography.labelLarge)
            Box {
                OutlinedButton(onClick = { protocolMenu = true }) {
                    Text(protocol.label)
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(
                    expanded = protocolMenu,
                    onDismissRequest = { protocolMenu = false },
                ) {
                    IrProtocol.values().forEach { p ->
                        DropdownMenuItem(
                            text = { Text(p.label) },
                            onClick = { protocol = p; protocolMenu = false },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = addressText,
                onValueChange = { addressText = it.filter { c -> c.isLetterOrDigit() } },
                label = { Text("Address (hex)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = commandText,
                    onValueChange = {
                        commandText = it.filter { c -> c.isLetterOrDigit() }
                        commandText.toIntOrNull(16)?.let { v -> store.fuzzerCommand = v }
                    },
                    label = { Text("Command (hex)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = subdeviceText,
                    onValueChange = { subdeviceText = it.filter { c -> c.isLetterOrDigit() } },
                    label = { Text("Subdevice") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedTextField(
                value = delayText,
                onValueChange = { delayText = it.filter { c -> c.isDigit() } },
                label = { Text("Delay between codes (ms)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { sendOnce() }, modifier = Modifier.weight(1f)) {
                    Text("Send once")
                }
                if (!running) {
                    Button(onClick = { startSweep() }, modifier = Modifier.weight(1f)) {
                        Text("Start sweep")
                    }
                } else {
                    Button(
                        onClick = { stopSweep() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E)),
                    ) {
                        Text("Stop")
                    }
                }
            }

            Button(
                onClick = { startAllSweep() },
                enabled = !running,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F5F8B)),
            ) {
                Text("Auto-test every preset (Konka, Android TV, BPL)")
            }

            Button(
                onClick = {
                    stopSweep()
                    val key = lastSent
                    if (key != null) {
                        saveName = "Button %02X".format(key.command)
                        showSave = true
                    }
                },
                enabled = lastSent != null,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            ) {
                Text("It worked — save this button")
            }

            val key = lastSent
            if (key != null) {
                Text(
                    "Last sent: ${key.protocol.label} · addr 0x%04X · cmd 0x%02X".format(key.address, key.command),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showSave) {
        val key = lastSent
        AlertDialog(
            onDismissRequest = { showSave = false },
            title = { Text("Save button") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    key?.let {
                        Text(
                            "${it.protocol.label} · addr 0x%04X · cmd 0x%02X".format(it.address, it.command),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    OutlinedTextField(
                        value = saveName,
                        onValueChange = { saveName = it },
                        label = { Text("Button name") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val k = lastSent
                    if (k != null) {
                        val list = store.loadDiscovered().toMutableList()
                        list.add(k.copy(label = saveName.ifBlank { k.label }))
                        store.saveDiscovered(list)
                        onSaved()
                        onMessage("Saved ${saveName.ifBlank { k.label }}")
                    }
                    showSave = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSave = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    store: UpdateStore,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onCheck: () -> Unit,
    onMessage: (String) -> Unit,
) {
    var owner by remember { mutableStateOf(store.owner) }
    var repo by remember { mutableStateOf(store.repo) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("In-app updates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "Point the app at your GitHub repository. It reads the latest Release and installs the APK.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = owner,
                onValueChange = { owner = it.trim() },
                label = { Text("GitHub owner / username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = repo,
                onValueChange = { repo = it.trim() },
                label = { Text("Repository name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    store.owner = owner
                    store.repo = repo
                    onMessage("Saved update source")
                    onCheck()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Save & check for updates")
            }
            Text(
                "Current version: v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
