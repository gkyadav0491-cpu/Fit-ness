package com.example.data

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "Auth"
private const val SESSION_PREFS_NAME = "fit_ness_auth_session"

/**
 * Deterministic post-splash startup destination derived from persisted session + onboarding status.
 */
enum class StartupDestination {
    DASHBOARD,
    ONBOARDING,
    LANDING_AUTH
}

/**
 * Pure routing rule evaluated after the ~1.5s splash check completes:
 * - Valid saved session AND onboardingCompleted == true  -> DASHBOARD (skip Landing & Auth)
 * - Valid saved session AND onboardingCompleted == false -> ONBOARDING (Launch Questionnaire)
 * - No saved session (new user or signed out)            -> LANDING_AUTH
 */
fun resolveStartupDestination(
    hasAuthenticatedSession: Boolean,
    onboardingCompleted: Boolean
): StartupDestination = when {
    hasAuthenticatedSession && onboardingCompleted -> StartupDestination.DASHBOARD
    hasAuthenticatedSession -> StartupDestination.ONBOARDING
    else -> StartupDestination.LANDING_AUTH
}

/**
 * Locally persisted authenticated user snapshot so cold launches immediately restore
 * profile, avatar, XP, active Anime protocol, and onboarding status without re-prompting Sign-In.
 */
data class PersistedAuthSession(
    val uid: String,
    val displayName: String = "",
    val avatarKey: String = "kuro",
    val activeTemplateId: String = "jinwoo_protocol",
    val totalXp: Int = 0,
    val onboardingCompleted: Boolean = false,
    val isStandaloneSession: Boolean = false,
    val savedAtMillis: Long = 0L
)

object AuthSessionStore {
    private const val KEY_SIGNED_IN = "signed_in"
    private const val KEY_UID = "uid"
    private const val KEY_DISPLAY_NAME = "display_name"
    private const val KEY_AVATAR_KEY = "avatar_key"
    private const val KEY_ACTIVE_TEMPLATE = "active_template_id"
    private const val KEY_TOTAL_XP = "total_xp"
    private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    private const val KEY_IS_STANDALONE = "is_standalone"
    private const val KEY_SAVED_AT = "saved_at"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(SESSION_PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(context: Context, session: PersistedAuthSession) {
        val existing = loadSession(context)
        val mergedOnboarding = session.onboardingCompleted ||
            (existing != null && existing.uid == session.uid && existing.onboardingCompleted)
        prefs(context).edit()
            .putBoolean(KEY_SIGNED_IN, true)
            .putString(KEY_UID, session.uid)
            .putString(KEY_DISPLAY_NAME, session.displayName)
            .putString(KEY_AVATAR_KEY, session.avatarKey.ifBlank { "kuro" })
            .putString(KEY_ACTIVE_TEMPLATE, session.activeTemplateId.ifBlank { "jinwoo_protocol" })
            .putInt(KEY_TOTAL_XP, session.totalXp.coerceAtLeast(0))
            .putBoolean(KEY_ONBOARDING_COMPLETED, mergedOnboarding)
            .putBoolean(KEY_IS_STANDALONE, session.isStandaloneSession)
            .putLong(KEY_SAVED_AT, if (session.savedAtMillis > 0L) session.savedAtMillis else System.currentTimeMillis())
            .commit()
    }

    fun loadSession(context: Context): PersistedAuthSession? {
        val p = prefs(context)
        if (!p.getBoolean(KEY_SIGNED_IN, false)) return null
        val uid = p.getString(KEY_UID, null)?.trim().orEmpty()
        if (uid.isEmpty()) return null
        return PersistedAuthSession(
            uid = uid,
            displayName = p.getString(KEY_DISPLAY_NAME, "").orEmpty(),
            avatarKey = p.getString(KEY_AVATAR_KEY, "kuro").orEmpty().ifBlank { "kuro" },
            activeTemplateId = p.getString(KEY_ACTIVE_TEMPLATE, "jinwoo_protocol").orEmpty().ifBlank { "jinwoo_protocol" },
            totalXp = p.getInt(KEY_TOTAL_XP, 0).coerceAtLeast(0),
            onboardingCompleted = p.getBoolean(KEY_ONBOARDING_COMPLETED, false),
            isStandaloneSession = p.getBoolean(KEY_IS_STANDALONE, false),
            savedAtMillis = p.getLong(KEY_SAVED_AT, 0L)
        )
    }

    fun updateProfileSnapshot(
        context: Context,
        uid: String,
        displayName: String,
        avatarKey: String,
        activeTemplateId: String,
        totalXp: Int,
        onboardingCompleted: Boolean
    ) {
        val existing = loadSession(context)
        val mergedOnboarding = onboardingCompleted ||
            (existing != null && existing.uid == uid && existing.onboardingCompleted)
        prefs(context).edit()
            .putBoolean(KEY_SIGNED_IN, true)
            .putString(KEY_UID, uid)
            .putString(KEY_DISPLAY_NAME, displayName)
            .putString(KEY_AVATAR_KEY, avatarKey.ifBlank { "kuro" })
            .putString(KEY_ACTIVE_TEMPLATE, activeTemplateId.ifBlank { "jinwoo_protocol" })
            .putInt(KEY_TOTAL_XP, totalXp.coerceAtLeast(0))
            .putBoolean(KEY_ONBOARDING_COMPLETED, mergedOnboarding)
            .putLong(KEY_SAVED_AT, System.currentTimeMillis())
            .commit()
    }

    fun markOnboardingCompleted(
        context: Context,
        uid: String,
        displayName: String = "",
        avatarKey: String = "kuro",
        activeTemplateId: String = "jinwoo_protocol",
        totalXp: Int = 0
    ) {
        val existing = loadSession(context)
        prefs(context).edit()
            .putBoolean(KEY_SIGNED_IN, true)
            .putString(KEY_UID, uid.ifBlank { existing?.uid ?: "local_athlete" })
            .putString(KEY_DISPLAY_NAME, displayName.ifBlank { existing?.displayName.orEmpty() })
            .putString(KEY_AVATAR_KEY, avatarKey.ifBlank { existing?.avatarKey ?: "kuro" })
            .putString(KEY_ACTIVE_TEMPLATE, activeTemplateId.ifBlank { existing?.activeTemplateId ?: "jinwoo_protocol" })
            .putInt(KEY_TOTAL_XP, totalXp.coerceAtLeast(existing?.totalXp ?: 0))
            .putBoolean(KEY_ONBOARDING_COMPLETED, true)
            .putLong(KEY_SAVED_AT, System.currentTimeMillis())
            .commit()
    }

    fun clearSession(context: Context) {
        prefs(context).edit().clear().commit()
    }
}

/**
 * In-memory sign-up preferences captured on the Sign Up tab right before completing
 * Google Sign-In so new accounts immediately receive their chosen alias, goal, and comfort level.
 */
data class SignUpPreferencesDraft(
    val displayName: String = "",
    val fitnessGoal: String = "daily_consistency",
    val experienceLevel: String = "beginner",
    val language: String = "en",
    val initiatedFromSignUp: Boolean = false
)

object PendingSignUpDraft {
    @Volatile
    private var current: SignUpPreferencesDraft? = null

