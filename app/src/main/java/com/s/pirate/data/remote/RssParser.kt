package com.s.pirate.data.remote

import com.s.pirate.domain.model.Article
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

object RssParser {

    fun parse(xml: String, source: String): List<Article> {
        val articles = mutableListOf<Article>()
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = true
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var inItem = false
        var currentTag = ""
        val fields = mutableMapOf<String, String>()

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name?.lowercase() ?: ""
                    when {
                        tag == "item" || tag == "entry" -> {
                            inItem = true
                            fields.clear()
                        }
                        inItem -> {
                            currentTag = tag
                            if (tag == "media:content" || tag == "media:thumbnail") {
                                parser.getAttributeValue(null, "url")?.let { url ->
                                    if (!fields.containsKey("imageUrl")) fields["imageUrl"] = url
                                }
                            }
                            if (tag == "enclosure") {
                                val type = parser.getAttributeValue(null, "type") ?: ""
                                if (type.startsWith("image/")) {
                                    parser.getAttributeValue(null, "url")?.let { url ->
                                        if (!fields.containsKey("imageUrl")) fields["imageUrl"] = url
                                    }
                                }
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inItem) {
                        val text = parser.text?.trim() ?: ""
                        if (text.isNotEmpty()) {
                            when (currentTag) {
                                "title" -> if (!fields.containsKey("title")) fields["title"] = text
                                "description", "summary", "content" ->
                                    if (!fields.containsKey("description")) fields["description"] = text.stripHtml()
                                "link" -> if (!fields.containsKey("link")) fields["link"] = text
                                "pubdate", "published", "updated", "dc:date" ->
                                    if (!fields.containsKey("pubDate")) fields["pubDate"] = text
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name?.lowercase() ?: ""
                    if (tag == "item" || tag == "entry") {
                        inItem = false
                        val title = fields["title"]?.trim() ?: ""
                        val link = fields["link"]?.trim() ?: ""
                        if (title.isNotEmpty() && link.isNotEmpty()) {
                            articles.add(
                                Article(
                                    title = title,
                                    description = fields["description"]?.trim() ?: "",
                                    link = link,
                                    imageUrl = fields["imageUrl"],
                                    publishDate = fields["pubDate"]?.trim() ?: "",
                                    source = source,
                                )
                            )
                        }
                        currentTag = ""
                    } else if (inItem) {
                        currentTag = ""
                    }
                }
            }
            eventType = parser.next()
        }
        return articles
    }

    private fun String.stripHtml(): String =
        this.replace(Regex("<[^>]+>"), "")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
}
