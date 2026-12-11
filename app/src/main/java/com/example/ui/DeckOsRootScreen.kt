package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.BuiltInAppId
import com.example.model.DesktopOs
import com.example.model.LinuxFlavor
import com.example.ui.components.DesktopShortcutsGrid
import com.example.ui.components.DesktopWallpaperLayer
import com.example.ui.components.OsLogoEmblem
import com.example.ui.components.OsSwitcherModal
import com.example.ui.components.SpotlightCommandOverlay
import com.example.ui.shells.MacOsFloatingDock
import com.example.ui.shells.MacOsLaunchpadOverlay
import com.example.ui.shells.MacOsTopMenuBar
import com.example.ui.shells.QuickSettingsFlyout
import com.example.ui.shells.UbuntuAppGridOverlay
import com.example.ui.shells.UbuntuDash
import com.example.ui.shells.UbuntuTopPanel
import com.example.ui.shells.Windows11StartMenu
import com.example.ui.shells.Windows11Taskbar
import com.example.ui.theme.DeckOsTheme
import com.example.ui.theme.LocalOsTokens
import com.example.ui.windows.AppsCenterContent
import com.example.ui.windows.BrowserContent
import com.example.ui.windows.CalculatorContent
import com.example.ui.windows.DesktopWindowsWorkspace
import com.example.ui.windows.FileExplorerContent
import com.example.ui.windows.NotesContent
import com.example.ui.windows.SettingsContent
import com.example.ui.windows.SystemMonitorContent
import com.example.ui.windows.TerminalContent
import com.example.viewmodel.DesktopViewModel
import kotlinx.coroutines.delay

