package com.dadadadev.common.error

sealed interface AppError : Error {

    sealed interface Remote : AppError {
        object RequestTimeout : Remote
        object TooManyRequests : Remote
        object NoInternet : Remote
        object ServerError : Remote
        object SerializationError : Remote
        object UnknownError : Remote
        object Unauthorized : Remote
        data class ApiError(val message: String, val detail: String?) : Remote
    }

    sealed interface Local : AppError {
        object DiskFull : Local
        object UnknownError : Local
    }

    data class Unknown(val message: String) : AppError
}

fun AppError.toMessage(): String = when (this) {
    AppError.Remote.RequestTimeout -> "Request timed out"
    AppError.Remote.TooManyRequests -> "Too many requests"
    AppError.Remote.NoInternet -> "No internet connection"
    AppError.Remote.ServerError -> "Server error"
    AppError.Remote.SerializationError -> "Serialization error"
    AppError.Remote.UnknownError -> "Unknown error"
    AppError.Remote.Unauthorized -> "Unauthorized"
    is AppError.Remote.ApiError -> this.detail ?: this.message
    AppError.Local.DiskFull -> "Disk full"
    AppError.Local.UnknownError -> "Unknown error occurred"
    is AppError.Unknown -> "Unknown error occurred"
}
