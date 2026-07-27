package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GenreCard
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MusicViewModel

@Composable
fun GenresScreen(
    mainViewModel: MainViewModel,
    musicViewModel: MusicViewModel
) {
    val genres by musicViewModel.genres.collectAsState()
    val allSongs by musicViewModel.allSongs.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("genres_screen")
    ) {
        Text(
            text = "Genres (${genres.size})",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 120.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(genres) { genre ->
                GenreCard(
                    genre = genre,
                    onClick = {
                        val genreSongs = allSongs.filter { it.genre.equals(genre.name, ignoreCase = true) }
                        if (genreSongs.isNotEmpty()) mainViewModel.playSong(genreSongs.first(), genreSongs)
                    }
                )
            }
        }
    }
}
