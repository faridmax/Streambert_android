package com.faridmax.streambert.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

private val Context.dataStore by preferencesDataStore(name = "streambert")
private val KEY = stringPreferencesKey("app_data")

/** All user data (settings, library, history, progress) persisted as one JSON document. */
class Store(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun decode(s: String?): AppData =
        s?.let { runCatching { Http.json.decodeFromString(AppData.serializer(), it) }.getOrNull() } ?: AppData()

    private fun encode(d: AppData): String = Http.json.encodeToString(AppData.serializer(), d)

    val state: StateFlow<AppData> = context.dataStore.data
        .map { decode(it[KEY]) }
        .stateIn(scope, SharingStarted.Eagerly, runBlocking { decode(context.dataStore.data.first()[KEY]) })

    fun update(transform: (AppData) -> AppData) {
        scope.launch { context.dataStore.edit { it[KEY] = encode(transform(decode(it[KEY]))) } }
    }

    fun setToken(token: String) = update { it.copy(tmdbToken = token.trim()) }
    fun setRegion(region: String) = update { it.copy(region = region) }
    fun setLanguage(lang: String) = update { it.copy(language = lang) }

    fun toggleWatchlist(item: LibItem) = update { d ->
        if (d.watchlist.any { it.key == item.key }) d.copy(watchlist = d.watchlist.filterNot { it.key == item.key })
        else d.copy(watchlist = listOf(item) + d.watchlist)
    }

    fun setWatched(keys: Collection<String>, watched: Boolean) = update { d ->
        d.copy(watched = if (watched) d.watched + keys else d.watched - keys.toSet())
    }

    fun saveProgress(entry: WatchEntry) = update { d ->
        val finished = entry.durationMs > 0 && entry.positionMs >= entry.durationMs * 0.92
        d.copy(
            history = (listOf(entry) + d.history.filterNot { it.playKey == entry.playKey }).take(300),
            watched = if (finished) d.watched + entry.playKey else d.watched,
        )
    }

    fun removeHistory(playKey: String) = update { d -> d.copy(history = d.history.filterNot { it.playKey == playKey }) }
    fun clearHistory() = update { it.copy(history = emptyList()) }

    fun setSource(playKey: String, uri: String?) = update { d ->
        d.copy(sources = if (uri == null) d.sources - playKey else d.sources + (playKey to uri))
    }

    fun setSubtitle(playKey: String, uri: String?) = update { d ->
        d.copy(subtitles = if (uri == null) d.subtitles - playKey else d.subtitles + (playKey to uri))
    }

    fun clearSources() = update { it.copy(sources = emptyMap(), subtitles = emptyMap()) }

    fun addSearch(q: String) = update { d ->
        d.copy(searchHistory = (listOf(q) + d.searchHistory.filterNot { it.equals(q, ignoreCase = true) }).take(12))
    }

    fun clearSearches() = update { it.copy(searchHistory = emptyList()) }

    /** Backup without the TMDB key. */
    fun exportJson(): String = encode(state.value.copy(tmdbToken = ""))

    fun importJson(json: String) {
        val imported = Http.json.decodeFromString(AppData.serializer(), json)
        update { cur -> imported.copy(tmdbToken = cur.tmdbToken) }
    }
}

/** Tiny service locator. */
object Graph {
    lateinit var store: Store
        private set

    val tmdb: TmdbApi by lazy {
        TmdbApi(
            token = { store.state.value.tmdbToken },
            language = { store.state.value.language },
            region = { store.state.value.region },
        )
    }

    fun init(context: Context) {
        store = Store(context.applicationContext)
    }
}
