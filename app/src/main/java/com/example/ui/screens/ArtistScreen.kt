package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.ArtistDailyStat
import com.example.data.model.ArtistProfile
import com.example.data.model.Track
import com.example.ui.theme.*
import com.example.ui.viewmodel.MusicViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistScreen(
    viewModel: MusicViewModel,
    modifier: Modifier = Modifier
) {
    val artistProfile by viewModel.artistProfile.collectAsState()
    val dailyStats by viewModel.dailyStats.collectAsState()
    val tracks by viewModel.allTracks.collectAsState()
    
    val artistTracks = remember(tracks) {
        // Show tracks uploaded by user, plus primary Sona Kora catalog
        tracks.filter { it.isUploadedTrack || it.artist.contains("Sona", ignoreCase = true) }
    }

    var showUploadDialog by remember { mutableStateOf(false) }
    var successNotification by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(successNotification) {
        if (successNotification != null) {
            kotlinx.coroutines.delay(3000)
            successNotification = null
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Audiotrack,
                            contentDescription = "Logo Studio Créateur",
                            tint = SunsetOrange,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            "Studio Créateur",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = WarmCream
                            )
                        )
                    }
                },
                actions = {
                    // Switch back to standard mode
                    Button(
                        onClick = { viewModel.setArtistMode(false) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LeafGreen,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("switch_to_listener_mode")
                    ) {
                        Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Mode Écoute",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Profil Artiste Info Card
                item {
                    artistProfile?.let { profile ->
                        ArtistBannerCard(profile = profile)
                    }
                }

                // Stats Dashboard Grid Card
                item {
                    artistProfile?.let { profile ->
                        StatsGrid(profile = profile)
                    }
                }

                // Live analytical chart
                item {
                    if (dailyStats.isNotEmpty()) {
                        AnalyticsChartCard(stats = dailyStats)
                    }
                }

                // Middle section dividing label
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Vos Morceaux publiés",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = WarmCream,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        Button(
                            onClick = { showUploadDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.Black),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("upload_track_button")
                        ) {
                            Icon(imageVector = Icons.Default.Publish, contentDescription = "Publish", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Publier", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }

                // Table matching tracks
                if (artistTracks.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Aucun morceau publié. Publiez votre premier titre maintenant !", color = MutedCream)
                            }
                        }
                    }
                } else {
                    items(artistTracks) { track ->
                        ArtistTrackRow(track = track)
                    }
                }

                // Breakdown section: Top listening hubs (Cities)
                item {
                    TopCitiesCard()
                }
            }

            // Slice out Toast-like success notification Banner
            successNotification?.let { msg ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LeafGreen),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(msg, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.Black))
                        }
                    }
                }
            }
        }
    }

    if (showUploadDialog) {
        UploadTrackDialog(
            onDismiss = { showUploadDialog = false },
            onUpload = { title, genre, duration, preset ->
                viewModel.artistUploadTrack(title, "Sona Kora", genre, duration, preset)
                showUploadDialog = false
                successNotification = "Morceau publié en ligne avec succès ! +10 abonnés acquis !"
            }
        )
    }
}

@Composable
fun ArtistBannerCard(profile: ArtistProfile) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, ForestGreen)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular artist avatar with beautiful local character representation
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(SunsetOrange, GoldYellow, ForestGreen)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = WarmCream
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        profile.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                    )
                    Text(
                        profile.genre,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = GoldYellow,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                profile.bio,
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedCream)
            )
        }
    }
}

@Composable
fun StatsGrid(profile: ArtistProfile) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatItem(
                title = "Flux Globaux",
                value = formatTotal(profile.totalStreams),
                growth = "+4.8%",
                icon = Icons.Default.PlayArrow,
                accentColor = PlaybackGreen,
                modifier = Modifier.weight(1f)
            )

            StatItem(
                title = "Auditeurs",
                value = formatTotal(profile.monthlyListeners),
                growth = "+12%",
                icon = Icons.Default.Group,
                accentColor = GoldYellow,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatItem(
                title = "Abonnés",
                value = formatTotal(profile.followers),
                growth = "+32% ce mois",
                icon = Icons.Default.RecordVoiceOver,
                accentColor = SunsetOrange,
                modifier = Modifier.weight(1f)
            )

            StatItem(
                title = "Solde Estimé",
                value = String.format("$%.2f", profile.balance),
                growth = "Royalties stables",
                icon = Icons.Default.MonetizationOn,
                accentColor = Color(0xFF4CAF50),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun formatTotal(value: Int): String {
    return when {
        value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f)
        value >= 1_000 -> String.format("%.1fk", value / 1_000f)
        else -> value.toString()
    }
}

@Composable
fun StatItem(
    title: String,
    value: String,
    growth: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, ForestGreen)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelSmall.copy(color = MutedCream))
                Icon(imageVector = icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(16.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = WarmCream
                )
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                growth,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            )
        }
    }
}

