package com.mindmatrix.vidyavahini.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class VidyaFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: "Vidya-Vahini"
        val body = message.notification?.body ?: message.data["body"] ?: "Route update received"
        NotificationHelper.show(this, title, body)
    }
}
