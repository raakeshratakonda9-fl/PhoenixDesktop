package com.raakesh.phoenixdesktop.feature.desktop

import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.os.BatteryManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.verticalScroll
import androidx.documentfile.provider.DocumentFile
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.TextStyle
import android.provider.Settings
import android.media.AudioManager
import android.hardware.camera2.CameraManager
import androidx.compose.material3.Slider


@Composable
fun DesktopScreen() {

    val context = LocalContext.current
    val configuration = LocalConfiguration.current

    val isLandscape =
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

    // Live clock
    val time by produceState(initialValue = "") {
        while (true) {
            value = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
                .format(Date())
            delay(1000)
        }
    }

    // Battery
    val batteryIntent = remember {
        context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
    }

    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1

    val batteryPercent =
        if (level != -1 && scale != -1) (level * 100 / scale) else 0

    val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)

    val isCharging =
        status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

    // Window states
    var showFilesWindow by rememberSaveable { mutableStateOf(false) }
    var showBrowserWindow by rememberSaveable { mutableStateOf(false) }
    var showSettingsWindow by rememberSaveable { mutableStateOf(false) }

    // Files browser state
    var selectedFolderUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var fileList by remember { mutableStateOf<List<DocumentFile>>(emptyList()) }

    fun loadFiles(uri: Uri) {
        fileList = DocumentFile.fromTreeUri(context, uri)?.listFiles()?.toList() ?: emptyList()
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(
                it, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            selectedFolderUri = it
            loadFiles(it)
        }
    }

    // Browser state
    var browserUrl by rememberSaveable { mutableStateOf("https://www.google.com") }

    // Settings state
    val audioManager = remember {
        context.getSystemService(android.content.Context.AUDIO_SERVICE) as AudioManager
    }
    val cameraManager = remember {
        context.getSystemService(android.content.Context.CAMERA_SERVICE) as CameraManager
    }
    val torchCameraId = remember {
        cameraManager.cameraIdList.firstOrNull() ?: ""
    }

    var flashlightOn by remember { mutableStateOf(false) }
    var volumeLevel by remember {
        mutableStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
    }
    var brightnessLevel by remember {
        mutableStateOf(
            try {
                Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            } catch (e: Exception) { 128 }
        )
    }

    fun setBrightness(value: Int) {
        if (Settings.System.canWrite(context)) {
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
            brightnessLevel = value
        } else {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
            )
        }
    }

    fun setVolume(value: Int) {
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, value, 0)
        volumeLevel = value
    }

    fun toggleFlashlight() {
        try {
            cameraManager.setTorchMode(torchCameraId, !flashlightOn)
            flashlightOn = !flashlightOn
        } catch (e: Exception) { }
    }

    fun openWifiPanel() {
        context.startActivity(Intent(Settings.Panel.ACTION_WIFI))
    }

    fun openInternetPanel() {
        context.startActivity(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY))
    }

    // Minimized states
    var filesMinimized by rememberSaveable { mutableStateOf(false) }
    var browserMinimized by rememberSaveable { mutableStateOf(false) }
    var settingsMinimized by rememberSaveable { mutableStateOf(false) }

    // Window positions
    var filesX by rememberSaveable { mutableStateOf(40f) }
    var filesY by rememberSaveable { mutableStateOf(80f) }

    var browserX by rememberSaveable { mutableStateOf(140f) }
    var browserY by rememberSaveable { mutableStateOf(140f) }

    var settingsX by rememberSaveable { mutableStateOf(240f) }
    var settingsY by rememberSaveable { mutableStateOf(200f) }

    val filesOffset = Offset(filesX, filesY)
    val browserOffset = Offset(browserX, browserY)
    val settingsOffset = Offset(settingsX, settingsY)

    // Keep windows inside screen after orientation changes
    LaunchedEffect(configuration.orientation) {

        val maxX = (configuration.screenWidthDp - 320).coerceAtLeast(0).toFloat()

        // Approximate window heights
        val filesMaxY = (configuration.screenHeightDp - 260).coerceAtLeast(0).toFloat()
        val browserMaxY = (configuration.screenHeightDp - 220).coerceAtLeast(0).toFloat()
        val settingsMaxY = (configuration.screenHeightDp - 260).coerceAtLeast(0).toFloat()

        filesX = filesX.coerceIn(0f, maxX)
        filesY = filesY.coerceIn(0f, filesMaxY)

        browserX = browserX.coerceIn(0f, maxX)
        browserY = browserY.coerceIn(0f, browserMaxY)

        settingsX = settingsX.coerceIn(0f, maxX)
        settingsY = settingsY.coerceIn(0f, settingsMaxY)
    }

    // Z order
    var filesZ by rememberSaveable { mutableStateOf(1f) }
    var browserZ by rememberSaveable { mutableStateOf(2f) }
    var settingsZ by rememberSaveable { mutableStateOf(3f) }

    // Focus tracking
    var focusedWindow by rememberSaveable { mutableStateOf<String?>(null) }

    fun bringToFront(window: String) {
        val maxZ = maxOf(filesZ, browserZ, settingsZ) + 1f

        when (window) {
            "files" -> filesZ = maxZ
            "browser" -> browserZ = maxZ
            "settings" -> settingsZ = maxZ
        }
        focusedWindow = window
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // Desktop area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {

            Text(
                text = "PHOENIX DESKTOP",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                DesktopIcon(
                    emoji = "📁",
                    label = "Files"
                ) {
                    showFilesWindow = true
                    filesMinimized = false
                    bringToFront("files")
                }

                DesktopIcon(
                    emoji = "🌐",
                    label = "Browser"
                ) {
                    showBrowserWindow = true
                    browserMinimized = false
                    bringToFront("browser")
                }

                DesktopIcon(
                    emoji = "⚙️",
                    label = "Settings"
                ) {
                    showSettingsWindow = true
                    settingsMinimized = false
                    bringToFront("settings")
                }
            }
        }

        // Files
        AnimatedVisibility(
            visible = showFilesWindow && !filesMinimized,
            modifier = Modifier.zIndex(filesZ),
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            PhoenixWindow(
                title = "📁 Files",
                offset = filesOffset,
                zIndex = filesZ,
                isFocused = focusedWindow == "files",
                onFocus = { bringToFront("files") },
                onOffsetChange = {
                    filesX = it.x
                    filesY = it.y
                },
                onMinimize = { filesMinimized = true },
                onClose = { showFilesWindow = false }
            ) {
                FilesWindowContent(
                    selectedFolderUri = selectedFolderUri,
                    fileList = fileList,
                    onPickFolder = { folderPickerLauncher.launch(null) },
                    onOpenFolder = { uri ->
                        selectedFolderUri = uri
                        loadFiles(uri)
                    }
                )
            }
        }

        // Browser
        AnimatedVisibility(
            visible = showBrowserWindow && !browserMinimized,
            modifier = Modifier.zIndex(browserZ),
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            PhoenixWindow(
                title = "🌐 Browser",
                offset = browserOffset,
                zIndex = browserZ,
                isFocused = focusedWindow == "browser",
                onFocus = { bringToFront("browser") },
                onOffsetChange = {
                    browserX = it.x
                    browserY = it.y
                },
                onMinimize = { browserMinimized = true },
                onClose = { showBrowserWindow = false }
            ) {
                BrowserWindowContent(
                    url = browserUrl,
                    onUrlChange = { browserUrl = it }
                )
            }
        }

        // Settings
        AnimatedVisibility(
            visible = showSettingsWindow && !settingsMinimized,
            modifier = Modifier.zIndex(settingsZ),
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            PhoenixWindow(
                title = "⚙️ Settings",
                offset = settingsOffset,
                zIndex = settingsZ,
                isFocused = focusedWindow == "settings",
                onFocus = { bringToFront("settings") },
                onOffsetChange = {
                    settingsX = it.x
                    settingsY = it.y
                },
                onMinimize = { settingsMinimized = true },
                onClose = { showSettingsWindow = false }
            ) {
                SettingsWindowContent(
                    brightnessLevel = brightnessLevel,
                    onBrightnessChange = { setBrightness(it) },
                    volumeLevel = volumeLevel,
                    maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
                    onVolumeChange = { setVolume(it) },
                    flashlightOn = flashlightOn,
                    onFlashlightToggle = { toggleFlashlight() },
                    onWifiClick = { openWifiPanel() },
                    onInternetClick = { openInternetPanel() },
                    batteryPercent = batteryPercent,
                    isCharging = isCharging
                )
            }
        }

        // Adaptive Taskbar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    horizontal = if (isLandscape) 32.dp else 20.dp,
                    vertical = if (isLandscape) 16.dp else 20.dp
                )
                .width(
                    if (isLandscape)
                        screenWidth * 0.65f
                    else
                        screenWidth * 0.88f
                )
                .shadow(
                    elevation = if (isLandscape) 28.dp else 20.dp,
                    shape = RoundedCornerShape(if (isLandscape) 32.dp else 28.dp)
                ),
            shape = RoundedCornerShape(if (isLandscape) 32.dp else 28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (isLandscape) 28.dp else 24.dp,
                        vertical = if (isLandscape) 12.dp else 14.dp
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(
                        if (isLandscape) 22.dp else 18.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text("🏠", fontSize = if (isLandscape) 24.sp else 22.sp)
                    Text("🔍", fontSize = if (isLandscape) 24.sp else 22.sp)
                    Text("📂", fontSize = if (isLandscape) 24.sp else 22.sp)
                    Text("🤖", fontSize = if (isLandscape) 24.sp else 22.sp)

                    if (showFilesWindow) {
                        RunningAppIcon(
                            emoji = "📁",
                            active = !filesMinimized,
                            isLandscape = isLandscape
                        ) {
                            filesMinimized = false
                            bringToFront("files")
                        }
                    }
                    if (showBrowserWindow) {
                        RunningAppIcon(
                            emoji = "🌐",
                            active = !browserMinimized,
                            isLandscape = isLandscape
                        ) {
                            browserMinimized = false
                            bringToFront("browser")
                        }
                    }
                    if (showSettingsWindow) {
                        RunningAppIcon(
                            emoji = "⚙️",
                            active = !settingsMinimized,
                            isLandscape = isLandscape
                        ) {
                            settingsMinimized = false
                            bringToFront("settings")
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(
                        if (isLandscape) 16.dp else 12.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = if (isCharging)
                            "⚡ $batteryPercent%"
                        else
                            "🔋 $batteryPercent%",
                        fontSize = if (isLandscape) 15.sp else 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = time,
                        fontSize = if (isLandscape) 15.sp else 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun PhoenixWindow(
    title: String,
    offset: Offset,
    zIndex: Float,
    isFocused: Boolean,
    onFocus: () -> Unit,
    onOffsetChange: (Offset) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {

    var localOffset by remember { mutableStateOf(offset) }

    LaunchedEffect(offset) {
        localOffset = offset
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Surface(
            modifier = Modifier
                .absoluteOffset {
                    IntOffset(
                        localOffset.x.toInt(),
                        localOffset.y.toInt()
                    )
                }
                .width(320.dp)
                .shadow(
                    if (isFocused) 28.dp else 20.dp,
                    RoundedCornerShape(24.dp)
                )
                .then(
                    if (isFocused)
                        Modifier.border(
                            2.dp,
                            MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(24.dp)
                        )
                    else Modifier
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    onFocus()
                },
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {

            Column {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    onFocus()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()

                                    localOffset = Offset(
                                        localOffset.x + dragAmount.x,
                                        localOffset.y + dragAmount.y
                                    )

                                    onOffsetChange(localOffset)
                                }
                            )
                        }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        color = if (isFocused)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "—",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onMinimize() }
                        )
                        Text(
                            text = "✕",
                            modifier = Modifier.clickable { onClose() }
                        )
                    }
                }

                Divider()

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
fun DesktopIcon(
    emoji: String,
    label: String,
    onClick: () -> Unit
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.shadow(8.dp, RoundedCornerShape(20.dp))
        ) {

            Box(
                modifier = Modifier.padding(18.dp),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = emoji,
                    fontSize = 28.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun RunningAppIcon(
    emoji: String,
    active: Boolean,
    isLandscape: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = emoji,
            fontSize = if (isLandscape) 24.sp else 22.sp
        )
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(4.dp)
                .background(
                    color = if (active)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(50)
                )
        )
    }
}

@Composable
fun FilesWindowContent(
    selectedFolderUri: Uri?,
    fileList: List<DocumentFile>,
    onPickFolder: () -> Unit,
    onOpenFolder: (Uri) -> Unit
) {
    Column {
        if (selectedFolderUri == null) {
            Text("No folder selected", color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(10.dp))
            Text(
                "📂 Choose Folder",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onPickFolder() }
            )
        } else {
            Column(
                modifier = Modifier
                    .heightIn(max = 220.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (fileList.isEmpty()) {
                    Text("Empty folder", color = MaterialTheme.colorScheme.onSurface)
                }
                fileList.forEach { doc ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = doc.isDirectory) {
                                doc.uri.let(onOpenFolder)
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (doc.isDirectory) "📁" else "📄")
                        Spacer(Modifier.width(8.dp))
                        Text(doc.name ?: "unknown", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "🔄 Change folder",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onPickFolder() }
            )
        }
    }
}

@Composable
fun BrowserWindowContent(
    url: String,
    onUrlChange: (String) -> Unit
) {
    var input by remember { mutableStateOf(url) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface),
                modifier = Modifier
                    .weight(1f)
                    .background(
                        MaterialTheme.colorScheme.background,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Go",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    val target = if (!input.startsWith("http")) "https://$input" else input
                    onUrlChange(target)
                    webViewRef?.loadUrl(target)
                }
            )
        }
        Spacer(Modifier.height(8.dp))
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    loadUrl(url)
                    webViewRef = this
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        )
    }
}

