package com.example.secureintruder.utils

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.secureintruder.R

/**
 * Helper class for creating and managing notifications
 */
class NotificationHelper(private val context: Context) {
    
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    /**
     * Create a notification channel (required for Android 8.0+)
     */
    fun createNotificationChannel(channelId: String, name: String, description: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                name,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                this.description = description
            }
            
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    /**
     * Create a notification
     */
    fun createNotification(
        channelId: String,
        title: String,
        content: String,
        autoCancel: Boolean = false
    ): Notification {
        return NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_notification)
            .setAutoCancel(autoCancel)
            .build()
    }
    
    /**
     * Show a notification
     */
    fun showNotification(
        notificationId: Int,
        channelId: String,
        title: String,
        content: String
    ) {
        val notification = createNotification(channelId, title, content, true)
        notificationManager.notify(notificationId, notification)
    }
    
    /**
     * Cancel a notification
     */
    fun cancelNotification(notificationId: Int) {
        notificationManager.cancel(notificationId)
    }
}