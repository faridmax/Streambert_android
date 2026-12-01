package com.faridmax.streambert.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------------------------------------------------------------- TMDB

@Serializable
data class TmdbItem(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    val overview: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    @SerialName("media_type") val mediaType: String? = null,
) {
    val displayTitle: String get() = title ?: name ?: ""
    val year: String? get() = (releaseDate ?: firstAirDate)?.take(4)?.takeIf { it.isNotBlank() }
}

@Serializable
data class TmdbPage(val results: List<TmdbItem> = emptyList())

@Serializable
data class Genre(val id: Int, val name: String)

@Serializable
data class CastMember(
    val name: String,
    val character: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
)

@Serializable
data class Credits(val cast: List<CastMember> = emptyList())

@Serializable
data class Video(val key: String, val site: String, val type: String = "", val name: String = "")

@Serializable
data class Videos(val results: List<Video> = emptyList()) {
    fun trailer(): Video? =
        results.firstOrNull { it.site == "YouTube" && it.type == "Trailer" }
            ?: results.firstOrNull { it.site == "YouTube" }
}

@Serializable
data class Provider(
    @SerialName("provider_name") val providerName: String,
    @SerialName("logo_path") val logoPath: String? = null,
)

@Serializable
data class CountryProviders(
    val link: String? = null,
    val flatrate: List<Provider> = emptyList(),
    val free: List<Provider> = emptyList(),
    val ads: List<Provider> = emptyList(),
    val rent: List<Provider> = emptyList(),
    val buy: List<Provider> = emptyList(),
)

@Serializable
data class WatchProviders(val results: Map<String, CountryProviders> = emptyMap())

@Serializable
data class MovieDetails(
    val id: Int,
    val title: String = "",
    val overview: String? = null,
    val tagline: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("release_date") val releaseDate: String? = null,
    val runtime: Int? = null,
    val genres: List<Genre> = emptyList(),
    val credits: Credits? = null,
    val videos: Videos? = null,
    @SerialName("watch/providers") val providers: WatchProviders? = null,
)

@Serializable
data class SeasonSummary(
    @SerialName("season_number") val seasonNumber: Int,
    val name: String = "",
    @SerialName("episode_count") val episodeCount: Int = 0,
)

@Serializable
data class TvDetails(
    val id: Int,
    val name: String = "",
    val overview: String? = null,
    val tagline: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    @SerialName("number_of_seasons") val numberOfSeasons: Int = 0,
    val seasons: List<SeasonSummary> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val credits: Credits? = null,
    val videos: Videos? = null,
    @SerialName("watch/providers") val providers: WatchProviders? = null,
)

@Serializable
data class Episode(
    val id: Int,
    @SerialName("episode_number") val episodeNumber: Int,
    @SerialName("season_number") val seasonNumber: Int,
    val name: String = "",
    val overview: String? = null,
    @SerialName("still_path") val stillPath: String? = null,
    val runtime: Int? = null,
    @SerialName("air_date") val airDate: String? = null,
)

@Serializable
data class SeasonDetails(val episodes: List<Episode> = emptyList())

// ---------------------------------------------------------------- AniList

@Serializable
data class AniTitle(val romaji: String? = null, val english: String? = null, val native: String? = null) {
    val best: String get() = english ?: romaji ?: native ?: ""
}

@Serializable
data class AniCover(val large: String? = null, val extraLarge: String? = null)

@Serializable
data class AniTrailer(val id: String? = null, val site: String? = null)

@Serializable
data class AniNext(val episode: Int = 0)

@Serializable
data class AniLink(val site: String = "", val url: String = "", val type: String? = null)

@Serializable
data class AniMedia(
    val id: Int,
    val title: AniTitle = AniTitle(),
    val coverImage: AniCover? = null,
    val bannerImage: String? = null,
    val averageScore: Int? = null,
    val episodes: Int? = null,
    val duration: Int? = null,
    val description: String? = null,
    val genres: List<String> = emptyList(),
    val seasonYear: Int? = null,
    val format: String? = null,
    val status: String? = null,
    val trailer: AniTrailer? = null,
    val nextAiringEpisode: AniNext? = null,
    val externalLinks: List<AniLink> = emptyList(),
) {
    /** Episodes that exist so far (finished shows: total, airing shows: aired). */
    val availableEpisodes: Int get() = episodes ?: nextAiringEpisode?.episode?.minus(1) ?: 0
}

@Serializable
data class AniPage(val media: List<AniMedia> = emptyList())

@Serializable
data class AniData(
    @SerialName("Page") val page: AniPage? = null,
    @SerialName("Media") val media: AniMedia? = null,
)

@Serializable
data class AniResponse(val data: AniData? = null)

// ---------------------------------------------------------------- Local data

/** An entry of the user's watchlist ("Ma liste"). type = movie | tv | anime. */
@Serializable
data class LibItem(
    val type: String,
    val id: Int,
    val title: String,
    val poster: String? = null,
    val year: String? = null,
    val addedAt: Long = System.currentTimeMillis(),
) {
    val key: String get() = "$type:$id"
}

/**
 * Something the user played. playKey identifies the exact video:
 * movie:ID, tv:ID:SEASON:EPISODE, anime:ID:EPISODE.
 */
@Serializable
data class PlayRequest(
    val playKey: String,
    val type: String,
    val id: Int,
    val title: String,
    val poster: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val episodeTitle: String? = null,
) {
    val episodeLabel: String?
        get() = when {
            season != null && episode != null -> "S$season · E$episode" + (episodeTitle?.let { " — $it" } ?: "")
            episode != null -> "Épisode $episode" + (episodeTitle?.let { " — $it" } ?: "")
            else -> null
        }
}

@Serializable
data class WatchEntry(
    val request: PlayRequest,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val playKey: String get() = request.playKey
    val fraction: Float get() = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val inProgress: Boolean get() = fraction in 0.01f..0.92f
}

@Serializable
data class AppData(
    val tmdbToken: String = "",
    val region: String = "FR",
    val language: String = "fr-FR",
    val watchlist: List<LibItem> = emptyList(),
    val history: List<WatchEntry> = emptyList(),
    val watched: Set<String> = emptySet(),
    /** playKey -> video uri (content:// file picked by the user, or http(s) URL of their own server). */
    val sources: Map<String, String> = emptyMap(),
    /** playKey -> subtitle file uri. */
    val subtitles: Map<String, String> = emptyMap(),
    val searchHistory: List<String> = emptyList(),
)
