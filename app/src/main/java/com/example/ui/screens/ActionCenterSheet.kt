package com.example.ui.screens

import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StickyNote2
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppRepository
import com.example.ui.components.formatMetroHeader
import com.example.ui.theme.LocalLumiaColors
import com.example.ui.viewmodel.LauncherUiState
import java.util.Locale

@Composable
fun ActionCenterOverlay(
    uiState: LauncherUiState,
    repository: AppRepository,
    onClose: () -> Unit,
    onToggleTorch: () -> Unit,
    onPinDocument: () -> Unit,
    onAddNote: () -> Unit,
    onAddFolder: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val lumia = LocalLumiaColors.current
    val accent = lumia.accent
    val lowercase = uiState.settings.lowercaseHeaders
    val telemetry = uiState.telemetry

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE080808))
            .clickable(onClick = onClose)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101010))
                .border(0.5.dp, accent.copy(alpha = 0.6f))
                .clickable(enabled = false) {}
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top bar with live clock, date & close button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = telemetry.timeText + if (telemetry.amPmText.isNotBlank()) " ${telemetry.amPmText}" else "",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = telemetry.fullDateShort,
                        style = MaterialTheme.typography.bodyMedium,
                        color = accent
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("action_center_close")
                ) {
                    Icon(Icons.Default.Close, stringResource(R.string.action_close), tint = Color.White)
                }
            }

            Spacer(Modifier.height(14.dp))

            // Real device telemetry strip
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFF1A1A1A))
                        .padding(10.dp)
                ) {
                    Icon(
                        imageVector = if (telemetry.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${telemetry.batteryPercent}%",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        Text(
                            text = if (telemetry.isCharging) "Charging" else "Battery",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFF1A1A1A))
                        .padding(10.dp)
                ) {
                    Icon(Icons.Default.Storage, null, tint = accent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = String.format(Locale.US, "%.1f GB", telemetry.freeStorageGb),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        Text(
                            text = String.format(Locale.US, "free of %.0f GB", telemetry.totalStorageGb),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = formatMetroHeader("quick actions", lowercase),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.6f)
            )
            Spacer(Modifier.height(8.dp))

            // Authentic 4x2 Windows 10 Mobile Quick Action tiles
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                QuickActionTile(
                    icon = Icons.Default.Wifi,
                    label = "Wi-Fi",
                    active = false,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { repository.openSettingsScreen(Settings.ACTION_WIFI_SETTINGS) }
                )
                QuickActionTile(
                    icon = Icons.Default.Bluetooth,
                    label = "Bluetooth",
                    active = false,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { repository.openSettingsScreen(Settings.ACTION_BLUETOOTH_SETTINGS) }
                )
                QuickActionTile(
                    icon = if (uiState.isTorchOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                    label = "Flashlight",
                    active = uiState.isTorchOn,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleTorch
                )
                QuickActionTile(
                    icon = Icons.Default.AirplanemodeActive,
                    label = "Airplane",
                    active = false,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { repository.openSettingsScreen(Settings.ACTION_AIRPLANE_MODE_SETTINGS) }
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                QuickActionTile(
                    icon = Icons.Default.Brightness6,
                    label = "Display",
                    active = false,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { repository.openSettingsScreen(Settings.ACTION_DISPLAY_SETTINGS) }
                )
                QuickActionTile(
                    icon = Icons.Default.VolumeUp,
                    label = "Sound",
                    active = false,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { repository.openSettingsScreen(Settings.ACTION_SOUND_SETTINGS) }
                )
                QuickActionTile(
                    icon = Icons.Default.ScreenRotation,
                    label = "Rotation",
                    active = false,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { repository.openSettingsScreen(Settings.ACTION_DISPLAY_SETTINGS) }
                )
                QuickActionTile(
                    icon = Icons.Default.Settings,
                    label = "All settings",
                    active = true,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onClose()
                        onOpenSettings()
                    }
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = formatMetroHeader("pin to start", lowercase),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.6f)
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                QuickActionTile(
                    icon = Icons.Default.NoteAdd,
                    label = "Document",
                    active = false,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onClose()
                        onPinDocument()
                    }
                )
                QuickActionTile(
                    icon = Icons.AutoMirrored.Filled.StickyNote2,
                    label = "Quick note",
                    active = false,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onClose()
                        onAddNote()
                    }
                )
                QuickActionTile(
                    icon = Icons.Default.CreateNewFolder,
                    label = "Folder",
                    active = false,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onClose()
                        onAddFolder()
                    }
                )
            }

            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(44.dp)
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.35f))
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .height(68.dp)
            .background(if (active) accent else Color(0xFF232323))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
