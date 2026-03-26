package com.dadadadev.api.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class AuthToken(
    val accessToken: String,
    val tokenType: String,
)
