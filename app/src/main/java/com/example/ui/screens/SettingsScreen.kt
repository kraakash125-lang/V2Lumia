package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AnimationSpeed
import com.example.data.model.WallpaperMode
import com.example.ui.components.formatMetroHeader
import com.example.ui.theme.LocalLumiaColors
import com.example.ui.theme.LumiaAccents
import com.example.ui.viewmodel.LauncherUiState

@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    onClose: () -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetAccentColor: (Long) -> Unit,
    onSetColumnsCount: (Int) -> Unit,
    onSetTileOpacity: (Float) -> Unit,
    onSetWallpaperMode: (WallpaperMode) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onSetParallaxEnabled: (Boolean) -> Unit,
    onSetLiveTilesEnabled: (Boolean) -> Unit,
    onSetTiltPressEnabled: (Boolean) -> Unit,
    onSetAnimationSpeed: (AnimationSpeed) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetLowercaseHeaders: (Boolean) -> Unit,
    onSetDefaultHome: () -> Unit,
    onResetLayout: () -> Unit
) {
    val lumia = LocalLumiaColors.current
    val accent = lumia.accent
    val settings = uiState.settings
    val lowercase = settings.lowercaseHeaders
    val tabs = listOf("theme", "layout", "motion", "home")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("settings_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back_to_start),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = formatMetroHeader("settings", lowercase),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Authentic Windows Phone Pivot Tab strip
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val isSelected = selectedTab == idx
                Column(
                    modifier = Modifier
                        .clickable { selectedTab = idx }
                        .padding(vertical = 6.dp)
                        .testTag("settings_tab_$label")
                ) {
                    Text(
                        text = if (lowercase) label else label.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else lumia.mutedText
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 36.dp else 0.dp)
                            .height(2.5.dp)
                            .background(accent)
                    )
                }
            }
        }

        HorizontalDivider(color = lumia.hairline)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            when (selectedTab) {
                0 -> ThemePivot(
                    uiState = uiState,
                    onSetDarkTheme = onSetDarkTheme,
                    onSetAccentColor = onSetAccentColor
                )
                1 -> LayoutPivot(
                    uiState = uiState,
                    onSetColumnsCount = onSetColumnsCount,
                    onSetTileOpacity = onSetTileOpacity,
                    onSetWallpaperMode = onSetWallpaperMode,
                    onPickCustomWallpaper = onPickCustomWallpaper,
                    onSetParallaxEnabled = onSetParallaxEnabled
                )
                2 -> MotionPivot(
                    uiState = uiState,
                    onSetLiveTilesEnabled = onSetLiveTilesEnabled,
                    onSetTiltPressEnabled = onSetTiltPressEnabled,
                    onSetAnimationSpeed = onSetAnimationSpeed,
                    onSetFontScale = onSetFontScale,
                    onSetLowercaseHeaders = onSetLowercaseHeaders
                )
                3 -> HomePivot(
                    uiState = uiState,
                    onSetDefaultHome = onSetDefaultHome,
                    onResetLayout = onResetLayout
                )
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun ThemePivot(
    uiState: LauncherUiState,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetAccentColor: (Long) -> Unit
) {
    val lumia = LocalLumiaColors.current
    val accent = lumia.accent
    val settings = uiState.settings

    // Live mini Metro preview banner
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .background(if (settings.isDarkTheme) Color.Black else Color.White)
            .border(1.dp, lumia.hairline)
            .padding(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .background(accent.copy(alpha = settings.tileOpacity))
                    .padding(8.dp)
            ) {
                Text(
                    text = uiState.telemetry.timeText,
                    style = MaterialTheme.typography.headlineLarge,
                    color = lumia.onAccent,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(0.6f).fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(accent.copy(alpha = settings.tileOpacity)))
                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(accent.copy(alpha = settings.tileOpacity)))
            }
        }
    }

    Spacer(Modifier.height(20.dp))
    Text("BASE THEME", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OptionTileButton(
            label = "Dark (OLED)",
            selected = settings.isDarkTheme,
            accent = accent,
            modifier = Modifier.weight(1f),
            onClick = { onSetDarkTheme(true) }
        )
        OptionTileButton(
            label = "Light",
            selected = !settings.isDarkTheme,
            accent = accent,
            modifier = Modifier.weight(1f),
            onClick = { onSetDarkTheme(false) }
        )
    }

    Spacer(Modifier.height(22.dp))
    Text("ACCENT COLOR (${LumiaAccents.firstOrNull { it.argb == settings.accentColorArgb }?.name ?: "Custom"})", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
    Spacer(Modifier.height(10.dp))

    LumiaAccents.chunked(5).forEach { row ->
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
        ) {
            row.forEach { swatch ->
                val selected = swatch.argb == settings.accentColorArgb
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .background(swatch.color)
                        .border(if (selected) 2.5.dp else 0.dp, if (selected) Color.White else Color.Transparent)
                        .clickable { onSetAccentColor(swatch.argb) }
                        .testTag("accent_${swatch.name.lowercase().replace(" ", "_")}")
                ) {
                    if (selected) {
                        Icon(Icons.Default.Check, swatch.name, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LayoutPivot(
    uiState: LauncherUiState,
    onSetColumnsCount: (Int) -> Unit,
    onSetTileOpacity: (Float) -> Unit,
    onSetWallpaperMode: (WallpaperMode) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onSetParallaxEnabled: (Boolean) -> Unit
) {
    val lumia = LocalLumiaColors.current
    val accent = lumia.accent
    val settings = uiState.settings

    Text("START GRID DENSITY", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OptionTileButton(
            label = "Standard (4-unit)",
            selected = settings.columnsCount == 4,
            accent = accent,
            modifier = Modifier.weight(1f),
            onClick = { onSetColumnsCount(4) }
        )
        OptionTileButton(
            label = "More tiles (6-unit)",
            selected = settings.columnsCount == 6,
            accent = accent,
            modifier = Modifier.weight(1f),
            onClick = { onSetColumnsCount(6) }
        )
    }

    var localOpacity by remember(settings.tileOpacity) { mutableFloatStateOf(settings.tileOpacity) }

    Spacer(Modifier.height(22.dp))
    Text(
        text = "TILE TRANSPARENCY  (${((1f - localOpacity) * 100).toInt()}%)",
        style = MaterialTheme.typography.labelSmall,
        color = lumia.mutedText
    )
    Slider(
        value = localOpacity,
        onValueChange = { localOpacity = it },
        onValueChangeFinished = { onSetTileOpacity(localOpacity) },
        valueRange = 0.35f..1.0f,
        colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
    )

    Spacer(Modifier.height(18.dp))
    Text("START WALLPAPER", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        WallpaperChoiceCard(
            label = "Solid",
            selected = settings.wallpaperMode == WallpaperMode.NONE,
            previewRes = null,
            accent = accent,
            modifier = Modifier.weight(1f),
            onClick = { onSetWallpaperMode(WallpaperMode.NONE) }
        )
        WallpaperChoiceCard(
            label = "Cobalt",
            selected = settings.wallpaperMode == WallpaperMode.COBALT,
            previewRes = R.drawable.img_lumia_wallpaper_1798433147020,
            accent = accent,
            modifier = Modifier.weight(1f),
            onClick = { onSetWallpaperMode(WallpaperMode.COBALT) }
        )
        WallpaperChoiceCard(
            label = "Aurora",
            selected = settings.wallpaperMode == WallpaperMode.AURORA,
            previewRes = R.drawable.img_lumia_wall_aurora_1798433147340,
            accent = accent,
            modifier = Modifier.weight(1f),
            onClick = { onSetWallpaperMode(WallpaperMode.AURORA) }
        )
    }
    Spacer(Modifier.height(10.dp))
    if (settings.wallpaperMode == WallpaperMode.CUSTOM) {
        Button(
            onClick = onPickCustomWallpaper,
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = lumia.onAccent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Custom photo active — change")
        }
    } else {
        OutlinedButton(
            onClick = onPickCustomWallpaper,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Image, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_choose_wallpaper))
        }
    }

    Spacer(Modifier.height(14.dp))
    SettingToggleRow(
        title = "Parallax scrolling",
        subtitle = "Wallpaper shifts gently beneath tiles as you scroll Start",
        checked = settings.parallaxEnabled,
        accent = accent,
        onCheckedChange = onSetParallaxEnabled
    )
}

@Composable
private fun MotionPivot(
    uiState: LauncherUiState,
    onSetLiveTilesEnabled: (Boolean) -> Unit,
    onSetTiltPressEnabled: (Boolean) -> Unit,
    onSetAnimationSpeed: (AnimationSpeed) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetLowercaseHeaders: (Boolean) -> Unit
) {
    val lumia = LocalLumiaColors.current
    val accent = lumia.accent
    val settings = uiState.settings

    SettingToggleRow(
        title = "Live tile flips",
        subtitle = "3D vertical flips on clock, calendar, system, and document tiles",
        checked = settings.liveTilesEnabled,
        accent = accent,
        onCheckedChange = onSetLiveTilesEnabled
    )
    SettingToggleRow(
        title = "3D tilt press effect",
        subtitle = "Tactile Lumia corner perspective push when tapping tiles",
        checked = settings.tiltPressEnabled,
        accent = accent,
        onCheckedChange = onSetTiltPressEnabled
    )
    SettingToggleRow(
        title = "Lowercase Metro headers",
        subtitle = "Use signature Windows Phone lowercase titles",
        checked = settings.lowercaseHeaders,
        accent = accent,
        onCheckedChange = onSetLowercaseHeaders
    )

    Spacer(Modifier.height(16.dp))
    Text("TRANSITION SPEED", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        AnimationSpeed.entries.forEach { spd ->
            OptionTileButton(
                label = spd.label.substringBefore(" "),
                selected = settings.animationSpeed == spd,
                accent = accent,
                modifier = Modifier.weight(1f),
                onClick = { onSetAnimationSpeed(spd) }
            )
        }
    }

    var localFontScale by remember(settings.fontScale) { mutableFloatStateOf(settings.fontScale) }
    Spacer(Modifier.height(20.dp))
    Text("FONT SIZE  (${(localFontScale * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
    Slider(
        value = localFontScale,
        onValueChange = { localFontScale = it },
        onValueChangeFinished = { onSetFontScale(localFontScale) },
        valueRange = 0.88f..1.16f,
        colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
    )
}

@Composable
private fun HomePivot(
    uiState: LauncherUiState,
    onSetDefaultHome: () -> Unit,
    onResetLayout: () -> Unit
) {
    val lumia = LocalLumiaColors.current
    val accent = lumia.accent

    Text("DEFAULT LAUNCHER", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Set Lumia Start as your Android home screen so pressing the Home button always returns to your Metro tiles.",
        style = MaterialTheme.typography.bodyMedium,
        color = lumia.mutedText
    )
    Spacer(Modifier.height(12.dp))
    Button(
        onClick = onSetDefaultHome,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = lumia.onAccent),
        modifier = Modifier.fillMaxWidth().testTag("set_default_home_button")
    ) {
        Icon(Icons.Default.Home, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.action_set_default_home))
    }

    Spacer(Modifier.height(24.dp))
    Text("START SUMMARY", style = MaterialTheme.typography.labelSmall, color = lumia.mutedText)
    Spacer(Modifier.height(8.dp))
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, lumia.hairline)
            .padding(14.dp)
    ) {
        SummaryLine("Pinned tiles", "${uiState.allTiles.size}")
        SummaryLine("Pinned documents", "${uiState.documentTiles.size}")
        SummaryLine("Installed apps found", "${uiState.installedApps.size}")
        SummaryLine("Grid columns", "${uiState.settings.columnsCount}-unit")
    }

    Spacer(Modifier.height(24.dp))
    OutlinedButton(
        onClick = onResetLayout,
        modifier = Modifier.fillMaxWidth().testTag("reset_layout_button")
    ) {
        Icon(Icons.Default.RestartAlt, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.action_reset_layout))
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = LocalLumiaColors.current.mutedText)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun OptionTileButton(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .border(1.5.dp, if (selected) accent else LocalLumiaColors.current.hairline)
            .background(if (selected) accent else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) LocalLumiaColors.current.onAccent else MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun WallpaperChoiceCard(
    label: String,
    selected: Boolean,
    previewRes: Int?,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .border(if (selected) 2.dp else 1.dp, if (selected) accent else LocalLumiaColors.current.hairline)
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.75f)
                .background(Color.Black)
        ) {
            if (previewRes != null) {
                val p = if (LocalInspectionMode.current) painterResource(previewRes) else null
                AsyncImage(
                    model = previewRes,
                    contentDescription = label,
                    placeholder = p,
                    error = p,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp)
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = LocalLumiaColors.current.mutedText)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = accent)
        )
    }
}
