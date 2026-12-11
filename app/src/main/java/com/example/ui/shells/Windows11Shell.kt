package com.example.ui.shells

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.model.DesktopWindow
import com.example.model.InstalledApp
import com.example.model.LinuxFlavor
import com.example.ui.components.AndroidAppIcon
import com.example.ui.components.BuiltInAppIcon
import com.example.ui.components.OsLogoEmblem
import com.example.ui.theme.LocalOsTokens
import com.example.viewmodel.DesktopUiState

@Composable
fun Windows11Taskbar(
    uiState: DesktopUiState,
    isCompact: Boolean,
    onToggleStart: () -> Unit,
    onToggleSearch: () -> Unit,
    onOpenBuiltIn: (BuiltInAppId) -> Unit,
    onFocusWindow: (String) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onToggleQuickSettings: () -> Unit,
    onToggleOsSwitcher: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalOsTokens.current
    val prefs = uiState.preferences
    val pinnedBarBuiltIns = remember(isCompact) {
        if (isCompact) {
            listOf(BuiltInAppId.FILES, BuiltInAppId.BROWSER, BuiltInAppId.TERMINAL)
        } else {
            listOf(
                BuiltInAppId.FILES,
                BuiltInAppId.BROWSER,
                BuiltInAppId.TERMINAL,
                BuiltInAppId.NOTES,
                BuiltInAppId.SETTINGS
            )
        }
    }
    val pinnedAndroidApps = remember(uiState.installedApps, prefs.pinnedPackages) {
        uiState.installedApps.filter { prefs.pinnedPackages.contains(it.packageName) }.take(if (isCompact) 2 else 4)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = tokens.shellGlass,
        border = BorderStroke(0.75.dp, tokens.shellBorder),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.navigationBars)
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Spacer when centered taskbar enabled on tablet/medium/expanded
            if (prefs.win11CenteredTaskbar && !isCompact) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleOsSwitcher)
                            .testTag("win11_os_switcher_pill"),
                        color = tokens.hoverFill,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Switch OS",
                                tint = tokens.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Win 11",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.onShell
                            )
                        }
                    }
                }
            }

            // Center / Left Taskbar Icons
            Row(
                modifier = Modifier
                    .let { if (isCompact || !prefs.win11CenteredTaskbar) it.weight(1f) else it }
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Start Button
                TaskbarButtonWrapper(
                    isActive = uiState.isStartLauncherOpen,
                    hasDot = false,
                    onClick = onToggleStart,
                    modifier = Modifier.testTag("win11_start_button")
                ) {
                    OsLogoEmblem(osMode = DesktopOs.WINDOWS_11, size = 22.dp)
                }

                // Search Pill
                if (!isCompact) {
                    Surface(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .clickable(onClick = onToggleSearch)
                            .testTag("win11_search_button"),
                        color = tokens.hoverFill,
                        border = BorderStroke(0.75.dp, tokens.shellBorder),
                        shape = RoundedCornerShape(17.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = tokens.onShellMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Search",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.onShellMuted
                            )
                        }
                    }
                } else {
                    TaskbarButtonWrapper(
                        isActive = uiState.isSpotlightOpen,
                        hasDot = false,
                        onClick = onToggleSearch
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = tokens.onShell,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Built-in Pinned & Running Windows
                val extraRunning = uiState.windows.filter { win -> pinnedBarBuiltIns.none { it == win.appId } }
                pinnedBarBuiltIns.forEach { appId ->
                    val matchingWindow = uiState.windows.firstOrNull { it.appId == appId }
                    val isFocused = matchingWindow != null && uiState.activeWindowId == matchingWindow.id
                    TaskbarButtonWrapper(
                        isActive = isFocused,
                        hasDot = matchingWindow != null,
                        onClick = {
                            if (matchingWindow != null) onFocusWindow(matchingWindow.id)
                            else onOpenBuiltIn(appId)
                        },
                        modifier = Modifier.testTag("win11_taskbar_${appId.name.lowercase()}")
                    ) {
                        BuiltInAppIcon(appId = appId, osMode = DesktopOs.WINDOWS_11, size = 28.dp)
                    }
                }

                extraRunning.forEach { win ->
                    val isFocused = uiState.activeWindowId == win.id
                    TaskbarButtonWrapper(
                        isActive = isFocused,
                        hasDot = true,
                        onClick = { onFocusWindow(win.id) }
                    ) {
                        BuiltInAppIcon(appId = win.appId, osMode = DesktopOs.WINDOWS_11, size = 28.dp)
                    }
                }

                pinnedAndroidApps.forEach { app ->
                    TaskbarButtonWrapper(
                        isActive = false,
                        hasDot = false,
                        onClick = { onLaunchApp(app) }
                    ) {
                        AndroidAppIcon(app = app, size = 28.dp)
                    }
                }
            }

            if (prefs.win11CenteredTaskbar && !isCompact) {
                Spacer(modifier = Modifier.weight(1f))
            }

            // System Tray (Wi-Fi, Battery, Date/Time)
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleQuickSettings)
                    .testTag("win11_system_tray"),
                color = if (uiState.isQuickSettingsOpen) tokens.hoverFill else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.telemetry.isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = uiState.telemetry.connectionLabel,
                        tint = tokens.onShell,
                        modifier = Modifier.size(16.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (uiState.telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = "Battery ${uiState.telemetry.batteryPercent}%",
                            tint = tokens.onShell,
                            modifier = Modifier.size(16.dp)
                        )
                        if (!isCompact) {
                            Text(
                                text = "${uiState.telemetry.batteryPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onShell
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = uiState.telemetry.formattedTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.onShell,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = uiState.telemetry.formattedDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.onShellMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskbarButtonWrapper(
    isActive: Boolean,
    hasDot: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val tokens = LocalOsTokens.current
    Box(
        modifier = modifier
            .size(width = 44.dp, height = 42.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) tokens.hoverFill else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
        if (hasDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
                    .width(if (isActive) 16.dp else 6.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(if (isActive) tokens.accent else tokens.onShellMuted)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Windows11StartMenu(
    uiState: DesktopUiState,
    onSearchChange: (String) -> Unit,
    onOpenBuiltIn: (BuiltInAppId) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onTogglePin: (String) -> Unit,
    onSwitchOsPrompt: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalOsTokens.current
    var showAllApps by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = uiState.isStartLauncherOpen,
        enter = fadeIn() + slideInVertically { it / 4 },
        exit = fadeOut() + slideOutVertically { it / 4 }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onDismiss)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = if (uiState.preferences.win11CenteredTaskbar) Alignment.BottomCenter else Alignment.BottomStart
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .heightIn(max = 540.dp)
                    .clickable(enabled = false) {}
                    .testTag("win11_start_menu"),
                shape = RoundedCornerShape(16.dp),
                color = tokens.windowChrome,
                border = BorderStroke(1.dp, tokens.shellBorder),
                shadowElevation = 24.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(18.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search for apps, settings, and documents") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = tokens.accent,
                                unfocusedBorderColor = tokens.shellBorder
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (showAllApps || uiState.searchQuery.isNotBlank()) "All Apps" else "Pinned",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.onShell
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { showAllApps = !showAllApps },
                                color = tokens.hoverFill,
                                border = BorderStroke(0.75.dp, tokens.shellBorder),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (showAllApps) "< Back" else "All apps >",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.onShell,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val q = uiState.searchQuery.trim()
                        val filteredInstalled = uiState.installedApps.filter {
                            q.isEmpty() || it.label.contains(q, ignoreCase = true)
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 84.dp),
                            modifier = Modifier.heightIn(min = 180.dp, max = 300.dp),
                            contentPadding = PaddingValues(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!showAllApps && q.isEmpty()) {
                                items(BuiltInAppId.entries, key = { it.name }) { appId ->
                                    Column(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onOpenBuiltIn(appId) }
                                            .padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        BuiltInAppIcon(appId = appId, osMode = DesktopOs.WINDOWS_11, size = 38.dp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = appId.winTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tokens.onShell,
                                            maxLines = 2,
                                            textAlign = TextAlign.Center,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            val displayedApps = if (showAllApps || q.isNotBlank()) filteredInstalled else {
                                val pinned = filteredInstalled.filter { uiState.preferences.pinnedPackages.contains(it.packageName) }
                                if (pinned.isNotEmpty()) pinned else filteredInstalled.take(8)
                            }
                            items(displayedApps, key = { it.packageName }) { app ->
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .combinedClickable(
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = { onTogglePin(app.packageName) }
                                        )
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AndroidAppIcon(app = app, size = 38.dp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.onShell,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Bottom User & Power / OS Switch Footer
                    HorizontalDivider(color = tokens.shellBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(tokens.shellGlass.copy(alpha = 0.7f))
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(tokens.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("D", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("DeckOS Admin", style = MaterialTheme.typography.labelMedium, color = tokens.onShell)
                                Text(uiState.telemetry.deviceModel, style = MaterialTheme.typography.labelSmall, color = tokens.onShellMuted)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onOpenBuiltIn(BuiltInAppId.SETTINGS) },
                                color = tokens.hoverFill,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Settings,
                                    contentDescription = "Settings",
                                    tint = tokens.onShell,
                                    modifier = Modifier.padding(8.dp).size(18.dp)
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onSwitchOsPrompt),
                                color = tokens.hoverFill,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.PowerSettingsNew,
                                        contentDescription = "Switch OS",
                                        tint = tokens.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text("Switch OS", style = MaterialTheme.typography.labelSmall, color = tokens.onShell)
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
fun QuickSettingsFlyout(
    uiState: DesktopUiState,
    alignment: Alignment,
    onToggleDarkMode: () -> Unit,
    onToggleDesktopIcons: () -> Unit,
    onToggleCenteredTaskbar: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenSettingsWindow: () -> Unit,
    onOpenOsSwitcher: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalOsTokens.current
    AnimatedVisibility(
        visible = uiState.isQuickSettingsOpen,
        enter = fadeIn() + scaleIn(initialScale = 0.95f),
        exit = fadeOut() + scaleOut(targetScale = 0.95f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onDismiss)
                .padding(14.dp),
            contentAlignment = alignment
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
                    .testTag("quick_settings_flyout"),
                shape = RoundedCornerShape(16.dp),
                color = tokens.windowChrome,
                border = BorderStroke(1.dp, tokens.shellBorder),
                shadowElevation = 24.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = when (uiState.preferences.activeOs) {
                            DesktopOs.WINDOWS_11 -> "Quick Settings"
                            DesktopOs.MAC_OS -> "Control Center"
                            DesktopOs.UBUNTU -> "System Menu"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.onShell
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickToggleTile(
                            label = uiState.telemetry.connectionLabel,
                            icon = if (uiState.telemetry.isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                            isActive = uiState.telemetry.isOnline,
                            onClick = onOpenWifiSettings,
                            modifier = Modifier.weight(1f)
                        )
                        QuickToggleTile(
                            label = if (uiState.preferences.isDarkMode) "Dark Mode" else "Light Mode",
                            icon = if (uiState.preferences.isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            isActive = uiState.preferences.isDarkMode,
                            onClick = onToggleDarkMode,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickToggleTile(
                            label = "Desktop Icons",
                            icon = Icons.Rounded.DesktopWindows,
                            isActive = uiState.preferences.showDesktopIcons,
                            onClick = onToggleDesktopIcons,
                            modifier = Modifier.weight(1f)
                        )
                        if (uiState.preferences.activeOs == DesktopOs.WINDOWS_11) {
                            QuickToggleTile(
                                label = if (uiState.preferences.win11CenteredTaskbar) "Center Bar" else "Left Bar",
                                icon = Icons.Rounded.FormatAlignCenter,
                                isActive = uiState.preferences.win11CenteredTaskbar,
                                onClick = onToggleCenteredTaskbar,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            QuickToggleTile(
                                label = "Switch OS",
                                icon = Icons.Rounded.SwapHoriz,
                                isActive = true,
                                onClick = onOpenOsSwitcher,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider(color = tokens.shellBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                contentDescription = "Battery",
                                tint = tokens.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${uiState.telemetry.batteryPercent}% • ${uiState.telemetry.usedRamMb}/${uiState.telemetry.totalRamMb} MB RAM",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onShellMuted
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenOsSwitcher),
                                color = tokens.hoverFill,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "OS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenSettingsWindow),
                                color = tokens.hoverFill,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Settings,
                                    contentDescription = "Open Settings",
                                    tint = tokens.onShell,
                                    modifier = Modifier.padding(6.dp).size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickToggleTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalOsTokens.current
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) tokens.accent.copy(alpha = 0.22f) else tokens.hoverFill,
        border = BorderStroke(1.dp, if (isActive) tokens.accent else tokens.shellBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) tokens.accent else tokens.onShellMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = tokens.onShell,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
