package com.example.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnimeTemplateCatalog
import com.example.data.CharacterCatalog
import com.example.data.RankSystem
import com.example.data.rememberDeviceBatteryState
import com.example.ui.components.DeviceBatteryPill
import com.example.ui.components.NexusTypography
import com.example.ui.components.TemplateCoverArtwork
import com.example.ui.theme.NexusDarkLoam
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusTheme
import com.example.viewmodel.NexusViewModel

private data class DesktopSidebarEntry(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val tag: String,
    val isSelected: (currentRoute: String, currentTab: Int) -> Boolean
)

@Composable
internal fun DesktopWorkspaceTopBar(
    currentRoute: String,
    currentTemplatesTab: Int,
    totalXp: Int,
    isOnline: Boolean = true,
    onQuickNavigate: (String) -> Unit,
    onSwitchToMobile: () -> Unit
) {
    val rank = RankSystem.rankForXp(totalXp)
    val routeTitle = when {
        currentRoute.startsWith("home") -> "EDITORIAL HOME"
        currentRoute.startsWith("dashboard") -> "DASHBOARD"
        currentRoute.startsWith("library") -> "TRAINING LIBRARY"
        currentRoute.startsWith("session") -> "GUIDED SESSION"
        currentRoute.startsWith("templates_diet") -> if (currentTemplatesTab == 1) "DIET & FUEL PLANS" else "${AnimeTemplateCatalog.templates.size} TEMPLATES"
        currentRoute.startsWith("template_detail") -> "PROTOCOL DETAIL"
        currentRoute.startsWith("exercise_3d") -> "3D EXERCISE STUDIO"
        currentRoute.startsWith("community") -> "LEADERBOARD & PLAYER CHAT"
        currentRoute.startsWith("ai_coach") -> "GEMINI AI COACH"
        currentRoute.startsWith("plan") -> "WEEKLY PLANNER & ROUTINES"
        currentRoute.startsWith("heroes") || currentRoute.startsWith("character") -> "3D ANIME COMPANIONS"
        currentRoute.startsWith("daily_tasks") -> "DAILY TASKS"
        currentRoute.startsWith("ranks") -> "RANKS & ACHIEVEMENTS"
        currentRoute.startsWith("progress") -> "PROGRESS ANALYTICS"
        currentRoute.startsWith("settings") -> "SETTINGS"
        currentRoute.startsWith("profile") -> "PROFILE"
        currentRoute.startsWith("privacy_help") -> "PRIVACY & HELP"
        currentRoute.startsWith("admin") -> "ADMIN CONSOLE"
        else -> "WORKSPACE"
    }

    val battery by rememberDeviceBatteryState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NexusDarkLoam)
            .statusBarsPadding()
            .testTag("desktop_top_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DesktopWindows,
                    contentDescription = "Desktop Mode Active",
                    tint = NexusHotRed,
                    modifier = Modifier.size(18.dp)
                )
                NexusTypography.MonoLabel(
                    text = "FIT NESS • $routeTitle",
                    color = NexusOffWhite
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeviceBatteryPill(battery = battery)
                Surface(
                    shape = RectangleShape,
                    color = NexusInk,
                    border = BorderStroke(1.dp, if (isOnline) com.example.ui.theme.NexusSage else NexusHotRed)
                ) {
                    Text(
                        text = if (isOnline) "SYNCED" else "OFFLINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnline) com.example.ui.theme.NexusSage else NexusHotRed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RectangleShape,
                    color = NexusInk,
                    border = BorderStroke(1.dp, NexusGold),
                    modifier = Modifier.clickable { onQuickNavigate(AppDestination.Ranks.route) }
                ) {
                    Text(
                        text = "${rank.name.uppercase()} • $totalXp XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = NexusGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RectangleShape,
                    color = NexusInk,
                    border = BorderStroke(1.dp, NexusHotRed),
                    modifier = Modifier
                        .clickable(onClick = onSwitchToMobile)
                        .testTag("desktop_to_mobile_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Smartphone,
                            contentDescription = "Switch to Mobile Mode",
                            tint = NexusOffWhite,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "MOBILE",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusOffWhite
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = NexusHotRed.copy(alpha = 0.45f))
    }
}

@Composable
internal fun DesktopWorkspaceSidebar(
    currentRoute: String,
    currentTemplatesTab: Int,
    compact: Boolean,
    profileName: String,
    totalXp: Int,
    onNavigate: (String) -> Unit,
    onToggleMobileMode: () -> Unit
) {
    val sidebarWidth = if (compact) 72.dp else 226.dp
    val entries = listOf(
        DesktopSidebarEntry(
            route = AppDestination.Home.route,
            label = "Home Story",
            icon = Icons.Default.Explore,
            tag = "desk_nav_home",
            isSelected = { r, _ -> r == AppDestination.Home.route }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Dashboard.route,
            label = "Dashboard",
            icon = Icons.Default.Dashboard,
            tag = "desk_nav_dashboard",
            isSelected = { r, _ -> r == AppDestination.Dashboard.route }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Library.createRoute("all"),
            label = "Library",
            icon = Icons.Default.FitnessCenter,
            tag = "desk_nav_library",
            isSelected = { r, _ -> r.startsWith("library") || r.startsWith("session") }
        ),
        DesktopSidebarEntry(
            route = AppDestination.TemplatesAndDiet.createRoute(0),
            label = "${AnimeTemplateCatalog.templates.size} Templates",
            icon = Icons.Default.Style,
            tag = "desk_nav_templates",
            isSelected = { r, tab -> (r.startsWith("templates_diet") && tab == 0) || r.startsWith("template_detail") }
        ),
        DesktopSidebarEntry(
            route = AppDestination.TemplatesAndDiet.createRoute(1),
            label = "Diet & Fuel",
            icon = Icons.Default.Restaurant,
            tag = "desk_nav_diet",
            isSelected = { r, tab -> r.startsWith("templates_diet") && tab == 1 }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Exercise3D.createRoute("pushups"),
            label = "3D Exercise Model",
            icon = Icons.Default.ViewInAr,
            tag = "desk_nav_3d_exercise",
            isSelected = { r, _ -> r.startsWith("exercise_3d") }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Community.createRoute(0),
            label = "Leaderboard",
            icon = Icons.Default.EmojiEvents,
            tag = "desk_nav_leaderboard",
            isSelected = { r, _ -> r.startsWith("community") }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Community.createRoute(1),
            label = "Player Chat",
            icon = Icons.Default.Forum,
            tag = "desk_nav_player_chat",
            isSelected = { r, _ -> r.startsWith("community") }
        ),
        DesktopSidebarEntry(
            route = AppDestination.AiCoach.route,
            label = "AI Coach",
            icon = Icons.Default.AutoAwesome,
            tag = "desk_nav_coach",
            isSelected = { r, _ -> r == AppDestination.AiCoach.route }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Planner.createRoute(0),
            label = "Planner & Routines",
            icon = Icons.Default.CalendarMonth,
            tag = "desk_nav_plan",
            isSelected = { r, _ -> r.startsWith("plan") }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Characters.route,
            label = "3D Companions",
            icon = Icons.Default.Groups,
            tag = "desk_nav_heroes",
            isSelected = { r, _ -> r == AppDestination.Characters.route || r.startsWith("character") }
        ),
        DesktopSidebarEntry(
            route = AppDestination.DailyTasks.route,
            label = "Daily Tasks",
            icon = Icons.Default.TaskAlt,
            tag = "desk_nav_tasks",
            isSelected = { r, _ -> r == AppDestination.DailyTasks.route }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Ranks.route,
            label = "Ranks & Badges",
            icon = Icons.Default.EmojiEvents,
            tag = "desk_nav_ranks",
            isSelected = { r, _ -> r == AppDestination.Ranks.route }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Progress.route,
            label = "Progress",
            icon = Icons.Default.Assessment,
            tag = "desk_nav_progress",
            isSelected = { r, _ -> r == AppDestination.Progress.route }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Profile.route,
            label = "Profile",
            icon = Icons.Default.Person,
            tag = "desk_nav_profile",
            isSelected = { r, _ -> r == AppDestination.Profile.route }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Settings.route,
            label = "Settings",
            icon = Icons.Default.Settings,
            tag = "desk_nav_settings",
            isSelected = { r, _ -> r == AppDestination.Settings.route }
        ),
        DesktopSidebarEntry(
            route = AppDestination.PrivacyHelp.route,
            label = "Privacy & Help",
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            tag = "desk_nav_privacy",
            isSelected = { r, _ -> r == AppDestination.PrivacyHelp.route }
        ),
        DesktopSidebarEntry(
            route = AppDestination.Admin.route,
            label = "Admin",
            icon = Icons.Default.AdminPanelSettings,
            tag = "desk_nav_admin",
            isSelected = { r, _ -> r == AppDestination.Admin.route }
        )
    )

    Column(
        modifier = Modifier
            .width(sidebarWidth)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(vertical = 10.dp)
            .testTag("desktop_sidebar")
    ) {
        if (!compact) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                NexusTypography.MonoLabel(text = "WORKSPACE", color = NexusHotRed)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = profileName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$totalXp XP • ${RankSystem.rankForXp(totalXp).name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = NexusTheme.colors.cardBorder
            )
        }

        entries.forEach { entry ->
            val selected = entry.isSelected(currentRoute, currentTemplatesTab)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        if (selected) NexusHotRed.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
                    )
                    .clickable { onNavigate(entry.route) }
                    .padding(horizontal = if (compact) 0.dp else 14.dp)
                    .testTag(entry.tag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (compact) Arrangement.Center else Arrangement.Start
            ) {
                if (selected && !compact) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(24.dp)
                            .background(NexusHotRed)
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Icon(
                    imageVector = entry.icon,
                    contentDescription = entry.label,
                    tint = if (selected) NexusHotRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                if (!compact) {
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (compact) {
            Spacer(Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                IconButton(onClick = onToggleMobileMode) {
                    Icon(
                        imageVector = Icons.Default.Smartphone,
                        contentDescription = "Switch to Mobile Mode",
                        tint = NexusHotRed
                    )
                }
            }
        }
    }
}

@Composable
internal fun DesktopSupportingPane(
    viewModel: NexusViewModel,
    onOpenTemplate: (String) -> Unit,
    onOpenDiet: () -> Unit,
    onOpenCoach: () -> Unit,
    onOpenCommunity: (Int) -> Unit = {},
    onOpen3DExercise: (String) -> Unit = {}
) {
    val profile by viewModel.profile.collectAsState()
    val weeklyPlan by viewModel.weeklyPlan.collectAsState()
    val companion = CharacterCatalog.byKey(profile.selectedCharacterId)
    val featuredTemplates = listOf(
        AnimeTemplateCatalog.byId("mikasa_resolve"),
        AnimeTemplateCatalog.byId("yor_grace"),
        AnimeTemplateCatalog.byId("jinwoo_protocol")
    )

    Column(
        modifier = Modifier
            .width(280.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(16.dp)
            .testTag("desktop_supporting_pane"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        NexusTypography.MonoLabel(text = "DESKTOP HUD // LIVE CONTEXT", color = NexusHotRed)

        Surface(
            shape = RectangleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.5.dp, NexusTheme.colors.cardBorder)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = companion.portraitRes),
                    contentDescription = companion.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(companion.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${profile.totalXp} XP • ${profile.completedSessionsCount} logged",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        NexusTypography.MonoLabel(text = "FEATURED PROTOCOLS", color = MaterialTheme.colorScheme.onSurfaceVariant)
        featuredTemplates.forEach { tpl ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenTemplate(tpl.id) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, tpl.accentColor.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TemplateCoverArtwork(
                        template = tpl,
                        compact = true,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 44.dp, height = 66.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(tpl.franchiseName.ifBlank { tpl.inspiration }, style = MaterialTheme.typography.labelSmall, color = tpl.accentColor)
                        Text(tpl.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenDiet),
            shape = RectangleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, NexusTheme.colors.cardBorder)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Restaurant, contentDescription = null, tint = NexusHotRed, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("Open Balanced Diet Plans", style = MaterialTheme.typography.labelLarge)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCoach),
            shape = RectangleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, NexusHotRed)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NexusHotRed, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("Ask Gemini AI Coach", style = MaterialTheme.typography.labelLarge)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().clickable { onOpen3DExercise("pushups") },
            shape = RectangleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, NexusTheme.colors.cardBorder)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ViewInAr, contentDescription = null, tint = NexusHotRed, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("3D Exercise Model Studio", style = MaterialTheme.typography.labelLarge)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().clickable { onOpenCommunity(0) },
            shape = RectangleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, NexusTheme.colors.cardBorder)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = NexusGold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("Leaderboard & Player Chat", style = MaterialTheme.typography.labelLarge)
            }
        }

        NexusTypography.MonoLabel(
            text = "WEEKLY PLAN (${weeklyPlan.size} ITEMS)",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (weeklyPlan.isEmpty()) {
            Text(
                text = "Apply an anime template or add sessions to build your Mon–Sun schedule.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            weeklyPlan.take(4).forEach { item ->
                Text(
                    text = "${item.dayOfWeek}: ${item.title}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
