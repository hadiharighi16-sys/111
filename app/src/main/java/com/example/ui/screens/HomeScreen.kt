package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Song
import com.example.ui.components.AddToPlaylistBottomSheet
import com.example.ui.components.AlbumCard
import com.example.ui.components.SongListItem
import com.example.util.stringRes
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MusicViewModel

@Composable
fun HomeScreen(
    mainViewModel: MainViewModel,
    musicViewModel: MusicViewModel,
    onNavigateToMix: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToRecentlyPlayed: () -> Unit,
    onNavigateToMostPlayed: () -> Unit,
    onNavigateToFolders: () -> Unit
) {
    val allSongs by musicViewModel.allSongs.collectAsState()
    val recentlyPlayed by musicViewModel.recentlyPlayed.collectAsState()
    val albums by musicViewModel.albums.collectAsState()

    var playlistTargetSong by remember { mutableStateOf<Song?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("home_screen"),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            // Hero AI Banner with Moving Google-style Multi-color Gradient Border
            item {
                val infiniteTransition = rememberInfiniteTransition(label = "google_border")
                val shiftOffset by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 800f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(4000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "google_shift"
                )

                val googleColors = listOf(
                    Color(0xFF4285F4), // Google Blue
                    Color(0xFFEA4335), // Google Red
                    Color(0xFFFBBC05), // Google Yellow
                    Color(0xFF34A853), // Google Green
                    Color(0xFF8E24AA), // Google Purple
                    Color(0xFF4285F4)  // Google Blue
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .drawWithContent {
                            drawContent()
                            drawOutline(
                                outline = RoundedCornerShape(24.dp).createOutline(size, layoutDirection, this),
                                brush = Brush.linearGradient(
                                    colors = googleColors,
                                    start = Offset(shiftOffset, shiftOffset),
                                    end = Offset(shiftOffset + size.width, shiftOffset + size.height),
                                    tileMode = androidx.compose.ui.graphics.TileMode.Repeated
                                ),
                                style = Stroke(width = 3.5.dp.toPx())
                            )
                        }
                        .clickable { onNavigateToMix() },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringRes("smart_dj_engine"),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringRes("vibe_ai_banner_desc"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onNavigateToMix,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringRes("create_mix"))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))

                        // AI Icon Square
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Music Mix",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Access Row
            item {
                Text(
                    text = stringRes("quick_access"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { QuickChip(stringRes("favorites"), Icons.Default.Favorite, onNavigateToFavorites) }
                    item { QuickChip(stringRes("recent"), Icons.Default.History, onNavigateToRecentlyPlayed) }
                    item { QuickChip(stringRes("top_played"), Icons.Default.Star, onNavigateToMostPlayed) }
                    item { QuickChip(stringRes("folders"), Icons.Default.Folder, onNavigateToFolders) }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Albums Carousel
            if (albums.isNotEmpty()) {
                item {
                    Text(
                        text = stringRes("albums"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(albums) { album ->
                            AlbumCard(
                                album = album,
                                onClick = { mainViewModel.playSong(album.songs.first(), album.songs) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Recently Played
            if (recentlyPlayed.isNotEmpty()) {
                item {
                    Text(
                        text = stringRes("recently_played"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(recentlyPlayed.take(5)) { song ->
                    SongListItem(
                        song = song,
                        onClick = { mainViewModel.playSong(song, recentlyPlayed) },
                        onToggleFavorite = { mainViewModel.toggleFavorite(song) },
                        onAddToPlaylist = { playlistTargetSong = song },
                        onDeleteSong = { mainViewModel.deleteSong(song) }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // All Local Music
            item {
                Text(
                    text = "${stringRes("all_songs")} (${allSongs.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            if (allSongs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringRes("no_songs_found"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(allSongs) { song ->
                    SongListItem(
                        song = song,
                        onClick = { mainViewModel.playSong(song, allSongs) },
                        onToggleFavorite = { mainViewModel.toggleFavorite(song) },
                        onAddToPlaylist = { playlistTargetSong = song },
                        onDeleteSong = { mainViewModel.deleteSong(song) }
                    )
                }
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
}

@Composable
private fun QuickChip(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
