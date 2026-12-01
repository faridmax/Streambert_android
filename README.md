# Streambert Android

## 📥 Télécharger

**[⬇️ Télécharger l'APK (Streambert-android.apk)](https://github.com/faridmax/Streambert_android/releases/latest/download/Streambert-android.apk)**
· [toutes les versions](https://github.com/faridmax/Streambert_android/releases)

Ouvre le fichier sur ton téléphone et autorise l'installation depuis cette source si Android le demande
(Android 8.0 minimum). APK de test signé avec une clé de débogage.

Application Android (Kotlin + Jetpack Compose) inspirée de l'application de bureau **Streambert** :
même interface sombre, mêmes rubriques (Accueil, Recherche, Bibliothèque, Paramètres), même logique de
« Continuer à regarder », de liste, d'historique et de suivi des épisodes.

> **Version légale.** Contrairement à l'application de bureau, Streambert Android **ne fournit, n'héberge
> et ne recherche aucune vidéo**. Il sert de catalogue (TMDB, AniList), de bibliothèque personnelle et de
> lecteur pour **tes propres fichiers** ou **ton propre serveur** (Jellyfin, Plex, NAS…). Pour regarder un
> titre qui n'est pas à toi, l'app t'indique où il est disponible légalement.

## Captures d'écran

Captures faites sur un OnePlus Nord (Android 12).

### Films et séries (TMDB)

| Accueil | Fiche film | Fiche série |
|:---:|:---:|:---:|
| ![Accueil](docs/screenshots/11-accueil-films.png) | ![Fiche film](docs/screenshots/12-fiche-film.png) | ![Fiche série](docs/screenshots/13-fiche-serie.png) |
| **Où regarder, saisons et épisodes** | **Recherche** | |
| ![Épisodes série](docs/screenshots/14-episodes-serie.png) | ![Recherche séries](docs/screenshots/15-recherche-series.png) | |

### Animes (AniList, sans clé)

| Accueil sans clé TMDB | Fiche anime | Épisodes |
|:---:|:---:|:---:|
| ![Accueil sans clé](docs/screenshots/01-accueil.png) | ![Fiche anime](docs/screenshots/02-fiche-anime.png) | ![Épisodes](docs/screenshots/03-episodes.png) |
| **Menu d'un épisode** | **Lecture depuis une URL** | **Recherche** |
| ![Menu épisode](docs/screenshots/04-menu-episode.png) | ![URL](docs/screenshots/05-lecture-url.png) | ![Recherche](docs/screenshots/07-recherche.png) |

### Bibliothèque et paramètres

| Ma liste | Historique | Paramètres |
|:---:|:---:|:---:|
| ![Ma liste](docs/screenshots/08-ma-liste.png) | ![Historique](docs/screenshots/09-historique.png) | ![Paramètres](docs/screenshots/10-parametres.png) |

**Lecteur** (paysage, reprise automatique, sous-titres) :

![Lecteur](docs/screenshots/06-lecteur.png)

*La vidéo de démonstration est « Big Buck Bunny » (Blender Foundation, licence Creative Commons),
lue depuis le flux de test public de Mux.*

## Fonctionnalités

| Streambert (bureau) | Streambert Android |
|---|---|
| Accueil : tendances films, séries, mieux notés | ✅ TMDB : films tendance, séries tendance, films les mieux notés + animes tendance (AniList) |
| Continuer à regarder | ✅ avec barre de progression, reprise à la seconde près |
| Recherche (films, séries, animes) + historique de recherche | ✅ filtres Tout / Films / Séries / Animes, recherches récentes |
| Fiche film / série : résumé, genres, note, distribution, bande-annonce | ✅ bande-annonce ouverte dans YouTube |
| Saisons et épisodes, marquer vu / non vu, saison entière | ✅ |
| Animes : liste des épisodes, suivi | ✅ via AniList (sans clé) |
| Bibliothèque : ma liste, en cours, historique | ✅ |
| Lecteur intégré, sous-titres | ✅ Media3/ExoPlayer, sous-titres .srt / .vtt / .ass, HLS (.m3u8) |
| Téléchargements hors ligne | ✅ remplacé par : associer un **fichier du téléphone** à un film / épisode |
| Sauvegarde / restauration | ✅ export / import JSON |
| Région et langue | ✅ région des offres légales, langue des fiches |
| Lecture depuis des sites de streaming non autorisés, scraping, bloqueur de pubs | ❌ volontairement absent |
| — | ➕ **Où regarder** : offres légales par région (JustWatch via TMDB, plateformes AniList) |
| — | ➕ Lecture depuis l'URL de ton propre serveur (Jellyfin, Plex, NAS) |

## Utilisation

1. **Clé TMDB** (gratuite) : crée un compte sur [themoviedb.org](https://www.themoviedb.org/settings/api),
   copie le *Jeton d'accès en lecture à l'API* (ou la clé API v3) et colle-le dans **Paramètres**.
   Sans clé, la partie animes (AniList) fonctionne déjà.
2. Ouvre un film, un épisode ou un anime et appuie sur **Lire** :
   - la première fois, choisis le fichier vidéo sur ton téléphone, **ou**
   - utilise **URL** / *Lire depuis une URL* pour un lien direct de ton serveur.
   Le lien est mémorisé : les fois suivantes, **Lire** reprend directement là où tu t'étais arrêté.
3. Dans le lecteur, l'icône de sous-titres en haut à droite charge un fichier `.srt` / `.vtt` / `.ass`.
4. Appui long sur un épisode d'anime (ou ⋮ sur un épisode de série) : changer de fichier, URL, vu / non vu.

Une vidéo est marquée **vue** automatiquement après 92 % de lecture.

## Compiler

Prérequis : JDK 17 et le SDK Android (API 35).

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Architecture

```
app/src/main/java/com/faridmax/streambert/
├── MainActivity.kt        Application + activité principale (Compose)
├── PlayerActivity.kt      Lecteur plein écran Media3 (reprise, sous-titres, sauvegarde de la progression)
├── data/
│   ├── Models.kt          Modèles TMDB, AniList et données locales
│   ├── Api.kt             Clients TMDB (Bearer ou api_key) et AniList (GraphQL) — OkHttp + kotlinx.serialization
│   └── Store.kt           Persistance (DataStore) : clé, liste, historique, vus, fichiers associés
└── ui/
    ├── Nav.kt             Navigation + barre du bas
    ├── HomeScreen.kt      Accueil
    ├── SearchScreen.kt    Recherche
    ├── LibraryScreen.kt   Ma liste / En cours / Historique
    ├── SettingsScreen.kt  Paramètres, sauvegarde
    ├── DetailScreens.kt   Fiches film, série, anime
    ├── Playback.kt        Choix fichier / URL et lancement du lecteur
    ├── Components.kt      Cartes, rangées, boutons
    └── Theme.kt           Couleurs reprises de l'app de bureau
```

Toutes les données restent sur le téléphone. La clé TMDB n'est jamais incluse dans les sauvegardes exportées.

## Crédits

- Ce produit utilise l'API TMDB mais n'est ni approuvé ni certifié par TMDB.
- Données anime : [AniList](https://anilist.co).
- Offres légales : JustWatch (via TMDB).
- Inspiré de [Streambert](https://github.com/truelockmc/streambert) (interface et fonctionnalités) ; code entièrement réécrit.

Licence : Apache 2.0 (voir [LICENSE](LICENSE)).
