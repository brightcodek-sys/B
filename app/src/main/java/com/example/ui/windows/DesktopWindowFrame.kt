package com.example.ui.windows

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.DesktopOs
import com.example.model.DesktopWindow
import com.example.model.LinuxFlavor
import com.example.model.WindowSnapMode
import com.example.ui.components.BuiltInAppIcon
import com.example.ui.theme.LocalOsTokens
import com.example.ui.theme.MacTrafficClose
import com.example.ui.theme.MacTrafficMaximize
import com.example.ui.theme.MacTrafficMinimize
import com.example.ui.theme.UbuntuOrange

@Composable
fun DesktopWindowsWorkspace(
    windows: List<DesktopWindow>,
    activeWindowId: String?,
    osMode: DesktopOs,
    linuxFlavor: LinuxFlavor,
    onUpdateBounds: (Float, Float) -> Unit,
    onFocus: (String) -> Unit,
    onMove: (String, Float, Float) -> Unit,
    onResize: (String, Float, Float) -> Unit,
    onMinimize: (String) -> Unit,
    onSnap: (String, WindowSnapMode) -> Unit,
    onClose: (String) -> Unit,
    windowContent: @Composable (DesktopWindow) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val workspaceW = maxWidth.value
        val workspaceH = maxHeight.value
        onUpdateBounds(workspaceW, workspaceH)

        val visibleWindows = windows.filter { !it.isMinimized }.sortedBy { it.zIndex }
        visibleWindows.forEach { win ->
            val (targetX, targetY, targetW, targetH) = when (win.snapMode) {
                WindowSnapMode.MAXIMIZED -> Quad(0f, 0f, workspaceW, workspaceH)
                WindowSnapMode.LEFT -> Quad(0f, 0f, (workspaceW / 2f).coerceAtLeast(240f), workspaceH)
                WindowSnapMode.RIGHT -> {
                    val half = (workspaceW / 2f).coerceAtLeast(240f)
                    Quad((workspaceW - half).coerceAtLeast(0f), 0f, half, workspaceH)
                }
                WindowSnapMode.NONE -> {
                    val clampedW = win.widthDp.coerceIn(260f, workspaceW.coerceAtLeast(260f))
                    val clampedH = win.heightDp.coerceIn(220f, workspaceH.coerceAtLeast(220f))
                    val clampedX = win.xDp.coerceIn(0f, (workspaceW - clampedW).coerceAtLeast(0f))
                    val clampedY = win.yDp.coerceIn(0f, (workspaceH - clampedH).coerceAtLeast(0f))
                    Quad(clampedX, clampedY, clampedW, clampedH)
                }
            }

            DesktopWindowChrome(
                window = win,
                isFocused = win.id == activeWindowId,
                osMode = osMode,
                linuxFlavor = linuxFlavor,
                xDp = targetX,
                yDp = targetY,
                widthDp = targetW,
                heightDp = targetH,
                isCompactWorkspace = workspaceW < 620f,
                onFocus = { onFocus(win.id) },
                onMove = { dx, dy -> onMove(win.id, dx, dy) },
                onResize = { dw, dh -> onResize(win.id, dw, dh) },
                onMinimize = { onMinimize(win.id) },
                onSnap = { mode -> onSnap(win.id, mode) },
                onClose = { onClose(win.id) },
                content = { windowContent(win) }
            )
        }
    }
}

private data class Quad(val x: Float, val y: Float, val w: Float, val h: Float)

