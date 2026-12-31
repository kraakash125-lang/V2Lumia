package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.TileKind
import com.example.data.model.WallpaperMode
import com.example.ui.screens.ActionCenterOverlay
import com.example.ui.screens.AllAppsScreen
import com.example.ui.screens.AppContextDialog
import com.example.ui.screens.CalendarHubScreen
import com.example.ui.screens.DocumentDetailDialog
import com.example.ui.screens.DocumentsHubScreen
import com.example.ui.screens.NewFolderDialog
import com.example.ui.screens.QuickNoteDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StartScreen
import com.example.ui.screens.TileCustomizeDialog
import com.example.ui.theme.LumiaStartTheme
import com.example.ui.theme.accentColorFromArgb
import com.example.ui.viewmodel.LauncherViewModel
import com.example.ui.viewmodel.UiEvent
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val accentColor = accentColorFromArgb(uiState.settings.accentColorArgb)

            LumiaStartTheme(
                isDarkTheme = uiState.settings.isDarkTheme,
                accentColor = accentColor,
                fontScale = uiState.settings.fontScale
            ) {
                LumiaLauncherRoot(
                    viewModel = viewModel,
                    onUpdateBarContrast = { useDarkBars ->
                        enableEdgeToEdge(
                            statusBarStyle = if (useDarkBars) {
                                SystemBarStyle.dark(Color.TRANSPARENT)
                            } else {
                                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                            },
                            navigationBarStyle = if (useDarkBars) {
                                SystemBarStyle.dark(Color.TRANSPARENT)
                            } else {
                                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                            }
                        )
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshInstalledApps()
    }
}

@Composable
private fun LumiaLauncherRoot(
    viewModel: LauncherViewModel,
    onUpdateBarContrast: (Boolean) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(
        pagerState.currentPage,
        uiState.settings.isDarkTheme,
        uiState.settings.wallpaperMode,
        uiState.isSettingsOpen,
        uiState.isDocumentsHubOpen,
        uiState.isCalendarHubOpen,
        uiState.isActionCenterOpen
    ) {
        val lightSurfaceShowing = !uiState.isActionCenterOpen && (
            pagerState.currentPage == 1 ||
                uiState.isSettingsOpen ||
                uiState.isDocumentsHubOpen ||
                uiState.isCalendarHubOpen
            )
        val useDarkBars = if (lightSurfaceShowing) {
            uiState.settings.isDarkTheme
        } else {
            uiState.isActionCenterOpen || uiState.settings.isDarkTheme || uiState.settings.wallpaperMode != WallpaperMode.NONE
        }
        onUpdateBarContrast(useDarkBars)
    }

    // Zero-permission Storage Access Framework picker for pinning any document as a Start tile
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.pinDocumentFromUri(uri)
        }
    }

    // Zero-permission Android Photo Picker for custom Start wallpaper (persists locally so it survives reboot)
    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.saveCustomWallpaperFromUri(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                }
                is UiEvent.OpenDocumentFallback -> Unit
                UiEvent.RequestDocumentPicker -> {
                    documentPickerLauncher.launch(arrayOf("*/*"))
                }
                UiEvent.RequestWallpaperPicker -> {
                    wallpaperPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            }
        }
    }

    // Authentic Android Launcher Back Stack handling
    val hasOverlayOpen = uiState.isActionCenterOpen ||
        uiState.isSettingsOpen ||
        uiState.isDocumentsHubOpen ||
        uiState.isCalendarHubOpen ||
        uiState.isAlphabetJumpOpen ||
        uiState.isEditMode ||
        uiState.openFolderId != null ||
        pagerState.currentPage != 0

    BackHandler(enabled = hasOverlayOpen) {
        when {
            uiState.isAlphabetJumpOpen -> viewModel.setAlphabetJumpOpen(false)
            uiState.isActionCenterOpen -> viewModel.setActionCenterOpen(false)
            uiState.isSettingsOpen -> viewModel.setSettingsOpen(false)
            uiState.isDocumentsHubOpen -> viewModel.setDocumentsHubOpen(false)
            uiState.isCalendarHubOpen -> viewModel.setCalendarHubOpen(false)
            uiState.openFolderId != null -> viewModel.closeFolder()
            uiState.isEditMode -> viewModel.exitEditMode()
            pagerState.currentPage != 0 -> scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RectangleShape,
                    containerColor = accentColorFromArgb(uiState.settings.accentColorArgb),
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            }
        },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // Iconic Windows Phone horizontal swipe between Start (0) and All Apps (1)
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !uiState.isEditMode,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                if (page == 0) {
                    StartScreen(
                        uiState = uiState,
                        repository = viewModel.repository,
                        onTileClick = viewModel::onTileClick,
                        onTileLongClick = viewModel::onTileLongClick,
                        onExitEditMode = viewModel::exitEditMode,
                        onUnpinTile = viewModel::unpinTile,
                        onCycleTileSize = viewModel::cycleTileSize,
                        onCustomizeTile = viewModel::openCustomizeTile,
                        onMoveTileDirection = viewModel::moveTileDirection,
                        onSwapTiles = viewModel::swapTiles,
                        onPinDocument = viewModel::requestPinDocument,
                        onOpenNewFolder = { viewModel.setNewFolderDialogOpen(true) },
                        onOpenAllApps = {
                            scope.launch { pagerState.animateScrollToPage(1) }
                        },
                        onOpenActionCenter = { viewModel.setActionCenterOpen(true) },
                        onOpenSettings = { viewModel.setSettingsOpen(true) },
                        onCloseFolder = viewModel::closeFolder
                    )
                } else {
                    AllAppsScreen(
                        uiState = uiState,
                        onBackToStart = {
                            scope.launch { pagerState.animateScrollToPage(0) }
                        },
                        onSearchQueryChange = viewModel::setSearchQuery,
                        onToggleAlphabetJump = viewModel::setAlphabetJumpOpen,
                        onLaunchApp = { app ->
                            viewModel.repository.launchApp(app.packageName, app.activityName)
                        },
                        onLongClickApp = { app ->
                            viewModel.setContextApp(app)
                        },
                        onOpenDocument = viewModel::openDocumentTile,
                        onPinDocument = { viewModel.requestPinDocument(null) }
                    )
                }
            }

            // Pull-down Windows 10 Mobile Action Center
            AnimatedVisibility(
                visible = uiState.isActionCenterOpen,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                ActionCenterOverlay(
                    uiState = uiState,
                    repository = viewModel.repository,
                    onClose = { viewModel.setActionCenterOpen(false) },
                    onToggleTorch = viewModel::toggleTorch,
                    onPinDocument = { viewModel.requestPinDocument(null) },
                    onAddNote = { viewModel.setQuickNoteDialogOpen(true) },
                    onAddFolder = { viewModel.setNewFolderDialogOpen(true) },
                    onOpenSettings = { viewModel.setSettingsOpen(true) }
                )
            }

            // Settings Screen
            AnimatedVisibility(
                visible = uiState.isSettingsOpen,
                enter = slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut()
            ) {
                SettingsScreen(
                    uiState = uiState,
                    onClose = { viewModel.setSettingsOpen(false) },
                    onSetDarkTheme = viewModel::setDarkTheme,
                    onSetAccentColor = viewModel::setAccentColor,
                    onSetColumnsCount = viewModel::setColumnsCount,
                    onSetTileOpacity = viewModel::setTileOpacity,
                    onSetWallpaperMode = { mode -> viewModel.setWallpaperMode(mode) },
                    onPickCustomWallpaper = viewModel::requestCustomWallpaper,
                    onSetParallaxEnabled = viewModel::setParallaxEnabled,
                    onSetLiveTilesEnabled = viewModel::setLiveTilesEnabled,
                    onSetTiltPressEnabled = viewModel::setTiltPressEnabled,
                    onSetAnimationSpeed = viewModel::setAnimationSpeed,
                    onSetFontScale = viewModel::setFontScale,
                    onSetLowercaseHeaders = viewModel::setLowercaseHeaders,
                    onSetDefaultHome = { viewModel.repository.openDefaultHomePicker() },
                    onResetLayout = viewModel::resetStartLayout
                )
            }

            // Documents / Office Hub Screen
            AnimatedVisibility(
                visible = uiState.isDocumentsHubOpen,
                enter = slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut()
            ) {
                DocumentsHubScreen(
                    documents = uiState.documentTiles,
                    lowercase = uiState.settings.lowercaseHeaders,
                    onClose = { viewModel.setDocumentsHubOpen(false) },
                    onPinDocument = { viewModel.requestPinDocument(null) },
                    onOpenDocument = viewModel::openDocumentTile,
                    onViewDetails = viewModel::openDocumentDetails,
                    onCustomize = viewModel::openCustomizeTile,
                    onMoveToTop = viewModel::moveTileToTop,
                    onUnpin = viewModel::unpinTile
                )
            }

            // Calendar Hub Screen
            AnimatedVisibility(
                visible = uiState.isCalendarHubOpen,
                enter = slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { it / 3 }) + fadeOut()
            ) {
                CalendarHubScreen(
                    uiState = uiState,
                    onClose = { viewModel.setCalendarHubOpen(false) },
                    onAddEvent = viewModel::addCalendarEvent,
                    onDeleteEvent = viewModel::deleteCalendarEvent
                )
            }
        }
    }

    // Modal Metro Dialogs
    uiState.customizingTile?.let { tile ->
        val folders = remember(uiState.allTiles, tile.id) {
            uiState.allTiles.filter { it.kind == TileKind.FOLDER.name && it.id != tile.id }
        }
        TileCustomizeDialog(
            tile = tile,
            availableFolders = folders,
            onDismiss = viewModel::closeCustomizeTile,
            onSave = { title, size, color, note, folderId, isLive ->
                viewModel.saveCustomizedTile(tile, title, size, color, note, folderId, isLive)
            },
            onMoveToTop = { viewModel.moveTileToTop(tile.id) },
            onOpenDocumentDetails = if (tile.kind == TileKind.DOCUMENT.name) {
                { viewModel.openDocumentDetails(tile) }
            } else null
        )
    }

    uiState.viewingDocument?.let { (tile, preview) ->
        DocumentDetailDialog(
            tile = tile,
            previewText = preview,
            onDismiss = viewModel::closeDocumentDetails,
            onOpenExternal = { viewModel.openDocumentTile(tile) },
            onShare = { viewModel.shareDocumentTile(tile) },
            onCustomize = { viewModel.openCustomizeTile(tile) },
            onUnpin = { viewModel.unpinTile(tile.id) }
        )
    }

    if (uiState.isNewFolderDialogOpen) {
        NewFolderDialog(
            onDismiss = { viewModel.setNewFolderDialogOpen(false) },
            onCreate = viewModel::createFolder
        )
    }

    if (uiState.isQuickNoteDialogOpen) {
        QuickNoteDialog(
            onDismiss = { viewModel.setQuickNoteDialogOpen(false) },
            onCreate = viewModel::createNoteTile
        )
    }

    uiState.contextApp?.let { app ->
        AppContextDialog(
            app = app,
            isPinned = uiState.pinnedPackageNames.contains(app.packageName),
            onDismiss = { viewModel.setContextApp(null) },
            onPinToStart = { viewModel.pinAppToStart(app) },
            onLaunch = { viewModel.repository.launchApp(app.packageName, app.activityName) },
            onAppInfo = { viewModel.repository.openAppInfo(app.packageName) },
            onUninstall = { viewModel.repository.uninstallApp(app.packageName) }
        )
    }
}
