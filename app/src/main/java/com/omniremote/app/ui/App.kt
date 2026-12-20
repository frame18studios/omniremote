package com.omniremote.app.ui

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Dvr
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.omniremote.app.BuildConfig
import com.omniremote.app.data.CodeImport
import com.omniremote.app.data.Irdb
import com.omniremote.app.data.IrdbEntry
import com.omniremote.app.data.Library
import com.omniremote.app.data.Macro
import com.omniremote.app.data.MacroStep
import com.omniremote.app.data.RemoteStore
import com.omniremote.app.data.Target
import com.omniremote.app.data.WakeOnLan
import com.omniremote.app.data.candidatesFor
import com.omniremote.app.ir.FlipperIrParser
import com.omniremote.app.ir.IrProtocol
import com.omniremote.app.ir.IrTransmitter
import com.omniremote.app.model.IrDevice
import com.omniremote.app.model.IrKey
import com.omniremote.app.update.AppUpdater
import com.omniremote.app.update.UpdateChecker
import com.omniremote.app.update.UpdateInfo
import com.omniremote.app.update.UpdateStore
import com.omniremote.app.wifi.AtvKeys
import com.omniremote.app.wifi.AtvRemoteClient
import com.omniremote.app.wifi.PairingSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5AA9FF),
    onPrimary = Color(0xFF04121F),
    primaryContainer = Color(0xFF16324D),
    onPrimaryContainer = Color(0xFFD3E8FF),
    secondary = Color(0xFFFFB86B),
    onSecondary = Color(0xFF2E1A00),
    tertiary = Color(0xFFFF6B6B),
    background = Color(0xFF07090D),
    onBackground = Color(0xFFEEF2F8),
    surface = Color(0xFF11151D),
    onSurface = Color(0xFFEEF2F8),
    surfaceVariant = Color(0xFF1A1F29),
    onSurfaceVariant = Color(0xFF9AA6B8),
    outline = Color(0xFF2A3140),
    outlineVariant = Color(0xFF1F2532),
)

/** Shared surfaces so every screen uses the same near-black card look. */
private val BgColor = Color(0xFF07090D)
private val CardColor = Color(0xFF11151D)
private val CardBorder = Color(0xFF232B3A)
private val AccentBlue = Color(0xFF5AA9FF)
private val AccentViolet = Color(0xFF9D7CFF)
private val SuccessGreen = Color(0xFF3DD68C)

sealed interface Screen {
    data object Home : Screen
    data class Remote(val device: IrDevice) : Screen
    data object Fuzzer : Screen
    data class Wizard(val target: Target) : Screen
    data class Verify(val device: IrDevice) : Screen
    data object EmitterCheck : Screen
    data object ImportExport : Screen
    data object Tools : Screen
    data object Packs : Screen
    data object Irdb : Screen
    data object Settings : Screen
}

@Composable
fun App() {
    val context = LocalContext.current
    val transmitter = remember { IrTransmitter(context) }
    val store = remember { RemoteStore(context) }
    val updateStore = remember { UpdateStore(context) }
    val irdb = remember { Irdb(context) }
    var library by remember { mutableStateOf(Library.load(context)) }
    var macros by remember { mutableStateOf(store.loadMacros()) }
    var atvClient by remember { mutableStateOf<AtvRemoteClient?>(null) }
    val scope = rememberCoroutineScope()

    var discovered by remember { mutableStateOf(store.loadDiscovered()) }
    var tvPackId by remember { mutableStateOf(store.loadActivePack(Target.TV.key)) }
    var stbPackId by remember { mutableStateOf(store.loadActivePack(Target.STB.key)) }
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
        val startedAt = System.currentTimeMillis()
        if (!showResult && startedAt - updateStore.lastCheckAt < 60 * 60 * 1000L) return
        checking = true
        val owner = updateStore.owner
        val repo = updateStore.repo
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { UpdateChecker.fetchLatest(owner, repo) }
            }
            checking = false
            result.onSuccess { info ->
                updateStore.lastCheckAt = startedAt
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
        val tvDevice = library.firstOrNull { it.id == tvPackId }
        val stbDevice = library.firstOrNull { it.id == stbPackId }

        fun openTarget(target: Target) {
            val d = if (target == Target.TV) tvDevice else stbDevice
            screen = if (d != null) Screen.Remote(d) else Screen.Wizard(target)
        }

        fun runMacro(macro: Macro) {
            scope.launch {
                for (step in macro.steps) {
                    val dev = library.firstOrNull { it.id == step.packId } ?: continue
                    val key = dev.keys.firstOrNull { it.label == step.label } ?: continue
                    transmitter.send(
                        key.protocol, key.address, key.command, key.subdevice,
                        key.rawFrequency, key.rawPattern,
                    )
                    delay(step.delayMs)
                }
            }
        }

        fun saveMacro(macro: Macro) {
            val next = macros.filterNot { it.id == macro.id } + macro
            macros = next
            store.saveMacros(next)
        }

        fun deleteMacro(id: String) {
            val next = macros.filterNot { it.id == id }
            macros = next
            store.saveMacros(next)
        }

        when (val s = screen) {
            is Screen.Home -> HomeScreen(
                hasEmitter = transmitter.hasEmitter,
                tvDevice = tvDevice,
                stbDevice = stbDevice,
                macros = macros,
                snackbarHostState = snackbarHostState,
                onOpenTarget = { openTarget(it) },
                onFindTarget = { screen = Screen.Wizard(it) },
                onRunMacro = { runMacro(it) },
                onDeleteMacro = { deleteMacro(it) },
                onTools = { screen = Screen.Tools },
                onCheckUpdates = { checkForUpdates(showResult = true) },
                onSettings = { screen = Screen.Settings },
            )
            is Screen.Tools -> ToolsScreen(
                hasEmitter = transmitter.hasEmitter,
                onFindTarget = { screen = Screen.Wizard(it) },
                onFuzzer = { screen = Screen.Fuzzer },
                onEmitterCheck = { screen = Screen.EmitterCheck },
                onImportExport = { screen = Screen.ImportExport },
                onPacks = { screen = Screen.Packs },
                onIrdb = { screen = Screen.Irdb },
                onBack = { screen = Screen.Home },
            )
            is Screen.Irdb -> IrdbScreen(
                irdb = irdb,
                onPicked = { device ->
                    library = Library.load(context)
                    screen = Screen.Remote(device)
                },
                onMessage = { message = it },
                onBack = { screen = Screen.Tools },
            )
            is Screen.Packs -> PacksScreen(
                devices = devices,
                tvDevice = tvDevice,
                stbDevice = stbDevice,
                onOpen = { screen = Screen.Remote(it) },
                onBack = { screen = Screen.Tools },
            )
            is Screen.Remote -> {
                val target = Target.forDevice(s.device)
                val other = if (target == Target.STB) tvDevice else stbDevice
                RemoteScreen(
                    device = s.device,
                    target = target,
                    otherDevice = other,
                    onSwitch = if (other != null) ({ screen = Screen.Remote(other) }) else null,
                    transmitter = transmitter,
                    store = store,
                    snackbarHostState = snackbarHostState,
                    onMessage = { message = it },
                    onVerify = { screen = Screen.Verify(s.device) },
                    onSaveMacro = { saveMacro(it) },
                    atv = atvClient,
                    onAtv = { atvClient = it },
                    onTools = { screen = Screen.Tools },
                    onBack = { screen = Screen.Home },
                )
            }
            is Screen.Wizard -> WizardScreen(
                target = s.target,
                devices = library,
                transmitter = transmitter,
                snackbarHostState = snackbarHostState,
                onMessage = { message = it },
                onPicked = { device ->
                    store.saveActivePack(s.target.key, device.id)
                    if (s.target == Target.TV) tvPackId = device.id else stbPackId = device.id
                    screen = Screen.Remote(device)
                },
                onBack = { screen = Screen.Home },
            )
            is Screen.Verify -> VerifyScreen(
                device = s.device,
                transmitter = transmitter,
                store = store,
                snackbarHostState = snackbarHostState,
                onMessage = { message = it },
                onDone = { screen = Screen.Remote(s.device) },
            )
            is Screen.Fuzzer -> FuzzerScreen(
                transmitter = transmitter,
                store = store,
                snackbarHostState = snackbarHostState,
                onMessage = { message = it },
                onSaved = { discovered = store.loadDiscovered() },
                onBack = { screen = Screen.Home },
            )
            is Screen.EmitterCheck -> EmitterCheckScreen(
                transmitter = transmitter,
                snackbarHostState = snackbarHostState,
                onMessage = { message = it },
                onBack = { screen = Screen.Home },
            )
            is Screen.ImportExport -> ImportExportScreen(
                transmitter = transmitter,
                store = store,
                activeDevices = listOfNotNull(tvDevice, stbDevice).distinctBy { it.id },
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
                                Text(
                                    UpdateChecker.plainNotes(info.notes).take(1200),
                                    style = MaterialTheme.typography.bodySmall,
                                )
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
                            // The DownloadManager broadcast can be missed, so also watch
                            // the download while the app is open.
                            scope.launch {
                                while (AppUpdater.downloadInProgress(context)) delay(1500)
                                AppUpdater.resumePending(context)
                            }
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
    hasEmitter: Boolean,
    tvDevice: IrDevice?,
    stbDevice: IrDevice?,
    macros: List<Macro>,
    snackbarHostState: SnackbarHostState,
    onOpenTarget: (Target) -> Unit,
    onFindTarget: (Target) -> Unit,
    onRunMacro: (Macro) -> Unit,
    onDeleteMacro: (String) -> Unit,
    onTools: () -> Unit,
    onCheckUpdates: () -> Unit,
    onSettings: () -> Unit,
) {
    var showScenes by remember { mutableStateOf(false) }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "OmniRemote",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Your TV and cable box, one remote",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomeIconButton(Icons.Filled.Refresh, "Check for updates", onCheckUpdates)
                    HomeIconButton(Icons.Filled.Settings, "Settings", onSettings)
                }
            }
            Spacer(Modifier.height(2.dp))

            if (!hasEmitter) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF241B10),
                    border = BorderStroke(1.dp, Color(0xFF4A3418)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFF3A2A16), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color(0xFFFFC46B),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text("No IR blaster on this phone", fontWeight = FontWeight.SemiBold)
                            Text(
                                "IR buttons need one. Wi-Fi control still works on the TV.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            RemoteCard(Target.TV, tvDevice, { onOpenTarget(Target.TV) }, { onFindTarget(Target.TV) })
            RemoteCard(Target.STB, stbDevice, { onOpenTarget(Target.STB) }, { onFindTarget(Target.STB) })

            if (macros.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Scenes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { showScenes = true }) { Text("Edit") }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    macros.forEach { m ->
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF141922),
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onRunMacro(m) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = AccentBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(m.name, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CardColor,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onTools() },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFF1A2230), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Tune,
                            contentDescription = null,
                            tint = Color(0xFFB9C6DA),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Setup & tools",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Find codes, check IR, more packs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                "Point the top edge of the phone at your device, just like the real remote.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 12.dp),
            )
        }
    }

    if (showScenes) {
        AlertDialog(
            onDismissRequest = { showScenes = false },
            title = { Text("Scenes") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (macros.isEmpty()) {
                        Text("No scenes yet. Record one from a remote: open it, tap the menu and choose Record a scene.")
                    }
                    macros.forEach { m ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(m.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${m.steps.size} button(s)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = { onDeleteMacro(m.id) }) { Text("Delete") }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showScenes = false }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun HomeIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color(0xFF141922))
            .border(1.dp, CardBorder, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun RemoteCard(
    target: Target,
    device: IrDevice?,
    onOpen: () -> Unit,
    onFind: () -> Unit,
) {
    val ready = device != null
    val accent = if (target == Target.TV) AccentBlue else AccentViolet
    val icon = if (target == Target.TV) Icons.Filled.Tv else Icons.AutoMirrored.Filled.Dvr
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = CardColor,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { if (ready) onOpen() else onFind() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.45f))),
                            RoundedCornerShape(18.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = Color(0xFF0A0F18),
                        modifier = Modifier.size(30.dp),
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        target.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        target.model,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .background(if (ready) SuccessGreen else Color(0xFF66748C), CircleShape),
                        )
                        Text(
                            if (ready && device != null) "Ready · ${device.keys.size} buttons"
                            else "Tap to set it up",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (ready) MaterialTheme.colorScheme.onSurfaceVariant else accent,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFF1A202B), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (ready) Icons.Filled.ChevronRight else Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            if (ready) {
                Text(
                    "Buttons not working? Find the code again",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    modifier = Modifier
                        .padding(start = 86.dp, end = 16.dp, bottom = 10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onFind() }
                        .padding(vertical = 4.dp),
                )
            }
        }
    }
}

