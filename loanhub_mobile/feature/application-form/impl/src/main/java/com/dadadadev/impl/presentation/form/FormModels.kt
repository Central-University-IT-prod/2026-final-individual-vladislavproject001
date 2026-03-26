package com.dadadadev.impl.presentation.form

import androidx.compose.ui.text.input.KeyboardType
import com.dadadadev.api.domain.validation.ValidationField

data class FormPage(
    val title: String,
    val fields: List<FieldSpec>,
)

sealed interface FieldSpec {
    val key: FieldKey
    val label: String
    val required: Boolean
    val placeholder: String?
    val keyboardType: KeyboardType
    val validationFields: Set<ValidationField>
}