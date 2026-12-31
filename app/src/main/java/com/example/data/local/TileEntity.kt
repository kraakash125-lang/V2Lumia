package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tiles")
data class TileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val title: String,
    val subtitle: String = "",
    val packageName: String? = null,
    val activityName: String? = null,
    val documentUri: String? = null,
    val mimeType: String? = null,
    val documentSizeBytes: Long = 0L,
    val size: String = "MEDIUM",
    val sortOrder: Int = 0,
    val colorArgb: Long? = null,
    val folderId: Long? = null,
    val noteText: String = "",
    val isLiveEnabled: Boolean = true,
    val pinnedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateMillis: Long,
    val timeLabel: String = "All day",
    val note: String = ""
)
