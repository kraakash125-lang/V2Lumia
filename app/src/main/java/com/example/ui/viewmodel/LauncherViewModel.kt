package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.TileLayoutEngine
import com.example.data.local.CalendarEventEntity
import com.example.data.local.LauncherDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.local.TileEntity
import com.example.data.model.AnimationSpeed
import com.example.data.model.DeviceTelemetry
import com.example.data.model.InstalledAppInfo
import com.example.data.model.LauncherSettings
import com.example.data.model.TileKind
import com.example.data.model.TileSize
import com.example.data.model.WallpaperMode
import com.example.data.model.documentMetroColorArgb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

sealed class UiEvent {
    data class ShowMessage(val message: String) : UiEvent()
    data class OpenDocumentFallback(val tile: TileEntity, val previewText: String?) : UiEvent()
    data object RequestDocumentPicker : UiEvent()
    data object RequestWallpaperPicker : UiEvent()
}

data class LauncherUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val allTiles: List<TileEntity> = emptyList(),
    val topLevelTiles: List<TileEntity> = emptyList(),
    val documentTiles: List<TileEntity> = emptyList(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val calendarEvents: List<CalendarEventEntity> = emptyList(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val isLoadingApps: Boolean = true,
    val editingTileId: Long? = null,
    val openFolderId: Long? = null,
    val isTorchOn: Boolean = false,
    val searchQuery: String = "",
    val isAlphabetJumpOpen: Boolean = false,
    val isActionCenterOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val isDocumentsHubOpen: Boolean = false,
    val isCalendarHubOpen: Boolean = false,
    val customizingTile: TileEntity? = null,
    val viewingDocument: Pair<TileEntity, String?>? = null,
    val isNewFolderDialogOpen: Boolean = false,
    val isQuickNoteDialogOpen: Boolean = false,
    val contextApp: InstalledAppInfo? = null
) {
    val isEditMode: Boolean get() = editingTileId != null

    val pinnedPackageNames: Set<String>
        get() = allTiles
            .filter { it.kind == TileKind.APP.name && !it.packageName.isNullOrBlank() }
            .mapNotNull { it.packageName }
            .toSet()

    fun childrenOf(folderId: Long): List<TileEntity> =
        allTiles.filter { it.folderId == folderId }.sortedBy { it.sortOrder }

    val filteredApps: List<InstalledAppInfo>
        get() {
            val q = searchQuery.trim().lowercase(Locale.getDefault())
            if (q.isEmpty()) return installedApps
            return installedApps.filter {
                it.label.lowercase(Locale.getDefault()).contains(q) ||
                    it.packageName.lowercase(Locale.getDefault()).contains(q)
            }
        }

    val filteredDocuments: List<TileEntity>
        get() {
            val q = searchQuery.trim().lowercase(Locale.getDefault())
            if (q.isEmpty()) return documentTiles
            return documentTiles.filter {
                it.title.lowercase(Locale.getDefault()).contains(q) ||
                    it.subtitle.lowercase(Locale.getDefault()).contains(q) ||
                    it.noteText.lowercase(Locale.getDefault()).contains(q)
            }
        }
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val db = LauncherDatabase.getInstance(application)
    private val tileDao = db.tileDao()
    private val eventDao = db.calendarEventDao()
    private val settingsStore = SettingsDataStore(application)
    val repository = AppRepository(application)

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val _isLoadingApps = MutableStateFlow(true)
    private val _telemetry = MutableStateFlow(DeviceTelemetry())
    private val _editingTileId = MutableStateFlow<Long?>(null)
    private val _openFolderId = MutableStateFlow<Long?>(null)
    private val _isTorchOn = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _isAlphabetJumpOpen = MutableStateFlow(false)
    private val _isActionCenterOpen = MutableStateFlow(false)
    private val _isSettingsOpen = MutableStateFlow(false)
    private val _isDocumentsHubOpen = MutableStateFlow(false)
    private val _isCalendarHubOpen = MutableStateFlow(false)
    private val _customizingTile = MutableStateFlow<TileEntity?>(null)
    private val _viewingDocument = MutableStateFlow<Pair<TileEntity, String?>?>(null)
    private val _isNewFolderDialogOpen = MutableStateFlow(false)
    private val _isQuickNoteDialogOpen = MutableStateFlow(false)
    private val _contextApp = MutableStateFlow<InstalledAppInfo?>(null)

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    // Track pending document placement after an existing tile if triggered from edit bar
    private var pendingInsertAfterTileId: Long? = null

    private data class OverlayState(
        val editingTileId: Long? = null,
        val openFolderId: Long? = null,
        val isTorchOn: Boolean = false,
        val searchQuery: String = "",
        val isAlphabetJumpOpen: Boolean = false,
        val isActionCenterOpen: Boolean = false,
        val isSettingsOpen: Boolean = false,
        val isDocumentsHubOpen: Boolean = false,
        val isCalendarHubOpen: Boolean = false,
        val customizingTile: TileEntity? = null,
        val viewingDocument: Pair<TileEntity, String?>? = null,
        val isNewFolderDialogOpen: Boolean = false,
        val isQuickNoteDialogOpen: Boolean = false,
        val contextApp: InstalledAppInfo? = null
    )

    private val overlayFlow = combine(
        combine(
            _editingTileId,
            _openFolderId,
            _isTorchOn,
            _searchQuery,
            _isAlphabetJumpOpen
        ) { editId, folderId, torch, query, jump ->
            arrayOf<Any?>(editId, folderId, torch, query, jump)
        },
        combine(
            _isActionCenterOpen,
            _isSettingsOpen,
            _isDocumentsHubOpen,
            _isCalendarHubOpen,
            _customizingTile
        ) { ac, settings, docs, cal, custom ->
            arrayOf<Any?>(ac, settings, docs, cal, custom)
        },
        combine(
            _viewingDocument,
            _isNewFolderDialogOpen,
            _isQuickNoteDialogOpen,
            _contextApp
        ) { doc, newFolder, note, ctxApp ->
            arrayOf<Any?>(doc, newFolder, note, ctxApp)
        }
    ) { a, b, c ->
        @Suppress("UNCHECKED_CAST")
        OverlayState(
            editingTileId = a[0] as Long?,
            openFolderId = a[1] as Long?,
            isTorchOn = a[2] as Boolean,
            searchQuery = a[3] as String,
            isAlphabetJumpOpen = a[4] as Boolean,
            isActionCenterOpen = b[0] as Boolean,
            isSettingsOpen = b[1] as Boolean,
            isDocumentsHubOpen = b[2] as Boolean,
            isCalendarHubOpen = b[3] as Boolean,
            customizingTile = b[4] as TileEntity?,
            viewingDocument = c[0] as Pair<TileEntity, String?>?,
            isNewFolderDialogOpen = c[1] as Boolean,
            isQuickNoteDialogOpen = c[2] as Boolean,
            contextApp = c[3] as InstalledAppInfo?
        )
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        settingsStore.settingsFlow,
        tileDao.observeAllTiles(),
        _installedApps,
        eventDao.observeAllEvents(),
        combine(_telemetry, _isLoadingApps, overlayFlow) { tel, loading, ov ->
            Triple(tel, loading, ov)
        }
    ) { settings, allTiles, apps, calEvents, meta ->
        val (tel, loading, ov) = meta
        val topLevel = allTiles.filter { it.folderId == null }.sortedWith(compareBy({ it.sortOrder }, { it.pinnedAt }))
        val docs = allTiles.filter { it.kind == TileKind.DOCUMENT.name }.sortedByDescending { it.pinnedAt }
        LauncherUiState(
            settings = settings,
            allTiles = allTiles,
            topLevelTiles = topLevel,
            documentTiles = docs,
            installedApps = apps,
            calendarEvents = calEvents,
            telemetry = tel,
            isLoadingApps = loading,
            editingTileId = ov.editingTileId,
            openFolderId = ov.openFolderId,
            isTorchOn = ov.isTorchOn,
            searchQuery = ov.searchQuery,
            isAlphabetJumpOpen = ov.isAlphabetJumpOpen,
            isActionCenterOpen = ov.isActionCenterOpen,
            isSettingsOpen = ov.isSettingsOpen,
            isDocumentsHubOpen = ov.isDocumentsHubOpen,
            isCalendarHubOpen = ov.isCalendarHubOpen,
            customizingTile = ov.customizingTile,
            viewingDocument = ov.viewingDocument,
            isNewFolderDialogOpen = ov.isNewFolderDialogOpen,
            isQuickNoteDialogOpen = ov.isQuickNoteDialogOpen,
            contextApp = ov.contextApp
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LauncherUiState()
    )

    private val cameraManager: CameraManager? =
        application.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            _isTorchOn.value = enabled
        }
    }

    init {
        runCatching {
            cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        }

        viewModelScope.launch {
            val initialTelemetry = withContext(Dispatchers.IO) { repository.readDeviceTelemetry() }
            _telemetry.value = initialTelemetry

            val apps = repository.loadInstalledApps()
            _installedApps.value = apps
            _isLoadingApps.value = false

            if (tileDao.getTileCount() == 0) {
                tileDao.insertAll(repository.buildDefaultStartTiles(apps))
            }
        }

        // Exact minute-aligned clock ticker + live battery/storage updater
        viewModelScope.launch {
            while (true) {
                val nowMs = System.currentTimeMillis()
                val delayMs = (60_000L - (nowMs % 60_000L) + 150L).coerceIn(1_000L, 60_150L)
                delay(delayMs)
                _telemetry.value = withContext(Dispatchers.IO) { repository.readDeviceTelemetry() }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching {
            cameraManager?.unregisterTorchCallback(torchCallback)
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _installedApps.value = repository.loadInstalledApps()
            _telemetry.value = withContext(Dispatchers.IO) { repository.readDeviceTelemetry() }
        }
    }

    fun refreshTelemetry() {
        viewModelScope.launch {
            _telemetry.value = withContext(Dispatchers.IO) { repository.readDeviceTelemetry() }
        }
    }

    // ---- Tile Tapping & Launching ----

    fun onTileClick(tile: TileEntity) {
        if (_editingTileId.value != null) {
            // In edit mode, tapping another tile selects it for editing/moving
            _editingTileId.value = tile.id
            return
        }

        when (TileKind.fromName(tile.kind)) {
            TileKind.APP -> {
                val pkg = tile.packageName
                if (!pkg.isNullOrBlank()) {
                    val ok = repository.launchApp(pkg, tile.activityName)
                    if (!ok) emitMessage("unable to open ${tile.title.lowercase()}")
                }
            }
            TileKind.DOCUMENT -> openDocumentTile(tile)
            TileKind.FOLDER -> {
                _openFolderId.value = if (_openFolderId.value == tile.id) null else tile.id
            }
            TileKind.NOTE -> {
                _customizingTile.value = tile
            }
            TileKind.SYSTEM_PIN_DOC -> {
                pendingInsertAfterTileId = null
                viewModelScope.launch { _events.emit(UiEvent.RequestDocumentPicker) }
            }
            TileKind.SYSTEM_SETTINGS -> {
                _isSettingsOpen.value = true
            }
            TileKind.SYSTEM_DOCUMENTS_HUB -> {
                _isDocumentsHubOpen.value = true
            }
            TileKind.SYSTEM_CALENDAR -> {
                _isCalendarHubOpen.value = true
            }
            TileKind.SYSTEM_BATTERY -> {
                val ok = repository.openSettingsScreen(Settings.ACTION_BATTERY_SAVER_SETTINGS) ||
                    repository.openSettingsScreen(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
                if (!ok) _isActionCenterOpen.value = true
            }
            TileKind.SYSTEM_PHONE,
            TileKind.SYSTEM_MESSAGES,
            TileKind.SYSTEM_CAMERA,
            TileKind.SYSTEM_CLOCK,
            TileKind.SYSTEM_PHOTOS -> {
                val kind = TileKind.fromName(tile.kind)
                if (!repository.launchSystemAction(kind)) {
                    emitMessage("${tile.title.lowercase()} app not available")
                }
            }
        }
    }

    fun onTileLongClick(tile: TileEntity) {
        _openFolderId.value = null
        _editingTileId.value = tile.id
    }

    fun exitEditMode() {
        _editingTileId.value = null
    }

    fun requestPinDocument(afterTileId: Long? = null) {
        pendingInsertAfterTileId = afterTileId
        viewModelScope.launch { _events.emit(UiEvent.RequestDocumentPicker) }
    }

    fun requestCustomWallpaper() {
        viewModelScope.launch { _events.emit(UiEvent.RequestWallpaperPicker) }
    }

    fun saveCustomWallpaperFromUri(uri: Uri) {
        viewModelScope.launch {
            val savedUri = repository.persistCustomWallpaper(uri)
            if (savedUri != null) {
                settingsStore.setWallpaperMode(WallpaperMode.CUSTOM, savedUri)
                emitMessage("custom wallpaper applied")
            } else {
                emitMessage("unable to load selected image")
            }
        }
    }

    fun pinDocumentFromUri(uri: Uri) {
        viewModelScope.launch {
            val meta = withContext(Dispatchers.IO) { repository.readDocumentMetadata(uri) }
            val uriStr = uri.toString()
            val existing = tileDao.findByDocumentUri(uriStr)
            if (existing != null) {
                emitMessage("${meta.displayName} is already on Start")
                return@launch
            }

            val topLevel = tileDao.observeTopLevelTiles().first().toMutableList()
            val insertAfter = pendingInsertAfterTileId
            pendingInsertAfterTileId = null

            val targetIndex = when {
                insertAfter != null -> {
                    val idx = topLevel.indexOfFirst { it.id == insertAfter }
                    if (idx >= 0) idx + 1 else topLevel.size
                }
                topLevel.isNotEmpty() -> 1.coerceAtMost(topLevel.size)
                else -> 0
            }

            val tileColor = documentMetroColorArgb(meta.displayName, meta.mimeType)
            val newTile = TileEntity(
                kind = TileKind.DOCUMENT.name,
                title = meta.displayName.substringBeforeLast('.').ifBlank { meta.displayName },
                subtitle = meta.displayName,
                documentUri = uriStr,
                mimeType = meta.mimeType,
                documentSizeBytes = meta.sizeBytes,
                size = TileSize.MEDIUM.name,
                colorArgb = tileColor,
                sortOrder = targetIndex,
                isLiveEnabled = true
            )

            // Shift subsequent tiles down first so the new tile lands cleanly in a single position
            val shifted = topLevel.mapIndexed { index, entity ->
                val newOrder = if (index >= targetIndex) index + 1 else index
                entity.copy(sortOrder = newOrder)
            }
            if (shifted.isNotEmpty()) {
                tileDao.updateAll(shifted)
            }
            tileDao.insert(newTile)

            emitMessage("pinned ${newTile.title} to start")
        }
    }

    fun openDocumentTile(tile: TileEntity) {
        val uriStr = tile.documentUri ?: return
        val ok = repository.openDocument(uriStr, tile.mimeType)
        if (!ok) {
            viewModelScope.launch {
                val preview = repository.readTextPreviewIfSupported(uriStr, tile.mimeType, tile.subtitle.ifBlank { tile.title })
                _viewingDocument.value = tile to preview
                emitMessage("no viewer app found — showing details")
            }
        }
    }

    fun openDocumentDetails(tile: TileEntity) {
        viewModelScope.launch {
            val uriStr = tile.documentUri ?: return@launch
            val preview = repository.readTextPreviewIfSupported(uriStr, tile.mimeType, tile.subtitle.ifBlank { tile.title })
            _viewingDocument.value = tile to preview
        }
    }

    fun shareDocumentTile(tile: TileEntity) {
        val uriStr = tile.documentUri ?: return
        repository.shareDocument(uriStr, tile.mimeType, tile.subtitle.ifBlank { tile.title })
    }

    fun closeDocumentDetails() {
        _viewingDocument.value = null
    }

    // ---- Pin Apps, Folders, Notes ----

    fun pinAppToStart(app: InstalledAppInfo) {
        viewModelScope.launch {
            val existing = tileDao.findByPackage(app.packageName)
            if (existing != null) {
                emitMessage("${app.label.lowercase()} is already pinned")
                return@launch
            }
            val nextOrder = tileDao.getMaxSortOrder() + 1
            tileDao.insert(
                TileEntity(
                    kind = TileKind.APP.name,
                    title = app.label,
                    packageName = app.packageName,
                    activityName = app.activityName,
                    size = TileSize.MEDIUM.name,
                    sortOrder = nextOrder
                )
            )
            emitMessage("pinned ${app.label.lowercase()} to start")
        }
    }

    fun createFolder(name: String, colorArgb: Long?) {
        viewModelScope.launch {
            val trimmed = name.trim().ifEmpty { "Folder" }
            val nextOrder = tileDao.getMaxSortOrder() + 1
            val id = tileDao.insert(
                TileEntity(
                    kind = TileKind.FOLDER.name,
                    title = trimmed,
                    size = TileSize.MEDIUM.name,
                    colorArgb = colorArgb,
                    sortOrder = nextOrder
                )
            )
            _isNewFolderDialogOpen.value = false
            emitMessage("created folder $trimmed")
            _editingTileId.value = id
        }
    }

    fun createNoteTile(title: String, body: String, colorArgb: Long?) {
        viewModelScope.launch {
            val nextOrder = tileDao.getMaxSortOrder() + 1
            tileDao.insert(
                TileEntity(
                    kind = TileKind.NOTE.name,
                    title = title.trim().ifEmpty { "Note" },
                    noteText = body.trim(),
                    size = TileSize.WIDE.name,
                    colorArgb = colorArgb,
                    sortOrder = nextOrder
                )
            )
            _isQuickNoteDialogOpen.value = false
            emitMessage("note pinned to start")
        }
    }

    // ---- Edit / Resize / Move / Delete ----

    fun cycleTileSize(tileId: Long) {
        viewModelScope.launch {
            val tile = tileDao.findById(tileId) ?: return@launch
            val current = TileSize.fromName(tile.size)
            val next = current.next()
            tileDao.update(tile.copy(size = next.name))
        }
    }

    fun setTileSize(tileId: Long, size: TileSize) {
        viewModelScope.launch {
            val tile = tileDao.findById(tileId) ?: return@launch
            tileDao.update(tile.copy(size = size.name))
        }
    }

    fun unpinTile(tileId: Long) {
        viewModelScope.launch {
            val tile = tileDao.findById(tileId) ?: return@launch
            if (tile.kind == TileKind.FOLDER.name) {
                tileDao.deleteFolderKeepingChildren(tile.id)
            } else {
                tileDao.delete(tile)
            }
            if (_editingTileId.value == tileId) _editingTileId.value = null
            if (_openFolderId.value == tileId) _openFolderId.value = null
            emitMessage("unpinned ${tile.title.lowercase()}")
        }
    }

    fun moveTileDirection(tileId: Long, dx: Int, dy: Int) {
        viewModelScope.launch {
            val currentList = uiState.value.topLevelTiles.toMutableList()
            val columns = uiState.value.settings.columnsCount
            val layout = TileLayoutEngine.computeLayout(currentList, columns).positioned
            val targetId = TileLayoutEngine.findDirectionalTarget(layout, tileId, dx, dy) ?: return@launch
            swapTilesById(currentList, tileId, targetId)
        }
    }

    fun swapTiles(sourceId: Long, targetId: Long) {
        if (sourceId == targetId) return
        viewModelScope.launch {
            val currentList = uiState.value.topLevelTiles.toMutableList()
            swapTilesById(currentList, sourceId, targetId)
        }
    }

    private suspend fun swapTilesById(list: MutableList<TileEntity>, aId: Long, bId: Long) {
        val aIdx = list.indexOfFirst { it.id == aId }
        val bIdx = list.indexOfFirst { it.id == bId }
        if (aIdx < 0 || bIdx < 0 || aIdx == bIdx) return
        val temp = list[aIdx]
        list[aIdx] = list[bIdx]
        list[bIdx] = temp
        normalizeAndSaveOrders(list)
    }

    fun moveTileToTop(tileId: Long) {
        viewModelScope.launch {
            val list = uiState.value.topLevelTiles.toMutableList()
            val idx = list.indexOfFirst { it.id == tileId }
            if (idx <= 0) return@launch
            val item = list.removeAt(idx)
            list.add(0, item)
            normalizeAndSaveOrders(list)
            emitMessage("moved ${item.title.lowercase()} to top")
        }
    }

    private suspend fun normalizeAndSaveOrders(list: List<TileEntity>) {
        val updated = list.mapIndexed { index, tile -> tile.copy(sortOrder = index) }
        tileDao.updateAll(updated)
    }

    fun saveCustomizedTile(
        tile: TileEntity,
        newTitle: String,
        newSize: TileSize,
        newColorArgb: Long?,
        newNote: String,
        newFolderId: Long?,
        isLiveEnabled: Boolean
    ) {
        viewModelScope.launch {
            val updated = tile.copy(
                title = newTitle.trim().ifEmpty { tile.title },
                size = newSize.name,
                colorArgb = newColorArgb,
                noteText = newNote,
                folderId = newFolderId,
                isLiveEnabled = isLiveEnabled
            )
            tileDao.update(updated)
            _customizingTile.value = null
            emitMessage("tile updated")
        }
    }

    // ---- Calendar Events ----

    fun addCalendarEvent(title: String, timeLabel: String, note: String, dateMillis: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            if (title.isBlank()) return@launch
            eventDao.insert(
                CalendarEventEntity(
                    title = title.trim(),
                    timeLabel = timeLabel.trim().ifEmpty { "All day" },
                    note = note.trim(),
                    dateMillis = dateMillis
                )
            )
            emitMessage("event added to calendar tile")
        }
    }

    fun deleteCalendarEvent(eventId: Long) {
        viewModelScope.launch {
            eventDao.deleteById(eventId)
        }
    }

    // ---- Overlays & App Context ----

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setAlphabetJumpOpen(open: Boolean) {
        _isAlphabetJumpOpen.value = open
    }

    fun setActionCenterOpen(open: Boolean) {
        _isActionCenterOpen.value = open
        if (open) refreshTelemetry()
    }

    fun setSettingsOpen(open: Boolean) {
        _isSettingsOpen.value = open
    }

    fun setDocumentsHubOpen(open: Boolean) {
        _isDocumentsHubOpen.value = open
    }

    fun setCalendarHubOpen(open: Boolean) {
        _isCalendarHubOpen.value = open
    }

    fun openCustomizeTile(tile: TileEntity) {
        _customizingTile.value = tile
    }

    fun closeCustomizeTile() {
        _customizingTile.value = null
    }

    fun closeFolder() {
        _openFolderId.value = null
    }

    fun setNewFolderDialogOpen(open: Boolean) {
        _isNewFolderDialogOpen.value = open
    }

    fun setQuickNoteDialogOpen(open: Boolean) {
        _isQuickNoteDialogOpen.value = open
    }

    fun setContextApp(app: InstalledAppInfo?) {
        _contextApp.value = app
    }

    fun toggleTorch() {
        val next = !_isTorchOn.value
        val ok = repository.toggleTorch(next)
        if (ok) {
            _isTorchOn.value = next
        } else {
            emitMessage("flashlight unavailable on this device")
        }
    }

    // ---- Settings Mutations ----

    fun setDarkTheme(isDark: Boolean) = viewModelScope.launch { settingsStore.setDarkTheme(isDark) }
    fun setAccentColor(argb: Long) = viewModelScope.launch { settingsStore.setAccentColor(argb) }
    fun setColumnsCount(cols: Int) = viewModelScope.launch { settingsStore.setColumnsCount(cols) }
    fun setTileOpacity(opacity: Float) = viewModelScope.launch { settingsStore.setTileOpacity(opacity) }
    fun setWallpaperMode(mode: WallpaperMode, customUri: String? = null) = viewModelScope.launch {
        settingsStore.setWallpaperMode(mode, customUri)
    }
    fun setParallaxEnabled(enabled: Boolean) = viewModelScope.launch { settingsStore.setParallaxEnabled(enabled) }
    fun setLiveTilesEnabled(enabled: Boolean) = viewModelScope.launch { settingsStore.setLiveTilesEnabled(enabled) }
    fun setTiltPressEnabled(enabled: Boolean) = viewModelScope.launch { settingsStore.setTiltPressEnabled(enabled) }
    fun setAnimationSpeed(speed: AnimationSpeed) = viewModelScope.launch { settingsStore.setAnimationSpeed(speed) }
    fun setFontScale(scale: Float) = viewModelScope.launch { settingsStore.setFontScale(scale) }
    fun setLowercaseHeaders(enabled: Boolean) = viewModelScope.launch { settingsStore.setLowercaseHeaders(enabled) }

    fun resetStartLayout() {
        viewModelScope.launch {
            val apps = repository.loadInstalledApps()
            _installedApps.value = apps
            tileDao.clearAll()
            tileDao.insertAll(repository.buildDefaultStartTiles(apps))
            _editingTileId.value = null
            _openFolderId.value = null
            emitMessage("start screen reset")
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch { _events.emit(UiEvent.ShowMessage(message)) }
    }
}
