package com.s.pirate

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.s.pirate.data.local.AppDatabase
import com.s.pirate.data.remote.RetrofitInstance
import com.s.pirate.data.preferences.UserPreferences
import com.s.pirate.data.repository.ArticleRepository
import com.s.pirate.data.repository.ArticleRepositoryImpl
import com.s.pirate.domain.model.Article

class RssApplication : Application(), SingletonImageLoader.Factory {

    val database by lazy { AppDatabase.getInstance(this) }

    val repository: ArticleRepository by lazy {
        ArticleRepositoryImpl(
            apiService = RetrofitInstance.api,
            articleDao = database.articleDao(),
            feedSourceDao = database.feedSourceDao(),
        )
    }

    val userPreferences by lazy { UserPreferences(this) }

    // current artricle when clicked
    var currentArticle: Article? = null

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = RetrofitInstance.okHttpClient))
            }
            .build()
}
