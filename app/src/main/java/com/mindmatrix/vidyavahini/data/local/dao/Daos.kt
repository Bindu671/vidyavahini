package com.mindmatrix.vidyavahini.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mindmatrix.vidyavahini.data.local.entity.AlertEntity
import com.mindmatrix.vidyavahini.data.local.entity.PendingActionEntity
import com.mindmatrix.vidyavahini.data.local.entity.RecentPingEntity
import com.mindmatrix.vidyavahini.data.local.entity.RouteEntity
import com.mindmatrix.vidyavahini.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles LIMIT 1")
    suspend fun getProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles")
    suspend fun clear()
}

@Dao
interface RouteDao {
    @Query("SELECT * FROM routes ORDER BY routeType, nameEn")
    fun observeRoutes(): Flow<List<RouteEntity>>

    @Query("SELECT * FROM routes WHERE id = :routeId LIMIT 1")
    fun observeRoute(routeId: String): Flow<RouteEntity?>

    @Query("SELECT * FROM routes WHERE id = :routeId LIMIT 1")
    suspend fun getRoute(routeId: String): RouteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(routes: List<RouteEntity>)
}

@Dao
interface RecentPingDao {
    @Query("SELECT * FROM recent_pings WHERE routeId = :routeId ORDER BY timestampMillis DESC LIMIT 20")
    fun observeRecent(routeId: String): Flow<List<RecentPingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(ping: RecentPingEntity)

    @Query("UPDATE recent_pings SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}

@Dao
interface AlertDao {
    @Query("SELECT * FROM alerts WHERE routeId = :routeId ORDER BY createdAtMillis DESC")
    fun observeAlerts(routeId: String): Flow<List<AlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(alert: AlertEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(alerts: List<AlertEntity>)
}

@Dao
interface PendingActionDao {
    @Query("SELECT * FROM pending_actions ORDER BY createdAtMillis")
    fun observePending(): Flow<List<PendingActionEntity>>

    @Query("SELECT * FROM pending_actions ORDER BY createdAtMillis")
    suspend fun getAll(): List<PendingActionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(action: PendingActionEntity)

    @Query("DELETE FROM pending_actions WHERE actionId = :actionId")
    suspend fun delete(actionId: String)
}
