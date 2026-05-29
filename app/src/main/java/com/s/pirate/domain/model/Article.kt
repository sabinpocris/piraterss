package com.s.pirate.domain.model

data class Article(
    val id: Long = 0,
    val title: String,
    val description: String,
    val link: String,
    val imageUrl: String?,
    val publishDate: String,
    val source: String,
    val isSaved: Boolean = false,
)
