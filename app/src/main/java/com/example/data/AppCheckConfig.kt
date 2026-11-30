package com.example.data

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val META_PREFS_NAME = "nexus_appcheck_meta"
private const val META_HAS_INTENT_DEBUG_TOKEN = "has_intent_debug_token"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

@Volatile
private var installedProviderKind: String? = null

/**
 * Returns true if a default FirebaseApp is initialized (or can be initialized from bundled
 * google-services resources). Returns false cleanly for standalone APK builds without
 * google-services.json so startup never crashes with IllegalStateException.
 */
fun isFirebaseAvailable(context: Context): Boolean {
    return try {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            true
        } else {
            FirebaseApp.initializeApp(context) != null
        }
    } catch (e: Throwable) {
        Log.w(TAG, "Firebase is not configured in this build: ${e.message}")
        false
    }
}

private fun resolveRecaptchaSiteKey(context: Context): String? {
    val resId = context.resources.getIdentifier(
        RECAPTCHA_SITE_KEY_RES,
        "string",
        context.packageName
    )
    if (resId == 0) {
        Log.w(TAG, "recaptcha_site_key string resource not found in package.")
        return null
    }
    return context.getString(resId).trim().takeIf { it.isNotEmpty() }
}

private fun installRecaptchaProvider(context: Context): Boolean {
    val siteKey = resolveRecaptchaSiteKey(context) ?: run {
        Log.e(TAG, "recaptcha_site_key resource string is blank or missing.")
        return false
    }
    if (installedProviderKind == "recaptcha") return true
    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
    )
    installedProviderKind = "recaptcha"
    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
    return true
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (!isFirebaseAvailable(context)) {
            Log.w(TAG, "Firebase is not configured; skipping App Check setup.")
            return
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            val metaPrefs = context.getSharedPreferences(META_PREFS_NAME, Context.MODE_PRIVATE)

            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // CRITICAL: Synchronous commit() ensures token is persisted before DebugAppCheckProviderFactory reads it
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                metaPrefs.edit()
                    .putBoolean(META_HAS_INTENT_DEBUG_TOKEN, true)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")

                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                installedProviderKind = "debug"
                Log.d(TAG, "DebugAppCheckProviderFactory installed.")
                return
            }

            // If a harness debug token was previously delivered via launch Intent on this emulator/device,
            // keep using DebugAppCheckProviderFactory across Activity recreations.
            val hasHarnessDebugToken = metaPrefs.getBoolean(META_HAS_INTENT_DEBUG_TOKEN, false)
            if (hasHarnessDebugToken) {
                if (installedProviderKind != "debug") {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                    )
                    installedProviderKind = "debug"
                    Log.d(TAG, "DebugAppCheckProviderFactory installed from saved harness token.")
                }
                return
            }

            // Standalone debug APK on a real Android phone (no harness debug token):
            // Use reCAPTCHA Enterprise attestation so Firebase AI Logic does not fail with HTTP 403
            // due to an unregistered random debug UUID.
            Log.w(TAG, "No debug token found in Intent extra; using reCAPTCHA App Check provider for real-device attestation.")
            if (!installRecaptchaProvider(context) && installedProviderKind != "debug") {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                installedProviderKind = "debug"
                Log.d(TAG, "Fallback DebugAppCheckProviderFactory installed.")
            }
        } else {
            installRecaptchaProvider(context)
        }
    } catch (e: Throwable) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