@Composable
fun DeckOsRootScreen(viewModel: DesktopViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = uiState.preferences

    // Auto-clear desktop toast
    LaunchedEffect(uiState.statusToast) {
        if (uiState.statusToast != null) {
            delay(2600L)
            viewModel.clearToast()
        }
    }

    // Intercept Back gestures like a true desktop launcher
    val hasOverlayOrWindow = uiState.isStartLauncherOpen ||
        uiState.isQuickSettingsOpen ||
        uiState.isSpotlightOpen ||
        uiState.isOsSwitcherOpen ||
        uiState.activeWindowId != null

    BackHandler(enabled = hasOverlayOrWindow) {
        when {
            uiState.isOsSwitcherOpen || uiState.isSpotlightOpen || uiState.isQuickSettingsOpen || uiState.isStartLauncherOpen -> {
                viewModel.dismissOverlays()
            }
            uiState.activeWindowId != null -> {
                viewModel.minimizeWindow(uiState.activeWindowId!!)
            }
        }
    }

    DeckOsTheme(
        osMode = prefs.activeOs,
        linuxFlavor = prefs.linuxFlavor,
        darkTheme = prefs.isDarkMode
    ) {
        val tokens = LocalOsTokens.current
        val pinnedApps = remember(uiState.installedApps, prefs.pinnedPackages) {
            uiState.installedApps.filter { prefs.pinnedPackages.contains(it.packageName) }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isCompact = maxWidth < 600.dp

            // 1. Wallpaper Background Layer
            DesktopWallpaperLayer(
                osMode = prefs.activeOs,
                customWallpaperUri = prefs.customWallpaperUri,
                isDark = prefs.isDarkMode
            )

            // 2. Shell Frame & Workspace Area
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar for macOS & Ubuntu
                when (prefs.activeOs) {
                    DesktopOs.MAC_OS -> {
                        MacOsTopMenuBar(
                            uiState = uiState,
                            isCompact = isCompact,
                            onOpenOsSwitcher = viewModel::toggleOsSwitcher,
                            onOpenBuiltIn = viewModel::openBuiltInApp,
                            onToggleLaunchpad = viewModel::toggleStartLauncher,
                            onToggleSpotlight = viewModel::toggleSpotlight,
                            onToggleControlCenter = viewModel::toggleQuickSettings
                        )
                    }
                    DesktopOs.UBUNTU -> {
                        UbuntuTopPanel(
                            uiState = uiState,
                            isCompact = isCompact,
                            onToggleActivities = viewModel::toggleStartLauncher,
                            onToggleSpotlight = viewModel::toggleSpotlight,
                            onToggleQuickSettings = viewModel::toggleQuickSettings,
                            onOpenOsSwitcher = viewModel::toggleOsSwitcher
                        )
                    }
                    DesktopOs.WINDOWS_11 -> {
                        // Windows 11 has no top bar; pad safely for status bar / camera cutout
                        Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars))
                    }
                }

                // Middle Workspace (Desktop Icons + Floating Windows + Ubuntu Left Dash)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (prefs.activeOs == DesktopOs.UBUNTU && !isCompact) {
                        UbuntuDash(
                            uiState = uiState,
                            isCompact = false,
                            onOpenBuiltIn = viewModel::openBuiltInApp,
                            onFocusWindow = viewModel::focusOrRestoreWindow,
                            onLaunchApp = viewModel::launchAndroidApp,
                            onToggleShowApps = viewModel::toggleStartLauncher,
                            onOpenOsSwitcher = viewModel::toggleOsSwitcher
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        // Desktop Icons Grid
                        if (prefs.showDesktopIcons) {
                            DesktopShortcutsGrid(
                                osMode = prefs.activeOs,
                                linuxFlavor = prefs.linuxFlavor,
                                pinnedApps = pinnedApps,
                                onOpenBuiltIn = viewModel::openBuiltInApp,
                                onLaunchApp = viewModel::launchAndroidApp,
                                onTogglePin = viewModel::togglePinPackage,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(
                                        bottom = if (prefs.activeOs == DesktopOs.MAC_OS) 76.dp else 8.dp
                                    )
                            )
                        }

                        // Floating Multi-OS Switcher Chip on Desktop (always accessible on Windows/phone too)
                        if (uiState.windows.none { !it.isMinimized }) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(14.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(onClick = viewModel::toggleOsSwitcher)
                                    .testTag("desktop_os_pill"),
                                shape = RoundedCornerShape(20.dp),
                                color = tokens.shellGlass,
                                border = BorderStroke(1.dp, tokens.shellBorder),
                                shadowElevation = 8.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OsLogoEmblem(
                                        osMode = prefs.activeOs,
                                        linuxFlavor = prefs.linuxFlavor,
                                        size = 18.dp
                                    )
                                    Text(
                                        text = if (prefs.activeOs == DesktopOs.UBUNTU) {
                                            if (prefs.linuxFlavor == LinuxFlavor.UBUNTU) "Ubuntu" else "Debian"
                                        } else prefs.activeOs.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = tokens.onShell
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = "Switch OS",
                                        tint = tokens.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Multi-Window Layer
                        DesktopWindowsWorkspace(
                            windows = uiState.windows,
                            activeWindowId = uiState.activeWindowId,
                            osMode = prefs.activeOs,
                            linuxFlavor = prefs.linuxFlavor,
                            onUpdateBounds = viewModel::updateDesktopBounds,
                            onFocus = viewModel::bringToFront,
                            onMove = viewModel::moveWindow,
                            onResize = viewModel::resizeWindow,
                            onMinimize = viewModel::minimizeWindow,
                            onSnap = viewModel::snapWindow,
                            onClose = viewModel::closeWindow,
                            windowContent = { win ->
                                when (win.appId) {
                                    BuiltInAppId.FILES -> FileExplorerContent(
                                        uiState = uiState,
                                        onOpenFolder = viewModel::openFolder,
                                        onSelectFile = viewModel::selectFile,
                                        onCreateFolder = viewModel::createNewFolder
                                    )
                                    BuiltInAppId.TERMINAL -> TerminalContent(
                                        uiState = uiState,
                                        onExecuteCommand = viewModel::executeTerminalCommand
                                    )
                                    BuiltInAppId.BROWSER -> BrowserContent(
                                        uiState = uiState,
                                        onOpenUrl = viewModel::openWebUrl
                                    )
                                    BuiltInAppId.NOTES -> NotesContent(
                                        notesText = prefs.desktopNotes,
                                        onNotesChange = viewModel::saveNotes
                                    )
                                    BuiltInAppId.CALCULATOR -> CalculatorContent(
                                        uiState = uiState,
                                        onCalcInput = viewModel::onCalcInput
                                    )
                                    BuiltInAppId.SYSTEM_MONITOR -> SystemMonitorContent(uiState = uiState)
                                    BuiltInAppId.APPS_CENTER -> AppsCenterContent(
                                        uiState = uiState,
                                        onLaunchApp = viewModel::launchAndroidApp,
                                        onTogglePin = viewModel::togglePinPackage,
                                        onRefresh = viewModel::refreshInstalledApps
                                    )
                                    BuiltInAppId.SETTINGS -> SettingsContent(
                                        uiState = uiState,
                                        onSwitchOs = viewModel::switchOs,
                                        onSwitchLinuxFlavor = viewModel::setLinuxFlavor,
                                        onToggleDarkMode = viewModel::toggleDarkMode,
                                        onSet24HourClock = viewModel::setUse24HourClock,
                                        onSetShowDesktopIcons = viewModel::setShowDesktopIcons,
                                        onSetWin11Centered = viewModel::setWin11CenteredTaskbar,
                                        onSetCustomWallpaper = viewModel::setCustomWallpaper,
                                        onOpenDefaultLauncherSettings = viewModel::openDefaultHomeSettings
                                    )
                                }
                            }
                        )

                        // Floating macOS Dock inside bottom of workspace
                        if (prefs.activeOs == DesktopOs.MAC_OS) {
                            MacOsFloatingDock(
                                uiState = uiState,
                                isCompact = isCompact,
                                onOpenBuiltIn = viewModel::openBuiltInApp,
                                onFocusWindow = viewModel::focusOrRestoreWindow,
                                onToggleLaunchpad = viewModel::toggleStartLauncher,
                                onLaunchApp = viewModel::launchAndroidApp,
                                onOpenOsSwitcher = viewModel::toggleOsSwitcher,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }

                        // Shell-Specific Overlays (Start Menu / Launchpad / Ubuntu App Grid)
                        when (prefs.activeOs) {
                            DesktopOs.WINDOWS_11 -> {
                                Windows11StartMenu(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onOpenBuiltIn = viewModel::openBuiltInApp,
                                    onLaunchApp = viewModel::launchAndroidApp,
                                    onTogglePin = viewModel::togglePinPackage,
                                    onSwitchOsPrompt = viewModel::toggleOsSwitcher,
                                    onDismiss = viewModel::dismissOverlays
                                )
                            }
                            DesktopOs.MAC_OS -> {
                                MacOsLaunchpadOverlay(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onOpenBuiltIn = viewModel::openBuiltInApp,
                                    onLaunchApp = viewModel::launchAndroidApp,
                                    onTogglePin = viewModel::togglePinPackage,
                                    onDismiss = viewModel::dismissOverlays
                                )
                            }
                            DesktopOs.UBUNTU -> {
                                UbuntuAppGridOverlay(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onOpenBuiltIn = viewModel::openBuiltInApp,
                                    onLaunchApp = viewModel::launchAndroidApp,
                                    onTogglePin = viewModel::togglePinPackage,
                                    onSwitchFlavor = viewModel::setLinuxFlavor,
                                    onDismiss = viewModel::dismissOverlays
                                )
                            }
                        }

                        // Quick Settings / Control Center Flyout
                        QuickSettingsFlyout(
                            uiState = uiState,
                            alignment = if (prefs.activeOs == DesktopOs.WINDOWS_11) Alignment.BottomEnd else Alignment.TopEnd,
                            onToggleDarkMode = viewModel::toggleDarkMode,
                            onToggleDesktopIcons = { viewModel.setShowDesktopIcons(!prefs.showDesktopIcons) },
                            onToggleCenteredTaskbar = { viewModel.setWin11CenteredTaskbar(!prefs.win11CenteredTaskbar) },
                            onOpenWifiSettings = viewModel::openAndroidWifiSettings,
                            onOpenSettingsWindow = { viewModel.openBuiltInApp(BuiltInAppId.SETTINGS) },
                            onOpenOsSwitcher = viewModel::toggleOsSwitcher,
                            onDismiss = viewModel::dismissOverlays
                        )

                        // Status Toast Banner
                        androidx.compose.animation.AnimatedVisibility(
                            visible = uiState.statusToast != null,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = tokens.windowChrome,
                                border = BorderStroke(1.dp, tokens.accent.copy(alpha = 0.6f)),
                                shadowElevation = 10.dp
                            ) {
                                Text(
                                    text = uiState.statusToast.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.onShell,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Bars: Windows 11 Taskbar or Compact Ubuntu Bottom Dash
                if (prefs.activeOs == DesktopOs.WINDOWS_11) {
                    Windows11Taskbar(
                        uiState = uiState,
                        isCompact = isCompact,
                        onToggleStart = viewModel::toggleStartLauncher,
                        onToggleSearch = viewModel::toggleSpotlight,
                        onOpenBuiltIn = viewModel::openBuiltInApp,
                        onFocusWindow = viewModel::focusOrRestoreWindow,
                        onLaunchApp = viewModel::launchAndroidApp,
                        onToggleQuickSettings = viewModel::toggleQuickSettings,
                        onToggleOsSwitcher = viewModel::toggleOsSwitcher
                    )
                } else if (prefs.activeOs == DesktopOs.UBUNTU && isCompact) {
                    UbuntuDash(
                        uiState = uiState,
                        isCompact = true,
                        onOpenBuiltIn = viewModel::openBuiltInApp,
                        onFocusWindow = viewModel::focusOrRestoreWindow,
                        onLaunchApp = viewModel::launchAndroidApp,
                        onToggleShowApps = viewModel::toggleStartLauncher,
                        onOpenOsSwitcher = viewModel::toggleOsSwitcher
                    )
                }
            }

            // Global Spotlight & OS Switcher Modals
            SpotlightCommandOverlay(
                visible = uiState.isSpotlightOpen,
                osMode = prefs.activeOs,
                linuxFlavor = prefs.linuxFlavor,
                searchQuery = uiState.searchQuery,
                installedApps = uiState.installedApps,
                onSearchChange = viewModel::updateSearchQuery,
                onOpenBuiltIn = viewModel::openBuiltInApp,
                onLaunchApp = viewModel::launchAndroidApp,
                onSwitchOs = viewModel::switchOs,
                onDismiss = viewModel::dismissOverlays
            )

            OsSwitcherModal(
                visible = uiState.isOsSwitcherOpen,
                activeOs = prefs.activeOs,
                linuxFlavor = prefs.linuxFlavor,
                onSelectOs = viewModel::switchOs,
                onSelectLinuxFlavor = viewModel::setLinuxFlavor,
                onDismiss = viewModel::dismissOverlays
            )
        }
    }
}
