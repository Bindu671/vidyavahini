package com.mindmatrix.vidyavahini.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val uid: String,
    val phone: String,
    val name: String,
    val college: String,
    val routeId: String,
    val stopId: String,
    val emergencyContact: String,
    val language: String,
    val parentNotificationEnabled: Boolean
)

@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey val id: String,
    val routeType: String,
    val nameKn: String,
    val nameEn: String,
    /** Stops are stored as JSON to keep the required Room entity list compact. */
    val stopsJson: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "recent_pings")
data class RecentPingEntity(
    @PrimaryKey val id: String,
    val routeId: String,
    val stopId: String,
    val landmarkKn: String,
    val landmarkEn: String,
    val userId: String,
    val timestampMillis: Long,
    val synced: Boolean
)

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey val id: String,
    val routeId: String,
    val type: String,
    val titleKn: String,
    val titleEn: String,
    val messageKn: String,
    val messageEn: String,
    val createdBy: String,
    val createdAtMillis: Long,
    val active: Boolean,
    val alternateOptions: String
)

@Entity(tableName = "pending_actions")
data class PendingActionEntity(
    @PrimaryKey val actionId: String,
    val type: String,
    val payload: String,
    val createdAtMillis: Long
)
