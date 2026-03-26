package com.dadadadev.api.domain.validation

/** Детальная информация об ошибке валидации. */
data class ValidationIssue(
    val field: ValidationField,
    val message: String? = null,
)
