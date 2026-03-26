package com.dadadadev.common.result

sealed interface AppResult<out D, out E> {
    data class Success<D>(val data: D) : AppResult<D, Nothing>
    data class Error<E>(val error: E) : AppResult<Nothing, E>
}

inline fun <T, E, R> AppResult<T, E>.map(map: (T) -> R): AppResult<R, E> {
    return when (this) {
        is AppResult.Error -> this
        is AppResult.Success -> AppResult.Success(map(data))
    }
}

typealias EmptyResult<E> = AppResult<Unit, E>
