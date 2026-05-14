package com.mindmatrix.vidyavahini

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.mindmatrix.vidyavahini.data.local.AppDatabase
import com.mindmatrix.vidyavahini.data.remote.FirebaseAuthDataSource
import com.mindmatrix.vidyavahini.data.remote.FirebaseRealtimeDataSource
import com.mindmatrix.vidyavahini.data.repository.AlertRepository
import com.mindmatrix.vidyavahini.data.repository.AuthRepository
import com.mindmatrix.vidyavahini.data.repository.BusRepository
import com.mindmatrix.vidyavahini.data.repository.ParentNotificationRepository
import com.mindmatrix.vidyavahini.data.repository.RouteRepository
import com.mindmatrix.vidyavahini.data.repository.SettingsRepository
import com.mindmatrix.vidyavahini.data.repository.SyncRepository
import com.mindmatrix.vidyavahini.util.NetworkMonitor

/**
 * Small dependency container. It keeps the sample app admin-ready without adding
 * a DI framework; Hilt can be introduced later without moving business logic.
 */
object ServiceLocator {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val database: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, "vidya_vahini.db")
            .build()
    }

    private val firebaseSource: FirebaseRealtimeDataSource by lazy {
        FirebaseRealtimeDataSource(
            FirebaseDatabase.getInstance(appContext.getString(R.string.firebase_database_url)).reference
        )
    }

    private val authSource: FirebaseAuthDataSource by lazy {
        FirebaseAuthDataSource(FirebaseAuth.getInstance())
    }

    val networkMonitor: NetworkMonitor by lazy { NetworkMonitor(appContext) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(appContext) }
    val authRepository: AuthRepository by lazy {
        AuthRepository(authSource, firebaseSource, database.userProfileDao(), database.pendingActionDao())
    }
    val routeRepository: RouteRepository by lazy {
        RouteRepository(firebaseSource, database.routeDao())
    }
    val busRepository: BusRepository by lazy {
        BusRepository(firebaseSource, database.recentPingDao(), database.pendingActionDao())
    }
    val alertRepository: AlertRepository by lazy {
        AlertRepository(firebaseSource, database.alertDao(), database.pendingActionDao())
    }
    val parentNotificationRepository: ParentNotificationRepository by lazy {
        ParentNotificationRepository(firebaseSource, database.pendingActionDao())
    }
    val syncRepository: SyncRepository by lazy {
        SyncRepository(firebaseSource, authSource, database.pendingActionDao(), database.recentPingDao())
    }
}
