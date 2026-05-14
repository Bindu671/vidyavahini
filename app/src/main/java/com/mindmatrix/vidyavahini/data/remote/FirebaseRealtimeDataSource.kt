package com.mindmatrix.vidyavahini.data.remote

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.mindmatrix.vidyavahini.data.model.BusPing
import com.mindmatrix.vidyavahini.data.model.BusStatus
import com.mindmatrix.vidyavahini.data.model.ParentNotification
import com.mindmatrix.vidyavahini.data.model.RouteAlert
import com.mindmatrix.vidyavahini.data.model.TransportRoute
import com.mindmatrix.vidyavahini.data.model.UserProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRealtimeDataSource(private val root: DatabaseReference) {

    suspend fun saveUser(profile: UserProfile) {
        root.child(FirebasePaths.USERS).child(profile.uid).setValue(profile).await()
    }

    suspend fun fetchRoutes(): List<TransportRoute> {
        val snapshot = root.child(FirebasePaths.ROUTES).get().await()
        return snapshot.children.mapNotNull { it.getValue(TransportRoute::class.java) }
    }

    suspend fun savePing(ping: BusPing) {
        root.child(FirebasePaths.PINGS)
            .child(ping.routeId)
            .child(ping.id)
            .setValue(ping.copy(synced = true))
            .await()
    }

    suspend fun saveBusStatus(status: BusStatus) {
        root.child(FirebasePaths.BUS_STATUS)
            .child(status.routeId)
            .setValue(status)
            .await()
    }

    suspend fun savePingAndStatus(ping: BusPing, status: BusStatus) {
        val updates = mapOf(
            "/${FirebasePaths.PINGS}/${ping.routeId}/${ping.id}" to ping.copy(synced = true),
            "/${FirebasePaths.BUS_STATUS}/${status.routeId}" to status
        )
        root.updateChildren(updates).await()
    }

    fun observeBusStatus(routeId: String): Flow<BusStatus?> =
        root.child(FirebasePaths.BUS_STATUS).child(routeId).asFlow { it.getValue(BusStatus::class.java) }

    fun observeAlerts(routeId: String): Flow<List<RouteAlert>> =
        root.child(FirebasePaths.ALERTS).child(routeId).asListFlow { it.getValue(RouteAlert::class.java) }

    suspend fun saveAlert(alert: RouteAlert) {
        root.child(FirebasePaths.ALERTS)
            .child(alert.routeId)
            .child(alert.id)
            .setValue(alert)
            .await()
    }

    suspend fun saveParentNotification(notification: ParentNotification) {
        root.child(FirebasePaths.PARENT_NOTIFICATIONS)
            .child(notification.uid)
            .child(notification.id)
            .setValue(notification)
            .await()
    }

    private fun <T> DatabaseReference.asFlow(mapper: (DataSnapshot) -> T): Flow<T?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(mapper(snapshot))
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        addValueEventListener(listener)
        awaitClose { removeEventListener(listener) }
    }

    private fun <T> DatabaseReference.asListFlow(mapper: (DataSnapshot) -> T?): Flow<List<T>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.children.mapNotNull(mapper))
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        addValueEventListener(listener)
        awaitClose { removeEventListener(listener) }
    }
}
