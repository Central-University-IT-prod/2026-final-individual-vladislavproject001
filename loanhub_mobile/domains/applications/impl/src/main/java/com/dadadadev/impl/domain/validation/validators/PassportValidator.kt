package com.dadadadev.impl.domain.validation.validators

import com.dadadadev.api.domain.validation.ValidationField
import com.dadadadev.api.domain.validation.ValidationIssue
import com.dadadadev.common.result.AppResult

object PassportValidator {
    fun validateSeries(raw: String): AppResult<Unit, ValidationIssue> {
        val v = raw.trim()
        val ok = v.length == 4 && v.all(Char::isDigit)
        if (!ok) {
            return AppResult.Error(ValidationIssue(ValidationField.PASSPORT_SERIES))
        }
        return AppResult.Success(Unit)
    }

    fun validateNumber(raw: String): AppResult<Unit, ValidationIssue> {
        val v = raw.trim()
        val ok = v.length == 6 && v.all(Char::isDigit)
        if (!ok) {
            return AppResult.Error(ValidationIssue(ValidationField.PASSPORT_NUMBER))
        }
        return AppResult.Success(Unit)
    }
}
