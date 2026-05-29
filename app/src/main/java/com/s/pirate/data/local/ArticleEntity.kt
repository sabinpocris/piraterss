package com.s.pirate.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_articles")
data class ArticleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val link: String,
    val imageUrl: String?,
    val publishDate: String,
    val source: String,
)
