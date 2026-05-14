package com.mindmatrix.vidyavahini.data.local

import com.mindmatrix.vidyavahini.data.local.entity.AlertEntity
import com.mindmatrix.vidyavahini.data.local.entity.PendingActionEntity
import com.mindmatrix.vidyavahini.data.local.entity.RecentPingEntity
import com.mindmatrix.vidyavahini.data.local.entity.RouteEntity
import com.mindmatrix.vidyavahini.data.local.entity.UserProfileEntity
import com.mindmatrix.vidyavahini.data.model.BusPing
import com.mindmatrix.vidyavahini.data.model.PendingAction
import com.mindmatrix.vidyavahini.data.model.RouteAlert
import com.mindmatrix.vidyavahini.data.model.Stop
import com.mindmatrix.vidyavahini.data.model.TransportRoute
import com.mindmatrix.vidyavahini.data.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

fun UserProfileEntity.toModel() = UserProfile(
    uid = uid,
    phone = phone,
    name = name,
    college = college,
    routeId = routeId,
    stopId = stopId,
    emergencyContact = emergencyContact,
    language = language,
    parentNotificationEnabled = parentNotificationEnabled
)

fun UserProfile.toEntity() = UserProfileEntity(
    uid = uid,
    phone = phone,
    name = name,
    college = college,
    routeId = routeId,
    stopId = stopId,
    emergencyContact = emergencyContact,
    language = language,
    parentNotificationEnabled = parentNotificationEnabled
)

fun RouteEntity.toModel() = TransportRoute(
    id = id,
    routeType = routeType,
    nameKn = nameKn,
    nameEn = nameEn,
    stops = stopsJson.toStops(),
    updatedAtMillis = updatedAtMillis
)

fun TransportRoute.toEntity() = RouteEntity(
    id = id,
    routeType = routeType,
    nameKn = nameKn,
    nameEn = nameEn,
    stopsJson = stops.toStopsJson(),
    updatedAtMillis = updatedAtMillis
)

fun RecentPingEntity.toModel() = BusPing(
    id = id,
    routeId = routeId,
    stopId = stopId,
    landmarkKn = landmarkKn,
    landmarkEn = landmarkEn,
    userId = userId,
    timestampMillis = timestampMillis,
    synced = synced
)

fun BusPing.toEntity() = RecentPingEntity(
    id = id,
    routeId = routeId,
    stopId = stopId,
    landmarkKn = landmarkKn,
    landmarkEn = landmarkEn,
    userId = userId,
    timestampMillis = timestampMillis,
    synced = synced
)

fun AlertEntity.toModel() = RouteAlert(
    id = id,
    routeId = routeId,
    type = type,
    titleKn = titleKn,
    titleEn = titleEn,
    messageKn = messageKn,
    messageEn = messageEn,
    createdBy = createdBy,
    createdAtMillis = createdAtMillis,
    active = active,
    alternateOptions = alternateOptions
)

fun RouteAlert.toEntity() = AlertEntity(
    id = id,
    routeId = routeId,
    type = type,
    titleKn = titleKn,
    titleEn = titleEn,
    messageKn = messageKn,
    messageEn = messageEn,
    createdBy = createdBy,
    createdAtMillis = createdAtMillis,
    active = active,
    alternateOptions = alternateOptions
)

fun PendingActionEntity.toModel() = PendingAction(actionId, type, payload, createdAtMillis)
fun PendingAction.toEntity() = PendingActionEntity(actionId, type, payload, createdAtMillis)

fun List<Stop>.toStopsJson(): String {
    val array = JSONArray()
    forEach { stop ->
        array.put(
            JSONObject()
                .put("id", stop.id)
                .put("nameKn", stop.nameKn)
                .put("nameEn", stop.nameEn)
                .put("order", stop.order)
                .put("avgMinutesFromStart", stop.avgMinutesFromStart)
                .put("latitude", stop.latitude)
                .put("longitude", stop.longitude)
        )
    }
    return array.toString()
}

fun String.toStops(): List<Stop> {
    if (isBlank()) return emptyList()
    val array = JSONArray(this)
    return buildList {
        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)
            add(
                Stop(
                    id = item.optString("id"),
                    nameKn = item.optString("nameKn"),
                    nameEn = item.optString("nameEn"),
                    order = item.optInt("order"),
                    avgMinutesFromStart = item.optInt("avgMinutesFromStart"),
                    latitude = item.optDouble("latitude"),
                    longitude = item.optDouble("longitude")
                )
            )
        }
    }
}
