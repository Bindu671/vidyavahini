package com.mindmatrix.vidyavahini.data.repository

import com.mindmatrix.vidyavahini.data.local.dao.PendingActionDao
import com.mindmatrix.vidyavahini.data.local.dao.RecentPingDao
import com.mindmatrix.vidyavahini.data.local.toEntity
import com.mindmatrix.vidyavahini.data.local.toModel
import com.mindmatrix.vidyavahini.data.model.BusPing
import com.mindmatrix.vidyavahini.data.model.BusStatus
import com.mindmatrix.vidyavahini.data.model.PendingAction
import com.mindmatrix.vidyavahini.data.model.Stop
import com.mindmatrix.vidyavahini.data.model.TransportRoute
import com.mindmatrix.vidyavahini.data.model.UserProfile
import com.mindmatrix.vidyavahini.data.remote.FirebaseRealtimeDataSource
import com.mindmatrix.vidyavahini.util.JsonPayloads
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

class BusRepository(
    private val remote: FirebaseRealtimeDataSource,
    private val pingDao: RecentPingDao,
    private val pendingDao: PendingActionDao
) {
    private val uploadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun observeBusStatus(routeId: String): Flow<BusStatus?> = remote.observeBusStatus(routeId)

    fun observeRecentPings(routeId: String): Flow<List<BusPing>> =
        pingDao.observeRecent(routeId).map { list -> list.map { it.toModel() } }

    suspend fun reportBusCrossed(profile: UserProfile, route: TransportRoute, stop: Stop): Result<Unit> {
        val nextStopId = route.stops.firstOrNull { it.order == stop.order + 1 }?.id.orEmpty()
        val now = System.currentTimeMillis()
        val ping = BusPing(
            id = UUID.randomUUID().toString(),
            routeId = route.id,
            stopId = stop.id,
            landmarkKn = stop.nameKn,
            landmarkEn = stop.nameEn,
            userId = profile.uid,
            timestampMillis = now,
            synced = false
        )
        val status = BusStatus(
            routeId = route.id,
            currentStopId = stop.id,
            currentLandmarkKn = stop.nameKn,
            currentLandmarkEn = stop.nameEn,
            nextStopId = nextStopId,
            updatedBy = profile.uid,
            updatedAtMillis = now,
            status = "RUNNING"
        )

        pingDao.upsert(ping.toEntity())
        pendingDao.upsert(
            PendingAction(
                actionId = ping.id,
                type = "PING",
                payload = JsonPayloads.ping(ping, status, profile),
                createdAtMillis = now
            ).toEntity()
        )

        uploadScope.launch {
            uploadPendingPing(profile, ping, status)
        }

        return Result.success(Unit)
    }

    private suspend fun uploadPendingPing(profile: UserProfile, ping: BusPing, status: BusStatus) {
        runCatching {
            withTimeout(8_000) {
                try {
                    remote.savePingAndStatus(ping, status)
                } catch (firstError: Throwable) {
                    // Rules check /users/{uid}/routeId. If the route profile
                    // has not reached Firebase yet, save it once and retry.
                    remote.saveUser(profile)
                    remote.savePingAndStatus(ping, status)
                }
            }
            pingDao.markSynced(ping.id)
            pendingDao.delete(ping.id)
        }
    }
}
