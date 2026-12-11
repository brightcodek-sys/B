package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BuiltInAppId
import com.example.model.DesktopOs
import com.example.model.InstalledApp
import com.example.model.LinuxFlavor
import com.example.ui.theme.DebianRedAccent
import com.example.ui.theme.LocalOsTokens
import com.example.ui.theme.MacBlue
import com.example.ui.theme.UbuntuOrange
import com.example.ui.theme.Win11BlueLight

@Composable
fun DesktopWallpaperLayer(
    osMode: DesktopOs,
    customWallpaperUri: String?,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val defaultRes = when (osMode) {
        DesktopOs.WINDOWS_11 -> R.drawable.img_wallpaper_win11_1796996967869
        DesktopOs.MAC_OS -> R.drawable.img_wallpaper_macos_1796996968690
        DesktopOs.UBUNTU -> R.drawable.img_wallpaper_ubuntu_1796996969087
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (!customWallpaperUri.isNullOrBlank()) {
            AsyncImage(
                model = customWallpaperUri,
                contentDescription = "Custom desktop wallpaper",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(id = defaultRes),
                contentDescription = "${osMode.displayName} desktop wallpaper",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Subtle atmospheric readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(Color(0x28000000), Color(0x10000000), Color(0x38000000))
                        } else {
                            listOf(Color(0x12FFFFFF), Color.Transparent, Color(0x1C000000))
                        }
                    )
                )
        )
    }
}

@Composable
fun OsLogoEmblem(
    osMode: DesktopOs,
    linuxFlavor: LinuxFlavor = LinuxFlavor.UBUNTU,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        when (osMode) {
            DesktopOs.WINDOWS_11 -> {
                val gap = w * 0.08f
                val tile = (w - gap) / 2f
                val r = CornerRadius(w * 0.06f, w * 0.06f)
                drawRoundRect(Color(0xFF4CC2FF), Offset(0f, 0f), Size(tile, tile), r)
                drawRoundRect(Color(0xFF0078D4), Offset(tile + gap, 0f), Size(tile, tile), r)
                drawRoundRect(Color(0xFF0078D4), Offset(0f, tile + gap), Size(tile, tile), r)
                drawRoundRect(Color(0xFF005A9E), Offset(tile + gap, tile + gap), Size(tile, tile), r)
            }
            DesktopOs.MAC_OS -> {
                val r = CornerRadius(w * 0.24f, w * 0.24f)
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF60B2FF), Color(0xFF0A66FF))),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = r
                )
                // Split Finder-inspired subtle face lines
                drawLine(
                    color = Color.White.copy(alpha = 0.9f),
                    start = Offset(w * 0.52f, h * 0.16f),
                    end = Offset(w * 0.48f, h * 0.84f),
                    strokeWidth = w * 0.06f
                )
                drawArc(
                    color = Color.White,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.34f),
                    size = Size(w * 0.52f, h * 0.42f),
                    style = Stroke(width = w * 0.07f)
                )
            }
            DesktopOs.UBUNTU -> {
                val bg = if (linuxFlavor == LinuxFlavor.UBUNTU) UbuntuOrange else DebianRedAccent
                drawCircle(color = bg, radius = w / 2f)
                drawCircle(
                    color = Color.White,
                    radius = w * 0.26f,
                    style = Stroke(width = w * 0.09f)
                )
                val nodeR = w * 0.08f
                drawCircle(Color.White, nodeR, Offset(w * 0.5f, h * 0.16f))
                drawCircle(Color.White, nodeR, Offset(w * 0.21f, h * 0.67f))
                drawCircle(Color.White, nodeR, Offset(w * 0.79f, h * 0.67f))
            }
        }
    }
}

