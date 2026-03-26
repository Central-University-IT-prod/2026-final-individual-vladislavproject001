package com.dadadadev.impl.presentation.viewmodel

import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.domain.model.Currency
import com.dadadadev.api.ui.PreviewPage
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.form.FormPage

data class ApplicationFormState(
    val applicationType: ApplicationType = ApplicationType.CONSUMER_CREDIT,
    val pages: List<FormPage> = emptyList(),
    val pageIndex: Int = 0,
    val values: Map<FieldKey, String> = emptyMap(),
    val moneyCurrencies: Map<FieldKey, Currency> = emptyMap(),
    val errors: Map<FieldKey, String?> = emptyMap(),
    val touched: Set<FieldKey> = emptySet(),
    val suggestions: Map<FieldKey, List<Suggestion>> = emptyMap(),
    val savedProfilePresets: List<UserProfilePreset> = emptyList(),
    val selectedProfilePresetSignature: String? = null,
    val isLoading: Boolean = false,
    val canGoNext: Boolean = false,
    val canSubmit: Boolean = false,
    val draftId: String? = null,

    val isPreviewPage: Boolean = false,
    val convertToRub: Boolean = true,
    val isConversionLoading: Boolean = false,
    val hasConvertibleCurrency: Boolean = false,
    val previewPages: List<PreviewPage> = emptyList(),
)
