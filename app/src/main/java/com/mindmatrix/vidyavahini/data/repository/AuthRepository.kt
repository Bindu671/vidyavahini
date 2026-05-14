package com.mindmatrix.vidyavahini.data.repository

import android.app.Activity
import com.mindmatrix.vidyavahini.data.local.dao.PendingActionDao
import com.mindmatrix.vidyavahini.data.local.dao.UserProfileDao
import com.mindmatrix.vidyavahini.data.local.toEntity
import com.mindmatrix.vidyavahini.data.local.toModel
import com.mindmatrix.vidyavahini.data.model.PendingAction
import com.mindmatrix.vidyavahini.data.model.UserProfile
import com.mindmatrix.vidyavahini.data.remote.FirebaseAuthDataSource
import com.mindmatrix.vidyavahini.data.remote.FirebaseRealtimeDataSource
import com.mindmatrix.vidyavahini.util.JsonPayloads
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull

class AuthRepository(
    private val auth: FirebaseAuthDataSource,
    private val remote: FirebaseRealtimeDataSource,
    private val userDao: UserProfileDao,
    private val pendingDao: PendingActionDao
) {
    private var localSessionUid: String? = null
    private var localSessionPhone: String = ""

    val profile: Flow<UserProfile?> = userDao.observeProfile().map { it?.toModel() }
    val currentUid: String? get() = auth.currentUid ?: localSessionUid
    val currentPhone: String get() = auth.currentPhone.ifBlank { localSessionPhone }

    fun startOtp(
        activity: Activity,
        phone: String,
        onCodeSent: (String) -> Unit,
        onVerified: suspend () -> Unit,
        onFailed: (Throwable) -> Unit
    ) {
        auth.startPhoneVerification(
            activity = activity,
            phoneNumber = phone,
            onCodeSent = onCodeSent,
            onVerified = { credential ->
                auth.signInWithCredential(credential)
                onVerified()
            },
            onFailed = onFailed
        )
    }

    suspend fun verifyOtp(verificationId: String, otp: String): String {
        return auth.verifyOtp(verificationId, otp)
    }

    suspend fun demoLogin(phone: String) {
        localSessionUid = "demo_user"
        localSessionPhone = phone.ifBlank { "+910000000000" }
        userDao.upsert(
            UserProfile(
                uid = localSessionUid.orEmpty(),
                phone = localSessionPhone
            ).toEntity()
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        userDao.upsert(profile.toEntity())
        // Firebase may be slow, offline, or still under setup. Never block the
        // student flow after the local Room save succeeds.
        val synced = runCatching {
            withTimeoutOrNull(1_500) { remote.saveUser(profile) }
        }.getOrNull() != null
        if (!synced) {
            pendingDao.upsert(
                PendingAction(
                    actionId = "USER_PROFILE_${profile.uid}",
                    type = "USER_PROFILE",
                    payload = JsonPayloads.userProfile(profile),
                    createdAtMillis = System.currentTimeMillis()
                ).toEntity()
            )
        }
    }

    suspend fun updateLocalProfile(profile: UserProfile) {
        userDao.upsert(profile.toEntity())
    }

    suspend fun localProfile(): UserProfile? = userDao.getProfile()?.toModel()

    suspend fun signOut() {
        localSessionUid = null
        localSessionPhone = ""
        auth.signOut()
        userDao.clear()
    }
}
