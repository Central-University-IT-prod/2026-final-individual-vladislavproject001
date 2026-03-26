package com.dadadadev.loanhub_manager.feature.catalog.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.common.result.AppResult
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import com.dadadadev.loanhub_manager.feature.auth.domain.usecase.GetSavedAuthTokenUseCase
import com.dadadadev.loanhub_manager.feature.auth.domain.usecase.RegisterGuestUseCase
import com.dadadadev.loanhub_manager.feature.auth.domain.usecase.SaveAuthTokenUseCase
import com.dadadadev.loanhub_manager.feature.auth.presentation.AuthUiState
import com.dadadadev.loanhub_manager.feature.catalog.domain.model.CatalogApplication
import com.dadadadev.loanhub_manager.feature.catalog.domain.usecase.ConfirmApplicationUseCase
import com.dadadadev.loanhub_manager.feature.catalog.domain.usecase.GetCatalogApplicationsUseCase
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container

class CatalogViewModel(
    private val getSavedAuthTokenUseCase: GetSavedAuthTokenUseCase,
    private val registerGuestUseCase: RegisterGuestUseCase,
    private val saveAuthTokenUseCase: SaveAuthTokenUseCase,
    private val getCatalogApplicationsUseCase: GetCatalogApplicationsUseCase,
    private val confirmApplicationUseCase: ConfirmApplicationUseCase,
) : ViewModel(), ContainerHost<CatalogState, CatalogSideEffect> {

    override val container = container<CatalogState, CatalogSideEffect>(CatalogState())

    init {
        bootstrap()
    }

    fun bootstrap() = intent {
        reduce {
            state.copy(
                authState = AuthUiState.AUTHORIZING,
                isLoading = true,
                errorMessage = null,
            )
        }

        val tokenResolution = resolveToken()
        val token = tokenResolution.token ?: run {
            val message = tokenResolution.errorMessage.orDefault("Не удалось авторизоваться")
            reduce {
                state.copy(
                    authState = AuthUiState.IDLE,
                    isLoading = false,
                    errorMessage = message,
                )
            }
            postSideEffect(CatalogSideEffect.ShowError(message))
            return@intent
        }

        reduce {
            state.copy(
                token = token,
                authState = AuthUiState.AUTHORIZED,
            )
        }

        when (val applicationsResult = loadApplications(token)) {
            is AppResult.Success -> {
                reduce {
                    state.copy(
                        applications = applicationsResult.data,
                        isLoading = false,
                    )
                }
            }

            is AppResult.Error -> {
                val message = applicationsResult.error.message.orDefault("Не удалось загрузить заявки")
                reduce {
                    state.copy(
                        isLoading = false,
                        errorMessage = message,
                    )
                }
                postSideEffect(CatalogSideEffect.ShowError(message))
            }
        }
    }

    fun confirmApplication(applicationId: String) = intent {
        val token = state.token ?: return@intent

        reduce {
            state.copy(
                confirmingIds = state.confirmingIds + applicationId,
                errorMessage = null,
            )
        }

        when (val confirmResult = confirmApplicationUseCase(applicationId, token)) {
            is AppResult.Success -> {
                when (val applicationsResult = loadApplications(token)) {
                    is AppResult.Success -> {
                        reduce {
                            state.copy(
                                applications = applicationsResult.data,
                            )
                        }
                    }

                    is AppResult.Error -> {
                        val message = applicationsResult.error.message.orDefault("Подтверждение прошло, но обновление списка не удалось")
                        reduce { state.copy(errorMessage = message) }
                        postSideEffect(CatalogSideEffect.ShowError(message))
                    }
                }
            }

            is AppResult.Error -> {
                val message = confirmResult.error.message.orDefault("Не удалось подтвердить заявку")
                reduce { state.copy(errorMessage = message) }
                postSideEffect(CatalogSideEffect.ShowError(message))
            }
        }

        reduce {
            state.copy(confirmingIds = state.confirmingIds - applicationId)
        }
    }

    private suspend fun resolveToken(): TokenResolution {
        return when (val savedResult = getSavedAuthTokenUseCase()) {
            is AppResult.Success -> {
                val savedToken = savedResult.data
                if (savedToken != null) {
                    TokenResolution(token = savedToken)
                } else {
                    registerGuestAndPersist()
                }
            }

            is AppResult.Error -> {
                TokenResolution(
                    token = null,
                    errorMessage = savedResult.error.message.orDefault("Не удалось прочитать сохраненный токен"),
                )
            }
        }
    }

    private suspend fun registerGuestAndPersist(): TokenResolution {
        return when (val registerResult = registerGuestUseCase()) {
            is AppResult.Success -> {
                when (saveAuthTokenUseCase(registerResult.data)) {
                    is AppResult.Success -> TokenResolution(token = registerResult.data)
                    is AppResult.Error -> TokenResolution(
                        token = null,
                        errorMessage = "Токен получен, но не удалось сохранить его локально",
                    )
                }
            }

            is AppResult.Error -> TokenResolution(
                token = null,
                errorMessage = registerResult.error.message.orDefault("Не удалось зарегистрировать гостя"),
            )
        }
    }

    private suspend fun loadApplications(token: AuthToken): AppResult<List<CatalogApplication>, CustomDomainError> {
        return getCatalogApplicationsUseCase(token)
    }

    private fun String?.orDefault(defaultMessage: String): String {
        return if (isNullOrBlank()) defaultMessage else this
    }

    private data class TokenResolution(
        val token: AuthToken?,
        val errorMessage: String? = null,
    )
}