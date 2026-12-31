package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.local.CalendarEventEntity
import com.example.data.local.TileEntity
import com.example.data.model.DeviceTelemetry
import com.example.data.model.TileSize
import com.example.ui.theme.accentColorFromArgb
import com.example.ui.theme.contrastContentColor

@Composable
fun MetroTileCard(
    tile: TileEntity,
    size: TileSize,
    defaultAccent: Color,
    tileOpacity: Float,
    isEditMode: Boolean,
    isSelectedForEdit: Boolean,
    telemetry: DeviceTelemetry,
    folderChildren: List<TileEntity>,
    calendarEvents: List<CalendarEventEntity>,
    appIcon: Bitmap?,
    liveEnabled: Boolean,
    tiltPressEnabled: Boolean,
    durationMultiplier: Float,
    docCount: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onUnpin: () -> Unit,
    onCycleSize: () -> Unit,
    onCustomize: () -> Unit
) {
    val baseColor = tile.colorArgb?.let { accentColorFromArgb(it) } ?: defaultAccent
    val fillColor = baseColor.copy(alpha = tileOpacity.coerceIn(0.30f, 1.0f))
    val contentColor = contrastContentColor(baseColor)

    val editScale by animateFloatAsState(
        targetValue = when {
            isSelectedForEdit -> 1.02f
            isEditMode -> 0.90f
            else -> 1f
        },
        animationSpec = spring(),
        label = "edit_scale"
    )
    val editAlpha by animateFloatAsState(
        targetValue = when {
            isSelectedForEdit -> 1f
            isEditMode -> 0.56f
            else -> 1f
        },
        animationSpec = spring(),
        label = "edit_alpha"
    )
    val driftDeg = rememberEditModeDrift(active = isEditMode && !isSelectedForEdit, seedKey = tile.id)

    Box(
        modifier = modifier
            .zIndex(if (isSelectedForEdit) 10f else 1f)
            .graphicsLayer {
                scaleX = editScale
                scaleY = editScale
                alpha = editAlpha
                rotationZ = driftDeg
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(fillColor)
                .then(
                    if (isSelectedForEdit) {
                        Modifier.border(2.dp, Color.White)
                    } else {
                        Modifier.border(0.5.dp, Color.White.copy(alpha = 0.08f))
                    }
                )
                .metroTiltClickable(
                    enabled = true,
                    tiltEnabled = tiltPressEnabled && !isEditMode,
                    durationMultiplier = durationMultiplier,
                    onClick = onClick,
                    onLongClick = if (isEditMode) null else onLongClick
                )
                .testTag("tile_${tile.id}")
        ) {
            MetroTileInterior(
                tile = tile,
                size = size,
                contentColor = contentColor,
                telemetry = telemetry,
                folderChildren = folderChildren,
                calendarEvents = calendarEvents,
                appIcon = appIcon,
                liveEnabled = liveEnabled && !isEditMode,
                durationMultiplier = durationMultiplier,
                docCount = docCount
            )
        }

        // Authentic Windows Phone corner edit buttons when this tile is selected
        if (isSelectedForEdit) {
            val handleSpread = if (size == TileSize.SMALL) 16.dp else 10.dp
            CornerEditHandle(
                icon = Icons.Default.Close,
                contentDescription = stringResource(R.string.cd_unpin_tile),
                background = Color(0xFF1A1A1A),
                borderColor = Color.White,
                onClick = onUnpin,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = -handleSpread, y = -handleSpread)
                    .testTag("tile_unpin_button")
            )
            if (size != TileSize.SMALL) {
                CornerEditHandle(
                    icon = Icons.Default.Palette,
                    contentDescription = stringResource(R.string.cd_customize_tile),
                    background = Color(0xFF1A1A1A),
                    borderColor = Color.White,
                    onClick = onCustomize,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = handleSpread, y = -handleSpread)
                        .testTag("tile_customize_button")
                )
            }
            CornerEditHandle(
                icon = Icons.Default.OpenInFull,
                contentDescription = stringResource(R.string.cd_resize_tile),
                background = defaultAccent,
                borderColor = Color.White,
                onClick = onCycleSize,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = handleSpread, y = handleSpread)
                    .testTag("tile_resize_button")
            )
        }
    }
}

@Composable
private fun CornerEditHandle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    background: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Reserve 48dp accessible touch target while keeping visual badge crisp 28dp like Windows Phone
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .background(background, CircleShape)
                .border(1.5.dp, borderColor, CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}
