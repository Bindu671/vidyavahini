package com.mindmatrix.vidyavahini.data.repository

import com.mindmatrix.vidyavahini.data.local.dao.AlertDao
import com.mindmatrix.vidyavahini.data.local.dao.PendingActionDao
import com.mindmatrix.vidyavahini.data.local.toEntity
import com.mindmatrix.vidyavahini.data.local.toModel
import com.mindmatrix.vidyavahini.data.model.PendingAction
import com.mindmatrix.vidyavahini.data.model.RouteAlert
import com.mindmatrix.vidyavahini.data.model.UserProfile
import com.mindmatrix.vidyavahini.data.remote.FirebaseRealtimeDataSource
import com.mindmatrix.vidyavahini.util.JsonPayloads
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class AlertRepository(
    private val remote: FirebaseRealtimeDataSource,
    private val alertDao: AlertDao,
    private val pendingDao: PendingActionDao
) {
    fun observeAlerts(routeId: String): Flow<List<RouteAlert>> = alertDao.observeAlerts(routeId)
        .map { entities -> entities.map { it.toModel() } }

    suspend fun refreshRemoteAlerts(routeId: String) {
        remote.observeAlerts(routeId).collect { alerts ->
            alertDao.upsertAll(alerts.map { it.toEntity() })
        }
    }

    suspend fun reportBreakdown(profile: UserProfile): Result<RouteAlert> {
        val now = System.currentTimeMillis()
        val alert = RouteAlert(
            id = UUID.randomUUID().toString(),
            routeId = profile.routeId,
            type = "BREAKDOWN",
            titleKn = "ಬಸ್ ಸಮಸ್ಯೆ",
            titleEn = "Bus breakdown",
            messageKn = "ಈ ಮಾರ್ಗದ ಬಸ್‌ನಲ್ಲಿ ಸಮಸ್ಯೆ ವರದಿ ಆಗಿದೆ. ಹತ್ತಿರದ ಬಸ್ ನಿಲ್ದಾಣದಲ್ಲಿ ನಿರೀಕ್ಷಿಸಿ.",
            messageEn = "A breakdown was reported on this route. Wait at the nearest safe bus stop.",
            createdBy = profile.uid,
            createdAtMillis = now,
            alternateOptions = "KSRTC local bus, shared auto, call college transport office"
        )
        alertDao.upsert(alert.toEntity())
        return try {
            remote.saveAlert(alert)
            Result.success(alert)
        } catch (error: Throwable) {
            pendingDao.upsert(
                PendingAction(
                    actionId = alert.id,
                    type = "ALERT",
                    payload = JsonPayloads.alert(alert),
                    createdAtMillis = now
                ).toEntity()
            )
            Result.failure(error)
        }
    }
}
