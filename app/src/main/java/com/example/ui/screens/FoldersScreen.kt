package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.model.Folder
import com.example.data.model.Song
import com.example.ui.components.AddToPlaylistBottomSheet
import com.example.ui.components.SongListItem
import com.example.util.stringRes
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MixViewModel
import com.example.viewmodel.MusicViewModel

@Composable
fun FoldersScreen(
    mainViewModel: MainViewModel,
    musicViewModel: MusicViewModel,
    mixViewModel: MixViewModel = viewModel()
) {
    val folders by musicViewModel.folders.collectAsState()
    var selectedFolder by remember { mutableStateOf<Folder?>(null) }
    var playlistTargetSong by remember { mutableStateOf<Song?>(null) }
    val context = LocalContext.current

    AnimatedContent(
        targetState = selectedFolder,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "folders_navigation"
    ) { folder ->
        if (folder == null) {
            FolderGridScreen(
                folders = folders,
                onFolderSelect = { selectedFolder = it },
                onPlayFolder = { mainViewModel.playSong(it.songs.first(), it.songs) },
                onShuffleFolder = { mainViewModel.playSong(it.songs.shuffled().first(), it.songs.shuffled()) },
                onVibeMixFolder = { f ->
                    mixViewModel.mixSpecificSongs(f.name, f.songs) { mixed ->
                        if (mixed.isNotEmpty()) {
                            mainViewModel.playSong(mixed.first(), mixed, isAiMix = true)
                            Toast.makeText(context, "Playing VibeMix for ${f.name}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        } else {
            FolderDetailScreen(
                folder = folder,
                mainViewModel = mainViewModel,
                musicViewModel = musicViewModel,
                mixViewModel = mixViewModel,
                onBack = { selectedFolder = null },
                onAddToPlaylist = { playlistTargetSong = it }
            )
        }
    }

    if (playlistTargetSong != null) {
        AddToPlaylistBottomSheet(
            song = playlistTargetSong!!,
            musicViewModel = musicViewModel,
            onDismiss = { playlistTargetSong = null }
        )
    }
}

@Composable
private fun FolderGridScreen(
    folders: List<Folder>,
    onFolderSelect: (Folder) -> Unit,
    onPlayFolder: (Folder) -> Unit,
    onShuffleFolder: (Folder) -> Unit,
    onVibeMixFolder: (Folder) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredFolders = remember(folders, searchQuery) {
        if (searchQuery.isBlank()) folders
        else folders.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.path.contains(searchQuery, ignoreCase = true)
        }
    }

    val totalTracks = remember(folders) { folders.sumOf { it.songCount } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("folders_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "${stringRes("folders")} (${folders.size})",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ) {
                Text(
                    text = "$totalTracks آهنگ",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Folder Search Field
        androidx.compose.material3.OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("جستجوی پوشه...") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        )

        if (filteredFolders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringRes("no_songs_found"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredFolders) { folder ->
                    FolderRowItem(
                        folder = folder,
                        onClick = { onFolderSelect(folder) },
                        onPlay = { onPlayFolder(folder) },
                        onShuffle = { onShuffleFolder(folder) },
                        onVibeMix = { onVibeMixFolder(folder) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderRowItem(
    folder: Folder,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onVibeMix: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val totalDurationMs = folder.songs.sumOf { it.durationMs }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${folder.songCount} ${stringRes("all_songs")} • ${formatDuration(totalDurationMs)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringRes("vibemix") + " (Folder Mix)") },
                        leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        onClick = {
                            showMenu = false
                            onVibeMix()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringRes("play_all")) },
                        leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onPlay()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringRes("shuffle_all")) },
                        leadingIcon = { Icon(Icons.Default.Shuffle, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onShuffle()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderDetailScreen(
    folder: Folder,
    mainViewModel: MainViewModel,
    musicViewModel: MusicViewModel,
    mixViewModel: MixViewModel,
    onBack: () -> Unit,
    onAddToPlaylist: (Song) -> Unit
) {
    val totalDurationMs = folder.songs.sumOf { it.durationMs }
    val firstSong = folder.songs.firstOrNull()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("folder_detail_screen")
    ) {
        // Sleek Folder Header Surface
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        if (firstSong?.albumArtUri != null) {
                            AsyncImage(
                                model = firstSong.albumArtUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .size(40.dp)
                                    .align(Alignment.Center)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = folder.path,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${folder.songCount} Tracks • ${formatDuration(totalDurationMs)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // VibeMix Folder Button
                    Button(
                        onClick = {
                            mixViewModel.mixSpecificSongs(folder.name, folder.songs) { mixed ->
                                if (mixed.isNotEmpty()) {
                                    mainViewModel.playSong(mixed.first(), mixed, isAiMix = true)
                                    Toast.makeText(context, "Playing VibeMix for ${folder.name}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringRes("vibemix"))
                    }

                    Button(
                        onClick = {
                            if (folder.songs.isNotEmpty()) {
                                mainViewModel.playSong(folder.songs.first(), folder.songs)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringRes("play_all"))
                    }

                    OutlinedButton(
                        onClick = {
                            if (folder.songs.isNotEmpty()) {
                                mainViewModel.playSong(folder.songs.shuffled().first(), folder.songs.shuffled())
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Shuffle, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringRes("shuffle_all"))
                    }
                }
            }
        }

        // Folder Songs List
        LazyColumn(
            contentPadding = PaddingValues(bottom = 120.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(folder.songs) { song ->
                SongListItem(
                    song = song,
                    onClick = { mainViewModel.playSong(song, folder.songs) },
                    onToggleFavorite = { mainViewModel.toggleFavorite(song) },
                    onAddToPlaylist = { onAddToPlaylist(song) },
                    onDeleteSong = { mainViewModel.deleteSong(song) }
                )
            }
        }
    }
}

private fun formatDuration(durationMs: Long): String {
    val minutes = (durationMs / 1000) / 60
    return "$minutes mins"
}
