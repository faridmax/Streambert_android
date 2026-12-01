package com.faridmax.streambert.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

object Http {
    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
        isLenient = true
    }
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
}

class ApiException(message: String) : IOException(message)

/** Result of an async load, used by every screen. */
sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Done<T>(val value: T) : Load<T>
    data class Error(val message: String) : Load<Nothing>
}

fun <T, R> Load<T>.map(f: (T) -> R): Load<R> = when (this) {
    is Load.Done -> Load.Done(f(value))
    is Load.Error -> this
    Load.Loading -> Load.Loading
}

suspend fun <T> load(block: suspend () -> T): Load<T> = try {
    Load.Done(block())
} catch (e: CancellationException) {
    throw e
} catch (e: UnknownHostException) {
    Load.Error("Pas de connexion internet")
} catch (e: Exception) {
    Load.Error(e.message ?: "Erreur réseau")
}

object Tmdb {
    const val BASE = "https://api.themoviedb.org/3/"
    fun img(path: String?, size: String = "w342"): String? = path?.let { "https://image.tmdb.org/t/p/$size$it" }
}

/**
 * TMDB client. Accepts either a v4 "API Read Access Token" (sent as Bearer)
 * or a v3 API key (32 chars, sent as api_key query parameter).
 */
class TmdbApi(
    private val token: () -> String,
    private val language: () -> String,
    private val region: () -> String,
) {
    private suspend fun <T> get(
        path: String,
        serializer: KSerializer<T>,
        params: Map<String, String> = emptyMap(),
        overrideToken: String? = null,
    ): T = withContext(Dispatchers.IO) {
        val tok = (overrideToken ?: token()).trim()
        if (tok.isEmpty()) throw ApiException("Clé TMDB manquante")
        val bearer = tok.length > 40
        val url = (Tmdb.BASE + path).toHttpUrl().newBuilder().apply {
            addQueryParameter("language", language())
            params.forEach { (k, v) -> addQueryParameter(k, v) }
            if (!bearer) addQueryParameter("api_key", tok)
        }.build()
        val req = Request.Builder().url(url)
            .header("Accept", "application/json")
            .apply { if (bearer) header("Authorization", "Bearer $tok") }
            .build()
        Http.client.newCall(req).execute().use { r ->
            if (r.code == 401) throw ApiException("Clé TMDB invalide")
            if (!r.isSuccessful) throw ApiException("Erreur TMDB ${r.code}")
            Http.json.decodeFromString(serializer, r.body!!.string())
        }
    }

    private fun details() = mapOf(
        "append_to_response" to "credits,videos,watch/providers",
        "include_video_language" to "${language().take(2)},en,null",
    )

    suspend fun trending(type: String): List<TmdbItem> =
        get("trending/$type/week", TmdbPage.serializer()).results.map { it.copy(mediaType = type) }

    suspend fun topRated(type: String): List<TmdbItem> =
        get("$type/top_rated", TmdbPage.serializer(), mapOf("region" to region())).results.map { it.copy(mediaType = type) }

    suspend fun search(query: String): List<TmdbItem> =
        get("search/multi", TmdbPage.serializer(), mapOf("query" to query, "include_adult" to "false"))
            .results.filter { it.mediaType == "movie" || it.mediaType == "tv" }

    suspend fun movie(id: Int): MovieDetails = get("movie/$id", MovieDetails.serializer(), details())

    suspend fun tv(id: Int): TvDetails = get("tv/$id", TvDetails.serializer(), details())

    suspend fun season(id: Int, season: Int): SeasonDetails =
        get("tv/$id/season/$season", SeasonDetails.serializer())

    /** Returns null when the token works, otherwise a user readable error. */
    suspend fun verify(candidate: String): String? = try {
        get("configuration", JsonObject.serializer(), overrideToken = candidate)
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: UnknownHostException) {
        "Pas de connexion internet"
    } catch (e: Exception) {
        e.message ?: "Erreur"
    }
}

/** AniList GraphQL client (no key needed). */
object AniList {
    private const val URL = "https://graphql.anilist.co"
    private const val FIELDS =
        "id title{romaji english native} coverImage{large extraLarge} bannerImage averageScore episodes duration " +
            "description(asHtml:false) genres seasonYear format status trailer{id site} nextAiringEpisode{episode}"

    private suspend fun query(q: String, vars: JsonObject): AniData = withContext(Dispatchers.IO) {
        val body = buildJsonObject {
            put("query", q)
            put("variables", vars)
        }.toString().toRequestBody("application/json".toMediaType())
        val req = Request.Builder().url(URL).post(body).header("Accept", "application/json").build()
        Http.client.newCall(req).execute().use { r ->
            if (!r.isSuccessful) throw ApiException("Erreur AniList ${r.code}")
            Http.json.decodeFromString(AniResponse.serializer(), r.body!!.string()).data
                ?: throw ApiException("Réponse AniList vide")
        }
    }

    suspend fun trending(): List<AniMedia> =
        query(
            "query{Page(perPage:20){media(type:ANIME,sort:TRENDING_DESC,isAdult:false){$FIELDS}}}",
            JsonObject(emptyMap()),
        ).page?.media.orEmpty()

    suspend fun search(text: String): List<AniMedia> =
        query(
            "query(\$q:String){Page(perPage:24){media(type:ANIME,search:\$q,isAdult:false,sort:SEARCH_MATCH){$FIELDS}}}",
            buildJsonObject { put("q", text) },
        ).page?.media.orEmpty()

    suspend fun media(id: Int): AniMedia =
        query(
            "query(\$id:Int){Media(id:\$id,type:ANIME){$FIELDS externalLinks{site url type}}}",
            buildJsonObject { put("id", id) },
        ).media ?: throw ApiException("Anime introuvable")
}
