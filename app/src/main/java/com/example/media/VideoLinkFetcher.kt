package com.example.media

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class FetchedVideoLinkInfo(
    val sourceUrl: String,
    val title: String,
    val authorName: String,
    val thumbnailUrl: String,
    val extractedTranscript: String,
    val statusNote: String
)

object VideoLinkFetcher {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchPublicInfo(rawUrl: String): Result<FetchedVideoLinkInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val url = rawUrl.trim()
            require(url.startsWith("http://") || url.startsWith("https://")) {
                "Enter a valid http:// or https:// video link."
            }

            var title = ""
            var author = ""
            var thumbUrl = ""
            var transcript = ""
            val notes = mutableListOf<String>()

            // 1. Try public YouTube oEmbed endpoint when link looks like YouTube
            if (url.contains("youtube.com", ignoreCase = true) || url.contains("youtu.be", ignoreCase = true)) {
                val encoded = URLEncoder.encode(url, "UTF-8")
                val oembedReq = Request.Builder()
                    .url("https://www.youtube.com/oembed?url=$encoded&format=json")
                    .header("User-Agent", "HURCreatorAI/1.0")
                    .build()
                runCatching {
                    client.newCall(oembedReq).execute().use { resp ->
                        if (resp.isSuccessful) {
                            val body = resp.body?.string().orEmpty()
                            val json = JSONObject(body)
                            title = json.optString("title", "")
                            author = json.optString("author_name", "")
                            thumbUrl = json.optString("thumbnail_url", "")
                            notes.add("Fetched public video title & creator via oEmbed.")
                        }
                    }
                }

                // 2. Attempt to extract publicly available caption track URL from public watch HTML
                val videoId = extractYouTubeId(url)
                if (videoId != null) {
                    runCatching {
                        val pageReq = Request.Builder()
                            .url("https://www.youtube.com/watch?v=$videoId")
                            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14)")
                            .build()
                        client.newCall(pageReq).execute().use { resp ->
                            if (resp.isSuccessful) {
                                val html = resp.body?.string().orEmpty()
                                val captionMatch = Regex("\"baseUrl\":\"(https:\\\\/\\\\/www\\.youtube\\.com\\\\/api\\\\/timedtext[^\"]+)\"")
                                    .find(html)
                                val captionUrl = captionMatch?.groupValues?.get(1)
                                    ?.replace("\\u0026", "&")
                                    ?.replace("\\/", "/")
                                if (captionUrl != null) {
                                    val capReq = Request.Builder().url(captionUrl).build()
                                    client.newCall(capReq).execute().use { capResp ->
                                        if (capResp.isSuccessful) {
                                            val xml = capResp.body?.string().orEmpty()
                                            transcript = parseTimedTextXml(xml)
                                            if (transcript.isNotBlank()) {
                                                notes.add("Extracted public captions automatically.")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Generic HTML <title> metadata fetch for other public links
                runCatching {
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "HURCreatorAI/1.0")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            val html = resp.body?.string().orEmpty().take(50_000)
                            val titleMatch = Regex("<title[^>]*>(.*?)</title>", RegexOption.IGNORE_CASE)
                                .find(html)
                            title = titleMatch?.groupValues?.get(1)?.trim().orEmpty()
                            if (title.isNotBlank()) notes.add("Fetched page title metadata.")
                        }
                    }
                }
            }

            if (transcript.isBlank()) {
                notes.add("Public captions were unavailable or restricted on this link; paste or import a transcript below to analyze full speech.")
            }

            FetchedVideoLinkInfo(
                sourceUrl = url,
                title = title.ifBlank { "Video Link" },
                authorName = author.ifBlank { "Public Source" },
                thumbnailUrl = thumbUrl,
                extractedTranscript = transcript,
                statusNote = notes.joinToString(" ")
            )
        }
    }

    private fun extractYouTubeId(url: String): String? {
        val patterns = listOf(
            Regex("[?&]v=([a-zA-Z0-9_-]{11})"),
            Regex("youtu\\.be/([a-zA-Z0-9_-]{11})"),
            Regex("youtube\\.com/shorts/([a-zA-Z0-9_-]{11})")
        )
        return patterns.firstNotNullOfOrNull { it.find(url)?.groupValues?.get(1) }
    }

    private fun parseTimedTextXml(xml: String): String {
        return Regex("<text[^>]*>(.*?)</text>", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml)
            .map { match ->
                match.groupValues[1]
                    .replace("&amp;", "&")
                    .replace("&quot;", "\"")
                    .replace("&#39;", "'")
                    .replace("&lt;", "<")
                    .replace("&gt;", ">")
                    .replace("\n", " ")
                    .trim()
            }
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }
}
