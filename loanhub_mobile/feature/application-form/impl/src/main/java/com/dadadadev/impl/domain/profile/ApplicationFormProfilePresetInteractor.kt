package com.dadadadev.impl.domain.profile

import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.api.domain.usecase.GetProfilePresetsUseCase
import com.dadadadev.api.domain.usecase.SaveProfilePresetUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.model.Currency
import com.dadadadev.impl.presentation.form.FieldKey

class ApplicationFormProfilePresetInteractor(
    private val getProfilePresetsUseCase: GetProfilePresetsUseCase,
    private val saveProfilePresetUseCase: SaveProfilePresetUseCase,
) {

    suspend fun loadSavedPresetsOrDefault(
        default: List<UserProfilePreset> = emptyList(),
    ): List<UserProfilePreset> {
        return when (val result = getProfilePresetsUseCase()) {
            is AppResult.Success -> result.data
            is AppResult.Error -> default
        }
    }

    fun resolveSelectedSignature(
        values: Map<FieldKey, String>,
        moneyCurrencies: Map<FieldKey, Currency>,
        presets: List<UserProfilePreset>,
    ): String? {
        return ProfilePresetSupport.resolveSelectedSignature(
            values = values,
            moneyCurrencies = moneyCurrencies,
            presets = presets,
        )
    }

    fun applyPresetToForm(preset: UserProfilePreset): AppliedProfilePreset {
        return AppliedProfilePreset(
            updates = ProfilePresetSupport.applyPresetValues(preset),
            monthlyIncomeCurrency = ProfilePresetSupport.resolveMonthlyIncomeCurrency(preset),
            signature = ProfilePresetSupport.signature(preset),
        )
    }

    suspend fun saveProfilePresetIfNeeded(
        selectedSignature: String?,
        values: Map<FieldKey, String>,
        moneyCurrencies: Map<FieldKey, Currency>,
        currentPresets: List<UserProfilePreset>,
    ): SaveProfilePresetResult {
        if (selectedSignature != null) return SaveProfilePresetResult()

        val preset = ProfilePresetSupport.buildProfilePreset(
            values = values,
            moneyCurrencies = moneyCurrencies,
        ) ?: return SaveProfilePresetResult()

        val exists = currentPresets.any {
            ProfilePresetSupport.signature(it) == ProfilePresetSupport.signature(preset)
        }
        if (exists) return SaveProfilePresetResult()

        return when (saveProfilePresetUseCase(preset)) {
            is AppResult.Success -> SaveProfilePresetResult(
                refreshedPresets = loadSavedPresetsOrDefault(currentPresets),
            )

            is AppResult.Error -> SaveProfilePresetResult(
                errorMessage = "Заявка отправлена, но профиль не удалось сохранить",
            )
        }
    }
}

data class AppliedProfilePreset(
    val updates: Map<FieldKey, String>,
    val monthlyIncomeCurrency: Currency,
    val signature: String,
)

data class SaveProfilePresetResult(
    val refreshedPresets: List<UserProfilePreset>? = null,
    val errorMessage: String? = null,
)
