package com.dadadadev.common.domain.error

interface Error

interface DomainError : Error

data class CustomDomainError(
    val message: String,
    val cause: Throwable? = null,
) : DomainError
