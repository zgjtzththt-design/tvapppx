package com.example.data.repository

import com.example.data.model.ChannelCategory
import com.example.data.parser.M3uParser
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class ChannelRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build(),
    private val playlistUrl: String = ARABIC_PLAYLIST_URL,
) {

    suspend fun fetchArabicChannels(): Result<List<ChannelCategory>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(playlistUrl)
                .header("User-Agent", "ArabicTV-AndroidTV/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("HTTP ${response.code}: ${response.message}")
                }
                val body = response.body?.string()
                    ?: throw IOException("Empty M3U playlist response")

                val channels = M3uParser.parse(body)
                if (channels.isEmpty()) {
                    throw IOException("No playable channels found in M3U playlist")
                }
                M3uParser.groupByCategory(channels)
            }
        }
    }

    companion object {
        const val ARABIC_PLAYLIST_URL = "https://iptv-org.github.io/iptv/languages/ara.m3u"
    }
}
