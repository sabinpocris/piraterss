package com.s.pirate.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.s.pirate.data.local.FeedSourceEntity
import com.s.pirate.data.repository.ArticleRepository
import com.s.pirate.domain.model.Article
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class FeedState {
    data object Idle : FeedState()
    data object Loading : FeedState()
    data class Success(val articles: List<Article>) : FeedState()
    data class Error(val message: String) : FeedState()
}

class HomeViewModel(private val repository: ArticleRepository) : ViewModel() {

    private val _feedState = MutableStateFlow<FeedState>(FeedState.Idle)
    val feedState: StateFlow<FeedState> = _feedState.asStateFlow()

    val feedSources = repository.getFeedSources()

    private val _savedLinks = MutableStateFlow<Set<String>>(emptySet())
    val savedLinks: StateFlow<Set<String>> = _savedLinks.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getSavedArticles().collect { saved ->
                _savedLinks.value = saved.map { it.link }.toSet()
            }
        }
    }

    fun loadFeed(source: FeedSourceEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            _feedState.value = FeedState.Loading
            repository.fetchFeed(source.url, source.name).fold(
                onSuccess = { _feedState.value = FeedState.Success(it) },
                onFailure = { _feedState.value = FeedState.Error(it.message ?: "Failed to load feed") },
            )
        }
    }

    fun loadAllFeeds(sources: List<FeedSourceEntity>) {
        if (sources.isEmpty()) {
            _feedState.value = FeedState.Idle
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _feedState.value = FeedState.Loading
            val results = coroutineScope {
                sources.map { source ->
                    async { repository.fetchFeed(source.url, source.name) }
                }.map { it.await() }
            }
            val allArticles = results.flatMap { it.getOrElse { emptyList() } }
            val firstError = results.firstOrNull { it.isFailure }?.exceptionOrNull()

            _feedState.value = when {
                allArticles.isNotEmpty() -> FeedState.Success(allArticles)
                firstError != null -> FeedState.Error(firstError.message ?: "Failed to load feeds")
                else -> FeedState.Success(emptyList())
            }
        }
    }

    fun toggleSave(article: Article) {
        viewModelScope.launch(Dispatchers.IO) {
            if (_savedLinks.value.contains(article.link)) {
                repository.unsaveArticle(article.link)
            } else {
                repository.saveArticle(article)
            }
        }
    }

    fun addFeedSource(name: String, url: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addFeedSource(name, url)
        }
    }

    fun removeFeedSource(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.removeFeedSource(id)
        }
    }
}
