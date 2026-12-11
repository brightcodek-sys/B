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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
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
import com.example.model.LinuxFlavor
import com.example.ui.components.AndroidAppIcon
import com.example.ui.components.BuiltInAppIcon
import com.example.ui.components.OsLogoEmblem
import com.example.ui.theme.LocalOsTokens
import com.example.viewmodel.DesktopUiState

@Composable
fun UbuntuTopPanel(
    uiState: DesktopUiState,
    isCompact: Boolean,
    onToggleActivities: () -> Unit,
    onToggleSpotlight: () -> Unit,
    onToggleQuickSettings: () -> Unit,
    onOpenOsSwitcher: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalOsTokens.current
    val flavor = uiState.preferences.linuxFlavor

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
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Activities + Distro tag
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleActivities)
                        .testTag("ubuntu_activities_button"),
                    color = if (uiState.isStartLauncherOpen) tokens.accent.copy(alpha = 0.28f) else tokens.hoverFill,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OsLogoEmblem(osMode = DesktopOs.UBUNTU, linuxFlavor = flavor, size = 14.dp)
                        Text(
                            text = "Activities",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = tokens.onShell
                        )
                    }
                }
                if (!isCompact) {
                    Text(
                        text = if (flavor == LinuxFlavor.UBUNTU) "Ubuntu" else "Debian",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenOsSwitcher)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Center: GNOME Clock & Date Pill
            Text(
                text = if (isCompact) uiState.telemetry.formattedTime else "${uiState.telemetry.formattedDate}  ${uiState.telemetry.formattedTime}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = tokens.onShell
            )

            // Right: Search & System Menu
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = tokens.onShell,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(onClick = onToggleSpotlight)
                )
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleQuickSettings)
                        .testTag("ubuntu_system_menu_button"),
                    color = if (uiState.isQuickSettingsOpen) tokens.hoverFill else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.telemetry.isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                            contentDescription = uiState.telemetry.connectionLabel,
                            tint = tokens.onShell,
                            modifier = Modifier.size(15.dp)
                        )
                        Icon(
                            imageVector = if (uiState.telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = "Battery ${uiState.telemetry.batteryPercent}%",
                            tint = tokens.onShell,
                            modifier = Modifier.size(15.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "System menu",
                            tint = tokens.onShell,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UbuntuDash(
    uiState: DesktopUiState,
    isCompact: Boolean,
    onOpenBuiltIn: (BuiltInAppId) -> Unit,
    onFocusWindow: (String) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onToggleShowApps: () -> Unit,
    onOpenOsSwitcher: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalOsTokens.current
    val flavor = uiState.preferences.linuxFlavor
    val dashBuiltIns = remember {
        listOf(
            BuiltInAppId.FILES,
            BuiltInAppId.BROWSER,
            BuiltInAppId.TERMINAL,
            BuiltInAppId.NOTES,
            BuiltInAppId.SYSTEM_MONITOR,
            BuiltInAppId.SETTINGS
        )
    }
    val pinnedApps = remember(uiState.installedApps, uiState.preferences.pinnedPackages) {
        uiState.installedApps.filter { uiState.preferences.pinnedPackages.contains(it.packageName) }.take(4)
    }

    if (isCompact) {
        // On compact portrait phones, render GNOME Dash cleanly at the bottom
        Surface(
            modifier = modifier.fillMaxWidth(),
            color = tokens.shellGlass,
            border = BorderStroke(0.5.dp, tokens.shellBorder)
        ) {
            Row(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dashBuiltIns.forEach { appId ->
                        val running = uiState.windows.firstOrNull { it.appId == appId }
                        UbuntuDashIconButton(
                            isRunning = running != null,
                            isFocused = running != null && uiState.activeWindowId == running.id,
                            horizontalBar = false,
                            onClick = {
                                if (running != null) onFocusWindow(running.id)
                                else onOpenBuiltIn(appId)
                            }
                        ) {
                            BuiltInAppIcon(appId = appId, osMode = DesktopOs.UBUNTU, linuxFlavor = flavor, size = 34.dp)
                        }
                    }
                    pinnedApps.forEach { app ->
                        UbuntuDashIconButton(isRunning = false, isFocused = false, horizontalBar = false, onClick = { onLaunchApp(app) }) {
                            AndroidAppIcon(app = app, size = 34.dp)
                        }
                    }
                }
                IconButton(onClick = onToggleShowApps, modifier = Modifier.testTag("ubuntu_show_apps_button")) {
                    Icon(Icons.Rounded.Apps, contentDescription = "Show Applications", tint = tokens.onShell)
                }
            }
        }
    } else {
        // Tablet / Desktop: Iconic GNOME Left Vertical Dock!
        Surface(
            modifier = modifier.fillMaxHeight(),
            color = tokens.shellGlass,
            border = BorderStroke(0.75.dp, tokens.shellBorder)
        ) {
            Column(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .width(64.dp)
                    .fillMaxHeight()
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dashBuiltIns.forEach { appId ->
                        val running = uiState.windows.firstOrNull { it.appId == appId }
                        UbuntuDashIconButton(
                            isRunning = running != null,
                            isFocused = running != null && uiState.activeWindowId == running.id,
                            horizontalBar = true,
                            onClick = {
                                if (running != null) onFocusWindow(running.id)
                                else onOpenBuiltIn(appId)
                            },
                            modifier = Modifier.testTag("ubuntu_dash_${appId.name.lowercase()}")
                        ) {
                            BuiltInAppIcon(appId = appId, osMode = DesktopOs.UBUNTU, linuxFlavor = flavor, size = 38.dp)
                        }
                    }

                    pinnedApps.forEach { app ->
                        UbuntuDashIconButton(
                            isRunning = false,
                            isFocused = false,
                            horizontalBar = true,
                            onClick = { onLaunchApp(app) }
                        ) {
                            AndroidAppIcon(app = app, size = 38.dp)
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(tokens.hoverFill)
                            .clickable(onClick = onOpenOsSwitcher)
                            .testTag("ubuntu_os_switcher_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Switch OS",
                            tint = tokens.onShell
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (uiState.isStartLauncherOpen) tokens.accent.copy(alpha = 0.25f) else Color.Transparent)
                            .clickable(onClick = onToggleShowApps)
                            .testTag("ubuntu_show_apps_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "Show Applications",
                            tint = tokens.onShell,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UbuntuDashIconButton(
    isRunning: Boolean,
    isFocused: Boolean,
    horizontalBar: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val tokens = LocalOsTokens.current
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isFocused) tokens.hoverFill else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
        if (isRunning) {
            Box(
                modifier = Modifier
                    .align(if (horizontalBar) Alignment.CenterStart else Alignment.BottomCenter)
                    .padding(start = if (horizontalBar) 2.dp else 0.dp, bottom = if (horizontalBar) 0.dp else 2.dp)
                    .size(if (horizontalBar) 5.dp else 6.dp)
                    .clip(CircleShape)
                    .background(tokens.accent)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UbuntuAppGridOverlay(
    uiState: DesktopUiState,
    onSearchChange: (String) -> Unit,
    onOpenBuiltIn: (BuiltInAppId) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onTogglePin: (String) -> Unit,
    onSwitchFlavor: (LinuxFlavor) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalOsTokens.current
    val flavor = uiState.preferences.linuxFlavor

    AnimatedVisibility(
        visible = uiState.isStartLauncherOpen,
        enter = fadeIn() + scaleIn(initialScale = 0.96f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE81C141E))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 24.dp, vertical = 48.dp)
                .testTag("ubuntu_app_grid_overlay"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxSize()
                    .clickable(enabled = false) {},
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LinuxFlavor.entries.forEach { f ->
                            val active = f == flavor
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSwitchFlavor(f) },
                                color = if (active) tokens.accent else Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = f.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Applications", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                    placeholder = { Text("Type to search applications...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                val q = uiState.searchQuery.trim()
                val builtIns = BuiltInAppId.entries.filter {
                    q.isEmpty() || it.titleFor(DesktopOs.UBUNTU, flavor).contains(q, ignoreCase = true)
                }
                val installed = uiState.installedApps.filter {
                    q.isEmpty() || it.label.contains(q, ignoreCase = true)
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 96.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(builtIns, key = { "ubuntu_builtin_${it.name}" }) { appId ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenBuiltIn(appId) }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BuiltInAppIcon(appId = appId, osMode = DesktopOs.UBUNTU, linuxFlavor = flavor, size = 52.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = appId.titleFor(DesktopOs.UBUNTU, flavor),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    items(installed, key = { "ubuntu_app_${it.packageName}" }) { app ->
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
                            AndroidAppIcon(app = app, size = 52.dp)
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
