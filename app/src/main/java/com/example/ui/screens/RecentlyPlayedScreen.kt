package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SongListItem
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MusicViewModel

@Composable
fun RecentlyPlayedScreen(
    mainViewModel: MainViewModel,
    musicViewModel: MusicViewModel
) {
    val recentlyPlayed by musicViewModel.recentlyPlayed.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("recently_played_screen")
    ) {
        Text(
            text = "Recently Played",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(bottom = 120.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(recentlyPlayed) { song ->
                SongListItem(
                    song = song,
                    onClick = { mainViewModel.playSong(song, recentlyPlayed) },
                    onToggleFavorite = { mainViewModel.toggleFavorite(song) },
                    onAddToPlaylist = {}
                )
            }
        }
    }
}
