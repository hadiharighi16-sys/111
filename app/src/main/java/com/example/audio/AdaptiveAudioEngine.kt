package com.example.audio

import com.example.data.local.SongAudioProfileEntity
import com.example.data.model.Song
import java.util.Locale

enum class AudioGenre(val displayName: String) {
    POP("Pop"),
    ROCK("Rock"),
    HIP_HOP("Hip-Hop"),
    RAP("Rap"),
    ELECTRONIC("Electronic"),
    EDM("EDM"),
    DANCE("Dance"),
    JAZZ("Jazz"),
    CLASSICAL("Classical"),
    ACOUSTIC("Acoustic"),
    RNB("R&B"),
    METAL("Metal"),
    LO_FI("Lo-Fi"),
    PODCAST("Podcast"),
    UNKNOWN("Unknown")
}

data class AudioProfile(
    val genre: AudioGenre,
    val bands: IntArray, // 5-band EQ values (-10 to +10 dB)
    val bassBoost: Float, // 0.0 to 10.0
    val vocalEnhance: Float, // 0.0 to 10.0
    val surroundEffect: Float, // 0.0 to 10.0
    val loudnessBoost: Float, // 0.0 to 10.0
    val description: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as AudioProfile
        return genre == other.genre && bands.contentEquals(other.bands) && bassBoost == other.bassBoost
    }

    override fun hashCode(): Int {
        var result = genre.hashCode()
        result = 31 * result + bands.contentHashCode()
        result = 31 * result + bassBoost.hashCode()
        return result
    }
}

class AdaptiveAudioEngine {

    /**
     * Detects canonical audio genre using song metadata, title, artist, path, and audio attributes.
     */
    fun detectGenre(song: Song): AudioGenre {
        val rawGenre = song.genre.lowercase(Locale.ROOT)
        val title = song.title.lowercase(Locale.ROOT)
        val artist = song.artist.lowercase(Locale.ROOT)
        val album = song.album.lowercase(Locale.ROOT)
        val path = song.folderPath.lowercase(Locale.ROOT)
        val combined = "$rawGenre $title $artist $album $path"

        return when {
            combined.contains("podcast") || combined.contains("episode") || combined.contains("talk") || song.durationMs > 15 * 60 * 1000L -> AudioGenre.PODCAST
            combined.contains("lofi") || combined.contains("lo-fi") || combined.contains("chillhop") -> AudioGenre.LO_FI
            combined.contains("metal") || combined.contains("core") || combined.contains("thrash") -> AudioGenre.METAL
            combined.contains("rap") || combined.contains("trap") || combined.contains("cypher") -> AudioGenre.RAP
            combined.contains("hiphop") || combined.contains("hip-hop") || combined.contains("hip hop") -> AudioGenre.HIP_HOP
            combined.contains("edm") || combined.contains("dubstep") || combined.contains("trance") || combined.contains("techno") -> AudioGenre.EDM
            combined.contains("electronic") || combined.contains("synth") || combined.contains("electro") -> AudioGenre.ELECTRONIC
            combined.contains("dance") || combined.contains("house") || combined.contains("club") -> AudioGenre.DANCE
            combined.contains("rock") || combined.contains("punk") || combined.contains("alternative") || combined.contains("indie") -> AudioGenre.ROCK
            combined.contains("classical") || combined.contains("symphony") || combined.contains("orchestra") || combined.contains("piano") || combined.contains("violin") -> AudioGenre.CLASSICAL
            combined.contains("acoustic") || combined.contains("unplugged") || combined.contains("folk") -> AudioGenre.ACOUSTIC
            combined.contains("jazz") || combined.contains("blues") || combined.contains("sax") -> AudioGenre.JAZZ
            combined.contains("r&b") || combined.contains("rnb") || combined.contains("soul") -> AudioGenre.RNB
            combined.contains("pop") || combined.contains("hit") || combined.contains("top 40") -> AudioGenre.POP
            else -> AudioGenre.UNKNOWN
        }
    }

