package com.dadadadev.common.result

sealed interface AppResult<out D, out E> {
    data class Success<D>(val data: D) : AppResult<D, Nothing>
    data class Error<E>(val error: E) : AppResult<Nothing, E>
}

inline fun <T, E, R> AppResult<T, E>.map(map: (T) -> R): AppResult<R, E> {
    return when(this) {
        is AppResult.Error -> this
        is AppResult.Success -> AppResult.Success(map(data))
    }
}

inline fun <T, E> AppResult<T, E>.getOrElse(onError: (error: E) -> Nothing): T =
    when (this) {
        is AppResult.Success -> data
        is AppResult.Error   -> onError(error)
    }

fun <T, E> AppResult<T, E>.getOrNull(): T? =
    when (this) {
        is AppResult.Success -> data
        is AppResult.Error   -> null
    }

fun <T, E> AppResult<T, E>.asEmptyDataResult(): EmptyResult<E> {
    return map { }
}

inline fun <T, E> AppResult<T, E>.onSuccess(action: (T) -> Unit): AppResult<T, E> {
    return when(this) {
        is AppResult.Error -> this
        is AppResult.Success -> {
            action(data)
            this
        }
    }
}

inline fun <T, E> AppResult<T, E>.onError(action: (E) -> Unit): AppResult<T, E> {
    return when(this) {
        is AppResult.Error -> {
            action(error)
            this
        }
        is AppResult.Success -> this
    }
}

inline fun <T, E, R> AppResult<T, E>.fold(
    onSuccess: (T) -> R,
    onError: (E) -> R,
): R = when (this) {
    is AppResult.Success -> onSuccess(data)
    is AppResult.Error -> onError(error)
}

typealias EmptyResult<E> = AppResult<Unit, E>
