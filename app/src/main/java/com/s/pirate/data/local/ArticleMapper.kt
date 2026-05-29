package com.s.pirate.data.local

import com.s.pirate.domain.model.Article

object ArticleMapper {
    fun toArticle(entity: ArticleEntity): Article = Article(
        id = entity.id,
        title = entity.title,
        description = entity.description,
        link = entity.link,
        imageUrl = entity.imageUrl,
        publishDate = entity.publishDate,
        source = entity.source,
        isSaved = true,
    )

    fun toEntity(article: Article): ArticleEntity = ArticleEntity(
        id = article.id,
        title = article.title,
        description = article.description,
        link = article.link,
        imageUrl = article.imageUrl,
        publishDate = article.publishDate,
        source = article.source,
    )
}