private data class ToolTileData(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val tint: Color,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolsScreen(
    hasEmitter: Boolean,
    onFindTarget: (Target) -> Unit,
    onFuzzer: () -> Unit,
    onEmitterCheck: () -> Unit,
    onImportExport: () -> Unit,
    onPacks: () -> Unit,
    onIrdb: () -> Unit,
    onBack: () -> Unit,
) {
    val tools = listOf(
        ToolTileData(
            Icons.Filled.Tv, "Find TV code",
            "Try codes until the TV reacts", AccentBlue,
        ) { onFindTarget(Target.TV) },
        ToolTileData(
            Icons.AutoMirrored.Filled.Dvr, "Find cable-box code",
            "For the Videocon d2h box", AccentViolet,
        ) { onFindTarget(Target.STB) },
        ToolTileData(
            Icons.Filled.Tune, "Try codes one by one",
            "Advanced: sweep every code", Color(0xFF2BA7F0), onFuzzer,
        ),
        ToolTileData(
            Icons.Filled.Sensors, "Check IR blaster",
            if (hasEmitter) "See it through a phone camera" else "This phone reports no IR",
            Color(0xFFFFB86B), onEmitterCheck,
        ),
        ToolTileData(
            Icons.Filled.SwapVert, "Add or share codes",
            "Paste a code or export yours", SuccessGreen, onImportExport,
        ),
        ToolTileData(
            Icons.Filled.CloudDownload, "Get more buttons",
            "Search the online IR database", AccentBlue, onIrdb,
        ),
        ToolTileData(
            Icons.Filled.Inventory2, "All code packs",
            "Browse every bundled set", AccentViolet, onPacks,
        ),
    )
    Scaffold(
        snackbarHost = {},
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Setup & tools", fontWeight = FontWeight.Bold) },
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
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(
                items = tools,
                span = { i, _ ->
                    if (i == tools.lastIndex && tools.size % 2 == 1) GridItemSpan(maxLineSpan)
                    else GridItemSpan(1)
                },
            ) { i, tool ->
                ToolTile(tool, wide = i == tools.lastIndex && tools.size % 2 == 1)
            }
        }
    }
}

