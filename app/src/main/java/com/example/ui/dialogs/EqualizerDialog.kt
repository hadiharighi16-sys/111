package com.example.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioGenre
import com.example.audio.AudioProfile
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EqualizerDialog(
    mainViewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentSong by mainViewModel.currentSong.collectAsState()
    val activeProfile by mainViewModel.activeAudioProfile.collectAsState()
    val isBassBoostEnabled by mainViewModel.isBassBoostEnabled.collectAsState()

    val bandLabels = listOf("Bass (60Hz)", "Mid (230Hz)", "Mid (910Hz)", "Treble (3.6kHz)", "Air (14kHz)")
    val bandLevels = remember { mutableStateListOf(0, 0, 0, 0, 0) }

    var selectedPresetName by remember { mutableStateOf(activeProfile?.genre?.displayName ?: "Auto") }
    var bassBoostVal by remember { mutableStateOf(activeProfile?.bassBoost ?: 5f) }
    var vocalEnhancer by remember { mutableStateOf(activeProfile?.vocalEnhance ?: 5f) }
    var surroundEffect by remember { mutableStateOf(activeProfile?.surroundEffect ?: 4f) }
    var loudnessBoost by remember { mutableStateOf(activeProfile?.loudnessBoost ?: 3f) }

    var showSaveDialog by remember { mutableStateOf(false) }
    var customPresetNameInput by remember { mutableStateOf("") }
    val customPresets = remember { mutableStateListOf<Pair<String, List<Int>>>() }

    val presetMap = mapOf(
        "Auto" to listOf(0, 0, 0, 0, 0),
        "Rap / Hip-Hop" to listOf(6, 4, 1, 2, 1),
        "Rock" to listOf(5, 3, -1, 4, 6),
        "Classical" to listOf(0, 0, 0, 0, 0),
        "Electronic / EDM" to listOf(7, 3, 0, 4, 6),
        "Acoustic" to listOf(3, 2, 1, 2, 3),
        "Jazz" to listOf(3, 1, 2, 2, 4),
        "Podcast" to listOf(-3, 4, 5, 2, -2)
    )

    fun applyPreset(name: String, bands: List<Int>) {
        selectedPresetName = name
        for (i in bands.indices) {
            bandLevels[i] = bands[i]
        }
        mainViewModel.playerManager.setEqualizerBands(bands.toIntArray())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Equalizer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Adaptive Equalizer & Audio DSP",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .testTag("equalizer_dialog")
            ) {
                // Bass Boost Master Switch
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Bass Boost Engine",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBassBoostEnabled) "Active • Low-end punch enhanced" else "Bypassed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isBassBoostEnabled,
                            onCheckedChange = { mainViewModel.toggleBassBoost() }
                        )
                    }
                }

                // Preset Chips
                Text(
                    text = "Genre & DSP Profiles",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetMap.forEach { (name, bands) ->
                        FilterChip(
                            selected = selectedPresetName == name,
                            onClick = { applyPreset(name, bands) },
                            label = { Text(name, fontSize = 12.sp) }
                        )
                    }

                    customPresets.forEach { (name, bands) ->
                        FilterChip(
                            selected = selectedPresetName == name,
                            onClick = { applyPreset(name, bands) },
                            label = { Text("⭐ $name", fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Band Sliders
                Text(
                    text = "5-Band Frequency Tuning",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                bandLabels.forEachIndexed { index, label ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${if (bandLevels[index] > 0) "+" else ""}${bandLevels[index]} dB",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Slider(
                            value = bandLevels[index].toFloat(),
                            onValueChange = { valValue ->
                                bandLevels[index] = valValue.toInt()
                                selectedPresetName = "Custom"
                                mainViewModel.playerManager.setEqualizerBands(bandLevels.toIntArray())
                            },
                            valueRange = -10f..10f,
                            steps = 20
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Advanced DSP Enhancers
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Audio Enhancers & 3D Stage",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Bass Boost Level
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Bass Boost", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Slider(
                                value = bassBoostVal,
                                onValueChange = { bassBoostVal = it },
                                valueRange = 0f..10f,
                                modifier = Modifier.weight(2f)
                            )
                        }

                        // Vocal Boost
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Vocal Enhancer", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Slider(
                                value = vocalEnhancer,
                                onValueChange = { vocalEnhancer = it },
                                valueRange = 0f..10f,
                                modifier = Modifier.weight(2f)
                            )
                        }

                        // 3D Surround
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("3D Surround", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Slider(
                                value = surroundEffect,
                                onValueChange = { surroundEffect = it },
                                valueRange = 0f..10f,
                                modifier = Modifier.weight(2f)
                            )
                        }

                        // Loudness Gain
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Loudness Gain", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Slider(
                                value = loudnessBoost,
                                onValueChange = { loudnessBoost = it },
                                valueRange = 0f..10f,
                                modifier = Modifier.weight(2f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action buttons: Save Preset & Save for Track
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("Save Preset", fontSize = 11.sp)
                    }

                    if (currentSong != null) {
                        Button(
                            onClick = {
                                val profile = AudioProfile(
                                    genre = AudioGenre.UNKNOWN,
                                    bands = bandLevels.toIntArray(),
                                    bassBoost = bassBoostVal,
                                    vocalEnhance = vocalEnhancer,
                                    surroundEffect = surroundEffect,
                                    loudnessBoost = loudnessBoost,
                                    description = selectedPresetName
                                )
                                mainViewModel.saveCurrentAudioProfile(profile)
                                Toast.makeText(
                                    context,
                                    "Saved profile '$selectedPresetName' for '${currentSong?.title}'",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                            Text("Save for Track", fontSize = 11.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Custom Preset") },
            text = {
                OutlinedTextField(
                    value = customPresetNameInput,
                    onValueChange = { customPresetNameInput = it },
                    label = { Text("Preset Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customPresetNameInput.trim().isNotEmpty()) {
                            customPresets.add(Pair(customPresetNameInput.trim(), bandLevels.toList()))
                            selectedPresetName = customPresetNameInput.trim()
                            Toast.makeText(context, "Saved preset '$customPresetNameInput'", Toast.LENGTH_SHORT).show()
                            customPresetNameInput = ""
                            showSaveDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
