package com.example.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.LruCache
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.core.net.toUri
import com.example.data.local.TileEntity
import com.example.data.model.DeviceTelemetry
import com.example.data.model.DocumentMetadata
import com.example.data.model.InstalledAppInfo
import com.example.data.model.TileKind
import com.example.data.model.TileSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppRepository(private val context: Context) {

    // Byte-sized LRU cache (~6 MB) to prevent thrashing on devices with 80+ installed apps
    private val iconCache = object : LruCache<String, Bitmap>(6 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int =
            (value.allocationByteCount / 1024).coerceAtLeast(1)
    }

    suspend fun loadInstalledApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        resolveInfos
            .filter { it.activityInfo.packageName != myPkg }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(pm).toString().trim().ifEmpty { pkg }
                val cacheKey = "$pkg/$act"
                val iconBitmap = iconCache.get(cacheKey) ?: run {
                    val drawable = runCatching { info.loadIcon(pm) }.getOrNull()
                    drawable?.toBitmapSafely(128)?.also { iconCache.put(cacheKey, it) }
                }
                val installTime = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0L)).firstInstallTime
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getPackageInfo(pkg, 0).firstInstallTime
                    }
                }.getOrDefault(0L)

                val firstChar = label.firstOrNull()?.lowercaseChar()
                val sortKey = if (firstChar != null && firstChar in 'a'..'z') {
                    firstChar.toString()
                } else {
                    "#"
                }

                InstalledAppInfo(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    sortKey = sortKey,
                    icon = iconBitmap,
                    installTime = installTime
                )
            }
            .sortedWith(compareBy<InstalledAppInfo>({ it.sortKey == "#" }, { it.label.lowercase(Locale.getDefault()) }))
    }

    fun getAppIcon(packageName: String?, activityName: String?): Bitmap? {
        if (packageName.isNullOrBlank()) return null
        val key = if (!activityName.isNullOrBlank()) "$packageName/$activityName" else packageName
        iconCache.get(key)?.let { return it }
        return runCatching {
            val pm = context.packageManager
            val drawable = if (!activityName.isNullOrBlank()) {
                pm.getActivityIcon(android.content.ComponentName(packageName, activityName))
            } else {
                pm.getApplicationIcon(packageName)
            }
            drawable.toBitmapSafely(128).also { iconCache.put(key, it) }
        }.getOrNull()
    }

    fun buildDefaultStartTiles(installedApps: List<InstalledAppInfo>): List<TileEntity> {
        val list = mutableListOf<TileEntity>()
        var order = 0

        list.add(
            TileEntity(
                kind = TileKind.SYSTEM_CLOCK.name,
                title = "Time & Date",
                size = TileSize.WIDE.name,
                sortOrder = order++
            )
        )
        list.add(
            TileEntity(
                kind = TileKind.SYSTEM_PIN_DOC.name,
                title = "Pin Document",
                subtitle = "PDF, Office, Notes",
                size = TileSize.MEDIUM.name,
                sortOrder = order++,
                colorArgb = 0xFF00ABA9L // Iconic Lumia Teal
            )
        )
        list.add(
            TileEntity(
                kind = TileKind.SYSTEM_PHONE.name,
                title = "Phone",
                size = TileSize.MEDIUM.name,
                sortOrder = order++,
                colorArgb = 0xFF008A00L
            )
        )
        list.add(
            TileEntity(
                kind = TileKind.SYSTEM_MESSAGES.name,
                title = "Messaging",
                size = TileSize.MEDIUM.name,
                sortOrder = order++
            )
        )
        list.add(
            TileEntity(
                kind = TileKind.SYSTEM_CAMERA.name,
                title = "Lumia Camera",
                size = TileSize.MEDIUM.name,
                sortOrder = order++,
                colorArgb = 0xFF6A00FFL
            )
        )
        list.add(
            TileEntity(
                kind = TileKind.SYSTEM_PHOTOS.name,
                title = "Photos",
                subtitle = "Memories",
                size = TileSize.WIDE.name,
                sortOrder = order++
            )
        )
        list.add(
            TileEntity(
                kind = TileKind.SYSTEM_DOCUMENTS_HUB.name,
                title = "Documents",
                subtitle = "Office Hub",
                size = TileSize.MEDIUM.name,
                sortOrder = order++,
                colorArgb = 0xFFD24726L // Office Vermilion
            )
        )
        list.add(
            TileEntity(
                kind = TileKind.SYSTEM_CALENDAR.name,
                title = "Calendar",
                size = TileSize.WIDE.name,
                sortOrder = order++
            )
        )
        list.add(
            TileEntity(
                kind = TileKind.SYSTEM_BATTERY.name,
                title = "System",
                size = TileSize.MEDIUM.name,
                sortOrder = order++,
                colorArgb = 0xFF647687L
            )
        )
        list.add(
            TileEntity(
                kind = TileKind.SYSTEM_SETTINGS.name,
                title = "Settings",
                size = TileSize.MEDIUM.name,
                sortOrder = order++,
                colorArgb = 0xFF3E4A59L
            )
        )

        // Pin a few real detected installed apps automatically so Start feels immediately useful
        installedApps
            .filterNot { app ->
                val low = app.label.lowercase(Locale.getDefault())
                low == "phone" || low == "messages" || low == "camera" || low == "settings" || low == "calendar"
            }
            .take(6)
            .forEachIndexed { idx, app ->
                list.add(
                    TileEntity(
                        kind = TileKind.APP.name,
                        title = app.label,
                        packageName = app.packageName,
                        activityName = app.activityName,
                        size = if (idx < 2) TileSize.MEDIUM.name else TileSize.SMALL.name,
                        sortOrder = order++
                    )
                )
            }

        return list
    }

    fun readDocumentMetadata(uri: Uri): DocumentMetadata {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: "application/octet-stream"
        var name = uri.lastPathSegment?.substringAfterLast('/') ?: "Document"
        var size = 0L

        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                            name = cursor.getString(nameIdx)
                        }
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            size = cursor.getLong(sizeIdx)
                        }
                    }
                }
        }
        return DocumentMetadata(displayName = name, mimeType = mime, sizeBytes = size)
    }

    suspend fun readTextPreviewIfSupported(uriString: String, mimeType: String?, fileName: String): String? =
        withContext(Dispatchers.IO) {
            val ext = fileName.substringAfterLast('.', "").lowercase(Locale.getDefault())
            val isTextLike = mimeType?.startsWith("text/") == true ||
                mimeType == "application/json" ||
                ext in setOf("txt", "md", "csv", "json", "log", "xml", "yaml", "yml")
            if (!isTextLike) return@withContext null

            runCatching {
                val uri = uriString.toUri()
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream)).use { reader ->
                        val sb = StringBuilder()
                        var lineCount = 0
                        while (lineCount < 28 && sb.length < 1800) {
                            val line = reader.readLine() ?: break
                            sb.appendLine(line)
                            lineCount++
                        }
                        sb.toString().trim().ifEmpty { null }
                    }
                }
            }.getOrNull()
        }

    fun readDeviceTelemetry(): DeviceTelemetry {
        val now = Date()
        val is24 = android.text.format.DateFormat.is24HourFormat(context)
        val timeFmt = SimpleDateFormat(if (is24) "HH:mm" else "h:mm", Locale.getDefault())
        val amPmFmt = SimpleDateFormat("a", Locale.getDefault())
        val dayWeekFmt = SimpleDateFormat("EEEE", Locale.getDefault())
        val dayNumFmt = SimpleDateFormat("d", Locale.getDefault())
        val monthYearFmt = SimpleDateFormat("MMM yyyy", Locale.getDefault())
        val shortDateFmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault())

        var batteryPct = 100
        var charging = false
        var tempC = 0f

        runCatching {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val statusIntent = context.registerReceiver(null, filter)
            if (statusIntent != null) {
                val level = statusIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = statusIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                if (level >= 0 && scale > 0) {
                    batteryPct = (level * 100 / scale).coerceIn(0, 100)
                }
                val status = statusIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
                val rawTemp = statusIntent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
                tempC = rawTemp / 10f
            }
        }

        var freeGb = 0f
        var totalGb = 0f
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val blockSize = stat.blockSizeLong.toDouble()
            freeGb = ((stat.availableBlocksLong * blockSize) / (1024.0 * 1024.0 * 1024.0)).toFloat()
            totalGb = ((stat.blockCountLong * blockSize) / (1024.0 * 1024.0 * 1024.0)).toFloat()
        }

        return DeviceTelemetry(
            batteryPercent = batteryPct,
            isCharging = charging,
            batteryTempC = tempC,
            freeStorageGb = freeGb,
            totalStorageGb = totalGb,
            timeText = timeFmt.format(now),
            amPmText = if (is24) "" else amPmFmt.format(now).uppercase(Locale.getDefault()),
            dayOfWeek = dayWeekFmt.format(now).uppercase(Locale.getDefault()),
            dayOfMonth = dayNumFmt.format(now),
            monthYear = monthYearFmt.format(now).uppercase(Locale.getDefault()),
            fullDateShort = shortDateFmt.format(now)
        )
    }

    fun launchApp(packageName: String, activityName: String? = null): Boolean {
        return runCatching {
            val intent = if (!activityName.isNullOrBlank()) {
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = android.content.ComponentName(packageName, activityName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                }
            } else {
                context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            if (intent != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    suspend fun persistCustomWallpaper(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val outFile = File(context.filesDir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
            // Clean up old saved custom wallpapers to prevent disk buildup
            context.filesDir.listFiles { f -> f.name.startsWith("custom_wallpaper_") && f.name.endsWith(".jpg") }
                ?.forEach { it.delete() }
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            Uri.fromFile(outFile).toString()
        }.getOrNull()
    }

    fun openDocument(uriString: String, mimeType: String?): Boolean {
        return runCatching {
            val uri = uriString.toUri()
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType?.takeIf { it.isNotBlank() } ?: "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun shareDocument(uriString: String, mimeType: String?, title: String): Boolean {
        return runCatching {
            val uri = uriString.toUri()
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType?.takeIf { it.isNotBlank() } ?: "*/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share $title").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String): Boolean = runCatching {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun uninstallApp(packageName: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun launchSystemAction(kind: TileKind): Boolean {
        val candidates: List<Intent> = when (kind) {
            TileKind.SYSTEM_PHONE -> listOf(Intent(Intent.ACTION_DIAL))
            TileKind.SYSTEM_MESSAGES -> listOf(
                Intent(Intent.ACTION_SENDTO, "smsto:".toUri()),
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING)
            )
            TileKind.SYSTEM_CAMERA -> listOf(
                Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
                Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            )
            TileKind.SYSTEM_CLOCK -> listOf(
                Intent(AlarmClock.ACTION_SHOW_ALARMS),
                Intent(AlarmClock.ACTION_SHOW_TIMERS)
            )
            TileKind.SYSTEM_PHOTOS -> listOf(
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY),
                Intent(Intent.ACTION_VIEW).apply { type = "image/*" }
            )
            else -> return false
        }
        return candidates.any { candidate ->
            runCatching {
                candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(candidate)
                true
            }.getOrDefault(false)
        }
    }

    fun openSettingsScreen(action: String): Boolean = runCatching {
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openDefaultHomePicker(): Boolean = runCatching {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrElse {
        runCatching {
            val chooser = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(chooser, "Choose Home App"))
            true
        }.getOrDefault(false)
    }

    fun toggleTorch(enable: Boolean): Boolean = runCatching {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
        val cameraId = cm.cameraIdList.firstOrNull { id ->
            val chars = cm.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        } ?: return false
        cm.setTorchMode(cameraId, enable)
        true
    }.getOrDefault(false)

    private fun Drawable.toBitmapSafely(targetPx: Int): Bitmap {
        if (this is BitmapDrawable && this.bitmap != null && !this.bitmap.isRecycled) {
            val src = this.bitmap
            val maxDim = maxOf(src.width, src.height).coerceAtLeast(1)
            if (maxDim <= targetPx) return src
            val scaleFactor = targetPx.toFloat() / maxDim
            val outW = (src.width * scaleFactor).toInt().coerceAtLeast(1)
            val outH = (src.height * scaleFactor).toInt().coerceAtLeast(1)
            return src.scale(outW, outH, true)
        }
        val w = intrinsicWidth.takeIf { it > 0 } ?: targetPx
        val h = intrinsicHeight.takeIf { it > 0 } ?: targetPx
        val scaleFactor = targetPx.toFloat() / maxOf(w, h).coerceAtLeast(1)
        val outW = (w * scaleFactor).toInt().coerceAtLeast(1)
        val outH = (h * scaleFactor).toInt().coerceAtLeast(1)
        val bmp = createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bmp
    }
}
