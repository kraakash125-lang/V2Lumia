package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TileDao {
    @Query("SELECT * FROM tiles ORDER BY sortOrder ASC, pinnedAt ASC")
    fun observeAllTiles(): Flow<List<TileEntity>>

    @Query("SELECT * FROM tiles WHERE folderId IS NULL ORDER BY sortOrder ASC, pinnedAt ASC")
    fun observeTopLevelTiles(): Flow<List<TileEntity>>

    @Query("SELECT * FROM tiles WHERE kind = 'DOCUMENT' ORDER BY pinnedAt DESC")
    fun observeDocumentTiles(): Flow<List<TileEntity>>

    @Query("SELECT COUNT(*) FROM tiles")
    suspend fun getTileCount(): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM tiles WHERE folderId IS NULL")
    suspend fun getMaxSortOrder(): Int

    @Query("SELECT * FROM tiles WHERE packageName = :packageName AND kind = 'APP' LIMIT 1")
    suspend fun findByPackage(packageName: String): TileEntity?

    @Query("SELECT * FROM tiles WHERE documentUri = :uri AND kind = 'DOCUMENT' LIMIT 1")
    suspend fun findByDocumentUri(uri: String): TileEntity?

    @Query("SELECT * FROM tiles WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): TileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tile: TileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tiles: List<TileEntity>)

    @Update
    suspend fun update(tile: TileEntity)

    @Update
    suspend fun updateAll(tiles: List<TileEntity>)

    @Delete
    suspend fun delete(tile: TileEntity)

    @Query("DELETE FROM tiles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE tiles SET folderId = NULL WHERE folderId = :folderId")
    suspend fun detachChildrenFromFolder(folderId: Long)

    @Query("DELETE FROM tiles")
    suspend fun clearAll()

    @Transaction
    suspend fun deleteFolderKeepingChildren(folderId: Long) {
        detachChildrenFromFolder(folderId)
        deleteById(folderId)
    }
}

@Dao
interface CalendarEventDao {
    @Query("SELECT * FROM calendar_events ORDER BY dateMillis ASC")
    fun observeAllEvents(): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: CalendarEventEntity): Long

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteById(id: Long)
}
