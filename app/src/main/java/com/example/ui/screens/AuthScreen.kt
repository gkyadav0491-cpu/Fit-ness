package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AuthSessionStore
import com.example.data.PendingSignUpDraft
import com.example.data.PersistedAuthSession
import com.example.data.SignUpPreferencesDraft
import com.example.data.onGoogleSignInClicked
import com.example.i18n.LocalStrings
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.AnimatedSegmentedToggle
import com.example.ui.theme.FitNessLightBg
import com.example.ui.theme.FitNessLightBorder
import com.example.ui.theme.FitNessLightCard
import com.example.ui.theme.FitNessLightSurfaceAlt
import com.example.ui.theme.FitNessSlateInk
import com.example.ui.theme.FitNessSlateMuted
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusTheme

/**
 * Auth-First Crisp Light Theme Sign-In / Sign-Up Gate for Fit Ness,
 * powered exclusively by Jetpack Credential Manager Google Sign-In (`GetSignInWithGoogleOption`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    initialSignUpMode: Boolean = false,
    allowLocalFallback: Boolean = false,
    onAuthSuccess: () -> Unit,
    onBackToLanding: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val strings = LocalStrings.current
    val templateTheme = NexusTheme.templateTheme
    val brandAccent = templateTheme.accent

    // 0 = Sign In, 1 = Sign Up
    var selectedTab by remember(initialSignUpMode) { mutableIntStateOf(if (initialSignUpMode) 1 else 0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Sign Up profile draft fields + inline validation
    var signUpAlias by remember { mutableStateOf("") }
    var aliasError by remember { mutableStateOf<String?>(null) }
    var signUpGoal by remember { mutableStateOf("daily_consistency") }
    var signUpExperience by remember { mutableStateOf("beginner") }
    var signUpLanguage by remember { mutableStateOf("en") }

    val goalOptions = remember {
        listOf(
            "daily_consistency" to "Consistency",
            "build_strength" to "Strength & Muscle",
            "lean_tone" to "Fat Loss & Tone",
            "improve_endurance" to "Endurance",
            "flexibility_mobility" to "Mobility"
        )
    }

    val experienceOptions = remember {
        listOf(
            "beginner" to "Beginner",
            "steady" to "Intermediate",
            "experienced" to "Advanced"
        )
    }

    val launchGoogleAuth: (isSignUp: Boolean) -> Unit = { isSignUp ->
        val manager = credentialManager
        val trimmedAlias = signUpAlias.trim()
        if (isSignUp && trimmedAlias.isNotEmpty() && trimmedAlias.length < 2) {
            aliasError = "Display alias must be at least 2 characters (or leave blank to use your Google name)."
        } else if (allowLocalFallback) {
            aliasError = null
            if (isSignUp) {
                PendingSignUpDraft.save(
                    SignUpPreferencesDraft(
                        displayName = trimmedAlias.take(50),
                        fitnessGoal = signUpGoal,
                        experienceLevel = signUpExperience,
                        language = signUpLanguage,
                        initiatedFromSignUp = true
                    )
                )
            } else {
                PendingSignUpDraft.clear()
            }
            val existing = AuthSessionStore.loadSession(context)
            AuthSessionStore.saveSession(
                context = context,
                session = PersistedAuthSession(
                    uid = "local_athlete",
                    displayName = trimmedAlias.ifBlank { existing?.displayName ?: "Athlete" },
                    avatarKey = existing?.avatarKey ?: "kuro",
                    activeTemplateId = existing?.activeTemplateId ?: "jinwoo_protocol",
                    totalXp = existing?.totalXp ?: 0,
                    onboardingCompleted = !isSignUp && (existing?.onboardingCompleted == true),
                    isStandaloneSession = true
                )
            )
            onAuthSuccess()
        } else if (manager == null) {
            errorMessage = "Google Sign-In services are unavailable on this device right now. Please try again later."
        } else {
            aliasError = null
            if (isSignUp) {
                PendingSignUpDraft.save(
                    SignUpPreferencesDraft(
                        displayName = trimmedAlias.take(50),
                        fitnessGoal = signUpGoal,
                        experienceLevel = signUpExperience,
                        language = signUpLanguage,
                        initiatedFromSignUp = true
                    )
                )
            } else {
                PendingSignUpDraft.clear()
            }

            isLoading = true
            errorMessage = null
            onGoogleSignInClicked(
                context = context,
                credentialManager = manager,
                onAuthSuccess = { _ ->
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    errorMessage = msg
                },
                scope = scope,
                onAuthCancelled = {
                    isLoading = false
                    errorMessage = if (isSignUp) {
                        "Sign-Up was cancelled. Tap Create Account with Google whenever you're ready."
                    } else {
                        "Sign-In was dismissed. Tap Sign in with Google whenever you're ready."
                    }
                }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        FitNessLightBg,
                        templateTheme.containerTint.copy(alpha = 0.45f),
                        FitNessLightBg
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Official Fit Ness Brand Header
            AnimatedEntrance(delayMillis = 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier
                            .size(88.dp)
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(24.dp),
                                ambientColor = brandAccent.copy(alpha = 0.25f),
                                spotColor = brandAccent.copy(alpha = 0.3f)
                            ),
                        shape = RoundedCornerShape(24.dp),
                        color = FitNessLightCard,
                        border = BorderStroke(2.dp, brandAccent.copy(alpha = 0.45f))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_fit_ness_brand_logo),
                            contentDescription = "Fit Ness official brand logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(22.dp))
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = templateTheme.containerTint,
                        border = BorderStroke(1.dp, brandAccent.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = "FIT NESS • AI & ANIME TRAINING OS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = brandAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (selectedTab == 1) "Create Your Fit Ness Account" else "Welcome Back to Fit Ness",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = FitNessSlateInk,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (selectedTab == 1) {
                            "Set your starting level and goal, link Google for cloud sync, then finish your 4-step training customization."
                        } else {
                            "Sign in with Google to sync your Home/Gym protocols, streaks, XP rank, and One-Command AI assistant."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = FitNessSlateMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Sign In / Sign Up Switcher
            AnimatedEntrance(delayMillis = 60) {
                AnimatedSegmentedToggle(
                    firstLabel = "Sign In",
                    secondLabel = "Sign Up",
                    selectedIndex = selectedTab,
                    onSelect = { tab ->
                        selectedTab = tab
                        errorMessage = null
                        aliasError = null
                    },
                    accentColor = brandAccent,
                    containerColor = FitNessLightCard,
                    borderColor = FitNessLightBorder,
                    firstTestTag = "auth_tab_sign_in",
                    secondTestTag = "auth_tab_sign_up"
                )
            }

            Spacer(Modifier.height(16.dp))

            // Main Crisp Light Card
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (fadeIn() + slideInHorizontally { it / 6 * direction })
                        .togetherWith(fadeOut() + slideOutHorizontally { -it / 6 * direction })
                },
                label = "auth_mode_content"
            ) { modeIndex ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(20.dp),
                            ambientColor = Color.Black.copy(alpha = 0.06f),
                            spotColor = Color.Black.copy(alpha = 0.08f)
                        ),
                    shape = RoundedCornerShape(20.dp),
                    color = FitNessLightCard,
                    border = BorderStroke(1.dp, FitNessLightBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        if (modeIndex == 0) {
                            // SIGN IN MODE
                            AuthBenefitRow(
                                icon = Icons.Default.CloudDone,
                                accent = brandAccent,
                                title = "Real-Time Cloud Sync",
                                subtitle = "Your routines, Home/Gym plan, XP rank, and streak sync securely across devices."
                            )
                            AuthBenefitRow(
                                icon = Icons.Default.AutoAwesome,
                                accent = templateTheme.secondaryAccent,
                                title = "One-Command AI Assistant",
                                subtitle = "Type a single command to adjust rest timers, add pike-ups, or switch modes."
                            )
                            AuthBenefitRow(
                                icon = Icons.Default.Style,
                                accent = NexusSage,
                                title = "Dynamic Anime Protocols",
                                subtitle = "10+ exercise blueprints with character stories, power stats & custom level-up auras."
                            )
                            AuthBenefitRow(
                                icon = Icons.Default.Security,
                                accent = brandAccent,
                                title = "Passwordless Google Security",
                                subtitle = "Protected by Android Jetpack Credential Manager with persistent sessions."
                            )

                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = { launchGoogleAuth(false) },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = brandAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("google_sign_in_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(strings.signingIn, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                                    Spacer(Modifier.width(10.dp))
                                    Text(strings.signInWithGoogle, fontWeight = FontWeight.Bold)
                                }
                            }

                            TextButton(
                                onClick = {
                                    selectedTab = 1
                                    errorMessage = null
                                },
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .testTag("switch_to_sign_up_btn")
                            ) {
                                Text(
                                    "New to Fit Ness? Create your account",
                                    color = brandAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            // SIGN UP MODE
                            Text(
                                text = "STARTER PROFILE SETUP",
                                style = MaterialTheme.typography.labelSmall,
                                color = brandAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            OutlinedTextField(
                                value = signUpAlias,
                                onValueChange = {
                                    signUpAlias = it.take(50)
                                    if (aliasError != null) aliasError = null
                                },
                                label = { Text("Display Name / Athlete Alias") },
                                placeholder = { Text("e.g., ShadowAthlete or your name") },
                                singleLine = true,
                                isError = aliasError != null,
                                supportingText = {
                                    val err = aliasError
                                    if (err != null) {
                                        Text(err, color = NexusHotRed)
                                    } else {
                                        Text(
                                            "Optional — leave blank to use your Google display name.",
                                            color = FitNessSlateMuted
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = brandAccent,
                                    unfocusedBorderColor = FitNessLightBorder,
                                    focusedTextColor = FitNessSlateInk,
                                    unfocusedTextColor = FitNessSlateInk,
                                    focusedLabelColor = brandAccent,
                                    unfocusedLabelColor = FitNessSlateMuted,
                                    cursorColor = brandAccent,
                                    focusedContainerColor = FitNessLightSurfaceAlt.copy(alpha = 0.55f),
                                    unfocusedContainerColor = FitNessLightSurfaceAlt.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_alias_input")
                            )

                            Text(
                                text = "Primary Fitness Goal",
                                style = MaterialTheme.typography.labelLarge,
                                color = FitNessSlateInk,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                goalOptions.forEach { (key, label) ->
                                    val selected = signUpGoal == key
                                    FilterChip(
                                        selected = selected,
                                        onClick = { signUpGoal = key },
                                        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = brandAccent,
                                            selectedLabelColor = Color.White,
                                            containerColor = FitNessLightSurfaceAlt,
                                            labelColor = FitNessSlateInk
                                        ),
                                        modifier = Modifier.testTag("signup_goal_$key")
                                    )
                                }
                            }

                            Text(
                                text = "Starting Class & Language",
                                style = MaterialTheme.typography.labelLarge,
                                color = FitNessSlateInk,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                experienceOptions.forEach { (key, label) ->
                                    val selected = signUpExperience == key
                                    FilterChip(
                                        selected = selected,
                                        onClick = { signUpExperience = key },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = templateTheme.secondaryAccent,
                                            selectedLabelColor = Color.White,
                                            containerColor = FitNessLightSurfaceAlt,
                                            labelColor = FitNessSlateInk
                                        )
                                    )
                                }
                                FilterChip(
                                    selected = signUpLanguage == "hi",
                                    onClick = { signUpLanguage = if (signUpLanguage == "hi") "en" else "hi" },
                                    label = { Text(if (signUpLanguage == "hi") "हिन्दी ON" else "English / हिन्दी") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NexusSage,
                                        selectedLabelColor = Color.White,
                                        containerColor = FitNessLightSurfaceAlt,
                                        labelColor = FitNessSlateInk
                                    )
                                )
                            }

                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = { launchGoogleAuth(true) },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = brandAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("google_sign_up_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text("Creating Fit Ness Account...", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                                    Spacer(Modifier.width(10.dp))
                                    Text("Create Account with Google", fontWeight = FontWeight.Bold)
                                }
                            }

                            TextButton(
                                onClick = {
                                    selectedTab = 0
                                    errorMessage = null
                                    aliasError = null
                                },
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .testTag("switch_to_sign_in_btn")
                            ) {
                                Text(
                                    "Already have an account? Sign In",
                                    color = brandAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = errorMessage != null) {
                errorMessage?.let { msg ->
                    Column {
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = NexusHotRed.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, NexusHotRed.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "Authentication message",
                                    tint = NexusHotRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FitNessSlateInk
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onBackToLanding,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, FitNessLightBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = FitNessSlateMuted),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("back_to_landing_button")
            ) {
                Text("Explore Fit Ness Preview", fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun AuthBenefitRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = RoundedCornerShape(10.dp),
            color = accent.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = FitNessSlateInk,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = NexusSage,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = FitNessSlateMuted
            )
        }
    }
}
