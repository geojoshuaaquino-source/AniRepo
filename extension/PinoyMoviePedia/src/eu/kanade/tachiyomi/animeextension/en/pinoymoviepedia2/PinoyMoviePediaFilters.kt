package eu.kanade.tachiyomi.animeextension.en.pinoymoviepedia2

import eu.kanade.tachiyomi.animesource.model.AnimeFilter
import eu.kanade.tachiyomi.animesource.model.AnimeFilterList

object PinoyMoviePediaFilters {
    open class UriPartFilter(
        displayName: String,
        private val uriParts: Array<Pair<String, String>>,
    ) : AnimeFilter.Select<String>(displayName, uriParts.map { it.first }.toTypedArray()) {
        fun toUriPart() = uriParts[state].second
    }

    private inline fun <reified T> AnimeFilterList.asUriPart(): String =
        (first { it is T } as UriPartFilter).toUriPart()

    class GenreFilter : UriPartFilter("Genre", GENRES)

    val FILTER_LIST = AnimeFilterList(
        AnimeFilter.Header("These filters do not affect text searches."),
        GenreFilter(),
    )

    data class FilterSearchParams(val genre: String = "")

    internal fun getSearchParameters(filters: AnimeFilterList): FilterSearchParams {
        if (filters.isEmpty()) return FilterSearchParams()
        return FilterSearchParams(genre = filters.asUriPart<GenreFilter>())
    }

    private val GENRES = arrayOf(
        Pair("Select Genre", ""),
        Pair("Action", "action"),
        Pair("Adventure", "adventure"),
        Pair("Animation", "animation"),
        Pair("Biography", "biography"),
        Pair("Comedy", "comedy"),
        Pair("Crime", "crime"),
        Pair("Documentary", "documentary"),
        Pair("Drama", "drama"),
        Pair("Family", "family"),
        Pair("Fantasy", "fantasy"),
        Pair("History", "history"),
        Pair("Horror", "horror"),
        Pair("Indie", "indie"),
        Pair("LGBT", "lgbt"),
        Pair("Music", "music"),
        Pair("Musical", "musical"),
        Pair("Mystery", "mystery"),
        Pair("Romance", "romance"),
        Pair("Science Fiction", "science-fiction"),
        Pair("Thriller", "thriller"),
        Pair("War", "war"),
        Pair("Tagalog Dubbed", "tagalog-dubbed"),
        Pair("Pinay Sexy Movies", "pinay-sexy-movies"),
        Pair("Ratings", "ratings"),
    )
}
