package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.filled.StickyNote2
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Topic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CalendarEventEntity
import com.example.data.local.TileEntity
import com.example.data.model.DeviceTelemetry
import com.example.data.model.TileKind
import com.example.data.model.TileSize
import com.example.data.model.documentExtensionBadge
import com.example.data.model.formatByteSize
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun MetroTileInterior(
    tile: TileEntity,
    size: TileSize,
    contentColor: Color,
    telemetry: DeviceTelemetry,
    folderChildren: List<TileEntity>,
    calendarEvents: List<CalendarEventEntity>,
    appIcon: Bitmap?,
    liveEnabled: Boolean,
    durationMultiplier: Float,
    docCount: Int
) {
    val kind = TileKind.fromName(tile.kind)
    val shouldFlip = liveEnabled && tile.isLiveEnabled && size != TileSize.SMALL && durationMultiplier > 0f

    when (kind) {
        TileKind.SYSTEM_CLOCK -> ClockLiveTile(size, contentColor, telemetry, shouldFlip, tile.id, durationMultiplier)
        TileKind.SYSTEM_PHOTOS -> PhotosLiveTile(size, tile.title, liveEnabled && durationMultiplier > 0f)
        TileKind.SYSTEM_BATTERY -> BatteryStorageLiveTile(size, contentColor, telemetry, shouldFlip, tile.id, durationMultiplier)
        TileKind.SYSTEM_CALENDAR -> CalendarLiveTile(size, contentColor, telemetry, calendarEvents, shouldFlip, tile.id, durationMultiplier)
        TileKind.SYSTEM_DOCUMENTS_HUB -> DocumentsHubLiveTile(tile.title, size, contentColor, docCount, shouldFlip, tile.id, durationMultiplier)
        TileKind.SYSTEM_PIN_DOC -> StandardIconTile(tile.title, tile.subtitle, Icons.Default.NoteAdd, size, contentColor, null)
        TileKind.SYSTEM_PHONE -> StandardIconTile(tile.title, "", Icons.Default.Phone, size, contentColor, null)
        TileKind.SYSTEM_MESSAGES -> StandardIconTile(tile.title, "", Icons.AutoMirrored.Filled.Message, size, contentColor, null)
        TileKind.SYSTEM_CAMERA -> StandardIconTile(tile.title, "", Icons.Default.CameraAlt, size, contentColor, null)
        TileKind.SYSTEM_SETTINGS -> StandardIconTile(tile.title, "", Icons.Default.Settings, size, contentColor, null)
        TileKind.DOCUMENT -> DocumentLiveTile(tile, size, contentColor, shouldFlip, durationMultiplier)
        TileKind.FOLDER -> FolderLiveTile(tile.title, folderChildren, size, contentColor)
        TileKind.NOTE -> NoteLiveTile(tile, size, contentColor)
        TileKind.APP -> StandardIconTile(
            title = tile.title,
            subtitle = tile.subtitle,
            vectorIcon = Icons.Default.InsertDriveFile,
            size = size,
            contentColor = contentColor,
            bitmap = appIcon
        )
    }
}

