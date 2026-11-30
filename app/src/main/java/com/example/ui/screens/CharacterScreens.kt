package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.data.CharacterCatalog
import com.example.i18n.LocalStrings
import com.example.ui.components.AnimeCharacterJourneyCard
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.Nexus3DModelSource
import com.example.ui.components.Nexus3DModelViewer
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusSage
import com.example.viewmodel.NexusViewModel

@Composable
fun CharacterCollectionScreen(
    viewModel: NexusViewModel,
    onOpenCharacterDetail: (String) -> Unit
) {
    val strings = LocalStrings.current
    val profile by viewModel.profile.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val charStates by viewModel.characters.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("character_collection_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "ORIGINAL ANIME RPG ROSTER",
                title = strings.characters
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tap any original hero to inspect them in the interactive 3D stage and unlock cosmetic evolution stages (Awakening → Legendary). Character progression is purely fictional.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            AnimeCharacterJourneyCard(
                profile = profile,
                sessions = sessions,
                characters = charStates,
                onEvolveCharacter = { charKey, nextStage ->
                    viewModel.evolveCharacter(charKey, nextStage)
                }
            )
        }

        items(CharacterCatalog.characters, key = { it.key }) { spec ->
            val state = charStates.firstOrNull { it.characterKey == spec.key }
            val unlocked = (state?.unlocked == true) || profile.totalXp >= spec.unlockXp
            val stage = state?.evolutionStage ?: 1
            val isSelected = profile.selectedCharacterId == spec.key

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenCharacterDetail(spec.key) }
                    .testTag("character_card_${spec.key}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) spec.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(84.dp)) {
                        Image(
                            painter = painterResource(id = spec.portraitRes),
                            contentDescription = "${spec.name} portrait",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .alpha(if (unlocked) 1f else 0.45f)
                        )
                        if (!unlocked) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.align(Alignment.Center).size(28.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(spec.name, style = MaterialTheme.typography.titleLarge)
                            if (isSelected) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = NexusSage.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "ACTIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NexusSage,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(spec.archetype, style = MaterialTheme.typography.labelSmall, color = spec.accentColor)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (unlocked) "Stage $stage / 5 • ${spec.evolutionStages[stage - 1].name}" else spec.unlockHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (unlocked) NexusGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CharacterDetailScreen(
    characterKey: String,
    viewModel: NexusViewModel,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val profile by viewModel.profile.collectAsState()
    val config by viewModel.globalConfig.collectAsState()
    val charStates by viewModel.characters.collectAsState()

    val spec = CharacterCatalog.byKey(characterKey)
    val state = charStates.firstOrNull { it.characterKey == spec.key }
    val unlocked = (state?.unlocked == true) || profile.totalXp >= spec.unlockXp
    val currentStage = (state?.evolutionStage ?: 1).coerceIn(1, 5)
    val isSelected = profile.selectedCharacterId == spec.key
    val nextStageSpec = spec.evolutionStages.firstOrNull { it.stage == currentStage + 1 }
    val canEvolve = unlocked && nextStageSpec != null && profile.totalXp >= nextStageSpec.requiredXp

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("character_detail_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("char_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(spec.archetype.uppercase(), style = MaterialTheme.typography.labelSmall, color = spec.accentColor)
                    Text(spec.name, style = MaterialTheme.typography.headlineMedium)
                }
            }
        }

        // Unified Reusable 3D Character Viewer + Automatic Lightweight 2D Fallback
        item {
            Nexus3DModelViewer(
                model = Nexus3DModelSource.Character(
                    spec = spec,
                    evolutionStage = currentStage
                ),
                stageHeight = 330.dp,
                reducedMotion = profile.reducedMotion,
                allow3dViewer = config.characterViewer3dEnabled
            )
        }

        // Action Buttons (Select Companion & Evolve Stage)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.selectCharacter(spec.key) },
                    enabled = unlocked && !isSelected,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("select_companion_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isSelected) strings.activeCompanion else if (unlocked) strings.selectCompanion else "Locked (${spec.unlockXp} XP)")
                }

                if (nextStageSpec != null) {
                    OutlinedButton(
                        onClick = { viewModel.evolveCharacter(spec.key, nextStageSpec.stage) },
                        enabled = canEvolve,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("evolve_character_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (canEvolve) "${strings.evolveCharacter} ${nextStageSpec.stage}" else "${nextStageSpec.requiredXp} XP")
                    }
                }
            }
        }

        // Story & Personality
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ORIGIN & PERSONALITY", style = MaterialTheme.typography.labelLarge, color = spec.accentColor)
                    Spacer(Modifier.height(6.dp))
                    Text(spec.backstory, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("Personality: ${spec.personality}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // 5-Stage Cosmetic Evolution Ladder
        item {
            Text("COSMETIC EVOLUTION TRACK (STAGE $currentStage / 5)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            spec.evolutionStages.forEach { st ->
                val active = currentStage >= st.stage && unlocked
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) spec.accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (active) spec.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Stage ${st.stage}: ${st.name}", style = MaterialTheme.typography.titleSmall)
                            Text(st.title, style = MaterialTheme.typography.labelSmall, color = spec.accentColor)
                            Text("Cosmetic: ${st.cosmeticUnlock}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = if (active) "UNLOCKED" else "${st.requiredXp} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) NexusGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
