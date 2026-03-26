package com.dadadadev.api.domain.model.identity

data class UserPassport(
    val passport: String,
    val issuedBy: String,
    val issueDate: String,
    val divisionCode: String,
)
