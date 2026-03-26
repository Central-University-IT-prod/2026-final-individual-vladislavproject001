package com.dadadadev.impl.network

import kotlinx.coroutines.flow.Flow

interface ConnectivityObserver {
    fun isConnectedNow(): Boolean

    fun observe(): Flow<Boolean>
}
