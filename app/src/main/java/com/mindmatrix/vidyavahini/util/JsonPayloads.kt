package com.mindmatrix.vidyavahini.util

import com.mindmatrix.vidyavahini.data.model.BusPing
import com.mindmatrix.vidyavahini.data.model.BusStatus
import com.mindmatrix.vidyavahini.data.model.ParentNotification
import com.mindmatrix.vidyavahini.data.model.RouteAlert
import com.mindmatrix.vidyavahini.data.model.UserProfile
import org.json.JSONObject

object JsonPayloads {
    fun ping(ping: BusPing, status: BusStatus, profile: UserProfile? = null): String {
        val root = JSONObject()
            .put("ping", JSONObject()
                .put("id", ping.id)
                .put("routeId", ping.routeId)
                .put("stopId", ping.stopId)
                .put("landmarkKn", ping.landmarkKn)
                .put("landmarkEn", ping.landmarkEn)
                .put("userId", ping.userId)
                .put("timestampMillis", ping.timestampMillis))
            .put("status", JSONObject()
                .put("routeId", status.routeId)
                .put("currentStopId", status.currentStopId)
                .put("currentLandmarkKn", status.currentLandmarkKn)
                .put("currentLandmarkEn", status.currentLandmarkEn)
                .put("nextStopId", status.nextStopId)
                .put("updatedBy", status.updatedBy)
                .put("updatedAtMillis", status.updatedAtMillis)
                .put("status", status.status)
                .put("delayMinutes", status.delayMinutes))
        if (profile != null) {
            root.put("profile", JSONObject(userProfile(profile)))
        }
        return root.toString()
    }

    fun alert(alert: RouteAlert) = JSONObject()
        .put("id", alert.id)
        .put("routeId", alert.routeId)
        .put("type", alert.type)
        .put("titleKn", alert.titleKn)
        .put("titleEn", alert.titleEn)
        .put("messageKn", alert.messageKn)
        .put("messageEn", alert.messageEn)
        .put("createdBy", alert.createdBy)
        .put("createdAtMillis", alert.createdAtMillis)
        .put("active", alert.active)
        .put("alternateOptions", alert.alternateOptions)
        .toString()

    fun parent(notification: ParentNotification) = JSONObject()
        .put("id", notification.id)
        .put("uid", notification.uid)
        .put("emergencyContact", notification.emergencyContact)
        .put("messageKn", notification.messageKn)
        .put("messageEn", notification.messageEn)
        .put("createdAtMillis", notification.createdAtMillis)
        .toString()

    fun userProfile(profile: UserProfile) = JSONObject()
        .put("uid", profile.uid)
        .put("phone", profile.phone)
        .put("name", profile.name)
        .put("college", profile.college)
        .put("routeId", profile.routeId)
        .put("stopId", profile.stopId)
        .put("emergencyContact", profile.emergencyContact)
        .put("language", profile.language)
        .put("parentNotificationEnabled", profile.parentNotificationEnabled)
        .toString()
}
