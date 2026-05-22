package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracks")
data class Track(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val artist: String,
    val genre: String,
    val durationSeconds: Int,
    val coverPreset: String, // String ID for drawing standard gradients or loading URLs
    val streams: Int = 0,
    val likes: Int = 0,
    val isFavorite: Boolean = false,
    val isUploadedTrack: Boolean = false
) {
    // Helper to format duration like "03:45"
    fun formatDuration(): String {
        val minutes = durationSeconds / 60
        val remainingSeconds = durationSeconds % 60
        return String.format("%02d:%02d", minutes, remainingSeconds)
    }
}

@Entity(tableName = "playlists")
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val isCustom: Boolean = false
)

@Entity(tableName = "playlist_track_cross_ref", primaryKeys = ["playlistId", "trackId"])
data class PlaylistTrackCrossRef(
    val playlistId: Int,
    val trackId: Int
)

@Entity(tableName = "artist_profile")
data class ArtistProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val genre: String,
    val bio: String,
    val followers: Int,
    val monthlyListeners: Int,
    val totalStreams: Int,
    val balance: Double
)

@Entity(tableName = "artist_daily_stats")
data class ArtistDailyStat(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: String, // "Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"
    val streamsCount: Int
)
