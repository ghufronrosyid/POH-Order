package com.example.fcm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.model.FcmTokenDeleteRequest
import com.example.data.model.FcmTokenRegisterRequest
import com.example.data.network.PohNetworkProvider
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * Manages the POH Order FCM notification channel ("poh_order"), one-time runtime
 * notification permission tracking, local fcm_token storage, and silent backend
 * registration/unregistration using the shared cookie-authenticated Retrofit client.
 */
object PohFcmManager {

    private const val TAG = "PohFcmManager"

    const val CHANNEL_ID = "poh_order"
    private const val CHANNEL_NAME = "Pesanan"
    private const val CHANNEL_DESCRIPTION = "Pesanan baru dan bukti bayar masuk"

    const val ACTION_OPEN_ORDER = "site.mazpoh.pohorder.ACTION_OPEN_ORDER"
    const val EXTRA_ORDER_ID = "fcm_order_id"
    const val EXTRA_ORDER_CODE = "fcm_order_code"
    const val EXTRA_NOTIF_TYPE = "fcm_notif_type"

    private const val PREFS_NAME = "poh_fcm_prefs"
    private const val KEY_FCM_TOKEN = "fcm_token"
    private const val KEY_PERMISSION_REQUESTED_ONCE = "notif_permission_requested_once"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sessionTokenSynced = AtomicBoolean(false)

    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        ensureNotificationChannel(ctx)
    }

    fun requireAppContext(fallback: Context? = null): Context? {
        return appContext ?: fallback?.applicationContext?.also { appContext = it }
    }

    /**
     * Creates the single FCM notification channel ("poh_order") once if it does not yet exist.
     * Leaves any pre-existing channels untouched.
     */
    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.applicationContext
            .getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
            enableVibration(true)
            setSound(defaultSoundUri, audioAttributes)
        }
        nm.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasRequestedNotificationPermission(context: Context): Boolean {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_PERMISSION_REQUESTED_ONCE, false)
    }

    fun markNotificationPermissionRequested(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PERMISSION_REQUESTED_ONCE, true)
            .apply()
    }

    fun saveToken(context: Context, token: String) {
        if (token.isBlank()) return
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FCM_TOKEN, token)
            .apply()
    }

    fun getSavedToken(context: Context): String? {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FCM_TOKEN, null)
            ?.takeIf { it.isNotBlank() }
    }

    fun clearSavedToken(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_FCM_TOKEN)
            .apply()
    }

    fun resetSessionSyncFlag() {
        sessionTokenSynced.set(false)
    }

    /**
     * Registers the current FCM token once per authenticated session (after login or
     * when opening the app while already logged in). Never spams on resume and never
     * surfaces errors to the user.
     *
     * Retry rule: the "synced" flag is only kept when the token was actually
     * registered. Any failure (no token yet, POST failed, unexpected error)
     * resets the flag so the next sync trigger (app start / login) retries.
     * Without this, one failed attempt would silently block all later syncs
     * until the next logout/login — the exact stuck state (0 tokens on the
     * server) seen on v1.1.1.
     */
    fun syncCurrentTokenOncePerSession(context: Context? = null) {
        val ctx = requireAppContext(context) ?: return
        if (!sessionTokenSynced.compareAndSet(false, true)) return

        scope.launch {
            try {
                PohNetworkProvider.init(ctx)
                if (!PohNetworkProvider.cookieJar.hasValidSessionCookie()) {
                    sessionTokenSynced.set(false)
                    return@launch
                }

                val token = fetchFirebaseToken() ?: getSavedToken(ctx)
                if (token.isNullOrBlank()) {
                    Log.d(TAG, "FCM token unavailable during session sync; will retry next sync")
                    sessionTokenSynced.set(false)
                    return@launch
                }

                saveToken(ctx, token)
                val registered = postTokenToBackend(token)
                if (!registered) {
                    Log.d(TAG, "FCM token POST failed; will retry next sync")
                    sessionTokenSynced.set(false)
                } else if (getSavedToken(ctx) != token) {
                    // AN-R4: token sudah berubah (refresh) selama POST lama
                    // berjalan — hasil POST token lama diabaikan; jangan
                    // anggap sesi ini sudah sync agar sync berikutnya
                    // mengirim token terbaru.
                    Log.d(TAG, "FCM token changed during registration; will re-sync new token")
                    sessionTokenSynced.set(false)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Silent FCM token sync failed", t)
                sessionTokenSynced.set(false)
            }
        }
    }

    /**
     * Called from FirebaseMessagingService.onNewToken(token).
     * Persists token locally and registers it with backend only if an active session cookie exists.
     */
    fun onNewTokenReceived(context: Context, token: String) {
        val ctx = requireAppContext(context) ?: return
        saveToken(ctx, token)
        if (token.isBlank()) return

        scope.launch {
            try {
                PohNetworkProvider.init(ctx)
                if (!PohNetworkProvider.cookieJar.hasValidSessionCookie()) {
                    Log.d(TAG, "User not logged in; deferred FCM token registration until login")
                    return@launch
                }
                // S3: hanya tandai "synced" bila POST benar-benar berhasil —
                // bila gagal, biarkan flag false agar sync berikutnya mencoba lagi.
                // AN-R4: dan hanya bila token yang dikirim masih token terbaru
                // (bila sudah refresh lagi selama POST, hasil POST lama diabaikan).
                if (postTokenToBackend(token) && getSavedToken(ctx) == token) {
                    sessionTokenSynced.set(true)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Silent FCM onNewToken registration failed", t)
            }
        }
    }

    /**
     * Sends DELETE admin/fcm-token before DELETE auth/login during logout, then clears
     * the locally stored FCM token. Failures or timeouts never block logout.
     */
    suspend fun unregisterTokenBeforeLogout(context: Context? = null) {
        val ctx = requireAppContext(context)
        try {
            withContext(Dispatchers.IO) {
                val token = ctx?.let { getSavedToken(it) }
                if (!token.isNullOrBlank() && ctx != null) {
                    PohNetworkProvider.init(ctx)
                    if (PohNetworkProvider.cookieJar.hasValidSessionCookie()) {
                        withTimeoutOrNull(4_000L) {
                            runCatching {
                                val response = PohNetworkProvider.apiService.deleteFcmToken(
                                    FcmTokenDeleteRequest(token = token)
                                )
                                if (response.isSuccessful) {
                                    Log.d(TAG, "FCM token unregistered on logout")
                                } else {
                                    Log.w(TAG, "FCM token unregister returned HTTP ${response.code()}")
                                }
                            }.onFailure { err ->
                                Log.w(TAG, "FCM token unregister failed (non-blocking)", err)
                            }
                        }
                    }
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Unexpected error unregistering FCM token on logout", t)
        } finally {
            if (ctx != null) {
                clearSavedToken(ctx)
            }
            sessionTokenSynced.set(false)
        }
    }

    /** Returns true only when the backend accepted the token (HTTP 2xx). */
    private suspend fun postTokenToBackend(token: String): Boolean {
        val deviceLabel = Build.MODEL?.trim().orEmpty().ifEmpty { "Android" }
        return runCatching {
            val response = PohNetworkProvider.apiService.registerFcmToken(
                FcmTokenRegisterRequest(
                    token = token,
                    deviceLabel = deviceLabel
                )
            )
            if (response.isSuccessful) {
                Log.d(TAG, "FCM token registered successfully for $deviceLabel")
                true
            } else {
                Log.w(TAG, "FCM token registration returned HTTP ${response.code()} (non-fatal)")
                false
            }
        }.onFailure { err ->
            Log.w(TAG, "FCM token registration request failed (non-fatal)", err)
        }.getOrDefault(false)
    }

    private suspend fun fetchFirebaseToken(): String? {
        return withTimeoutOrNull(8_000L) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                        if (!cont.isActive) return@addOnCompleteListener
                        if (task.isSuccessful) {
                            cont.resume(task.result?.takeIf { it.isNotBlank() })
                        } else {
                            Log.w(TAG, "FirebaseMessaging token fetch failed", task.exception)
                            cont.resume(null)
                        }
                    }
                }.onFailure { err ->
                    Log.w(TAG, "FirebaseMessaging unavailable", err)
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }
}
