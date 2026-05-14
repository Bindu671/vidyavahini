package com.mindmatrix.vidyavahini.data.model

/**
 * Student profile stored both locally and under /users/{uid} in Firebase.
 * Default values keep Firebase Realtime Database deserialization safe.
 */
data class UserProfile(
    val uid: String = "",
    val phone: String = "",
    val name: String = "",
    val college: String = "",
    val routeId: String = "",
    val stopId: String = "",
    val emergencyContact: String = "",
    val language: String = "kn",
    val parentNotificationEnabled: Boolean = true
)

/** One bus stop or landmark in a rural route. */
data class Stop(
    val id: String = "",
    val nameKn: String = "",
    val nameEn: String = "",
    val order: Int = 0,
    val avgMinutesFromStart: Int = 0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

/** Route metadata and ordered stops. routeType is COLLEGE or SCHOOL. */
data class TransportRoute(
    val id: String = "",
    val routeType: String = "COLLEGE",
    val nameKn: String = "",
    val nameEn: String = "",
    val stops: List<Stop> = emptyList(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

/** Latest route-level bus position inferred from the most recent student ping. */
data class BusStatus(
    val routeId: String = "",
    val currentStopId: String = "",
    val currentLandmarkKn: String = "",
    val currentLandmarkEn: String = "",
    val nextStopId: String = "",
    val updatedBy: String = "",
    val updatedAtMillis: Long = 0L,
    val status: String = "RUNNING",
    val delayMinutes: Int = 0
)

/** A crowdsourced bus-crossed update. */
data class BusPing(
    val id: String = "",
    val routeId: String = "",
    val stopId: String = "",
    val landmarkKn: String = "",
    val landmarkEn: String = "",
    val userId: String = "",
    val timestampMillis: Long = 0L,
    val synced: Boolean = true
)

/** Route alert for breakdowns, delays, or admin notices. */
data class RouteAlert(
    val id: String = "",
    val routeId: String = "",
    val type: String = "INFO",
    val titleKn: String = "",
    val titleEn: String = "",
    val messageKn: String = "",
    val messageEn: String = "",
    val createdBy: String = "",
    val createdAtMillis: Long = 0L,
    val active: Boolean = true,
    val alternateOptions: String = ""
)

/** Parent notification entry. In production this can be consumed by Cloud Functions/SMS. */
data class ParentNotification(
    val id: String = "",
    val uid: String = "",
    val emergencyContact: String = "",
    val messageKn: String = "",
    val messageEn: String = "",
    val createdAtMillis: Long = 0L,
    val delivered: Boolean = false
)

/** Unsynced action stored locally and replayed when the network returns. */
data class PendingAction(
    val actionId: String = "",
    val type: String = "",
    val payload: String = "",
    val createdAtMillis: Long = 0L
)
