package com.example.util

import android.content.Context
import android.util.Log
import com.example.data.network.PohNetworkProvider
import com.example.data.repository.ApiResult
import com.example.data.repository.PohOrderRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Syncs the device's FCM registration token with the order backend so the server
 * can push "new order" notifications even when the app is closed.
 *
 * No-ops gracefully while google-services.json is missing from the app module:
 * without it FirebaseApp is not initialized and FCM is unavailable, and the app
 * keeps working with foreground polling alerts only.
 */
object FcmTokenManager {

    private const val TAG = "FcmTokenManager"
    private const val PREFS_NAME = "poh_fcm_prefs"
    private const val KEY_LAST_UPLOADED_TOKEN = "last_uploaded_token"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun isFirebaseAvailable(context: Context): Boolean {
        return runCatching { FirebaseApp.getApps(context.applicationContext).isNotEmpty() }
            .getOrDefault(false)
    }

    /**
     * Fetches the current FCM token and uploads it to the backend if it changed
     * since the last successful upload. Call once the user is authenticated.
     */
    fun syncTokenIfNeeded(context: Context) {
        val appContext = context.applicationContext
        if (!isFirebaseAvailable(appContext)) return
        runCatching {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                    return@addOnCompleteListener
                }
                val token = task.result
                if (!token.isNullOrBlank()) {
                    uploadIfChanged(appContext, token)
                }
            }
        }
    }

    /** Called by [PohFirebaseMessagingService] whenever FCM rotates the token. */
    fun onNewToken(context: Context, token: String) {
        uploadIfChanged(context.applicationContext, token)
    }

    private fun uploadIfChanged(context: Context, token: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getString(KEY_LAST_UPLOADED_TOKEN, null) == token) return

        // Without an admin session the backend would reject the upload anyway.
        // The next authenticated syncTokenIfNeeded() call fetches the current
        // token again and uploads it then.
        val hasSession = runCatching {
            PohNetworkProvider.cookieJar.hasValidSessionCookie()
        }.getOrDefault(false)
        if (!hasSession) return

        scope.launch {
            val appVersion = runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            }.getOrNull()

            val result = PohOrderRepository().registerDeviceToken(token, appVersion)
            if (result is ApiResult.Success) {
                prefs.edit().putString(KEY_LAST_UPLOADED_TOKEN, token).apply()
                Log.d(TAG, "FCM device token registered with backend")
            } else {
                Log.w(TAG, "FCM device token upload failed: ${(result as ApiResult.Error).message}")
            }
        }
    }
}
