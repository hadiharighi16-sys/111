package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.VibeAiEngine
import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.Folder
import com.example.data.model.Genre
import com.example.data.model.Lyrics
import com.example.data.model.MusicDNA
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository(application)
    private val vibeAiEngine = VibeAiEngine()

    val allSongs: StateFlow<List<Song>> = repository.allSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteSongs: StateFlow<List<Song>> = repository.favoriteSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayed: StateFlow<List<Song>> = repository.recentlyPlayed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mostPlayed: StateFlow<List<Song>> = repository.mostPlayed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<Playlist>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search query & filtering
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Song>> = combine(allSongs, searchQuery) { songs, query ->
        if (query.trim().isEmpty()) songs
        else {
            val q = query.trim().lowercase()
            songs.filter {
                it.title.lowercase().contains(q) ||
                it.artist.lowercase().contains(q) ||
                it.album.lowercase().contains(q) ||
                it.genre.lowercase().contains(q)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Grouped Views
    val albums: StateFlow<List<Album>> = allSongs.map { songs ->
        val groupedMap = songs.groupBy { song ->
            val cleanAlbum = song.album.trim()
            if (cleanAlbum.isBlank() || cleanAlbum.equals("Unknown Album", ignoreCase = true) || cleanAlbum.equals("Unknown", ignoreCase = true)) {
                if (song.genre.isNotBlank() && !song.genre.equals("Unknown", ignoreCase = true)) {
                    "آلبوم ${song.genre} (VibeAI Mix)"
                } else if (song.artist.isNotBlank() && !song.artist.equals("Unknown Artist", ignoreCase = true)) {
                    "آلبوم اختصاصی ${song.artist}"
                } else {
                    "آهنگ‌های برگزیده Vibeat"
                }
            } else {
                cleanAlbum
            }
        }

        groupedMap.map { (albumName, albumSongs) ->
            val firstWithArt = albumSongs.firstOrNull { !it.albumArtUri.isNullOrBlank() } ?: albumSongs.firstOrNull()
            val artistName = if (albumSongs.map { it.artist }.distinct().size > 1) {
                "هنرمندان مختلف"
            } else {
                albumSongs.firstOrNull()?.artist ?: "VibeAI Collection"
            }

            Album(
                name = albumName,
                artist = artistName,
                albumArtUri = firstWithArt?.albumArtUri,
                songCount = albumSongs.size,
                songs = albumSongs
            )
        }.sortedByDescending { it.songCount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val artists: StateFlow<List<Artist>> = allSongs.map { songs ->
        songs.groupBy { it.artist }.map { (artistName, artistSongs) ->
            Artist(
                name = artistName,
                songCount = artistSongs.size,
                albumsCount = artistSongs.map { it.album }.distinct().size,
                songs = artistSongs
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val genres: StateFlow<List<Genre>> = allSongs.map { songs ->
        songs.groupBy { it.genre }.map { (genreName, genreSongs) ->
            Genre(
                name = genreName,
                songCount = genreSongs.size
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folders: StateFlow<List<Folder>> = allSongs.map { songs ->
        songs.groupBy { it.folderPath }.map { (path, folderSongs) ->
            Folder(
                name = path.substringAfterLast('/'),
                path = path,
                songCount = folderSongs.size,
                songs = folderSongs
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // VibeAI Stats & Hidden Gems
    val musicDna: StateFlow<MusicDNA> = allSongs.map { songs ->
        vibeAiEngine.computeMusicDna(songs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MusicDNA())

    val hiddenGems: StateFlow<List<Song>> = allSongs.map { songs ->
        vibeAiEngine.findHiddenGems(songs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun createPlaylist(name: String, songs: List<Song> = emptyList()) {
        viewModelScope.launch {
            val id = repository.createPlaylist(name)
            if (songs.isNotEmpty()) {
                repository.addSongsToPlaylist(id, songs.map { it.id })
            }
        }
    }

    fun addSongsToPlaylist(playlistId: Long, songs: List<Song>) {
        viewModelScope.launch {
            repository.addSongsToPlaylist(playlistId, songs.map { it.id })
        }
    }

    fun deleteSong(context: android.content.Context, song: Song) {
        viewModelScope.launch {
            repository.deleteSong(context, song)
        }
    }

    fun getSongsForPlaylist(playlistId: Long): Flow<List<Song>> {
        return repository.getSongsForPlaylist(playlistId)
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            repository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
        }
    }

    fun saveLyrics(songId: Long, plainText: String) {
        viewModelScope.launch {
            repository.saveLyrics(songId, plainText)
        }
    }
}
