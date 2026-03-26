package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.IdentityLocalSource
import com.dadadadev.api.domain.model.identity.UserPassport
import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.api.domain.repository.IdentityRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

class IdentityRepositoryImpl(
    private val localSource: IdentityLocalSource,
) : IdentityRepository {
    override suspend fun savePassport(passport: UserPassport): AppResult<Unit, CustomDomainError> =
        localSource.savePassport(passport)

    override suspend fun getPassports(): AppResult<List<UserPassport>, CustomDomainError> =
        localSource.getPassports()

    override suspend fun deletePassport(): AppResult<Unit, CustomDomainError> =
        localSource.deletePassport()

    override suspend fun saveProfilePreset(preset: UserProfilePreset): AppResult<Unit, CustomDomainError> =
        localSource.saveProfilePreset(preset)

    override suspend fun getProfilePresets(): AppResult<List<UserProfilePreset>, CustomDomainError> =
        localSource.getProfilePresets()

    override suspend fun deleteProfilePresets(): AppResult<Unit, CustomDomainError> =
        localSource.deleteProfilePresets()
}
