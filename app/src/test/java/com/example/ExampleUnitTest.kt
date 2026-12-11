package com.example

import com.example.model.BuiltInAppId
import com.example.model.DesktopOs
import com.example.model.LinuxFlavor
import com.example.ui.theme.buildOsVisualTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun builtInAppsAdaptTitlesPerOs() {
        assertEquals("File Explorer", BuiltInAppId.FILES.titleFor(DesktopOs.WINDOWS_11, LinuxFlavor.UBUNTU))
        assertEquals("Finder", BuiltInAppId.FILES.titleFor(DesktopOs.MAC_OS, LinuxFlavor.UBUNTU))
        assertEquals("Files", BuiltInAppId.FILES.titleFor(DesktopOs.UBUNTU, LinuxFlavor.UBUNTU))
        assertEquals("Debian Terminal", BuiltInAppId.TERMINAL.titleFor(DesktopOs.UBUNTU, LinuxFlavor.DEBIAN))
    }

    @Test
    fun osThemesProvideDistinctAccents() {
        val win = buildOsVisualTokens(DesktopOs.WINDOWS_11, LinuxFlavor.UBUNTU, isDark = true)
        val mac = buildOsVisualTokens(DesktopOs.MAC_OS, LinuxFlavor.UBUNTU, isDark = true)
        val ubuntu = buildOsVisualTokens(DesktopOs.UBUNTU, LinuxFlavor.UBUNTU, isDark = true)
        val debian = buildOsVisualTokens(DesktopOs.UBUNTU, LinuxFlavor.DEBIAN, isDark = true)

        assertNotEquals(win.accent, mac.accent)
        assertNotEquals(mac.accent, ubuntu.accent)
        assertNotEquals(ubuntu.accent, debian.accent)
    }
}