@Composable
private fun DesktopWindowChrome(
    window: DesktopWindow,
    isFocused: Boolean,
    osMode: DesktopOs,
    linuxFlavor: LinuxFlavor,
    xDp: Float,
    yDp: Float,
    widthDp: Float,
    heightDp: Float,
    isCompactWorkspace: Boolean,
    onFocus: () -> Unit,
    onMove: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    onMinimize: () -> Unit,
    onSnap: (WindowSnapMode) -> Unit,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    val tokens = LocalOsTokens.current
    val density = LocalDensity.current
    val cornerRadius = when {
        window.snapMode == WindowSnapMode.MAXIMIZED -> 0.dp
        osMode == DesktopOs.WINDOWS_11 -> 10.dp
        osMode == DesktopOs.MAC_OS -> 14.dp
        else -> 12.dp
    }

    Surface(
        modifier = Modifier
            .offset(x = xDp.dp, y = yDp.dp)
            .size(width = widthDp.dp, height = heightDp.dp)
            .zIndex(window.zIndex.toFloat())
            .clickable(onClick = onFocus)
            .testTag("window_${window.appId.name.lowercase()}"),
        shape = RoundedCornerShape(cornerRadius),
        color = tokens.windowBody,
        border = BorderStroke(
            width = if (isFocused) 1.25.dp else 0.75.dp,
            color = if (isFocused) tokens.accent.copy(alpha = 0.65f) else tokens.windowBorder
        ),
        shadowElevation = if (isFocused) 20.dp else 8.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Title Bar (Draggable)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .background(tokens.windowChrome)
                        .pointerInput(window.id) {
                            detectDragGestures(
                                onDragStart = { onFocus() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    with(density) {
                                        onMove(dragAmount.x.toDp().value, dragAmount.y.toDp().value)
                                    }
                                }
                            )
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (osMode) {
                        DesktopOs.MAC_OS -> {
                            // macOS Traffic Lights on the left
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                MacTrafficDot(
                                    color = MacTrafficClose,
                                    contentDesc = "Close",
                                    onClick = onClose,
                                    tag = "window_close_${window.appId.name.lowercase()}"
                                )
                                MacTrafficDot(
                                    color = MacTrafficMinimize,
                                    contentDesc = "Minimize",
                                    onClick = onMinimize,
                                    tag = "window_minimize_${window.appId.name.lowercase()}"
                                )
                                MacTrafficDot(
                                    color = MacTrafficMaximize,
                                    contentDesc = "Zoom",
                                    onClick = { onSnap(WindowSnapMode.MAXIMIZED) },
                                    tag = "window_maximize_${window.appId.name.lowercase()}"
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = window.appId.titleFor(osMode, linuxFlavor),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.onShell,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isCompactWorkspace) {
                                SnapButtonsRow(onSnap = onSnap)
                            }
                        }

                        DesktopOs.WINDOWS_11 -> {
                            BuiltInAppIcon(appId = window.appId, osMode = osMode, size = 22.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = window.appId.titleFor(osMode, linuxFlavor),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = tokens.onShell,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isCompactWorkspace) {
                                SnapButtonsRow(onSnap = onSnap)
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            WinControlButton(
                                icon = Icons.Rounded.Minimize,
                                desc = "Minimize",
                                isClose = false,
                                onClick = onMinimize,
                                tag = "window_minimize_${window.appId.name.lowercase()}"
                            )
                            WinControlButton(
                                icon = Icons.Rounded.CropSquare,
                                desc = "Maximize",
                                isClose = false,
                                onClick = { onSnap(WindowSnapMode.MAXIMIZED) },
                                tag = "window_maximize_${window.appId.name.lowercase()}"
                            )
                            WinControlButton(
                                icon = Icons.Rounded.Close,
                                desc = "Close",
                                isClose = true,
                                onClick = onClose,
                                tag = "window_close_${window.appId.name.lowercase()}"
                            )
                        }

                        DesktopOs.UBUNTU -> {
                            BuiltInAppIcon(
                                appId = window.appId,
                                osMode = osMode,
                                linuxFlavor = linuxFlavor,
                                size = 20.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = window.appId.titleFor(osMode, linuxFlavor),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.onShell,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isCompactWorkspace) {
                                SnapButtonsRow(onSnap = onSnap)
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GnomeControlCircle(
                                    icon = Icons.Rounded.Minimize,
                                    desc = "Minimize",
                                    bg = tokens.hoverFill,
                                    onClick = onMinimize,
                                    tag = "window_minimize_${window.appId.name.lowercase()}"
                                )
                                GnomeControlCircle(
                                    icon = Icons.Rounded.CropSquare,
                                    desc = "Maximize",
                                    bg = tokens.hoverFill,
                                    onClick = { onSnap(WindowSnapMode.MAXIMIZED) },
                                    tag = "window_maximize_${window.appId.name.lowercase()}"
                                )
                                GnomeControlCircle(
                                    icon = Icons.Rounded.Close,
                                    desc = "Close",
                                    bg = if (linuxFlavor == LinuxFlavor.UBUNTU) UbuntuOrange else tokens.accent,
                                    tint = Color.White,
                                    onClick = onClose,
                                    tag = "window_close_${window.appId.name.lowercase()}"
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = tokens.windowBorder)

                // App Body
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    content()
                }
            }

            // Bottom-Right Resize Grip when not maximized
            if (window.snapMode != WindowSnapMode.MAXIMIZED && !isCompactWorkspace) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp)
                        .pointerInput(window.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                with(density) {
                                    onResize(dragAmount.x.toDp().value, dragAmount.y.toDp().value)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragHandle,
                        contentDescription = "Resize window",
                        tint = tokens.onShellMuted.copy(alpha = 0.65f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SnapButtonsRow(onSnap: (WindowSnapMode) -> Unit) {
    val tokens = LocalOsTokens.current
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable { onSnap(WindowSnapMode.LEFT) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.VerticalSplit,
                contentDescription = "Snap Left",
                tint = tokens.onShellMuted,
                modifier = Modifier.size(15.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable { onSnap(WindowSnapMode.RIGHT) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "R",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.onShellMuted
            )
        }
    }
}

@Composable
private fun MacTrafficDot(
    color: Color,
    contentDesc: String,
    onClick: () -> Unit,
    tag: String
) {
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(color)
            .border(0.5.dp, Color.Black.copy(alpha = 0.2f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag)
    )
}

@Composable
private fun WinControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    isClose: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val tokens = LocalOsTokens.current
    Box(
        modifier = Modifier
            .size(width = 32.dp, height = 28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isClose) Color(0x33EF4444) else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = if (isClose) Color(0xFFFCA5A5) else tokens.onShell,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
private fun GnomeControlCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    bg: Color,
    tint: Color = LocalOsTokens.current.onShell,
    onClick: () -> Unit,
    tag: String
) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
    }
}
