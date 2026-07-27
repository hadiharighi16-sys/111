package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import kotlin.math.abs

@Composable
fun VibeatArtworkImage(
    artUri: String?,
    title: String,
    artist: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (!artUri.isInvalidArtUri()) {
        SubcomposeAsyncImage(
            model = artUri,
            contentDescription = "$title Artwork",
            contentScale = contentScale,
            modifier = modifier,
            error = {
                ArtworkPlaceholder(title = title, artist = artist, modifier = Modifier.fillMaxSize())
            },
            loading = {
                ArtworkPlaceholder(title = title, artist = artist, modifier = Modifier.fillMaxSize())
            }
        )
    } else {
        ArtworkPlaceholder(title = title, artist = artist, modifier = modifier)
    }
}

private fun String?.isInvalidArtUri(): Boolean = this.isNullOrEmpty() || this == "null" || this == "content://media/external/audio/albumart/-1"

@Composable
fun ArtworkPlaceholder(
    title: String,
    artist: String,
    modifier: Modifier = Modifier
) {
    val gradient = remember(title, artist) {
        getDeterministicGradient(title + artist)
    }

    Box(
        modifier = modifier
            .background(Brush.linearGradient(gradient))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(4.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.vibeat_logo_foreground_1785089076456),
                contentDescription = "Vibeat Logo",
                modifier = Modifier.size(36.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title.ifEmpty { "Vibeat Music" },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            if (artist.isNotEmpty()) {
                Text(
                    text = artist,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun getDeterministicGradient(seed: String): List<Color> {
    val hash = abs(seed.hashCode())
    val palettes = listOf(
        listOf(Color(0xFF3A1C71), Color(0xFFD76D77), Color(0xFFFFA07A)), // Sunset Purple
        listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)), // Deep Ocean
        listOf(Color(0xFF1F1C2C), Color(0xFF928DAB)),                     // Neon Dusk
        listOf(Color(0xFF24243E), Color(0xFF302B63), Color(0xFF0F0C20)), // Cyber Deep
        listOf(Color(0xFF141E30), Color(0xFF243B55)),                     // Indigo Blue
        listOf(Color(0xFF4A00E0), Color(0xFF8E2DE2)),                     // Radiant Violet
        listOf(Color(0xFF11998E), Color(0xFF38EF7D))                      // Emerald Glow
    )
    return palettes[hash % palettes.size]
}
