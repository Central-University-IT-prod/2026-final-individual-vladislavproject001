package com.dadadadev.loanhub_manager.feature.auth.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.EmptyResult
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken

class AuthLocalSourceImpl(
    context: Context,
) : AuthLocalSource {

    private val appContext = context.applicationContext

    private val masterKey by lazy {
        MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    private val encryptedPrefs by lazy {
        EncryptedSharedPreferences.create(
            appContext,
            PREFS_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    override suspend fun saveToken(token: AuthToken): EmptyResult<CustomDomainError> {
        return try {
            encryptedPrefs.edit()
                .putString(KEY_ACCESS_TOKEN, token.accessToken)
                .putString(KEY_TOKEN_TYPE, token.tokenType)
                .apply()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to save auth token", e))
        }
    }

    override suspend fun getToken(): AppResult<AuthToken?, CustomDomainError> {
        return try {
            val accessToken = encryptedPrefs.getString(KEY_ACCESS_TOKEN, null)
            val tokenType = encryptedPrefs.getString(KEY_TOKEN_TYPE, null)

            if (accessToken.isNullOrBlank() || tokenType.isNullOrBlank()) {
                AppResult.Success(null)
            } else {
                AppResult.Success(
                    AuthToken(
                        accessToken = accessToken,
                        tokenType = tokenType,
                    )
                )
            }
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to read auth token", e))
        }
    }

    override suspend fun clearToken(): EmptyResult<CustomDomainError> {
        return try {
            encryptedPrefs.edit()
                .remove(KEY_ACCESS_TOKEN)
                .remove(KEY_TOKEN_TYPE)
                .apply()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to clear auth token", e))
        }
    }

    private companion object {
        private const val PREFS_FILE_NAME = "auth_secure_storage"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_TOKEN_TYPE = "token_type"
    }
}