@Composable
private fun ToolTile(tool: ToolTileData, wide: Boolean = false) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (wide) 92.dp else 132.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable { tool.onClick() },
        shape = RoundedCornerShape(22.dp),
        color = CardColor,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        if (wide) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ToolIconBadge(tool)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        tool.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                    Text(
                        tool.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ToolIconBadge(tool)
                Spacer(Modifier.height(4.dp))
                Text(
                    tool.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    tool.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun ToolIconBadge(tool: ToolTileData) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .background(tool.tint.copy(alpha = 0.15f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            tool.icon,
            contentDescription = null,
            tint = tool.tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PacksScreen(
    devices: List<IrDevice>,
    tvDevice: IrDevice?,
    stbDevice: IrDevice?,
    onOpen: (IrDevice) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        snackbarHost = {},
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Code packs") },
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
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
        ) {
            items(devices.size) { i ->
                val d = devices[i]
                val inUse = d.id == tvDevice?.id || d.id == stbDevice?.id
                DeviceCard(d, active = inUse) { onOpen(d) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IrdbScreen(
    irdb: Irdb,
    onPicked: (IrDevice) -> Unit,
    onMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf<String?>(null) }

    val results = remember(query, category) { irdb.search(query, category) }

    fun download(entry: IrdbEntry) {
        if (busy != null) return
        busy = entry.id
        scope.launch {
            val text = withContext(Dispatchers.IO) { irdb.fetch(entry) }
            if (text == null) {
                busy = null
                onMessage("Download failed. Check your internet connection.")
                return@launch
            }
            val keys = FlipperIrParser.parse(text)
            if (keys.isEmpty()) {
                busy = null
                onMessage("That file has no usable buttons.")
                return@launch
            }
            Library.saveDownloaded(context, entry.id, text)
            busy = null
            onPicked(
                IrDevice(
                    id = entry.id,
                    name = entry.title,
                    category = if (entry.category == "TV") "TV" else "Set-top box",
                    keys = keys,
                ),
            )
        }
    }

    Scaffold(
        snackbarHost = {},
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Get more buttons") },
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
            modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search brand or model") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = category == null,
                    onClick = { category = null },
                    label = { Text("All") },
                )
                irdb.categories().forEach { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = if (category == c) null else c },
                        label = { Text(c) },
                    )
                }
            }
            Text(
                "${results.size} remotes · codes from Flipper-IRDB (open source)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 10.dp),
            ) {
                items(results.size) { i ->
                    val e = results[i]
                    val isTv = e.category == "TV"
                    val accent = if (isTv) AccentBlue else AccentViolet
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { download(e) },
                        shape = RoundedCornerShape(20.dp),
                        color = CardColor,
                        border = BorderStroke(1.dp, CardBorder),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(accent.copy(alpha = 0.14f), RoundedCornerShape(13.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    if (isTv) Icons.Filled.Tv else Icons.AutoMirrored.Filled.Dvr,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(e.title, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(
                                    e.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (busy == e.id) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(Color(0xFF1A202B), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Filled.CloudDownload,
                                        contentDescription = "Download",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceCard(device: IrDevice, active: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (active) Color(0xFF0F231A) else CardColor,
        border = BorderStroke(1.dp, if (active) Color(0xFF2A5A40) else CardBorder),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (active) Color(0xFF173A28) else Color(0xFF1A202B),
                        RoundedCornerShape(13.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (device.category == "TV") Icons.Filled.Tv else Icons.AutoMirrored.Filled.Dvr,
                    contentDescription = null,
                    tint = if (active) Color(0xFF7EE2A8) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(device.name, fontWeight = FontWeight.SemiBold)
                    if (active) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "IN USE",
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
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RemoteScreen(
    device: IrDevice,
    target: Target,
    otherDevice: IrDevice?,
    onSwitch: (() -> Unit)?,
    transmitter: IrTransmitter,
    store: RemoteStore,
    snackbarHostState: SnackbarHostState,
    onMessage: (String) -> Unit,
    onVerify: () -> Unit,
    onSaveMacro: (Macro) -> Unit,
    atv: AtvRemoteClient?,
    onAtv: (AtvRemoteClient?) -> Unit,
    onTools: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dead = remember(device.id) { store.loadDeadKeys(device.id) }
    val view = LocalView.current
    // Keep the screen on while the remote is open so it does not lock mid-channel-change.
    DisposableEffect(Unit) {
        val previous = view.keepScreenOn
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = previous }
    }

    val tvForPunch = if (target == Target.STB) otherDevice else null
    var punchThrough by remember(device.id) { mutableStateOf(tvForPunch != null) }
    var menuOpen by remember { mutableStateOf(false) }
    var showKeyboard by remember { mutableStateOf(false) }
    var showMore by remember { mutableStateOf(false) }
    var recording by remember { mutableStateOf(false) }
    var recorded by remember { mutableStateOf(emptyList<MacroStep>()) }
    var lastStepAt by remember { mutableStateOf(0L) }
    var showSaveScene by remember { mutableStateOf(false) }
    var sceneName by remember { mutableStateOf("") }
    var showWake by remember { mutableStateOf(false) }
    var macText by remember { mutableStateOf("") }
    var showConnect by remember { mutableStateOf(false) }
    var hostText by remember { mutableStateOf("") }
    var pinText by remember { mutableStateOf("") }
    var pairSession by remember { mutableStateOf<PairingSession?>(null) }
    var connectBusy by remember { mutableStateOf(false) }

    /** Sends a key, routing VOL/MUTE to the TV when punch-through is on. */
    val sendKey: (IrKey, Boolean, Boolean) -> Unit = { key, repeat, announce ->
        val canonical = canonicalKey(key.label)
        val tvKey = if (punchThrough && tvForPunch != null && canonical in VOLUME_KEYS) {
            tvForPunch.keys.firstOrNull { canonicalKey(it.label) == canonical }
        } else {
            null
        }
        val actual = tvKey ?: key
        val wifiCode = if (atv?.ready == true) AtvKeys.codeFor(canonical) else null
        val ok = if (wifiCode != null) {
            atv?.sendKey(wifiCode) == true
        } else if (repeat) {
            transmitter.sendRepeat(
                actual.protocol, actual.address, actual.command, actual.subdevice,
                actual.rawFrequency, actual.rawPattern,
            )
        } else {
            transmitter.send(
                actual.protocol, actual.address, actual.command, actual.subdevice,
                actual.rawFrequency, actual.rawPattern,
            )
        }
        if (announce && !ok) onMessage("This phone can't send infrared")
        if (recording && ok) {
            val now = System.currentTimeMillis()
            val gap = if (lastStepAt == 0L) 600L else (now - lastStepAt).coerceIn(250L, 4000L)
            recorded = recorded + MacroStep(device.id, key.label, gap)
            lastStepAt = now
        }
    }

    val byCanon = remember(device) { device.keys.associateBy { canonicalKey(it.label) } }
    fun keyOf(vararg names: String): IrKey? = names.firstNotNullOfOrNull { byCanon[it] }

    fun sendCanonical(canonical: String, announce: Boolean = true): Boolean {
        val key = byCanon[canonical] ?: return false
        sendKey(key, false, announce)
        return true
    }

    val power = keyOf("POWER")
    val up = keyOf("UP")
    val down = keyOf("DOWN")
    val left = keyOf("LEFT")
    val right = keyOf("RIGHT")
    val ok = keyOf("OK")
    val volUp = keyOf("VOL+")
    val volDown = keyOf("VOL-")
    val chUp = keyOf("CH+")
    val chDown = keyOf("CH-")
    // Digits are reachable through the keyboard button, so they never clutter "More buttons".
    val numbers = (0..9).mapNotNull { n -> byCanon[n.toString()] }

    // The six most useful buttons, in order: Back, Home, Keyboard, Mute, Menu, HDMI. When the
    // pack lacks one, the slot falls back to another useful key so the face never has holes.
    val clusterTaken = mutableSetOf<String>()
    fun take(vararg names: String): IrKey? {
        val k = names.firstNotNullOfOrNull { byCanon[it] } ?: return null
        return if (clusterTaken.add(RemoteStore.keyId(k))) k else null
    }
    val backKey = take("BACK")
    val homeKey = take("HOME")
    val muteKey = take("MUTE")
    val menuKey = take("MENU")
    val hdmiKey = take("INPUT", "SOURCE", "HDMI")

    val usedIds = buildSet {
        listOfNotNull(power, up, down, left, right, ok, volUp, volDown, chUp, chDown)
            .forEach { add(RemoteStore.keyId(it)) }
        numbers.forEach { add(RemoteStore.keyId(it)) }
        clusterTaken.forEach { add(it) }
    }
    val fallbackPool = listOfNotNull(
        byCanon["INFO"], byCanon["LAST"], byCanon["GUIDE"], byCanon["SEARCH"], byCanon["SETTINGS"],
        byCanon["PLAYPAUSE"], byCanon["STOP"], byCanon["PREV"], byCanon["NEXT"],
    )
        .distinctBy { RemoteStore.keyId(it) }
        .filter { RemoteStore.keyId(it) !in usedIds }
        .toMutableList()
    fun nextFallback(): IrKey? = fallbackPool.removeFirstOrNull()?.also { clusterTaken.add(RemoteStore.keyId(it)) }

    val muteSlot: IrKey? = muteKey ?: nextFallback()
    val menuSlot: IrKey? = menuKey ?: nextFallback()
    val hdmiSlot: IrKey? = hdmiKey ?: nextFallback()

    // Home: the real HOME code, else over Wi-Fi, else the closest IR key (Menu).
    val homeTap: () -> Unit = {
        when {
            homeKey != null -> sendKey(homeKey, false, true)
            atv?.ready == true -> atv?.sendKey(AtvKeys.codeFor("HOME") ?: 3)
            menuKey != null -> {
                sendKey(menuKey, false, true)
                onMessage("This pack has no Home code - sent Menu")
            }
            else -> onMessage("This remote has no Home button")
        }
    }
    val homeEnabled = homeKey != null || menuKey != null || atv?.ready == true

    val others = device.keys
        .filter { RemoteStore.keyId(it) !in usedIds }
        .map { it to displayLabel(it.label) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color(0xFF050607),
        topBar = {
            TopAppBar(
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF11151D))
                                .border(1.dp, CardBorder, RoundedCornerShape(50))
                                .clickable { menuOpen = true }
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .background(
                                        if (atv?.ready == true) SuccessGreen else AccentBlue,
                                        CircleShape,
                                    ),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    target.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    lineHeight = 16.sp,
                                    maxLines = 1,
                                )
                                Text(
                                    if (atv?.ready == true) "Wi-Fi remote" else target.model,
                                    fontSize = 9.5.sp,
                                    lineHeight = 11.sp,
                                    color = if (atv?.ready == true) SuccessGreen
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            Icon(
                                Icons.Filled.ArrowDropDown,
                                contentDescription = "Remote options",
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Back to remotes") },
                                onClick = { menuOpen = false; onBack() },
                            )
                            if (onSwitch != null && otherDevice != null) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "Switch to " +
                                                if (Target.forDevice(otherDevice) == Target.TV) "TV" else "cable box",
                                        )
                                    },
                                    onClick = { menuOpen = false; onSwitch() },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Check buttons") },
                                onClick = { menuOpen = false; onVerify() },
                            )
                            DropdownMenuItem(
                                text = { Text("More buttons") },
                                onClick = { menuOpen = false; showMore = true },
                            )
                            DropdownMenuItem(
                                text = { Text(if (recording) "Recording…" else "Record a scene") },
                                onClick = {
                                    menuOpen = false
                                    recorded = emptyList()
                                    lastStepAt = 0L
                                    recording = true
                                },
                            )
                            if (target == Target.TV) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (atv?.ready == true) "Wi-Fi remote connected"
                                            else "Connect to TV over Wi-Fi",
                                        )
                                    },
                                    onClick = {
                                        menuOpen = false
                                        hostText = store.tvHost
                                        showConnect = true
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Wake TV over Wi-Fi") },
                                    onClick = {
                                        menuOpen = false
                                        macText = store.tvMac
                                        showWake = true
                                    },
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onTools) {
                        Icon(
                            Icons.Filled.Settings,
                            contentDescription = "Setup and tools",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { power?.let { sendKey(it, false, true) } },
                        enabled = power != null,
                    ) {
                        Icon(
                            Icons.Filled.PowerSettingsNew,
                            contentDescription = "Power",
                            tint = if (power != null) Color(0xFF35D07F)
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF050607),
                ),
            )
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (target == Target.STB && tvForPunch != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = punchThrough,
                        onClick = { punchThrough = !punchThrough },
                        label = {
                            Text(
                                if (punchThrough) "VOL / MUTE → TV (${tvForPunch.name})"
                                else "VOL / MUTE → d2h box",
                            )
                        },
                    )
                }
            }
            if (recording) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Recording ${recorded.size} step(s)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = {
                            if (recorded.isEmpty()) {
                                recording = false
                                onMessage("Tap a few buttons first")
                            } else {
                                sceneName = "Scene"
                                showSaveScene = true
                            }
                        },
                    ) { Text("Save") }
                    TextButton(onClick = { recording = false; recorded = emptyList() }) {
                        Text("Cancel")
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // One open remote face on a near-black surface. In portrait the pad sits above
                // the rockers; in landscape the pad and the button cluster sit side by side.
                val landscape =
                    LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
                val pad: @Composable () -> Unit = {
                    AtvDPad(
                        up = up,
                        down = down,
                        left = left,
                        right = right,
                        ok = ok,
                    ) { k, r -> sendKey(k, r, false) }
                }
                val cluster: @Composable () -> Unit = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(176.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Rocker("VOL", volUp, volDown, Modifier.weight(0.62f).fillMaxHeight()) { k, r ->
                            sendKey(k, r, false)
                        }
                        Column(
                            modifier = Modifier.weight(2.1f).fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RemoteAction(
                                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                                    label = "Back",
                                    enabled = backKey != null,
                                    modifier = Modifier.weight(1f),
                                ) { backKey?.let { sendKey(it, false, true) } }
                                RemoteAction(
                                    icon = Icons.Filled.Home,
                                    label = "Home",
                                    enabled = homeEnabled,
                                    accent = homeKey != null,
                                    modifier = Modifier.weight(1f),
                                ) { homeTap() }
                                RemoteAction(
                                    icon = Icons.Filled.Keyboard,
                                    label = "123",
                                    modifier = Modifier.weight(1f),
                                ) {
                                    showKeyboard = true
                                }
                            }
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (muteSlot != null) {
                                    RemoteAction(
                                        icon = keyIcon(canonicalKey(muteSlot.label)),
                                        label = displayLabel(muteSlot.label),
                                        tint = Color(0xFFFFC76A),
                                        modifier = Modifier.weight(1f),
                                    ) { sendKey(muteSlot, false, true) }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                                if (menuSlot != null) {
                                    RemoteAction(
                                        icon = keyIcon(canonicalKey(menuSlot.label)),
                                        label = displayLabel(menuSlot.label),
                                        modifier = Modifier.weight(1f),
                                    ) { sendKey(menuSlot, false, true) }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                                if (hdmiSlot != null) {
                                    RemoteAction(
                                        icon = Icons.Filled.Tv,
                                        label = if (canonicalKey(hdmiSlot.label) == "INPUT") "HDMI"
                                        else displayLabel(hdmiSlot.label),
                                        modifier = Modifier.weight(1f),
                                    ) { sendKey(hdmiSlot, false, true) }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        Rocker("CH", chUp, chDown, Modifier.weight(0.62f).fillMaxHeight()) { k, r ->
                            sendKey(k, r, false)
                        }
                    }
                }

                if (landscape) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) { pad() }
                        Column(
                            modifier = Modifier.weight(1.2f),
                            verticalArrangement = Arrangement.Center,
                        ) { cluster() }
                    }
                } else {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) { pad() }
                    cluster()
                }

                Text(
                    "Hold a button to keep pressing it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 14.dp),
                )
            }
        }
    }

    if (showKeyboard) {
        var typed by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showKeyboard = false },
            title = { Text("Type a number") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Digits are sent to the device as you type. This code pack has no letter keys.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = typed,
                        onValueChange = { new ->
                            val added = new.drop(typed.length)
                            typed = new.filter { it.isDigit() }
                            added.filter { it.isDigit() }.forEach { ch ->
                                byCanon[ch.toString()]?.let { k -> sendKey(k, false, false) }
                            }
                        },
                        label = { Text("Number") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showKeyboard = false }) { Text("Done") }
            },
        )
    }

    if (showMore) {
        AlertDialog(
            onDismissRequest = { showMore = false },
            title = { Text("More buttons") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (others.isEmpty()) {
                        Text("Every button of this pack is already on the remote.")
                    } else {
                        KeyGrid(others, dead) { k, r, a -> sendKey(k, r, a) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMore = false }) { Text("Close") }
            },
        )
    }

    if (showSaveScene) {
        AlertDialog(
            onDismissRequest = { showSaveScene = false },
            title = { Text("Name this scene") },
            text = {
                OutlinedTextField(
                    value = sceneName,
                    onValueChange = { sceneName = it },
                    label = { Text("Scene name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = sceneName.trim().ifBlank { "Scene" }
                    onSaveMacro(Macro(System.currentTimeMillis().toString(), name, recorded))
                    showSaveScene = false
                    recording = false
                    recorded = emptyList()
                    onMessage("Saved scene \"$name\"")
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveScene = false }) { Text("Cancel") }
            },
        )
    }

    if (showWake) {
        AlertDialog(
            onDismissRequest = { showWake = false },
            title = { Text("Wake TV") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Sends a Wake-on-LAN packet over Wi-Fi. Enter the TV's MAC address " +
                            "(shown in the TV's network settings). The TV must be on the same network.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = macText,
                        onValueChange = { macText = it },
                        label = { Text("MAC address") },
                        placeholder = { Text("AA:BB:CC:DD:EE:FF") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val mac = macText.trim()
                    store.tvMac = mac
                    showWake = false
                    onMessage(
                        if (WakeOnLan.send(mac)) "Wake packet sent"
                        else "Enter a valid MAC address",
                    )
                }) { Text("Wake") }
            },
            dismissButton = {
                TextButton(onClick = { showWake = false }) { Text("Cancel") }
            },
        )
    }

    if (showConnect) {
        val connected = atv?.ready == true
        AlertDialog(
            onDismissRequest = { if (!connectBusy) showConnect = false },
            title = { Text(if (connected) "Wi-Fi remote" else "Connect to TV") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when {
                        connected -> Text(
                            "Keys are going to the TV over Wi-Fi (IP ${store.tvHost}). " +
                                "IR is still used for anything Wi-Fi can't send.",
                        )
                        pairSession != null -> {
                            Text("Enter the 6-digit code shown on the TV.")
                            OutlinedTextField(
                                value = pinText,
                                onValueChange = { pinText = it },
                                label = { Text("Code from TV") },
                                singleLine = true,
                            )
                        }
                        else -> {
                            Text(
                                "Type the TV's IP address (TV Settings → Network). " +
                                    "The phone and TV must be on the same Wi-Fi.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            OutlinedTextField(
                                value = hostText,
                                onValueChange = { hostText = it },
                                label = { Text("TV IP address") },
                                placeholder = { Text("192.168.1.20") },
                                singleLine = true,
                            )
                        }
                    }
                    if (connectBusy) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("Working…", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !connectBusy,
                    onClick = {
                        if (connected) {
                            atv?.close()
                            onAtv(null)
                            showConnect = false
                        } else if (pairSession == null) {
                            val host = hostText.trim()
                            if (host.isNotEmpty()) {
                                connectBusy = true
                                scope.launch {
                                    val session = PairingSession(context, host)
                                    val ok = withContext(Dispatchers.IO) { session.start() }
                                    connectBusy = false
                                    if (ok) {
                                        store.tvHost = host
                                        pairSession = session
                                    } else {
                                        session.close()
                                        onMessage("Could not reach the TV. Check the IP address.")
                                    }
                                }
                            }
                        } else {
                            val session = pairSession
                            if (session != null) {
                                connectBusy = true
                                scope.launch {
                                    val paired = withContext(Dispatchers.IO) { session.finish(pinText) }
                                    if (!paired) {
                                        connectBusy = false
                                        onMessage("That code didn't match. Try again.")
                                    } else {
                                        val client = AtvRemoteClient(context, store.tvHost)
                                        val opened = withContext(Dispatchers.IO) { client.connect() }
                                        connectBusy = false
                                        if (opened) {
                                            onAtv(client)
                                            pairSession = null
                                            showConnect = false
                                            onMessage("Wi-Fi remote connected. Accept the prompt on the TV if it asks.")
                                        } else {
                                            onMessage("Paired, but the TV did not open the remote. Is it on?")
                                        }
                                    }
                                }
                            }
                        }
                    },
                ) {
                    Text(
                        when {
                            connected -> "Disconnect"
                            pairSession != null -> "Connect"
                            else -> "Pair"
                        },
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { if (!connectBusy) showConnect = false }) { Text("Close") }
            },
        )
    }
}

