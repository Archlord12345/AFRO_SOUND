package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicDao {

    // --- TRACK QUERIES ---
    @Query("SELECT * FROM tracks ORDER BY id ASC")
    fun getAllTracks(): Flow<List<Track>>

    @Query("SELECT * FROM tracks WHERE isFavorite = 1 ORDER BY id DESC")
    fun getFavoriteTracks(): Flow<List<Track>>

    @Query("SELECT * FROM tracks WHERE genre = :genre")
    fun getTracksByGenre(genre: String): Flow<List<Track>>

    @Query("SELECT * FROM tracks WHERE id = :id")
    suspend fun getTrackById(id: Int): Track?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: Track): Long

    @Update
    suspend fun updateTrack(track: Track)

    @Delete
    suspend fun deleteTrack(track: Track)

    // --- PLAYLIST QUERIES ---
    @Query("SELECT * FROM playlists ORDER BY id DESC")
    fun getAllPlaylists(): Flow<List<Playlist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: Playlist): Long

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylistById(playlistId: Int)

    // --- PLAYLIST TRACK RELATIONS ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistTrack(crossRef: PlaylistTrackCrossRef)

    @Query("DELETE FROM playlist_track_cross_ref WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun deletePlaylistTrack(playlistId: Int, trackId: Int)

    @Query("DELETE FROM playlist_track_cross_ref WHERE playlistId = :playlistId")
    suspend fun clearPlaylistTracks(playlistId: Int)

    @Query("""
        SELECT tracks.* FROM tracks 
        INNER JOIN playlist_track_cross_ref ON tracks.id = playlist_track_cross_ref.trackId 
        WHERE playlist_track_cross_ref.playlistId = :playlistId
        ORDER BY tracks.id ASC
    """)
    fun getTracksForPlaylist(playlistId: Int): Flow<List<Track>>

    // --- ARTIST QUERIES ---
    @Query("SELECT * FROM artist_profile WHERE id = 1 LIMIT 1")
    fun getArtistProfile(): Flow<ArtistProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtistProfile(profile: ArtistProfile)

    @Update
    suspend fun updateArtistProfile(profile: ArtistProfile)

    // --- STATS QUERIES ---
    @Query("SELECT * FROM artist_daily_stats ORDER BY id ASC")
    fun getDailyStats(): Flow<List<ArtistDailyStat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyStat(stat: ArtistDailyStat)

    @Query("DELETE FROM artist_daily_stats")
    suspend fun clearDailyStats()

    @Transaction
    suspend fun resetDailyStats(stats: List<ArtistDailyStat>) {
        clearDailyStats()
        stats.forEach { insertDailyStat(it) }
    }
}
