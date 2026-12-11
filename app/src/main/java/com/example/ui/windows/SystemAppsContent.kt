package com.example.ui.windows

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DesktopOs
import com.example.model.InstalledApp
import com.example.model.LinuxFlavor
import com.example.ui.components.AndroidAppIcon
import com.example.ui.components.OsLogoEmblem
import com.example.ui.theme.LocalOsTokens
import com.example.viewmodel.DesktopUiState
import java.util.Locale

@Composable
fun SystemMonitorContent(uiState: DesktopUiState) {
    val tokens = LocalOsTokens.current
    val tel = uiState.telemetry
    val ramRatio = if (tel.totalRamMb > 0) (tel.usedRamMb.toFloat() / tel.totalRamMb.toFloat()).coerceIn(0f, 1f) else 0f
    val storageRatio = if (tel.totalStorageGb > 0) ((tel.totalStorageGb - tel.freeStorageGb) / tel.totalStorageGb).toFloat().coerceIn(0f, 1f) else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Hardware & System Telemetry",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = tokens.onShell
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TelemetryCard(
                title = "RAM Memory",
                value = "${tel.usedRamMb} / ${tel.totalRamMb} MB",
                progress = ramRatio,
                icon = Icons.Rounded.Memory,
                modifier = Modifier.weight(1f)
            )
            TelemetryCard(
                title = "Internal Storage",
                value = String.format(Locale.US, "%.1f GB free of %.1f GB", tel.freeStorageGb, tel.totalStorageGb),
                progress = storageRatio,
                icon = Icons.Rounded.Storage,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TelemetryCard(
                title = "Battery Power",
                value = "${tel.batteryPercent}% • ${if (tel.isCharging) "Charging" else "On Battery"}",
                progress = tel.batteryPercent / 100f,
                icon = if (tel.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                modifier = Modifier.weight(1f)
            )
            TelemetryCard(
                title = "Network",
                value = if (tel.isOnline) "${tel.connectionLabel} (Online)" else "Offline",
                progress = if (tel.isOnline) 1f else 0f,
                icon = Icons.Rounded.Wifi,
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = tokens.hoverFill,
            border = BorderStroke(1.dp, tokens.windowBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Workstation Environment", style = MaterialTheme.typography.titleSmall, color = tokens.onShell)
                InfoRow("Device", tel.deviceModel)
                InfoRow("CPU Cores", "${tel.cpuCores} Logical Processors")
                InfoRow("Active Shell", if (uiState.preferences.activeOs == DesktopOs.UBUNTU) uiState.preferences.linuxFlavor.displayName else uiState.preferences.activeOs.displayName)
                InfoRow("Host Runtime", tel.androidVersion)
                InfoRow("Installed Packages", "${uiState.installedApps.size} launchable apps")
            }
        }
    }
}

@Composable
private fun TelemetryCard(
    title: String,
    value: String,
    progress: Float,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    val tokens = LocalOsTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = tokens.hoverFill,
        border = BorderStroke(1.dp, tokens.windowBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = title, tint = tokens.accent, modifier = Modifier.size(18.dp))
                Text(title, style = MaterialTheme.typography.labelLarge, color = tokens.onShell)
            }
            Text(value, style = MaterialTheme.typography.bodySmall, color = tokens.onShellMuted)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = tokens.accent
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val tokens = LocalOsTokens.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = tokens.onShellMuted)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = tokens.onShell)
    }
}