/** Lays keys out three per row, like a keypad. */
@Composable
private fun KeyGrid(
    keys: List<Pair<IrKey, String>>,
    dead: Set<String>,
    send: (IrKey, Boolean, Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        keys.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { (k, label) ->
                    Box(Modifier.weight(1f)) {
                        RemoteKey(
                            label = label,
                            dimmed = RemoteStore.keyId(k) in dead,
                            onSend = { r, a -> send(k, r, a) },
                        )
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Plain-language name for a key label. */
private fun displayLabel(label: String): String = when (canonicalKey(label)) {
    "VOL+" -> "Vol +"
    "VOL-" -> "Vol −"
    "CH+" -> "Ch +"
    "CH-" -> "Ch −"
    "MUTE" -> "Mute"
    "POWER" -> "Power"
    "BACK" -> "Back"
    "HOME" -> "Home"
    "MENU" -> "Menu"
    "UP" -> "Up"
    "DOWN" -> "Down"
    "LEFT" -> "Left"
    "RIGHT" -> "Right"
    "OK" -> "OK"
    "INPUT" -> "Input"
    "INFO" -> "Info"
    "SETTINGS" -> "Settings"
    "GUIDE" -> "Guide"
    "LAST" -> "Last"
    "EXIT" -> "Exit"
    "PLAYPAUSE", "PLAY", "PAUSE" -> "Play"
    "STOP" -> "Stop"
    "PREV" -> "Prev"
    "NEXT" -> "Next"
    "REWIND" -> "Rew"
    "FORWARD" -> "Fwd"
    "UNKNOWN" -> "Other key"
    else -> label
}

/** Icon that matches a key's function. */
private fun keyIcon(canonical: String): ImageVector = when (canonical) {
    "MUTE" -> Icons.Filled.VolumeOff
    "MENU" -> Icons.Filled.Menu
    "HOME" -> Icons.Filled.Home
    "BACK" -> Icons.AutoMirrored.Filled.ArrowBack
    "INPUT" -> Icons.Filled.Tv
    "INFO" -> Icons.Filled.Info
    "LAST" -> Icons.Filled.SkipPrevious
    "SEARCH" -> Icons.Filled.Search
    "SETTINGS" -> Icons.Filled.Settings
    "PLAYPAUSE" -> Icons.Filled.PlayArrow
    else -> Icons.Filled.Apps
}

/** Big circular D-pad: tap a direction to send it, hold to repeat, or swipe from anywhere on it. */
@Composable
private fun AtvDPad(
    up: IrKey?,
    down: IrKey?,
    left: IrKey?,
    right: IrKey?,
    ok: IrKey?,
    onSend: (IrKey, Boolean) -> Unit,
) {
    var held by remember { mutableStateOf<IrKey?>(null) }
    LaunchedEffect(held) {
        val k = held ?: return@LaunchedEffect
        onSend(k, false)
        delay(450)
        while (isActive) {
            onSend(k, true)
            delay(110)
        }
    }
    BoxWithConstraints(
        Modifier
            .fillMaxWidth(0.86f)
            .aspectRatio(1f)
            .pointerInput(up, down, left, right, ok) {
                val slop = 18.dp.toPx()
                awaitEachGesture {
                    val first = awaitFirstDown()
                    val center = Offset(size.width / 2f, size.height / 2f)
                    fun keyAt(p: Offset): IrKey? {
                        val delta = p - center
                        if (delta.getDistance() < minOf(size.width, size.height) * 0.19f) return ok
                        return when {
                            abs(delta.y) >= abs(delta.x) -> if (delta.y < 0) up else down
                            else -> if (delta.x < 0) left else right
                        }
                    }
                    fun directionOf(delta: Offset): IrKey? = when {
                        abs(delta.y) >= abs(delta.x) -> if (delta.y < 0) up else down
                        else -> if (delta.x < 0) left else right
                    }

                    var key = keyAt(first.position)
                    held = key
                    var anchor = first.position
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == first.id } ?: break
                        if (!change.pressed) break
                        val delta = change.position - anchor
                        if (delta.getDistance() > slop) {
                            val dir = directionOf(delta)
                            if (dir != null && dir !== key) {
                                key = dir
                                held = dir
                                anchor = change.position
                            }
                        }
                        change.consume()
                    }
                    held = null
                }
            },
    ) {
        val d = maxWidth
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 2.dp.toPx()
            // Slightly lighter disc than the screen so the pad reads as a raised wheel.
            drawCircle(
                color = Color(0xFF10141B),
                radius = size.minDimension / 2 - stroke,
            )
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(Color(0xFF8B5CF6), Color(0xFF2BA7F0), Color(0xFF8B5CF6)),
                ),
                radius = size.minDimension / 2 - stroke,
                style = Stroke(stroke),
            )
            // Filled OK disc with the same gradient ring.
            drawCircle(
                color = Color(0xFF18202E),
                radius = size.minDimension * 0.185f,
            )
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(Color(0xFF8B5CF6), Color(0xFF2BA7F0)),
                ),
                radius = size.minDimension * 0.185f,
                style = Stroke(stroke),
            )
        }
        DPadArrow(Icons.Filled.KeyboardArrowUp, "Up", up, Modifier.align(Alignment.TopCenter).padding(top = d * 0.075f))
        DPadArrow(Icons.Filled.KeyboardArrowDown, "Down", down, Modifier.align(Alignment.BottomCenter).padding(bottom = d * 0.075f))
        DPadArrow(Icons.Filled.KeyboardArrowLeft, "Left", left, Modifier.align(Alignment.CenterStart).padding(start = d * 0.04f))
        DPadArrow(Icons.Filled.KeyboardArrowRight, "Right", right, Modifier.align(Alignment.CenterEnd).padding(end = d * 0.04f))
        if (ok != null) {
            Box(Modifier.align(Alignment.Center).size(d * 0.37f), contentAlignment = Alignment.Center) {
                Text(
                    "OK",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = Color(0xFFF2F5FA),
                )
            }
        }
    }
}

