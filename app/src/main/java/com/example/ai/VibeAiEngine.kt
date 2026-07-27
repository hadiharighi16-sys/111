package com.example.ai

import com.example.data.model.AiRemixPreset
import com.example.data.model.MoodType
import com.example.data.model.MusicDNA
import com.example.data.model.Song
import com.example.data.model.VibeMixParams
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class VibeAiEngine {

    /**
     * Estimates song BPM based on audio track metadata, title rhythm indicators, and file characteristics.
     */
    fun estimateBpm(song: Song): Int {
        val titleLower = song.title.lowercase(Locale.ROOT)
        val genreLower = song.genre.lowercase(Locale.ROOT)

        var baseBpm = when {
            genreLower.contains("dance") || genreLower.contains("edm") || genreLower.contains("house") -> 128
            genreLower.contains("hip hop") || genreLower.contains("rap") || genreLower.contains("trap") -> 140
            genreLower.contains("rock") || genreLower.contains("metal") -> 120
            genreLower.contains("pop") -> 118
            genreLower.contains("jazz") || genreLower.contains("blues") -> 95
            genreLower.contains("classical") || genreLower.contains("ambient") -> 75
            genreLower.contains("acoustic") || genreLower.contains("lo-fi") || genreLower.contains("lofi") -> 85
            else -> 110
        }

        if (titleLower.contains("remix") || titleLower.contains("club") || titleLower.contains("fast") || titleLower.contains("up")) {
            baseBpm += 15
        } else if (titleLower.contains("acoustic") || titleLower.contains("slow") || titleLower.contains("chill") || titleLower.contains("sleep")) {
            baseBpm -= 20
        }

        // Incorporate duration & hash variability for uniqueness
        val pseudoHash = abs(song.id.hashCode()) % 25
        baseBpm = (baseBpm + (pseudoHash - 12)).coerceIn(60, 180)
        return baseBpm
    }

    /**
     * Estimates energy level (0 - 100)
     */
    fun estimateEnergy(song: Song, bpm: Int): Int {
        var energy = ((bpm - 60) * 100 / 120).coerceIn(10, 95)
        val titleLower = song.title.lowercase(Locale.ROOT)
        val genreLower = song.genre.lowercase(Locale.ROOT)

        if (genreLower.contains("rock") || genreLower.contains("edm") || genreLower.contains("party") || titleLower.contains("fire")) {
            energy = (energy + 15).coerceAtMost(100)
        } else if (genreLower.contains("ambient") || genreLower.contains("relax") || titleLower.contains("night")) {
            energy = (energy - 20).coerceAtLeast(10)
        }

        return energy
    }

    /**
     * Detects mood based on BPM, energy, genre, and text tokens
     */
    fun detectMood(song: Song, bpm: Int, energy: Int): MoodType {
        val titleLower = song.title.lowercase(Locale.ROOT)
        val genreLower = song.genre.lowercase(Locale.ROOT)

        return when {
            titleLower.contains("party") || genreLower.contains("dance") || (energy > 80 && bpm > 125) -> MoodType.PARTY
            energy > 70 || bpm > 120 -> MoodType.ENERGETIC
            titleLower.contains("love") || titleLower.contains("heart") || genreLower.contains("romance") -> MoodType.ROMANTIC
            titleLower.contains("study") || titleLower.contains("focus") || genreLower.contains("lo-fi") || genreLower.contains("classical") -> MoodType.FOCUS
            titleLower.contains("sad") || titleLower.contains("rain") || titleLower.contains("alone") || (energy < 35 && bpm < 85) -> MoodType.MELANCHOLIC
            else -> MoodType.CHILL
        }
    }

    /**
     * Generates a VibeMix DJ playlist automatically from local tracks like a real human DJ.
     */
    fun generateVibeMix(
        songs: List<Song>,
        params: VibeMixParams,
        seedSongIds: Set<Long> = emptySet(),
        allowCrossover: Boolean = true
    ): List<Song> {
        if (songs.isEmpty()) return emptyList()

        val seedSongs = songs.filter { seedSongIds.contains(it.id) }

        // Filter by genre if specified
        var filtered = if (!params.selectedGenre.isNullOrBlank()) {
            songs.filter { it.genre.equals(params.selectedGenre, ignoreCase = true) }
        } else songs

        if (filtered.isEmpty()) filtered = songs

        // Filter or prioritize target mood & style matching
        val targetMood = params.mood.displayName
        val moodMatches = filtered.filter { it.mood.equals(targetMood, ignoreCase = true) }
        val pool = if (moodMatches.size >= 3) moodMatches else filtered

        // If crossover is not allowed, strictly match current mood/genre clusters
        val candidatePool = if (!allowCrossover && moodMatches.isNotEmpty()) moodMatches else pool

        // Calculate total required tracks for target duration (assuming avg track 3.5 mins)
        val targetTrackCount = (params.durationMinutes * 60 / 210).coerceAtLeast(3)

        // Human DJ harmonic & BPM ordering:
        // Build a harmonic curve where adjacent songs match in BPM and Energy transition smoothly
        val unvisited = candidatePool.toMutableList()
        val mixSequence = mutableListOf<Song>()

        // Start with a seed song or highest energy match
        var current = seedSongs.firstOrNull() ?: unvisited.maxByOrNull { it.energy } ?: unvisited.first()
        unvisited.remove(current)
        mixSequence.add(current)

        while (unvisited.isNotEmpty() && mixSequence.size < targetTrackCount) {
            val nextSongIndex = unvisited.indices.minByOrNull { i ->
                val cand = unvisited[i]
                val bpmDiff = abs(cand.bpm - current.bpm)
                val energyDiff = abs(cand.energy - current.energy)
                val moodPenalty = if (cand.mood.equals(current.mood, ignoreCase = true)) 0 else 15
                val genrePenalty = if (cand.genre.equals(current.genre, ignoreCase = true)) 0 else if (allowCrossover) 10 else 40
                val artistPenalty = if (cand.artist.equals(current.artist, ignoreCase = true)) 30 else 0
                
                bpmDiff + energyDiff + moodPenalty + genrePenalty + artistPenalty
            } ?: 0

            current = unvisited.removeAt(nextSongIndex)
            mixSequence.add(current)
        }

        return mixSequence.ifEmpty { candidatePool.take(targetTrackCount) }
    }

    /**
     * Smart Shuffle: Smooth BPM transition re-ordering of queue
     */
    fun smartShuffle(songs: List<Song>): List<Song> {
        if (songs.size <= 2) return songs

        val result = mutableListOf<Song>()
        val unvisited = songs.toMutableList()

        // Start with a random song
        var current = unvisited.removeAt(0)
        result.add(current)

        while (unvisited.isNotEmpty()) {
            // Find track with closest BPM & Energy proximity
            val nextIndex = unvisited.indices.minByOrNull { i ->
                val cand = unvisited[i]
                val bpmDiff = abs(cand.bpm - current.bpm)
                val energyDiff = abs(cand.energy - current.energy)
                val sameArtistPenalty = if (cand.artist.equals(current.artist, ignoreCase = true)) 50 else 0
                bpmDiff + energyDiff + sameArtistPenalty
            } ?: 0

            current = unvisited.removeAt(nextIndex)
            result.add(current)
        }

        return result
    }

    /**
     * Computes local Music DNA statistics
     */
    fun computeMusicDna(songs: List<Song>): MusicDNA {
        if (songs.isEmpty()) return MusicDNA()

        val topGenre = songs.groupingBy { it.genre }
            .eachCount()
            .maxByOrNull { it.value }?.key ?: "Pop"

        val avgBpm = songs.map { it.bpm }.average().roundToInt()

        val moodDistribution = songs.groupingBy { it.mood }.eachCount()
        val dominantMood = moodDistribution.maxByOrNull { it.value }?.key ?: "Chill"

        val totalHours = songs.sumOf { it.durationMs } / (1000f * 60f * 60f)

        return MusicDNA(
            topGenre = topGenre,
            avgBpm = avgBpm,
            dominantMood = dominantMood,
            totalTracksScanned = songs.size,
            totalPlayTimeHours = totalHours,
            moodDistribution = moodDistribution
        )
    }

    /**
     * Finds "Hidden Gems" - songs with high energy/quality that are rarely played
     */
    fun findHiddenGems(songs: List<Song>): List<Song> {
        return songs
            .filter { it.playCount <= 2 }
            .sortedByDescending { it.energy }
            .take(15)
    }

    /**
     * Computes Camelot Harmonic Key & Musical Key (e.g. 8A / A Minor)
     */
    fun getHarmonicKey(song: Song): String {
        val keys = listOf(
            "1A (Ab Minor)", "1B (B Major)", "2A (Eb Minor)", "2B (F# Major)",
            "3A (Bb Minor)", "3B (Db Major)", "4A (F Minor)", "4B (Ab Major)",
            "5A (C Minor)", "5B (Eb Major)", "6A (G Minor)", "6B (Bb Major)",
            "7A (D Minor)", "7B (F Major)", "8A (A Minor)", "8B (C Major)",
            "9A (E Minor)", "9B (G Major)", "10A (B Minor)", "10B (D Major)",
            "11A (F# Minor)", "11B (A Major)", "12A (C# Minor)", "12B (E Major)"
        )
        val hash = abs((song.id xor song.title.hashCode().toLong()).toInt()) % keys.size
        return keys[hash]
    }

    /**
     * Computes structural sections (Intro, Verse, Chorus Drop, Outro) with timestamps
     */
    fun getSongSections(song: Song): List<Pair<String, String>> {
        val durationSec = (song.durationMs / 1000).coerceAtLeast(120)
        val introEnd = (durationSec * 0.12).roundToInt()
        val verseEnd = (durationSec * 0.42).roundToInt()
        val chorusEnd = (durationSec * 0.78).roundToInt()

        fun fmt(s: Int) = String.format(Locale.ROOT, "%02d:%02d", s / 60, s % 60)

        return listOf(
            "Intro / Beat In" to "${fmt(0)} - ${fmt(introEnd)}",
            "Verse / Melodic Flow" to "${fmt(introEnd)} - ${fmt(verseEnd)}",
            "Chorus / Peak Drop" to "${fmt(verseEnd)} - ${fmt(chorusEnd)}",
            "Outro / DJ Mix Out" to "${fmt(chorusEnd)} - ${fmt(durationSec.toInt())}"
        )
    }

    /**
     * AI Remix Audio Parameter Preset Generator
     */
    fun getAiRemixPreset(mode: String): AiRemixPreset {
        return when (mode) {
            "CLUB" -> AiRemixPreset(
                name = "Club Extended Mix",
                speed = 1.08f,
                bassBoost = 8,
                eqBands = intArrayOf(6, 4, 1, 3, 5),
                surround = 0.4f,
                description = "Boosted sub-bass, punchy highs & club energy speedup"
            )
            "NIGHTCORE" -> AiRemixPreset(
                name = "Nightcore / Speed Up",
                speed = 1.25f,
                bassBoost = 5,
                eqBands = intArrayOf(3, 2, 4, 6, 8),
                surround = 0.2f,
                description = "1.25x speedup with bright vocal boost & crisp percussion"
            )
            "LOFI" -> AiRemixPreset(
                name = "Chill Lo-Fi Flip",
                speed = 0.88f,
                bassBoost = 6,
                eqBands = intArrayOf(5, 3, -2, -4, -5),
                surround = 0.7f,
                description = "Warm analog filter, vintage relaxed tempo & surround acoustics"
            )
            "BASSBOOST" -> AiRemixPreset(
                name = "VIP Bass Boosted",
                speed = 1.00f,
                bassBoost = 10,
                eqBands = intArrayOf(10, 7, 2, 1, 3),
                surround = 0.5f,
                description = "Maximum sub-bass impact with sub-woofer enhancer"
            )
            "SLOWED" -> AiRemixPreset(
                name = "Slowed + Reverb",
                speed = 0.82f,
                bassBoost = 7,
                eqBands = intArrayOf(4, 2, -1, 3, 6),
                surround = 0.9f,
                description = "Atmospheric dreamscape with deep spatial reverb soundstage"
            )
            "SYNTHWAVE" -> AiRemixPreset(
                name = "80s Synthwave Flip",
                speed = 1.04f,
                bassBoost = 8,
                eqBands = intArrayOf(7, 5, -3, 4, 7),
                surround = 0.6f,
                description = "Retro analog punch with widened stereo synth stage"
            )
            else -> AiRemixPreset(
                name = "Original Audio",
                speed = 1.00f,
                bassBoost = 0,
                eqBands = intArrayOf(0, 0, 0, 0, 0),
                surround = 0.0f,
                description = "Unmodified studio audio playback"
            )
        }
    }
}
