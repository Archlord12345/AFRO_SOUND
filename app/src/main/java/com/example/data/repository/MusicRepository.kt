package com.example.data.repository

import com.example.data.local.MusicDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MusicRepository(private val musicDao: MusicDao) {

    val allTracks: Flow<List<Track>> = musicDao.getAllTracks()
    val favoriteTracks: Flow<List<Track>> = musicDao.getFavoriteTracks()
    val allPlaylists: Flow<List<Playlist>> = musicDao.getAllPlaylists()
    val artistProfile: Flow<ArtistProfile?> = musicDao.getArtistProfile()
    val dailyStats: Flow<List<ArtistDailyStat>> = musicDao.getDailyStats()

    fun getTracksForPlaylist(playlistId: Int): Flow<List<Track>> =
        musicDao.getTracksForPlaylist(playlistId)

    suspend fun getTrackById(id: Int): Track? = musicDao.getTrackById(id)

    suspend fun toggleFavorite(trackId: Int) = withContext(Dispatchers.IO) {
        val track = musicDao.getTrackById(trackId)
        if (track != null) {
            musicDao.updateTrack(track.copy(isFavorite = !track.isFavorite))
        }
    }

    suspend fun addNewTrack(title: String, artist: String, genre: String, durationSeconds: Int, coverPreset: String): Long = withContext(Dispatchers.IO) {
        val newTrack = Track(
            title = title,
            artist = artist,
            genre = genre,
            durationSeconds = durationSeconds,
            coverPreset = coverPreset,
            streams = 0,
            likes = 0,
            isFavorite = false,
            isUploadedTrack = true // Added as user-artist!
        )
        val trackId = musicDao.insertTrack(newTrack)

        // Automatically load into custom playlist if needed or update artist profile stats
        val profile = musicDao.getArtistProfile().firstOrNull()
        if (profile != null) {
            val updated = profile.copy(totalStreams = profile.totalStreams + 100) // Small boost for uploading
            musicDao.updateArtistProfile(updated)
        }

        trackId
    }

    suspend fun addTrack(track: Track): Long = withContext(Dispatchers.IO) {
        musicDao.insertTrack(track)
    }

    suspend fun createPlaylist(name: String, description: String, isCustom: Boolean = true): Long = withContext(Dispatchers.IO) {
        val newPlaylist = Playlist(name = name, description = description, isCustom = isCustom)
        musicDao.insertPlaylist(newPlaylist)
    }

    suspend fun addTrackToPlaylist(playlistId: Int, trackId: Int) = withContext(Dispatchers.IO) {
        musicDao.insertPlaylistTrack(PlaylistTrackCrossRef(playlistId, trackId))
    }

    suspend fun removeTrackFromPlaylist(playlistId: Int, trackId: Int) = withContext(Dispatchers.IO) {
        musicDao.deletePlaylistTrack(playlistId, trackId)
    }

    suspend fun deletePlaylist(playlistId: Int) = withContext(Dispatchers.IO) {
        musicDao.clearPlaylistTracks(playlistId)
        musicDao.deletePlaylistById(playlistId)
    }

    suspend fun updateArtistProfile(profile: ArtistProfile) = withContext(Dispatchers.IO) {
        musicDao.updateArtistProfile(profile)
    }

    // --- PRE-POPULATE LOGIC ---
    suspend fun checkAndPopulateDefaults() = withContext(Dispatchers.IO) {
        // 1. Check if database is already populated
        val existingTracks = musicDao.getAllTracks().firstOrNull()
        if (existingTracks.isNullOrEmpty()) {
            populateDefaultTracks()
            populateDefaultPlaylists()
            populateDefaultArtistProfile()
            populateDefaultStats()
        }
    }

    private suspend fun populateDefaultTracks() {
        val defaultTracks = listOf(
            Track(
                title = "Essence",
                artist = "Wizkid (feat. Tems)",
                genre = "Afrobeats",
                durationSeconds = 242,
                coverPreset = "orange_sunset",
                streams = 1245000,
                likes = 45900,
                isFavorite = false
            ),
            Track(
                title = "Last Last",
                artist = "Burna Boy",
                genre = "Afrobeats",
                durationSeconds = 172,
                coverPreset = "emerald_dream",
                streams = 2310000,
                likes = 95200,
                isFavorite = true // Make it favorited by default to show state
            ),
            Track(
                title = "Mnike",
                artist = "Tyler ICU",
                genre = "Amapiano",
                durationSeconds = 320,
                coverPreset = "royal_purple",
                streams = 892000,
                likes = 31000,
                isFavorite = false
            ),
            Track(
                title = "Asibe Happy",
                artist = "Kabza De Small & DJ Maphorisa",
                genre = "Amapiano",
                durationSeconds = 310,
                coverPreset = "sun_yellow",
                streams = 1105000,
                likes = 42000,
                isFavorite = false
            ),
            Track(
                title = "Soul Makossa",
                artist = "Manu Dibango",
                genre = "Classic Makossa",
                durationSeconds = 270,
                coverPreset = "roots_brown",
                streams = 425000,
                likes = 18000,
                isFavorite = true
            ),
            Track(
                title = "Bloqué",
                artist = "Fally Ipupa",
                genre = "Rumba Congolaise",
                durationSeconds = 215,
                coverPreset = "fiery_red",
                streams = 1540000,
                likes = 68000,
                isFavorite = false
            ),
            Track(
                title = "Dosabado",
                artist = "DJ Arafat",
                genre = "Coupé-Décalé",
                durationSeconds = 198,
                coverPreset = "deep_blue",
                streams = 540000,
                likes = 24000,
                isFavorite = false
            ),
            Track(
                title = "7 Seconds",
                artist = "Youssou N'Dour ft. Neneh Cherry",
                genre = "Mbalax",
                durationSeconds = 308,
                coverPreset = "ocean_breeze",
                streams = 680000,
                likes = 19000,
                isFavorite = false
            ),
            Track(
                title = "Pata Pata",
                artist = "Miriam Makeba",
                genre = "Afropop Classic",
                durationSeconds = 180,
                coverPreset = "tribal_gold",
                streams = 790000,
                likes = 34000,
                isFavorite = false
            ),
            Track(
                title = "Premier Gaou",
                artist = "Magic System",
                genre = "Zouglou",
                durationSeconds = 234,
                coverPreset = "forest_canopy",
                streams = 1420000,
                likes = 51000,
                isFavorite = false
            ),
            Track(
                title = "Jerusalema",
                artist = "Master KG ft. Nomcebo",
                genre = "Dance/Afropop",
                durationSeconds = 250,
                coverPreset = "sunset_bronze",
                streams = 4510000,
                likes = 230000,
                isFavorite = false
            )
        )

        defaultTracks.forEach { musicDao.insertTrack(it) }
    }

    private suspend fun populateDefaultPlaylists() {
        val defaultPlaylists = listOf(
            Playlist(name = "Coups de Cœur", description = "Vos titres préférés, écoutez vos racines.", isCustom = false),
            Playlist(name = "Découverte Moderne", description = "Le meilleur d'Afrobeats et de l'Amapiano moderne.", isCustom = false),
            Playlist(name = "Légendes d'Afrique", description = "Des disques d'or qui ont marqué l'histoire du continent.", isCustom = false)
        )

        defaultPlaylists.forEach { playlist ->
            val pId = musicDao.insertPlaylist(playlist).toInt()
            
            // Put some default songs in these playlists
            if (playlist.name == "Découverte Moderne") {
                musicDao.insertPlaylistTrack(PlaylistTrackCrossRef(pId, 1)) // Essence
                musicDao.insertPlaylistTrack(PlaylistTrackCrossRef(pId, 2)) // Last Last
                musicDao.insertPlaylistTrack(PlaylistTrackCrossRef(pId, 3)) // Mnike
                musicDao.insertPlaylistTrack(PlaylistTrackCrossRef(pId, 4)) // Asibe Happy
            } else if (playlist.name == "Légendes d'Afrique") {
                musicDao.insertPlaylistTrack(PlaylistTrackCrossRef(pId, 5)) // Soul Makossa
                musicDao.insertPlaylistTrack(PlaylistTrackCrossRef(pId, 8)) // 7 Seconds
                musicDao.insertPlaylistTrack(PlaylistTrackCrossRef(pId, 9)) // Pata Pata
                musicDao.insertPlaylistTrack(PlaylistTrackCrossRef(pId, 10)) // Premier Gaou
            }
        }
    }

    private suspend fun populateDefaultArtistProfile() {
        val sampleProfile = ArtistProfile(
            id = 1,
            name = "Sona Kora",
            genre = "Kora Afrobeat & Amapiano",
            bio = "Pionnier de la Kora électrique et des rythmes Amapiano de Johannesburg. Basé entre Dakar et Soweto, Sona fusionne l'héritage ancestral d'Afrique de l'Ouest aux basses percutantes urbaines.",
            followers = 28400,
            monthlyListeners = 145000,
            totalStreams = 4280000,
            balance = 1489.20
        )
        musicDao.insertArtistProfile(sampleProfile)
    }

    private suspend fun populateDefaultStats() {
        val statsList = listOf(
            ArtistDailyStat(dayOfWeek = "Lun", streamsCount = 12000),
            ArtistDailyStat(dayOfWeek = "Mar", streamsCount = 14500),
            ArtistDailyStat(dayOfWeek = "Mer", streamsCount = 13900),
            ArtistDailyStat(dayOfWeek = "Jeu", streamsCount = 17800),
            ArtistDailyStat(dayOfWeek = "Ven", streamsCount = 19100),
            ArtistDailyStat(dayOfWeek = "Sam", streamsCount = 26500),
            ArtistDailyStat(dayOfWeek = "Dim", streamsCount = 21200)
        )
        musicDao.resetDailyStats(statsList)
    }
}
