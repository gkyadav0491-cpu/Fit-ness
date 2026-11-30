package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.data.CharacterCatalog
import com.example.data.UserProfile
import com.example.i18n.LocalStrings
import com.example.ui.components.SafetyCharterNotice

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfile,
    onComplete: (
        displayName: String,
        language: String,
        experienceLevel: String,
        preferredModes: List<String>,
        preferredDurationMin: Int,
        avoidMovements: String,
        starterCharacterKey: String
    ) -> Unit
) {
    val strings = LocalStrings.current
    var step by remember { mutableIntStateOf(0) }
    var displayName by remember { mutableStateOf(initialProfile.displayName.ifBlank { "Traveler" }) }
    var language by remember { mutableStateOf(initialProfile.language) }
    var experience by remember { mutableStateOf(initialProfile.experienceLevel) }
    val selectedModes = remember { mutableStateListOf("yoga", "recovery") }
    var durationSlider by remember { mutableFloatStateOf(initialProfile.preferredDurationMin.toFloat().coerceIn(10f, 45f)) }
    var avoidMovements by remember { mutableStateOf(initialProfile.avoidMovements) }
    var starterCharacter by remember { mutableStateOf("kuro") }

    val starters = CharacterCatalog.characters.filter { it.unlockXp == 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "STEP ${step + 1} OF 3",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (step + 1) / 3f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = strings.onboardingWelcome,
            style = MaterialTheme.typography.displaySmall
        )
        Spacer(Modifier.height(14.dp))

        when (step) {
            0 -> {
                Text("Choose an alias (real name is never required) and your preferred language.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(50) },
                    label = { Text("Display Alias") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_alias_input")
                )
                Spacer(Modifier.height(16.dp))
                Text("Preferred Language", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = language == "en",
                        onClick = { language = "en" },
                        label = { Text("English") },
                        modifier = Modifier.testTag("onboarding_lang_en")
                    )
                    FilterChip(
                        selected = language == "hi",
                        onClick = { language = "hi" },
                        label = { Text("हिन्दी (Hindi)") },
                        modifier = Modifier.testTag("onboarding_lang_hi")
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("Experience Comfort Level", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("beginner" to "Beginner (Recommended)", "steady" to "Steady Mover", "experienced" to "Experienced").forEach { (key, label) ->
                        FilterChip(
                            selected = experience == key,
                            onClick = { experience = key },
                            label = { Text(label) }
                        )
                    }
                }
            }

            1 -> {
                Text("Select the training modes you enjoy and your comfortable session length.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(14.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("yoga" to "Yoga", "fitness" to "Fitness", "endurance" to "Endurance", "recovery" to "Recovery").forEach { (key, label) ->
                        val active = key in selectedModes
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active && selectedModes.size > 1) selectedModes.remove(key)
                                else if (!active) selectedModes.add(key)
                            },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("Preferred Session Duration: ${durationSlider.toInt()} minutes", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = durationSlider,
                    onValueChange = { durationSlider = it },
                    valueRange = 5f..45f,
                    steps = 7
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = avoidMovements,
                    onValueChange = { avoidMovements = it.take(200) },
                    label = { Text("Movements to avoid (optional)") },
                    placeholder = { Text("e.g., jumping, kneeling on hard floor") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                SafetyCharterNotice()
            }

            2 -> {
                Text("Choose your starter anime RPG companion. Companions are purely cosmetic and evolve as you explore NEXUS.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(14.dp))
                starters.forEach { spec ->
                    val chosen = starterCharacter == spec.key
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { starterCharacter = spec.key }
                            .testTag("onboarding_char_${spec.key}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (chosen) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = spec.portraitRes),
                                contentDescription = spec.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(spec.name, style = MaterialTheme.typography.titleMedium)
                                Text(spec.archetype, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text(spec.personality, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step-- },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text(strings.backLabel)
                }
            }
            Button(
                onClick = {
                    if (step < 2) step++
                    else onComplete(
                        displayName,
                        language,
                        experience,
                        selectedModes.toList(),
                        durationSlider.toInt(),
                        avoidMovements,
                        starterCharacter
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("onboarding_next_button")
            ) {
                Text(if (step < 2) strings.continueLabel else strings.finishSetup)
            }
        }
    }
}
