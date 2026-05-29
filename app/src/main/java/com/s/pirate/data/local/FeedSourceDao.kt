package com.s.pirate.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedSourceDao {

    @Query("SELECT * FROM feed_sources ORDER BY name ASC")
    fun getAll(): Flow<List<FeedSourceEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(source: FeedSourceEntity)

    @Query("DELETE FROM feed_sources WHERE id = :id")
    suspend fun deleteById(id: Long)
}
