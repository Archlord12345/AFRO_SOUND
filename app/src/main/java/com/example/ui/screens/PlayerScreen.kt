package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Track
import com.example.ui.theme.*
import com.example.ui.viewmodel.MusicViewModel

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    viewModel: MusicViewModel,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val progress by viewModel.currentProgress.collectAsState()
    val isShuffle by viewModel.isShuffle.collectAsState()
    val isRepeat by viewModel.isRepeat.collectAsState()
    val equalizerBars by viewModel.equalizerBars.collectAsState()

    if (track == null) return

    val totalDuration = track!!.durationSeconds
    val progressFraction = progress.toFloat() / totalDuration.coerceAtLeast(1)

    // Animated scale effect for a organic pulse when playing music!
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val currentScale = if (isPlaying) pulseScale else 1.0f

    // Highly qualitative background: a dark radial/linear gradient tinted by the cover's palette
    val backgroundBrush = remember(track!!.coverPreset) {
        val darkTint = when (track!!.coverPreset) {
            "orange_sunset" -> Color(0xFF2B1C05)
            "emerald_dream" -> Color(0xFF0C1D13)
            "royal_purple" -> Color(0xFF1E0A27)
            "sun_yellow" -> Color(0xFF251A02)
            "roots_brown" -> Color(0xFF1A1005)
            "fiery_red" -> Color(0xFF2C0707)
            else -> Color(0xFF0F1711)
        }
        Brush.verticalGradient(
            colors = listOf(darkTint, DarkBackground, Color.Black)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(24.dp)
            .testTag("full_player_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Collapse Arrow + Tag
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onCollapse,
                    modifier = Modifier.testTag("player_collapse_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Réduire",
                        tint = WarmCream,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "LECTURE EN COURS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold,
                        color = MutedCream
                    )
                )

                IconButton(onClick = { /* More choices */ }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = WarmCream
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Immersive large rotating/pulsing tribal artwork
            Box(
                modifier = Modifier
                    .scale(currentScale)
                    .size(280.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(2.dp, ForestGreen, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                CoverArtwork(preset = track!!.coverPreset, size = 280.dp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Track detailed titles
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = track!!.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp
                    ),
                    color = WarmCream,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("player_track_title")
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = track!!.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = LeafGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ForestGreen)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = track!!.genre,
                            style = MaterialTheme.typography.labelSmall.copy(color = GoldYellow)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Live Equalizer wave bars below info to reflect playing status
            EqualizerWaveform(
                bars = equalizerBars,
                modifier = Modifier
                    .height(32.dp)
                    .width(180.dp),
                barColor = if (isPlaying) LeafGreen else ForestGreen.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Seekbar with elapsed and total formatted values
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = progressFraction,
                    onValueChange = { fraction ->
                        val targetSecs = (fraction * totalDuration).toInt()
                        viewModel.seekTo(targetSecs)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = LeafGreen,
                        activeTrackColor = LeafGreen,
                        inactiveTrackColor = ForestGreen
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("player_progress_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTimer(progress),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedCream
                    )
                    Text(
                        text = formatTimer(totalDuration),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedCream
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Control panel: Shuffle, SkipPrev, Expand Play/Pause, SkipNext, Favorite
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shuffle Icon Toggle
                IconButton(
                    onClick = { viewModel.toggleShuffle() },
                    modifier = Modifier.testTag("player_shuffle_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = if (isShuffle) "Désactiver l'aléatoire" else "Activer l'aléatoire",
                        tint = if (isShuffle) LeafGreen else MutedCream
                    )
                }

                // Skip Previous
                IconButton(
                    onClick = { viewModel.previousTrack() },
                    modifier = Modifier.testTag("player_prev_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Précédent",
                        tint = WarmCream,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Center Play Pause Button
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(LeafGreen, SunsetOrange, GoldYellow)
                            )
                        )
                        .clickable(
                            onClickLabel = if (isPlaying) "Mettre en pause" else "Lancer la lecture",
                            onClick = { viewModel.togglePlayPause() }
                        )
                        .testTag("player_play_pause_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Mettre en pause" else "Lancer la lecture",
                            tint = LeafGreen,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Skip Next
                IconButton(
                    onClick = { viewModel.nextTrack() },
                    modifier = Modifier.testTag("player_next_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Suivant",
                        tint = WarmCream,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Repeat Icon Toggle
                IconButton(
                    onClick = { viewModel.toggleRepeat() },
                    modifier = Modifier.testTag("player_repeat_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Repeat,
                        contentDescription = if (isRepeat) "Désactiver la répétition" else "Activer la répétition",
                        tint = if (isRepeat) SunsetOrange else MutedCream
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Expandable authentic localized synchronized lyrics block
            LyricsCard(track = track!!)
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun LyricsCard(track: Track) {
    var expanded by remember { mutableStateOf(false) }

    val fullLyrics = remember(track.id) {
        val titleLow = track.title.lowercase()
        val genreLow = track.genre.lowercase()
        when {
            titleLow.contains("essence") -> """
                Oh, energy, energy (oh)
                You give me energy, energy...
                You say you need space, I'm giving you space,
                You want me to text, I'm texted you back.
                On est ensemble, de Lagos à Abidjan,
                L'amour est l'essence des racines.
            """.trimIndent()
            
            titleLow.contains("last") -> """
                E don cast, last last, na everybody go chop breakfast,
                Shayo, shayo, oh lord...
                I look around me, the savanna is gold,
                Amapiano and Afrobeats rhythm is bold.
                Tristesse envolée au son des tambours,
                Le cœur en harmonie, toujours.
            """.trimIndent()

            genreLow.contains("amapiano") -> """
                (Yebo, log drum kicks deep)
                Siyathandana, with the tribal logs,
                Deep bass in Jozi streets, lights in Soweto.
                La kora s'invite dans la log drum sud-africaine,
                Sona Kora résonne, brise les chaînes !
                Amapiano groove, d'Abidjan à Maputo.
            """.trimIndent()

            genreLow.contains("rumba") -> """
                Chérie okeyi, ba pépé ba feti...
                Douce mélodie du Congo majestueux.
                Deux pas à gauche, la guitare pleure d'amour,
                Kinshasa vibre au rythme de nos cœurs, toujours.
                L'amour est notre plus belle racine,
                L'Afrique s'éveille et se dessine.
            """.trimIndent()

            genreLow.contains("makossa") -> """
                Mama ko, mama sa, macossa !
                Soul Makossa souffle un vent de liberté.
                Du Cameroun au monde entier, le saxophone résonne,
                Les corps s'enflamment et les esprits pardonnent.
                Soul groove de légende sacrée,
                L'héritage d'Afrique préservé.
            """.trimIndent()

            else -> """
                (Rythmes authentiques d'Afrique)
                Sous le soleil d'or et le vent d'est,
                Nous chantons l'histoire de nos aïeux.
                Écoute la terre, ressens les battements de l'Afrique,
                Chaque note est un pont vers notre héritage.
                Écoute tes racines, ressens ce voyage.
            """.trimIndent()
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = if (expanded) "Réduire les paroles" else "Développer les paroles",
                onClick = { expanded = !expanded }
            ),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = BorderStroke(1.dp, ForestGreen)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.ChatBubble, contentDescription = null, tint = GoldYellow, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Paroles d'Afrique (Synchronisées)",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldYellow
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Réduire les paroles" else "Développer les paroles",
                    tint = MutedCream
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (expanded) fullLyrics else fullLyrics.lines().first() + "\n...",
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 22.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    textAlign = TextAlign.Center
                ),
                color = WarmCream,
                modifier = Modifier.fillMaxWidth()
            )

            if (!expanded) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "TAPEZ POUR EXPANDRE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = LeafGreen
                )
            }
        }
    }
}

private fun formatTimer(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}
