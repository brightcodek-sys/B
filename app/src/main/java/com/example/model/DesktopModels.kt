package com.example.model

import androidx.compose.ui.graphics.ImageBitmap

enum class DesktopOs(
    val displayName: String,
    val shortName: String,
    val subtitle: String,
    val versionTag: String
) {
    WINDOWS_11(
        displayName = "Windows 11",
        shortName = "Win 11",
        subtitle = "Start Menu, Centered Taskbar & Snap Windows",
        versionTag = "24H2 Pro"
    ),
    MAC_OS(
        displayName = "macOS",
        shortName = "macOS",
        subtitle = "Top Menu Bar, Control Center & Floating Dock",
        versionTag = "Sequoia 15"
    ),
    UBUNTU(
        displayName = "Ubuntu / Debian",
        shortName = "Linux PC",
        subtitle = "GNOME Dash, Top Activities Bar & Shell",
        versionTag = "24.04 LTS"
    )
}

enum class LinuxFlavor(
    val displayName: String,
    val kernelLabel: String
) {
    UBUNTU("Ubuntu 24.04 LTS", "6.8.0-45-generic #45-Ubuntu"),
    DEBIAN("Debian 12 Bookworm", "6.1.0-26-arm64 #1 SMP Debian")
}

enum class BuiltInAppId(
    val winTitle: String,
    val macTitle: String,
    val linuxTitle: String,
    val defaultWidthDp: Float,
    val defaultHeightDp: Float
) {
    FILES("File Explorer", "Finder", "Files", 620f, 420f),
    TERMINAL("PowerShell", "Terminal", "GNOME Terminal", 580f, 380f),
    BROWSER("Microsoft Edge", "Safari", "Firefox", 640f, 440f),
    NOTES("Notepad", "TextEdit", "Text Editor", 480f, 360f),
    CALCULATOR("Calculator", "Calculator", "Calculator", 320f, 420f),
    SYSTEM_MONITOR("Task Manager", "Activity Monitor", "System Monitor", 560f, 400f),
    APPS_CENTER("All Apps", "Launchpad", "App Grid", 600f, 430f),
    SETTINGS("Settings", "System Settings", "Settings", 600f, 430f);

    fun titleFor(os: DesktopOs, linuxFlavor: LinuxFlavor): String = when (os) {
        DesktopOs.WINDOWS_11 -> winTitle
        DesktopOs.MAC_OS -> macTitle
        DesktopOs.UBUNTU -> if (this == TERMINAL && linuxFlavor == LinuxFlavor.DEBIAN) {
            "Debian Terminal"
        } else {
            linuxTitle
        }
    }
}

enum class WindowSnapMode {
    NONE,
    LEFT,
    RIGHT,
    MAXIMIZED
}

data class DesktopWindow(
    val id: String,
    val appId: BuiltInAppId,
    val xDp: Float,
    val yDp: Float,
    val widthDp: Float,
    val heightDp: Float,
    val isMinimized: Boolean = false,
    val snapMode: WindowSnapMode = WindowSnapMode.NONE,
    val zIndex: Int = 1
)

data class InstalledApp(
    val packageName: String,
    val label: String,
    val activityName: String,
    val icon: ImageBitmap?,
    val isSystemApp: Boolean
)

data class DeviceTelemetry(
    val formattedTime: String = "12:00",
    val formattedDate: String = "Fri, Dec 11",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isOnline: Boolean = true,
    val connectionLabel: String = "Wi-Fi",
    val usedRamMb: Long = 0,
    val totalRamMb: Long = 0,
    val freeStorageGb: Double = 0.0,
    val totalStorageGb: Double = 0.0,
    val cpuCores: Int = 8,
    val deviceModel: String = "Android Tablet",
    val androidVersion: String = "Android"
)

data class TerminalEntry(
    val command: String?,
    val output: String,
    val isError: Boolean = false
)

data class VirtualFileItem(
    val name: String,
    val isFolder: Boolean,
    val sizeLabel: String,
    val modifiedLabel: String,
    val mimeTag: String,
    val contentPreview: String = ""
)

data class DesktopPreferences(
    val activeOs: DesktopOs = DesktopOs.WINDOWS_11,
    val linuxFlavor: LinuxFlavor = LinuxFlavor.UBUNTU,
    val isDarkMode: Boolean = true,
    val pinnedPackages: List<String> = emptyList(),
    val desktopNotes: String = "# Welcome to DeckOS\n\n- Switch freely between Windows 11, macOS, and Ubuntu/Debian.\n- Drag windows by their title bars, resize from the corner, or snap Left / Right.\n- Launch any installed Android app from Start, Dock, or All Apps.",
    val customWallpaperUri: String? = null,
    val use24HourClock: Boolean = false,
    val showDesktopIcons: Boolean = true,
    val win11CenteredTaskbar: Boolean = true
)
