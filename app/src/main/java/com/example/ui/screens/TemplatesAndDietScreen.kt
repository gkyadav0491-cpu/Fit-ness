package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnimePosterTemplatesCatalog
import com.example.data.AnimeProtocolEnrichment
import com.example.data.AnimeTemplateCatalog
import com.example.data.AnimeWorkoutTemplate
import com.example.data.DietCatalog
import com.example.data.DietPlanTemplate
import com.example.data.Exercise3DCatalog
import com.example.data.ProtocolExerciseItem
import com.example.feedback.RpgFeedbackEvent
import com.example.ui.theme.templateVisualThemeFor
import com.example.ui.components.CategoryPill
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.Interactive3DExerciseViewer
import com.example.ui.components.NexusButton
import com.example.ui.components.NexusButtonSize
import com.example.ui.components.NexusButtonVariant
import com.example.ui.components.NexusCard
import com.example.ui.components.NexusCardVariant
import com.example.ui.components.NexusTypography
import com.example.ui.components.SafetyCharterNotice
import com.example.ui.components.TemplateCoverArtwork
import com.example.ui.components.hasDedicatedPosterArtwork
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.viewmodel.NexusViewModel

/**
 * Redesigned Studio-Grade Hub for all Real Training & Anime Workout Templates
 * (40 real-world programs + 10 signature anime/heroine protocols + 19 anime poster routines,
 * each with full life dossiers, live 3D exercise form previews, and paired wholesome diet plans).
 */
@Composable
fun TemplatesAndDietScreen(
    viewModel: NexusViewModel,
    initialTab: Int = 0,
    initialDietId: String? = null,
    onOpenTemplateDetail: (String) -> Unit,
    onOpen3DExercise: (String) -> Unit = {},
    onNavigateToPlanner: () -> Unit,
    onNavigateToRoutines: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var focusedDietId by remember(initialDietId) { mutableStateOf(initialDietId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("templates_and_diet_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("${AnimeTemplateCatalog.templates.size} PROTOCOLS") },
                modifier = Modifier.testTag("tab_anime_templates")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("DIET & FUEL") },
                modifier = Modifier.testTag("tab_diet_plans")
            )
        }

        if (selectedTab == 0) {
            RealTemplatesLibraryTab(
                viewModel = viewModel,
                onOpenTemplateDetail = onOpenTemplateDetail,
                onOpen3DExercise = onOpen3DExercise,
                onOpenPairedDiet = { dietId ->
                    focusedDietId = dietId
                    selectedTab = 1
                },
                onNavigateToRoutines = onNavigateToRoutines
            )
        } else {
            DietPlansListTab(
                viewModel = viewModel,
                highlightedDietId = focusedDietId,
                onNavigateToPlanner = onNavigateToPlanner
            )
        }
    }
}

