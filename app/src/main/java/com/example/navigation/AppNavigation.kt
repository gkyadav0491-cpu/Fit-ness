package com.example.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.AnimeTemplateCatalog
import com.example.data.AuthSessionStore
import com.example.data.DesktopPreferences
import com.example.data.DisplayLayoutMode
import com.example.data.LocalDesktopMode
import com.example.data.LocalIsOnline
import com.example.data.NexusAiService
import com.example.data.NexusRepository
import com.example.data.OfflineNetworkMonitor
import com.example.data.PendingSignUpDraft
import com.example.data.PersistedAuthSession
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.data.configureFirestoreOfflinePersistence
import com.example.data.getFirebaseAuthOrNull
import com.example.data.resolveStartupDestination
import com.example.data.signOutUser
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.notifications.DailyWorkoutReminderManager
import com.example.ui.components.LevelUpDialog
import com.example.ui.components.TopStatusAppInfoBar
import com.example.ui.components.WorkoutCelebrationDialog
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CharacterCollectionScreen
import com.example.ui.screens.CharacterDetailScreen
import com.example.ui.screens.CommunityHubScreen
import com.example.ui.screens.DailyTasksScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.Exercise3DStudioScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.LaunchSplashScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.NotificationOnboardingScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlannerAndRoutinesHubScreen
import com.example.ui.screens.PrivacyAndHelpScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressHistoryScreen
import com.example.ui.screens.RankAndAchievementsScreen
import com.example.ui.screens.SessionDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TemplateDetailScreen
import com.example.ui.screens.TemplatesAndDietScreen
import com.example.ui.screens.TrainingLibraryScreen
import com.example.ui.theme.NexusFitnessTheme
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusTheme
import com.example.viewmodel.NexusViewModel
import com.example.viewmodel.UserStatsViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

/**
 * Canonical Material 3 Window Size Classes driving Fit Ness's responsive navigation:
 * - COMPACT (< 600dp): Mobile bottom [NavigationBar]
 * - MEDIUM (600dp..839dp): Foldable / tablet [NavigationRail]
 * - EXPANDED (>= 840dp or explicit Desktop Mode): Full desktop sidebar, top HUD bar, & supporting pane
 */
enum class NexusWindowSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED;

    companion object {
        fun fromWidth(width: Dp): NexusWindowSizeClass = when {
            width >= 840.dp -> EXPANDED
            width >= 600.dp -> MEDIUM
            else -> COMPACT
        }
    }
}

/**
 * Canonical destination hierarchy for Fit Ness covering Auth, Home, Dashboard,
 * AI Coach, Library, Anime Protocols & Diet, Planner, Companions, and all secondary modules.
 */
sealed class AppDestination(val route: String) {
    data object Home : AppDestination("home")
    data object Auth : AppDestination("auth")
    data object Dashboard : AppDestination("dashboard")
    data object AiCoach : AppDestination("ai_coach")
    data object Library : AppDestination("library/{category}") {
        const val ARG_CATEGORY = "category"
        fun createRoute(category: String = "all"): String = "library/$category"
    }
    data object SessionDetail : AppDestination("session/{sessionId}") {
        const val ARG_SESSION_ID = "sessionId"
        fun createRoute(sessionId: String): String = "session/$sessionId"
    }
    data object TemplatesAndDiet : AppDestination("templates_diet/{tab}?dietId={dietId}") {
        const val ARG_TAB = "tab"
        const val ARG_DIET_ID = "dietId"
        fun createRoute(tab: Int = 0, dietId: String? = null): String =
            if (dietId.isNullOrBlank()) "templates_diet/$tab"
            else "templates_diet/$tab?dietId=$dietId"
    }
    data object TemplateDetail : AppDestination("template_detail/{templateId}") {
        const val ARG_TEMPLATE_ID = "templateId"
        fun createRoute(templateId: String): String = "template_detail/$templateId"
    }
    data object Planner : AppDestination("plan/{tab}") {
        const val ARG_TAB = "tab"
        fun createRoute(tab: Int = 0): String = "plan/$tab"
    }
    data object Characters : AppDestination("heroes")
    data object CharacterDetail : AppDestination("character/{charKey}") {
        const val ARG_CHAR_KEY = "charKey"
        fun createRoute(charKey: String): String = "character/$charKey"
    }
    data object DailyTasks : AppDestination("daily_tasks")
    data object Ranks : AppDestination("ranks")
    data object Progress : AppDestination("progress")
    data object Profile : AppDestination("profile")
    data object Settings : AppDestination("settings")
    data object PrivacyHelp : AppDestination("privacy_help")
    data object Admin : AppDestination("admin")
    data object Community : AppDestination("community/{tab}") {
        const val ARG_TAB = "tab"
        fun createRoute(tab: Int = 0): String = "community/$tab"
    }
    data object Exercise3D : AppDestination("exercise_3d/{exerciseId}") {
        const val ARG_EXERCISE_ID = "exerciseId"
        fun createRoute(exerciseId: String = "pushups"): String = "exercise_3d/$exerciseId"
    }
    data object More : AppDestination("more")
}

