package com.dadadadev.impl.domain.validation.validators

import com.dadadadev.api.domain.validation.ValidationField
import com.dadadadev.api.domain.validation.ValidationIssue
import com.dadadadev.common.result.AppResult

object EmailValidator {
    private val regex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun validate(raw: String): AppResult<Unit, ValidationIssue> {
        val v = raw.trim()
        if (v.isEmpty() || !regex.matches(v)) {
            return AppResult.Error(ValidationIssue(ValidationField.EMAIL))
        }
        return AppResult.Success(Unit)
    }
}
