package com.dadadadev.impl.presentation.viewmodel.mappers

import com.dadadadev.api.domain.validation.ValidationField
import com.dadadadev.api.domain.validation.ValidationIssue
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.form.FormPage

internal object ApplicationFormValidationMapper {

    fun issuesToErrorMap(
        issues: List<ValidationIssue>,
        pages: List<FormPage>,
    ): Map<FieldKey, String?> {
        val fieldMap = buildValidationFieldMap(pages)
        val errors = LinkedHashMap<FieldKey, String?>()
        for (issue in issues) {
            val key = fieldMap[issue.field] ?: continue
            if (!errors.containsKey(key)) {
                errors[key] = issue.message?.takeIf { it.isNotBlank() } ?: key.title
            }
        }
        return errors
    }

    private fun buildValidationFieldMap(pages: List<FormPage>): Map<ValidationField, FieldKey> {
        val map = LinkedHashMap<ValidationField, FieldKey>()
        pages.flatMap { it.fields }.forEach { spec ->
            spec.validationFields.forEach { field ->
                if (!map.containsKey(field)) map[field] = spec.key
            }
        }
        return map
    }
}
