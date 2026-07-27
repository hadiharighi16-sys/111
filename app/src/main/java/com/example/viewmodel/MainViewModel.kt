package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioProfile
import com.example.audio.AudioPlayerManager
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.Song
import com.example.data.repository.MusicRepository
import com.example.ui.theme.AlbumArtColors
import com.example.ui.theme.DynamicThemeHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository = MusicRepository(application)
    val preferencesRepository = UserPreferencesRepository(application)
    val playerManager = AudioPlayerManager.getInstance(application)

    // Combine player's currentSong with repository.allSongs to guarantee instant isFavorite state updates
    val currentSong: StateFlow<Song?> = combine(
        playerManager.currentSong,
        repository.allSongs
    ) { current, all ->
        if (current == null) null
        else all.find { it.id == current.id } ?: current
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isPlaying: StateFlow<Boolean> = playerManager.isPlaying
    val currentPositionMs: StateFlow<Long> = playerManager.currentPositionMs
    val durationMs: StateFlow<Long> = playerManager.durationMs
    val queue: StateFlow<List<Song>> = playerManager.queue
    val repeatMode: StateFlow<Int> = playerManager.repeatMode
    val isShuffleEnabled: StateFlow<Boolean> = playerManager.isShuffleEnabled
    val playbackSpeed: StateFlow<Float> = playerManager.playbackSpeed
    val audioAmplitude: StateFlow<Float> = playerManager.audioAmplitude
    val sleepTimerRemainingMs: StateFlow<Long> = playerManager.sleepTimerRemainingMs

    val isAiMixPlaying: StateFlow<Boolean> = playerManager.isAiMixPlaying
    val activeAudioProfile: StateFlow<AudioProfile?> = playerManager.activeAudioProfile
    val currentRemixMode: StateFlow<String> = playerManager.currentRemixMode
    val isBassBoostEnabled: StateFlow<Boolean> = playerManager.isBassBoostEnabled

    private val geminiAnalyzer = com.example.ai.GeminiMusicAnalyzer()
    private val _geminiAnalysisText = MutableStateFlow<String>("")
    val geminiAnalysisText: StateFlow<String> = _geminiAnalysisText.asStateFlow()

    private val _isAnalyzingSong = MutableStateFlow(false)
    val isAnalyzingSong: StateFlow<Boolean> = _isAnalyzingSong.asStateFlow()

    val themeMode: StateFlow<String> = preferencesRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "DARK")

    val dynamicThemeEnabled: StateFlow<Boolean> = preferencesRepository.dynamicThemeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val appLanguage: StateFlow<String> = preferencesRepository.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "en")

    private val _dynamicColors = MutableStateFlow(AlbumArtColors())
    val dynamicColors: StateFlow<AlbumArtColors> = _dynamicColors.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    init {
        observeCurrentSongColors()
    }

    fun scanMusic() {
        viewModelScope.launch {
            _isScanning.value = true
            try {
                repository.scanLocalMusic()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isScanning.value = false
            }
        }
    }

    private fun observeCurrentSongColors() {
        viewModelScope.launch {
            currentSong.collect { song ->
                if (song != null) {
                    repository.recordSongPlayed(song.id)
                    val colors = DynamicThemeHelper.extractColorsFromUri(
                        getApplication(),
                        song.albumArtUri
                    )
                    _dynamicColors.value = colors
                }
            }
        }
    }

    fun playSong(song: Song, playlist: List<Song> = listOf(song), isAiMix: Boolean = false) {
        val index = playlist.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        playerManager.playSongs(playlist, index, isAiMix)
    }

    fun playPause() = playerManager.playPause()
    fun next() = playerManager.next()
    fun previous() = playerManager.previous()
    fun seekTo(positionMs: Long) = playerManager.seekTo(positionMs)
    fun toggleRepeat() = playerManager.toggleRepeat()
    fun toggleSmartShuffle() = playerManager.toggleSmartShuffle()
    fun setSpeed(speed: Float) = playerManager.setPlaybackSpeed(speed)
    fun setSleepTimer(minutes: Int) = playerManager.startSleepTimer(minutes)
    fun toggleBassBoost() = playerManager.toggleBassBoost()
    fun applyAiRemix(mode: String) = playerManager.applyAiRemix(mode)

    fun requestGeminiSongAnalysis(language: String) {
        val song = currentSong.value ?: return
        viewModelScope.launch {
            _isAnalyzingSong.value = true
            _geminiAnalysisText.value = ""
            try {
                val result = geminiAnalyzer.analyzeSongWithGemini(song, language)
                _geminiAnalysisText.value = result
            } catch (t: Throwable) {
                t.printStackTrace()
                _geminiAnalysisText.value = "Analysis unavailable"
            } finally {
                _isAnalyzingSong.value = false
            }
        }
    }

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            repository.toggleFavorite(song.id, !song.isFavorite)
        }
    }

    fun deleteSong(song: Song) {
        viewModelScope.launch {
            repository.deleteSong(getApplication(), song)
        }
    }

    fun setAppLanguage(lang: String) {
        viewModelScope.launch {
            preferencesRepository.setAppLanguage(lang)
        }
    }

    fun saveCurrentAudioProfile(profile: AudioProfile) {
        val song = currentSong.value ?: return
        playerManager.saveCurrentProfileForSong(song.id, profile)
    }
}
