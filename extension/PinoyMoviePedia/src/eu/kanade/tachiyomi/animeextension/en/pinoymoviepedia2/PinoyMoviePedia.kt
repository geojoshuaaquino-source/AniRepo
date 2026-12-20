package eu.kanade.tachiyomi.animeextension.en.pinoymoviepedia2

import androidx.preference.ListPreference
import androidx.preference.PreferenceScreen
import eu.kanade.tachiyomi.animesource.model.AnimeFilterList
import eu.kanade.tachiyomi.animesource.model.Video
import eu.kanade.tachiyomi.lib.doodextractor.DoodExtractor
import eu.kanade.tachiyomi.lib.mixdropextractor.MixDropExtractor
import eu.kanade.tachiyomi.lib.universalextractor.UniversalExtractor
import eu.kanade.tachiyomi.lib.voeextractor.VoeExtractor
import eu.kanade.tachiyomi.multisrc.dooplay.DooPlay
import eu.kanade.tachiyomi.network.GET
import eu.kanade.tachiyomi.network.POST
import eu.kanade.tachiyomi.util.asJsoup
import okhttp3.FormBody
import okhttp3.Request
import okhttp3.Response
import org.jsoup.nodes.Element

class PinoyMoviePedia : DooPlay(
    "en",
    "PinoyMoviePedia",
    "https://pinoymoviepedia.ru",
) {
    override val supportsLatest = true

    override fun popularAnimeRequest(page: Int) = GET(
        if (page == 1) "$baseUrl/release/2026/" else "$baseUrl/release/2026/page/$page",
        headers,
    )

    override fun popularAnimeSelector() = latestUpdatesSelector()

    override fun popularAnimeNextPageSelector() = latestUpdatesNextPageSelector()

    // The site's current release archive is /release/2026/, not the obsolete /ano/2024 path.
    override fun latestUpdatesRequest(page: Int) = GET(
        if (page == 1) "$baseUrl/release/2026/" else "$baseUrl/release/2026/page/$page",
        headers,
    )

    override val episodeMovieText = "Movie"
    override val episodeSeasonPrefix = "Season"
    override val prefQualityTitle = "Preferred quality"

    private val doodExtractor by lazy { DoodExtractor(client) }
    private val mixDropExtractor by lazy { MixDropExtractor(client) }
    private val voeExtractor by lazy { VoeExtractor(client, headers) }
    private val universalExtractor by lazy { UniversalExtractor(client) }

    override fun videoListSelector() = "iframe[src], iframe[data-src], iframe[data-lazy-src], ul#playeroptionsul li, li.dooplay_player_option"

    // The live site currently renders its players as iframes. Keep the older
    // DooPlay AJAX player list as a fallback for pages using the previous markup.
    override fun videoListParse(response: Response): List<Video> {
        val document = response.asJsoup()
        val iframeUrls = document.select("iframe[src], iframe[data-src], iframe[data-lazy-src]")
            .mapNotNull { iframe ->
                listOf("src", "data-src", "data-lazy-src")
                    .firstNotNullOfOrNull { attr ->
                        iframe.attr(attr).takeIf(String::isNotBlank)?.let { raw ->
                            iframe.absUrl(attr).ifBlank { raw }
                        }
                    }
            }
            .distinct()
            .filter(::isSupportedPlayerUrl)

        val iframeVideos = iframeUrls.flatMap { url ->
            runCatching { extractVideos(url, playerName(url)) }.getOrDefault(emptyList())
        }

        if (iframeVideos.isNotEmpty()) return iframeVideos

        val legacyPlayers = document.select("ul#playeroptionsul li, li.dooplay_player_option")
        return legacyPlayers.flatMap { player ->
            runCatching {
                val name = player.selectFirst("span.title")?.text()?.takeIf(String::isNotBlank)
                    ?: player.text().trim().ifBlank { "Server" }
                val url = getPlayerUrl(player) ?: return@runCatching emptyList()
                extractVideos(url, name)
            }.getOrDefault(emptyList())
        }
    }

    private fun isSupportedPlayerUrl(url: String): Boolean {
        return listOf("voe.sx", "streamhls.to", "abstream.to", "playmogo.com", "dood", "mixdrop")
            .any { url.contains(it, ignoreCase = true) }
    }

    private fun playerName(url: String): String = when {
        url.contains("voe", true) -> "VOE"
        url.contains("streamhls", true) -> "StreamHLS"
        url.contains("abstream", true) -> "ABStream"
        url.contains("playmogo", true) -> "PlayMogo"
        url.contains("dood", true) -> "DoodStream"
        url.contains("mixdrop", true) -> "MixDrop"
        else -> "Server"
    }

    private fun extractVideos(url: String, label: String): List<Video> {
        return when {
            url.contains("voe", true) -> voeExtractor.videosFromUrl(url, label)
            url.contains("dood", true) -> doodExtractor.videosFromUrl(url, label)
            url.contains("mixdrop", true) -> mixDropExtractor.videosFromUrl(url, label)
            else -> universalExtractor.videosFromUrl(url, headers, prefix = label)
        }
    }

    private fun getPlayerUrl(player: Element): String? = runCatching {
        val body = FormBody.Builder()
            .add("action", "doo_player_ajax")
            .add("post", player.attr("data-post"))
            .add("nume", player.attr("data-nume"))
            .add("type", player.attr("data-type"))
            .build()

        client.newCall(POST("$baseUrl/wp-admin/admin-ajax.php", headers, body))
            .execute().use { response ->
                if (!response.isSuccessful) return@use null
                val responseText = response.body.string()
                Regex(""""embed_url"\s*:\s*"([^"]+)"""")
                    .find(responseText)?.groupValues?.get(1)
                    ?.replace("\\/", "/")
                    ?.replace("\\", "")
                    ?.takeIf(String::isNotBlank)
                    ?: responseText.takeIf { it.startsWith("http") }
            }
    }.getOrNull()

    override val fetchGenres = false
    override fun getFilterList() = PinoyMoviePediaFilters.FILTER_LIST

    override fun searchAnimeRequest(page: Int, query: String, filters: AnimeFilterList): Request {
        val params = PinoyMoviePediaFilters.getSearchParameters(filters)
        val path = when {
            params.genre.isNotBlank() -> {
                if (params.genre == "ratings") {
                    "/ratings"
                } else {
                    "/genre/${params.genre}"
                }
            }
            query.isNotBlank() -> "/?s=$query"
            else -> "/"
        }

        return if (path.startsWith("/?s=")) {
            GET("$baseUrl/page/$page$path", headers)
        } else {
            GET("$baseUrl$path/page/$page", headers)
        }
    }

    override fun setupPreferenceScreen(screen: PreferenceScreen) {
        super.setupPreferenceScreen(screen)
        ListPreference(screen.context).apply {
            key = PREF_SERVER_KEY
            title = "Preferred server"
            entries = SERVER_LIST
            entryValues = SERVER_LIST
            setDefaultValue(PREF_SERVER_DEFAULT)
            summary = "%s"
            setOnPreferenceChangeListener { _, newValue ->
                val selected = newValue as String
                preferences.edit().putString(key, selected).commit()
            }
        }.also(screen::addPreference)
    }

    override fun String.toDate() = 0L

    override fun List<Video>.sort(): List<Video> {
        val quality = preferences.getString(prefQualityKey, prefQualityDefault)!!
        val server = preferences.getString(PREF_SERVER_KEY, PREF_SERVER_DEFAULT)!!
        return sortedWith(
            compareBy(
                { it.quality.contains(server, true) },
                { it.quality.contains(quality) },
            ),
        ).reversed()
    }

    override val prefQualityValues = arrayOf("480p", "720p", "1080p")
    override val prefQualityEntries = prefQualityValues

    companion object {
        private const val PREF_SERVER_KEY = "preferred_server"
        private const val PREF_SERVER_DEFAULT = "VOE"
        private val SERVER_LIST = arrayOf("VOE", "StreamHLS", "ABStream", "PlayMogo", "DoodStream", "MixDrop")
    }
}