@Composable
fun AppsCenterContent(
    uiState: DesktopUiState,
    onLaunchApp: (InstalledApp) -> Unit,
    onTogglePin: (String) -> Unit,
    onRefresh: () -> Unit
) {
    val tokens = LocalOsTokens.current
    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("All") }

    val filtered = remember(uiState.installedApps, uiState.preferences.pinnedPackages, query, filterMode) {
        uiState.installedApps.filter { app ->
            val matchesQuery = query.isBlank() || app.label.contains(query, ignoreCase = true) || app.packageName.contains(query, ignoreCase = true)
            val matchesTab = when (filterMode) {
                "Pinned" -> uiState.preferences.pinnedPackages.contains(app.packageName)
                "User" -> !app.isSystemApp
                else -> true
            }
            matchesQuery && matchesTab
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Search ${uiState.installedApps.size} installed apps") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search apps") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            IconButton(onClick = onRefresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh apps", tint = tokens.onShell)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "User", "Pinned").forEach { tab ->
                val active = filterMode == tab
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { filterMode = tab },
                    color = if (active) tokens.accent.copy(alpha = 0.22f) else tokens.hoverFill,
                    border = BorderStroke(1.dp, if (active) tokens.accent else tokens.windowBorder),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = tab,
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.onShell,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (uiState.isLoadingApps) "Scanning installed packages..." else "No matching applications found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.onShellMuted
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    val isPinned = uiState.preferences.pinnedPackages.contains(app.packageName)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onLaunchApp(app) },
                        shape = RoundedCornerShape(10.dp),
                        color = tokens.hoverFill
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AndroidAppIcon(app = app, size = 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = tokens.onShell, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = tokens.onShellMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { onTogglePin(app.packageName) }) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = if (isPinned) "Unpin from Desktop" else "Pin to Desktop",
                                    tint = if (isPinned) tokens.accent else tokens.onShellMuted,
                                    modifier = Modifier.size(18.dp)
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
fun SettingsContent(
    uiState: DesktopUiState,
    onSwitchOs: (DesktopOs) -> Unit,
    onSwitchLinuxFlavor: (LinuxFlavor) -> Unit,
    onToggleDarkMode: () -> Unit,
    onSet24HourClock: (Boolean) -> Unit,
    onSetShowDesktopIcons: (Boolean) -> Unit,
    onSetWin11Centered: (Boolean) -> Unit,
    onSetCustomWallpaper: (Uri?) -> Unit,
    onOpenDefaultLauncherSettings: () -> Unit
) {
    val tokens = LocalOsTokens.current
    val prefs = uiState.preferences

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) onSetCustomWallpaper(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Desktop OS Environment",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = tokens.onShell
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DesktopOs.entries.forEach { os ->
                val selected = prefs.activeOs == os
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSwitchOs(os) }
                        .testTag("settings_os_${os.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) tokens.accent.copy(alpha = 0.2f) else tokens.hoverFill,
                    border = BorderStroke(1.dp, if (selected) tokens.accent else tokens.windowBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OsLogoEmblem(osMode = os, linuxFlavor = prefs.linuxFlavor, size = 30.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(os.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = tokens.onShell)
                            Text(os.subtitle, style = MaterialTheme.typography.labelSmall, color = tokens.onShellMuted)
                        }
                        if (selected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = tokens.accent)
                        }
                    }
                }
            }
        }

        // Linux Flavor selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Linux Distribution Flavor", style = MaterialTheme.typography.bodyMedium, color = tokens.onShell)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LinuxFlavor.entries.forEach { flavor ->
                    val isSel = prefs.linuxFlavor == flavor
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSwitchLinuxFlavor(flavor) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSel) tokens.accent.copy(alpha = 0.22f) else tokens.hoverFill,
                        border = BorderStroke(1.dp, if (isSel) tokens.accent else tokens.windowBorder)
                    ) {
                        Text(
                            text = if (flavor == LinuxFlavor.UBUNTU) "Ubuntu" else "Debian",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.onShell,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = tokens.windowBorder)

        Text(
            text = "Appearance & Taskbar",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = tokens.onShell
        )

        SettingToggleRow("Dark Mode Desktop Theme", prefs.isDarkMode) { onToggleDarkMode() }
        SettingToggleRow("Show Desktop Shortcut Icons", prefs.showDesktopIcons) { onSetShowDesktopIcons(!prefs.showDesktopIcons) }
        SettingToggleRow("Use 24-Hour Clock", prefs.use24HourClock) { onSet24HourClock(!prefs.use24HourClock) }
        SettingToggleRow("Windows 11 Centered Taskbar", prefs.win11CenteredTaskbar) { onSetWin11Centered(!prefs.win11CenteredTaskbar) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Wallpaper, contentDescription = "Custom wallpaper", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pick Wallpaper")
            }
            if (prefs.customWallpaperUri != null) {
                OutlinedButton(
                    onClick = { onSetCustomWallpaper(null) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset Default")
                }
            }
        }

        HorizontalDivider(color = tokens.windowBorder)

        Button(
            onClick = onOpenDefaultLauncherSettings,
            modifier = Modifier.fillMaxWidth().testTag("set_default_launcher_button"),
            colors = ButtonDefaults.buttonColors(containerColor = tokens.accent)
        ) {
            Icon(Icons.Rounded.Home, contentDescription = "Home Launcher", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Set DeckOS as Default Tablet Home Launcher")
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val tokens = LocalOsTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = tokens.onShell)
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
