package com.example.forkmathgame.reminder


import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.RemoteViews
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.forkmathgame.R
import com.example.forkmathgame.page.home.HomeActivity

class NotificationsHelper(context: Context) {

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                var notificationChannel = NotificationChannel(CHANNEL_ID_REMINDER, context.resources.getString(
                    R.string.math_game_app_name), NotificationManager.IMPORTANCE_HIGH)
                notificationChannel.enableLights(true)
                notificationChannel.enableVibration(true)
                notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                notificationManager?.createNotificationChannel(notificationChannel)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showReminderNotification(context: Context) {
        try {
            val contentIntent = Intent(context, HomeActivity::class.java)
            val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val contentPendingIntent = PendingIntent.getActivity(context, 0, contentIntent,
                pendingIntentFlags)
            val remoteViews = RemoteViews(context.packageName, R.layout.layout_notification_reminder)
            remoteViews.setTextViewText(R.id.tv_title, context.getString(R.string.math_reminder_title))
            remoteViews.setTextViewText(R.id.tv_hint, context.getString(R.string.math_reminder_text))

            val notification = NotificationCompat.Builder(context, CHANNEL_ID_REMINDER)
                .setContent(remoteViews)
                .setSmallIcon(R.drawable.pic_ic_notification_small_icon)
                .setContentIntent(contentPendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(Notification.DEFAULT_ALL)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelReminderNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(REMINDER_NOTIFICATION_ID)
    }
    companion object {
        private const val CHANNEL_ID_REMINDER = "math"
        private const val REMINDER_NOTIFICATION_ID = 2157

        @Volatile
        private var instance: NotificationsHelper? = null

        fun getInstance(context: Context): NotificationsHelper {
            return instance ?: synchronized(this) {
                instance ?: NotificationsHelper(context).also { instance = it }
            }
        }
    }
}