package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.DesktopOs
import com.example.model.LinuxFlavor

@Immutable
data class OsVisualTokens(
    val osMode: DesktopOs,
    val linuxFlavor: LinuxFlavor,
    val isDark: Boolean,
    val accent: Color,
    val shellGlass: Color,
    val shellBorder: Color,
    val windowChrome: Color,
    val windowBody: Color,
    val windowBorder: Color,
    val onShell: Color,
    val onShellMuted: Color,
    val activePill: Color,
    val hoverFill: Color
)

val LocalOsTokens = staticCompositionLocalOf {
    OsVisualTokens(
        osMode = DesktopOs.WINDOWS_11,
        linuxFlavor = LinuxFlavor.UBUNTU,
        isDark = true,
        accent = Win11BlueLight,
        shellGlass = Win11DarkSurface,
        shellBorder = Color(0x2EFFFFFF),
        windowChrome = Win11DarkChrome,
        windowBody = Color(0xFF181B22),
        windowBorder = Color(0x33FFFFFF),
        onShell = Color(0xFFF3F6FA),
        onShellMuted = Color(0xFFB3BAC6),
        activePill = Color(0xFF60CDFF),
        hoverFill = Color(0x1FFFFFFF)
    )
}

fun buildOsVisualTokens(
    osMode: DesktopOs,
    linuxFlavor: LinuxFlavor,
    isDark: Boolean
): OsVisualTokens {
    return when (osMode) {
        DesktopOs.WINDOWS_11 -> if (isDark) {
            OsVisualTokens(
                osMode = osMode,
                linuxFlavor = linuxFlavor,
                isDark = true,
                accent = Win11BlueLight,
                shellGlass = Win11DarkSurface,
                shellBorder = Color(0x2BFFFFFF),
                windowChrome = Win11DarkChrome,
                windowBody = Color(0xFF191C24),
                windowBorder = Color(0x38FFFFFF),
                onShell = Color(0xFFF5F7FA),
                onShellMuted = Color(0xFFAAB2BF),
                activePill = Win11BlueLight,
                hoverFill = Color(0x1EFFFFFF)
            )
        } else {
            OsVisualTokens(
                osMode = osMode,
                linuxFlavor = linuxFlavor,
                isDark = false,
                accent = Win11Blue,
                shellGlass = Win11LightSurface,
                shellBorder = Color(0x26000000),
                windowChrome = Win11LightChrome,
                windowBody = Color(0xFFF9FBFD),
                windowBorder = Color(0x24000000),
                onShell = Color(0xFF171A21),
                onShellMuted = Color(0xFF5A6372),
                activePill = Win11Blue,
                hoverFill = Color(0x14000000)
            )
        }

        DesktopOs.MAC_OS -> if (isDark) {
            OsVisualTokens(
                osMode = osMode,
                linuxFlavor = linuxFlavor,
                isDark = true,
                accent = MacBlue,
                shellGlass = MacDarkSurface,
                shellBorder = Color(0x38FFFFFF),
                windowChrome = MacDarkChrome,
                windowBody = Color(0xFF1C1D22),
                windowBorder = Color(0x3DFFFFFF),
                onShell = Color(0xFFF7F7FA),
                onShellMuted = Color(0xFFACAEB8),
                activePill = Color.White,
                hoverFill = Color(0x24FFFFFF)
            )
        } else {
            OsVisualTokens(
                osMode = osMode,
                linuxFlavor = linuxFlavor,
                isDark = false,
                accent = MacBlueLight,
                shellGlass = MacLightSurface,
                shellBorder = Color(0x2B000000),
                windowChrome = MacLightChrome,
                windowBody = Color(0xFFFFFFFF),
                windowBorder = Color(0x22000000),
                onShell = Color(0xFF1D1D1F),
                onShellMuted = Color(0xFF6E6E73),
                activePill = Color(0xFF1D1D1F),
                hoverFill = Color(0x12000000)
            )
        }

        DesktopOs.UBUNTU -> {
            val accent = if (linuxFlavor == LinuxFlavor.UBUNTU) UbuntuOrange else DebianRedAccent
            if (isDark) {
                OsVisualTokens(
                    osMode = osMode,
                    linuxFlavor = linuxFlavor,
                    isDark = true,
                    accent = accent,
                    shellGlass = if (linuxFlavor == LinuxFlavor.UBUNTU) UbuntuDarkSurface else DebianDarkSurface,
                    shellBorder = Color(0x28FFFFFF),
                    windowChrome = if (linuxFlavor == LinuxFlavor.UBUNTU) UbuntuDarkChrome else DebianDarkChrome,
                    windowBody = if (linuxFlavor == LinuxFlavor.UBUNTU) Color(0xFF1D181E) else Color(0xFF171A21),
                    windowBorder = Color(0x33FFFFFF),
                    onShell = Color(0xFFF7F5F7),
                    onShellMuted = Color(0xFFB5AEB6),
                    activePill = accent,
                    hoverFill = Color(0x20FFFFFF)
                )
            } else {
                OsVisualTokens(
                    osMode = osMode,
                    linuxFlavor = linuxFlavor,
                    isDark = false,
                    accent = accent,
                    shellGlass = UbuntuLightSurface,
                    shellBorder = Color(0x26000000),
                    windowChrome = UbuntuLightChrome,
                    windowBody = Color(0xFFFAFAFA),
                    windowBorder = Color(0x22000000),
                    onShell = Color(0xFF201A21),
                    onShellMuted = Color(0xFF625B64),
                    activePill = accent,
                    hoverFill = Color(0x14000000)
                )
            }
        }
    }
}

@Composable
fun DeckOsTheme(
    osMode: DesktopOs = DesktopOs.WINDOWS_11,
    linuxFlavor: LinuxFlavor = LinuxFlavor.UBUNTU,
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val tokens = buildOsVisualTokens(osMode, linuxFlavor, darkTheme)
    val typography = createDeckTypography(
        primaryFamily = if (osMode == DesktopOs.UBUNTU) UbuntuFontFamily else InterFontFamily
    )

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = tokens.accent,
            onPrimary = Color.White,
            secondary = tokens.accent.copy(alpha = 0.8f),
            background = tokens.windowBody,
            surface = tokens.windowChrome,
            surfaceVariant = tokens.shellGlass,
            onBackground = tokens.onShell,
            onSurface = tokens.onShell,
            onSurfaceVariant = tokens.onShellMuted,
            outline = tokens.windowBorder
        )
    } else {
        lightColorScheme(
            primary = tokens.accent,
            onPrimary = Color.White,
            secondary = tokens.accent.copy(alpha = 0.8f),
            background = tokens.windowBody,
            surface = tokens.windowChrome,
            surfaceVariant = tokens.shellGlass,
            onBackground = tokens.onShell,
            onSurface = tokens.onShell,
            onSurfaceVariant = tokens.onShellMuted,
            outline = tokens.windowBorder
        )
    }

    CompositionLocalProvider(LocalOsTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
