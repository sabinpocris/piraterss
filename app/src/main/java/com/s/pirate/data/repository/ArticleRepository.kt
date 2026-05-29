package com.s.pirate.data.repository

import com.s.pirate.data.local.FeedSourceEntity
import com.s.pirate.domain.model.Article
import kotlinx.coroutines.flow.Flow

interface ArticleRepository {
    suspend fun fetchFeed(url: String, source: String): Result<List<Article>>
    fun getSavedArticles(): Flow<List<Article>>
    suspend fun saveArticle(article: Article)
    suspend fun unsaveArticle(link: String)
    fun isArticleSaved(link: String): Flow<Boolean>
    fun getFeedSources(): Flow<List<FeedSourceEntity>>
    suspend fun addFeedSource(name: String, url: String)
    suspend fun removeFeedSource(id: Long)
}
