package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.core.net.toUri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppRepository
import com.example.data.TileLayoutEngine
import com.example.data.local.TileEntity
import com.example.data.model.TileSize
import com.example.data.model.WallpaperMode
import com.example.ui.components.MetroTileCard
import com.example.ui.components.TurnstileTileEntrance
import com.example.ui.theme.LocalLumiaColors
import com.example.ui.theme.accentColorFromArgb
import com.example.ui.viewmodel.LauncherUiState
import kotlin.math.roundToInt

@Composable
fun StartScreen(
    uiState: LauncherUiState,
    repository: AppRepository,
    onTileClick: (TileEntity) -> Unit,
    onTileLongClick: (TileEntity) -> Unit,
    onExitEditMode: () -> Unit,
    onUnpinTile: (Long) -> Unit,
    onCycleTileSize: (Long) -> Unit,
    onCustomizeTile: (TileEntity) -> Unit,
    onMoveTileDirection: (Long, Int, Int) -> Unit,
    onSwapTiles: (Long, Long) -> Unit,
    onPinDocument: (Long?) -> Unit,
    onOpenNewFolder: () -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenActionCenter: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseFolder: () -> Unit
) {
    val lumia = LocalLumiaColors.current
    val settings = uiState.settings
    val accentColor = lumia.accent
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    // Optional live drag-and-drop state when dragging a selected tile in edit mode
    var draggingTileId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clipToBounds()
    ) {
        // Parallax Start Wallpaper behind translucent Metro tiles (reads scroll inside graphicsLayer only)
        StartWallpaperBackdrop(
            wallpaperMode = settings.wallpaperMode,
            customUri = settings.customWallpaperUri,
            isDark = settings.isDarkTheme,
            scrollProvider = { scrollState.value },
            parallaxEnabled = settings.parallaxEnabled
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // Subtle Windows 10 Mobile top header / Action Center trigger
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.dp)
                    .pointerInput(Unit) {
                        var triggered = false
                        detectVerticalDragGestures(
                            onDragStart = { triggered = false },
                            onDragEnd = { triggered = false },
                            onDragCancel = { triggered = false },
                            onVerticalDrag = { _, dragAmount ->
                                if (!triggered && dragAmount > 14f) {
                                    triggered = true
                                    onOpenActionCenter()
                                }
                            }
                        )
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onOpenActionCenter() }
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                        .testTag("action_center_trigger")
                ) {
                    Text(
                        text = uiState.telemetry.timeText,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (settings.isDarkTheme || settings.wallpaperMode != WallpaperMode.NONE) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${uiState.telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = (if (settings.isDarkTheme || settings.wallpaperMode != WallpaperMode.NONE) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        }).copy(alpha = 0.78f)
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_open_action_center),
                        tint = (if (settings.isDarkTheme || settings.wallpaperMode != WallpaperMode.NONE) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        }).copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(Modifier.weight(1f))

                IconButton(
                    onClick = { onPinDocument(null) },
                    modifier = Modifier.testTag("top_pin_doc_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.NoteAdd,
                        contentDescription = stringResource(R.string.cd_pin_document),
                        tint = if (settings.isDarkTheme || settings.wallpaperMode != WallpaperMode.NONE) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                        modifier = Modifier.size(21.dp)
                    )
                }

                IconButton(
                    onClick = onOpenAllApps,
                    modifier = Modifier.testTag("top_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.action_all_apps),
                        tint = if (settings.isDarkTheme || settings.wallpaperMode != WallpaperMode.NONE) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                        modifier = Modifier.size(21.dp)
                    )
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("top_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.action_settings),
                        tint = if (settings.isDarkTheme || settings.wallpaperMode != WallpaperMode.NONE) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Main scrolling Metro Start Live Tile grid
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(uiState.isEditMode) {
                        if (uiState.isEditMode) {
                            detectTapGestures(onTap = { onExitEditMode() })
                        }
                    }
            ) {
                val horizontalPadding = 10.dp
                val gutter = 5.dp
                val columns = settings.columnsCount.coerceAtLeast(4)
                val gridWidth = (maxWidth - horizontalPadding * 2).coerceAtLeast(180.dp)
                val cellSize = ((gridWidth - gutter * (columns - 1)) / columns).coerceAtLeast(36.dp)
                val cellPx = with(density) { (cellSize + gutter).toPx() }

                val layoutResult = remember(uiState.topLevelTiles, columns) {
                    TileLayoutEngine.computeLayout(uiState.topLevelTiles, columns)
                }
                val tileById = remember(uiState.topLevelTiles) {
                    uiState.topLevelTiles.associateBy { it.id }
                }

                // Pre-map loaded app bitmaps to avoid PackageManager lookups during composition
                val appIconMap = remember(uiState.installedApps) {
                    buildMap {
                        uiState.installedApps.forEach { app ->
                            val bmp = app.icon ?: return@forEach
                            put("${app.packageName}/${app.activityName}", bmp)
                            putIfAbsent(app.packageName, bmp)
                        }
                    }
                }

                // Inline Live Folder expansion height calculated dynamically for ALL children
                val openFolderId = uiState.openFolderId
                val openFolderPos = openFolderId?.let { id -> layoutResult.positioned.firstOrNull { it.tileId == id } }
                val openFolderChildren = openFolderId?.let { uiState.childrenOf(it) }.orEmpty()
                val folderCols = 3
                val folderRowCount = if (openFolderChildren.isEmpty()) 1 else ((openFolderChildren.size + folderCols - 1) / folderCols)
                val folderTrayHeightDp = if (openFolderPos != null) {
                    (52.dp + 76.dp * folderRowCount).coerceAtMost(320.dp)
                } else 0.dp
                val openFolderBottomRow = openFolderPos?.let { it.row + it.spanY } ?: Int.MAX_VALUE

                val totalGridHeight = (cellSize * layoutResult.totalRows) +
                    (gutter * (layoutResult.totalRows - 1).coerceAtLeast(0)) +
                    folderTrayHeightDp + 24.dp

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = horizontalPadding)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    // Extra top clearance so edit-mode corner handles on row-0 tiles are never clipped
                    Spacer(Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(totalGridHeight)
                    ) {
                        layoutResult.positioned.forEachIndexed { idx, pos ->
                            val tile = tileById[pos.tileId] ?: return@forEachIndexed
                            val extraShiftY = if (openFolderPos != null && pos.row >= openFolderBottomRow) {
                                folderTrayHeightDp + gutter
                            } else {
                                0.dp
                            }
                            val xDp = (cellSize + gutter) * pos.col
                            val yDp = (cellSize + gutter) * pos.row + extraShiftY
                            val wDp = cellSize * pos.spanX + gutter * (pos.spanX - 1)
                            val hDp = cellSize * pos.spanY + gutter * (pos.spanY - 1)

                            val isBeingDragged = draggingTileId == tile.id
                            val currentDragOffset = if (isBeingDragged) dragOffset else Offset.Zero
                            val isSelected = uiState.editingTileId == tile.id

                            val appIcon = remember(tile.packageName, tile.activityName, appIconMap) {
                                val pkg = tile.packageName ?: return@remember null
                                val act = tile.activityName
                                appIconMap["$pkg/$act"] ?: appIconMap[pkg]
                            }

                            val folderKids = remember(uiState.allTiles, tile.id) {
                                if (tile.kind == "FOLDER") uiState.childrenOf(tile.id) else emptyList()
                            }

                            TurnstileTileEntrance(
                                index = idx,
                                durationMultiplier = settings.animationSpeed.durationMultiplier
                            ) { entranceModifier ->
                                MetroTileCard(
                                    tile = tile,
                                    size = TileSize.fromName(tile.size),
                                    defaultAccent = accentColor,
                                    tileOpacity = settings.tileOpacity,
                                    isEditMode = uiState.isEditMode,
                                    isSelectedForEdit = isSelected,
                                    telemetry = uiState.telemetry,
                                    folderChildren = folderKids,
                                    calendarEvents = uiState.calendarEvents,
                                    appIcon = appIcon,
                                    liveEnabled = settings.liveTilesEnabled,
                                    tiltPressEnabled = settings.tiltPressEnabled,
                                    durationMultiplier = settings.animationSpeed.durationMultiplier,
                                    docCount = uiState.documentTiles.size,
                                    onClick = { onTileClick(tile) },
                                    onLongClick = { onTileLongClick(tile) },
                                    onUnpin = { onUnpinTile(tile.id) },
                                    onCycleSize = { onCycleTileSize(tile.id) },
                                    onCustomize = { onCustomizeTile(tile) },
                                    modifier = entranceModifier
                                        .offset(x = xDp, y = yDp)
                                        .offset {
                                            IntOffset(
                                                currentDragOffset.x.roundToInt(),
                                                currentDragOffset.y.roundToInt()
                                            )
                                        }
                                        .width(wDp)
                                        .height(hDp)
                                        .zIndex(if (isBeingDragged) 20f else if (isSelected) 12f else 1f)
                                        .pointerInput(tile.id, isSelected, layoutResult.positioned) {
                                            // Immediate smooth drag on the selected tile in edit mode (zero long-press race)
                                            if (!isSelected) return@pointerInput
                                            detectDragGestures(
                                                onDragStart = {
                                                    draggingTileId = tile.id
                                                    dragOffset = Offset.Zero
                                                },
                                                onDragEnd = {
                                                    val droppedCenterCol = (pos.col + pos.spanX / 2f) + (dragOffset.x / cellPx)
                                                    val droppedCenterRow = (pos.row + pos.spanY / 2f) + (dragOffset.y / cellPx)
                                                    val target = layoutResult.positioned
                                                        .filter { it.tileId != tile.id }
                                                        .minByOrNull { other ->
                                                            val dx = (other.col + other.spanX / 2f) - droppedCenterCol
                                                            val dy = (other.row + other.spanY / 2f) - droppedCenterRow
                                                            dx * dx + dy * dy
                                                        }
                                                    if (target != null) {
                                                        val dx = kotlin.math.abs((target.col + target.spanX / 2f) - droppedCenterCol)
                                                        val dy = kotlin.math.abs((target.row + target.spanY / 2f) - droppedCenterRow)
                                                        if (dx < 2.8f && dy < 2.8f) {
                                                            onSwapTiles(tile.id, target.tileId)
                                                        }
                                                    }
                                                    draggingTileId = null
                                                    dragOffset = Offset.Zero
                                                },
                                                onDragCancel = {
                                                    draggingTileId = null
                                                    dragOffset = Offset.Zero
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragOffset += dragAmount
                                                }
                                            )
                                        }
                                )
                            }
                        }

                        // Authentic inline Windows Phone Live Folder Expansion Tray
                        if (openFolderPos != null) {
                            val openFolderTile = tileById[openFolderPos.tileId]
                            val trayY = (cellSize + gutter) * openFolderBottomRow
                            Box(
                                modifier = Modifier
                                    .offset(x = 0.dp, y = trayY)
                                    .fillMaxWidth()
                                    .height(folderTrayHeightDp)
                                    .background(Color(0xE8101010))
                                    .border(1.dp, accentColor)
                                    .padding(10.dp)
                                    .zIndex(8f)
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = (openFolderTile?.title ?: "Folder").uppercase(),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = accentColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "CLOSE",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.8f),
                                            modifier = Modifier
                                                .clickable { onCloseFolder() }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    if (openFolderChildren.isEmpty()) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Empty folder • Customize any tile to move it here",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color.White.copy(alpha = 0.7f)
                                            )
                                        }
                                    } else {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(rememberScrollState())
                                        ) {
                                            openFolderChildren.chunked(folderCols).forEach { rowChildren ->
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier.fillMaxWidth().height(70.dp)
                                                ) {
                                                    rowChildren.forEach { child ->
                                                        val childColor = child.colorArgb?.let { accentColorFromArgb(it) } ?: accentColor
                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .fillMaxSize()
                                                                .background(childColor)
                                                                .pointerInput(child.id) {
                                                                    detectTapGestures(
                                                                        onTap = { onTileClick(child) },
                                                                        onLongPress = { onCustomizeTile(child) }
                                                                    )
                                                                }
                                                                .padding(8.dp)
                                                        ) {
                                                            Text(
                                                                text = child.title,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = Color.White,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.align(Alignment.BottomStart)
                                                            )
                                                        }
                                                    }
                                                    repeat(folderCols - rowChildren.size) {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Signature Windows 10 Mobile "all apps ->" footer button at end of Start
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAllApps() }
                            .padding(vertical = 12.dp, horizontal = 4.dp)
                            .testTag("all_apps_footer_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_all_apps),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (settings.isDarkTheme || settings.wallpaperMode != WallpaperMode.NONE) {
                                Color.White
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .border(
                                    1.5.dp,
                                    if (settings.isDarkTheme || settings.wallpaperMode != WallpaperMode.NONE) {
                                        Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onBackground
                                    },
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(R.string.cd_all_apps_arrow),
                                tint = if (settings.isDarkTheme || settings.wallpaperMode != WallpaperMode.NONE) {
                                    Color.White
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(if (uiState.isEditMode) 88.dp else 18.dp))
                }
            }
        }

        // Docked Windows 10 Mobile Edit Bar for effortless directional movement, resize, Pin Doc & Add Folder
        AnimatedVisibility(
            visible = uiState.isEditMode,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            val selectedId = uiState.editingTileId
            val selectedTile = uiState.topLevelTiles.firstOrNull { it.id == selectedId }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xF5111111))
                    .border(0.5.dp, accentColor)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                if (selectedTile != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${selectedTile.title}  •  ${TileSize.fromName(selectedTile.size).gridTag}",
                            style = MaterialTheme.typography.labelLarge,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "HOLD & DRAG OR USE ARROWS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (selectedId != null) {
                        IconButton(onClick = { onMoveTileDirection(selectedId, -1, 0) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_move_left), tint = Color.White)
                        }
                        IconButton(onClick = { onMoveTileDirection(selectedId, 0, -1) }) {
                            Icon(Icons.Default.ArrowUpward, stringResource(R.string.cd_move_up), tint = Color.White)
                        }
                        IconButton(onClick = { onMoveTileDirection(selectedId, 0, 1) }) {
                            Icon(Icons.Default.ArrowDownward, stringResource(R.string.cd_move_down), tint = Color.White)
                        }
                        IconButton(onClick = { onMoveTileDirection(selectedId, 1, 0) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, stringResource(R.string.cd_move_right), tint = Color.White)
                        }
                        IconButton(onClick = { onCycleTileSize(selectedId) }) {
                            Icon(Icons.Default.OpenInFull, stringResource(R.string.cd_resize_tile), tint = accentColor)
                        }
                        if (selectedTile != null) {
                            IconButton(onClick = { onCustomizeTile(selectedTile) }) {
                                Icon(Icons.Default.Palette, stringResource(R.string.cd_customize_tile), tint = Color.White)
                            }
                        }
                    }
                    IconButton(onClick = { onPinDocument(selectedId) }) {
                        Icon(Icons.Default.NoteAdd, stringResource(R.string.cd_pin_document), tint = Color.White)
                    }
                    IconButton(onClick = onOpenNewFolder) {
                        Icon(Icons.Default.CreateNewFolder, stringResource(R.string.action_add_folder), tint = Color.White)
                    }
                    IconButton(
                        onClick = onExitEditMode,
                        modifier = Modifier.testTag("edit_done_button")
                    ) {
                        Icon(Icons.Default.Check, stringResource(R.string.cd_edit_done), tint = accentColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun StartWallpaperBackdrop(
    wallpaperMode: WallpaperMode,
    customUri: String?,
    isDark: Boolean,
    scrollProvider: () -> Int,
    parallaxEnabled: Boolean
) {
    if (wallpaperMode == WallpaperMode.NONE) return

    val model: Any? = when (wallpaperMode) {
        WallpaperMode.COBALT -> R.drawable.img_lumia_wallpaper_1798433147020
        WallpaperMode.AURORA -> R.drawable.img_lumia_wall_aurora_1798433147340
        WallpaperMode.CUSTOM -> customUri?.toUri() ?: R.drawable.img_lumia_wallpaper_1798433147020
        WallpaperMode.NONE -> null
    }
    if (model == null) return

    val previewPainter = if (LocalInspectionMode.current && model is Int) painterResource(model) else null

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = model,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.12f
                    scaleY = 1.18f
                    translationY = if (parallaxEnabled) (-scrollProvider() * 0.16f).coerceIn(-220f, 0f) else 0f
                }
        )
        // Subtle vignette to preserve crisp white tile legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.42f))
                        } else {
                            listOf(Color.Black.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.30f))
                        }
                    )
                )
        )
    }
}
