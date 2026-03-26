//package com.dadadadev.network
//
//import com.dadadadev.common.error.AppError
//import com.dadadadev.common.result.AppResult
//import io.ktor.client.network.sockets.SocketTimeoutException
//import io.ktor.client.statement.HttpResponse
//import io.ktor.client.statement.bodyAsText
//import io.ktor.util.network.UnresolvedAddressException
//import kotlinx.coroutines.currentCoroutineContext
//import kotlinx.coroutines.ensureActive
//
//suspend inline fun <reified T> safeCall(
//    execute: () -> HttpResponse
//): AppResult<T, AppError> {
//    val response = try {
//        execute()
//    } catch (e: SocketTimeoutException) {
//        println("safeCall: request timeout")
//        return AppResult.Error(AppError.Remote.REQUEST_TIMEOUT)
//    } catch (e: UnresolvedAddressException) {
//        println("safeCall: no internet")
//        return AppResult.Error(AppError.Remote.NO_INTERNET)
//    } catch (e: Exception) {
//        println("safeCall: unknown error: $e")
//        currentCoroutineContext().ensureActive()
//        return AppResult.Error(AppError.Remote.UNKNOWN)
//    }
//
//    return responseToResult(response)
//}
//
//suspend inline fun <reified T> responseToResult(
//    response: HttpResponse
//): AppResult<T, AppError.Remote> {
//    val code = response.status.value
//    val text = try {
//        response.bodyAsText()
//    } catch (e: Exception) {
//        println("Failed to read response body: $e")
//        "<empty>"
//    }
//
//    return if (code in 200..299) {
//        if (T::class == Unit::class) {
//            return AppResult.Success(Unit as T)
//        }
//
//        try {
//            val result = JsonConfig.json.decodeFromString<T>(text)
//            AppResult.Success(result)
//        } catch (e: Exception) {
//            println("Serialization error: $e")
//            println("Response body: $text")
//            AppResult.Error(AppError.Remote.SERIALIZATION)
//        }
//    } else {
//        val error = when (code) {
//            401 -> AppError.Remote.UNAUTHORIZED
//            408 -> AppError.Remote.REQUEST_TIMEOUT
//            429 -> AppError.Remote.TOO_MANY_REQUESTS
//            in 500..599 -> AppError.Remote.SERVER
//            else -> AppError.Remote.UNKNOWN
//        }
//
//        println("HTTP error $code, body: $text")
//        AppResult.Error(error)
//    }
//}