package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Playlist
import com.example.data.model.Track
import com.example.ui.theme.*
import com.example.ui.viewmodel.MusicViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListenerScreen(
    viewModel: MusicViewModel,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTab by viewModel.listenerTab.collectAsState()
    val selectedPlaylist by viewModel.selectedPlaylist.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = LeafGreen,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "AfroSound",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = WarmCream
                            )
                        )
                    }
                },
                actions = {
                    // Artist Switch Button
                    Button(
                        onClick = { viewModel.setArtistMode(true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SunsetOrange,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("switch_to_artist_mode")
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Studio Artiste",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        bottomBar = {
            Column {
                // Mini Player visible if a track is playing
                val currentTrack by viewModel.currentTrack.collectAsState()
                if (currentTrack != null) {
                    MiniPlayer(
                        viewModel = viewModel,
                        onClick = onOpenPlayer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                // Standard navigation controls
                NavigationBar(
                    containerColor = SurfaceDark,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    val tabs = listOf("Accueil", "Favoris", "Playlists")
                    val icons = listOf(Icons.Default.Home, Icons.Default.Favorite, Icons.Default.FeaturedPlayList)
                    
                    tabs.forEachIndexed { i, tab ->
                        val isSelected = activeTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.setListenerTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = icons[i],
                                    contentDescription = tab,
                                    tint = if (isSelected) LeafGreen else MutedCream
                                )
                            },
                            label = {
                                Text(
                                    tab,
                                    color = if (isSelected) LeafGreen else MutedCream,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = ForestGreen
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab}")
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AnimatedContent(
                targetState = selectedPlaylist != null,
                label = "playlist_transition"
            ) { hasSelectedPlaylist ->
                if (hasSelectedPlaylist) {
                    PlaylistDetailView(
                        playlist = selectedPlaylist!!,
                        viewModel = viewModel
                    )
                } else {
                    when (activeTab) {
                        "Accueil" -> ExploreTab(viewModel)
                        "Favoris" -> FavoritesTab(viewModel)
                        "Playlists" -> PlaylistsTab(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun ExploreTab(viewModel: MusicViewModel) {
    val tracks by viewModel.allTracks.collectAsState()
    val playlists by viewModel.allPlaylists.collectAsState()
    var selectedGenre by remember { mutableStateOf("Tous") }

    val filteredTracks = remember(tracks, selectedGenre) {
        if (selectedGenre == "Tous") tracks else tracks.filter { it.genre.contains(selectedGenre, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Motto card styled as a primary Bento Grid cell
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SunsetOrange),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, ForestGreen)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ESPACE CRÉATEUR & ÉCOUTE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = LeafGreen
                            )
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceDark.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "Live Catalog",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = LeafGreen
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Bienvenue sur AfroSound",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = WarmCream,
                            fontWeight = FontWeight.Black
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Écoute tes racines — Le meilleur des rythmes Afrobeats, Amapiano, Rumba et classiques d'Afrique réunis au cœur d'une interface Bento épurée.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedCream)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = LeafGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "${tracks.size} Morceaux disponibles",
                            style = MaterialTheme.typography.labelMedium.copy(color = MutedCream, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Section Playlists recommandé
        item {
            Column {
                Text(
                    "Playlists Recommandées",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = WarmCream,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(playlists) { playlist ->
                        Card(
                            modifier = Modifier
                                .width(160.dp)
                                .clickable { viewModel.selectPlaylist(playlist) },
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, ForestGreen)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                CoverArtwork(
                                    preset = if (playlist.id % 2 == 0) "emerald_dream" else "orange_sunset",
                                    size = 136.dp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    playlist.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = WarmCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    playlist.description,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedCream),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Genre filter row
        item {
            Column {
                Text(
                    "Genres & Origines",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = WarmCream,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val genres = listOf("Tous", "Afrobeats", "Amapiano", "Rumba", "Makossa", "Zouglou", "Coupé-Décalé")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(genres) { genre ->
                        AfroChip(
                            text = genre,
                            selected = selectedGenre == genre,
                            onClick = { selectedGenre = genre }
                        )
                    }
                }
            }
        }

        // Track items list
        item {
            Text(
                "Titres Populaires",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = WarmCream,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        if (filteredTracks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aucun morceau trouvé pour cette catégorie.", color = MutedCream)
                }
            }
        } else {
            items(filteredTracks) { track ->
                TrackListRow(
                    track = track,
                    onPlay = { viewModel.playTrack(track, filteredTracks) },
                    onToggleFavorite = { viewModel.toggleFavorite(track) },
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun FavoritesTab(viewModel: MusicViewModel) {
    val favorites by viewModel.favoriteTracks.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Mes Coups de Cœur",
            style = MaterialTheme.typography.titleLarge.copy(
                color = WarmCream,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = MutedCream,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        "Aucun favori pour le moment",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MutedCream
                    )
                    Text(
                        "Tapez sur le cœur d'un titre pour l'ajouter ici !",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCream.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(favorites) { track ->
                    TrackListRow(
                        track = track,
                        onPlay = { viewModel.playTrack(track, favorites) },
                        onToggleFavorite = { viewModel.toggleFavorite(track) },
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun PlaylistsTab(viewModel: MusicViewModel) {
    val playlists by viewModel.allPlaylists.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Mes Playlists",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = WarmCream,
                    fontWeight = FontWeight.Bold
                )
            )

            // Add Custom Playlist Button
            Button(
                onClick = { showCreateDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = LeafGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("create_playlist_button")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Créer", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (playlists.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Aucune playlist créée.", color = MutedCream)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(playlists) { playlist ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectPlaylist(playlist) },
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, ForestGreen)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CoverArtwork(
                                preset = if (playlist.id % 2 == 0) "royal_purple" else "sun_yellow",
                                size = 56.dp
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    playlist.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = WarmCream
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    playlist.description,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedCream),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MutedCream
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, desc ->
                viewModel.createCustomPlaylist(name, desc)
                showCreateDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Nouvelle Playlist",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = WarmCream
                    )
                )

                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom de la playlist") },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedContainerColor = ForestGreen,
                        unfocusedContainerColor = ForestGreen,
                        focusedLabelColor = LeafGreen,
                        unfocusedLabelColor = MutedCream,
                        focusedIndicatorColor = LeafGreen,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("playlist_name_input")
                )

                TextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedContainerColor = ForestGreen,
                        unfocusedContainerColor = ForestGreen,
                        focusedLabelColor = LeafGreen,
                        unfocusedLabelColor = MutedCream,
                        focusedIndicatorColor = LeafGreen,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("playlist_desc_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = MutedCream)) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (name.isNotBlank()) onCreate(name, description) },
                        colors = ButtonDefaults.buttonColors(containerColor = LeafGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("dialog_create_playlist_confirm")
                    ) {
                        Text("Créer", modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PlaylistDetailView(
    playlist: Playlist,
    viewModel: MusicViewModel
) {
    val tracks by viewModel.playlistTracks.collectAsState()
    val allTracks by viewModel.allTracks.collectAsState()
    var showAddTrackMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back Button & Metadata Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.selectPlaylist(null) }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = WarmCream
                )
            }

            if (playlist.isCustom) {
                IconButton(
                    onClick = { viewModel.deleteCustomPlaylist(playlist.id) },
                    modifier = Modifier.testTag("delete_playlist_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Playlist",
                        tint = AccentRed
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Playlist visual header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverArtwork(
                preset = if (playlist.id % 2 == 0) "royal_purple" else "sun_yellow",
                size = 96.dp
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    playlist.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = WarmCream
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    playlist.description,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedCream)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "${tracks.size} Morceaux",
                    style = MaterialTheme.typography.labelSmall.copy(color = LeafGreen, fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Actions: Play All or Add Track to Custom Playlist
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { if (tracks.isNotEmpty()) viewModel.playTrack(tracks.first(), tracks) },
                colors = ButtonDefaults.buttonColors(containerColor = LeafGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(20.dp),
                enabled = tracks.isNotEmpty(),
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tout Écouter", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
            }

            if (playlist.isCustom) {
                OutlinedButton(
                    onClick = { showAddTrackMenu = !showAddTrackMenu },
                    border = BorderStroke(1.dp, ForestGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmCream),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f).padding(start = 8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ajouter", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Form to select and append track to custom playlist
        if (showAddTrackMenu) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, ForestGreen)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Ajouter un titre à la playlist:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldYellow,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Find tracks not already on playlist
                    val available = allTracks.filter { track -> tracks.none { it.id == track.id } }
                    if (available.isEmpty()) {
                        Text("Aucun autre morceau disponible.", style = MaterialTheme.typography.bodySmall, color = MutedCream)
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(available) { track ->
                                Card(
                                    modifier = Modifier
                                        .width(180.dp)
                                        .clickable {
                                            viewModel.addTrackToPlaylist(playlist.id, track)
                                            showAddTrackMenu = false
                                        },
                                    colors = CardDefaults.cardColors(containerColor = Charcoal),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CoverArtwork(track.coverPreset, 36.dp, drawTribalRings = false)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = WarmCream)
                                            Text(track.artist, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, color = MutedCream)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Show tracks
        if (tracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Playlist vide. Ajoutez-y vos titres préférés !", color = MutedCream)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(tracks) { track ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceDark)
                            .clickable { viewModel.playTrack(track, tracks) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CoverArtwork(preset = track.coverPreset, size = 42.dp, drawTribalRings = false)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                track.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = WarmCream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                track.artist,
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedCream),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        Text(track.formatDuration(), style = MaterialTheme.typography.labelSmall, color = MutedCream, modifier = Modifier.padding(horizontal = 8.dp))

                        if (playlist.isCustom) {
                            IconButton(onClick = { viewModel.removeTrackFromPlaylist(playlist.id, track) }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Retirer", tint = AccentRed.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrackListRow(
    track: Track,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    viewModel: MusicViewModel
) {
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isCurrent = currentTrack?.id == track.id

    val surfaceColor = if (isCurrent) SurfaceDarkHover else SurfaceDark
    val textStyle = if (isCurrent) {
        MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold, color = LeafGreen)
    } else {
        MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = WarmCream)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("track_row_${track.id}"),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ForestGreen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onPlay() }
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
        // Thumbnail Album Cover in Afro style
        Box(contentAlignment = Alignment.Center) {
            CoverArtwork(preset = track.coverPreset, size = 48.dp, drawTribalRings = false)
            if (isCurrent && isPlaying) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    val bars by viewModel.equalizerBars.collectAsState()
                    EqualizerWaveform(
                        bars = bars.take(6),
                        modifier = Modifier.size(24.dp, 16.dp),
                        barColor = PlaybackGreen,
                        barWidth = 2.dp,
                        spacing = 1.dp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                track.title,
                style = textStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    track.artist,
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedCream),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(6.dp))
                VerticalDivider(modifier = Modifier.height(10.dp), color = ForestGreen)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    track.genre,
                    style = MaterialTheme.typography.labelSmall.copy(color = GoldYellow),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Total Streams count (French display with 'k' or 'M')
        val formattedStreams = remember(track.streams) {
            when {
                track.streams >= 1_000_000 -> String.format("%.1fM", track.streams / 1_000_000f)
                track.streams >= 1_000 -> String.format("%dk", track.streams / 1000)
                else -> track.streams.toString()
            }
        }
        Text(
            formattedStreams,
            style = MaterialTheme.typography.labelSmall.copy(color = MutedCream.copy(alpha = 0.7f))
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Favorite Toggle Icon Button
        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.testTag("track_favorite_btn_${track.id}")
        ) {
            Icon(
                imageVector = if (track.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favori",
                tint = if (track.isFavorite) AccentRed else MutedCream
            )
        }
        }
    }
}

@Composable
fun MiniPlayer(
    viewModel: MusicViewModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val progress by viewModel.currentProgress.collectAsState()

    val trackDuration = track?.durationSeconds ?: 1
    val percentFraction = progress.toFloat() / trackDuration

    if (track == null) return

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                onClickLabel = "Ouvrir le lecteur",
                onClick = onClick
            )
            .testTag("mini_player"),
        colors = CardDefaults.cardColors(containerColor = SurfaceDarkHover),
        border = BorderStroke(1.dp, ForestGreen)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoverArtwork(preset = track!!.coverPreset, size = 44.dp, drawTribalRings = false)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        track!!.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = WarmCream,
                        modifier = Modifier.testTag("mini_player_title"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        track!!.artist,
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedCream),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Previous Button
                IconButton(onClick = { viewModel.previousTrack() }) {
                    Icon(imageVector = Icons.Default.SkipPrevious, contentDescription = "Précédent", tint = WarmCream)
                }

                // Play / Pause Button with responsive design ripple
                IconButton(
                    onClick = { viewModel.togglePlayPause() },
                    modifier = Modifier.testTag("mini_player_play_pause")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Jouer",
                        tint = LeafGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Next Button
                IconButton(onClick = { viewModel.nextTrack() }) {
                    Icon(imageVector = Icons.Default.SkipNext, contentDescription = "Suivant", tint = WarmCream)
                }
            }

            // Animated Linear progress bar at the bottom
            LinearProgressIndicator(
                progress = { percentFraction },
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = LeafGreen,
                trackColor = ForestGreen
            )
        }
    }
}
