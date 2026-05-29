package com.s.pirate.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Query("SELECT * FROM saved_articles ORDER BY id DESC")
    fun getAllSaved(): Flow<List<ArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(article: ArticleEntity)

    @Query("DELETE FROM saved_articles WHERE link = :link")
    suspend fun deleteByLink(link: String)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_articles WHERE link = :link)")
    fun isArticleSaved(link: String): Flow<Boolean>
}
