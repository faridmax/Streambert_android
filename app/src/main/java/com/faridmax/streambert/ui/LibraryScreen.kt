package com.faridmax.streambert.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.faridmax.streambert.data.Graph
import com.faridmax.streambert.data.WatchEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LibraryScreen(onOpen: (String, Int) -> Unit) {
    val data by Graph.store.state.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var confirmClear by remember { mutableStateOf(false) }
    val titles = listOf("Ma liste (${data.watchlist.size})", "En cours", "Historique")

    Column(Modifier.fillMaxSize().background(SB.Bg).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(16.dp, 12.dp, 8.dp, 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("BIBLIOTHÈQUE", color = SB.Text, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp, modifier = Modifier.weight(1f))
            if (tab == 2 && data.history.isNotEmpty()) TextButton(onClick = { confirmClear = true }) { Text("Tout effacer") }
        }
        TabRow(
            selectedTabIndex = tab,
            containerColor = SB.Bg,
            contentColor = SB.Text,
            indicator = { pos -> TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(pos[tab]), color = SB.Red) },
        ) {
            titles.forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t, fontSize = 13.sp) }, unselectedContentColor = SB.Text3)
            }
        }
        when (tab) {
            0 -> if (data.watchlist.isEmpty()) {
                EmptyState(Icons.Filled.BookmarkBorder, "Ta liste est vide", "Ajoute des films, séries ou animes depuis leur fiche avec « Ma liste ».")
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(104.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(data.watchlist) { item ->
                        val p = item.toPoster().copy(subtitle = listOfNotNull(typeLabel(item.type), item.year).joinToString(" · "))
                        PosterCard(p, Modifier.fillMaxWidth()) { onOpen(item.type, item.id) }
                    }
                }
            }
            1 -> {
                val list = data.history.filter { it.inProgress }
                if (list.isEmpty()) {
                    EmptyState(Icons.Filled.PlayCircle, "Rien en cours", "Les vidéos que tu commences apparaissent ici pour reprendre là où tu t'es arrêté.")
                } else {
                    HistoryList(list, onOpen)
                }
            }
            else -> if (data.history.isEmpty()) {
                EmptyState(Icons.Filled.History, "Historique vide", "Tout ce que tu regardes est enregistré ici.")
            } else {
                HistoryList(data.history.sortedByDescending { it.updatedAt }, onOpen)
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Effacer l'historique ?") },
            text = { Text("Les positions de lecture seront perdues. Ta liste et les épisodes marqués « vu » sont conservés.") },
            confirmButton = { TextButton(onClick = { Graph.store.clearHistory(); confirmClear = false }) { Text("Effacer") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Annuler") } },
            containerColor = SB.Surface2,
        )
    }
}

private val dateFmt = SimpleDateFormat("d MMM · HH:mm", Locale.FRANCE)

@Composable
private fun HistoryList(list: List<WatchEntry>, onOpen: (String, Int) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        items(list, key = { it.playKey }) { e ->
            Row(
                Modifier.fillMaxWidth().clickable { onOpen(e.request.type, e.request.id) }.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(56.dp).height(84.dp).clip(RoundedCornerShape(6.dp)).background(SB.Surface2)) {
                    AsyncImage(e.request.poster, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(e.request.title, color = SB.Text, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        listOfNotNull(typeLabel(e.request.type), e.request.episodeLabel).joinToString(" · "),
                        color = SB.Text2, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        (if (e.inProgress) "${fmtTime(e.positionMs)} / ${fmtTime(e.durationMs)}" else "Terminé") + " · " + dateFmt.format(Date(e.updatedAt)),
                        color = SB.Text3, fontSize = 11.sp,
                    )
                    Box(Modifier.padding(top = 6.dp).clip(RoundedCornerShape(2.dp))) { ProgressLine(e.fraction) }
                }
                IconButton(onClick = { Graph.store.removeHistory(e.playKey) }) {
                    Icon(Icons.Filled.Close, "Retirer de l'historique", tint = SB.Text3)
                }
            }
        }
    }
}