@Composable
fun AnalyticsChartCard(stats: List<ArtistDailyStat>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, ForestGreen)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Courbe des Écoutes Hebdomadaires",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = WarmCream,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Direct custom vector graph drawn on Canvas representing daily progress
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val paddingX = 40f
                val paddingY = 30f
                val chartWidth = size.width - (paddingX * 2)
                val chartHeight = size.height - (paddingY * 2)

                val maxStreams = stats.maxOfOrNull { it.streamsCount } ?: 30000
                val minStreams = stats.minOfOrNull { it.streamsCount } ?: 10000
                val delta = (maxStreams - minStreams).coerceAtLeast(1)

                // 1. Draw horizontal background lines
                val guideLinesCount = 3
                for (i in 0..guideLinesCount) {
                    val y = paddingY + (chartHeight * (i.toFloat() / guideLinesCount))
                    drawLine(
                        color = ForestGreen.copy(alpha = 0.3f),
                        start = Offset(paddingX, y),
                        end = Offset(size.width - paddingX, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // 2. Plot lines and points
                val points = stats.mapIndexed { idx, stat ->
                    val x = paddingX + (chartWidth * (idx.toFloat() / (stats.size - 1)))
                    // inverted y coordinates as 0 is top
                    val normY = (stat.streamsCount - minStreams).toFloat() / delta
                    val y = paddingY + chartHeight * (1f - normY)
                    Offset(x, y)
                }

                val chartPath = Path().apply {
                    if (points.isNotEmpty()) {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }
                }

                // Draw the line
                drawPath(
                    path = chartPath,
                    color = SunsetOrange,
                    style = Stroke(width = 3.dp.toPx())
                )

                // Draw dots and glow
                points.forEach { point ->
                    drawCircle(
                        color = GoldYellow,
                        radius = 4.dp.toPx(),
                        center = point
                    )
                }
            }

            // Labels at the bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                stats.forEach { stat ->
                    Text(
                        stat.dayOfWeek,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedCream,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ArtistTrackRow(track: Track) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ForestGreen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverArtwork(preset = track.coverPreset, size = 44.dp, drawTribalRings = false)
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
                    "Genre: ${track.genre}",
                    style = MaterialTheme.typography.bodySmall.copy(color = GoldYellow),
                    maxLines = 1
                )
            }

            VerticalDivider(modifier = Modifier.height(24.dp).padding(horizontal = 8.dp), color = ForestGreen)

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatTotal(track.streams),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = PlaybackGreen)
                )
                Text(
                    "Streams",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedCream
                )
            }
        }
    }
}

@Composable
fun TopCitiesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, ForestGreen)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Villes d'écoute principales",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = WarmCream,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val cities = listOf(
                Pair("Lagos, Nigéria", "36%"),
                Pair("Abidjan, Côte-d'Ivoire", "22%"),
                Pair("Kinshasa, Congo (RDC)", "18%"),
                Pair("Paris, France (Diaspora)", "14%"),
                Pair("Dakar, Sénégal", "10%")
            )

            cities.forEachIndexed { i, city ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${i + 1}. ",
                            style = MaterialTheme.typography.bodySmall.copy(color = GoldYellow, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            city.first,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmCream
                        )
                    }
                    Text(
                        city.second,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = SunsetOrange)
                    )
                }

                if (i < cities.size - 1) {
                    HorizontalDivider(color = ForestGreen.copy(alpha = 0.5f), thickness = 1.dp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadTrackDialog(
    onDismiss: () -> Unit,
    onUpload: (title: String, genre: String, duration: Int, preset: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Afrobeats") }
    var durationText by remember { mutableStateOf("180") }
    // Preset choice list
    var coverChoice by remember { mutableStateOf("orange_sunset") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.testTag("upload_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Poster votre Œuvre",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = SunsetOrange
                    )
                )

                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titre de la chanson") },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedContainerColor = ForestGreen,
                        unfocusedContainerColor = ForestGreen,
                        focusedIndicatorColor = SunsetOrange,
                        focusedLabelColor = SunsetOrange,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("upload_title_input")
                )

                // Select genre chips
                Column {
                    Text("Genre Musical:", style = MaterialTheme.typography.labelSmall, color = MutedCream)
                    Spacer(modifier = Modifier.height(4.dp))
                    val genres = listOf("Afrobeats", "Amapiano", "Rumba", "Makossa", "Zouglou", "Coupé-Décalé")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(genres) { gen ->
                            AfroChip(
                                text = gen,
                                selected = genre == gen,
                                onClick = { genre = gen },
                                selectedColor = SunsetOrange
                            )
                        }
                    }
                }

                TextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Durée (en secondes)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedContainerColor = ForestGreen,
                        unfocusedContainerColor = ForestGreen,
                        focusedIndicatorColor = SunsetOrange,
                        focusedLabelColor = SunsetOrange,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("upload_duration_input")
                )

                // Pick an original fabric pattern preset cover
                Column {
                    Text("Palette visuelle du disque:", style = MaterialTheme.typography.labelSmall, color = MutedCream)
                    Spacer(modifier = Modifier.height(4.dp))
                    val presets = listOf("orange_sunset", "emerald_dream", "royal_purple", "roots_brown", "fiery_red")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(presets) { choice ->
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(2.dp, if (coverChoice == choice) GoldYellow else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { coverChoice = choice }
                            ) {
                                CoverArtwork(preset = choice, size = 42.dp, drawTribalRings = false)
                            }
                        }
                    }
                }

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
                        onClick = {
                            val duration = durationText.toIntOrNull() ?: 180
                            if (title.isNotBlank()) {
                                onUpload(title, genre, duration, coverChoice)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("dialog_upload_confirm")
                    ) {
                        Text("Mettre en ligne", modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
            }
        }
    }
}
