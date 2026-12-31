package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TileEntity
import com.example.data.model.InstalledAppInfo
import com.example.data.model.documentExtensionBadge
import com.example.ui.components.formatMetroHeader
import com.example.ui.theme.LocalLumiaColors
import com.example.ui.theme.accentColorFromArgb
import com.example.ui.viewmodel.LauncherUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AllAppsScreen(
    uiState: LauncherUiState,
    onBackToStart: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleAlphabetJump: (Boolean) -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    onLongClickApp: (InstalledAppInfo) -> Unit,
    onOpenDocument: (TileEntity) -> Unit,
    onPinDocument: () -> Unit
) {
    val lumia = LocalLumiaColors.current
    val accent = lumia.accent
    val lowercase = uiState.settings.lowercaseHeaders
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val filteredApps = uiState.filteredApps
    val filteredDocs = uiState.filteredDocuments
    val pinnedPkgs = uiState.pinnedPackageNames

    val groupedApps = remember(filteredApps) {
        filteredApps.groupBy { it.sortKey }
    }
    val presentLetters = remember(groupedApps) { groupedApps.keys.toSet() }

    // Map each letter header to its LazyColumn item index for instant jump scrolling
    val letterIndices = remember(groupedApps, filteredDocs, uiState.searchQuery) {
        val map = mutableMapOf<String, Int>()
        var cursor = 0
        if (filteredDocs.isNotEmpty()) {
            cursor += 1 + filteredDocs.size
        }
        groupedApps.forEach { (letter, apps) ->
            map[letter] = cursor
            cursor += 1 + apps.size
        }
        map
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Metro header bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(
                    onClick = onBackToStart,
                    modifier = Modifier.testTag("back_to_start_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_to_start),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = formatMetroHeader("all apps", lowercase),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .border(1.dp, accent)
                        .clickable { onPinDocument() }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("all_apps_pin_doc_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.NoteAdd,
                        contentDescription = stringResource(R.string.cd_pin_document),
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = formatMetroHeader("pin doc", lowercase),
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                }
                Spacer(Modifier.width(6.dp))
            }

            // Sharp Metro search input bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .border(1.5.dp, if (uiState.searchQuery.isNotEmpty()) accent else lumia.hairline)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = lumia.mutedText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (uiState.searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.action_search_apps),
                            style = MaterialTheme.typography.bodyLarge,
                            color = lumia.mutedText
                        )
                    }
                    BasicTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("all_apps_search_input")
                    )
                }
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = lumia.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Scrollable alphabetical list + pinned documents section
            if (filteredApps.isEmpty() && filteredDocs.isEmpty() && !uiState.isLoadingApps) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.label_empty_search),
                        style = MaterialTheme.typography.titleMedium,
                        color = lumia.mutedText
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    if (filteredDocs.isNotEmpty()) {
                        item(key = "header_docs") {
                            Text(
                                text = formatMetroHeader(stringResource(R.string.label_pinned_documents), lowercase),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = accent,
                                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
                            )
                        }
                        items(filteredDocs, key = { "doc_${it.id}" }) { doc ->
                            val docColor = doc.colorArgb?.let { accentColorFromArgb(it) } ?: accent
                            val badge = documentExtensionBadge(doc.subtitle.ifBlank { doc.title }, doc.mimeType)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenDocument(doc) }
                                    .padding(vertical = 8.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(docColor)
                                ) {
                                    Text(
                                        text = badge.take(4),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = doc.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (doc.subtitle.isNotBlank()) {
                                        Text(
                                            text = doc.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = lumia.mutedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = lumia.mutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    groupedApps.forEach { (letter, apps) ->
                        item(key = "letter_$letter") {
                            Box(
                                contentAlignment = Alignment.BottomStart,
                                modifier = Modifier
                                    .padding(top = 12.dp, bottom = 6.dp)
                                    .size(48.dp)
                                    .border(1.5.dp, accent)
                                    .clickable { onToggleAlphabetJump(true) }
                                    .padding(start = 8.dp, bottom = 4.dp)
                                    .testTag("jump_header_$letter")
                            ) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Normal),
                                    color = accent
                                )
                            }
                        }

                        items(apps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                            val isPinned = pinnedPkgs.contains(app.packageName)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = { onLaunchApp(app) },
                                        onLongClick = { onLongClickApp(app) }
                                    )
                                    .padding(vertical = 7.dp)
                                    .testTag("app_item_${app.packageName}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(accent)
                                ) {
                                    if (app.icon != null) {
                                        Image(
                                            bitmap = app.icon.asImageBitmap(),
                                            contentDescription = app.label,
                                            modifier = Modifier.size(34.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                    } else {
                                        Text(
                                            text = app.label.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = lumia.onAccent
                                        )
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isPinned) {
                                    Icon(
                                        imageVector = Icons.Default.PushPin,
                                        contentDescription = "Pinned on Start",
                                        tint = accent.copy(alpha = 0.85f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(Modifier.height(32.dp))
                    }
                }
            }
        }

        // Iconic Windows Phone full-screen 4x7 Alphabet Jump List overlay
        AnimatedVisibility(
            visible = uiState.isAlphabetJumpOpen,
            enter = fadeIn() + scaleIn(initialScale = 1.15f),
            exit = fadeOut() + scaleOut(targetScale = 1.15f)
        ) {
            val letters = remember { listOf("#") + ('a'..'z').map { it.toString() } }
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
                    .clickable { onToggleAlphabetJump(false) }
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = formatMetroHeader("jump to", lowercase),
                    style = MaterialTheme.typography.displaySmall,
                    color = accent,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                letters.chunked(4).forEach { rowLetters ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        rowLetters.forEach { letter ->
                            val hasApps = presentLetters.contains(letter)
                            Box(
                                contentAlignment = Alignment.BottomStart,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.15f)
                                    .background(if (hasApps) accent else lumia.elevatedSurface.copy(alpha = 0.45f))
                                    .clickable(enabled = hasApps) {
                                        onToggleAlphabetJump(false)
                                        val idx = letterIndices[letter]
                                        if (idx != null) {
                                            scope.launch { listState.scrollToItem(idx) }
                                        }
                                    }
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (hasApps) lumia.onAccent else lumia.mutedText.copy(alpha = 0.4f)
                                )
                            }
                        }
                        repeat(4 - rowLetters.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
