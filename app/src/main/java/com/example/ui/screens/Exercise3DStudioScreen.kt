package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AnimeCharacterSpec
import com.example.data.CharacterCatalog
import com.example.data.Exercise3DCatalog
import com.example.data.Exercise3DSpec
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.Nexus3DModelSource
import com.example.ui.components.Nexus3DModelViewer
import com.example.ui.components.NexusButton
import com.example.ui.components.NexusButtonVariant
import com.example.ui.components.NexusCard
import com.example.ui.components.NexusCardVariant
import com.example.ui.components.NexusTypography
import com.example.ui.components.SafetyCharterNotice
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.viewmodel.NexusViewModel

/**
 * Unified Interactive 3D Model Studio Screen:
 * Uses the single reusable [Nexus3DModelViewer] (with automatic GPU detection & lightweight 2D fallback)
 * to inspect both:
 * 1. Exercise Techniques (10 articulated 3D exercises with active muscles & form cues)
 * 2. Character Models (6 RPG companions across cosmetic evolution stages 1–5)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Exercise3DStudioScreen(
    initialExerciseId: String = "pushups",
    viewModel: NexusViewModel,
    onBack: (() -> Unit)? = null,
    onBackToDashboard: (() -> Unit)? = null
) {
    val profile by viewModel.profile.collectAsState()
    val config by viewModel.globalConfig.collectAsState()
    val charStates by viewModel.characters.collectAsState()

    var studioTab by remember { mutableIntStateOf(0) } // 0 = Exercises, 1 = Characters
    var selectedExerciseId by remember(initialExerciseId) { mutableStateOf(initialExerciseId) }
    var selectedCharacterKey by remember(profile.selectedCharacterId) {
        mutableStateOf(profile.selectedCharacterId.ifBlank { CharacterCatalog.characters.first().key })
    }
    var previewStageOverride by remember(selectedCharacterKey) { mutableIntStateOf(0) }

    val exercise = remember(selectedExerciseId) { Exercise3DCatalog.byId(selectedExerciseId) }
    val character = remember(selectedCharacterKey) { CharacterCatalog.byKey(selectedCharacterKey) }
    val charProgress = charStates.firstOrNull { it.characterKey == character.key }
    val currentCharStage = if (previewStageOverride in 1..5) {
        previewStageOverride
    } else {
        (charProgress?.evolutionStage ?: 1).coerceIn(1, 5)
    }

    val activeModel: Nexus3DModelSource = if (studioTab == 0) {
        Nexus3DModelSource.Exercise(exercise)
    } else {
        Nexus3DModelSource.Character(character, evolutionStage = currentCharStage)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("exercise_3d_studio_screen")
    ) {
        val isWide = maxWidth >= 760.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("exercise_3d_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    EditorialSectionHeader(
                        eyebrow = "INTERACTIVE 3D VIEWER • ${Exercise3DCatalog.exercises.size} LIVE MODELS",
                        title = "3D MODEL STUDIO",
                        action = if (onBackToDashboard != null) {
                            {
                                NexusButton(
                                    text = "Dashboard",
                                    onClick = onBackToDashboard,
                                    variant = NexusButtonVariant.Ghost,
                                    testTag = "exercise_3d_dashboard_btn"
                                )
                            }
                        } else null
                    )
                }
            }

            // Switch between Exercise Techniques & Character Models inside the reusable viewer
            item {
                TabRow(selectedTabIndex = studioTab) {
                    Tab(
                        selected = studioTab == 0,
                        onClick = { studioTab = 0 },
                        text = { Text("EXERCISES (${Exercise3DCatalog.exercises.size})") },
                        icon = { Icon(Icons.Default.FitnessCenter, contentDescription = null) },
                        modifier = Modifier.testTag("studio_tab_exercises")
                    )
                    Tab(
                        selected = studioTab == 1,
                        onClick = { studioTab = 1 },
                        text = { Text("CHARACTERS (${CharacterCatalog.characters.size})") },
                        icon = { Icon(Icons.Default.Groups, contentDescription = null) },
                        modifier = Modifier.testTag("studio_tab_characters")
                    )
                }
            }

            // Model selector rail (Exercises or Characters)
            item {
                if (studioTab == 0) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("exercise_3d_picker_row")
                    ) {
                        items(Exercise3DCatalog.exercises, key = { it.id }) { ex ->
                            FilterChip(
                                selected = ex.id == exercise.id,
                                onClick = { selectedExerciseId = ex.id },
                                label = { Text(ex.name) },
                                leadingIcon = if (ex.id == exercise.id) {
                                    { Icon(Icons.Default.ViewInAr, contentDescription = null) }
                                } else null,
                                modifier = Modifier.testTag("pick_3d_exercise_${ex.id}")
                            )
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("character_3d_picker_row")
                    ) {
                        items(CharacterCatalog.characters, key = { it.key }) { ch ->
                            FilterChip(
                                selected = ch.key == character.key,
                                onClick = {
                                    selectedCharacterKey = ch.key
                                    previewStageOverride = 0
                                },
                                label = { Text(ch.name) },
                                leadingIcon = if (ch.key == character.key) {
                                    { Icon(Icons.Default.ViewInAr, contentDescription = null) }
                                } else null,
                                modifier = Modifier.testTag("pick_3d_character_${ch.key}")
                            )
                        }
                    }
                }
            }

            // Main Reusable 3D/2D Viewer + Details Panel
            item {
                val viewerHeight = if (isWide) 360.dp else 310.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Nexus3DModelViewer(
                            model = activeModel,
                            stageHeight = viewerHeight,
                            reducedMotion = profile.reducedMotion,
                            allow3dViewer = config.characterViewer3dEnabled,
                            modifier = Modifier.weight(1.15f)
                        )
                        if (studioTab == 0) {
                            ExerciseCoachingColumn(
                                exercise = exercise,
                                onLogPractice = {
                                    viewModel.completeSession(
                                        title = "3D Form Practice: ${exercise.name}",
                                        category = mapCategory(exercise.category),
                                        durationMin = 8,
                                        xpAwarded = 30,
                                        notes = "Practiced clean 3D form cues (${exercise.tempoLabel})."
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            CharacterStudioInfoColumn(
                                character = character,
                                selectedStage = currentCharStage,
                                onSelectStage = { previewStageOverride = it },
                                onSetActiveCompanion = { viewModel.selectCharacter(character.key) },
                                isActiveCompanion = profile.selectedCharacterId == character.key,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Nexus3DModelViewer(
                            model = activeModel,
                            stageHeight = viewerHeight,
                            reducedMotion = profile.reducedMotion,
                            allow3dViewer = config.characterViewer3dEnabled
                        )
                        if (studioTab == 0) {
                            ExerciseCoachingColumn(
                                exercise = exercise,
                                onLogPractice = {
                                    viewModel.completeSession(
                                        title = "3D Form Practice: ${exercise.name}",
                                        category = mapCategory(exercise.category),
                                        durationMin = 8,
                                        xpAwarded = 30,
                                        notes = "Practiced clean 3D form cues (${exercise.tempoLabel})."
                                    )
                                }
                            )
                        } else {
                            CharacterStudioInfoColumn(
                                character = character,
                                selectedStage = currentCharStage,
                                onSelectStage = { previewStageOverride = it },
                                onSetActiveCompanion = { viewModel.selectCharacter(character.key) },
                                isActiveCompanion = profile.selectedCharacterId == character.key
                            )
                        }
                    }
                }
            }

            item {
                SafetyCharterNotice()
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun CharacterStudioInfoColumn(
    character: AnimeCharacterSpec,
    selectedStage: Int,
    onSelectStage: (Int) -> Unit,
    onSetActiveCompanion: () -> Unit,
    isActiveCompanion: Boolean,
    modifier: Modifier = Modifier
) {
    val stageInfo = character.evolutionStages.getOrNull(selectedStage - 1) ?: character.evolutionStages.first()
    NexusCard(
        modifier = modifier.fillMaxWidth(),
        variant = NexusCardVariant.Accent,
        accentColor = character.accentColor,
        shape = RectangleShape
    ) {
        NexusTypography.MonoLabel(text = character.archetype.uppercase(), color = character.accentColor)
        Spacer(Modifier.height(4.dp))
        NexusTypography.Headline(text = character.name.uppercase())
        Spacer(Modifier.height(6.dp))
        Text(text = character.backstory, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        Spacer(Modifier.height(10.dp))

        NexusTypography.MonoLabel(text = "PREVIEW EVOLUTION STAGE (1–5)", color = NexusGold)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (1..5).forEach { stageNum ->
                FilterChip(
                    selected = selectedStage == stageNum,
                    onClick = { onSelectStage(stageNum) },
                    label = { Text("S$stageNum") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("studio_char_stage_$stageNum")
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Stage ${stageInfo.stage}: ${stageInfo.name} — ${stageInfo.title}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Cosmetic Aura: ${stageInfo.cosmeticUnlock}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        NexusButton(
            text = if (isActiveCompanion) "Active Companion" else "Set as Active Companion",
            onClick = onSetActiveCompanion,
            enabled = !isActiveCompanion,
            variant = NexusButtonVariant.Primary,
            fullWidth = true,
            leadingIcon = Icons.Default.CheckCircle,
            shape = RectangleShape,
            testTag = "studio_select_character_btn"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseCoachingColumn(
    exercise: Exercise3DSpec,
    onLogPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NexusCard(
            variant = NexusCardVariant.Accent,
            accentColor = NexusHotRed,
            shape = RectangleShape
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexusTypography.MonoLabel(text = exercise.category, color = NexusHotRed)
                NexusTypography.MonoLabel(text = exercise.difficulty, color = NexusGold)
            }
            Spacer(Modifier.height(4.dp))
            NexusTypography.Headline(text = exercise.name.uppercase())
            Spacer(Modifier.height(4.dp))
            NexusTypography.MonoLabel(
                text = "TEMPO: ${exercise.tempoLabel}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                exercise.targetMuscles.forEach { muscle ->
                    NexusTypography.MonoBadge(text = muscle, accentColor = NexusHotRed)
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            Spacer(Modifier.height(10.dp))

            NexusTypography.MonoLabel(text = "STEP-BY-STEP 3D FORM CUES", color = NexusSage)
            Spacer(Modifier.height(6.dp))
            exercise.formCues.forEachIndexed { idx, cue ->
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    NexusTypography.MonoLabel(
                        text = "0${idx + 1}",
                        color = NexusHotRed,
                        modifier = Modifier.width(26.dp)
                    )
                    Text(
                        text = cue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, NexusSky.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    NexusTypography.MonoLabel(text = "BREATHING & EASIER OPTION", color = NexusSky)
                    Text(
                        text = "Breath: ${exercise.breathCue}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Beginner Option: ${exercise.easierModification}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            NexusButton(
                text = "Log 3D Form Practice (+30 XP)",
                onClick = onLogPractice,
                variant = NexusButtonVariant.Primary,
                fullWidth = true,
                leadingIcon = Icons.Default.CheckCircle,
                shape = RectangleShape,
                testTag = "log_3d_exercise_practice_btn"
            )
        }
    }
}

private fun mapCategory(raw: String): String {
    val lower = raw.lowercase()
    return when {
        lower.contains("yoga") || lower.contains("balance") -> "yoga"
        lower.contains("cardio") || lower.contains("endurance") -> "endurance"
        lower.contains("recovery") -> "recovery"
        else -> "fitness"
    }
}
