package com.dadadadev.api.domain.repository

import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface NotificationsRepository {
    suspend fun sendCurrentFcmToken(): AppResult<Unit, CustomDomainError>
}
