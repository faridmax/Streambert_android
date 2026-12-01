package com.faridmax.streambert.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.faridmax.streambert.data.AniList
import com.faridmax.streambert.data.AniMedia
import com.faridmax.streambert.data.AppData
import com.faridmax.streambert.data.CastMember
import com.faridmax.streambert.data.CountryProviders
import com.faridmax.streambert.data.Episode
import com.faridmax.streambert.data.Graph
import com.faridmax.streambert.data.LibItem
import com.faridmax.streambert.data.Load
import com.faridmax.streambert.data.MovieDetails
import com.faridmax.streambert.data.PlayRequest
import com.faridmax.streambert.data.Provider
import com.faridmax.streambert.data.Tmdb
import com.faridmax.streambert.data.TvDetails
import com.faridmax.streambert.data.WatchEntry
import com.faridmax.streambert.data.load

// =============================================================== shared pieces

@Composable
private fun <T> DetailContainer(state: Load<T>, onBack: () -> Unit, onRetry: () -> Unit, content: @Composable (T) -> Unit) {
    when (state) {
        is Load.Done -> Box(Modifier.fillMaxSize()) {
            content(state.value)
            // Dark band behind the status bar so the clock stays readable while scrolling.
            Box(
                Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)))
                    .statusBarsPadding().height(8.dp),
            )
        }
        else -> Box(Modifier.fillMaxSize().background(SB.Bg)) {
            BackButton(onBack)
            Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (state is Load.Error) {
                    Text(state.message, color = SB.Text2, textAlign = TextAlign.Center)
                    TextButton(onClick = onRetry) { Text("Réessayer") }
                } else {
                    CenterLoading()
                }
            }
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    IconButton(
        onClick = onBack,
        modifier = Modifier.statusBarsPadding().padding(8.dp).background(Color(0x88000000), CircleShape),
    ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Retour", tint = Color.White) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailHeader(
    backdrop: String?, poster: String?, title: String, meta: String, rating: Double?, genres: List<String>, onBack: () -> Unit,
) {
    Column {
        Box(Modifier.fillMaxWidth().height(340.dp)) {
            AsyncImage(backdrop ?: poster, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(260.dp))
            Box(
                Modifier.fillMaxWidth().height(262.dp).background(
                    Brush.verticalGradient(0f to Color(0x88000000), 0.35f to Color.Transparent, 1f to SB.Bg),
                ),
            )
            BackButton(onBack)
            Row(Modifier.align(Alignment.BottomStart).padding(horizontal = 16.dp), verticalAlignment = Alignment.Bottom) {
                Box(
                    Modifier.width(112.dp).aspectRatio(2f / 3f).clip(RoundedCornerShape(8.dp))
                        .background(SB.Surface2).border(1.dp, SB.Border, RoundedCornerShape(8.dp)),
                ) {
                    AsyncImage(poster, title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                Column(Modifier.weight(1f).padding(start = 14.dp, bottom = 2.dp)) {
                    Text(
                        title, color = SB.Text, fontSize = 24.sp, fontWeight = FontWeight.Black, lineHeight = 27.sp,
                        maxLines = 3, overflow = TextOverflow.Ellipsis,
                    )
                    if (meta.isNotBlank()) Text(meta, color = SB.Text3, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                    if (rating != null && rating > 0) {
                        Text("★ ${fmtRating(rating)} / 10", color = SB.Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
        }
        if (genres.isNotEmpty()) {
            FlowRow(
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                genres.forEach {
                    Text(
                        it, color = SB.Text2, fontSize = 12.sp,
                        modifier = Modifier.border(1.dp, SB.Border, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        } else {
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun Overview(text: String?, tagline: String? = null) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        tagline?.takeIf { it.isNotBlank() }?.let {
            Text("« $it »", color = SB.Gold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 6.dp))
        }
        Text(
            text?.takeIf { it.isNotBlank() } ?: "Pas de résumé disponible.",
            color = SB.Text2, fontSize = 14.sp, lineHeight = 20.sp,
            maxLines = if (expanded) Int.MAX_VALUE else 5, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable { expanded = !expanded },
        )
    }
}

@Composable
private fun ProvidersSection(providers: CountryProviders?, region: String) {
    val context = LocalContext.current
    Column(Modifier.padding(vertical = 8.dp)) {
        SectionTitle("Où regarder · $region")
        if (providers == null || (providers.flatrate + providers.free + providers.ads + providers.rent + providers.buy).isEmpty()) {
            Text(
                "Aucune offre légale connue dans cette région.", color = SB.Text3, fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            return@Column
        }
        val open = { providers.link?.let { openUrl(context, it) } ?: Unit }
        ProviderLine("Abonnement / gratuit", (providers.flatrate + providers.free + providers.ads).distinctBy { it.providerName }, open)
        ProviderLine("Location", providers.rent, open)
        ProviderLine("Achat", providers.buy, open)
        Text(
            "Source : JustWatch via TMDB", color = SB.Text3, fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun ProviderLine(label: String, list: List<Provider>, onClick: () -> Unit) {
    if (list.isEmpty()) return
    Text(label, color = SB.Text2, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(list) { p ->
            Column(Modifier.width(64.dp).clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(
                    Tmdb.img(p.logoPath, "w92"), p.providerName,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(SB.Surface2),
                )
                Text(
                    p.providerName, color = SB.Text3, fontSize = 10.sp, maxLines = 2, textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis, lineHeight = 12.sp, modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun CastRow(cast: List<CastMember>) {
    if (cast.isEmpty()) return
    Column(Modifier.padding(vertical = 8.dp)) {
        SectionTitle("Distribution")
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(cast.take(20)) { c ->
                Column(Modifier.width(76.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(68.dp).clip(CircleShape).background(SB.Surface2), contentAlignment = Alignment.Center) {
                        if (c.profilePath != null) {
                            AsyncImage(Tmdb.img(c.profilePath, "w185"), c.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Text(c.name.take(1), color = SB.Text3, fontSize = 22.sp)
                        }
                    }
                    Text(c.name, color = SB.Text, fontSize = 11.sp, maxLines = 2, textAlign = TextAlign.Center, lineHeight = 13.sp, modifier = Modifier.padding(top = 4.dp))
                    c.character?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = SB.Text3, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceHint() {
    Text(
        "Streambert lit uniquement tes propres vidéos : associe un fichier du téléphone ou une URL de ton serveur (Jellyfin, Plex, NAS…). " +
            "Le lien est mémorisé pour la prochaine fois.",
        color = SB.Text3, fontSize = 12.sp, lineHeight = 16.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    )
}

private fun playLabel(data: AppData, req: PlayRequest, base: String): String {
    val entry = data.history.firstOrNull { it.playKey == req.playKey }
    return when {
        entry != null && entry.inProgress -> "Reprendre ${fmtTime(entry.positionMs)}"
        else -> base
    }
}

private fun lastEntryOf(data: AppData, type: String, id: Int): WatchEntry? =
    data.history.filter { it.request.type == type && it.request.id == id }.maxByOrNull { it.updatedAt }

@Composable
private fun SourceMenu(
    expanded: Boolean, onDismiss: () -> Unit, req: PlayRequest, hasSource: Boolean, watched: Boolean, playback: PlaybackController,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, containerColor = SB.Surface2) {
        DropdownMenuItem(
            text = { Text(if (hasSource) "Choisir un autre fichier" else "Choisir un fichier") },
            leadingIcon = { Icon(Icons.Filled.FolderOpen, null) },
            onClick = { onDismiss(); playback.pickFile(req) },
        )
        DropdownMenuItem(
            text = { Text("Lire depuis une URL") },
            leadingIcon = { Icon(Icons.Filled.Link, null) },
            onClick = { onDismiss(); playback.askUrl(req) },
        )
        DropdownMenuItem(
            text = { Text(if (watched) "Marquer comme non vu" else "Marquer comme vu") },
            leadingIcon = { Icon(Icons.Filled.CheckCircle, null) },
            onClick = { onDismiss(); Graph.store.setWatched(listOf(req.playKey), !watched) },
        )
        if (hasSource) {
            DropdownMenuItem(
                text = { Text("Oublier la vidéo associée") },
                onClick = { onDismiss(); playback.forget(req) },
            )
        }
    }
}

// =============================================================== Movie

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieScreen(id: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val data by Graph.store.state.collectAsState()
    var retry by remember { mutableIntStateOf(0) }
    val state by produceState<Load<MovieDetails>>(Load.Loading, id, retry, data.language) {
        value = load { Graph.tmdb.movie(id) }
    }
    val playback = rememberPlayback()

    DetailContainer(state, onBack, { retry++ }) { m ->
        val key = "movie:$id"
        val year = m.releaseDate?.take(4)?.takeIf { it.isNotBlank() }
        val req = PlayRequest(key, "movie", id, m.title, Tmdb.img(m.posterPath))
        val inList = data.watchlist.any { it.key == key }
        val watched = key in data.watched
        val hasSource = data.sources[key] != null
        val runtime = m.runtime?.takeIf { it > 0 }?.let { "${it / 60} h ${(it % 60).toString().padStart(2, '0')}" }

        LazyColumn(Modifier.fillMaxSize().background(SB.Bg), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                DetailHeader(
                    Tmdb.img(m.backdropPath, "w780"), Tmdb.img(m.posterPath), m.title,
                    listOfNotNull("Film", year, runtime).joinToString(" · "), m.voteAverage, m.genres.map { it.name }, onBack,
                )
            }
            item {
                FlowRow(
                    Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PrimaryButton(Icons.Filled.PlayArrow, playLabel(data, req, if (hasSource) "Lire" else "Lire un fichier")) { playback.play(req) }
                    ActionButton(Icons.Filled.Link, "URL") { playback.askUrl(req) }
                    ActionButton(if (inList) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, if (inList) "Dans ma liste" else "Ma liste", inList) {
                        Graph.store.toggleWatchlist(LibItem("movie", id, m.title, Tmdb.img(m.posterPath), year))
                    }
                    ActionButton(if (watched) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle, if (watched) "Vu" else "Marquer vu", watched) {
                        Graph.store.setWatched(listOf(key), !watched)
                    }
                    m.videos?.trailer()?.let { t ->
                        ActionButton(Icons.Filled.OndemandVideo, "Bande-annonce") { openUrl(context, "https://www.youtube.com/watch?v=${t.key}") }
                    }
                    if (hasSource) ActionButton(Icons.Filled.FolderOpen, "Changer de fichier") { playback.pickFile(req) }
                }
            }
            item { SourceHint() }
            item { Overview(m.overview, m.tagline) }
            item { ProvidersSection(m.providers?.results?.get(data.region), data.region) }
            item { CastRow(m.credits?.cast.orEmpty()) }
        }
    }
}

// =============================================================== TV

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TvScreen(id: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val data by Graph.store.state.collectAsState()
    var retry by remember { mutableIntStateOf(0) }
    val state by produceState<Load<TvDetails>>(Load.Loading, id, retry, data.language) {
        value = load { Graph.tmdb.tv(id) }
    }
    val playback = rememberPlayback()

    DetailContainer(state, onBack, { retry++ }) { t ->
        val showKey = "tv:$id"
        val year = t.firstAirDate?.take(4)?.takeIf { it.isNotBlank() }
        val poster = Tmdb.img(t.posterPath)
        val seasons = remember(t) {
            t.seasons.filter { it.episodeCount > 0 }.sortedBy { if (it.seasonNumber == 0) 9999 else it.seasonNumber }
        }
        val last = lastEntryOf(data, "tv", id)
        var season by rememberSaveable(id) {
            mutableIntStateOf(last?.request?.season ?: seasons.firstOrNull { it.seasonNumber > 0 }?.seasonNumber ?: seasons.firstOrNull()?.seasonNumber ?: 1)
        }
        val episodes by produceState<Load<List<Episode>>>(Load.Loading, id, season, data.language, retry) {
            value = load { Graph.tmdb.season(id, season).episodes }
        }
        fun req(s: Int, e: Int, name: String?) = PlayRequest("tv:$id:$s:$e", "tv", id, t.name, poster, s, e, name?.takeIf { it.isNotBlank() })

        // Next thing to play: resume the last episode, otherwise the following one, otherwise S1E1.
        val next: PlayRequest = remember(last, seasons) {
            val lr = last?.request
            when {
                lr == null -> {
                    val first = seasons.firstOrNull { it.seasonNumber > 0 } ?: seasons.firstOrNull()
                    req(first?.seasonNumber ?: 1, 1, null)
                }
                last.inProgress -> lr
                else -> {
                    val s = seasons.firstOrNull { it.seasonNumber == lr.season }
                    val e = lr.episode ?: 0
                    if (s != null && e < s.episodeCount) req(s.seasonNumber, e + 1, null)
                    else seasons.firstOrNull { it.seasonNumber == (lr.season ?: 0) + 1 }?.let { req(it.seasonNumber, 1, null) } ?: lr
                }
            }
        }
        val inList = data.watchlist.any { it.key == showKey }

        LazyColumn(Modifier.fillMaxSize().background(SB.Bg), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                DetailHeader(
                    Tmdb.img(t.backdropPath, "w780"), poster, t.name,
                    listOfNotNull("Série", year, "${t.numberOfSeasons} saison" + if (t.numberOfSeasons > 1) "s" else "").joinToString(" · "),
                    t.voteAverage, t.genres.map { it.name }, onBack,
                )
            }
            item {
                FlowRow(
                    Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PrimaryButton(Icons.Filled.PlayArrow, playLabel(data, next, "Lire S${next.season} · E${next.episode}")) { playback.play(next) }
                    ActionButton(if (inList) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, if (inList) "Dans ma liste" else "Ma liste", inList) {
                        Graph.store.toggleWatchlist(LibItem("tv", id, t.name, poster, year))
                    }
                    t.videos?.trailer()?.let { v ->
                        ActionButton(Icons.Filled.OndemandVideo, "Bande-annonce") { openUrl(context, "https://www.youtube.com/watch?v=${v.key}") }
                    }
                }
            }
            item { Overview(t.overview, t.tagline) }
            item { ProvidersSection(t.providers?.results?.get(data.region), data.region) }
            item {
                SectionTitle("Épisodes")
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(seasons) { s ->
                        FilterChip(
                            selected = season == s.seasonNumber,
                            onClick = { season = s.seasonNumber },
                            label = { Text(if (s.seasonNumber == 0) "Spéciaux" else "Saison ${s.seasonNumber}") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SB.Red, selectedLabelColor = Color.White, labelColor = SB.Text2),
                        )
                    }
                }
            }
            when (val e = episodes) {
                Load.Loading -> item { CenterLoading() }
                is Load.Error -> item { ErrorLine(e.message) { retry++ } }
                is Load.Done -> {
                    item {
                        val keys = e.value.map { "tv:$id:${it.seasonNumber}:${it.episodeNumber}" }
                        val all = keys.isNotEmpty() && keys.all { it in data.watched }
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${e.value.size} épisodes", color = SB.Text3, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp).weight(1f))
                            TextButton(onClick = { Graph.store.setWatched(keys, !all) }) {
                                Icon(Icons.Filled.DoneAll, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (all) "Saison non vue" else "Saison vue")
                            }
                        }
                    }
                    items(e.value, key = { it.id }) { ep ->
                        val r = req(ep.seasonNumber, ep.episodeNumber, ep.name)
                        EpisodeRow(
                            ep = ep,
                            entry = data.history.firstOrNull { it.playKey == r.playKey },
                            watched = r.playKey in data.watched,
                            hasSource = data.sources[r.playKey] != null,
                            req = r,
                            playback = playback,
                        )
                    }
                }
            }
            item { SourceHint() }
            item { CastRow(t.credits?.cast.orEmpty()) }
        }
    }
}

@Composable
private fun EpisodeRow(ep: Episode, entry: WatchEntry?, watched: Boolean, hasSource: Boolean, req: PlayRequest, playback: PlaybackController) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().clickable { playback.play(req) }.padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(128.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(6.dp)).background(SB.Surface2)) {
            AsyncImage(Tmdb.img(ep.stillPath, "w300"), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Icon(
                Icons.Filled.PlayArrow, null, tint = Color.White,
                modifier = Modifier.align(Alignment.Center).size(30.dp).background(Color(0x88000000), CircleShape).padding(4.dp),
            )
            if (entry != null) ProgressLine(entry.fraction, Modifier.align(Alignment.BottomCenter))
            if (hasSource) {
                Icon(
                    Icons.Filled.FolderOpen, "Vidéo associée", tint = SB.Gold,
                    modifier = Modifier.align(Alignment.TopStart).padding(4.dp).size(16.dp),
                )
            }
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                "${ep.episodeNumber}. ${ep.name}", color = if (watched) SB.Text3 else SB.Text, fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            Text(
                listOfNotNull(ep.runtime?.let { "$it min" }, ep.airDate?.takeIf { it.isNotBlank() }?.let { frDate(it) }).joinToString(" · "),
                color = SB.Text3, fontSize = 12.sp,
            )
            ep.overview?.takeIf { it.isNotBlank() }?.let {
                Text(it, color = SB.Text3, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 15.sp)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { Graph.store.setWatched(listOf(req.playKey), !watched) }) {
                Icon(
                    if (watched) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    if (watched) "Vu" else "Marquer vu", tint = if (watched) SB.Red else SB.Text3,
                )
            }
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "Options", tint = SB.Text3) }
                SourceMenu(menu, { menu = false }, req, hasSource, watched, playback)
            }
        }
    }
}

private fun frDate(iso: String): String {
    val parts = iso.split("-")
    return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else iso
}

// =============================================================== Anime

private fun formatLabel(f: String?) = when (f) {
    "TV" -> "Série TV"; "TV_SHORT" -> "Format court"; "MOVIE" -> "Film"; "OVA" -> "OVA"; "ONA" -> "ONA"; "SPECIAL" -> "Spécial"
    else -> f
}

private fun statusLabel(s: String?) = when (s) {
    "FINISHED" -> "Terminé"; "RELEASING" -> "En cours"; "NOT_YET_RELEASED" -> "À venir"; "CANCELLED" -> "Annulé"; "HIATUS" -> "En pause"
    else -> null
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimeScreen(id: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val data by Graph.store.state.collectAsState()
    var retry by remember { mutableIntStateOf(0) }
    val state by produceState<Load<AniMedia>>(Load.Loading, id, retry) { value = load { AniList.media(id) } }
    val playback = rememberPlayback()

    DetailContainer(state, onBack, { retry++ }) { a ->
        val key = "anime:$id"
        val title = a.title.best
        val poster = a.coverImage?.large
        val count = a.availableEpisodes
        fun req(n: Int) = PlayRequest("anime:$id:$n", "anime", id, title, poster, null, n)
        val last = lastEntryOf(data, "anime", id)
        val next = when {
            last == null -> req(1)
            last.inProgress -> last.request
            else -> req(((last.request.episode ?: 0) + 1).coerceAtMost(maxOf(count, 1)))
        }
        val inList = data.watchlist.any { it.key == key }
        val streaming = a.externalLinks.filter { it.type == "STREAMING" }.distinctBy { it.site }

        LazyColumn(Modifier.fillMaxSize().background(SB.Bg), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                DetailHeader(
                    a.bannerImage ?: a.coverImage?.extraLarge, poster, title,
                    listOfNotNull(formatLabel(a.format), a.seasonYear?.toString(), statusLabel(a.status), a.episodes?.let { "$it ép." })
                        .joinToString(" · "),
                    a.averageScore?.div(10.0), a.genres, onBack,
                )
            }
            item {
                FlowRow(
                    Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PrimaryButton(Icons.Filled.PlayArrow, playLabel(data, next, "Lire l'épisode ${next.episode}")) { playback.play(next) }
                    ActionButton(if (inList) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, if (inList) "Dans ma liste" else "Ma liste", inList) {
                        Graph.store.toggleWatchlist(LibItem("anime", id, title, poster, a.seasonYear?.toString()))
                    }
                    if (a.trailer?.site == "youtube" && a.trailer.id != null) {
                        ActionButton(Icons.Filled.OndemandVideo, "Bande-annonce") { openUrl(context, "https://www.youtube.com/watch?v=${a.trailer.id}") }
                    }
                }
            }
            item {
                val alt = listOfNotNull(a.title.romaji, a.title.native).filter { it != title }.joinToString(" · ")
                if (alt.isNotBlank()) Text(alt, color = SB.Text3, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
            }
            item { Overview(a.description?.stripHtml()) }
            item {
                Column(Modifier.padding(vertical = 8.dp)) {
                    SectionTitle("Où regarder légalement")
                    if (streaming.isEmpty()) {
                        Text("Aucune plateforme connue.", color = SB.Text3, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
                    } else {
                        FlowRow(
                            Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            streaming.forEach { l -> ActionButton(Icons.Filled.OndemandVideo, l.site) { openUrl(context, l.url) } }
                        }
                    }
                }
            }
            item {
                SectionTitle("Épisodes")
                if (count == 0) {
                    Text("Nombre d'épisodes inconnu.", color = SB.Text3, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
                } else {
                    val keys = (1..count).map { "anime:$id:$it" }
                    val all = keys.all { it in data.watched }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Appui long sur un épisode : fichier, URL, vu / non vu", color = SB.Text3, fontSize = 12.sp,
                            modifier = Modifier.padding(start = 8.dp).weight(1f),
                        )
                        TextButton(onClick = { Graph.store.setWatched(keys, !all) }) { Text(if (all) "Tout non vu" else "Tout vu") }
                    }
                }
            }
            if (count > 0) {
                items((1..count).chunked(5)) { row ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { n ->
                            val r = req(n)
                            EpisodeChip(
                                n = n,
                                watched = r.playKey in data.watched,
                                entry = data.history.firstOrNull { it.playKey == r.playKey },
                                hasSource = data.sources[r.playKey] != null,
                                req = r,
                                playback = playback,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            item { SourceHint() }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EpisodeChip(
    n: Int, watched: Boolean, entry: WatchEntry?, hasSource: Boolean, req: PlayRequest, playback: PlaybackController, modifier: Modifier,
) {
    var menu by remember { mutableStateOf(false) }
    Box(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (watched) SB.Red.copy(alpha = 0.8f) else SB.Surface2)
                .border(1.dp, if (hasSource) SB.Gold else SB.Border, RoundedCornerShape(6.dp))
                .combinedClickable(onClick = { playback.play(req) }, onLongClick = { menu = true }),
            contentAlignment = Alignment.Center,
        ) {
            Text("$n", color = if (watched) Color.White else SB.Text, fontWeight = FontWeight.SemiBold)
            if (entry != null && entry.inProgress) ProgressLine(entry.fraction, Modifier.align(Alignment.BottomCenter))
        }
        SourceMenu(menu, { menu = false }, req, hasSource, watched, playback)
    }
}