@Composable
private fun DPadArrow(
    icon: ImageVector,
    description: String,
    key: IrKey?,
    modifier: Modifier = Modifier,
) {
    if (key == null) return
    Box(modifier = modifier.size(64.dp), contentAlignment = Alignment.Center) {
        Icon(
            icon,
            contentDescription = description,
            modifier = Modifier.size(38.dp),
            tint = Color(0xFFE8EEF7),
        )
    }
}

/** Press-and-hold container: fires once, then repeats until release. */
@Composable
private fun HoldBox(
    modifier: Modifier = Modifier,
    onSend: (repeat: Boolean) -> Unit,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val job = scope.launch {
                        onSend(false)
                        delay(450)
                        var repeats = 0
                        while (isActive && repeats < 60) {
                            onSend(true)
                            repeats++
                            delay(110)
                        }
                    }
                    tryAwaitRelease()
                    job.cancel()
                },
            )
        },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** Tall pill rocker with + on top and − at the bottom. */
@Composable
private fun Rocker(
    title: String,
    up: IrKey?,
    down: IrKey?,
    modifier: Modifier = Modifier,
    onSend: (IrKey, Boolean) -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color(0xFF171B22),
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (up != null) {
                HoldBox(Modifier.weight(1f).fillMaxWidth(), onSend = { r -> onSend(up, r) }) {
                    Text("+", fontSize = 24.sp, color = Color(0xFFE8EEF7))
                }
            }
            Text(
                title,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFC7D2E0),
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
            )
            if (down != null) {
                HoldBox(Modifier.weight(1f).fillMaxWidth(), onSend = { r -> onSend(down, r) }) {
                    Text("−", fontSize = 24.sp, color = Color(0xFFE8EEF7))
                }
            }
        }
    }
}

