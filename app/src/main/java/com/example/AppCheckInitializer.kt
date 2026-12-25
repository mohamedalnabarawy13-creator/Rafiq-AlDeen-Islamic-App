package com.example

import android.content.Context
import android.content.Intent
import android.util.Log
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.google.firebase.FirebaseOptions
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

// App Check contract keys defined by the Firebase SDK and runtime harness.
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

/**
 * Tracks real Firebase initialization health so AI screens can surface honest,
 * actionable Arabic diagnostics instead of opaque crashes if google-services.json
 * was omitted during an external CI/GitHub build. Never exposes any API key or token.
 */
object FirebaseInitStatus {
    @Volatile
    var isInitialized: Boolean = false
        private set

    @Volatile
    var hasGoogleServicesResources: Boolean = false
        private set

    @Volatile
    var appCheckInstalled: Boolean = false
        internal set

    @Volatile
    var diagnosticMessageAr: String? = null
        private set

    fun appCheckModeAr(): String = if (BuildConfig.DEBUG) "وضع التطوير (Debug App Check)" else "وضع النشر (reCAPTCHA Enterprise)"

    fun isNetworkConnected(context: Context): Boolean = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val active = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(active) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(false)

    fun checkResourcesPresent(context: Context): Boolean {
        val pkg = context.packageName
        val appIdRes = context.resources.getIdentifier("google_app_id", "string", pkg)
        val apiKeyRes = context.resources.getIdentifier("google_api_key", "string", pkg)
        val projectIdRes = context.resources.getIdentifier("project_id", "string", pkg)
        val valid = appIdRes != 0 &&
            apiKeyRes != 0 &&
            projectIdRes != 0 &&
            runCatching { context.getString(appIdRes) }.getOrNull().orEmpty().isNotBlank() &&
            runCatching { context.getString(apiKeyRes) }.getOrNull().orEmpty().isNotBlank() &&
            runCatching { context.getString(projectIdRes) }.getOrNull().orEmpty().isNotBlank()
        hasGoogleServicesResources = valid
        return valid
    }

    fun ensureInitialized(context: Context): Boolean {
        val appCtx = context.applicationContext
        if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
            isInitialized = true
            hasGoogleServicesResources = true
            diagnosticMessageAr = null
            return true
        }
        val resPresent = checkResourcesPresent(appCtx)
        if (!resPresent) {
            isInitialized = false
            diagnosticMessageAr =
                "تعذّر تهيئة خدمة الذكاء الاصطناعي لأن هذه النسخة بُنيت دون ملف إعدادات Firebase (app/google-services.json). عند البناء من GitHub Actions تأكد من وجود الملف أو إضافة السرّ GOOGLE_SERVICES_JSON_BASE64، ثم أعد بناء APK وتثبيته. وتظل جميع أقسام الموسوعة والحديث والأذكار متاحة دون إنترنت."
            Log.e(TAG, "Missing google-services resources (google_app_id / google_api_key / project_id) in APK.")
            return false
        }
        var app = runCatching { FirebaseApp.initializeApp(appCtx) }.getOrElse { e ->
            Log.e(TAG, "FirebaseApp.initializeApp threw exception", e)
            null
        }
        if (app == null && FirebaseApp.getApps(appCtx).isEmpty()) {
            // Secondary safeguard reading options explicitly from generated APK string resources (no hardcoded secrets)
            val opts = runCatching { FirebaseOptions.fromResource(appCtx) }.getOrNull()
            if (opts != null) {
                app = runCatching { FirebaseApp.initializeApp(appCtx, opts) }.getOrNull()
            }
        }
        return if (app != null || FirebaseApp.getApps(appCtx).isNotEmpty()) {
            isInitialized = true
            diagnosticMessageAr = null
            Log.d(TAG, "FirebaseApp initialized successfully.")
            true
        } else {
            isInitialized = false
            diagnosticMessageAr =
                "تعذّر تهيئة FirebaseApp رغم توفر الموارد. تأكد من تطابق package_name (com.aistudio.rafeeqaldeen.kzmwqr) داخل app/google-services.json."
            Log.e(TAG, "FirebaseApp.initializeApp returned null despite resources being present.")
            false
        }
    }
}

/**
 * Configures Firebase App Check before any Compose UI or Firebase calls.
 * Must be invoked inside MainActivity.onCreate() with the launch intent.
 */
fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val ready = FirebaseInitStatus.ensureInitialized(context)
        if (!ready) {
            Log.e(TAG, "Skipping App Check install because FirebaseApp is not initialized.")
            return
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Synchronous commit ensures secret is persisted before DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured.")
            } else {
                Log.w(
                    TAG,
                    "No debug token in launch Intent extra. For sideloaded debug APKs, copy the token logged by Firebase App Check in Logcat (DebugAppCheckProvider) and register it in Firebase Console -> App Check -> Manage debug tokens."
                )
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            FirebaseInitStatus.appCheckInstalled = true
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                context.packageName
            )
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    FirebaseInitStatus.appCheckInstalled = true
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    Log.e(TAG, "recaptcha_site_key resource is blank.")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key resource not found.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
