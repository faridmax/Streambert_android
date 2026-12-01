package com.faridmax.streambert.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faridmax.streambert.data.AniList
import com.faridmax.streambert.data.AniMedia
import com.faridmax.streambert.data.Graph
import com.faridmax.streambert.data.Load
import com.faridmax.streambert.data.TmdbItem
import com.faridmax.streambert.data.load
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val filters = listOf("all" to "Tout", "movie" to "Films", "tv" to "Séries", "anime" to "Animes")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(onOpen: (String, Int) -> Unit) {
    val data by Graph.store.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("all") }
    var tmdb by remember { mutableStateOf<Load<List<TmdbItem>>>(Load.Done(emptyList())) }
    var anime by remember { mutableStateOf<Load<List<AniMedia>>>(Load.Done(emptyList())) }
    val focus = LocalFocusManager.current

    LaunchedEffect(query) {
        val q = query.trim()
        if (q.length < 2) {
            tmdb = Load.Done(emptyList())
            anime = Load.Done(emptyList())
            return@LaunchedEffect
        }
        delay(400)
        tmdb = Load.Loading
        anime = Load.Loading
        coroutineScope {
            launch { tmdb = if (Graph.store.state.value.tmdbToken.isNotBlank()) load { Graph.tmdb.search(q) } else Load.Done(emptyList()) }
            launch { anime = load { AniList.search(q) } }
        }
    }

    val open: (PosterData) -> Unit = {
        if (query.isNotBlank()) Graph.store.addSearch(query.trim())
        onOpen(it.type, it.id)
    }

    Column(Modifier.fillMaxSize().background(SB.Bg).statusBarsPadding()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(16.dp, 12.dp, 16.dp, 4.dp),
            singleLine = true,
            placeholder = { Text("Films, séries, animes…") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            trailingIcon = {
                if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, "Effacer") }
            },
            shape = RoundedCornerShape(10.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (query.isNotBlank()) Graph.store.addSearch(query.trim())
                focus.clearFocus()
            }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SB.Red,
                unfocusedBorderColor = SB.Border,
                focusedContainerColor = SB.Surface,
                unfocusedContainerColor = SB.Surface,
                cursorColor = SB.Red,
            ),
        )
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filters.forEach { (key, label) ->
                FilterChip(
                    selected = filter == key,
                    onClick = { filter = key },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SB.Red,
                        selectedLabelColor = Color.White,
                        labelColor = SB.Text2,
                    ),
                )
            }
        }

        if (query.trim().length < 2) {
            if (data.searchHistory.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Recherches récentes", color = SB.Text2, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { Graph.store.clearSearches() }) { Text("Effacer") }
                }
                FlowRow(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    data.searchHistory.forEach { s ->
                        AssistChip(
                            onClick = { query = s },
                            label = { Text(s) },
                            leadingIcon = { Icon(Icons.Filled.History, null, tint = SB.Text3) },
                        )
                    }
                }
            } else {
                EmptyState(
                    Icons.Filled.Search, "Que veux-tu regarder ?",
                    "Cherche un film, une série ou un anime pour voir sa fiche, sa bande-annonce et où le regarder légalement.",
                )
            }
            return@Column
        }

        val showTmdb = filter != "anime"
        val showAnime = filter == "all" || filter == "anime"
        val tmdbResults = (tmdb as? Load.Done)?.value.orEmpty()
            .filter { filter == "all" || it.mediaType == filter }
            .map { it.toPoster().copy(subtitle = listOfNotNull(typeLabel(it.mediaType ?: ""), it.year).joinToString(" · ")) }
        val animeResults = (anime as? Load.Done)?.value.orEmpty()
            .map { it.toPoster().copy(subtitle = listOfNotNull("Anime", it.seasonYear?.toString()).joinToString(" · ")) }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(104.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (showTmdb) {
                item(span = { GridItemSpan(maxLineSpan) }) { GridHeader("Films & séries") }
                when (val t = tmdb) {
                    Load.Loading -> item(span = { GridItemSpan(maxLineSpan) }) { CenterLoading() }
                    is Load.Error -> item(span = { GridItemSpan(maxLineSpan) }) { ErrorLine(t.message) }
                    is Load.Done -> if (data.tmdbToken.isBlank()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text("Ajoute ta clé TMDB dans les paramètres pour chercher des films et séries.", color = SB.Text3, fontSize = 13.sp)
                        }
                    } else if (tmdbResults.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) { Text("Aucun résultat", color = SB.Text3, fontSize = 13.sp) }
                    } else {
                        items(tmdbResults) { p -> PosterCard(p, Modifier.fillMaxWidth()) { open(p) } }
                    }
                }
            }
            if (showAnime) {
                item(span = { GridItemSpan(maxLineSpan) }) { GridHeader("Animes") }
                when (val a = anime) {
                    Load.Loading -> item(span = { GridItemSpan(maxLineSpan) }) { CenterLoading() }
                    is Load.Error -> item(span = { GridItemSpan(maxLineSpan) }) { ErrorLine(a.message) }
                    is Load.Done -> if (animeResults.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) { Text("Aucun résultat", color = SB.Text3, fontSize = 13.sp) }
                    } else {
                        items(animeResults) { p -> PosterCard(p, Modifier.fillMaxWidth()) { open(p) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun GridHeader(text: String) {
    Text(text.uppercase(), color = SB.Text, fontSize = 15.sp, letterSpacing = 1.5.sp, modifier = Modifier.padding(top = 4.dp))
}
