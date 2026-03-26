package com.dadadadev.api.data.source

import com.dadadadev.api.domain.model.AuthToken

interface AuthRemoteSource {
    suspend fun registerGuest(): AuthToken
}
