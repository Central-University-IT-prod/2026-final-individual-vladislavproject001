package com.dadadadev.api.domain.repository

import com.dadadadev.api.domain.model.identity.UserPassport
import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface IdentityRepository {
    suspend fun savePassport(passport: UserPassport): AppResult<Unit, CustomDomainError>

    suspend fun getPassports(): AppResult<List<UserPassport>, CustomDomainError>

    suspend fun deletePassport(): AppResult<Unit, CustomDomainError>

    suspend fun saveProfilePreset(preset: UserProfilePreset): AppResult<Unit, CustomDomainError>

    suspend fun getProfilePresets(): AppResult<List<UserProfilePreset>, CustomDomainError>

    suspend fun deleteProfilePresets(): AppResult<Unit, CustomDomainError>
}
