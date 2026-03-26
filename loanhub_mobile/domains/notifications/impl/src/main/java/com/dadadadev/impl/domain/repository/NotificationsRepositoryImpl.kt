package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.NotificationsRemoteSource
import com.dadadadev.api.domain.model.FcmTokenPayload
import com.dadadadev.api.domain.repository.NotificationsRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.google.firebase.messaging.FirebaseMessaging
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

class NotificationsRepositoryImpl(
    private val remoteSource: NotificationsRemoteSource,
    private val firebaseMessaging: FirebaseMessaging,
) : NotificationsRepository {
    override suspend fun sendCurrentFcmToken(): AppResult<Unit, CustomDomainError> {
        val tokenResult = getFirebaseToken()
        if (tokenResult is AppResult.Error) return tokenResult

        val token = (tokenResult as AppResult.Success).data
        return remoteSource.sendFcmToken(
            FcmTokenPayload(
                platform = ANDROID_PLATFORM,
                token = token,
            )
        )
    }

    private suspend fun getFirebaseToken(): AppResult<String, CustomDomainError> {
        return suspendCancellableCoroutine { continuation ->
            firebaseMessaging.token
                .addOnCompleteListener { task ->
                    if (!continuation.isActive) return@addOnCompleteListener

                    if (task.isSuccessful) {
                        val token = task.result
                        if (token.isNullOrBlank()) {
                            continuation.resume(AppResult.Error(CustomDomainError("FCM token is blank")))
                        } else {
                            continuation.resume(AppResult.Success(token))
                        }
                    } else {
                        val error = task.exception
                        continuation.resume(
                            AppResult.Error(
                                CustomDomainError(
                                    message = error?.message ?: "Failed to get FCM token",
                                    cause = error,
                                )
                            )
                        )
                    }
                }
        }
    }

    private companion object {
        const val ANDROID_PLATFORM = "ANDROID"
    }
}
