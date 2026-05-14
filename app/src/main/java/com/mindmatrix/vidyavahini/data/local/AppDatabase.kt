package com.mindmatrix.vidyavahini.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mindmatrix.vidyavahini.data.local.dao.AlertDao
import com.mindmatrix.vidyavahini.data.local.dao.PendingActionDao
import com.mindmatrix.vidyavahini.data.local.dao.RecentPingDao
import com.mindmatrix.vidyavahini.data.local.dao.RouteDao
import com.mindmatrix.vidyavahini.data.local.dao.UserProfileDao
import com.mindmatrix.vidyavahini.data.local.entity.AlertEntity
import com.mindmatrix.vidyavahini.data.local.entity.PendingActionEntity
import com.mindmatrix.vidyavahini.data.local.entity.RecentPingEntity
import com.mindmatrix.vidyavahini.data.local.entity.RouteEntity
import com.mindmatrix.vidyavahini.data.local.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,
        RouteEntity::class,
        RecentPingEntity::class,
        AlertEntity::class,
        PendingActionEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun routeDao(): RouteDao
    abstract fun recentPingDao(): RecentPingDao
    abstract fun alertDao(): AlertDao
    abstract fun pendingActionDao(): PendingActionDao
}
