package com.comacomltd.laughatthenews

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.comacomltd.laughatthenews.R
// import com.comacomltd.laughatthenews.ui.main.MainActivity // ⚠️ Commented out for Phase 3
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val CHANNEL_ID = "general_channel"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "✅ New device token generated: $token")
        // ⚠️ For Phase 3, we do NOT save this token to Firestore yet
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d("FCM", "📩 Message received from: ${remoteMessage.from}")

        val title = remoteMessage.notification?.title
            ?: getString(R.string.fcm_title_default)

        val body = remoteMessage.notification?.body
            ?: getString(R.string.fcm_body_default)

        Log.d("FCM", "📰 Notification Title: $title")
        Log.d("FCM", "📜 Notification Body: $body")

        if (remoteMessage.data.isNotEmpty()) {
            Log.d("FCM", "📦 Data payload: ${remoteMessage.data}")
        }

        showNotification(title, body)
    }

    private fun showNotification(title: String, body: String) {
        createNotificationChannelIfNeeded()

        // ⚠️ Phase 3 placeholder: MainActivity does not exist yet
        // val intent = Intent(this, MainActivity::class.java).apply {
        //     flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        // }
        val intent = Intent() // Temporary placeholder

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)

        val notificationManager = NotificationManagerCompat.from(this)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            notificationManager.notify(
                System.currentTimeMillis().toInt(),
                notificationBuilder.build()
            )
        } else {
            Log.w("FCM", "🚫 POST_NOTIFICATIONS permission not granted.")
        }
    }

    private fun createNotificationChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = getString(R.string.fcm_channel_name)
            val descriptionText = getString(R.string.fcm_channel_description)
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel(
                CHANNEL_ID,
                name,
                importance
            ).apply {
                description = descriptionText
            }

            val notificationManager =
                getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
}