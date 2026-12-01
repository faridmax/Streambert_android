package com.faridmax.streambert.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.faridmax.streambert.PlayerActivity
import com.faridmax.streambert.data.Graph
import com.faridmax.streambert.data.PlayRequest

/**
 * How a title gets played. Streambert Android never provides videos itself:
 * the user links each movie / episode to one of their own files or to a URL of their own server.
 */
class PlaybackController(
    val play: (PlayRequest) -> Unit,
    val pickFile: (PlayRequest) -> Unit,
    val askUrl: (PlayRequest) -> Unit,
    val forget: (PlayRequest) -> Unit,
)

@Composable
fun rememberPlayback(): PlaybackController {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<PlayRequest?>(null) }
    var urlFor by remember { mutableStateOf<PlayRequest?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val req = pending
        pending = null
        if (uri != null && req != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Graph.store.setSource(req.playKey, uri.toString())
            PlayerActivity.start(context, req, uri.toString())
        }
    }

    urlFor?.let { req ->
        UrlDialog(
            initial = Graph.store.state.value.sources[req.playKey]?.takeIf { it.startsWith("http") } ?: "",
            onDismiss = { urlFor = null },
            onConfirm = { url ->
                urlFor = null
                Graph.store.setSource(req.playKey, url)
                PlayerActivity.start(context, req, url)
            },
        )
    }

    fun launchPicker(req: PlayRequest) {
        pending = req
        picker.launch(arrayOf("video/*"))
    }

    return PlaybackController(
        play = { req ->
            val src = Graph.store.state.value.sources[req.playKey]
            if (src != null) PlayerActivity.start(context, req, src) else launchPicker(req)
        },
        pickFile = { launchPicker(it) },
        askUrl = { urlFor = it },
        forget = { Graph.store.setSource(it.playKey, null) },
    )
}

@Composable
private fun UrlDialog(initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var url by rememberSaveable { mutableStateOf(initial) }
    val valid = url.trim().startsWith("http://") || url.trim().startsWith("https://")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lire depuis une URL") },
        text = {
            Column {
                Text(
                    "Lien direct vers une vidéo de ton propre serveur (Jellyfin, Plex, NAS…) : .mp4, .mkv, .m3u8…",
                    color = SB.Text3, fontSize = 13.sp,
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    singleLine = true,
                    placeholder = { Text("http://192.168.1.10:8096/…") },
                )
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = { onConfirm(url.trim()) }) { Text("Lire") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
        containerColor = SB.Surface2,
    )
}
