package com.dadadadev.api.data.source

import com.dadadadev.api.domain.model.FcmTokenPayload
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface NotificationsRemoteSource {
    suspend fun sendFcmToken(payload: FcmTokenPayload): AppResult<Unit, CustomDomainError>
}
