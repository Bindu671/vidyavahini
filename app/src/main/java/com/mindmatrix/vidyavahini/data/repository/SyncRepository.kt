package com.mindmatrix.vidyavahini.data.repository

import com.mindmatrix.vidyavahini.data.local.dao.PendingActionDao
import com.mindmatrix.vidyavahini.data.local.dao.RecentPingDao
import com.mindmatrix.vidyavahini.data.remote.FirebaseAuthDataSource
import com.mindmatrix.vidyavahini.data.remote.FirebaseRealtimeDataSource
import kotlinx.coroutines.flow.map
import org.json.JSONObject

data class SyncSummary(
    val synced: Int,
    val failed: Int,
    val lastError: String = ""
)

class SyncRepository(
    private val remote: FirebaseRealtimeDataSource,
    private val auth: FirebaseAuthDataSource,
    private val pendingDao: PendingActionDao,
    private val pingDao: RecentPingDao
) {
    val pendingCount = pendingDao.observePending().map { it.size }

    suspend fun syncPending(): Result<SyncSummary> = runCatching {
        val currentUid = auth.currentUid
        val pending = pendingDao.getAll()
        if (currentUid.isNullOrBlank()) {
            return@runCatching SyncSummary(
                synced = 0,
                failed = pending.size,
                lastError = "Login with Firebase OTP first. Demo mode cannot sync to Firebase."
            )
        }

        var synced = 0
        var failed = 0
        var lastError = ""
        pending.forEach { action ->
            val result = runCatching {
                when (action.type) {
                    "PING" -> {
                        val root = JSONObject(action.payload)
                        if (root.has("profile")) {
                            remote.saveUser(root.getJSONObject("profile").toUserProfile(currentUid))
                        }
                        val pingJson = root.getJSONObject("ping")
                        val statusJson = root.getJSONObject("status")
                        val ping = pingJson.toBusPing(currentUid)
                        val status = statusJson.toBusStatus(currentUid)
                        remote.savePingAndStatus(ping, status)
                        pingDao.markSynced(ping.id)
                    }
                    "ALERT" -> remote.saveAlert(JSONObject(action.payload).toAlert(currentUid))
                    "PARENT_NOTIFICATION" -> remote.saveParentNotification(JSONObject(action.payload).toParent(currentUid))
                    "USER_PROFILE" -> remote.saveUser(JSONObject(action.payload).toUserProfile(currentUid))
                }
            }
            if (result.isSuccess) {
                pendingDao.delete(action.actionId)
                synced++
            } else {
                failed++
                lastError = result.exceptionOrNull()?.localizedMessage ?: "Sync failed"
            }
        }
        SyncSummary(synced = synced, failed = failed, lastError = lastError)
    }
}

private fun JSONObject.toBusPing(currentUid: String? = null) = com.mindmatrix.vidyavahini.data.model.BusPing(
    id = getString("id"),
    routeId = getString("routeId"),
    stopId = getString("stopId"),
    landmarkKn = getString("landmarkKn"),
    landmarkEn = getString("landmarkEn"),
    userId = currentUid ?: getString("userId"),
    timestampMillis = getLong("timestampMillis"),
    synced = true
)

private fun JSONObject.toBusStatus(currentUid: String? = null) = com.mindmatrix.vidyavahini.data.model.BusStatus(
    routeId = getString("routeId"),
    currentStopId = getString("currentStopId"),
    currentLandmarkKn = getString("currentLandmarkKn"),
    currentLandmarkEn = getString("currentLandmarkEn"),
    nextStopId = optString("nextStopId"),
    updatedBy = currentUid ?: getString("updatedBy"),
    updatedAtMillis = getLong("updatedAtMillis"),
    status = optString("status", "RUNNING"),
    delayMinutes = optInt("delayMinutes")
)

private fun JSONObject.toAlert(currentUid: String? = null) = com.mindmatrix.vidyavahini.data.model.RouteAlert(
    id = getString("id"),
    routeId = getString("routeId"),
    type = getString("type"),
    titleKn = getString("titleKn"),
    titleEn = getString("titleEn"),
    messageKn = getString("messageKn"),
    messageEn = getString("messageEn"),
    createdBy = currentUid ?: getString("createdBy"),
    createdAtMillis = getLong("createdAtMillis"),
    active = optBoolean("active", true),
    alternateOptions = optString("alternateOptions")
)

private fun JSONObject.toParent(currentUid: String? = null) = com.mindmatrix.vidyavahini.data.model.ParentNotification(
    id = getString("id"),
    uid = currentUid ?: getString("uid"),
    emergencyContact = getString("emergencyContact"),
    messageKn = getString("messageKn"),
    messageEn = getString("messageEn"),
    createdAtMillis = getLong("createdAtMillis")
)

private fun JSONObject.toUserProfile(currentUid: String? = null) = com.mindmatrix.vidyavahini.data.model.UserProfile(
    uid = currentUid ?: getString("uid"),
    phone = optString("phone"),
    name = optString("name"),
    college = optString("college"),
    routeId = optString("routeId"),
    stopId = optString("stopId"),
    emergencyContact = optString("emergencyContact"),
    language = optString("language", "kn"),
    parentNotificationEnabled = optBoolean("parentNotificationEnabled", true)
)
