package com.fcm.real

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FirebaseNotificationService: FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        message.data.isNotEmpty().let {
            when (message.data["channel_id"]) {
                "call_channel" -> {
                    val hashMap = HashMap(message.data)
                    val serviceIntent = Intent(this, CallNotificationService::class.java).apply {
                        putExtra("data", hashMap)
                    }
                    this.startForegroundService(serviceIntent)
                }
                else -> {
                    showNotification(
                        message.data["title"],
                        message.data["text"],
                    )
                }
            }
        }
    }

    private fun showNotification(title: String?, body: String?) {
        val channelId = "HighPriorityChannel"
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel for Android O and above
        val channel = NotificationChannel(
            channelId,
            "High Priority Notifications",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Channel for important notifications that can wake the device."
        }
        notificationManager.createNotificationChannel(channel)
        notificationManager.notify(0, notificationBuilder.build())
    }
}