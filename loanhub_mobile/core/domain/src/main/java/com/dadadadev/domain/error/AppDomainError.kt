package com.dadadadev.domain.error

import com.dadadadev.common.error.Error

interface DomainError : Error

data class CustomDomainError(
    val message: String,
    val cause: Throwable? = null,
) : DomainError