@Composable
private fun CircleAction(
    icon: ImageVector,
    description: String,
    size: Dp = 50.dp,
    container: Color = Color(0xFF1B1F27),
    tint: Color = Color(0xFFE8EEF7),
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.size(size).clickable { onClick() },
        shape = CircleShape,
        color = container,
        contentColor = tint,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(icon, contentDescription = description, modifier = Modifier.size(24.dp))
        }
    }
}

/** A labelled remote action button: icon on top, small name below. */
@Composable
private fun RemoteAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Boolean = false,
    tint: Color = Color(0xFFE8EEF7),
    onClick: () -> Unit,
) {
    val container = when {
        !enabled -> Color(0xFF14171D)
        accent -> Color(0xFF1A2638)
        else -> Color(0xFF1B1F27)
    }
    val content = if (enabled) tint else Color(0xFF5A6472)
    Surface(
        modifier = modifier
            .height(72.dp)
            .alpha(if (enabled) 1f else 0.55f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled) { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = container,
        border = BorderStroke(1.dp, if (accent && enabled) Color(0xFF2E4A72) else CardBorder),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = content, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                color = content,
                fontSize = 10.sp,
                lineHeight = 11.sp,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private val VOLUME_KEYS = setOf("VOL+", "VOL-", "MUTE")

/** Maps label variants (VOL+, VOL_UP, VOLUME UP, CHANNELDOWN, …) to one canonical key name. */
private fun canonicalKey(label: String): String {
    // Keep "-" so "VOL-" and "CH-" stay distinct from the "+" keys.
    val s = label.uppercase().replace(Regex("[\\s_\\.]+"), "")
    val mapped = when {
        s.startsWith("VOLUME") -> s.replaceFirst("VOLUME", "VOL")
        s.startsWith("CHANNEL") -> s.replaceFirst("CHANNEL", "CH")
        else -> s
    }
    return when (mapped) {
        "VOLUP", "VOL+" -> "VOL+"
        "VOLDOWN", "VOLDN", "VOL-" -> "VOL-"
        "CHUP", "CH+" -> "CH+"
        "CHDOWN", "CHDN", "CH-" -> "CH-"
        else -> when (mapped.replace("-", "")) {
            "PWR", "ONOFF", "STANDBY" -> "POWER"
            "ENTER", "SELECT", "DPADCENTER", "DPADOK" -> "OK"
            "RETURN", "EXIT" -> "BACK"
            "SOURCE", "INPUT", "TVAV", "AV" -> "INPUT"
            "DISPLAY", "OSD" -> "INFO"
            "RECALL", "LASTCH", "CHRECALL", "PRECH" -> "LAST"
            "SETUP" -> "SETTINGS"
            "EPG" -> "GUIDE"
            "REW", "REWIND" -> "REWIND"
            "FF", "FFWD", "FASTFORWARD" -> "FORWARD"
            else -> mapped
        }
    }
}

/**
 * A remote key that fires once on tap and keeps repeating while held: the first frame is the
 * full command, subsequent frames use the protocol's repeat frame (e.g. NEC's short burst).
 */
@Composable
private fun RemoteKey(
    label: String,
    dimmed: Boolean = false,
    height: Dp = 52.dp,
    color: Color = Color(0xFF1B2230),
    contentColor: Color = Color(0xFFE8EEF7),
    fontSize: TextUnit = 13.sp,
    onSend: (repeat: Boolean, announce: Boolean) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .alpha(if (dimmed) 0.55f else 1f)
            .pointerInput(label) {
                detectTapGestures(
                    onPress = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        val job = scope.launch {
                            onSend(false, true)
                            delay(450)
                            var repeats = 0
                            while (isActive && repeats < 60) {
                                onSend(true, false)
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
        color = if (dimmed) MaterialTheme.colorScheme.surfaceVariant else color,
        contentColor = if (dimmed) MaterialTheme.colorScheme.onSurfaceVariant else contentColor,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
            Text(
                label,
                maxLines = 1,
                textAlign = TextAlign.Center,
                fontSize = fontSize,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WizardScreen(
    target: Target,
    devices: List<IrDevice>,
    transmitter: IrTransmitter,
    snackbarHostState: SnackbarHostState,
    onMessage: (String) -> Unit,
    onPicked: (IrDevice) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val candidates = remember(devices, target) { candidatesFor(devices, target) }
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
                for (key in pickTestKeys(d, target)) {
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
                title = { Text("Find ${target.model}", maxLines = 1) },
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
                    "No matching packs for ${target.model}",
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
                        current?.second?.let { k ->
                            Text(
                                "${k.protocol.label} · addr 0x%04X · cmd 0x%02X".format(k.address, k.command),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Text(
                            "It moves to the next test every 2 seconds. Tap the button the " +
                                "instant the device reacts — the code freezes on touch-down.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                // Pick on touch-down: the exact pack/code that was just sent is locked in
                // before the sweep can advance to the next one.
                FreezeTapSurface(
                    modifier = Modifier.fillMaxWidth().height(76.dp),
                    enabled = nowSending != null,
                    onTouchDown = {
                        val current = nowSending
                        stopAuto()
                        if (current != null) onPicked(current.first)
                    },
                    onTap = {},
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

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = CardColor,
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                (if (target == Target.TV) AccentBlue else AccentViolet).copy(alpha = 0.16f),
                                RoundedCornerShape(14.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (target == Target.TV) Icons.Filled.Tv else Icons.AutoMirrored.Filled.Dvr,
                            contentDescription = null,
                            tint = if (target == Target.TV) AccentBlue else AccentViolet,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "Pack ${index + 1} of ${candidates.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            device.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Text(
                            "${device.category} · ${device.keys.size} buttons",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(
                "Point the top edge of your phone at ${target.model} from about a metre away. " +
                    "Let the app test each pack for your " +
                    (if (target == Target.TV) "TV" else "cable box") +
                    " by itself, and tap the button the instant it reacts.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = { startAuto() },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(20.dp),
            ) {
                Text("Auto-test packs for ${target.model}", fontSize = 17.sp, fontWeight = FontWeight.Bold)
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

            val testKeys = remember(device, target) { pickTestKeys(device, target) }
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
                    shape = RoundedCornerShape(18.dp),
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
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text("It worked", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        index++
                        lastSentOk = null
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(18.dp),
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

/**
 * Picks two probe keys for a pack: POWER then VOL+ for the TV, POWER then CH+/OK for the d2h box.
 * Falls back to the first two keys if the names differ.
 */
private fun pickTestKeys(device: IrDevice, target: Target): List<IrKey> {
    val power = device.keys.firstOrNull { canonicalKey(it.label) == "POWER" } ?: device.keys.firstOrNull()
    val second = if (target == Target.TV) {
        device.keys.firstOrNull { canonicalKey(it.label) == "VOL+" }
    } else {
        device.keys.firstOrNull { canonicalKey(it.label) in setOf("CH+", "OK") }
    }
    val picked = listOfNotNull(power, second).distinctBy { it.label + it.command }
    return picked.ifEmpty { device.keys.take(2) }
}

/**
 * A button that reports touch-down immediately (unlike `onClick`, which waits for release).
 * Used so a sweep can be frozen and the just-sent code captured before it advances.
 */
@Composable
private fun FreezeTapSurface(
    onTouchDown: () -> Unit,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Color(0xFF5AA9FF),
    contentColor: Color = Color(0xFF04121F),
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.pointerInput(enabled) {
            if (enabled) {
                detectTapGestures(
                    onPress = {
                        onTouchDown()
                        tryAwaitRelease()
                    },
                    onTap = { onTap() },
                )
            }
        },
        shape = MaterialTheme.shapes.medium,
        color = if (enabled) color else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        ) {
            content()
        }
    }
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
    var sweepProgress by remember { mutableStateOf<String?>(null) }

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
        val presetIdx = ADDRESS_PRESETS.indexOfFirst {
            it.protocol == proto && it.address.toIntOrNull(16) == addr
        }
        if (presetIdx >= 0) store.fuzzerPreset = presetIdx
        job = scope.launch {
            while (running && cmd <= 0xFF) {
                val key = IrKey("cmd %02X".format(cmd), proto, addr, cmd, sub)
                transmitter.send(proto, addr, cmd, sub)
                lastSent = key
                commandText = "%02X".format(cmd)
                store.fuzzerCommand = cmd
                sweepProgress = "cmd 0x%02X".format(cmd)
                cmd++
                delay(d)
            }
            running = false
        }
    }

    /** Sweeps every command (0x00–0xFF) of every built-in preset, resuming where it stopped. */
    fun startAllSweep() {
        stopSweep()
        running = true
        val d = (delayText.toLongOrNull() ?: 500L).coerceAtLeast(150L)
        val sub = subdeviceText.toIntOrNull(16) ?: 0
        val startPreset = store.fuzzerPreset.coerceIn(0, ADDRESS_PRESETS.lastIndex)
        job = scope.launch {
            var stoppedEarly = false
            outer@ for (pi in startPreset until ADDRESS_PRESETS.size) {
                val preset = ADDRESS_PRESETS[pi]
                protocol = preset.protocol
                addressText = preset.address
                val addr = preset.address.toIntOrNull(16) ?: 0
                val firstCmd = if (pi == startPreset) (store.fuzzerCommand and 0xFF) else 0
                for (cmd in firstCmd..0xFF) {
                    if (!running) {
                        stoppedEarly = true
                        break@outer
                    }
                    val key = IrKey("cmd %02X".format(cmd), preset.protocol, addr, cmd, sub)
                    transmitter.send(preset.protocol, addr, cmd, sub)
                    lastSent = key
                    commandText = "%02X".format(cmd)
                    store.fuzzerPreset = pi
                    store.fuzzerCommand = cmd
                    sweepProgress = "${preset.label} · cmd 0x%02X · preset ${pi + 1}/${ADDRESS_PRESETS.size}".format(cmd)
                    delay(d)
                }
            }
            if (!stoppedEarly) {
                // Full sweep finished; rewind so the next run starts fresh.
                store.fuzzerPreset = 0
                store.fuzzerCommand = 0
                sweepProgress = null
                onMessage("Auto-test finished all presets")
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
                        onClick = {
                            protocol = preset.protocol
                            addressText = preset.address
                            store.fuzzerPreset = ADDRESS_PRESETS.indexOf(preset)
                        },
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
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                    ) {
                        Text("Stop")
                    }
                }
            }

            Button(
                onClick = { startAllSweep() },
                enabled = !running,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Text("Auto-test every preset (Konka, Android TV, BPL)")
            }

            // Touch-down freezes the sweep immediately; the saved code is exactly the one sent.
            FreezeTapSurface(
                onTouchDown = { stopSweep() },
                onTap = {
                    val key = lastSent
                    if (key != null) {
                        saveName = "Button %02X".format(key.command)
                        showSave = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = lastSent != null,
            ) {
                Text("It worked — save this button", fontWeight = FontWeight.SemiBold)
            }

            val key = lastSent
            if (key != null) {
                Text(
                    "Last sent: ${key.protocol.label} · addr 0x%04X · cmd 0x%02X".format(key.address, key.command),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            sweepProgress?.let { p ->
                Text(
                    "Sweep: $p",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (store.fuzzerPreset != 0 || store.fuzzerCommand != 0) {
                TextButton(onClick = {
                    store.fuzzerPreset = 0
                    store.fuzzerCommand = 0
                    commandText = "00"
                    sweepProgress = null
                    onMessage("Sweep position reset")
                }) { Text("Reset sweep position to start") }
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
private fun VerifyScreen(
    device: IrDevice,
    transmitter: IrTransmitter,
    store: RemoteStore,
    snackbarHostState: SnackbarHostState,
    onMessage: (String) -> Unit,
    onDone: () -> Unit,
) {
    val keys = device.keys
    var index by remember { mutableStateOf(0) }
    var dead by remember(device.id) { mutableStateOf(store.loadDeadKeys(device.id)) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Verify buttons", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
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
            if (index >= keys.size) {
                val deadCount = keys.count { RemoteStore.keyId(it) in dead }
                Text(
                    "Verification complete",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "${keys.size - deadCount} of ${keys.size} buttons are marked working; " +
                        "$deadCount marked dead. Dead buttons are dimmed on the remote.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                    Text("Open ${device.name}")
                }
                TextButton(onClick = { index = 0 }) { Text("Review again") }
                return@Column
            }

            val key = keys[index]
            Text(
                "Button ${index + 1} of ${keys.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(key.label, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "${key.protocol.label} · addr 0x%04X · cmd 0x%02X".format(key.address, key.command),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Point the phone at ${Target.forDevice(device).model} and press Send. " +
                    "Did it react? Mark it Works or Dead so the remote can dim the dead keys.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = {
                    val ok = transmitter.send(
                        key.protocol, key.address, key.command, key.subdevice,
                        key.rawFrequency, key.rawPattern,
                    )
                    onMessage(if (ok) "Sent ${key.label}" else "No IR emitter on this phone")
                },
                modifier = Modifier.fillMaxWidth().height(64.dp),
            ) {
                Text("Send ${key.label}", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        val id = RemoteStore.keyId(key)
                        dead = dead + id
                        store.saveDeadKeys(device.id, dead)
                        index++
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3A1B1B),
                        contentColor = Color(0xFFFF9E9E),
                    ),
                ) {
                    Text("Dead", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        val id = RemoteStore.keyId(key)
                        dead = dead - id
                        store.saveDeadKeys(device.id, dead)
                        index++
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF173A28),
                        contentColor = Color(0xFF7EE2A8),
                    ),
                ) {
                    Text("Works", fontWeight = FontWeight.SemiBold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = { index++ }, modifier = Modifier.weight(1f)) {
                    Text("Skip")
                }
                if (index > 0) {
                    OutlinedButton(onClick = { index-- }, modifier = Modifier.weight(1f)) {
                        Text("Previous")
                    }
                }
            }

            if (RemoteStore.keyId(key) in dead) {
                Text(
                    "This button is currently marked dead.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFFC46B),
                )
            }
            TextButton(onClick = {
                dead = emptySet()
                store.saveDeadKeys(device.id, dead)
                onMessage("Cleared dead marks for ${device.name}")
            }) { Text("Clear all dead marks for this pack") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmitterCheckScreen(
    transmitter: IrTransmitter,
    snackbarHostState: SnackbarHostState,
    onMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    var auto by remember { mutableStateOf(false) }
    var confirmed by remember { mutableStateOf(false) }

    LaunchedEffect(auto) {
        while (auto) {
            if (!transmitter.sendTestPulse()) {
                onMessage("This phone reported no IR emitter")
                auto = false
                break
            }
            delay(350)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("IR emitter check") },
                navigationIcon = {
                    IconButton(onClick = { auto = false; onBack() }) {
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
            Text(
                "Check the blaster with a second phone",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "1. Open the Camera app on another phone (the front camera usually sees IR best).\n" +
                    "2. Point the top edge of this phone at that camera from about 10–20 cm.\n" +
                    "3. Send a pulse below.\n\n" +
                    "A working IR blaster shows a purple/white flicker on the other phone's screen. " +
                    "Your eyes cannot see IR, but most phone cameras can.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = {
                    val ok = transmitter.sendTestPulse()
                    onMessage(
                        if (ok) "Pulse sent — look at the other phone's camera"
                        else "This phone reported no IR emitter",
                    )
                },
                modifier = Modifier.fillMaxWidth().height(64.dp),
            ) {
                Text("Send one IR pulse", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { auto = !auto },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (auto) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (auto) MaterialTheme.colorScheme.onError
                    else MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Text(if (auto) "Stop continuous pulses" else "Pulse continuously (easier to see)")
            }
            Text(
                "Android reports IR emitter: ${if (transmitter.hasEmitter) "available" else "NOT available"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (confirmed) {
                Text(
                    "Emitter works. Close this screen and lock the TV / d2h pack with Find.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF7EE2A8),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        auto = false
                        confirmed = true
                        onMessage("IR emitter confirmed")
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text("I see the flicker", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        auto = false
                        confirmed = false
                        onMessage("Try the front camera or another camera app — some filter IR. Also check the phone's IR blaster setting.")
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                ) {
                    Text("I see nothing")
                }
            }
            TextButton(onClick = { auto = false; onBack() }) { Text("Back to home") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImportExportScreen(
    transmitter: IrTransmitter,
    store: RemoteStore,
    activeDevices: List<IrDevice>,
    snackbarHostState: SnackbarHostState,
    onMessage: (String) -> Unit,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var parsed by remember { mutableStateOf<List<IrKey>>(emptyList()) }
    var parseError by remember { mutableStateOf<String?>(null) }

    fun shareKeys(name: String, keys: List<IrKey>) {
        if (keys.isEmpty()) {
            onMessage("Nothing to share yet")
            return
        }
        try {
            val dir = File(context.filesDir, "export").apply { mkdirs() }
            val file = File(dir, name)
            file.writeText(CodeImport.toFlipper(keys))
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, name)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share $name"))
        } catch (e: Exception) {
            onMessage("Share failed: ${e.message}")
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Paste / share codes") },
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
            Text("Paste a code to test", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "Paste Flipper .ir text, learned Pronto Hex (starting 0000), LIRC raw_codes, or raw " +
                    "microsecond durations. Handy when someone posts a working code for your TV or d2h online.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Pasted code") },
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        val result = CodeImport.parseAuto(input)
                        parsed = result
                        parseError = if (result.isEmpty()) {
                            "Could not recognise that code. Supported: Flipper .ir, Pronto Hex (0000 …), LIRC raw_codes, raw numbers."
                        } else {
                            null
                        }
                        if (result.isNotEmpty()) onMessage("Found ${result.size} button(s)")
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Parse")
                }
                OutlinedButton(
                    onClick = { input = ""; parsed = emptyList(); parseError = null },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Clear")
                }
            }
            parseError?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF8A8A))
            }

            if (parsed.isNotEmpty()) {
                Text("Parsed buttons", style = MaterialTheme.typography.labelLarge)
                parsed.forEach { k ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(k.label, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${k.protocol.label} · addr 0x%04X · cmd 0x%02X".format(k.address, k.command),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            OutlinedButton(onClick = {
                                val ok = transmitter.send(
                                    k.protocol, k.address, k.command, k.subdevice,
                                    k.rawFrequency, k.rawPattern,
                                )
                                onMessage(if (ok) "Sent ${k.label}" else "No IR emitter")
                            }) { Text("Send") }
                        }
                    }
                }
                Button(
                    onClick = {
                        val list = store.loadDiscovered().toMutableList()
                        val base = list.size
                        parsed.forEachIndexed { i, k ->
                            val label = if (k.label.isBlank() || k.label == "Pasted code") {
                                "Imported ${base + i + 1}"
                            } else {
                                k.label
                            }
                            list.add(k.copy(label = label))
                        }
                        store.saveDiscovered(list)
                        onSaved()
                        onMessage("Saved ${parsed.size} button(s) to My Discovered Buttons")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Save all to My Discovered Buttons")
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Export & share", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "Writes a Flipper .ir file you can share with anyone (or post to the project).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = { shareKeys("omniremote-discovered.ir", store.loadDiscovered()) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Share My Discovered Buttons (.ir)")
            }
            activeDevices.forEach { d ->
                OutlinedButton(
                    onClick = { shareKeys(d.name.replace(' ', '_') + ".ir", d.keys) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Share ${d.name} (.ir)")
                }
            }
        }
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