    fun save(draft: SignUpPreferencesDraft) {
        current = draft
    }

    fun peek(): SignUpPreferencesDraft? = current

    fun consume(): SignUpPreferencesDraft? {
        val snapshot = current
        current = null
        return snapshot
    }

    fun clear() {
        current = null
    }
}

private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier(
        "default_web_client_id",
        "string",
        context.packageName
    )
    if (resId == 0) return null
    return runCatching { context.getString(resId) }
        .getOrNull()
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
}

fun getFirebaseAuthOrNull(context: Context): FirebaseAuth? {
    if (!isFirebaseAvailable(context)) return null
    return runCatching { Firebase.auth }.getOrNull()
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val firebaseAuth = getFirebaseAuthOrNull(context)
    if (firebaseAuth == null) {
        onUnauthenticated()
        return
    }
    val existingUser = firebaseAuth.currentUser
    if (existingUser != null) {
        AuthSessionStore.saveSession(
            context = context,
            session = PersistedAuthSession(
                uid = existingUser.uid,
                displayName = existingUser.displayName.orEmpty(),
                isStandaloneSession = false
            )
        )
        onAuthSuccess()
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onUnauthenticated()
        return
    }
    scope.launch {
        try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val activityContext = context as? Activity ?: context
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val result = firebaseAuth.signInWithCredential(
                    GoogleAuthProvider.getCredential(token, null)
                ).await()
                result.user?.let { signedInUser ->
                    AuthSessionStore.saveSession(
                        context = context,
                        session = PersistedAuthSession(
                            uid = signedInUser.uid,
                            displayName = signedInUser.displayName.orEmpty(),
                            isStandaloneSession = false
                        )
                    )
                }
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            Log.d(AUTH_TAG, "Auto sign-in skipped: ${e.javaClass.simpleName}")
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (isNewUser: Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val firebaseAuth = getFirebaseAuthOrNull(context)
    val clientId = resolveDefaultWebClientId(context)
    if (firebaseAuth == null || clientId == null) {
        Log.e(AUTH_TAG, "Google Sign-In configuration missing in this build")
        onAuthError("Sign-in is temporarily unavailable in this build. Please try again later.")
        return
    }
    scope.launch {
        try {
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val activityContext = context as? Activity ?: context
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authResult = firebaseAuth.signInWithCredential(
                    GoogleAuthProvider.getCredential(token, null)
                ).await()
                val isNew = authResult.additionalUserInfo?.isNewUser == true
                authResult.user?.let { signedInUser ->
                    val draft = PendingSignUpDraft.peek()
                    val existing = AuthSessionStore.loadSession(context)
                    AuthSessionStore.saveSession(
                        context = context,
                        session = PersistedAuthSession(
                            uid = signedInUser.uid,
                            displayName = draft?.displayName?.takeIf { it.isNotBlank() }
                                ?: signedInUser.displayName.orEmpty(),
                            avatarKey = existing?.takeIf { it.uid == signedInUser.uid }?.avatarKey ?: "kuro",
                            activeTemplateId = existing?.takeIf { it.uid == signedInUser.uid }?.activeTemplateId ?: "jinwoo_protocol",
                            totalXp = existing?.takeIf { it.uid == signedInUser.uid }?.totalXp ?: 0,
                            onboardingCompleted = !isNew && existing?.takeIf { it.uid == signedInUser.uid }?.onboardingCompleted == true,
                            isStandaloneSession = false
                        )
                    )
                }
                onAuthSuccess(isNew)
            } else {
                Log.e(AUTH_TAG, "Unexpected credential type returned during Google Sign-In.")
                onAuthError("Sign-in could not be completed. Please try again.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w(AUTH_TAG, "No Google account available on device: ${e.message}", e)
            onAuthError("No Google account found on this device. Please add a Google account in Android Settings and try again.")
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.e(AUTH_TAG, "Credential provider configuration error: ${e.message}", e)
            onAuthError("Google Play Services is needed for sign-in. Please update Google Play Services and try again.")
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError("Sign-in couldn't be completed right now. Check your internet connection and try again.")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    context: Context? = null,
    onSignOutComplete: () -> Unit = {}
) {
    PendingSignUpDraft.clear()
    context?.let { AuthSessionStore.clearSession(it) }
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Throwable) {
                if (e is CancellationException) throw e
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}
