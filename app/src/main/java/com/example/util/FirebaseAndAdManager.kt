package com.example.util

import android.content.Context
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages Firebase Remote Config, Analytics, and AdMob integration.
 */
object FirebaseAndAdManager {
    private const val TAG = "FirebaseAndAdManager"

    private var firebaseAnalytics: FirebaseAnalytics? = null
    private var remoteConfig: FirebaseRemoteConfig? = null

    // Remote Config flags
    private val _adsEnabled = MutableStateFlow(true)
    val adsEnabled: StateFlow<Boolean> = _adsEnabled.asStateFlow()

    private val _adRefreshIntervalSeconds = MutableStateFlow(60)
    val adRefreshIntervalSeconds: StateFlow<Int> = _adRefreshIntervalSeconds.asStateFlow()

    fun initialize(context: Context) {
        try {
            val resId = context.resources.getIdentifier("google_app_id", "string", context.packageName)
            if (resId == 0) {
                Log.i(TAG, "google-services.json not configured. Skipping Firebase initialization.")
                fetchRemoteConfigDefaults()
                return
            }

            Log.d(TAG, "Initializing Firebase Remote Config & Analytics...")
            firebaseAnalytics = FirebaseAnalytics.getInstance(context)
            
            remoteConfig = FirebaseRemoteConfig.getInstance().apply {
                setConfigSettingsAsync(
                    FirebaseRemoteConfigSettings.Builder()
                        .setMinimumFetchIntervalInSeconds(3600)
                        .build()
                )
                setDefaultsAsync(mapOf("ads_enabled" to true, "ad_refresh_seconds" to 60))
                fetchAndActivate().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _adsEnabled.value = getBoolean("ads_enabled")
                        _adRefreshIntervalSeconds.value = getLong("ad_refresh_seconds").toInt()
                        Log.d(TAG, "Firebase Remote Config fetched successfully.")
                    } else {
                        Log.w(TAG, "Firebase Remote Config fetch failed, using defaults.")
                    }
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "Firebase not available: ${e.message}")
            fetchRemoteConfigDefaults()
        }
    }

    private fun fetchRemoteConfigDefaults() {
        _adsEnabled.value = true
        _adRefreshIntervalSeconds.value = 60
    }

    fun logEvent(eventName: String, params: Map<String, String> = emptyMap()) {
        try {
            Log.d(TAG, "Firebase Analytics LogEvent: $eventName -> $params")
            if (params.isEmpty()) {
                firebaseAnalytics?.logEvent(eventName, null)
            } else {
                val bundle = android.os.Bundle().apply {
                    for ((k, v) in params) {
                        putString(k, v)
                    }
                }
                firebaseAnalytics?.logEvent(eventName, bundle)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error logging event to Firebase Analytics: ${e.message}")
        }
    }

    fun setAdsEnabledRemotely(enabled: Boolean) {
        _adsEnabled.value = enabled
    }
}
