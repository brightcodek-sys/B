package com.example.ui.windows

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesktopOs
import com.example.model.LinuxFlavor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalOsTokens
import com.example.viewmodel.DesktopUiState
import java.util.Locale

@Composable
fun FileExplorerContent(
    uiState: DesktopUiState,
    onOpenFolder: (String) -> Unit,
    onSelectFile: (com.example.model.VirtualFileItem) -> Unit,
    onCreateFolder: (String) -> Unit
) {
    val tokens = LocalOsTokens.current
    val context = LocalContext.current
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var pickedDocumentUri by remember { mutableStateOf<String?>(null) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedDocumentUri = uri.lastPathSegment ?: uri.toString()
            runCatching {
                val viewIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(viewIntent)
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedDocumentUri = "Selected image: ${uri.lastPathSegment ?: uri}"
        }
    }

    val sidebarPlaces = listOf("Home", "Desktop", "Documents", "Downloads", "Pictures")
    val currentItems = uiState.customFolders[uiState.currentFolder].orEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(tokens.shellGlass.copy(alpha = 0.5f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "/${uiState.currentFolder}",
                style = MaterialTheme.typography.labelLarge,
                color = tokens.onShell
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { showNewFolderDialog = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = "New Folder", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Folder", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = { openDocLauncher.launch(arrayOf("*/*")) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Device Files", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Device Files", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Photos", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Photos", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        HorizontalDivider(color = tokens.windowBorder)

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Left Places Sidebar
            Column(
                modifier = Modifier
                    .width(140.dp)
                    .fillMaxHeight()
                    .background(tokens.shellGlass.copy(alpha = 0.35f))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Places",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.onShellMuted,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
                sidebarPlaces.forEach { place ->
                    val selected = uiState.currentFolder == place
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) tokens.accent.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable { onOpenFolder(place) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = place,
                            tint = if (selected) tokens.accent else tokens.onShellMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = place,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.onShell,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Real Android Storage readout
                val totalGb = uiState.telemetry.totalStorageGb.coerceAtLeast(1.0)
                val usedRatio = ((totalGb - uiState.telemetry.freeStorageGb) / totalGb).toFloat().coerceIn(0f, 1f)
                Column(modifier = Modifier.padding(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Storage, contentDescription = "Storage", tint = tokens.accent, modifier = Modifier.size(14.dp))
                        Text("Local Disk", style = MaterialTheme.typography.labelSmall, color = tokens.onShell)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { usedRatio },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = tokens.accent
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f GB free", uiState.telemetry.freeStorageGb),
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.onShellMuted
                    )
                }
            }

            // Main File List
            Column(modifier = Modifier.weight(1f).fillMaxHeight().padding(12.dp)) {
                pickedDocumentUri?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.accent,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(currentItems, key = { it.name }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (uiState.selectedFilePreview?.name == item.name) tokens.hoverFill else Color.Transparent
                                )
                                .clickable { onSelectFile(item) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    item.isFolder -> Icons.Rounded.Folder
                                    item.mimeTag == "image" -> Icons.Rounded.Image
                                    else -> Icons.Rounded.Description
                                },
                                contentDescription = item.name,
                                tint = if (item.isFolder) tokens.accent else tokens.onShellMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.onShell,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.sizeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onShellMuted
                            )
                            Text(
                                text = item.modifiedLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onShellMuted
                            )
                        }
                    }
                }

                uiState.selectedFilePreview?.let { file ->
                    HorizontalDivider(color = tokens.windowBorder)
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "Preview: ${file.name}",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.accent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = file.contentPreview.ifBlank { "No text preview available." },
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.onShellMuted
                        )
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("Create Folder") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("Folder name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onCreateFolder(newFolderName)
                    newFolderName = ""
                    showNewFolderDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun TerminalContent(
    uiState: DesktopUiState,
    onExecuteCommand: (String) -> Unit
) {
    val tokens = LocalOsTokens.current
    var commandInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val promptPrefix = when (uiState.preferences.activeOs) {
        DesktopOs.WINDOWS_11 -> "PS C:\\Users\\DeckOS${if (uiState.terminalCwd == "~") "" else "\\${uiState.terminalCwd.removePrefix("~/")}"}>"
        DesktopOs.MAC_OS -> "deckos@Mac-Tablet ${uiState.terminalCwd} %"
        DesktopOs.UBUNTU -> {
            val host = if (uiState.preferences.linuxFlavor == LinuxFlavor.UBUNTU) "ubuntu" else "debian"
            "deckos@$host:${uiState.terminalCwd}$"
        }
    }

    val termBg = when (uiState.preferences.activeOs) {
        DesktopOs.WINDOWS_11 -> Color(0xFF0C1424)
        DesktopOs.MAC_OS -> Color(0xFF141417)
        DesktopOs.UBUNTU -> if (uiState.preferences.linuxFlavor == LinuxFlavor.UBUNTU) Color(0xFF2C001E) else Color(0xFF15171E)
    }

    LaunchedEffect(uiState.terminalHistory.size) {
        if (uiState.terminalHistory.isNotEmpty()) {
            listState.animateScrollToItem(uiState.terminalHistory.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(termBg)
            .padding(12.dp)
    ) {
        // Quick command chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("neofetch", "apps", "free", "df", "ls", "os macos", "os ubuntu", "help", "clear").forEach { chip ->
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onExecuteCommand(chip) },
                    color = Color.White.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = chip,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(uiState.terminalHistory) { entry ->
                Column {
                    entry.command?.let { cmd ->
                        Text(
                            text = "$promptPrefix $cmd",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.5.sp,
                            color = tokens.accent
                        )
                    }
                    if (entry.output.isNotBlank()) {
                        Text(
                            text = entry.output,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.5.sp,
                            color = if (entry.isError) Color(0xFFFCA5A5) else Color(0xFFE5E7EB),
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = promptPrefix,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = tokens.accent
            )
            OutlinedTextField(
                value = commandInput,
                onValueChange = { commandInput = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_command_input"),
                placeholder = {
                    Text("Type command (help, neofetch, apps...)", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                },
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    color = Color.White
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    onExecuteCommand(commandInput)
                    commandInput = ""
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                )
            )
            IconButton(
                onClick = {
                    onExecuteCommand(commandInput)
                    commandInput = ""
                },
                modifier = Modifier.testTag("terminal_run_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = "Execute command", tint = tokens.accent)
            }
        }
    }
}

@Composable
fun BrowserContent(
    uiState: DesktopUiState,
    onOpenUrl: (String) -> Unit
) {
    val tokens = LocalOsTokens.current
    var addressInput by remember { mutableStateOf("https://developer.android.com") }

    val bookmarks = remember {
        listOf(
            "Google Search" to "https://www.google.com",
            "GitHub" to "https://github.com",
            "Wikipedia" to "https://www.wikipedia.org",
            "MDN Web Docs" to "https://developer.mozilla.org",
            "Ubuntu Docs" to "https://help.ubuntu.com",
            "Debian Wiki" to "https://wiki.debian.org",
            "Stack Overflow" to "https://stackoverflow.com",
            "YouTube" to "https://www.youtube.com"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = addressInput,
                onValueChange = { addressInput = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Enter URL or search query") },
                leadingIcon = { Icon(Icons.Rounded.Language, contentDescription = "Address") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onOpenUrl(addressInput) })
            )
            Button(
                onClick = { onOpenUrl(addressInput) },
                colors = ButtonDefaults.buttonColors(containerColor = tokens.accent)
            ) {
                Text("Go")
            }
        }

        Text(
            text = "${uiState.preferences.activeOs.displayName} Quick Bookmarks",
            style = MaterialTheme.typography.titleSmall,
            color = tokens.onShell
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 140.dp),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(bookmarks, key = { it.first }) { (title, url) ->
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            addressInput = url
                            onOpenUrl(url)
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = tokens.hoverFill,
                    border = BorderStroke(1.dp, tokens.windowBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = title, tint = tokens.accent, modifier = Modifier.size(18.dp))
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open", tint = tokens.onShellMuted, modifier = Modifier.size(14.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(title, style = MaterialTheme.typography.labelLarge, color = tokens.onShell)
                        Text(url.removePrefix("https://"), style = MaterialTheme.typography.labelSmall, color = tokens.onShellMuted, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun NotesContent(
    notesText: String,
    onNotesChange: (String) -> Unit
) {
    val tokens = LocalOsTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Auto-saved to local workstation storage",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.onShellMuted
            )
            Text(
                text = "${notesText.length} chars",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.accent
            )
        }
        OutlinedTextField(
            value = notesText,
            onValueChange = onNotesChange,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("notes_editor_input"),
            textStyle = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = tokens.onShell
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = tokens.accent,
                unfocusedBorderColor = tokens.windowBorder
            )
        )
    }
}

@Composable
fun CalculatorContent(
    uiState: DesktopUiState,
    onCalcInput: (String) -> Unit
) {
    val tokens = LocalOsTokens.current
    val rows = listOf(
        listOf("C", "⌫", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("+/-", "0", ".", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(tokens.shellGlass.copy(alpha = 0.5f))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = uiState.calcEquation,
                style = MaterialTheme.typography.labelMedium,
                color = tokens.onShellMuted,
                maxLines = 1
            )
            Text(
                text = uiState.calcDisplay,
                style = MaterialTheme.typography.displayLarge,
                color = tokens.onShell,
                maxLines = 1
            )
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { key ->
                        val isOp = key in listOf("÷", "×", "-", "+", "=")
                        val isEquals = key == "="
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onCalcInput(key) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isEquals -> tokens.accent
                                isOp -> tokens.accent.copy(alpha = 0.22f)
                                else -> tokens.hoverFill
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isEquals) Color.White else tokens.onShell
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
