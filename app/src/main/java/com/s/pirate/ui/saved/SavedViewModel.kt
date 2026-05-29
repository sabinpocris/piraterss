package com.s.pirate.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.s.pirate.data.repository.ArticleRepository
import com.s.pirate.domain.model.Article
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedViewModel(private val repository: ArticleRepository) : ViewModel() {

    val savedArticles: StateFlow<List<Article>> = repository.getSavedArticles()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun unsave(link: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.unsaveArticle(link)
        }
    }
}
