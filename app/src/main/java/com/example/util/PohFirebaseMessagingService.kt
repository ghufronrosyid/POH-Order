package com.example.util

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Receives FCM messages from the order backend (new orders, payment proofs) and
 * posts them through the same notification channel used by foreground polling
 * alerts, so the behavior is identical whether the alert came from polling or push.
 *
 * The backend should send DATA-only messages (no "notification" payload) so this
 * callback also runs while the app is in the background. See docs/FCM_SETUP.md.
 */
class PohFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        FcmTokenManager.onNewToken(applicationContext, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.data["title"] ?: message.notification?.title ?: return
        val body = message.data["body"] ?: message.notification?.body ?: ""
        Log.d(TAG, "FCM message received: $title")
        OrderAlertNotifier.notifyNewActivity(applicationContext, title, body)
    }

    private companion object {
        const val TAG = "PohFcmService"
    }
}