@Composable
private fun RealTemplatesLibraryTab(
    viewModel: NexusViewModel,
    onOpenTemplateDetail: (String) -> Unit,
    onOpen3DExercise: (String) -> Unit,
    onOpenPairedDiet: (String) -> Unit,
    onNavigateToRoutines: () -> Unit
) {
    val profile by viewModel.profile.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val filters = listOf(
        "All",
        "Strength",
        "Agility",
        "Calisthenics",
        "Cardio & Speed",
        "Endurance",
        "Breath & Yoga",
        "Consistency"
    )

    val visibleTemplates = remember(selectedFilter, searchQuery) {
        val byCategory = when (selectedFilter) {
            "All" -> AnimeTemplateCatalog.templates
            "Strength" -> AnimeTemplateCatalog.templates.filter {
                it.focusTag.contains("Strength", ignoreCase = true)
            }
            "Agility" -> AnimeTemplateCatalog.templates.filter {
                it.focusTag.contains("Agility", ignoreCase = true)
            }
            "Calisthenics" -> AnimeTemplateCatalog.templates.filter {
                it.focusTag.contains("Calisthenics", ignoreCase = true)
            }
            "Cardio & Speed" -> AnimeTemplateCatalog.templates.filter {
                it.focusTag.contains("Cardio", ignoreCase = true) ||
                    it.focusTag.contains("Speed", ignoreCase = true)
            }
            "Endurance" -> AnimeTemplateCatalog.templates.filter {
                it.focusTag.contains("Endurance", ignoreCase = true)
            }
            "Breath & Yoga" -> AnimeTemplateCatalog.templates.filter {
                it.focusTag.contains("Yoga", ignoreCase = true) ||
                    it.focusTag.contains("Breath", ignoreCase = true) ||
                    it.focusTag.contains("Balance", ignoreCase = true)
            }
            "Consistency" -> AnimeTemplateCatalog.templates.filter {
                it.focusTag.contains("Consistency", ignoreCase = true)
            }
            else -> AnimeTemplateCatalog.templates
        }
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) {
            byCategory
        } else {
            byCategory.filter { tpl ->
                tpl.name.lowercase().contains(q) ||
                    tpl.franchiseName.lowercase().contains(q) ||
                    tpl.heroCharacterName.lowercase().contains(q) ||
                    tpl.inspiration.lowercase().contains(q) ||
                    tpl.focusTag.lowercase().contains(q) ||
                    tpl.tagline.lowercase().contains(q) ||
                    tpl.relatedCharacters.any { it.name.lowercase().contains(q) }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("real_templates_list"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "20 ANIME FRANCHISE WORLDS // ZERO DUPLICATES",
                title = "ANIME TRAINING WORLDS",
                action = {
                    NexusButton(
                        text = "Routines",
                        onClick = onNavigateToRoutines,
                        variant = NexusButtonVariant.Ghost,
                        size = NexusButtonSize.Compact
                    )
                }
            )
            Spacer(Modifier.height(6.dp))
            NexusTypography.Body(
                text = "Choose from ${AnimeTemplateCatalog.templates.size} unique Anime worlds—each with its own theme, 3D environment, hero story, franchise allies, 11 Home/Gym drills, and paired fuel plan.",
                small = true
            )
            Spacer(Modifier.height(10.dp))

            // Real-time search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search franchises or heroes (Solo Leveling, Gojo, Luffy, Goku, Eren, Okarun...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search templates") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("templates_search_input")
            )
            Spacer(Modifier.height(10.dp))

            // Horizontal category filter rail
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("templates_filter_row")
            ) {
                items(filters, key = { it }) { tag ->
                    FilterChip(
                        selected = selectedFilter == tag,
                        onClick = { selectedFilter = tag },
                        label = {
                            Text(
                                when (tag) {
                                    "All" -> "All (${AnimeTemplateCatalog.templates.size})"
                                    else -> tag
                                }
                            )
                        },
                        modifier = Modifier.testTag("template_filter_${tag.lowercase().replace(" ", "_")}")
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            NexusTypography.MonoLabel(
                text = "SHOWING ${visibleTemplates.size} OF ${AnimeTemplateCatalog.templates.size} ANIME PROTOCOLS",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (visibleTemplates.isEmpty()) {
            item {
                NexusCard(variant = NexusCardVariant.Tonal, shape = RectangleShape) {
                    NexusTypography.Body(text = "No templates matched \"$searchQuery\". Try clearing search or choosing another category.")
                }
            }
        } else {
            items(visibleTemplates, key = { it.id }) { tpl ->
                val isWorldActive = profile.activeTemplateId.equals(tpl.id, ignoreCase = true)
                RealStudioTemplateCard(
                    template = tpl,
                    isActive = isWorldActive,
                    onOpenDetail = { onOpenTemplateDetail(tpl.id) },
                    onActivateWorld = { viewModel.activateAnimeProtocol(tpl) },
                    onQuickAdoptRoutine = { viewModel.adoptAnimeTemplateRoutine(tpl, "Beginner") },
                    onOpen3DForm = {
                        val ex = Exercise3DCatalog.recommendedForTemplate(tpl)
                        onOpen3DExercise(ex.id)
                    },
                    onOpenPairedDiet = { onOpenPairedDiet(tpl.pairedDietId) }
                )
            }
        }

        item {
            SafetyCharterNotice()
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RealStudioTemplateCard(
    template: AnimeWorkoutTemplate,
    isActive: Boolean = false,
    onOpenDetail: () -> Unit,
    onActivateWorld: () -> Unit = {},
    onQuickAdoptRoutine: () -> Unit,
    onOpen3DForm: () -> Unit,
    onOpenPairedDiet: () -> Unit
) {
    val worldTheme = remember(template.id) { templateVisualThemeFor(template.id) }
    val cardShape = RoundedCornerShape(22.dp)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .clip(cardShape)
                .clickable(onClick = onOpenDetail)
                .testTag("anime_template_card_${template.id}"),
            shape = cardShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (isActive) 6.dp else 2.dp,
            border = BorderStroke(
                width = if (isActive) 2.2.dp else 1.25.dp,
                color = if (isActive) worldTheme.accent else worldTheme.accent.copy(alpha = 0.35f)
            )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Unobstructed 2:3 FIT NESS Anime Poster Showcase (zero scrim/text blocking artwork)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f)
                        .background(worldTheme.stageDarkBg)
                ) {
                    TemplateCoverArtwork(
                        template = template,
                        compact = false,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Luminous per-franchise accent bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    worldTheme.accent,
                                    worldTheme.secondaryAccent,
                                    worldTheme.tertiaryGlow
                                )
                            )
                        )
                )

                // Crisp Light-Theme Franchise Studio Info Dock
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // World code, Focus badge, Active badge & XP Mark
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = worldTheme.containerTint,
                                border = BorderStroke(1.dp, worldTheme.accent.copy(alpha = 0.45f))
                            ) {
                                NexusTypography.MonoLabel(
                                    text = template.lotCode,
                                    color = worldTheme.accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                NexusTypography.MonoLabel(
                                    text = template.focusTag.uppercase(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (isActive) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = worldTheme.accent
                                ) {
                                    NexusTypography.MonoLabel(
                                        text = "ACTIVE",
                                        color = NexusOffWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NexusHotRed.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, NexusHotRed.copy(alpha = 0.35f))
                        ) {
                            NexusTypography.MonoLabel(
                                text = template.xpMark,
                                color = NexusHotRed,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Franchise Lockup + Tagline
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${template.franchiseName.ifBlank { worldTheme.franchiseName }} • ${template.heroCharacterName.ifBlank { worldTheme.heroName }}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = worldTheme.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = template.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        NexusTypography.Body(
                            text = template.tagline,
                            small = true,
                            maxLines = 2
                        )
                    }

                    // Structured 4-Column Metric Pill Strip
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = worldTheme.containerTint.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, worldTheme.accent.copy(alpha = 0.18f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MetricCell(label = "SESSION", value = "${template.avgDurationMin} MIN")
                            MetricCell(label = "WEEKLY", value = "${template.weeklyDays} DAYS")
                            MetricCell(label = "3D STAGE", value = worldTheme.franchiseName.substringBefore(" "))
                            MetricCell(
                                label = "ALLIES",
                                value = "${template.relatedCharacters.size} HEROES",
                                highlight = true
                            )
                        }
                    }

                    // Quick preview of first two real drills
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        template.beginnerScaling.take(2).forEach { move ->
                            Text(
                                text = "• $move",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Ergonomic 2-Row Rounded Action Dock (48dp touch height, zero text clipping)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NexusButton(
                                text = if (isActive) "Active World" else "Activate World",
                                onClick = onActivateWorld,
                                variant = if (isActive) NexusButtonVariant.Secondary else NexusButtonVariant.Primary,
                                size = NexusButtonSize.Compact,
                                leadingIcon = if (isActive) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                testTag = "activate_template_${template.id}",
                                hapticEvent = RpgFeedbackEvent.WORLD_ACTIVATE
                            )
                            NexusButton(
                                text = "Save Routine",
                                onClick = onQuickAdoptRoutine,
                                variant = NexusButtonVariant.Outlined,
                                size = NexusButtonSize.Compact,
                                leadingIcon = Icons.Default.BookmarkAdd,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                testTag = "adopt_template_${template.id}",
                                hapticEvent = RpgFeedbackEvent.QUEST_COMPLETE
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NexusButton(
                                text = "3D Form",
                                onClick = onOpen3DForm,
                                variant = NexusButtonVariant.Secondary,
                                size = NexusButtonSize.Compact,
                                leadingIcon = Icons.Default.ViewInAr,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                testTag = "open_3d_for_${template.id}"
                            )
                            NexusButton(
                                text = "Paired Diet",
                                onClick = onOpenPairedDiet,
                                variant = NexusButtonVariant.Outlined,
                                size = NexusButtonSize.Compact,
                                leadingIcon = Icons.Default.Restaurant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                testTag = "open_diet_for_${template.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCell(label: String, value: String, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.Start) {
        NexusTypography.MonoLabel(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (highlight) NexusHotRed else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

/**
 * Redesigned Full Detail Screen for any of the 50 real & anime templates,
 * including live embedded 3D Exercise Form Viewer, Life Dossier, Scaling Tiers,
 * 7-day weekly split, and paired diet blueprint.
 */
@Composable
fun TemplateDetailScreen(
    templateId: String,
    viewModel: NexusViewModel,
    onBack: () -> Unit,
    onBackToDashboard: (() -> Unit)? = null,
    onOpenDietPlan: (String) -> Unit,
    onOpen3DExercise: (String) -> Unit = {}
) {
    val profile by viewModel.profile.collectAsState()
    val template = remember(templateId) { AnimeTemplateCatalog.byId(templateId) }
    val pairedDiet = remember(template.pairedDietId) { DietCatalog.byId(template.pairedDietId) }
    val featured3d = remember(template.id) { Exercise3DCatalog.recommendedForTemplate(template) }
    val templateVisual = remember(template.id) { templateVisualThemeFor(template.id) }
    val isProtocolActive = profile.activeTemplateId.equals(template.id, ignoreCase = true)
    val protocolDossier = remember(template.id, profile.experienceLevel, profile.defaultRestSeconds) {
        AnimeProtocolEnrichment.dossierFor(
            template = template,
            experienceLevel = profile.experienceLevel,
            defaultRestSeconds = profile.defaultRestSeconds
        )
    }
    var selectedTier by remember { mutableStateOf("Beginner") }
    val tiers = listOf("Beginner", "Steady", "Hero")
    val drills = when (selectedTier) {
        "Steady" -> template.steadyScaling
        "Hero" -> template.heroScaling
        else -> template.beginnerScaling
    }

    val isDedicatedPoster = remember(template.id) { hasDedicatedPosterArtwork(template) }
    var showFullPosterDialog by remember { mutableStateOf(false) }

    if (showFullPosterDialog && isDedicatedPoster) {
        Dialog(
            onDismissRequest = { showFullPosterDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NexusInk.copy(alpha = 0.95f))
                    .clickable { showFullPosterDialog = false }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = template.posterRes),
                    contentDescription = "${template.name} full workout poster",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { showFullPosterDialog = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("close_full_poster_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close poster preview",
                        tint = NexusOffWhite
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("template_detail_screen_${template.id}"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("template_detail_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    NexusTypography.MonoLabel(
                        text = "ANIME PROTOCOL // ${template.focusTag.uppercase()}",
                        color = NexusHotRed
                    )
                    NexusTypography.Headline(text = template.name.uppercase())
                }
                if (onBackToDashboard != null) {
                    NexusButton(
                        text = "Dashboard",
                        onClick = onBackToDashboard,
                        variant = NexusButtonVariant.Ghost,
                        size = NexusButtonSize.Compact,
                        testTag = "template_detail_dashboard_btn"
                    )
                }
            }
        }

        // Full Unobstructed 2:3 FIT NESS Anime Poster Showcase Header
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(22.dp))
                        .then(if (isDedicatedPoster) Modifier.clickable { showFullPosterDialog = true } else Modifier),
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 6.dp,
                    border = BorderStroke(2.dp, templateVisual.accent),
                    color = templateVisual.stageDarkBg
                ) {
                    TemplateCoverArtwork(
                        template = template,
                        compact = false,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Clean Poster Meta & Expand Strip BELOW the poster (zero artwork obstruction)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = templateVisual.containerTint.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, templateVisual.accent.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            NexusTypography.MonoLabel(
                                text = "${template.lotCode} • ${template.weeklyDays} DAYS/WK • ${template.avgDurationMin} MIN",
                                color = templateVisual.accent
                            )
                            Text(
                                text = "${template.xpMark} • ${template.difficultyLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (isDedicatedPoster) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = templateVisual.accent,
                                modifier = Modifier
                                    .clickable { showFullPosterDialog = true }
                                    .testTag("expand_full_poster_btn")
                            ) {
                                NexusTypography.MonoLabel(
                                    text = "FULL POSTER",
                                    color = NexusOffWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Primary Actions, Dynamic Protocol Theme Activation & Summary
        item {
            NexusTypography.Body(text = template.summary)
            Spacer(Modifier.height(10.dp))
            NexusButton(
                text = if (isProtocolActive) {
                    "Active Protocol • ${templateVisual.auraName} Aura On"
                } else {
                    "Activate ${template.name} Theme & Aura"
                },
                onClick = { viewModel.activateAnimeProtocol(template) },
                variant = if (isProtocolActive) NexusButtonVariant.Secondary else NexusButtonVariant.Primary,
                leadingIcon = if (isProtocolActive) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                fullWidth = true,
                shape = RoundedCornerShape(12.dp),
                testTag = "detail_activate_protocol_btn",
                hapticEvent = RpgFeedbackEvent.WORLD_ACTIVATE
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NexusButton(
                    text = "Save to Routines",
                    onClick = { viewModel.adoptAnimeTemplateRoutine(template, selectedTier) },
                    variant = NexusButtonVariant.Primary,
                    leadingIcon = Icons.Default.BookmarkAdd,
                    shape = RectangleShape,
                    modifier = Modifier.weight(1f),
                    testTag = "detail_save_routine_btn",
                    hapticEvent = RpgFeedbackEvent.QUEST_COMPLETE
                )
                NexusButton(
                    text = "Apply 7-Day Plan",
                    onClick = { viewModel.applyAnimeTemplateToWeeklyPlan(template) },
                    variant = NexusButtonVariant.Secondary,
                    leadingIcon = Icons.Default.CalendarMonth,
                    shape = RectangleShape,
                    modifier = Modifier.weight(1f),
                    testTag = "detail_apply_planner_btn",
                    hapticEvent = RpgFeedbackEvent.QUEST_COMPLETE
                )
            }
        }

        // Character Power Dossier: Anime Origin, Character Story, Power Level & 4-Stat Bars
        item {
            EditorialSectionHeader(
                eyebrow = "ANIME ORIGIN // ${protocolDossier.animeOrigin.uppercase()}",
                title = "${protocolDossier.characterName.uppercase()} POWER DOSSIER"
            )
            Spacer(Modifier.height(8.dp))
            NexusCard(
                variant = NexusCardVariant.Accent,
                accentColor = templateVisual.accent,
                shape = RoundedCornerShape(18.dp),
                testTag = "protocol_character_dossier_card"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = templateVisual.accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, templateVisual.accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = protocolDossier.animeOrigin,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = templateVisual.accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = templateVisual.secondaryAccent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = templateVisual.auraName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = templateVisual.secondaryAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = protocolDossier.powerLevelLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = templateVisual.accent
                )
                Spacer(Modifier.height(6.dp))
                NexusTypography.Body(text = protocolDossier.characterStory, small = true)
                Spacer(Modifier.height(10.dp))
                ProtocolPowerStatBar("STRENGTH", protocolDossier.stats.strength, templateVisual.accent)
                Spacer(Modifier.height(6.dp))
                ProtocolPowerStatBar("SPEED", protocolDossier.stats.speed, templateVisual.secondaryAccent)
                Spacer(Modifier.height(6.dp))
                ProtocolPowerStatBar("ENDURANCE", protocolDossier.stats.endurance, NexusSage)
                Spacer(Modifier.height(6.dp))
                ProtocolPowerStatBar("WILLPOWER", protocolDossier.stats.willpower, NexusGold)
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = protocolDossier.powerRankScaleNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // Anime World Atmosphere Banner + Franchise Allies & Related Characters
        if (template.relatedCharacters.isNotEmpty()) {
            item {
                EditorialSectionHeader(
                    eyebrow = "${templateVisual.worldTitle.uppercase()} // ${templateVisual.missionLabel.uppercase()}",
                    title = "FRANCHISE ALLIES & RELATED CHARACTERS"
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = templateVisual.stageDarkBg,
                    border = BorderStroke(1.5.dp, templateVisual.accent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("franchise_allies_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        templateVisual.stageDarkBg,
                                        templateVisual.stageMidBg.copy(alpha = 0.92f)
                                    )
                                )
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${templateVisual.franchiseName} World",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = templateVisual.accent.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, templateVisual.stageGridColor.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = templateVisual.rankTitlePrefix.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = templateVisual.tertiaryGlow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "Supporting heroes from ${templateVisual.franchiseName} live right here inside this world—keeping your main catalog clean with 1 signature template per franchise.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        template.relatedCharacters.forEach { ally ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, templateVisual.stageGridColor.copy(alpha = 0.30f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = ally.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = ally.role.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = templateVisual.tertiaryGlow
                                        )
                                    }
                                    Text(
                                        text = ally.trainingSpecialty,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.84f)
                                    )
                                    Text(
                                        text = "Signature Drill: ${ally.signatureMove}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = templateVisual.stageGridColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Complete 10+ Exercise Blueprint (Home vs Gym Adaptable)
        item {
            val env = profile.trainingEnvironment
            EditorialSectionHeader(
                eyebrow = "${protocolDossier.exercises.size} EXERCISES • ${env.uppercase()} MODE • ${profile.defaultRestSeconds}S REST",
                title = "FULL TRAINING BLUEPRINT"
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = env != "gym",
                    onClick = { viewModel.updateSettings(mapOf("trainingEnvironment" to "home")) },
                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Home (Bodyweight)") },
                    modifier = Modifier.testTag("blueprint_mode_home")
                )
                FilterChip(
                    selected = env == "gym",
                    onClick = { viewModel.updateSettings(mapOf("trainingEnvironment" to "gym")) },
                    leadingIcon = { Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Gym (Equipment)") },
                    modifier = Modifier.testTag("blueprint_mode_gym")
                )
            }
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                protocolDossier.exercises.forEachIndexed { idx, ex ->
                    ProtocolExerciseBlueprintCard(
                        index = idx + 1,
                        exercise = ex,
                        trainingEnvironment = env,
                        accent = templateVisual.accent,
                        onOpen3D = { ex.mapped3dExerciseId?.let(onOpen3DExercise) },
                        onComplete = { viewModel.completeProtocolExercise(template.name, ex) }
                    )
                }
            }
        }

        // Live Interactive 3D Exercise Form Model right inside Template Detail
        item {
            EditorialSectionHeader(
                eyebrow = "LIVE 3D EXERCISE MODEL // DRAG TO ROTATE",
                title = "3D FORM: ${featured3d.name.uppercase()}",
                action = {
                    NexusButton(
                        text = "Full 3D Studio",
                        onClick = { onOpen3DExercise(featured3d.id) },
                        variant = NexusButtonVariant.Ghost,
                        size = NexusButtonSize.Compact,
                        leadingIcon = Icons.Default.ViewInAr,
                        testTag = "detail_open_3d_studio_btn"
                    )
                }
            )
            Spacer(Modifier.height(8.dp))
            Interactive3DExerciseViewer(
                exercise = featured3d,
                stageHeight = 250.dp,
                reducedMotion = profile.reducedMotion,
                showControls = true
            )
        }

        // Life Dossier (Story / Daily Rhythm / Adoptable Habits)
        item {
            val dossier = template.lifeDossier
            var lifeTab by remember { mutableIntStateOf(0) }

            EditorialSectionHeader(
                eyebrow = dossier.dossierLabel,
                title = dossier.archetypeTitle.uppercase()
            )
            Spacer(Modifier.height(8.dp))
            NexusCard(
                variant = NexusCardVariant.Accent,
                accentColor = template.accentColor,
                shape = RectangleShape,
                testTag = "template_life_dossier_card"
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RectangleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, NexusHotRed)
                ) {
                    Text(
                        text = "\"${dossier.signatureQuote}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                NexusTypography.Body(text = dossier.originSummary, small = true)
                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = lifeTab == 0,
                        onClick = { lifeTab = 0 },
                        label = { Text("Life Story") },
                        modifier = Modifier.testTag("life_dossier_tab_story")
                    )
                    FilterChip(
                        selected = lifeTab == 1,
                        onClick = { lifeTab = 1 },
                        label = { Text("Daily Life") },
                        modifier = Modifier.testTag("life_dossier_tab_timeline")
                    )
                    FilterChip(
                        selected = lifeTab == 2,
                        onClick = { lifeTab = 2 },
                        label = { Text("Life Habits") },
                        modifier = Modifier.testTag("life_dossier_tab_habits")
                    )
                }
                Spacer(Modifier.height(10.dp))

                when (lifeTab) {
                    0 -> {
                        dossier.chapters.forEachIndexed { idx, ch ->
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                NexusTypography.MonoLabel(text = ch.phaseLabel, color = NexusHotRed)
                                Spacer(Modifier.height(2.dp))
                                Text(ch.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                Text(ch.narrative, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (idx < dossier.chapters.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }
                        }
                    }

                    1 -> {
                        dossier.dailyTimeline.forEachIndexed { idx, beat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                NexusTypography.MonoLabel(
                                    text = beat.timeLabel,
                                    color = NexusHotRed,
                                    modifier = Modifier.width(74.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(beat.activity, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(beat.mindsetNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (idx < dossier.dailyTimeline.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }
                        }
                    }

                    else -> {
                        NexusTypography.MonoLabel(text = "REAL-LIFE LESSONS", color = NexusSage)
                        Spacer(Modifier.height(4.dp))
                        dossier.lifeLessons.forEachIndexed { idx, lesson ->
                            Text(
                                text = "0${idx + 1}. $lesson",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        NexusTypography.MonoLabel(text = "DAILY LIFE HABITS TO ADOPT", color = NexusHotRed)
                        Spacer(Modifier.height(4.dp))
                        dossier.lifeHabits.forEach { (title, desc) ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        NexusButton(
                            text = "Adopt Life Habits to Daily Tasks",
                            onClick = { viewModel.adoptTemplateLifeHabits(template) },
                            variant = NexusButtonVariant.Primary,
                            size = NexusButtonSize.Compact,
                            fullWidth = true,
                            leadingIcon = Icons.Default.TaskAlt,
                            shape = RectangleShape,
                            testTag = "adopt_life_habits_btn"
                        )
                    }
                }
            }
        }

        // Safe Scaling Tier Switcher
        item {
            EditorialSectionHeader(
                eyebrow = "ADAPTIVE VOLUME",
                title = "CHOOSE YOUR SCALING TIER"
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tiers.forEach { tier ->
                    FilterChip(
                        selected = selectedTier == tier,
                        onClick = { selectedTier = tier },
                        label = { Text(tier) },
                        modifier = Modifier.testTag("tier_chip_${tier.lowercase()}")
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            NexusCard(
                variant = NexusCardVariant.Default,
                shape = RectangleShape,
                accentColor = template.accentColor
            ) {
                drills.forEachIndexed { index, drill ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        NexusTypography.MonoLabel(
                            text = "0${index + 1}",
                            color = NexusHotRed
                        )
                        Spacer(Modifier.width(10.dp))
                        NexusTypography.Body(
                            text = drill,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (index < drills.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    }
                }
            }
        }

        // 7-Day Schedule Table
        item {
            EditorialSectionHeader(
                eyebrow = "WEEKLY RHYTHM",
                title = "7-DAY SPLIT (REST INCLUDED)"
            )
            Spacer(Modifier.height(8.dp))
            NexusCard(variant = NexusCardVariant.Default, shape = RectangleShape) {
                template.weeklySchedule.forEachIndexed { idx, day ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            NexusTypography.MonoLabel(
                                text = day.dayOfWeek,
                                color = if (day.restDay) NexusSky else NexusHotRed,
                                modifier = Modifier.width(42.dp)
                            )
                            Column {
                                Text(
                                    text = day.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (day.restDay) "Zero-guilt recovery day" else "${day.durationMin} min guided",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        CategoryPill(category = day.category)
                    }
                    if (idx < template.weeklySchedule.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
                    }
                }
            }
        }

        // Paired Balanced Diet Card
        item {
            EditorialSectionHeader(
                eyebrow = "PAIRED NUTRITION",
                title = pairedDiet.name.uppercase()
            )
            Spacer(Modifier.height(8.dp))
            NexusCard(
                variant = NexusCardVariant.Tonal,
                shape = RectangleShape,
                onClick = { onOpenDietPlan(pairedDiet.id) },
                testTag = "detail_open_paired_diet"
            ) {
                NexusTypography.MonoLabel(text = pairedDiet.dietTag.uppercase(), color = NexusSage)
                Spacer(Modifier.height(4.dp))
                NexusTypography.Body(text = pairedDiet.summary)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Pre-session: ${pairedDiet.preWorkoutFuel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))
                NexusButton(
                    text = "Open Full Diet Plan",
                    onClick = { onOpenDietPlan(pairedDiet.id) },
                    variant = NexusButtonVariant.Outlined,
                    size = NexusButtonSize.Compact,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                    shape = RectangleShape
                )
            }
        }

        item {
            SafetyCharterNotice()
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DietPlansListTab(
    viewModel: NexusViewModel,
    highlightedDietId: String?,
    onNavigateToPlanner: () -> Unit
) {
    var dietFilter by remember { mutableStateOf("All") }
    var preferVeg by remember { mutableStateOf(true) }
    val filters = listOf("All", "High-Protein", "Vegetarian", "Balanced", "Recovery")

    val plans = remember(dietFilter, highlightedDietId) {
        val base = if (dietFilter == "All") DietCatalog.plans
        else DietCatalog.plans.filter { it.dietTag == dietFilter }
        if (highlightedDietId != null) {
            base.sortedByDescending { it.id == highlightedDietId }
        } else {
            base
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("diet_plans_list"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "WHOLESOME DAILY FUEL // ZERO RESTRICTION",
                title = "BALANCED DIET PLANS",
                action = {
                    NexusButton(
                        text = "Planner",
                        onClick = onNavigateToPlanner,
                        variant = NexusButtonVariant.Ghost,
                        size = NexusButtonSize.Compact
                    )
                }
            )
            Spacer(Modifier.height(6.dp))
            NexusTypography.Body(
                text = "Simple, nourishing Indian & global home-cooked meals focused on energy, hydration, and recovery — never extreme dieting or calorie counting."
            )
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = preferVeg,
                    onClick = { preferVeg = true },
                    label = { Text("Vegetarian Options") },
                    modifier = Modifier.testTag("diet_toggle_veg")
                )
                FilterChip(
                    selected = !preferVeg,
                    onClick = { preferVeg = false },
                    label = { Text("Egg / Non-Veg Options") },
                    modifier = Modifier.testTag("diet_toggle_nonveg")
                )
            }
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filters.forEach { tag ->
                    FilterChip(
                        selected = dietFilter == tag,
                        onClick = { dietFilter = tag },
                        label = { Text(tag) },
                        modifier = Modifier.testTag("diet_filter_${tag.lowercase()}")
                    )
                }
            }
        }

        items(plans, key = { it.id }) { plan ->
            DietPlanCard(
                plan = plan,
                preferVeg = preferVeg,
                highlighted = plan.id == highlightedDietId,
                onAddHabitsToTasks = { viewModel.addDietHabitsToDailyTasks(plan) }
            )
        }

        item {
            SafetyCharterNotice()
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DietPlanCard(
    plan: DietPlanTemplate,
    preferVeg: Boolean,
    highlighted: Boolean,
    onAddHabitsToTasks: () -> Unit
) {
    NexusCard(
        variant = if (highlighted) NexusCardVariant.Accent else NexusCardVariant.Default,
        accentColor = if (highlighted) NexusHotRed else NexusSage,
        shape = RectangleShape,
        testTag = "diet_plan_card_${plan.id}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexusTypography.MonoLabel(text = "BALANCED FUEL", color = NexusHotRed)
            NexusTypography.MonoBadge(text = plan.dietTag, accentColor = NexusSage)
        }
        Spacer(Modifier.height(4.dp))
        NexusTypography.Headline(text = plan.name.uppercase())
        Spacer(Modifier.height(2.dp))
        NexusTypography.MonoLabel(
            text = "Paired: ${plan.pairedArchetype}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            uppercase = false
        )
        Spacer(Modifier.height(8.dp))
        NexusTypography.Body(text = plan.summary, small = true)
        Spacer(Modifier.height(10.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalDrink, contentDescription = null, tint = NexusSky, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Hydration: ${plan.hydrationGoal}", style = MaterialTheme.typography.bodySmall)
                }
                Text("Pre-Session: ${plan.preWorkoutFuel}", style = MaterialTheme.typography.bodySmall)
                Text("Post-Session: ${plan.postWorkoutFuel}", style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(12.dp))

        plan.meals.forEachIndexed { idx, meal ->
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    NexusTypography.MonoLabel(text = meal.timeLabel, color = NexusHotRed)
                    Text(meal.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (preferVeg) meal.vegOption else meal.eggOrNonVegOption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = meal.benefitNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (idx < plan.meals.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            }
        }

        Spacer(Modifier.height(12.dp))
        NexusButton(
            text = "Add Daily Meal Habits to Tasks",
            onClick = onAddHabitsToTasks,
            variant = NexusButtonVariant.Primary,
            size = NexusButtonSize.Compact,
            fullWidth = true,
            leadingIcon = Icons.Default.TaskAlt,
            shape = RectangleShape,
            testTag = "add_diet_habits_${plan.id}"
        )
    }
}

@Composable
private fun ProtocolPowerStatBar(
    label: String,
    value: Int,
    accent: Color
) {
    val clamped = value.coerceIn(0, 100)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexusTypography.MonoLabel(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            NexusTypography.MonoLabel(
                text = "$clamped / 100",
                color = accent
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { clamped / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = accent,
            trackColor = accent.copy(alpha = 0.16f)
        )
    }
}

@Composable
private fun ProtocolExerciseBlueprintCard(
    index: Int,
    exercise: ProtocolExerciseItem,
    trainingEnvironment: String,
    accent: Color,
    onOpen3D: () -> Unit,
    onComplete: () -> Unit
) {
    val displayTitle = exercise.displayName(trainingEnvironment)
    val indexLabel = index.toString().padStart(2, '0')
    var completedInSession by remember(exercise.id, trainingEnvironment) { mutableStateOf(false) }

    NexusCard(
        variant = if (completedInSession) NexusCardVariant.Tonal else NexusCardVariant.Default,
        accentColor = accent,
        shape = RoundedCornerShape(16.dp),
        testTag = "protocol_exercise_card_${exercise.id}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                ) {
                    NexusTypography.MonoLabel(
                        text = indexLabel,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                NexusTypography.MonoLabel(
                    text = exercise.typeLabel.uppercase(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = NexusGold.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, NexusGold.copy(alpha = 0.45f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    NexusTypography.MonoLabel(
                        text = "+${exercise.xpReward} XP",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = displayTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Text(
                    text = "${exercise.sets} sets × ${exercise.reps}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Rest ${exercise.restSeconds}s",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = "Target: ${exercise.targetMuscle}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = accent
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = exercise.formCue,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (exercise.mapped3dExerciseId != null) {
                NexusButton(
                    text = "3D Form",
                    onClick = onOpen3D,
                    variant = NexusButtonVariant.Outlined,
                    size = NexusButtonSize.Compact,
                    leadingIcon = Icons.Default.ViewInAr,
                    shape = RoundedCornerShape(10.dp),
                    testTag = "protocol_ex_3d_${exercise.id}"
                )
            }
            NexusButton(
                text = if (completedInSession) "Logged (+${exercise.xpReward} XP)" else "Complete (+${exercise.xpReward} XP)",
                onClick = {
                    completedInSession = true
                    onComplete()
                },
                variant = if (completedInSession) NexusButtonVariant.Secondary else NexusButtonVariant.Primary,
                size = NexusButtonSize.Compact,
                leadingIcon = Icons.Default.CheckCircle,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
                testTag = "protocol_ex_done_${exercise.id}"
            )
        }
    }
}