@Composable
private fun StandardIconTile(
    title: String,
    subtitle: String,
    vectorIcon: ImageVector,
    size: TileSize,
    contentColor: Color,
    bitmap: Bitmap?
) {
    Box(modifier = Modifier.fillMaxSize()) {
        val iconModifier = when (size) {
            TileSize.SMALL -> Modifier.size(26.dp).align(Alignment.Center)
            TileSize.MEDIUM -> Modifier.size(42.dp).align(Alignment.Center).offset(y = (-6).dp)
            TileSize.WIDE -> Modifier.size(48.dp).align(Alignment.CenterStart).padding(start = 2.dp).offset(x = 18.dp, y = (-4).dp)
            TileSize.LARGE -> Modifier.size(64.dp).align(Alignment.Center).offset(y = (-8).dp)
        }

        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = title,
                modifier = iconModifier,
                contentScale = ContentScale.Fit
            )
        } else {
            Icon(
                imageVector = vectorIcon,
                contentDescription = title,
                tint = contentColor,
                modifier = iconModifier
            )
        }

        if (size == TileSize.WIDE) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp, start = 76.dp)
                    .fillMaxWidth()
            ) {
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (size != TileSize.SMALL) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 9.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun ClockLiveTile(
    size: TileSize,
    contentColor: Color,
    telemetry: DeviceTelemetry,
    shouldFlip: Boolean,
    tileId: Long,
    durationMultiplier: Float
) {
    val front: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp)) {
            if (size == TileSize.SMALL) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Clock",
                    tint = contentColor,
                    modifier = Modifier.size(26.dp).align(Alignment.Center)
                )
            } else {
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = telemetry.timeText,
                            style = if (size == TileSize.MEDIUM) {
                                MaterialTheme.typography.headlineLarge
                            } else {
                                MaterialTheme.typography.displayLarge
                            },
                            color = contentColor,
                            maxLines = 1
                        )
                        if (telemetry.amPmText.isNotBlank()) {
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = telemetry.amPmText,
                                style = MaterialTheme.typography.labelLarge,
                                color = contentColor.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = if (size == TileSize.MEDIUM) 3.dp else 10.dp)
                            )
                        }
                    }
                    Text(
                        text = telemetry.fullDateShort,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.88f),
                        maxLines = 1
                    )
                }
                Text(
                    text = "Time & Date",
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }
        }
    }

    val back: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Text(
                    text = telemetry.dayOfWeek,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor.copy(alpha = 0.85f)
                )
                Text(
                    text = telemetry.monthYear,
                    style = MaterialTheme.typography.displaySmall,
                    color = contentColor
                )
                Text(
                    text = "Tap to open alarms",
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.78f)
                )
            }
        }
    }

    LiveTileFlipBox(
        enabled = shouldFlip,
        seedKey = tileId,
        durationMultiplier = durationMultiplier,
        front = front,
        back = back
    )
}

