package com.example.ui.shells

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BuiltInAppId
import com.example.model.DesktopOs
import com.example.model.InstalledApp
import com.example.ui.components.AndroidAppIcon
import com.example.ui.components.BuiltInAppIcon
import com.example.ui.components.OsLogoEmblem
import com.example.ui.theme.LocalOsTokens
import com.example.viewmodel.DesktopUiState

@Composable
fun MacOsTopMenuBar(
    uiState: DesktopUiState,
    isCompact: Boolean,
    onOpenOsSwitcher: () -> Unit,
    onOpenBuiltIn: (BuiltInAppId) -> Unit,
    onToggleLaunchpad: () -> Unit,
    onToggleSpotlight: () -> Unit,
    onToggleControlCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalOsTokens.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = tokens.shellGlass,
        border = BorderStroke(0.5.dp, tokens.shellBorder)
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .fillMaxWidth()
                .height(34.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Apple/Mac menu emblem -> OS Switcher
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenOsSwitcher)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("macos_menu_os_button")
                ) {
                    OsLogoEmblem(osMode = DesktopOs.MAC_OS, size = 16.dp)
                }

                Text(
                    text = uiState.activeAppTitle,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = tokens.onShell
                )

                if (!isCompact) {
                    MenuBarActionItem("File") { onOpenBuiltIn(BuiltInAppId.FILES) }
                    MenuBarActionItem("View") { onToggleLaunchpad() }
                    MenuBarActionItem("Terminal") { onOpenBuiltIn(BuiltInAppId.TERMINAL) }
                    MenuBarActionItem("Switch OS") { onOpenOsSwitcher() }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Spotlight Search",
                    tint = tokens.onShell,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(onClick = onToggleSpotlight)
                        .testTag("macos_spotlight_button")
                )
                Icon(
                    imageVector = if (uiState.telemetry.isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = uiState.telemetry.connectionLabel,
                    tint = tokens.onShell,
                    modifier = Modifier.size(16.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isCompact) {
                        Text(
                            text = "${uiState.telemetry.batteryPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.onShell
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                    }
                    Icon(
                        imageVector = if (uiState.telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = "Battery",
                        tint = tokens.onShell,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Control Center",
                    tint = tokens.onShell,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(onClick = onToggleControlCenter)
                        .testTag("macos_control_center_button")
                )
                Text(
                    text = if (isCompact) uiState.telemetry.formattedTime else "${uiState.telemetry.formattedDate}  ${uiState.telemetry.formattedTime}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = tokens.onShell
                )
            }
        }
    }
}

@Composable
private fun MenuBarActionItem(label: String, onClick: () -> Unit) {
    val tokens = LocalOsTokens.current
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = tokens.onShell,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
fun MacOsFloatingDock(
    uiState: DesktopUiState,
    isCompact: Boolean,
    onOpenBuiltIn: (BuiltInAppId) -> Unit,
    onFocusWindow: (String) -> Unit,
    onToggleLaunchpad: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenOsSwitcher: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalOsTokens.current
    val dockBuiltIns = remember(isCompact) {
        if (isCompact) {
            listOf(
                BuiltInAppId.FILES,
                BuiltInAppId.BROWSER,
                BuiltInAppId.TERMINAL,
                BuiltInAppId.NOTES,
                BuiltInAppId.SETTINGS
            )
        } else {
            listOf(
                BuiltInAppId.FILES,
                BuiltInAppId.BROWSER,
                BuiltInAppId.TERMINAL,
                BuiltInAppId.NOTES,
                BuiltInAppId.CALCULATOR,
                BuiltInAppId.SYSTEM_MONITOR,
                BuiltInAppId.SETTINGS
            )
        }
    }
    val pinnedApps = remember(uiState.installedApps, uiState.preferences.pinnedPackages) {
        uiState.installedApps.filter { uiState.preferences.pinnedPackages.contains(it.packageName) }.take(4)
    }

    Box(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 10.dp, start = 12.dp, end = 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = tokens.shellGlass,
            border = BorderStroke(1.dp, tokens.shellBorder),
            shadowElevation = 20.dp
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dockBuiltIns.forEach { appId ->
                    val runningWin = uiState.windows.firstOrNull { it.appId == appId }
                    DockItemSlot(
                        isRunning = runningWin != null,
                        onClick = {
                            if (runningWin != null) onFocusWindow(runningWin.id)
                            else onOpenBuiltIn(appId)
                        },
                        modifier = Modifier.testTag("macos_dock_${appId.name.lowercase()}")
                    ) {
                        BuiltInAppIcon(appId = appId, osMode = DesktopOs.MAC_OS, size = if (isCompact) 40.dp else 44.dp)
                    }
                }

                // Launchpad Icon
                DockItemSlot(
                    isRunning = uiState.isStartLauncherOpen,
                    onClick = onToggleLaunchpad,
                    modifier = Modifier.testTag("macos_launchpad_button")
                ) {
                    BuiltInAppIcon(appId = BuiltInAppId.APPS_CENTER, osMode = DesktopOs.MAC_OS, size = if (isCompact) 40.dp else 44.dp)
                }

                if (pinnedApps.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(tokens.shellBorder)
                    )
                    pinnedApps.forEach { app ->
                        DockItemSlot(
                            isRunning = false,
                            onClick = { onLaunchApp(app) }
                        ) {
                            AndroidAppIcon(app = app, size = if (isCompact) 40.dp else 44.dp)
                        }
                    }
                }

                // Divider + OS Switcher shortcut in Dock
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(tokens.shellBorder)
                )
                DockItemSlot(
                    isRunning = false,
                    onClick = onOpenOsSwitcher,
                    modifier = Modifier.testTag("macos_dock_os_switcher")
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isCompact) 40.dp else 44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(tokens.hoverFill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Switch OS",
                            tint = tokens.onShell
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockItemSlot(
    isRunning: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val tokens = LocalOsTokens.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(if (isRunning) tokens.activePill else Color.Transparent)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MacOsLaunchpadOverlay(
    uiState: DesktopUiState,
    onSearchChange: (String) -> Unit,
    onOpenBuiltIn: (BuiltInAppId) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onTogglePin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalOsTokens.current
    AnimatedVisibility(
        visible = uiState.isStartLauncherOpen,
        enter = fadeIn() + scaleIn(initialScale = 1.04f),
        exit = fadeOut() + scaleOut(targetScale = 1.04f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD90E1118))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 24.dp, vertical = 48.dp)
                .testTag("macos_launchpad_overlay"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .clickable(enabled = false) {},
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
                        placeholder = { Text("Search Launchpad") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.accent,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Launchpad", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                val q = uiState.searchQuery.trim()
                val builtIns = BuiltInAppId.entries.filter {
                    q.isEmpty() || it.macTitle.contains(q, ignoreCase = true)
                }
                val installed = uiState.installedApps.filter {
                    q.isEmpty() || it.label.contains(q, ignoreCase = true)
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 96.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(builtIns, key = { "mac_builtin_${it.name}" }) { appId ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenBuiltIn(appId) }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BuiltInAppIcon(appId = appId, osMode = DesktopOs.MAC_OS, size = 56.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = appId.macTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    items(installed, key = { "mac_app_${it.packageName}" }) { app ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .combinedClickable(
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onTogglePin(app.packageName) }
                                )
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AndroidAppIcon(app = app, size = 56.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
