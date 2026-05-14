package com.mindmatrix.vidyavahini.data.remote

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class FirebaseAuthDataSource(private val auth: FirebaseAuth) {
    private val authScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val currentUid: String?
        get() = auth.currentUser?.uid

    val currentPhone: String
        get() = auth.currentUser?.phoneNumber.orEmpty()

    fun startPhoneVerification(
        activity: Activity,
        phoneNumber: String,
        onCodeSent: (verificationId: String) -> Unit,
        onVerified: suspend (PhoneAuthCredential) -> Unit,
        onFailed: (Throwable) -> Unit
    ) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                authScope.launch {
                    runCatching { onVerified(credential) }.onFailure(onFailed)
                }
            }

            override fun onVerificationFailed(error: FirebaseException) {
                onFailed(error)
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId)
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    suspend fun signInWithCredential(credential: PhoneAuthCredential): String {
        val result = auth.signInWithCredential(credential).await()
        return result.user?.uid.orEmpty()
    }

    suspend fun verifyOtp(verificationId: String, otp: String): String {
        return signInWithCredential(PhoneAuthProvider.getCredential(verificationId, otp))
    }

    fun signOut() {
        auth.signOut()
    }
}
