package com.s.pirate.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.s.pirate.data.repository.ArticleRepository
import com.s.pirate.domain.model.Article
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: ArticleRepository,
    article: Article?,
) : ViewModel() {

    private val _article = MutableStateFlow(article)
    val article: StateFlow<Article?> = _article.asStateFlow()

    private val _isSaved = MutableStateFlow(article?.isSaved ?: false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()

    init {
        article?.let { a ->
            viewModelScope.launch {
                repository.isArticleSaved(a.link).collect { saved ->
                    _isSaved.value = saved
                }
            }
        }
    }

    fun toggleSave() {
        val current = _article.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            if (_isSaved.value) {
                repository.unsaveArticle(current.link)
            } else {
                repository.saveArticle(current)
            }
        }
    }
}