@Composable
private fun PhotosLiveTile(
    size: TileSize,
    title: String,
    animate: Boolean
) {
    val images = remember {
        listOf(
            R.drawable.img_photos_tile_1_1798433147886,
            R.drawable.img_photos_tile_2_1798433148281
        )
    }
    var index by remember { mutableIntStateOf(0) }
    LaunchedEffect(animate) {
        if (!animate) return@LaunchedEffect
        while (true) {
            delay(5600L)
            index = (index + 1) % images.size
        }
    }
    val (zoom, panX) = rememberKenBurnsOffset(animate)

    Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
        if (size == TileSize.SMALL) {
            Icon(
                imageVector = Icons.Default.PhotoLibrary,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(26.dp).align(Alignment.Center)
            )
        } else {
            Crossfade(
                targetState = images[index],
                animationSpec = tween(durationMillis = 900),
                label = "photos_slide"
            ) { resId ->
                val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
                AsyncImage(
                    model = resId,
                    contentDescription = title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                            translationX = panX
                        }
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 9.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun BatteryStorageLiveTile(
    size: TileSize,
    contentColor: Color,
    telemetry: DeviceTelemetry,
    shouldFlip: Boolean,
    tileId: Long,
    durationMultiplier: Float
) {
    val icon = if (telemetry.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd

    val front: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp)) {
            if (size == TileSize.SMALL) {
                Text(
                    text = "${telemetry.batteryPercent}%",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.CenterStart).offset(y = (-6).dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "Battery",
                        tint = contentColor,
                        modifier = Modifier.size(if (size == TileSize.MEDIUM) 28.dp else 36.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${telemetry.batteryPercent}%",
                        style = if (size == TileSize.MEDIUM) {
                            MaterialTheme.typography.headlineLarge
                        } else {
                            MaterialTheme.typography.displaySmall
                        },
                        color = contentColor
                    )
                }
                Text(
                    text = if (telemetry.isCharging) "Charging" else "Battery",
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }
        }
    }

    val back: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Column(
                modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth()
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f GB free", telemetry.freeStorageGb),
                    style = MaterialTheme.typography.titleLarge,
                    color = contentColor,
                    maxLines = 1
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(contentColor.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(telemetry.usedStorageFraction)
                            .height(5.dp)
                            .background(contentColor)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = String.format(Locale.US, "of %.0f GB", telemetry.totalStorageGb),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.8f)
                )
            }
            Text(
                text = "Storage",
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }

    LiveTileFlipBox(
        enabled = shouldFlip,
        seedKey = tileId,
        durationMultiplier = durationMultiplier,
        front = front,
        back = back
    )
}

@Composable
private fun CalendarLiveTile(
    size: TileSize,
    contentColor: Color,
    telemetry: DeviceTelemetry,
    events: List<CalendarEventEntity>,
    shouldFlip: Boolean,
    tileId: Long,
    durationMultiplier: Float
) {
    val nextEvent = events.firstOrNull()

    val front: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp)) {
            if (size == TileSize.SMALL) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.Center)) {
                    Text(
                        text = telemetry.dayOfMonth,
                        style = MaterialTheme.typography.titleLarge,
                        color = contentColor
                    )
                }
            } else if (size == TileSize.MEDIUM) {
                Column(modifier = Modifier.align(Alignment.CenterStart).offset(y = (-6).dp)) {
                    Text(
                        text = telemetry.dayOfWeek.take(3),
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor.copy(alpha = 0.85f)
                    )
                    Text(
                        text = telemetry.dayOfMonth,
                        style = MaterialTheme.typography.displaySmall,
                        color = contentColor
                    )
                }
                Text(
                    text = "Calendar",
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            } else {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.width(68.dp)) {
                        Text(
                            text = telemetry.dayOfWeek.take(3),
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor.copy(alpha = 0.85f)
                        )
                        Text(
                            text = telemetry.dayOfMonth,
                            style = MaterialTheme.typography.displayMedium,
                            color = contentColor
                        )
                    }
                    Column(modifier = Modifier.weight(1f).padding(start = 6.dp)) {
                        if (nextEvent != null) {
                            Text(
                                text = nextEvent.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = nextEvent.timeLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = telemetry.monthYear,
                                style = MaterialTheme.typography.titleLarge,
                                color = contentColor
                            )
                            Text(
                                text = "Tap to add an event",
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor.copy(alpha = 0.82f)
                            )
                        }
                    }
                }
                Text(
                    text = "Calendar",
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }
        }
    }

    val back: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Agenda",
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (events.isEmpty()) "No events scheduled" else "${events.size} upcoming",
                    style = MaterialTheme.typography.titleLarge,
                    color = contentColor,
                    maxLines = 1
                )
                if (nextEvent != null) {
                    Text(
                        text = nextEvent.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    LiveTileFlipBox(
        enabled = shouldFlip,
        seedKey = tileId,
        durationMultiplier = durationMultiplier,
        front = front,
        back = back
    )
}

@Composable
private fun DocumentsHubLiveTile(
    title: String,
    size: TileSize,
    contentColor: Color,
    docCount: Int,
    shouldFlip: Boolean,
    tileId: Long,
    durationMultiplier: Float
) {
    val front: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 9.dp, vertical = 7.dp)) {
            if (size == TileSize.SMALL) {
                Icon(
                    imageVector = Icons.Default.Topic,
                    contentDescription = title,
                    tint = contentColor,
                    modifier = Modifier.size(24.dp).align(Alignment.Center)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Topic,
                    contentDescription = title,
                    tint = contentColor,
                    modifier = Modifier.size(38.dp).align(Alignment.Center).offset(y = (-6).dp)
                )
                if (docCount > 0) {
                    Text(
                        text = docCount.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = contentColor,
                        modifier = Modifier.align(Alignment.TopEnd).padding(2.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }
        }
    }

    val back: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Text(
                    text = if (docCount == 0) "Office Hub" else "$docCount pinned",
                    style = MaterialTheme.typography.titleLarge,
                    color = contentColor
                )
                Text(
                    text = if (docCount == 0) "Pin PDF, DOCX, XLSX or notes" else "Tap to manage files",
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.85f),
                    maxLines = 2
                )
            }
        }
    }

    LiveTileFlipBox(
        enabled = shouldFlip,
        seedKey = tileId,
        durationMultiplier = durationMultiplier,
        front = front,
        back = back
    )
}

