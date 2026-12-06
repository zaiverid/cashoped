package com.cashoped.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.model.AppNotification
import com.cashoped.ui.main.MainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

class CashopedMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val app = applicationContext as? CashopedApp ?: return
        if (!app.securePrefs.isLoggedIn()) return
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { app.apiService.registerFcmToken(mapOf("fcm_token" to token)) }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val app = applicationContext as? CashopedApp ?: return
        val category = message.data["category"] ?: "TRANSACTION"
        if (category == "TRANSACTION" && !app.securePrefs.notifTxEnabled) return
        if (category == "PROMO" && !app.securePrefs.notifPromoEnabled) return

        val title = message.notification?.title ?: message.data["title"] ?: getString(R.string.app_name)
        val body = message.notification?.body ?: message.data["body"] ?: return
        val txId = message.data["transaction_id"]

        CoroutineScope(Dispatchers.IO).launch {
            app.database.notificationDao().insert(
                AppNotification(
                    id = message.messageId ?: UUID.randomUUID().toString(),
                    title = title,
                    body = body,
                    category = category,
                    transactionId = txId
                )
            )
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CashopedApp.CHANNEL_TRANSACTIONS)
            .setSmallIcon(R.drawable.ic_notifications_outlined)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
