package com.faridmax.streambert.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.faridmax.streambert.data.AniList
import com.faridmax.streambert.data.AniMedia
import com.faridmax.streambert.data.Graph
import com.faridmax.streambert.data.LibItem
import com.faridmax.streambert.data.Load
import com.faridmax.streambert.data.Tmdb
import com.faridmax.streambert.data.TmdbItem
import com.faridmax.streambert.data.load
import com.faridmax.streambert.data.map

private data class Hero(
    val type: String, val id: Int, val title: String, val image: String?, val poster: String?,
    val overview: String?, val label: String, val year: String?,
)

@Composable
fun HomeScreen(onOpen: (String, Int) -> Unit, onGoSettings: () -> Unit, onGoSearch: () -> Unit) {
    val data by Graph.store.state.collectAsState()
    val hasToken = data.tmdbToken.isNotBlank()
    var refresh by rememberSaveable { mutableIntStateOf(0) }

    val movies by produceState<Load<List<TmdbItem>>>(Load.Loading, hasToken, data.language, refresh) {
        value = if (hasToken) load { Graph.tmdb.trending("movie") } else Load.Done(emptyList())
    }
    val series by produceState<Load<List<TmdbItem>>>(Load.Loading, hasToken, data.language, refresh) {
        value = if (hasToken) load { Graph.tmdb.trending("tv") } else Load.Done(emptyList())
    }
    val topRated by produceState<Load<List<TmdbItem>>>(Load.Loading, hasToken, data.language, data.region, refresh) {
        value = if (hasToken) load { Graph.tmdb.topRated("movie") } else Load.Done(emptyList())
    }
    val anime by produceState<Load<List<AniMedia>>>(Load.Loading, refresh) {
        value = load { AniList.trending() }
    }
    val continueList = remember(data.history) {
        data.history.filter { it.inProgress }.distinctBy { "${it.request.type}:${it.request.id}" }.take(15).map { it.toPoster() }
    }
    val hero: Hero? = when {
        hasToken -> (movies as? Load.Done)?.value?.firstOrNull { it.backdropPath != null }?.let {
            Hero("movie", it.id, it.displayTitle, Tmdb.img(it.backdropPath, "w780"), Tmdb.img(it.posterPath), it.overview, "Tendance · Film", it.year)
        }
        else -> (anime as? Load.Done)?.value?.firstOrNull { it.bannerImage != null }?.let {
            Hero("anime", it.id, it.title.best, it.bannerImage, it.coverImage?.large, it.description?.stripHtml(), "Tendance · Anime", it.seasonYear?.toString())
        }
    }
    val retry: () -> Unit = { refresh++ }
    val openPoster: (PosterData) -> Unit = { onOpen(it.type, it.id) }

    LazyColumn(Modifier.fillMaxSize().background(SB.Bg), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Box(Modifier.fillMaxWidth()) {
                if (hero != null) {
                    HeroBanner(hero, inList = data.watchlist.any { it.key == "${hero.type}:${hero.id}" }, onOpen = { onOpen(hero.type, hero.id) })
                } else {
                    Spacer(Modifier.statusBarsPadding().height(64.dp))
                }
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 4.dp, top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Logo()
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onGoSearch) { Icon(Icons.Filled.Search, "Rechercher", tint = Color.White) }
                }
            }
        }
        if (!hasToken) item { TokenBanner(onGoSettings) }
        if (continueList.isNotEmpty()) item { PosterRow("Continuer à regarder", Load.Done(continueList), openPoster) }
        if (hasToken) {
            item { PosterRow("Films tendance", movies.map { l -> l.map { it.toPoster() } }, openPoster, retry) }
            item { PosterRow("Séries tendance", series.map { l -> l.map { it.toPoster() } }, openPoster, retry) }
            item { PosterRow("Films les mieux notés", topRated.map { l -> l.map { it.toPoster() } }, openPoster, retry) }
        }
        item { PosterRow("Animes tendance", anime.map { l -> l.map { it.toPoster() } }, openPoster, retry) }
        if (data.watchlist.isNotEmpty()) item { PosterRow("Ma liste", Load.Done(data.watchlist.take(20).map { it.toPoster() }), openPoster) }
        item {
            Text(
                "Catalogue : TMDB & AniList. Streambert ne fournit aucune vidéo.",
                Modifier.fillMaxWidth().padding(16.dp), color = SB.Text3, fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun HeroBanner(hero: Hero, inList: Boolean, onOpen: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(440.dp)) {
        AsyncImage(hero.image, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(0f to Color(0x99000000), 0.25f to Color.Transparent, 0.6f to Color(0x880A0A0A), 1f to SB.Bg),
            ),
        )
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text(hero.label.uppercase(), color = SB.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text(
                hero.title, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black, lineHeight = 34.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            hero.year?.let { Text(it, color = SB.Text2, fontSize = 13.sp) }
            hero.overview?.takeIf { it.isNotBlank() }?.let {
                Text(
                    it, color = SB.Text2, fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton(Icons.Filled.Info, "Détails", onOpen)
                ActionButton(
                    if (inList) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    if (inList) "Dans ma liste" else "Ma liste",
                    active = inList,
                ) {
                    Graph.store.toggleWatchlist(LibItem(hero.type, hero.id, hero.title, hero.poster, hero.year))
                }
            }
        }
    }
}

@Composable
private fun TokenBanner(onGoSettings: () -> Unit) {
    Row(
        Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .background(SB.RedDim, RoundedCornerShape(10.dp))
            .border(1.dp, SB.Red.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Key, null, tint = SB.Red)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text("Ajoute ta clé TMDB", color = SB.Text, fontWeight = FontWeight.SemiBold)
            Text("Pour les films et séries. Les animes (AniList) marchent déjà sans clé.", color = SB.Text2, fontSize = 12.sp)
        }
        PrimaryButton(Icons.Filled.Key, "Ajouter", onGoSettings)
    }
}

fun String.stripHtml(): String = replace(Regex("<br\\s*/?>"), "\n").replace(Regex("<[^>]+>"), "").replace("&quot;", "\"").replace("&amp;", "&").trim()
