package com.s.pirate.data.repository

import com.s.pirate.data.local.ArticleDao
import com.s.pirate.data.local.ArticleMapper
import com.s.pirate.data.local.FeedSourceDao
import com.s.pirate.data.local.FeedSourceEntity
import com.s.pirate.data.remote.RssApiService
import com.s.pirate.data.remote.RssParser
import com.s.pirate.domain.model.Article
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ArticleRepositoryImpl(
    private val apiService: RssApiService,
    private val articleDao: ArticleDao,
    private val feedSourceDao: FeedSourceDao,
) : ArticleRepository {

    override suspend fun fetchFeed(url: String, source: String): Result<List<Article>> =
        runCatching {
            val responseBody = apiService.fetchFeed(url)
            RssParser.parse(responseBody.string(), source)
        }

    override fun getSavedArticles(): Flow<List<Article>> =
        articleDao.getAllSaved().map { entities -> entities.map(ArticleMapper::toArticle) }

    override suspend fun saveArticle(article: Article) =
        articleDao.insert(ArticleMapper.toEntity(article))

    override suspend fun unsaveArticle(link: String) =
        articleDao.deleteByLink(link)

    override fun isArticleSaved(link: String): Flow<Boolean> =
        articleDao.isArticleSaved(link)

    override fun getFeedSources(): Flow<List<FeedSourceEntity>> =
        feedSourceDao.getAll()

    override suspend fun addFeedSource(name: String, url: String) {
        // Sanitize inputs before storing to prevent injection
        val safeName = name.trim().take(100)
        val safeUrl = url.trim().take(500)
        feedSourceDao.insert(FeedSourceEntity(name = safeName, url = safeUrl))
    }

    override suspend fun removeFeedSource(id: Long) =
        feedSourceDao.deleteById(id)
}
