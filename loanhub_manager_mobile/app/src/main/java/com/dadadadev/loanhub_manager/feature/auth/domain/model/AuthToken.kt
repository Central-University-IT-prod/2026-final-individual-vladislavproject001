package com.dadadadev.loanhub_manager.feature.auth.domain.model

data class AuthToken(
    val accessToken: String,
    val tokenType: String,
)
