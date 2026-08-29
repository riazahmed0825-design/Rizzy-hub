package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.WifiEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface WifiDao {
    @Query("SELECT * FROM wifi_entries ORDER BY isFavorite DESC, updatedAt DESC")
    fun getAllEntries(): Flow<List<WifiEntry>>

    @Query("SELECT * FROM wifi_entries WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteEntries(): Flow<List<WifiEntry>>

    @Query("SELECT * FROM wifi_entries WHERE category = :category ORDER BY isFavorite DESC, updatedAt DESC")
    fun getEntriesByCategory(category: String): Flow<List<WifiEntry>>

    @Query("SELECT * FROM wifi_entries WHERE id = :id LIMIT 1")
    fun getEntryById(id: Long): Flow<WifiEntry?>

    @Query("SELECT * FROM wifi_entries WHERE ssid LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY isFavorite DESC, updatedAt DESC")
    fun searchEntries(query: String): Flow<List<WifiEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WifiEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<WifiEntry>)

    @Update
    suspend fun update(entry: WifiEntry)

    @Delete
    suspend fun delete(entry: WifiEntry)

    @Query("DELETE FROM wifi_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM wifi_entries")
    suspend fun getCount(): Int
}
