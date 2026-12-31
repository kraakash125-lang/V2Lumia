package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.CalendarEventEntity
import com.example.data.local.TileEntity
import com.example.data.model.InstalledAppInfo
import com.example.data.model.TileKind
import com.example.data.model.TileSize
import com.example.data.model.documentExtensionBadge
import com.example.data.model.formatByteSize
import com.example.ui.components.formatMetroHeader
import com.example.ui.theme.LocalLumiaColors
import com.example.ui.theme.LumiaAccents
import com.example.ui.theme.accentColorFromArgb
import com.example.ui.viewmodel.LauncherUiState

@Composable
fun TileCustomizeDialog(
    tile: TileEntity,
    availableFolders: List<TileEntity>,
    onDismiss: () -> Unit,
    onSave: (title: String, size: TileSize, colorArgb: Long?, note: String, folderId: Long?, isLive: Boolean) -> Unit,
    onMoveToTop: () -> Unit,
    onOpenDocumentDetails: (() -> Unit)? = null
) {
    val lumia = LocalLumiaColors.current
    val accent = lumia.accent
    var title by remember(tile.id) { mutableStateOf(tile.title) }
    var size by remember(tile.id) { mutableStateOf(TileSize.fromName(tile.size)) }
    var colorArgb by remember(tile.id) { mutableStateOf(tile.colorArgb) }
    var note by remember(tile.id) { mutableStateOf(tile.noteText) }
    var selectedFolderId by remember(tile.id) { mutableStateOf(tile.folderId) }
    var isLive by remember(tile.id) { mutableStateOf(tile.isLiveEnabled) }
    val isFolder = tile.kind == TileKind.FOLDER.name
    val isDocument = tile.kind == TileKind.DOCUMENT.name

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, accent)
                .padding(18.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "customize tile",
                style = MaterialTheme.typography.headlineLarge,
                color = accent
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Text("TILE SIZE", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TileSize.entries.forEach { option ->
                    val selected = size == option
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.5.dp, if (selected) accent else lumia.hairline)
                            .background(if (selected) accent else Color.Transparent)
                            .clickable { size = option }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(
                            text = option.gridTag,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) lumia.onAccent else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("TILE COLOR", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .border(2.dp, if (colorArgb == null) Color.White else lumia.hairline)
                            .background(accent)
                            .clickable { colorArgb = null }
                    ) {
                        Text("auto", style = MaterialTheme.typography.labelSmall, color = lumia.onAccent)
                    }
                }
                items(LumiaAccents, key = { it.name }) { swatch ->
                    val selected = colorArgb == swatch.argb
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .background(swatch.color)
                            .border(if (selected) 2.5.dp else 0.dp, if (selected) Color.White else Color.Transparent)
                            .clickable { colorArgb = swatch.argb }
                    ) {
                        if (selected) {
                            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(if (isDocument) "Document note / summary" else "Live tile caption") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            if (!isFolder && availableFolders.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("PLACE IN FOLDER", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FolderAssignChip("Start root", selectedFolderId == null, accent) {
                            selectedFolderId = null
                        }
                    }
                    items(availableFolders, key = { it.id }) { folder ->
                        FolderAssignChip(folder.title, selectedFolderId == folder.id, accent) {
                            selectedFolderId = folder.id
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Live flip animation",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = isLive, onCheckedChange = { isLive = it })
            }

            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        onMoveToTop()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.VerticalAlignTop, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Top")
                }
                if (isDocument && onOpenDocumentDetails != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenDocumentDetails()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Description, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Details")
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel))
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onSave(title, size, colorArgb, note, selectedFolderId, isLive) },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = lumia.onAccent)
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}

