// REDESIGN: added for MD3 Expressive update
package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.api.domain.repository.IdentityRepository
import com.dadadadev.api.domain.usecase.SaveProfilePresetUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

class SaveProfilePresetUseCaseImpl(
    private val repository: IdentityRepository,
) : SaveProfilePresetUseCase {
    override suspend fun invoke(preset: UserProfilePreset): AppResult<Unit, CustomDomainError> =
        repository.saveProfilePreset(preset)
}