data class PrimaryNavItem(
    val route: String,
    val matchPrefix: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private enum class PreAuthStage {
    SPLASH,
    LANDING,
    AUTH,
    PRIVACY
}

/**
 * Root responsive navigation entry point for Fit Ness.
 * Enforces the strict 5-stage launch flow:
 * 1. SPLASH (~1.8s animated Fit Ness splash)
 * 2. LANDING (Awakening Story)
 * 3. AUTH (Strict Sign-In / Sign-Up, zero auto-login bypass)
 * 4. ONBOARDING (Launch Customization Questionnaire + Muscular Anime Avatar)
 * 5. DASHBOARD (Unlocked only after Auth + Onboarding)
 */
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val firebaseAuth = remember(context) { getFirebaseAuthOrNull(context) }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    val layoutMode by remember(context) { DesktopPreferences.layoutModeFlow(context) }
        .collectAsStateWithLifecycle(initialValue = DisplayLayoutMode.AUTO)
    val isOnline by remember(context) { OfflineNetworkMonitor.observeIsOnline(context) }
        .collectAsStateWithLifecycle(initialValue = OfflineNetworkMonitor.isOnlineNow(context))

    var splashFinished by remember { mutableStateOf(false) }
    var preAuthStage by remember { mutableStateOf(PreAuthStage.LANDING) }
    val initialSavedSession = remember(context) { AuthSessionStore.loadSession(context) }
    var notificationOnboardingDone by remember(context) {
        mutableStateOf(DailyWorkoutReminderManager.isOnboardingPromptCompleted(context))
    }

    // Background auth check while Splash runs: restore returning sessions silently
    LaunchedEffect(firebaseAuth, credentialManager) {
        if (firebaseAuth != null) {
            val activeUser = firebaseAuth.currentUser
            if (activeUser != null) {
                AuthSessionStore.saveSession(
                    context = context,
                    session = PersistedAuthSession(
                        uid = activeUser.uid,
                        displayName = activeUser.displayName.orEmpty(),
                        avatarKey = initialSavedSession?.takeIf { it.uid == activeUser.uid }?.avatarKey ?: "kuro",
                        activeTemplateId = initialSavedSession?.takeIf { it.uid == activeUser.uid }?.activeTemplateId ?: "jinwoo_protocol",
                        totalXp = initialSavedSession?.takeIf { it.uid == activeUser.uid }?.totalXp ?: 0,
                        onboardingCompleted = initialSavedSession?.takeIf { it.uid == activeUser.uid }?.onboardingCompleted ?: false,
                        isStandaloneSession = false
                    )
                )
            } else if (initialSavedSession != null && !initialSavedSession.isStandaloneSession && credentialManager != null) {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {},
                    onUnauthenticated = {},
                    scope = scope
                )
            }
        }
    }

    // Stage 1: Launch Splash Animation (always runs on cold start in strict Light Theme)
    if (!splashFinished) {
        val splashTemplateId = initialSavedSession?.activeTemplateId?.ifBlank { "jinwoo_protocol" } ?: "jinwoo_protocol"
        NexusFitnessTheme(darkTheme = false, activeTemplateId = splashTemplateId) {
            LaunchSplashScreen(onSplashFinished = { splashFinished = true })
        }
        return
    }

    // First-Launch Notification Onboarding (shown strictly ONCE; never re-prompts)
    if (!notificationOnboardingDone) {
        val onboardingTemplateId = initialSavedSession?.activeTemplateId?.ifBlank { "jinwoo_protocol" } ?: "jinwoo_protocol"
        NexusFitnessTheme(darkTheme = false, activeTemplateId = onboardingTemplateId) {
            NotificationOnboardingScreen(
                onFinished = { notificationOnboardingDone = true }
            )
        }
        return
    }

    // Standalone APK builds without google-services.json persist sessions locally via AuthSessionStore.
    if (firebaseAuth == null) {
        val savedAtStartup = remember(context) { AuthSessionStore.loadSession(context) }
        val startupDest = remember(savedAtStartup) {
            resolveStartupDestination(
                hasAuthenticatedSession = savedAtStartup != null,
                onboardingCompleted = savedAtStartup?.onboardingCompleted == true
            )
        }
        var localSignedIn by remember {
            mutableStateOf(startupDest != com.example.data.StartupDestination.LANDING_AUTH)
        }
        var localSetupPending by remember {
            mutableStateOf(startupDest == com.example.data.StartupDestination.ONBOARDING)
        }

        CompositionLocalProvider(LocalIsOnline provides isOnline) {
            if (!localSignedIn) {
                NexusFitnessTheme(darkTheme = false, activeTemplateId = "jinwoo_protocol") {
                    CompositionLocalProvider(LocalStrings provides stringsFor("en")) {
                        when (preAuthStage) {
                            PreAuthStage.AUTH -> {
                                BackHandler { preAuthStage = PreAuthStage.LANDING }
                                AuthScreen(
                                    onAuthSuccess = {
                                        val draft = PendingSignUpDraft.peek()
                                        val existing = AuthSessionStore.loadSession(context)
                                        val alreadyDone = existing?.onboardingCompleted == true
                                        AuthSessionStore.saveSession(
                                            context = context,
                                            session = PersistedAuthSession(
                                                uid = "local_standalone_user",
                                                displayName = draft?.displayName?.takeIf { it.isNotBlank() }
                                                    ?: existing?.displayName?.takeIf { it.isNotBlank() }
                                                    ?: "Athlete",
                                                avatarKey = existing?.avatarKey ?: "kuro",
                                                activeTemplateId = existing?.activeTemplateId ?: "jinwoo_protocol",
                                                totalXp = existing?.totalXp ?: 0,
                                                onboardingCompleted = alreadyDone,
                                                isStandaloneSession = true
                                            )
                                        )
                                        localSetupPending = !alreadyDone
                                        localSignedIn = true
                                    },
                                    onBackToLanding = { preAuthStage = PreAuthStage.LANDING },
                                    allowLocalFallback = true
                                )
                            }
                            PreAuthStage.PRIVACY -> {
                                BackHandler { preAuthStage = PreAuthStage.LANDING }
                                Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { pad ->
                                    Box(modifier = Modifier.padding(pad)) {
                                        PrivacyAndHelpScreen(viewModel = null)
                                    }
                                }
                            }
                            else -> {
                                LandingScreen(
                                    isSignedIn = false,
                                    reducedMotion = false,
                                    onStartJourney = { preAuthStage = PreAuthStage.AUTH },
                                    onOpenSignIn = { preAuthStage = PreAuthStage.AUTH },
                                    onOpenChapter = { preAuthStage = PreAuthStage.AUTH },
                                    onOpenTemplate = { preAuthStage = PreAuthStage.AUTH },
                                    onOpenDiet = { preAuthStage = PreAuthStage.AUTH },
                                    onOpenPrivacyHelp = { preAuthStage = PreAuthStage.PRIVACY }
                                )
                            }
                        }
                    }
                }
            } else {
                key("local_standalone_user") {
                    val viewModel: NexusViewModel = viewModel(
                        key = "local_standalone_user",
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY])
                                NexusViewModel(
                                    repository = NexusRepository(
                                        db = null,
                                        auth = null,
                                        isOnlineProvider = { OfflineNetworkMonitor.isOnlineNow(app) },
                                        localContext = app
                                    ),
                                    aiService = NexusAiService(),
                                    currentUserId = "local_standalone_user",
                                    defaultDisplayName = "Athlete",
                                    appContext = app
                                )
                            }
                        }
                    )
                    AuthenticatedAppNavigation(
                        viewModel = viewModel,
                        layoutMode = layoutMode,
                        isOnline = isOnline,
                        forceOnboarding = localSetupPending,
                        onOnboardingDone = { localSetupPending = false },
                        onChangeLayoutMode = { newMode ->
                            scope.launch { DesktopPreferences.setLayoutMode(context, newMode) }
                        },
                        onSignOut = {
                            AuthSessionStore.clearSession(context)
                            localSignedIn = false
                            localSetupPending = false
                            preAuthStage = PreAuthStage.AUTH
                        }
                    )
                }
            }
        }
        return
    }

    val authStateFlow = remember(firebaseAuth) { firebaseAuth.authStateFlow() }
    val currentUser by authStateFlow
        .collectAsStateWithLifecycle(initialValue = firebaseAuth.currentUser)

    CompositionLocalProvider(LocalIsOnline provides isOnline) {
        val user = currentUser
        if (user == null) {
            NexusFitnessTheme(darkTheme = false, activeTemplateId = "jinwoo_protocol") {
                CompositionLocalProvider(LocalStrings provides stringsFor("en")) {
                    when (preAuthStage) {
                        PreAuthStage.AUTH -> {
                            BackHandler { preAuthStage = PreAuthStage.LANDING }
                            AuthScreen(
                                onAuthSuccess = {},
                                onBackToLanding = { preAuthStage = PreAuthStage.LANDING }
                            )
                        }
                        PreAuthStage.PRIVACY -> {
                            BackHandler { preAuthStage = PreAuthStage.LANDING }
                            Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { pad ->
                                Box(modifier = Modifier.padding(pad)) {
                                    PrivacyAndHelpScreen(viewModel = null)
                                }
                            }
                        }
                        else -> {
                            LandingScreen(
                                isSignedIn = false,
                                reducedMotion = false,
                                onStartJourney = { preAuthStage = PreAuthStage.AUTH },
                                onOpenSignIn = { preAuthStage = PreAuthStage.AUTH },
                                onOpenChapter = { preAuthStage = PreAuthStage.AUTH },
                                onOpenTemplate = { preAuthStage = PreAuthStage.AUTH },
                                onOpenDiet = { preAuthStage = PreAuthStage.AUTH },
                                onOpenPrivacyHelp = { preAuthStage = PreAuthStage.PRIVACY }
                            )
                        }
                    }
                }
            }
        } else {
            key(user.uid) {
                val viewModel: NexusViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val dbId = app.getString(R.string.firestore_database_id)
                            val db = runCatching { FirebaseFirestore.getInstance(dbId) }.getOrNull()
                            db?.let { configureFirestoreOfflinePersistence(it) }
                            NexusViewModel(
                                repository = NexusRepository(
                                    db = db,
                                    auth = firebaseAuth,
                                    isOnlineProvider = { OfflineNetworkMonitor.isOnlineNow(app) },
                                    localContext = app
                                ),
                                aiService = NexusAiService(),
                                currentUserId = user.uid,
                                defaultDisplayName = user.displayName ?: "Athlete",
                                appContext = app
                            )
                        }
                    }
                )
                AuthenticatedAppNavigation(
                    viewModel = viewModel,
                    layoutMode = layoutMode,
                    isOnline = isOnline,
                    onChangeLayoutMode = { newMode ->
                        scope.launch { DesktopPreferences.setLayoutMode(context, newMode) }
                    },
                    onSignOut = {
                        signOutUser(credentialManager, scope, context = context) {
                            preAuthStage = PreAuthStage.AUTH
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedAppNavigation(
    viewModel: NexusViewModel,
    layoutMode: DisplayLayoutMode,
    isOnline: Boolean,
    forceOnboarding: Boolean = false,
    onOnboardingDone: () -> Unit = {},
    onChangeLayoutMode: (DisplayLayoutMode) -> Unit,
    onSignOut: () -> Unit
) {
    val profile by viewModel.profile.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val profileLoaded by viewModel.profileLoaded.collectAsState()
    val statusBanner by viewModel.statusBanner.collectAsState()
    val levelUpRank by viewModel.levelUpRank.collectAsState()
    val levelUpEvent by viewModel.levelUpEvent.collectAsState()
    val workoutCelebration by viewModel.workoutCelebration.collectAsState()
    val showLaunchQuestionnaire by viewModel.showLaunchQuestionnaire.collectAsState()

    val userStatsViewModel: UserStatsViewModel = viewModel(
        key = "user_stats_${viewModel.currentUserId}"
    )

    LaunchedEffect(profile, sessions) {
        userStatsViewModel.syncFromSessions(profile, sessions)
    }

    val strings = remember(profile.language) { stringsFor(profile.language) }
    val activeTemplate = remember(profile.activeTemplateId) {
        AnimeTemplateCatalog.byId(profile.activeTemplateId)
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestination.Dashboard.route
    val currentTemplatesTab = backStackEntry?.arguments?.getInt(AppDestination.TemplatesAndDiet.ARG_TAB) ?: 0

    LaunchedEffect(statusBanner) {
        statusBanner?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearBanner()
        }
    }

    NexusFitnessTheme(
        darkTheme = profile.darkMode,
        activeTemplateId = profile.activeTemplateId
    ) {
        CompositionLocalProvider(LocalStrings provides strings) {
            val activeCelebration = workoutCelebration
            val activeLevelUp = levelUpRank
            val activeLevelUpEvent = levelUpEvent
            if (activeCelebration != null) {
                WorkoutCelebrationDialog(
                    event = activeCelebration,
                    reducedMotion = profile.reducedMotion,
                    onDismiss = { viewModel.dismissWorkoutCelebration() }
                )
            } else if (activeLevelUpEvent != null || activeLevelUp != null) {
                LevelUpDialog(
                    newRankName = activeLevelUp.orEmpty(),
                    event = activeLevelUpEvent,
                    heroPosterRes = activeTemplate.posterRes,
                    reducedMotion = profile.reducedMotion,
                    onDismiss = { viewModel.dismissLevelUp() }
                )
            }

            if ((profileLoaded && !profile.onboardingDone) || forceOnboarding || showLaunchQuestionnaire) {
                OnboardingScreen(
                    initialProfile = profile,
                    isEditingFromSettings = showLaunchQuestionnaire && profile.onboardingDone && !forceOnboarding,
                    onCancel = { viewModel.dismissLaunchQuestionnaire() },
                    onComplete = { name, lang, exp, goal, env, modes, dur, restSec, days, avoid, templateId, starter, avatarKey ->
                        viewModel.completeOnboarding(
                            displayName = name,
                            language = lang,
                            experienceLevel = exp,
                            preferredModes = modes,
                            preferredDurationMin = dur,
                            avoidMovements = avoid,
                            starterCharacterKey = starter,
                            fitnessGoal = goal,
                            trainingEnvironment = env,
                            preferredWorkoutDays = days,
                            defaultRestSeconds = restSec,
                            activeTemplateId = templateId,
                            avatarKey = avatarKey
                        )
                        onOnboardingDone()
                    }
                )
                return@CompositionLocalProvider
            }

            // 5 clean primary bottom navigation tabs
            val primaryNavItems = listOf(
                PrimaryNavItem(
                    route = AppDestination.Dashboard.route,
                    matchPrefix = AppDestination.Dashboard.route,
                    label = strings.navDashboard,
                    selectedIcon = Icons.Filled.Dashboard,
                    unselectedIcon = Icons.Outlined.Dashboard,
                    testTag = "nav_dashboard"
                ),
                PrimaryNavItem(
                    route = AppDestination.TemplatesAndDiet.createRoute(0),
                    matchPrefix = "templates_diet",
                    label = "Protocols",
                    selectedIcon = Icons.Filled.Style,
                    unselectedIcon = Icons.Outlined.Style,
                    testTag = "nav_templates"
                ),
                PrimaryNavItem(
                    route = AppDestination.Library.createRoute("all"),
                    matchPrefix = "library",
                    label = "Workout",
                    selectedIcon = Icons.Filled.FitnessCenter,
                    unselectedIcon = Icons.Outlined.FitnessCenter,
                    testTag = "nav_library"
                ),
                PrimaryNavItem(
                    route = AppDestination.AiCoach.route,
                    matchPrefix = AppDestination.AiCoach.route,
                    label = strings.navCoach,
                    selectedIcon = Icons.Filled.AutoAwesome,
                    unselectedIcon = Icons.Outlined.AutoAwesome,
                    testTag = "nav_ai_coach"
                ),
                PrimaryNavItem(
                    route = AppDestination.Profile.route,
                    matchPrefix = AppDestination.Profile.route,
                    label = strings.profile,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    testTag = "nav_profile"
                )
            )

            // Guaranteed deadlock-free return to Dashboard from any screen or sub-view
            val goToDashboard: () -> Unit = {
                viewModel.dismissLaunchQuestionnaire()
                viewModel.dismissLevelUp()
                viewModel.dismissWorkoutCelebration()
                val popped = navController.popBackStack(AppDestination.Dashboard.route, inclusive = false)
                if (!popped) {
                    navController.navigate(AppDestination.Dashboard.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            val navigateTopLevel: (String) -> Unit = { route ->
                if (route == AppDestination.Dashboard.route) {
                    goToDashboard()
                } else {
                    navController.navigate(route) {
                        popUpTo(AppDestination.Dashboard.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            }

            val showNavigationChrome = currentRoute != AppDestination.Home.route

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val windowSizeClass = NexusWindowSizeClass.fromWidth(maxWidth)
                val isDesktopMode = when (layoutMode) {
                    DisplayLayoutMode.DESKTOP -> true
                    DisplayLayoutMode.MOBILE -> false
                    DisplayLayoutMode.AUTO -> windowSizeClass == NexusWindowSizeClass.EXPANDED
                }
                val useMediumRail = !isDesktopMode &&
                    layoutMode == DisplayLayoutMode.AUTO &&
                    windowSizeClass == NexusWindowSizeClass.MEDIUM
                val useCompactBottomBar = !isDesktopMode && !useMediumRail
                val showSupportingPane = isDesktopMode && maxWidth >= 960.dp && showNavigationChrome
                val compactSidebar = isDesktopMode && maxWidth < 600.dp

                val toggleDesktopQuick: () -> Unit = {
                    val next = if (isDesktopMode) DisplayLayoutMode.MOBILE else DisplayLayoutMode.DESKTOP
                    onChangeLayoutMode(next)
                }

                CompositionLocalProvider(LocalDesktopMode provides isDesktopMode) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = if (showNavigationChrome) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
                        topBar = {
                            if (showNavigationChrome) {
                                Column {
                                    if (isDesktopMode) {
                                        DesktopWorkspaceTopBar(
                                            currentRoute = currentRoute,
                                            currentTemplatesTab = currentTemplatesTab,
                                            totalXp = profile.totalXp,
                                            isOnline = isOnline,
                                            onQuickNavigate = { route ->
                                                if (route == AppDestination.Dashboard.route) goToDashboard()
                                                else navController.navigate(route) { launchSingleTop = true }
                                            },
                                            onSwitchToMobile = { onChangeLayoutMode(DisplayLayoutMode.MOBILE) }
                                        )
                                    } else {
                                        TopStatusAppInfoBar(
                                            isOnline = isOnline,
                                            avatarKey = profile.avatarKey,
                                            onOpenTimetable = {
                                                navController.navigate(AppDestination.Planner.createRoute(0)) {
                                                    launchSingleTop = true
                                                }
                                            },
                                            onOpenProfile = {
                                                navigateTopLevel(AppDestination.Profile.route)
                                            }
                                        )
                                    }
                                    if (!isOnline) {
                                        OfflineStatusStrip()
                                    }
                                }
                            }
                        },
                        bottomBar = {
                            if (useCompactBottomBar && showNavigationChrome) {
                                NavigationBar(
                                    windowInsets = WindowInsets.navigationBars,
                                    modifier = Modifier.testTag("bottom_nav_bar")
                                ) {
                                    primaryNavItems.forEach { item ->
                                        val selected = isPrimaryNavSelected(currentRoute, item.matchPrefix)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTopLevel(item.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = { Text(item.label, maxLines = 1) },
                                            modifier = Modifier.testTag(item.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (isDesktopMode && showNavigationChrome) {
                                DesktopWorkspaceSidebar(
                                    currentRoute = currentRoute,
                                    currentTemplatesTab = currentTemplatesTab,
                                    compact = compactSidebar,
                                    profileName = profile.displayName,
                                    totalXp = profile.totalXp,
                                    onNavigate = { route ->
                                        if (route == AppDestination.Dashboard.route) goToDashboard()
                                        else navController.navigate(route) { launchSingleTop = true }
                                    },
                                    onToggleMobileMode = { onChangeLayoutMode(DisplayLayoutMode.MOBILE) }
                                )
                                VerticalDivider(thickness = 1.dp, color = NexusTheme.colors.cardBorder)
                            } else if (useMediumRail && showNavigationChrome) {
                                NavigationRail(
                                    windowInsets = WindowInsets.navigationBars,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .testTag("medium_nav_rail"),
                                    header = {
                                        IconButton(
                                            onClick = { onChangeLayoutMode(DisplayLayoutMode.DESKTOP) },
                                            modifier = Modifier.testTag("rail_enter_desktop_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DesktopWindows,
                                                contentDescription = "Enter Desktop Mode",
                                                tint = NexusHotRed
                                            )
                                        }
                                    }
                                ) {
                                    primaryNavItems.forEach { item ->
                                        val selected = isPrimaryNavSelected(currentRoute, item.matchPrefix)
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { navigateTopLevel(item.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = { Text(item.label, maxLines = 1) }
                                        )
                                    }
                                }
                                VerticalDivider(thickness = 1.dp, color = NexusTheme.colors.cardBorder)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                AppNavHost(
                                    navController = navController,
                                    viewModel = viewModel,
                                    userStatsViewModel = userStatsViewModel,
                                    reducedMotion = profile.reducedMotion,
                                    isDesktopMode = isDesktopMode,
                                    layoutMode = layoutMode,
                                    onChangeLayoutMode = onChangeLayoutMode,
                                    onToggleDesktopQuick = toggleDesktopQuick,
                                    onNavigateTopLevel = navigateTopLevel,
                                    onBackToDashboard = goToDashboard,
                                    onSignOut = onSignOut
                                )
                            }

                            if (showSupportingPane) {
                                VerticalDivider(thickness = 1.dp, color = NexusTheme.colors.cardBorder)
                                DesktopSupportingPane(
                                    viewModel = viewModel,
                                    onOpenTemplate = { id ->
                                        navController.navigate(AppDestination.TemplateDetail.createRoute(id))
                                    },
                                    onOpenDiet = {
                                        navController.navigate(AppDestination.TemplatesAndDiet.createRoute(1))
                                    },
                                    onOpenCoach = {
                                        navigateTopLevel(AppDestination.AiCoach.route)
                                    },
                                    onOpenCommunity = { tab ->
                                        navController.navigate(AppDestination.Community.createRoute(tab))
                                    },
                                    onOpen3DExercise = { exId ->
                                        navController.navigate(AppDestination.Exercise3D.createRoute(exId))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppNavHost(
    navController: NavHostController,
    viewModel: NexusViewModel,
    userStatsViewModel: UserStatsViewModel,
    reducedMotion: Boolean,
    isDesktopMode: Boolean,
    layoutMode: DisplayLayoutMode,
    onChangeLayoutMode: (DisplayLayoutMode) -> Unit,
    onToggleDesktopQuick: () -> Unit,
    onNavigateTopLevel: (String) -> Unit,
    onBackToDashboard: () -> Unit,
    onSignOut: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.Dashboard.route,
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = if (isDesktopMode) 1360.dp else 840.dp)
    ) {
        composable(AppDestination.Home.route) {
            LandingScreen(
                isSignedIn = true,
                reducedMotion = reducedMotion,
                onStartJourney = { onNavigateTopLevel(AppDestination.Dashboard.route) },
                onOpenChapter = { chapter ->
                    when (chapter) {
                        "begin" -> navController.navigate(AppDestination.Library.createRoute("yoga"))
                        "build" -> navController.navigate(AppDestination.TemplatesAndDiet.createRoute(0))
                        "restore" -> navController.navigate(AppDestination.Library.createRoute("recovery"))
                        else -> onNavigateTopLevel(AppDestination.Dashboard.route)
                    }
                },
                onOpenTemplate = { id -> navController.navigate(AppDestination.TemplateDetail.createRoute(id)) },
                onOpenDiet = { navController.navigate(AppDestination.TemplatesAndDiet.createRoute(1)) },
                onOpenPrivacyHelp = { navController.navigate(AppDestination.PrivacyHelp.route) }
            )
        }

        composable(AppDestination.Dashboard.route) {
            DashboardScreen(
                viewModel = viewModel,
                userStatsViewModel = userStatsViewModel,
                onOpenSession = { id -> navController.navigate(AppDestination.SessionDetail.createRoute(id)) },
                onOpenAiCoach = { onNavigateTopLevel(AppDestination.AiCoach.route) },
                onOpenMode = { mode -> navController.navigate(AppDestination.Library.createRoute(mode)) },
                onOpenPlanner = { navController.navigate(AppDestination.Planner.createRoute(0)) },
                onOpenTasks = { navController.navigate(AppDestination.DailyTasks.route) },
                onOpenCharacters = { navController.navigate(AppDestination.Characters.route) },
                onOpenRanks = { navController.navigate(AppDestination.Ranks.route) },
                onOpenLanding = { navController.navigate(AppDestination.Home.route) },
                onOpenTemplatesHub = { onNavigateTopLevel(AppDestination.TemplatesAndDiet.createRoute(0)) },
                onOpenDietHub = { navController.navigate(AppDestination.TemplatesAndDiet.createRoute(1)) },
                onOpenTemplateDetail = { id -> navController.navigate(AppDestination.TemplateDetail.createRoute(id)) },
                onOpenCommunity = { tab -> navController.navigate(AppDestination.Community.createRoute(tab)) },
                onOpen3DExercise = { exId -> navController.navigate(AppDestination.Exercise3D.createRoute(exId)) },
                isDesktopMode = isDesktopMode,
                onToggleDesktopMode = onToggleDesktopQuick
            )
        }

        composable(
            route = AppDestination.Library.route,
            arguments = listOf(
                navArgument(AppDestination.Library.ARG_CATEGORY) {
                    type = NavType.StringType
                    defaultValue = "all"
                }
            )
        ) { entry ->
            val category = entry.arguments?.getString(AppDestination.Library.ARG_CATEGORY) ?: "all"
            TrainingLibraryScreen(
                viewModel = viewModel,
                initialCategory = category,
                onOpenSession = { id -> navController.navigate(AppDestination.SessionDetail.createRoute(id)) }
            )
        }

        composable(
            route = AppDestination.SessionDetail.route,
            arguments = listOf(
                navArgument(AppDestination.SessionDetail.ARG_SESSION_ID) { type = NavType.StringType }
            )
        ) { entry ->
            val id = entry.arguments?.getString(AppDestination.SessionDetail.ARG_SESSION_ID) ?: "mobility_flow"
            SessionDetailScreen(
                sessionId = id,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpen3DExercise = { exId -> navController.navigate(AppDestination.Exercise3D.createRoute(exId)) }
            )
        }

        composable(
            route = AppDestination.TemplatesAndDiet.route,
            arguments = listOf(
                navArgument(AppDestination.TemplatesAndDiet.ARG_TAB) {
                    type = NavType.IntType
                    defaultValue = 0
                },
                navArgument(AppDestination.TemplatesAndDiet.ARG_DIET_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { entry ->
            val tab = entry.arguments?.getInt(AppDestination.TemplatesAndDiet.ARG_TAB) ?: 0
            val dietId = entry.arguments?.getString(AppDestination.TemplatesAndDiet.ARG_DIET_ID)
            TemplatesAndDietScreen(
                viewModel = viewModel,
                initialTab = tab,
                initialDietId = dietId,
                onOpenTemplateDetail = { id -> navController.navigate(AppDestination.TemplateDetail.createRoute(id)) },
                onOpen3DExercise = { exId -> navController.navigate(AppDestination.Exercise3D.createRoute(exId)) },
                onNavigateToPlanner = { navController.navigate(AppDestination.Planner.createRoute(1)) },
                onNavigateToRoutines = { navController.navigate(AppDestination.Planner.createRoute(2)) }
            )
        }

        composable(
            route = AppDestination.TemplateDetail.route,
            arguments = listOf(
                navArgument(AppDestination.TemplateDetail.ARG_TEMPLATE_ID) { type = NavType.StringType }
            )
        ) { entry ->
            val tplId = entry.arguments?.getString(AppDestination.TemplateDetail.ARG_TEMPLATE_ID) ?: "jinwoo_protocol"
            TemplateDetailScreen(
                templateId = tplId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onBackToDashboard = onBackToDashboard,
                onOpenDietPlan = { dietId ->
                    navController.navigate(AppDestination.TemplatesAndDiet.createRoute(tab = 1, dietId = dietId))
                },
                onOpen3DExercise = { exId ->
                    navController.navigate(AppDestination.Exercise3D.createRoute(exId))
                }
            )
        }

        composable(AppDestination.AiCoach.route) {
            AiCoachScreen(viewModel = viewModel)
        }

        composable(
            route = AppDestination.Planner.route,
            arguments = listOf(
                navArgument(AppDestination.Planner.ARG_TAB) {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { entry ->
            val tab = entry.arguments?.getInt(AppDestination.Planner.ARG_TAB) ?: 0
            PlannerAndRoutinesHubScreen(viewModel = viewModel, initialTab = tab)
        }

        composable(AppDestination.Characters.route) {
            CharacterCollectionScreen(
                viewModel = viewModel,
                onOpenCharacterDetail = { key -> navController.navigate(AppDestination.CharacterDetail.createRoute(key)) }
            )
        }

        composable(
            route = AppDestination.CharacterDetail.route,
            arguments = listOf(
                navArgument(AppDestination.CharacterDetail.ARG_CHAR_KEY) { type = NavType.StringType }
            )
        ) { entry ->
            val key = entry.arguments?.getString(AppDestination.CharacterDetail.ARG_CHAR_KEY) ?: "kuro"
            CharacterDetailScreen(
                characterKey = key,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppDestination.More.route) {
            MoreHubScreen(
                onNavigate = { route ->
                    if (route == AppDestination.Dashboard.route) onBackToDashboard()
                    else navController.navigate(route) { launchSingleTop = true }
                },
                onBackToDashboard = onBackToDashboard
            )
        }

        composable(AppDestination.DailyTasks.route) {
            DailyTasksScreen(
                viewModel = viewModel,
                onOpen3DExercise = { exId ->
                    navController.navigate(AppDestination.Exercise3D.createRoute(exId))
                }
            )
        }

        composable(AppDestination.Ranks.route) {
            RankAndAchievementsScreen(viewModel = viewModel)
        }

        composable(AppDestination.Progress.route) {
            ProgressHistoryScreen(viewModel = viewModel)
        }

        composable(AppDestination.Profile.route) {
            ProfileScreen(
                viewModel = viewModel,
                userStatsViewModel = userStatsViewModel,
                onNavigate = { route ->
                    if (route == AppDestination.Dashboard.route) onBackToDashboard()
                    else navController.navigate(route) { launchSingleTop = true }
                },
                onEditQuestionnaire = { viewModel.openLaunchQuestionnaire() },
                onBackToDashboard = onBackToDashboard
            )
        }

        composable(AppDestination.Settings.route) {
            SettingsScreen(
                viewModel = viewModel,
                layoutMode = layoutMode,
                onChangeLayoutMode = onChangeLayoutMode,
                onSignOut = onSignOut,
                onOpenPrivacyHelp = { navController.navigate(AppDestination.PrivacyHelp.route) },
                onOpenAdmin = { navController.navigate(AppDestination.Admin.route) },
                onEditQuestionnaire = { viewModel.openLaunchQuestionnaire() },
                onBackToDashboard = onBackToDashboard
            )
        }

        composable(AppDestination.PrivacyHelp.route) {
            PrivacyAndHelpScreen(viewModel = viewModel)
        }

        composable(AppDestination.Admin.route) {
            AdminDashboardScreen(viewModel = viewModel)
        }

        composable(
            route = AppDestination.Community.route,
            arguments = listOf(
                navArgument(AppDestination.Community.ARG_TAB) {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { entry ->
            val tab = entry.arguments?.getInt(AppDestination.Community.ARG_TAB) ?: 0
            CommunityHubScreen(
                viewModel = viewModel,
                initialTab = tab
            )
        }

        composable(
            route = AppDestination.Exercise3D.route,
            arguments = listOf(
                navArgument(AppDestination.Exercise3D.ARG_EXERCISE_ID) {
                    type = NavType.StringType
                    defaultValue = "pushups"
                }
            )
        ) { entry ->
            val exId = entry.arguments?.getString(AppDestination.Exercise3D.ARG_EXERCISE_ID) ?: "pushups"
            Exercise3DStudioScreen(
                initialExerciseId = exId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onBackToDashboard = onBackToDashboard
            )
        }
    }
}

private fun isPrimaryNavSelected(currentRoute: String, matchPrefix: String): Boolean {
    return currentRoute == matchPrefix ||
        currentRoute.startsWith("$matchPrefix/") ||
        (matchPrefix == "library" && currentRoute.startsWith("session/")) ||
        (matchPrefix == "templates_diet" && currentRoute.startsWith("template_detail/")) ||
        (matchPrefix == "profile" && (
            currentRoute == AppDestination.Settings.route ||
                currentRoute == AppDestination.More.route ||
                currentRoute == AppDestination.Ranks.route ||
                currentRoute == AppDestination.Progress.route ||
                currentRoute == AppDestination.PrivacyHelp.route ||
                currentRoute == AppDestination.Admin.route
            ))
}

@Composable
private fun OfflineStatusStrip() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NexusHotRed.copy(alpha = 0.16f))
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("offline_status_strip"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CloudOff,
            contentDescription = "Offline Mode Active",
            tint = NexusHotRed,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "OFFLINE MODE • TEMPLATES, DIET, WORKOUTS & LOGS SAVED LOCALLY (AUTO-SYNC READY)",
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
        )
    }
}