@Composable
fun BuiltInAppIcon(
    appId: BuiltInAppId,
    osMode: DesktopOs,
    linuxFlavor: LinuxFlavor = LinuxFlavor.UBUNTU,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val (bgColors, icon) = builtInAppVisuals(appId, osMode, linuxFlavor)
    val corner = when (osMode) {
        DesktopOs.WINDOWS_11 -> 10.dp
        DesktopOs.MAC_OS -> 12.dp
        DesktopOs.UBUNTU -> 12.dp
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(Brush.linearGradient(bgColors))
            .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(corner)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = appId.titleFor(osMode, linuxFlavor),
            tint = Color.White,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

private fun builtInAppVisuals(
    appId: BuiltInAppId,
    osMode: DesktopOs,
    linuxFlavor: LinuxFlavor
): Pair<List<Color>, ImageVector> = when (appId) {
    BuiltInAppId.FILES -> when (osMode) {
        DesktopOs.WINDOWS_11 -> listOf(Color(0xFFFBBF24), Color(0xFFD97706)) to Icons.Rounded.Folder
        DesktopOs.MAC_OS -> listOf(Color(0xFF38BDF8), Color(0xFF0284C7)) to Icons.Rounded.Folder
        DesktopOs.UBUNTU -> listOf(
            if (linuxFlavor == LinuxFlavor.UBUNTU) Color(0xFFF97316) else Color(0xFFE11D48),
            if (linuxFlavor == LinuxFlavor.UBUNTU) Color(0xFFC2410C) else Color(0xFF9F1239)
        ) to Icons.Rounded.Folder
    }
    BuiltInAppId.TERMINAL -> when (osMode) {
        DesktopOs.WINDOWS_11 -> listOf(Color(0xFF0284C7), Color(0xFF1E3A8A)) to Icons.Rounded.Terminal
        DesktopOs.MAC_OS -> listOf(Color(0xFF27272A), Color(0xFF09090B)) to Icons.Rounded.Terminal
        DesktopOs.UBUNTU -> listOf(Color(0xFF77216F), Color(0xFF2C001E)) to Icons.Rounded.Terminal
    }
    BuiltInAppId.BROWSER -> when (osMode) {
        DesktopOs.WINDOWS_11 -> listOf(Color(0xFF38BDF8), Color(0xFF0F766E)) to Icons.Rounded.Language
        DesktopOs.MAC_OS -> listOf(Color(0xFF60A5FA), Color(0xFF2563EB)) to Icons.Rounded.Language
        DesktopOs.UBUNTU -> listOf(Color(0xFFFB923C), Color(0xFFEA580C)) to Icons.Rounded.Language
    }
    BuiltInAppId.NOTES -> listOf(Color(0xFF34D399), Color(0xFF059669)) to Icons.Rounded.Description
    BuiltInAppId.CALCULATOR -> listOf(Color(0xFFF59E0B), Color(0xFFB45309)) to Icons.Rounded.Calculate
    BuiltInAppId.SYSTEM_MONITOR -> listOf(Color(0xFF818CF8), Color(0xFF4F46E5)) to Icons.Rounded.BarChart
    BuiltInAppId.APPS_CENTER -> listOf(Color(0xFFA855F7), Color(0xFF6D28D9)) to Icons.Rounded.Apps
    BuiltInAppId.SETTINGS -> listOf(Color(0xFF64748B), Color(0xFF334155)) to Icons.Rounded.Settings
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopShortcutsGrid(
    osMode: DesktopOs,
    linuxFlavor: LinuxFlavor,
    pinnedApps: List<InstalledApp>,
    onOpenBuiltIn: (BuiltInAppId) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onTogglePin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val desktopBuiltIns = listOf(
        BuiltInAppId.FILES,
        BuiltInAppId.TERMINAL,
        BuiltInAppId.BROWSER,
        BuiltInAppId.NOTES,
        BuiltInAppId.SYSTEM_MONITOR,
        BuiltInAppId.APPS_CENTER,
        BuiltInAppId.SETTINGS
    )

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 86.dp),
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(desktopBuiltIns, key = { it.name }) { appId ->
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenBuiltIn(appId) }
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .testTag("desktop_shortcut_${appId.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BuiltInAppIcon(appId = appId, osMode = osMode, linuxFlavor = linuxFlavor, size = 48.dp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = appId.titleFor(osMode, linuxFlavor),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        items(pinnedApps, key = { it.packageName }) { app ->
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .combinedClickable(
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onTogglePin(app.packageName) }
                    )
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .testTag("desktop_app_${app.packageName}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AndroidAppIcon(app = app, size = 48.dp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun AndroidAppIcon(
    app: InstalledApp,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    if (app.icon != null) {
        Image(
            bitmap = app.icon,
            contentDescription = app.label,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(11.dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Computer,
                contentDescription = app.label,
                tint = Color.White,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

@Composable
fun SpotlightCommandOverlay(
    visible: Boolean,
    osMode: DesktopOs,
    linuxFlavor: LinuxFlavor,
    searchQuery: String,
    installedApps: List<InstalledApp>,
    onSearchChange: (String) -> Unit,
    onOpenBuiltIn: (BuiltInAppId) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onSwitchOs: (DesktopOs) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalOsTokens.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.96f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.36f))
                .clickable(onClick = onDismiss)
                .padding(top = 72.dp, start = 20.dp, end = 20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(16.dp),
                color = tokens.windowChrome,
                border = BorderStroke(1.dp, tokens.shellBorder),
                tonalElevation = 12.dp,
                shadowElevation = 24.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spotlight_search_input"),
                        placeholder = {
                            Text(
                                text = when (osMode) {
                                    DesktopOs.WINDOWS_11 -> "Search apps, settings, or switch OS..."
                                    DesktopOs.MAC_OS -> "Spotlight Search — Apps, Tools, OS Mode"
                                    DesktopOs.UBUNTU -> "Type to search GNOME applications & commands..."
                                }
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = "Search")
                        },
                        trailingIcon = {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close search")
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.accent,
                            unfocusedBorderColor = tokens.shellBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    val q = searchQuery.trim()
                    val matchingBuiltIns = BuiltInAppId.entries.filter {
                        q.isEmpty() || it.titleFor(osMode, linuxFlavor).contains(q, ignoreCase = true)
                    }
                    val matchingApps = installedApps.filter {
                        q.isEmpty() || it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
                    }.take(16)

                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (q.isEmpty() || "windows macos ubuntu debian switch".contains(q, ignoreCase = true)) {
                            item {
                                Text(
                                    text = "Instant OS Switch",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.onShellMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DesktopOs.entries.forEach { os ->
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onSwitchOs(os) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (os == osMode) tokens.accent.copy(alpha = 0.22f) else tokens.hoverFill,
                                            border = BorderStroke(
                                                1.dp,
                                                if (os == osMode) tokens.accent else tokens.shellBorder
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OsLogoEmblem(osMode = os, size = 18.dp)
                                                Text(
                                                    text = os.shortName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = tokens.onShell,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (matchingBuiltIns.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Workstation Apps",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.onShellMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            items(matchingBuiltIns, key = { it.name }) { appId ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenBuiltIn(appId) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    BuiltInAppIcon(appId = appId, osMode = osMode, linuxFlavor = linuxFlavor, size = 32.dp)
                                    Text(
                                        text = appId.titleFor(osMode, linuxFlavor),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.onShell,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "Windowed",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.accent
                                    )
                                }
                            }
                        }

                        if (matchingApps.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Installed Tablet Apps",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.onShellMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            items(matchingApps, key = { it.packageName }) { app ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onLaunchApp(app) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AndroidAppIcon(app = app, size = 32.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = tokens.onShell,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = app.packageName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.onShellMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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
}

@Composable
fun OsSwitcherModal(
    visible: Boolean,
    activeOs: DesktopOs,
    linuxFlavor: LinuxFlavor,
    onSelectOs: (DesktopOs) -> Unit,
    onSelectLinuxFlavor: (LinuxFlavor) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalOsTokens.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + scaleOut(targetScale = 0.94f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.52f))
                .clickable(onClick = onDismiss)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(20.dp),
                color = tokens.windowChrome,
                border = BorderStroke(1.dp, tokens.shellBorder),
                shadowElevation = 28.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Choose Desktop Environment",
                                style = MaterialTheme.typography.titleLarge,
                                color = tokens.onShell
                            )
                            Text(
                                text = "Transform your tablet into Windows 11, macOS, or Linux PC",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.onShellMuted
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close OS switcher", tint = tokens.onShell)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopOs.entries.forEach { os ->
                            val selected = os == activeOs
                            val accentColor = when (os) {
                                DesktopOs.WINDOWS_11 -> Win11BlueLight
                                DesktopOs.MAC_OS -> MacBlue
                                DesktopOs.UBUNTU -> if (linuxFlavor == LinuxFlavor.UBUNTU) UbuntuOrange else DebianRedAccent
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectOs(os) }
                                    .testTag("os_switch_card_${os.name.lowercase()}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) accentColor.copy(alpha = 0.16f) else tokens.hoverFill,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) accentColor else tokens.shellBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    OsLogoEmblem(osMode = os, linuxFlavor = linuxFlavor, size = 38.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = if (os == DesktopOs.UBUNTU) linuxFlavor.displayName else os.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = tokens.onShell
                                            )
                                            Text(
                                                text = os.versionTag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accentColor
                                            )
                                        }
                                        Text(
                                            text = os.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.onShellMuted
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Active OS",
                                            tint = accentColor
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = tokens.shellBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Linux Distribution Flavor",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.onShellMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LinuxFlavor.entries.forEach { flavor ->
                                val isSel = linuxFlavor == flavor && activeOs == DesktopOs.UBUNTU
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onSelectLinuxFlavor(flavor) }
                                        .testTag("linux_flavor_${flavor.name.lowercase()}"),
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSel) {
                                        (if (flavor == LinuxFlavor.UBUNTU) UbuntuOrange else DebianRedAccent).copy(alpha = 0.25f)
                                    } else tokens.hoverFill,
                                    border = BorderStroke(1.dp, tokens.shellBorder)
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
                }
            }
        }
    }
}

@Composable
fun PinAppHintChip(isPinned: Boolean) {
    val tokens = LocalOsTokens.current
    Icon(
        imageVector = Icons.Rounded.PushPin,
        contentDescription = if (isPinned) "Pinned" else "Pin to desktop",
        tint = if (isPinned) tokens.accent else tokens.onShellMuted,
        modifier = Modifier.size(16.dp)
    )
}
