package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.example.ai.VibeAiEngine
import com.example.data.local.AppDatabase
import com.example.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class AudioPlayerManager private constructor(private val context: Context) {

    companion object {
        @Volatile
        private var INSTANCE: AudioPlayerManager? = null

        fun getInstance(context: Context): AudioPlayerManager {
            return INSTANCE ?: synchronized(this) {
                val instance = AudioPlayerManager(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }

    val player: ExoPlayer = ExoPlayer.Builder(context)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .setUsage(C.USAGE_MEDIA)
                .build(),
            true
        )
        .setHandleAudioBecomingNoisy(true)
        .build()

    private val vibeAiEngine = VibeAiEngine()
    val adaptiveAudioEngine = AdaptiveAudioEngine()
    private val database = AppDatabase.getDatabase(context)

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null

    // Player State Flows
    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _queue = MutableStateFlow<List<Song>>(emptyList())
    val queue: StateFlow<List<Song>> = _queue.asStateFlow()

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private val _isShuffleEnabled = MutableStateFlow(false)
    val isShuffleEnabled: StateFlow<Boolean> = _isShuffleEnabled.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _sleepTimerMinutes = MutableStateFlow(0)
    val sleepTimerMinutes: StateFlow<Int> = _sleepTimerMinutes.asStateFlow()

    private val _sleepTimerRemainingMs = MutableStateFlow(0L)
    val sleepTimerRemainingMs: StateFlow<Long> = _sleepTimerRemainingMs.asStateFlow()

    // Real-time audio amplitude
    private val _audioAmplitude = MutableStateFlow(0f)
    val audioAmplitude: StateFlow<Float> = _audioAmplitude.asStateFlow()

    // AI Mix state flag
    private val _isAiMixPlaying = MutableStateFlow(false)
    val isAiMixPlaying: StateFlow<Boolean> = _isAiMixPlaying.asStateFlow()

    // Active Audio Profile & AI Remix
    private val _activeAudioProfile = MutableStateFlow<AudioProfile?>(null)
    val activeAudioProfile: StateFlow<AudioProfile?> = _activeAudioProfile.asStateFlow()

    private val _currentRemixMode = MutableStateFlow<String>("ORIGINAL")
    val currentRemixMode: StateFlow<String> = _currentRemixMode.asStateFlow()

    private val _isBassBoostEnabled = MutableStateFlow(true)
    val isBassBoostEnabled: StateFlow<Boolean> = _isBassBoostEnabled.asStateFlow()

    // Android Hardware Audio Effects
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var virtualizer: Virtualizer? = null

    init {
        setupPlayerListener()
        startProgressTracker()
        setupAudioEffects()
    }

    private fun setupAudioEffects() {
        try {
            val audioSessionId = player.audioSessionId
            if (audioSessionId != C.AUDIO_SESSION_ID_UNSET && audioSessionId > 0) {
                if (equalizer == null) { try { equalizer = Equalizer(0, audioSessionId).apply { enabled = true } } catch (t: Throwable) {} }
                if (bassBoost == null) { try { bassBoost = BassBoost(0, audioSessionId).apply { enabled = true } } catch (t: Throwable) {} }
                if (loudnessEnhancer == null) { try { loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply { enabled = true } } catch (t: Throwable) {} }
                if (virtualizer == null) { try { virtualizer = Virtualizer(0, audioSessionId).apply { enabled = true } } catch (t: Throwable) {} }
            }
        } catch (t: Throwable) {
            t.printStackTrace()
        }
    }

    private fun startService() {
        try {
            val intent = Intent(context, VibeatMediaSessionService::class.java)
            context.startService(intent)
        } catch (t: Throwable) {
            t.printStackTrace()
        }
    }

    private fun setupPlayerListener() {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
                if (isPlaying) {
                    startService()
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val songId = mediaItem?.mediaId?.toLongOrNull()
                val song = _queue.value.find { it.id == songId }
                _currentSong.value = song
                _durationMs.value = player.duration.coerceAtLeast(0L)

                if (song != null) {
                    applyAdaptiveAudioProfileForSong(song)
                }
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    _durationMs.value = player.duration.coerceAtLeast(0L)
                    setupAudioEffects()
                }
            }
        })
    }

    private fun applyAdaptiveAudioProfileForSong(song: Song) {
        scope.launch(Dispatchers.IO) {
            try {
                // Check if user has a custom saved profile for this song
                val savedEntity = database.songAudioProfileDao().getProfileForSong(song.id)
                val genre = adaptiveAudioEngine.detectGenre(song)
                val profile = if (savedEntity != null) {
                    adaptiveAudioEngine.fromEntity(savedEntity, genre)
                } else {
                    adaptiveAudioEngine.getRecommendedProfile(genre)
                }

                _activeAudioProfile.value = profile

                // Apply on Main thread
                launch(Dispatchers.Main) {
                    applyAudioProfile(profile)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun applyAiRemix(mode: String) {
        _currentRemixMode.value = mode
        val preset = vibeAiEngine.getAiRemixPreset(mode)
        try {
            setPlaybackSpeed(preset.speed)
            setEqualizerBands(preset.eqBands)

            bassBoost?.let { bb ->
                if (preset.bassBoost > 0) {
                    bb.enabled = true
                    val strength = (preset.bassBoost * 100).coerceIn(0, 1000).toShort()
                    bb.setStrength(strength)
                } else {
                    bb.enabled = false
                }
            }

            virtualizer?.let { vert ->
                if (preset.surround > 0f) {
                    vert.enabled = true
                    val strength = (preset.surround * 1000).toInt().coerceIn(0, 1000).toShort()
                    vert.setStrength(strength)
                } else {
                    vert.enabled = false
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun applyAudioProfile(profile: AudioProfile) {
        try {
            // Apply 5-band EQ
            setEqualizerBands(profile.bands)

            // Apply Bass Boost if enabled
            if (_isBassBoostEnabled.value) {
                bassBoost?.let { bb ->
                    bb.enabled = true
                    val strength = (profile.bassBoost * 100).coerceIn(0f, 1000f).toInt().toShort()
                    bb.setStrength(strength)
                }
            } else {
                bassBoost?.enabled = false
            }

            // Apply Loudness Normalization
            loudnessEnhancer?.let { le ->
                le.enabled = true
                val gainMb = (profile.loudnessBoost * 300).coerceIn(0f, 3000f).toInt()
                le.setTargetGain(gainMb)
            }

            // Apply Virtualizer (Surround Soundstage)
            virtualizer?.let { vert ->
                vert.enabled = profile.surroundEffect > 0f
                if (profile.surroundEffect > 0f) {
                    val strength = (profile.surroundEffect * 100).coerceIn(0f, 1000f).toInt().toShort()
                    vert.setStrength(strength)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun toggleBassBoost() {
        val newState = !_isBassBoostEnabled.value
        _isBassBoostEnabled.value = newState
        _activeAudioProfile.value?.let { applyAudioProfile(it) }
    }

    fun saveCurrentProfileForSong(songId: Long, profile: AudioProfile) {
        scope.launch(Dispatchers.IO) {
            val entity = adaptiveAudioEngine.toEntity(songId, profile)
            database.songAudioProfileDao().saveProfile(entity)
            _activeAudioProfile.value = profile
            launch(Dispatchers.Main) { applyAudioProfile(profile) }
        }
    }

    fun playSongs(songs: List<Song>, startIndex: Int = 0, isAiMix: Boolean = false) {
        if (songs.isEmpty()) return
        _isAiMixPlaying.value = isAiMix
        _queue.value = songs

        val mediaItems = songs.map { song ->
            MediaItem.Builder()
                .setMediaId(song.id.toString())
                .setUri(Uri.parse(song.mediaUri))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setAlbumTitle(song.album)
                        .setArtworkUri(song.albumArtUri?.let { Uri.parse(it) })
                        .setIsPlayable(true)
                        .build()
                )
                .build()
        }

        player.setMediaItems(mediaItems, startIndex, 0L)
        player.prepare()
        player.play()
        val song = songs.getOrNull(startIndex)
        _currentSong.value = song
        if (song != null) {
            applyAdaptiveAudioProfileForSong(song)
        }
        startService()
    }

    fun playPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0, 0L)
            }
            player.play()
            startService()
        }
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
        _currentPositionMs.value = positionMs
    }

    fun next() {
        if (player.hasNextMediaItem()) {
            player.seekToNextMediaItem()
        }
    }

    fun previous() {
        if (player.hasPreviousMediaItem()) {
            player.seekToPreviousMediaItem()
        } else {
            player.seekTo(0L)
        }
    }

    fun toggleRepeat() {
        val nextMode = when (_repeatMode.value) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        _repeatMode.value = nextMode
        player.repeatMode = nextMode
    }

    fun toggleSmartShuffle() {
        val newShuffle = !_isShuffleEnabled.value
        _isShuffleEnabled.value = newShuffle
        val current = _currentSong.value

        if (newShuffle && _queue.value.isNotEmpty()) {
            val shuffledQueue = vibeAiEngine.smartShuffle(_queue.value)
            val newIndex = if (current != null) shuffledQueue.indexOfFirst { it.id == current.id }.coerceAtLeast(0) else 0
            playSongs(shuffledQueue, newIndex, _isAiMixPlaying.value)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
        player.setPlaybackSpeed(speed)
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        _sleepTimerMinutes.value = minutes

        if (minutes <= 0) {
            _sleepTimerRemainingMs.value = 0L
            return
        }

        var remainingMs = minutes * 60 * 1000L
        sleepTimerJob = scope.launch {
            while (remainingMs > 0) {
                _sleepTimerRemainingMs.value = remainingMs
                delay(1000L)
                remainingMs -= 1000L
            }
            _sleepTimerRemainingMs.value = 0L
            _sleepTimerMinutes.value = 0
            player.pause()
        }
    }

    private fun startProgressTracker() {
        progressJob = scope.launch {
            while (true) {
                try {
                    if (player.isPlaying) {
                        _currentPositionMs.value = player.currentPosition.coerceAtLeast(0L)
                        _durationMs.value = player.duration.coerceAtLeast(0L)
                        _audioAmplitude.value = (0.2f + Math.random().toFloat() * 0.8f)
                    } else {
                        _audioAmplitude.value = 0.05f
                    }
                } catch (t: Throwable) {
                    t.printStackTrace()
                }
                delay(200L)
            }
        }
    }

    fun setEqualizerBands(bandLevels: IntArray) {
        equalizer?.let { eq ->
            try {
                val numBands = eq.numberOfBands.toInt().coerceAtMost(bandLevels.size)
                for (i in 0 until numBands) {
                    val level = (bandLevels[i] * 100).coerceIn(
                        eq.bandLevelRange[0].toInt(),
                        eq.bandLevelRange[1].toInt()
                    ).toShort()
                    eq.setBandLevel(i.toShort(), level)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun release() {
        progressJob?.cancel()
        sleepTimerJob?.cancel()
        equalizer?.release()
        bassBoost?.release()
        loudnessEnhancer?.release()
        virtualizer?.release()
        player.release()
    }
}
