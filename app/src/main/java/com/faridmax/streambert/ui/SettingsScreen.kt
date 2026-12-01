package com.faridmax.streambert.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.size
import com.faridmax.streambert.BuildConfig
import com.faridmax.streambert.data.Graph
import kotlinx.coroutines.launch

private val regions = listOf("FR", "BE", "CH", "CA", "LU", "US", "GB", "DE", "ES", "IT")
private val languages = listOf("fr-FR" to "Français", "en-US" to "English", "de-DE" to "Deutsch", "es-ES" to "Español", "it-IT" to "Italiano")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val data by Graph.store.state.collectAsState()
    val scope = rememberCoroutineScope()
    var token by rememberSaveable { mutableStateOf(data.tmdbToken) }
    var showToken by rememberSaveable { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) } // null idle, "checking", "ok", or an error
    var confirm by remember { mutableStateOf<String?>(null) }

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)!!.use { it.write(Graph.store.exportJson().toByteArray()) }
            }.onSuccess { Toast.makeText(context, "Sauvegarde exportée", Toast.LENGTH_SHORT).show() }
                .onFailure { Toast.makeText(context, "Échec de l'export", Toast.LENGTH_SHORT).show() }
        }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)!!.use { Graph.store.importJson(it.readBytes().decodeToString()) }
            }.onSuccess { Toast.makeText(context, "Sauvegarde importée", Toast.LENGTH_SHORT).show() }
                .onFailure { Toast.makeText(context, "Fichier invalide", Toast.LENGTH_SHORT).show() }
        }
    }

    Column(
        Modifier.fillMaxSize().background(SB.Bg).statusBarsPadding().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
    ) {
        Text(
            "PARAMÈTRES", color = SB.Text, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp,
            modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp),
        )

        Card("Clé API TMDB") {
            Text(
                "Nécessaire pour les films et séries. Gratuit : crée un compte sur themoviedb.org, puis Paramètres → API, " +
                    "et copie le « Jeton d'accès en lecture à l'API » (ou la clé API v3).",
                color = SB.Text2, fontSize = 13.sp,
            )
            TextButton(onClick = { openUrl(context, "https://www.themoviedb.org/settings/api") }) {
                Icon(Icons.Filled.OpenInNew, null, Modifier.size(16.dp))
                Spacer(Modifier.size(6.dp))
                Text("Ouvrir themoviedb.org")
            }
            OutlinedTextField(
                value = token,
                onValueChange = { token = it; status = null },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Jeton TMDB") },
                visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showToken = !showToken }) {
                        Icon(if (showToken) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Afficher")
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SB.Red, unfocusedBorderColor = SB.Border, cursorColor = SB.Red),
            )
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                PrimaryButton(Icons.Filled.CheckCircle, "Enregistrer") {
                    status = "checking"
                    scope.launch {
                        val error = Graph.tmdb.verify(token)
                        if (error == null) {
                            Graph.store.setToken(token)
                            status = "ok"
                        } else {
                            status = error
                        }
                    }
                }
                Spacer(Modifier.size(12.dp))
                when (val s = status) {
                    null -> if (data.tmdbToken.isNotBlank()) Text("Clé enregistrée", color = SB.Text3, fontSize = 13.sp)
                    "checking" -> CircularProgressIndicator(Modifier.size(20.dp), color = SB.Red, strokeWidth = 2.dp)
                    "ok" -> StatusLine(Icons.Filled.CheckCircle, "Clé valide", Color(0xFF4CAF50))
                    else -> StatusLine(Icons.Filled.Error, s, Color(0xFFFF6B6B))
                }
            }
            if (data.tmdbToken.isNotBlank()) {
                TextButton(onClick = { Graph.store.setToken(""); token = ""; status = null }) { Text("Supprimer la clé") }
            }
        }

        Card("Région (offres légales « Où regarder »)") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                regions.forEach { r -> Choice(r, data.region == r) { Graph.store.setRegion(r) } }
            }
        }

        Card("Langue des fiches") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                languages.forEach { (code, label) -> Choice(label, data.language == code) { Graph.store.setLanguage(code) } }
            }
        }

        Card("Données") {
            Text(
                "${data.watchlist.size} dans ma liste · ${data.history.size} dans l'historique · ${data.sources.size} vidéos associées",
                color = SB.Text2, fontSize = 13.sp,
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton(Icons.Filled.Upload, "Exporter") { exporter.launch("streambert-sauvegarde.json") }
                ActionButton(Icons.Filled.Download, "Importer") { importer.launch(arrayOf("application/json", "text/*")) }
                ActionButton(Icons.Filled.Delete, "Effacer l'historique") { confirm = "history" }
                ActionButton(Icons.Filled.LinkOff, "Oublier les fichiers associés") { confirm = "sources" }
            }
        }

        Card("À propos") {
            Text("Streambert Android ${BuildConfig.VERSION_NAME}", color = SB.Text, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Streambert ne fournit, n'héberge et ne recherche aucune vidéo. Il sert de catalogue (TMDB, AniList), " +
                    "de bibliothèque personnelle et de lecteur pour tes propres fichiers ou ton propre serveur multimédia. " +
                    "Pour regarder un titre, utilise les offres légales indiquées dans « Où regarder ».",
                color = SB.Text2, fontSize = 13.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Ce produit utilise l'API TMDB mais n'est ni approuvé ni certifié par TMDB. Données anime : AniList.",
                color = SB.Text3, fontSize = 12.sp,
            )
        }
    }

    confirm?.let { what ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(if (what == "history") "Effacer l'historique ?" else "Oublier les fichiers associés ?") },
            text = {
                Text(
                    if (what == "history") "Toutes les positions de lecture seront perdues."
                    else "Les liens entre les titres et tes fichiers / URL seront supprimés (tes fichiers ne sont pas touchés).",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (what == "history") Graph.store.clearHistory() else Graph.store.clearSources()
                    confirm = null
                }) { Text("Confirmer") }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Annuler") } },
            containerColor = SB.Surface2,
        )
    }
}

@Composable
private fun Card(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth()
            .background(SB.Surface, RoundedCornerShape(10.dp)).padding(16.dp),
    ) {
        Text(title, color = SB.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SB.Red, selectedLabelColor = Color.White, labelColor = SB.Text2),
    )
}

@Composable
private fun StatusLine(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(6.dp))
        Text(text, color = color, fontSize = 13.sp)
    }
}
