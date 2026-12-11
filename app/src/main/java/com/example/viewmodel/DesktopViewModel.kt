package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DesktopPreferencesRepository
import com.example.data.InstalledAppsRepository
import com.example.model.BuiltInAppId
import com.example.model.DesktopOs
import com.example.model.DesktopPreferences
import com.example.model.DesktopWindow
import com.example.model.DeviceTelemetry
import com.example.model.InstalledApp
import com.example.model.LinuxFlavor
import com.example.model.TerminalEntry
import com.example.model.VirtualFileItem
import com.example.model.WindowSnapMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

data class DesktopUiState(
    val preferences: DesktopPreferences = DesktopPreferences(),
    val installedApps: List<InstalledApp> = emptyList(),
    val isLoadingApps: Boolean = true,
    val recentPackages: List<String> = emptyList(),
    val windows: List<DesktopWindow> = emptyList(),
    val nextZIndex: Int = 2,
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val isStartLauncherOpen: Boolean = false,
    val isQuickSettingsOpen: Boolean = false,
    val isSpotlightOpen: Boolean = false,
    val isOsSwitcherOpen: Boolean = false,
    val searchQuery: String = "",
    val statusToast: String? = null,
    // Built-in app states
    val currentFolder: String = "Home",
    val customFolders: Map<String, List<VirtualFileItem>> = defaultVirtualFilesystem(),
    val selectedFilePreview: VirtualFileItem? = null,
    val terminalCwd: String = "~",
    val terminalHistory: List<TerminalEntry> = listOf(
        TerminalEntry(
            command = null,
            output = "DeckOS Shell Ready. Type 'help' or 'neofetch' to inspect your workstation."
        )
    ),
    val calcDisplay: String = "0",
    val calcEquation: String = "",
    val calcPendingOp: String? = null,
    val calcStoredValue: Double? = null,
    val calcResetOnNextDigit: Boolean = false
) {
    val activeWindowId: String?
        get() = windows.filter { !it.isMinimized }.maxByOrNull { it.zIndex }?.id

    val activeAppTitle: String
        get() {
            val active = windows.filter { !it.isMinimized }.maxByOrNull { it.zIndex }
            return active?.appId?.titleFor(preferences.activeOs, preferences.linuxFlavor)
                ?: when (preferences.activeOs) {
                    DesktopOs.WINDOWS_11 -> "Desktop"
                    DesktopOs.MAC_OS -> "Finder"
                    DesktopOs.UBUNTU -> "Desktop"
                }
        }
}

private fun defaultVirtualFilesystem(): Map<String, List<VirtualFileItem>> = mapOf(
    "Home" to listOf(
        VirtualFileItem("Desktop", true, "4 items", "Today", "dir"),
        VirtualFileItem("Documents", true, "3 items", "Today", "dir"),
        VirtualFileItem("Downloads", true, "2 items", "Yesterday", "dir"),
        VirtualFileItem("Pictures", true, "2 items", "Dec 9", "dir"),
        VirtualFileItem("readme.md", false, "1.4 KB", "Today", "md", "Welcome to DeckOS Multi-OS Tablet Workstation.\nSwitch OS modes anytime from Settings or the taskbar switcher.")
    ),
    "Desktop" to listOf(
        VirtualFileItem("Project_Roadmap.txt", false, "3.2 KB", "Today", "txt", "Q4 Tablet PC Milestones:\n1. Windows 11 Snap Layouts\n2. macOS Floating Dock\n3. Ubuntu/Debian GNOME Shell"),
        VirtualFileItem("Quick_Notes.md", false, "890 B", "Today", "md", "Use Terminal commands: apps, launch <name>, os macos, neofetch")
    ),
    "Documents" to listOf(
        VirtualFileItem("System_Architecture.md", false, "4.8 KB", "Yesterday", "md", "DeckOS runs natively on Android PackageManager + Compose Multi-Window."),
        VirtualFileItem("Linux_Cheatsheet.sh", false, "1.1 KB", "Dec 8", "sh", "#!/bin/bash\nuname -a\nfree -h\ndf -h"),
        VirtualFileItem("Budget_2026.csv", false, "2.6 KB", "Dec 5", "csv", "Category,Monthly,Status\nHardware,120,Active\nCloud,0,Local")
    ),
    "Downloads" to listOf(
        VirtualFileItem("deckos-theme-pack.tar.gz", false, "14.2 MB", "Yesterday", "archive", "Bundled theme pack verified."),
        VirtualFileItem("tablet-shortcuts.pdf", false, "640 KB", "Dec 7", "pdf", "Keyboard & Touchpad Shortcut Reference")
    ),
    "Pictures" to listOf(
        VirtualFileItem("Win11_Bloom.jpg", false, "2.8 MB", "Today", "image", "Bundled Windows 11 glass ribbon wallpaper."),
        VirtualFileItem("Sequoia_Aurora.jpg", false, "3.1 MB", "Today", "image", "Bundled macOS layered mountain aurora wallpaper.")
    )
)

class DesktopViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = DesktopPreferencesRepository(application)
    private val appsRepo = InstalledAppsRepository(application)

    private val _uiState = MutableStateFlow(DesktopUiState())
    val uiState: StateFlow<DesktopUiState> = _uiState.asStateFlow()

    private var desktopWidthDp: Float = 960f
    private var desktopHeightDp: Float = 600f

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        preferences = prefs,
                        telemetry = appsRepo.readTelemetry(prefs.use24HourClock)
                    )
                }
            }
        }
        refreshInstalledApps()
        startTelemetryTicker()
    }

    fun updateDesktopBounds(widthDp: Float, heightDp: Float) {
        if (widthDp > 0f && heightDp > 0f) {
            desktopWidthDp = widthDp
            desktopHeightDp = heightDp
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = appsRepo.loadInstalledApps()
            _uiState.update { it.copy(installedApps = apps, isLoadingApps = false) }
        }
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            while (isActive) {
                val use24h = _uiState.value.preferences.use24HourClock
                val telemetry = appsRepo.readTelemetry(use24h)
                _uiState.update { it.copy(telemetry = telemetry) }
                delay(5000L)
            }
        }
    }

    fun switchOs(os: DesktopOs) {
        viewModelScope.launch {
            prefsRepo.setActiveOs(os)
            _uiState.update {
                it.copy(
                    isStartLauncherOpen = false,
                    isQuickSettingsOpen = false,
                    isOsSwitcherOpen = false,
                    statusToast = "Switched desktop environment to ${os.displayName}"
                )
            }
        }
    }

    fun setLinuxFlavor(flavor: LinuxFlavor) {
        viewModelScope.launch {
            prefsRepo.setLinuxFlavor(flavor)
            prefsRepo.setActiveOs(DesktopOs.UBUNTU)
            _uiState.update {
                it.copy(statusToast = "Active Linux distro: ${flavor.displayName}")
            }
        }
    }

    fun toggleDarkMode() {
        val next = !_uiState.value.preferences.isDarkMode
        viewModelScope.launch {
            prefsRepo.setDarkMode(next)
        }
    }

    fun setUse24HourClock(use24h: Boolean) {
        viewModelScope.launch {
            prefsRepo.setUse24HourClock(use24h)
        }
    }

    fun setShowDesktopIcons(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowDesktopIcons(show)
        }
    }

    fun setWin11CenteredTaskbar(centered: Boolean) {
        viewModelScope.launch {
            prefsRepo.setWin11CenteredTaskbar(centered)
        }
    }

    fun setCustomWallpaper(uri: Uri?) {
        viewModelScope.launch {
            prefsRepo.setCustomWallpaperUri(uri?.toString())
            _uiState.update {
                it.copy(
                    statusToast = if (uri != null) "Custom wallpaper applied" else "Restored default OS wallpaper"
                )
            }
        }
    }

    fun togglePinPackage(packageName: String) {
        viewModelScope.launch {
            prefsRepo.togglePinnedPackage(packageName)
        }
    }

    fun saveNotes(text: String) {
        viewModelScope.launch {
            prefsRepo.saveNotes(text)
        }
    }

    fun launchAndroidApp(app: InstalledApp) {
        val launched = appsRepo.launchApp(app.packageName)
        if (launched) {
            _uiState.update { state ->
                val updatedRecents = (listOf(app.packageName) + state.recentPackages.filter { it != app.packageName }).take(8)
                state.copy(
                    recentPackages = updatedRecents,
                    isStartLauncherOpen = false,
                    isSpotlightOpen = false,
                    isQuickSettingsOpen = false
                )
            }
        } else {
            showToast("Cannot launch ${app.label}")
        }
    }

    fun openWebUrl(url: String) {
        if (!appsRepo.openUrl(url)) {
            showToast("No browser found to open $url")
        }
    }

    fun openDefaultHomeSettings() {
        appsRepo.openDefaultHomeSettings()
    }

    fun openAndroidWifiSettings() {
        appsRepo.openAndroidWifiSettings()
    }

    // Overlays
    fun toggleStartLauncher() {
        _uiState.update {
            it.copy(
                isStartLauncherOpen = !it.isStartLauncherOpen,
                isQuickSettingsOpen = false,
                isSpotlightOpen = false,
                isOsSwitcherOpen = false,
                searchQuery = ""
            )
        }
    }

    fun toggleQuickSettings() {
        _uiState.update {
            it.copy(
                isQuickSettingsOpen = !it.isQuickSettingsOpen,
                isStartLauncherOpen = false,
                isSpotlightOpen = false,
                isOsSwitcherOpen = false
            )
        }
    }

    fun toggleSpotlight() {
        _uiState.update {
            it.copy(
                isSpotlightOpen = !it.isSpotlightOpen,
                isStartLauncherOpen = false,
                isQuickSettingsOpen = false,
                isOsSwitcherOpen = false,
                searchQuery = ""
            )
        }
    }

    fun toggleOsSwitcher() {
        _uiState.update {
            it.copy(
                isOsSwitcherOpen = !it.isOsSwitcherOpen,
                isStartLauncherOpen = false,
                isQuickSettingsOpen = false,
                isSpotlightOpen = false
            )
        }
    }

    fun dismissOverlays() {
        _uiState.update {
            it.copy(
                isStartLauncherOpen = false,
                isQuickSettingsOpen = false,
                isSpotlightOpen = false,
                isOsSwitcherOpen = false
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearToast() {
        _uiState.update { it.copy(statusToast = null) }
    }

    private fun showToast(msg: String) {
        _uiState.update { it.copy(statusToast = msg) }
    }

    // Multi-Window Management
    fun openBuiltInApp(appId: BuiltInAppId) {
        _uiState.update { state ->
            val existing = state.windows.firstOrNull { it.appId == appId }
            val nextZ = state.nextZIndex + 1
            if (existing != null) {
                val updated = state.windows.map {
                    if (it.id == existing.id) it.copy(isMinimized = false, zIndex = nextZ) else it
                }
                state.copy(
                    windows = updated,
                    nextZIndex = nextZ,
                    isStartLauncherOpen = false,
                    isQuickSettingsOpen = false,
                    isSpotlightOpen = false,
                    isOsSwitcherOpen = false
                )
            } else {
                val isCompact = desktopWidthDp < 620f
                val w = appId.defaultWidthDp.coerceAtMost((desktopWidthDp - 24f).coerceAtLeast(280f))
                val h = appId.defaultHeightDp.coerceAtMost((desktopHeightDp - 24f).coerceAtLeast(260f))
                val cascadeOffset = (state.windows.size % 5) * 24f
                val startX = if (isCompact) 12f else ((desktopWidthDp - w) / 2f + cascadeOffset).coerceIn(12f, (desktopWidthDp - w - 12f).coerceAtLeast(12f))
                val startY = if (isCompact) 12f else ((desktopHeightDp - h) / 2f + cascadeOffset).coerceIn(12f, (desktopHeightDp - h - 12f).coerceAtLeast(12f))
                val newWin = DesktopWindow(
                    id = "${appId.name}_${System.currentTimeMillis()}",
                    appId = appId,
                    xDp = startX,
                    yDp = startY,
                    widthDp = w,
                    heightDp = h,
                    snapMode = if (isCompact) WindowSnapMode.MAXIMIZED else WindowSnapMode.NONE,
                    zIndex = nextZ
                )
                state.copy(
                    windows = state.windows + newWin,
                    nextZIndex = nextZ,
                    isStartLauncherOpen = false,
                    isQuickSettingsOpen = false,
                    isSpotlightOpen = false,
                    isOsSwitcherOpen = false
                )
            }
        }
    }

    fun closeWindow(windowId: String) {
        _uiState.update { state ->
            state.copy(windows = state.windows.filterNot { it.id == windowId })
        }
    }

    fun minimizeWindow(windowId: String) {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map {
                    if (it.id == windowId) it.copy(isMinimized = true) else it
                }
            )
        }
    }

    fun focusOrRestoreWindow(windowId: String) {
        _uiState.update { state ->
            val target = state.windows.firstOrNull { it.id == windowId } ?: return@update state
            val isAlreadyTop = state.activeWindowId == windowId && !target.isMinimized
            if (isAlreadyTop) {
                state.copy(
                    windows = state.windows.map {
                        if (it.id == windowId) it.copy(isMinimized = true) else it
                    }
                )
            } else {
                val nextZ = state.nextZIndex + 1
                state.copy(
                    windows = state.windows.map {
                        if (it.id == windowId) it.copy(isMinimized = false, zIndex = nextZ) else it
                    },
                    nextZIndex = nextZ
                )
            }
        }
    }

    fun bringToFront(windowId: String) {
        _uiState.update { state ->
            if (state.activeWindowId == windowId) return@update state
            val nextZ = state.nextZIndex + 1
            state.copy(
                windows = state.windows.map {
                    if (it.id == windowId) it.copy(zIndex = nextZ) else it
                },
                nextZIndex = nextZ
            )
        }
    }

    fun snapWindow(windowId: String, mode: WindowSnapMode) {
        _uiState.update { state ->
            val nextZ = state.nextZIndex + 1
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id != windowId) win
                    else {
                        val toggled = if (win.snapMode == mode && mode != WindowSnapMode.NONE) {
                            WindowSnapMode.NONE
                        } else {
                            mode
                        }
                        win.copy(snapMode = toggled, isMinimized = false, zIndex = nextZ)
                    }
                },
                nextZIndex = nextZ
            )
        }
    }

    fun moveWindow(windowId: String, deltaXDp: Float, deltaYDp: Float) {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id != windowId || win.snapMode == WindowSnapMode.MAXIMIZED) win
                    else {
                        val maxX = (desktopWidthDp - 80f).coerceAtLeast(12f)
                        val maxY = (desktopHeightDp - 60f).coerceAtLeast(12f)
                        win.copy(
                            snapMode = WindowSnapMode.NONE,
                            xDp = (win.xDp + deltaXDp).coerceIn(-win.widthDp + 100f, maxX),
                            yDp = (win.yDp + deltaYDp).coerceIn(0f, maxY)
                        )
                    }
                }
            )
        }
    }

    fun resizeWindow(windowId: String, deltaWDp: Float, deltaHDp: Float) {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id != windowId) win
                    else {
                        win.copy(
                            snapMode = WindowSnapMode.NONE,
                            widthDp = (win.widthDp + deltaWDp).coerceIn(260f, (desktopWidthDp - 16f).coerceAtLeast(280f)),
                            heightDp = (win.heightDp + deltaHDp).coerceIn(220f, (desktopHeightDp - 16f).coerceAtLeast(240f))
                        )
                    }
                }
            )
        }
    }

    // File Explorer Actions
    fun openFolder(folderName: String) {
        _uiState.update {
            it.copy(currentFolder = folderName, selectedFilePreview = null)
        }
    }

    fun selectFile(file: VirtualFileItem) {
        if (file.isFolder) {
            openFolder(file.name)
        } else {
            _uiState.update { it.copy(selectedFilePreview = file) }
        }
    }

    fun createNewFolder(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val currentList = state.customFolders[state.currentFolder].orEmpty()
            if (currentList.any { it.name.equals(clean, ignoreCase = true) }) {
                return@update state.copy(statusToast = "Folder '$clean' already exists")
            }
            val newItem = VirtualFileItem(clean, true, "0 items", "Just now", "dir")
            val updatedMap = state.customFolders.toMutableMap()
            updatedMap[state.currentFolder] = listOf(newItem) + currentList
            if (!updatedMap.containsKey(clean)) {
                updatedMap[clean] = emptyList()
            }
            state.copy(customFolders = updatedMap, statusToast = "Created folder '$clean'")
        }
    }

    // Terminal Command Execution
    fun executeTerminalCommand(rawCommand: String) {
        val cmd = rawCommand.trim()
        if (cmd.isEmpty()) return
        val parts = cmd.split(Regex("\\s+"))
        val verb = parts.first().lowercase(Locale.getDefault())
        val arg = parts.drop(1).joinToString(" ")
        val state = _uiState.value
        val os = state.preferences.activeOs
        val tel = state.telemetry

        if (verb == "clear" || verb == "cls") {
            _uiState.update { it.copy(terminalHistory = emptyList()) }
            return
        }

        if (verb == "exit") {
            val terminalWin = state.windows.firstOrNull { it.appId == BuiltInAppId.TERMINAL }
            if (terminalWin != null) closeWindow(terminalWin.id)
            return
        }

        var isError = false
        val output = when (verb) {
            "help" -> """
                Available DeckOS commands:
                  neofetch          Show system & OS summary
                  apps              List installed Android apps
                  launch <name>     Launch an installed Android app
                  os <win11|macos|ubuntu|debian>  Switch desktop OS
                  theme <dark|light> Switch light or dark appearance
                  ls [folder]       List files in current directory
                  cd <folder>       Change virtual directory
                  pwd               Print working directory
                  free              Show RAM usage
                  df                Show storage capacity
                  uname             Print kernel & device info
                  date              Print current system date/time
                  clear             Clear terminal buffer
            """.trimIndent()

            "neofetch" -> {
                val osLabel = when (os) {
                    DesktopOs.WINDOWS_11 -> "Windows 11 Pro (24H2)"
                    DesktopOs.MAC_OS -> "macOS Sequoia 15.2"
                    DesktopOs.UBUNTU -> state.preferences.linuxFlavor.displayName
                }
                val shellName = when (os) {
                    DesktopOs.WINDOWS_11 -> "PowerShell 7.4"
                    DesktopOs.MAC_OS -> "zsh 5.9"
                    DesktopOs.UBUNTU -> "bash 5.2.21"
                }
                """
                    deckos@${tel.deviceModel.lowercase().replace(" ", "-")}
                    ----------------------------------------
                    OS:      $osLabel
                    Host:    ${tel.deviceModel}
                    Kernel:  ${if (os == DesktopOs.UBUNTU) state.preferences.linuxFlavor.kernelLabel else tel.androidVersion}
                    Shell:   $shellName
                    CPU:     ${tel.cpuCores} cores
                    Memory:  ${tel.usedRamMb} MB / ${tel.totalRamMb} MB
                    Disk:    ${String.format(Locale.US, "%.1f", tel.freeStorageGb)} GB free / ${String.format(Locale.US, "%.1f", tel.totalStorageGb)} GB
                    Battery: ${tel.batteryPercent}% (${if (tel.isCharging) "Charging" else "Discharging"})
                    Apps:    ${state.installedApps.size} installed packages
                """.trimIndent()
            }

            "pwd" -> if (state.terminalCwd == "~") "/home/deckos" else "/home/deckos/${state.terminalCwd.removePrefix("~/")}"

            "whoami" -> "deckos"

            "date" -> "${tel.formattedDate} ${tel.formattedTime}"

            "uname" -> "${tel.androidVersion} | ${tel.deviceModel} (${tel.cpuCores} cores)"

            "free" -> "Mem: total=${tel.totalRamMb}MB  used=${tel.usedRamMb}MB  free=${(tel.totalRamMb - tel.usedRamMb).coerceAtLeast(0)}MB"

            "df" -> String.format(
                Locale.US,
                "Filesystem  Size: %.1f GB  Avail: %.1f GB  Mounted on /data",
                tel.totalStorageGb,
                tel.freeStorageGb
            )

            "echo" -> arg

            "ls" -> {
                val folderKey = if (arg.isNotBlank()) arg else if (state.terminalCwd == "~") "Home" else state.terminalCwd.removePrefix("~/")
                val entries = state.customFolders.entries.firstOrNull { it.key.equals(folderKey, ignoreCase = true) }?.value
                if (entries != null) {
                    if (entries.isEmpty()) "(empty directory)"
                    else entries.joinToString("\n") {
                        if (it.isFolder) "drwxr-xr-x  ${it.name}/" else "-rw-r--r--  ${it.name} (${it.sizeLabel})"
                    }
                } else {
                    isError = true
                    "ls: cannot access '$folderKey': No such directory"
                }
            }

            "cd" -> {
                if (arg.isBlank() || arg == "~" || arg == "..") {
                    _uiState.update { it.copy(terminalCwd = "~") }
                    "Changed directory to ~"
                } else {
                    val match = state.customFolders.keys.firstOrNull { it.equals(arg, ignoreCase = true) }
                    if (match != null) {
                        _uiState.update { it.copy(terminalCwd = "~/$match") }
                        "Changed directory to ~/$match"
                    } else {
                        isError = true
                        "cd: no such directory: $arg"
                    }
                }
            }

            "apps" -> {
                if (state.installedApps.isEmpty()) {
                    "No launchable packages discovered."
                } else {
                    state.installedApps.take(25).joinToString("\n") {
                        "• ${it.label}  [${it.packageName}]"
                    } + if (state.installedApps.size > 25) "\n...and ${state.installedApps.size - 25} more" else ""
                }
            }

            "launch" -> {
                if (arg.isBlank()) {
                    isError = true
                    "Usage: launch <app name>"
                } else {
                    val match = state.installedApps.firstOrNull {
                        it.label.contains(arg, ignoreCase = true) || it.packageName.contains(arg, ignoreCase = true)
                    }
                    if (match != null) {
                        launchAndroidApp(match)
                        "Launching ${match.label} (${match.packageName})..."
                    } else {
                        isError = true
                        "Package matching '$arg' not found. Run 'apps' to see installed apps."
                    }
                }
            }

            "os" -> {
                when (arg.lowercase(Locale.getDefault())) {
                    "win", "win11", "windows", "windows11" -> {
                        switchOs(DesktopOs.WINDOWS_11)
                        "Switching to Windows 11..."
                    }
                    "mac", "macos", "osx" -> {
                        switchOs(DesktopOs.MAC_OS)
                        "Switching to macOS..."
                    }
                    "ubuntu", "linux" -> {
                        setLinuxFlavor(LinuxFlavor.UBUNTU)
                        "Switching to Ubuntu 24.04 LTS..."
                    }
                    "debian" -> {
                        setLinuxFlavor(LinuxFlavor.DEBIAN)
                        "Switching to Debian 12 Bookworm..."
                    }
                    else -> {
                        isError = true
                        "Usage: os <win11|macos|ubuntu|debian>"
                    }
                }
            }

            "theme" -> {
                when (arg.lowercase(Locale.getDefault())) {
                    "dark" -> {
                        viewModelScope.launch { prefsRepo.setDarkMode(true) }
                        "Dark mode enabled."
                    }
                    "light" -> {
                        viewModelScope.launch { prefsRepo.setDarkMode(false) }
                        "Light mode enabled."
                    }
                    else -> {
                        isError = true
                        "Usage: theme <dark|light>"
                    }
                }
            }

            else -> {
                isError = true
                "Command not found: '$verb'. Type 'help' for supported commands."
            }
        }

        _uiState.update {
            it.copy(
                terminalHistory = it.terminalHistory + TerminalEntry(cmd, output, isError)
            )
        }
    }

    // Calculator Engine
    fun onCalcInput(key: String) {
        _uiState.update { state ->
            when (key) {
                "C" -> state.copy(
                    calcDisplay = "0",
                    calcEquation = "",
                    calcPendingOp = null,
                    calcStoredValue = null,
                    calcResetOnNextDigit = false
                )
                "⌫" -> {
                    val next = if (state.calcResetOnNextDigit || state.calcDisplay.length <= 1) "0"
                    else state.calcDisplay.dropLast(1)
                    state.copy(calcDisplay = next)
                }
                "+/-" -> {
                    val v = state.calcDisplay.toDoubleOrNull() ?: 0.0
                    state.copy(calcDisplay = formatNumber(-v))
                }
                "%" -> {
                    val v = state.calcDisplay.toDoubleOrNull() ?: 0.0
                    state.copy(calcDisplay = formatNumber(v / 100.0))
                }
                "+", "-", "×", "÷" -> {
                    val currentVal = state.calcDisplay.toDoubleOrNull() ?: 0.0
                    val accumulated = if (state.calcPendingOp != null && state.calcStoredValue != null && !state.calcResetOnNextDigit) {
                        computeOp(state.calcStoredValue, currentVal, state.calcPendingOp)
                    } else currentVal
                    state.copy(
                        calcDisplay = formatNumber(accumulated),
                        calcStoredValue = accumulated,
                        calcPendingOp = key,
                        calcEquation = "${formatNumber(accumulated)} $key",
                        calcResetOnNextDigit = true
                    )
                }
                "=" -> {
                    val op = state.calcPendingOp ?: return@update state
                    val stored = state.calcStoredValue ?: return@update state
                    val currentVal = state.calcDisplay.toDoubleOrNull() ?: 0.0
                    val result = computeOp(stored, currentVal, op)
                    state.copy(
                        calcDisplay = formatNumber(result),
                        calcEquation = "${formatNumber(stored)} $op ${formatNumber(currentVal)} =",
                        calcStoredValue = null,
                        calcPendingOp = null,
                        calcResetOnNextDigit = true
                    )
                }
                "." -> {
                    if (state.calcResetOnNextDigit) {
                        state.copy(calcDisplay = "0.", calcResetOnNextDigit = false)
                    } else if (!state.calcDisplay.contains(".")) {
                        state.copy(calcDisplay = state.calcDisplay + ".")
                    } else state
                }
                else -> {
                    val next = if (state.calcResetOnNextDigit || state.calcDisplay == "0") key
                    else if (state.calcDisplay.length < 14) state.calcDisplay + key else state.calcDisplay
                    state.copy(calcDisplay = next, calcResetOnNextDigit = false)
                }
            }
        }
    }

    private fun computeOp(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b != 0.0) a / b else 0.0
        else -> b
    }

    private fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val asLong = value.toLong()
        return if (value == asLong.toDouble()) asLong.toString()
        else String.format(Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
    }
}
