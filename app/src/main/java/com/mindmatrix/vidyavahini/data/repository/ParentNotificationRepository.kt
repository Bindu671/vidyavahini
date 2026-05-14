package com.mindmatrix.vidyavahini.data.repository

import com.mindmatrix.vidyavahini.data.local.dao.PendingActionDao
import com.mindmatrix.vidyavahini.data.local.toEntity
import com.mindmatrix.vidyavahini.data.model.ParentNotification
import com.mindmatrix.vidyavahini.data.model.PendingAction
import com.mindmatrix.vidyavahini.data.model.UserProfile
import com.mindmatrix.vidyavahini.data.remote.FirebaseRealtimeDataSource
import com.mindmatrix.vidyavahini.util.JsonPayloads
import java.util.UUID

class ParentNotificationRepository(
    private val remote: FirebaseRealtimeDataSource,
    private val pendingDao: PendingActionDao
) {
    suspend fun sendSafeReach(profile: UserProfile): Result<ParentNotification> {
        val now = System.currentTimeMillis()
        val notification = ParentNotification(
            id = UUID.randomUUID().toString(),
            uid = profile.uid,
            emergencyContact = profile.emergencyContact,
            messageKn = "${profile.name} ಸುರಕ್ಷಿತವಾಗಿ ಕಾಲೇಜಿಗೆ ತಲುಪಿದ್ದಾರೆ.",
            messageEn = "${profile.name} has safely reached college.",
            createdAtMillis = now
        )
        return try {
            remote.saveParentNotification(notification)
            Result.success(notification)
        } catch (error: Throwable) {
            pendingDao.upsert(
                PendingAction(
                    actionId = notification.id,
                    type = "PARENT_NOTIFICATION",
                    payload = JsonPayloads.parent(notification),
                    createdAtMillis = now
                ).toEntity()
            )
            Result.failure(error)
        }
    }
}
