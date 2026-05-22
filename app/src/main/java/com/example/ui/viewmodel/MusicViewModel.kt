package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.MusicRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MusicRepository

    // Native flows from Database
    val allTracks: StateFlow<List<Track>>
    val favoriteTracks: StateFlow<List<Track>>
    val allPlaylists: StateFlow<List<Playlist>>
    val artistProfile: StateFlow<ArtistProfile?>
    val dailyStats: StateFlow<List<ArtistDailyStat>>

    // UI Navigation State
    private val _isArtistMode = MutableStateFlow(false)
    val isArtistMode = _isArtistMode.asStateFlow()

    private val _listenerTab = MutableStateFlow("Accueil") // "Accueil", "Favoris", "Playlists"
    val listenerTab = _listenerTab.asStateFlow()

    private val _selectedPlaylist = MutableStateFlow<Playlist?>(null)
    val selectedPlaylist = _selectedPlaylist.asStateFlow()

    val playlistTracks = _selectedPlaylist.flatMapLatest { playlist ->
        if (playlist != null) {
            repository.getTracksForPlaylist(playlist.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Media Player State
    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _currentProgress = MutableStateFlow(0) // in seconds
    val currentProgress = _currentProgress.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    val isShuffle = _isShuffle.asStateFlow()

    private val _isRepeat = MutableStateFlow(false)
    val isRepeat = _isRepeat.asStateFlow()

    // Active playlist queues for next/back navigation
    private var activeQueue = listOf<Track>()

    // Simulated Progress Job & Equalizer Wave State
    private var playbackProgressJob: Job? = null
    
    private val _equalizerBars = MutableStateFlow(List(12) { 0.1f })
    val equalizerBars = _equalizerBars.asStateFlow()
    private var equalizerJob: Job? = null

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MusicRepository(database.musicDao())

        // Collect database flows
        allTracks = repository.allTracks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        favoriteTracks = repository.favoriteTracks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allPlaylists = repository.allPlaylists.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        artistProfile = repository.artistProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        dailyStats = repository.dailyStats.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Populate database with mock entries if fresh
        viewModelScope.launch {
            repository.checkAndPopulateDefaults()
            // Set default active queue once data is ready
            allTracks.collectLatest { tracks ->
                if (tracks.isNotEmpty() && activeQueue.isEmpty()) {
                    activeQueue = tracks
                }
            }
        }

        // Start playback simulation
        observePlaybackChanges()
    }

    // Toggle Modes (Listener vs Creator)
    fun setArtistMode(enabled: Boolean) {
        _isArtistMode.value = enabled
    }

    fun setListenerTab(tab: String) {
        _listenerTab.value = tab
        _selectedPlaylist.value = null // clear detail
    }

    fun selectPlaylist(playlist: Playlist?) {
        _selectedPlaylist.value = playlist
    }

    // Media Player Commands
    fun playTrack(track: Track, queue: List<Track> = allTracks.value) {
        viewModelScope.launch {
            _currentTrack.value = track
            activeQueue = queue.ifEmpty { allTracks.value }
            _currentProgress.value = 0
            _isPlaying.value = true

            // Increment streams count inside room DB
            val updated = track.copy(streams = track.streams + 1)
            repository.addTrack(updated)
        }
    }

    fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
    }

    fun seekTo(seconds: Int) {
        _currentProgress.value = seconds.coerceIn(0, _currentTrack.value?.durationSeconds ?: 1)
    }

    fun nextTrack() {
        val queue = activeQueue.ifEmpty { allTracks.value }
        if (queue.isEmpty()) return
        
        val current = _currentTrack.value
        val currentIndex = queue.indexOfFirst { it.id == current?.id }

        val nextIndex = when {
            _isShuffle.value -> (0 until queue.size).random()
            currentIndex != -1 && currentIndex < queue.size - 1 -> currentIndex + 1
            else -> 0 // wrap around
        }
        
        playTrack(queue[nextIndex], queue)
    }

    fun previousTrack() {
        val queue = activeQueue.ifEmpty { allTracks.value }
        if (queue.isEmpty()) return

        val current = _currentTrack.value
        val currentIndex = queue.indexOfFirst { it.id == current?.id }

        val prevIndex = when {
            currentIndex > 0 -> currentIndex - 1
            else -> queue.size - 1 // wrap to end
        }

        playTrack(queue[prevIndex], queue)
    }

    fun toggleShuffle() {
        _isShuffle.value = !_isShuffle.value
    }

    fun toggleRepeat() {
        _isRepeat.value = !_isRepeat.value
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch {
            repository.toggleFavorite(track.id)
            // Synchronize playing track local state
            if (_currentTrack.value?.id == track.id) {
                _currentTrack.value = _currentTrack.value?.copy(isFavorite = !track.isFavorite)
            }
        }
    }

    // Custom music controls
    fun createCustomPlaylist(name: String, description: String) {
        viewModelScope.launch {
            repository.createPlaylist(name, description, isCustom = true)
        }
    }

    fun deleteCustomPlaylist(playlistId: Int) {
        viewModelScope.launch {
            if (_selectedPlaylist.value?.id == playlistId) {
                _selectedPlaylist.value = null
            }
            repository.deletePlaylist(playlistId)
        }
    }

    fun addTrackToPlaylist(playlistId: Int, track: Track) {
        viewModelScope.launch {
            repository.addTrackToPlaylist(playlistId, track.id)
        }
    }

    fun removeTrackFromPlaylist(playlistId: Int, track: Track) {
        viewModelScope.launch {
            repository.removeTrackFromPlaylist(playlistId, track.id)
        }
    }

    // Creator Suite Actions: Upload New Track & Refresh UI
    fun artistUploadTrack(title: String, artist: String, genre: String, durationSeconds: Int, coverPreset: String) {
        viewModelScope.launch {
            repository.addNewTrack(title, artist, genre, durationSeconds, coverPreset)
            
            // Increment total streams and listeners in profile
            val oldProfile = artistProfile.value ?: return@launch
            val updatedProfile = oldProfile.copy(
                totalStreams = oldProfile.totalStreams + 10,
                followers = oldProfile.followers + 10,
                balance = oldProfile.balance + 35.80
            )
            repository.updateArtistProfile(updatedProfile)
        }
    }

    // Simulated playback progress incrementer & Equalizer visual ticks
    private fun observePlaybackChanges() {
        viewModelScope.launch {
            _isPlaying.collectLatest { playing ->
                playbackProgressJob?.cancel()
                equalizerJob?.cancel()

                if (playing) {
                    // Progress timer increments once a second
                    playbackProgressJob = viewModelScope.launch {
                        while (true) {
                            delay(1000)
                            val track = _currentTrack.value
                            val current = _currentProgress.value
                            if (track != null) {
                                if (current < track.durationSeconds) {
                                    _currentProgress.value = current + 1
                                } else {
                                    // Track finished
                                    if (_isRepeat.value) {
                                        _currentProgress.value = 0
                                    } else {
                                        nextTrack()
                                    }
                                }
                            }
                        }
                    }

                    // Equalizer wave state ticks faster for visual fidelity
                    equalizerJob = viewModelScope.launch {
                        while (true) {
                            delay(100)
                            _equalizerBars.value = List(12) { 0.2f + kotlin.random.Random.nextFloat() * 0.8f }
                        }
                    }
                } else {
                    // Flatten Equalizer waves when paused
                    _equalizerBars.value = List(12) { 0.15f }
                }
            }
        }
    }
}
