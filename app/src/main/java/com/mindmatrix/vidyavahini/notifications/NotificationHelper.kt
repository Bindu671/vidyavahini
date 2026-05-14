package com.mindmatrix.vidyavahini.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mindmatrix.vidyavahini.MainActivity
import com.mindmatrix.vidyavahini.R
import kotlin.random.Random

object NotificationHelper {
    const val ROUTE_CHANNEL = "route_updates"
    const val SAFETY_CHANNEL = "safety_updates"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channels = listOf(
            NotificationChannel(ROUTE_CHANNEL, "Route updates", NotificationManager.IMPORTANCE_HIGH),
            NotificationChannel(SAFETY_CHANNEL, "Safety updates", NotificationManager.IMPORTANCE_DEFAULT)
        )
        manager.createNotificationChannels(channels)
    }

    fun show(context: Context, title: String, message: String, channelId: String = ROUTE_CHANNEL) {
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(Random.nextInt(), notification)
        }
    }
}