@Composable
fun SettingsWindowContent(
    brightnessLevel: Int,
    onBrightnessChange: (Int) -> Unit,
    volumeLevel: Int,
    maxVolume: Int,
    onVolumeChange: (Int) -> Unit,
    flashlightOn: Boolean,
    onFlashlightToggle: () -> Unit,
    onWifiClick: () -> Unit,
    onInternetClick: () -> Unit,
    batteryPercent: Int,
    isCharging: Boolean
) {
    Column {
        Text("☀️ Brightness", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Slider(
            value = brightnessLevel.toFloat(),
            onValueChange = { onBrightnessChange(it.toInt()) },
            valueRange = 0f..255f
        )

        Spacer(Modifier.height(12.dp))

        Text("🔊 Volume", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Slider(
            value = volumeLevel.toFloat(),
            onValueChange = { onVolumeChange(it.toInt()) },
            valueRange = 0f..maxVolume.toFloat()
        )

        Spacer(Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onFlashlightToggle() }
        ) {
            Text(if (flashlightOn) "🔦 Flashlight: On" else "🔦 Flashlight: Off",
                color = MaterialTheme.colorScheme.onSurface)
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                "📶 Wi-Fi",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onWifiClick() }
            )
            Text(
                "🌐 Internet",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onInternetClick() }
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "🔋 Battery: $batteryPercent%" + if (isCharging) " (charging)" else "",
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}