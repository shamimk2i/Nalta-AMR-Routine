package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routine_entries ORDER BY season, weekday, periodNumber")
    fun observeAll(): Flow<List<RoutineEntryEntity>>

    @Query("SELECT * FROM routine_entries")
    suspend fun getAllOnce(): List<RoutineEntryEntity>

    @Query("SELECT COUNT(*) FROM routine_entries")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<RoutineEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: RoutineEntryEntity)

    @Query("DELETE FROM routine_entries WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM routine_entries")
    suspend fun deleteAll()
}