    /**
     * Recommends and returns an optimized audio profile based on the detected genre.
     */
    fun getRecommendedProfile(genre: AudioGenre): AudioProfile {
        return when (genre) {
            AudioGenre.RAP, AudioGenre.HIP_HOP -> AudioProfile(
                genre = genre,
                bands = intArrayOf(6, 4, 1, 2, 1),
                bassBoost = 7.5f,
                vocalEnhance = 5.0f,
                surroundEffect = 3.0f,
                loudnessBoost = 4.0f,
                description = "Stronger Bass, Clear Vocals, Moderate Treble"
            )
            AudioGenre.ROCK, AudioGenre.METAL -> AudioProfile(
                genre = genre,
                bands = intArrayOf(5, 3, -1, 4, 6),
                bassBoost = 5.0f,
                vocalEnhance = 4.0f,
                surroundEffect = 5.0f,
                loudnessBoost = 3.0f,
                description = "Enhanced Guitar, Balanced Bass, Wider Stereo"
            )
            AudioGenre.CLASSICAL -> AudioProfile(
                genre = genre,
                bands = intArrayOf(0, 0, 0, 0, 0),
                bassBoost = 0.0f,
                vocalEnhance = 2.0f,
                surroundEffect = 8.0f,
                loudnessBoost = 1.0f,
                description = "Flat Equalizer, Natural Dynamics, Wide Soundstage"
            )
            AudioGenre.ELECTRONIC, AudioGenre.EDM, AudioGenre.DANCE -> AudioProfile(
                genre = genre,
                bands = intArrayOf(7, 3, 0, 4, 6),
                bassBoost = 8.5f,
                vocalEnhance = 2.0f,
                surroundEffect = 6.0f,
                loudnessBoost = 5.0f,
                description = "Deep Bass, Bright High Frequencies, Powerful Punch"
            )
            AudioGenre.ACOUSTIC -> AudioProfile(
                genre = genre,
                bands = intArrayOf(3, 2, 1, 2, 3),
                bassBoost = 2.5f,
                vocalEnhance = 6.0f,
                surroundEffect = 4.0f,
                loudnessBoost = 2.0f,
                description = "Natural Midrange, Warm Sound, Soft Treble"
            )
            AudioGenre.RNB, AudioGenre.POP -> AudioProfile(
                genre = genre,
                bands = intArrayOf(4, 2, 0, 3, 4),
                bassBoost = 5.0f,
                vocalEnhance = 6.0f,
                surroundEffect = 4.0f,
                loudnessBoost = 3.0f,
                description = "Smooth Punch, Warm Vocal Presence & Crisp Highs"
            )
            AudioGenre.JAZZ -> AudioProfile(
                genre = genre,
                bands = intArrayOf(3, 1, 2, 2, 4),
                bassBoost = 3.0f,
                vocalEnhance = 4.0f,
                surroundEffect = 6.0f,
                loudnessBoost = 2.0f,
                description = "Balanced Warmth, Acoustic Resonance & Broad Stage"
            )
            AudioGenre.LO_FI -> AudioProfile(
                genre = genre,
                bands = intArrayOf(4, 3, 1, -1, -2),
                bassBoost = 4.5f,
                vocalEnhance = 3.0f,
                surroundEffect = 3.0f,
                loudnessBoost = 2.0f,
                description = "Mellow Low-End, Soft Highs & Cozy Atmosphere"
            )
            AudioGenre.PODCAST -> AudioProfile(
                genre = genre,
                bands = intArrayOf(-3, 4, 5, 2, -2),
                bassBoost = 0.0f,
                vocalEnhance = 9.0f,
                surroundEffect = 0.0f,
                loudnessBoost = 6.0f,
                description = "High Speech Intelligibility & Low Rumble Reduction"
            )
            AudioGenre.UNKNOWN -> AudioProfile(
                genre = AudioGenre.UNKNOWN,
                bands = intArrayOf(0, 0, 0, 0, 0),
                bassBoost = 2.0f,
                vocalEnhance = 2.0f,
                surroundEffect = 2.0f,
                loudnessBoost = 2.0f,
                description = "Neutral Balanced Profile"
            )
        }
    }

    fun toEntity(songId: Long, profile: AudioProfile): SongAudioProfileEntity {
        return SongAudioProfileEntity(
            songId = songId,
            bandsCsv = profile.bands.joinToString(","),
            bassBoost = profile.bassBoost,
            vocalEnhance = profile.vocalEnhance,
            surroundEffect = profile.surroundEffect,
            loudnessBoost = profile.loudnessBoost,
            presetName = profile.genre.displayName
        )
    }

    fun fromEntity(entity: SongAudioProfileEntity, defaultGenre: AudioGenre): AudioProfile {
        val bands = try {
            entity.bandsCsv.split(",").map { it.toInt() }.toIntArray()
        } catch (e: Exception) {
            intArrayOf(0, 0, 0, 0, 0)
        }
        return AudioProfile(
            genre = defaultGenre,
            bands = if (bands.size == 5) bands else intArrayOf(0, 0, 0, 0, 0),
            bassBoost = entity.bassBoost,
            vocalEnhance = entity.vocalEnhance,
            surroundEffect = entity.surroundEffect,
            loudnessBoost = entity.loudnessBoost,
            description = "Custom User Profile (${entity.presetName})"
        )
    }
}
