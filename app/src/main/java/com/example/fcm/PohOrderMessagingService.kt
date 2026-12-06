package com.example.fcm

import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Receives Firebase Cloud Messaging data payloads for new orders (NEW_ORDER)
 * and uploaded payment proofs (PROOF_UPLOADED), posting system notifications on
 * channel "poh_order" that open the corresponding order detail screen on tap.
 */
class PohOrderMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token refreshed")
        PohFcmManager.saveToken(applicationContext, token)
        PohFcmManager.onNewTokenReceived(applicationContext, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val notif = message.notification
        // Nothing to show when there is neither a data nor a notification payload.
        if (data.isEmpty() && notif == null) return

        val type = data["type"]?.trim().orEmpty()
        val orderId = data["orderId"]?.trim()?.takeIf { it.isNotEmpty() }
        val code = data["code"]?.trim().orEmpty()
        // Backend sends the real title/body in the notification payload
        // (data only carries type/orderId/code). Read notification first,
        // fall back to data, then to the generic defaults.
        val title = notif?.title?.takeIf { it.isNotBlank() }
            ?: data["title"]?.takeIf { it.isNotBlank() }
            ?: DEFAULT_TITLE
        val body = notif?.body?.takeIf { it.isNotBlank() }
            ?: data["body"]?.takeIf { it.isNotBlank() }
            ?: DEFAULT_BODY

        PohFcmManager.ensureNotificationChannel(applicationContext)

        if (!PohFcmManager.hasNotificationPermission(applicationContext)) {
            Log.d(TAG, "POST_NOTIFICATIONS not granted; skipping system notification display")
            return
        }

        // AN-R6: id notifikasi stabil dari orderId + tipe notifikasi —
        // hashCode() orderId saja bisa tabrakan antar dua pesanan berbeda
        // (dan antar tipe NEW_ORDER vs PROOF_UPLOADED untuk pesanan yang
        // sama, yang sebelumnya saling menimpa). Tanpa orderId, pakai
        // waktu saat ini seperti sebelumnya.
        val notificationId = if (orderId != null) {
            "$type|$orderId".hashCode()
        } else {
            System.currentTimeMillis().toInt()
        }

        val tapIntent = Intent(applicationContext, MainActivity::class.java).apply {
            action = PohFcmManager.ACTION_OPEN_ORDER
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (orderId != null) putExtra(PohFcmManager.EXTRA_ORDER_ID, orderId)
            if (code.isNotEmpty()) putExtra(PohFcmManager.EXTRA_ORDER_CODE, code)
            if (type.isNotEmpty()) putExtra(PohFcmManager.EXTRA_NOTIF_TYPE, type)
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, PohFcmManager.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(notificationId, notification)
        }.onFailure { err ->
            Log.w(TAG, "Failed to post FCM notification", err)
        }
    }

    companion object {
        private const val TAG = "PohFcmService"
        private const val DEFAULT_TITLE = "POH Order"
        private const val DEFAULT_BODY = "Ada update pesanan baru"
    }
}
