package com.mindmatrix.vidyavahini

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import com.mindmatrix.vidyavahini.notifications.NotificationHelper

class VidyaVahiniApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        runCatching {
            FirebaseDatabase.getInstance(getString(R.string.firebase_database_url)).setPersistenceEnabled(true)
        }
        ServiceLocator.init(this)
        NotificationHelper.ensureChannels(this)
    }
}
