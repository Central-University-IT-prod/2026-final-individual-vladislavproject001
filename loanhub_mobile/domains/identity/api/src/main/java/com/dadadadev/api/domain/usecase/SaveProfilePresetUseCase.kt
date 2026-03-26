// REDESIGN: added for MD3 Expressive update
package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface SaveProfilePresetUseCase {
    suspend operator fun invoke(preset: UserProfilePreset): AppResult<Unit, CustomDomainError>
}
