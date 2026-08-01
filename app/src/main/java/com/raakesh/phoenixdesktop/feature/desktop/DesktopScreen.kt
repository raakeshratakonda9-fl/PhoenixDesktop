package com.raakesh.phoenixdesktop.feature.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

@Composable
fun DesktopScreen() {

    var showFilesWindow by remember { mutableStateOf(false) }
    var showBrowserWindow by remember { mutableStateOf(false) }
    var showSettingsWindow by remember { mutableStateOf(false) }

    var filesOffset by remember { mutableStateOf(Offset(40f, 80f)) }
    var browserOffset by remember { mutableStateOf(Offset(140f, 140f)) }
    var settingsOffset by remember { mutableStateOf(Offset(240f, 200f)) }

    var filesZ by remember { mutableStateOf(1f) }
    var browserZ by remember { mutableStateOf(2f) }
    var settingsZ by remember { mutableStateOf(3f) }

    fun bringToFront(window: String) {
        val maxZ = maxOf(filesZ, browserZ, settingsZ) + 1f

        when (window) {
            "files" -> filesZ = maxZ
            "browser" -> browserZ = maxZ
            "settings" -> settingsZ = maxZ
        }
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
                    label = "Files",
                    onClick = {
                        showFilesWindow = true
                        bringToFront("files")
                    }
                )

                DesktopIcon(
                    emoji = "🌐",
                    label = "Browser",
                    onClick = {
                        showBrowserWindow = true
                        bringToFront("browser")
                    }
                )

                DesktopIcon(
                    emoji = "⚙️",
                    label = "Settings",
                    onClick = {
                        showSettingsWindow = true
                        bringToFront("settings")
                    }
                )
            }
        }

        // Files Window
        if (showFilesWindow) {
            PhoenixWindow(
                title = "📁 Files",
                offset = filesOffset,
                zIndex = filesZ,
                onFocus = { bringToFront("files") },
                onOffsetChange = { filesOffset = it },
                onClose = { showFilesWindow = false }
            ) {
                Text("📂 Downloads")
                Spacer(Modifier.height(12.dp))
                Text("📄 Documents")
                Spacer(Modifier.height(12.dp))
                Text("🖼 Pictures")
                Spacer(Modifier.height(12.dp))
                Text("🎵 Music")
            }
        }

        // Browser Window
        if (showBrowserWindow) {
            PhoenixWindow(
                title = "🌐 Browser",
                offset = browserOffset,
                zIndex = browserZ,
                onFocus = { bringToFront("browser") },
                onOffsetChange = { browserOffset = it },
                onClose = { showBrowserWindow = false }
            ) {
                Text("🔎 Search the web")
                Spacer(Modifier.height(12.dp))
                Text("📑 Open tabs")
                Spacer(Modifier.height(12.dp))
                Text("⭐ Bookmarks")
            }
        }

        // Settings Window
        if (showSettingsWindow) {
            PhoenixWindow(
                title = "⚙️ Settings",
                offset = settingsOffset,
                zIndex = settingsZ,
                onFocus = { bringToFront("settings") },
                onOffsetChange = { settingsOffset = it },
                onClose = { showSettingsWindow = false }
            ) {
                Text("🎨 Appearance")
                Spacer(Modifier.height(12.dp))
                Text("🔋 Battery")
                Spacer(Modifier.height(12.dp))
                Text("📶 Network")
                Spacer(Modifier.height(12.dp))
                Text("🤖 Phoenix AI")
            }
        }

        // Floating taskbar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(20.dp)
                .shadow(20.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {

            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text("🏠", fontSize = 22.sp)
                Text("🔍", fontSize = 22.sp)
                Text("📂", fontSize = 22.sp)
                Text("🤖", fontSize = 22.sp)

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "10:45 PM",
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun PhoenixWindow(
    title: String,
    offset: Offset,
    zIndex: Float,
    onFocus: () -> Unit,
    onOffsetChange: (Offset) -> Unit,
    onClose: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {

    // Local state for smooth unrestricted dragging
    var localOffset by remember { mutableStateOf(offset) }

    // Keep local state synced with parent
    LaunchedEffect(offset) {
        localOffset = offset
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(zIndex)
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
                .shadow(20.dp, RoundedCornerShape(24.dp))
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

                // Draggable title bar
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
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "✕",
                        modifier = Modifier.clickable { onClose() }
                    )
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