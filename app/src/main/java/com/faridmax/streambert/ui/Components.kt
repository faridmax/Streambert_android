package com.faridmax.streambert.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import coil3.compose.AsyncImage
import com.faridmax.streambert.data.AniMedia
import com.faridmax.streambert.data.LibItem
import com.faridmax.streambert.data.Load
import com.faridmax.streambert.data.Tmdb
import com.faridmax.streambert.data.TmdbItem
import com.faridmax.streambert.data.WatchEntry
import java.util.Locale

/** Everything a poster card needs, whatever the source (TMDB, AniList, library, history). */
data class PosterData(
    val type: String,
    val id: Int,
    val title: String,
    val poster: String?,
    val subtitle: String? = null,
    val progress: Float? = null,
    val rating: Double? = null,
)

fun TmdbItem.toPoster() = PosterData(mediaType ?: "movie", id, displayTitle, Tmdb.img(posterPath), year, rating = voteAverage)
fun AniMedia.toPoster() = PosterData("anime", id, title.best, coverImage?.large, seasonYear?.toString(), rating = averageScore?.div(10.0))
fun LibItem.toPoster() = PosterData(type, id, title, poster, year)
fun WatchEntry.toPoster() = PosterData(
    request.type, request.id, request.title, request.poster,
    subtitle = request.episodeLabel?.substringBefore(" — ") ?: "Reste ${fmtTime(durationMs - positionMs)}",
    progress = fraction,
)

fun typeLabel(type: String) = when (type) {
    "movie" -> "Film"
    "tv" -> "Série"
    "anime" -> "Anime"
    else -> type
}

fun fmtTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s) else String.format(Locale.ROOT, "%d:%02d", m, s)
}

fun fmtRating(r: Double) = String.format(Locale.FRANCE, "%.1f", r)

fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(context, "Impossible d'ouvrir le lien", Toast.LENGTH_SHORT).show() }
}

@Composable
fun Logo(fontSize: Int = 26) {
    Text(
        "STREAMBERT",
        color = SB.Red,
        style = TextStyle(fontSize = fontSize.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp),
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        color = SB.Text,
        style = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp),
    )
}

@Composable
fun PosterCard(p: PosterData, modifier: Modifier = Modifier.width(116.dp), onClick: () -> Unit) {
    Column(modifier.clickable(onClick = onClick)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(8.dp))
                .background(SB.Surface2),
        ) {
            if (p.poster != null) {
                AsyncImage(
                    model = p.poster,
                    contentDescription = p.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    p.title, Modifier.align(Alignment.Center).padding(8.dp),
                    color = SB.Text3, fontSize = 12.sp, textAlign = TextAlign.Center,
                )
            }
            if (p.rating != null && p.rating > 0) {
                Text(
                    "★ ${fmtRating(p.rating)}",
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    color = SB.Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                )
            }
            if (p.progress != null) {
                ProgressLine(p.progress, Modifier.align(Alignment.BottomCenter))
            }
        }
        Text(
            p.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp, color = SB.Text,
            modifier = Modifier.padding(top = 6.dp),
        )
        if (p.subtitle != null) {
            Text(p.subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp, color = SB.Text3)
        }
    }
}

@Composable
fun ProgressLine(progress: Float, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress = { progress },
        modifier = modifier.fillMaxWidth().height(3.dp),
        color = SB.Red,
        trackColor = Color(0x88000000),
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

@Composable
fun PosterRow(title: String, state: Load<List<PosterData>>, onOpen: (PosterData) -> Unit, onRetry: (() -> Unit)? = null) {
    Column(Modifier.padding(vertical = 6.dp)) {
        SectionTitle(title)
        when (state) {
            Load.Loading -> LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                userScrollEnabled = false,
            ) {
                items(5) {
                    Box(
                        Modifier.width(116.dp).aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(8.dp)).background(SB.Surface2),
                    )
                }
            }
            is Load.Error -> ErrorLine(state.message, onRetry)
            is Load.Done -> if (state.value.isEmpty()) {
                Text("Rien pour l'instant", Modifier.padding(horizontal = 16.dp), color = SB.Text3, fontSize = 13.sp)
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.value) { p -> PosterCard(p) { onOpen(p) } }
                }
            }
        }
    }
}

@Composable
fun ErrorLine(message: String, onRetry: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(message, color = Color(0xFFFF6B6B), fontSize = 13.sp, modifier = Modifier.weight(1f))
        if (onRetry != null) TextButton(onClick = onRetry) { Text("Réessayer") }
    }
}

@Composable
fun CenterLoading(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = SB.Red)
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, text: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = SB.Text3, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = SB.Text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(text, color = SB.Text3, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun PrimaryButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = SB.Red, contentColor = Color.White),
        shape = RoundedCornerShape(8.dp),
    ) {
        Icon(icon, null, Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ActionButton(icon: ImageVector, label: String, active: Boolean = false, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (active) SB.Red else SB.Border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (active) SB.RedDim else Color.Transparent,
            contentColor = SB.Text,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Icon(icon, null, Modifier.size(18.dp), tint = if (active) SB.Red else SB.Text2)
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 13.sp)
    }
}
