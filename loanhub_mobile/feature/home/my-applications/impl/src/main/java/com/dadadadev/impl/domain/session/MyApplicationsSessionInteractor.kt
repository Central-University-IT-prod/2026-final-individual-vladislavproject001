package com.dadadadev.impl.domain.session

import com.dadadadev.api.domain.usecase.GetSavedAuthTokenUseCase
import com.dadadadev.api.domain.usecase.RegisterGuestUseCase
import com.dadadadev.api.domain.usecase.SendFcmTokenUseCase
import com.dadadadev.api.domain.usecase.SyncSubmittedApplicationsUseCase
import com.dadadadev.common.result.AppResult

class MyApplicationsSessionInteractor(
    private val getSavedAuthTokenUseCase: GetSavedAuthTokenUseCase,
    private val registerGuestUseCase: RegisterGuestUseCase,
    private val sendFcmTokenUseCase: SendFcmTokenUseCase,
    private val syncSubmittedApplicationsUseCase: SyncSubmittedApplicationsUseCase,
) {

    private var hasAuthToken: Boolean = false
    private var hasSentFcmTokenInSession: Boolean = false
    private var isFcmTokenSyncInProgress: Boolean = false
    private var isSubmittedSyncInProgress: Boolean = false

    suspend fun refreshAuthTokenState(): Boolean {
        hasAuthToken = when (val tokenResult = getSavedAuthTokenUseCase()) {
            is AppResult.Success -> tokenResult.data != null
            is AppResult.Error -> false
        }
        return hasAuthToken
    }

    fun hasAuthToken(): Boolean = hasAuthToken

    suspend fun registerGuest(): RegisterGuestResult {
        return when (val result = registerGuestUseCase()) {
            is AppResult.Success -> {
                hasAuthToken = true
                RegisterGuestResult.Success
            }

            is AppResult.Error -> {
                hasAuthToken = false
                RegisterGuestResult.Error(
                    message = result.error.message.ifBlank { "Не удалось авторизовать гостя" },
                )
            }
        }
    }

    suspend fun syncAfterAuthorizationIfNeeded(isInternetAvailable: Boolean) {
        if (!hasAuthToken || !isInternetAvailable) return
        sendFcmTokenIfNeeded()
        syncSubmittedApplicationsIfNeeded()
    }

    private suspend fun sendFcmTokenIfNeeded() {
        if (hasSentFcmTokenInSession || isFcmTokenSyncInProgress) return

        isFcmTokenSyncInProgress = true
        try {
            when (sendFcmTokenUseCase()) {
                is AppResult.Success -> hasSentFcmTokenInSession = true
                is AppResult.Error -> Unit
            }
        } finally {
            isFcmTokenSyncInProgress = false
        }
    }

    private suspend fun syncSubmittedApplicationsIfNeeded() {
        if (isSubmittedSyncInProgress) return

        isSubmittedSyncInProgress = true
        try {
            when (syncSubmittedApplicationsUseCase()) {
                is AppResult.Success -> Unit
                is AppResult.Error -> Unit
            }
        } finally {
            isSubmittedSyncInProgress = false
        }
    }
}

sealed interface RegisterGuestResult {
    data object Success : RegisterGuestResult
    data class Error(val message: String) : RegisterGuestResult
}