@Composable
private fun DocumentLiveTile(
    tile: TileEntity,
    size: TileSize,
    contentColor: Color,
    shouldFlip: Boolean,
    durationMultiplier: Float
) {
    val badge = documentExtensionBadge(tile.subtitle.ifBlank { tile.title }, tile.mimeType)
    val docIcon = when (badge) {
        "PDF" -> Icons.Default.PictureAsPdf
        "XLS", "XLSX", "CSV", "ODS" -> Icons.Default.TableChart
        "PPT", "PPTX", "ODP" -> Icons.Default.Slideshow
        "JPG", "JPEG", "PNG", "WEBP", "IMG", "GIF" -> Icons.Default.PhotoLibrary
        else -> Icons.Default.Description
    }

    val front: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 9.dp, vertical = 7.dp)) {
            if (size == TileSize.SMALL) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Icon(
                        imageVector = docIcon,
                        contentDescription = tile.title,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = badge.take(4),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = contentColor.copy(alpha = 0.9f),
                        maxLines = 1
                    )
                }
            } else {
                // Top-right crisp file extension badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(contentColor.copy(alpha = 0.22f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = contentColor
                    )
                }

                if (size == TileSize.WIDE || size == TileSize.LARGE) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(top = 6.dp, bottom = 18.dp, end = 36.dp)
                    ) {
                        Icon(
                            imageVector = docIcon,
                            contentDescription = tile.title,
                            tint = contentColor,
                            modifier = Modifier.size(if (size == TileSize.LARGE) 44.dp else 30.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        if (tile.noteText.isNotBlank()) {
                            Text(
                                text = tile.noteText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor.copy(alpha = 0.88f),
                                maxLines = if (size == TileSize.LARGE) 4 else 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = formatByteSize(tile.documentSizeBytes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor.copy(alpha = 0.82f)
                            )
                        }
                    }
                } else {
                    Icon(
                        imageVector = docIcon,
                        contentDescription = tile.title,
                        tint = contentColor,
                        modifier = Modifier
                            .size(36.dp)
                            .align(Alignment.Center)
                            .offset(y = (-4).dp)
                    )
                }

                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    maxLines = if (size == TileSize.LARGE) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }
        }
    }

    val back: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tile.noteText.ifBlank { formatByteSize(tile.documentSizeBytes) },
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.82f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "Tap to open",
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.75f),
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }

    LiveTileFlipBox(
        enabled = shouldFlip,
        seedKey = tile.id,
        durationMultiplier = durationMultiplier,
        front = front,
        back = back
    )
}

@Composable
private fun FolderLiveTile(
    title: String,
    children: List<TileEntity>,
    size: TileSize,
    contentColor: Color
) {
    Box(modifier = Modifier.fillMaxSize().padding(6.dp)) {
        if (children.isEmpty()) {
            Icon(
                imageVector = Icons.Default.FolderOpen,
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier
                    .size(if (size == TileSize.SMALL) 24.dp else 36.dp)
                    .align(Alignment.Center)
                    .offset(y = if (size == TileSize.SMALL) 0.dp else (-6).dp)
            )
        } else {
            // Iconic WP 8.1 / Windows 10 Mobile mini-grid folder preview
            val previewItems = children.take(if (size == TileSize.WIDE || size == TileSize.LARGE) 6 else 4)
            val cols = if (size == TileSize.WIDE) 3 else 2
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (size == TileSize.SMALL) 0.dp else 18.dp)
            ) {
                previewItems.chunked(cols).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        rowItems.forEach { child ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(contentColor.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = child.title.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = contentColor
                                )
                            }
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        if (size != TileSize.SMALL) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 3.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun NoteLiveTile(
    tile: TileEntity,
    size: TileSize,
    contentColor: Color
) {
    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp)) {
        if (size == TileSize.SMALL) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.StickyNote2,
                contentDescription = tile.title,
                tint = contentColor,
                modifier = Modifier.size(22.dp).align(Alignment.Center)
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = tile.noteText.ifBlank { "Tap to edit note..." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.88f),
                    maxLines = when (size) {
                        TileSize.LARGE -> 7
                        TileSize.WIDE -> 3
                        else -> 3
                    },
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "Note",
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.72f),
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }
}