@Composable
private fun FolderAssignChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .border(1.dp, if (selected) accent else LocalLumiaColors.current.hairline)
            .background(if (selected) accent else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) LocalLumiaColors.current.onAccent else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun DocumentDetailDialog(
    tile: TileEntity,
    previewText: String?,
    onDismiss: () -> Unit,
    onOpenExternal: () -> Unit,
    onShare: () -> Unit,
    onCustomize: () -> Unit,
    onUnpin: () -> Unit
) {
    val lumia = LocalLumiaColors.current
    val docColor = tile.colorArgb?.let { accentColorFromArgb(it) } ?: lumia.accent
    val badge = documentExtensionBadge(tile.subtitle.ifBlank { tile.title }, tile.mimeType)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, docColor)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(docColor)
                    .padding(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .border(1.5.dp, Color.White)
                ) {
                    Text(
                        text = badge.take(4),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tile.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${formatByteSize(tile.documentSizeBytes)} • ${tile.mimeType ?: "document"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                if (tile.noteText.isNotBlank()) {
                    Text("NOTE", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
                    Spacer(Modifier.height(4.dp))
                    Text(tile.noteText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(12.dp))
                }

                if (!previewText.isNullOrBlank()) {
                    Text("TEXT PREVIEW", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, lumia.hairline)
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = previewText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onOpenExternal,
                        colors = ButtonDefaults.buttonColors(containerColor = docColor, contentColor = Color.White),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Launch, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open")
                    }
                    OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Share, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onCustomize()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Palette, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Style")
                    }
                    OutlinedButton(
                        onClick = {
                            onUnpin()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Unpin")
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentsHubScreen(
    documents: List<TileEntity>,
    lowercase: Boolean,
    onClose: () -> Unit,
    onPinDocument: () -> Unit,
    onOpenDocument: (TileEntity) -> Unit,
    onViewDetails: (TileEntity) -> Unit,
    onCustomize: (TileEntity) -> Unit,
    onMoveToTop: (Long) -> Unit,
    onUnpin: (Long) -> Unit
) {
    val lumia = LocalLumiaColors.current
    val accent = lumia.accent
    var filter by remember { mutableStateOf("All") }
    val filters = listOf("All", "PDF", "Docs", "Sheets", "Slides", "Text", "Images")

    val shownDocs = remember(documents, filter) {
        if (filter == "All") documents else documents.filter { doc ->
            val badge = documentExtensionBadge(doc.subtitle.ifBlank { doc.title }, doc.mimeType)
            when (filter) {
                "PDF" -> badge == "PDF"
                "Docs" -> badge in setOf("DOC", "DOCX", "ODT", "RTF")
                "Sheets" -> badge in setOf("XLS", "XLSX", "CSV", "ODS")
                "Slides" -> badge in setOf("PPT", "PPTX", "ODP")
                "Text" -> badge in setOf("TXT", "MD", "JSON", "LOG", "XML")
                "Images" -> badge in setOf("JPG", "JPEG", "PNG", "WEBP", "IMG", "GIF")
                else -> true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back_to_start), tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                text = formatMetroHeader("documents", lowercase),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onPinDocument,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = lumia.onAccent),
                modifier = Modifier.padding(end = 8.dp).testTag("hub_pin_doc_button")
            ) {
                Icon(Icons.Default.NoteAdd, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(formatMetroHeader("pin", lowercase))
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { f ->
                val selected = filter == f
                Box(
                    modifier = Modifier
                        .border(1.dp, if (selected) accent else lumia.hairline)
                        .background(if (selected) accent else Color.Transparent)
                        .clickable { filter = f }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (lowercase) f.lowercase() else f,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) lumia.onAccent else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        if (shownDocs.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.label_no_documents),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.label_no_documents_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = lumia.mutedText
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onPinDocument,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = lumia.onAccent)
                    ) {
                        Icon(Icons.Default.NoteAdd, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(formatMetroHeader("pin document", lowercase))
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(shownDocs, key = { it.id }) { doc ->
                    val docColor = doc.colorArgb?.let { accentColorFromArgb(it) } ?: accent
                    val badge = documentExtensionBadge(doc.subtitle.ifBlank { doc.title }, doc.mimeType)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, lumia.hairline)
                            .clickable { onOpenDocument(doc) }
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(48.dp).background(docColor)
                            ) {
                                Text(badge.take(4), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${formatByteSize(doc.documentSizeBytes)} • ${TileSize.fromName(doc.size).gridTag} tile",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = lumia.mutedText
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = lumia.hairline)
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        ) {
                            IconButton(onClick = { onViewDetails(doc) }) {
                                Icon(Icons.Default.Info, "Details", tint = MaterialTheme.colorScheme.onSurface)
                            }
                            IconButton(onClick = { onCustomize(doc) }) {
                                Icon(Icons.Default.Palette, "Customize", tint = MaterialTheme.colorScheme.onSurface)
                            }
                            IconButton(onClick = { onMoveToTop(doc.id) }) {
                                Icon(Icons.Default.VerticalAlignTop, "Move to top", tint = accent)
                            }
                            IconButton(onClick = { onUnpin(doc.id) }) {
                                Icon(Icons.Default.Delete, "Unpin", tint = lumia.mutedText)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarHubScreen(
    uiState: LauncherUiState,
    onClose: () -> Unit,
    onAddEvent: (String, String, String) -> Unit,
    onDeleteEvent: (Long) -> Unit
) {
    val lumia = LocalLumiaColors.current
    val accent = lumia.accent
    val lowercase = uiState.settings.lowercaseHeaders
    var title by remember { mutableStateOf("") }
    var timeLabel by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back_to_start), tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                text = formatMetroHeader("calendar", lowercase),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = uiState.telemetry.dayOfMonth,
                    style = MaterialTheme.typography.displayLarge,
                    color = accent
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    Text(uiState.telemetry.dayOfWeek, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text(uiState.telemetry.monthYear, style = MaterialTheme.typography.bodyMedium, color = lumia.mutedText)
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event title") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = timeLabel,
                    onValueChange = { timeLabel = it },
                    label = { Text("Time") },
                    placeholder = { Text("10:00") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAddEvent(title, timeLabel.ifBlank { "All day" }, "")
                        title = ""
                        timeLabel = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = lumia.onAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(formatMetroHeader(stringResource(R.string.action_add_reminder), lowercase))
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            if (uiState.calendarEvents.isEmpty()) {
                item {
                    Text(
                        text = "No events yet — events added here appear live on your Start Calendar tile.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lumia.mutedText
                    )
                }
            } else {
                items(uiState.calendarEvents, key = { it.id }) { event ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, lumia.hairline)
                            .padding(12.dp)
                    ) {
                        Box(modifier = Modifier.width(4.dp).height(34.dp).background(accent))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(event.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(event.timeLabel, style = MaterialTheme.typography.labelMedium, color = accent)
                        }
                        IconButton(onClick = { onDeleteEvent(event.id) }) {
                            Icon(Icons.Default.Delete, "Delete event", tint = lumia.mutedText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewFolderDialog(
    onDismiss: () -> Unit,
    onCreate: (String, Long?) -> Unit
) {
    val lumia = LocalLumiaColors.current
    var name by remember { mutableStateOf("") }
    var colorArgb by remember { mutableStateOf<Long?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, lumia.accent)
                .padding(18.dp)
        ) {
            Text("new live folder", style = MaterialTheme.typography.headlineLarge, color = lumia.accent)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Folder name") },
                placeholder = { Text("Work, Media, Docs...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(LumiaAccents.take(10), key = { it.name }) { swatch ->
                    val selected = colorArgb == swatch.argb
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .background(swatch.color)
                            .border(if (selected) 2.dp else 0.dp, Color.White)
                            .clickable { colorArgb = swatch.argb }
                    ) {
                        if (selected) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onCreate(name, colorArgb) },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = lumia.accent, contentColor = lumia.onAccent)
                ) { Text("Create") }
            }
        }
    }
}

@Composable
fun QuickNoteDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, Long?) -> Unit
) {
    val lumia = LocalLumiaColors.current
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var colorArgb by remember { mutableStateOf<Long?>(0xFFF0A30AL) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, lumia.accent)
                .padding(18.dp)
        ) {
            Text("pin quick note", style = MaterialTheme.typography.headlineLarge, color = lumia.accent)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Note text") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onCreate(title, body, colorArgb) },
                    enabled = title.isNotBlank() || body.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = lumia.accent, contentColor = lumia.onAccent)
                ) { Text("Pin") }
            }
        }
    }
}

@Composable
fun AppContextDialog(
    app: InstalledAppInfo,
    isPinned: Boolean,
    onDismiss: () -> Unit,
    onPinToStart: () -> Unit,
    onLaunch: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val lumia = LocalLumiaColors.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, lumia.accent)
                .padding(16.dp)
        ) {
            Text(app.label, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
            Spacer(Modifier.height(14.dp))
            ContextRow(Icons.Default.PushPin, if (isPinned) "Already pinned to Start" else "Pin to Start", lumia.accent) {
                onPinToStart()
                onDismiss()
            }
            ContextRow(Icons.Default.Launch, "Launch app", MaterialTheme.colorScheme.onSurface) {
                onLaunch()
                onDismiss()
            }
            ContextRow(Icons.Default.Info, "App info", MaterialTheme.colorScheme.onSurface) {
                onAppInfo()
                onDismiss()
            }
            ContextRow(Icons.Default.Delete, "Uninstall", Color(0xFFE51400)) {
                onUninstall()
                onDismiss()
            }
        }
    }
}

@Composable
private fun ContextRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp)
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = tint)
    }
}
