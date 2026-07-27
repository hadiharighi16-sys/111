package com.example.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AlbumArtColors(
    val dominant: Color = ProLavenderPrimary,
    val darkMuted: Color = ProDarkBackground,
    val vibrant: Color = ProSecondary
)

object DynamicThemeHelper {

    suspend fun extractColorsFromUri(context: Context, uriString: String?): AlbumArtColors = withContext(Dispatchers.IO) {
        if (uriString.isNull_Blank()) return@withContext AlbumArtColors()

        try {
            val uri = Uri.parse(uriString)
            val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext AlbumArtColors()
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            if (bitmap != null) {
                return@withContext extractColorsFromBitmap(bitmap)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        AlbumArtColors()
    }

    fun extractColorsFromBitmap(bitmap: Bitmap): AlbumArtColors {
        val palette = Palette.from(bitmap).generate()

        val dominant = palette.getVibrantColor(palette.getDominantColor(0xFFD0BCFF.toInt()))
        val darkMuted = palette.getDarkMutedColor(palette.getDarkVibrantColor(0xFF1C1B1F.toInt()))
        val vibrant = palette.getLightVibrantColor(palette.getMutedColor(0xFFCCC7F5.toInt()))

        return AlbumArtColors(
            dominant = Color(dominant),
            darkMuted = Color(darkMuted),
            vibrant = Color(vibrant)
        )
    }

    private fun String?.isNull_Blank(): Boolean = this == null || this.trim().isEmpty()
}
