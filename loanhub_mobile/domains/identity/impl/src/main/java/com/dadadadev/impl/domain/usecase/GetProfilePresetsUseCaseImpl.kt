// REDESIGN: added for MD3 Expressive update
package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.api.domain.repository.IdentityRepository
import com.dadadadev.api.domain.usecase.GetProfilePresetsUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

class GetProfilePresetsUseCaseImpl(
    private val repository: IdentityRepository,
) : GetProfilePresetsUseCase {
    override suspend fun invoke(): AppResult<List<UserProfilePreset>, CustomDomainError> =
        repository.getProfilePresets()
}
