package com.dadadadev.impl.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.dadadadev.api.domain.export.ExportFormat
import com.dadadadev.api.domain.export.ImportFormat
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.domain.usecase.ObserveApplicationsUseCase
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.domain.file.DeleteApplicationResult
import com.dadadadev.impl.domain.file.ExportApplicationResult
import com.dadadadev.impl.domain.file.ImportApplicationsResult
import com.dadadadev.impl.domain.file.MyApplicationsFileInteractor
import com.dadadadev.impl.domain.session.MyApplicationsSessionInteractor
import com.dadadadev.impl.domain.session.RegisterGuestResult
import com.dadadadev.impl.domain.usecase.BuildPresentedApplicationsUseCase
import com.dadadadev.impl.network.ConnectivityObserver
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container

class MyApplicationsViewModel(
    private val observeApplications: ObserveApplicationsUseCase,
    private val sessionInteractor: MyApplicationsSessionInteractor,
    private val fileInteractor: MyApplicationsFileInteractor,
    private val connectivityObserver: ConnectivityObserver,
    private val buildPresentedApplicationsUseCase: BuildPresentedApplicationsUseCase,
) : ViewModel(), ContainerHost<MyApplicationsState, MyApplicationsSideEffect> {

    private var allApplications: List<ApplicationSummary> = emptyList()

    override val container = container<MyApplicationsState, MyApplicationsSideEffect>(MyApplicationsState()) {
        observeConnectivity()
        bootstrapGuestAuthorization()
        observeApplicationsList()
    }

    private fun bootstrapGuestAuthorization() = intent {
        val hasInternet = connectivityObserver.isConnectedNow()
        val hasAuthToken = sessionInteractor.refreshAuthTokenState()

        reduce {
            state.copy(
                isInternetAvailable = hasInternet,
                shouldShowInternetWarning = !hasInternet && !hasAuthToken,
            )
        }

        if (!hasAuthToken) {
            registerGuestIfPossible()
        } else if (hasInternet) {
            sessionInteractor.syncAfterAuthorizationIfNeeded(isInternetAvailable = true)
        }
    }

    private fun observeConnectivity() = intent {
        repeatOnSubscription {
            connectivityObserver.observe().collectLatest { isConnected ->
                reduce {
                    state.copy(
                        isInternetAvailable = isConnected,
                        shouldShowInternetWarning = !isConnected && !sessionInteractor.hasAuthToken(),
                    )
                }

                if (isConnected && !sessionInteractor.hasAuthToken()) {
                    registerGuestIfPossible()
                } else if (isConnected) {
                    sessionInteractor.syncAfterAuthorizationIfNeeded(isInternetAvailable = true)
                }
            }
        }
    }

    private fun registerGuestIfPossible() = intent {
        if (sessionInteractor.hasAuthToken() || state.isGuestAuthInProgress) return@intent

        val isConnectedNow = connectivityObserver.isConnectedNow()
        if (!isConnectedNow) {
            reduce {
                state.copy(
                    isInternetAvailable = false,
                    shouldShowInternetWarning = true,
                    isGuestAuthInProgress = false,
                )
            }
            return@intent
        }

        val startedAt = System.currentTimeMillis()
        reduce {
            state.copy(
                isInternetAvailable = true,
                isGuestAuthInProgress = true,
                shouldShowInternetWarning = false,
            )
        }

        val result = sessionInteractor.registerGuest()
        val elapsed = System.currentTimeMillis() - startedAt
        if (elapsed < MIN_GUEST_AUTH_PROGRESS_MS) {
            delay(MIN_GUEST_AUTH_PROGRESS_MS - elapsed)
        }

        when (result) {
            RegisterGuestResult.Success -> {
                reduce {
                    state.copy(
                        isGuestAuthInProgress = false,
                        shouldShowInternetWarning = false,
                    )
                }
                sessionInteractor.syncAfterAuthorizationIfNeeded(isInternetAvailable = true)
            }

            is RegisterGuestResult.Error -> {
                val isInternetAvailable = connectivityObserver.isConnectedNow()
                reduce {
                    state.copy(
                        isInternetAvailable = isInternetAvailable,
                        isGuestAuthInProgress = false,
                        shouldShowInternetWarning = !isInternetAvailable,
                    )
                }
                if (isInternetAvailable) {
                    postSideEffect(MyApplicationsSideEffect.ShowError(result.message))
                }
            }
        }
    }

    private fun observeApplicationsList() = intent {
        repeatOnSubscription {
            reduce { state.copy(isLoading = true) }

            observeApplications()
                .collectLatest { applications ->
                    allApplications = applications
                    reduce {
                        withPresentedApplications(
                            baseState = state.copy(isLoading = false),
                        )
                    }
                }
        }
    }

    fun onPullToRefresh() = intent {
        if (state.isRefreshing || state.isFileOperationInProgress || state.isGuestAuthInProgress) {
            return@intent
        }

        if (!connectivityObserver.isConnectedNow()) {
            reduce {
                state.copy(
                    isInternetAvailable = false,
                    shouldShowInternetWarning = !sessionInteractor.hasAuthToken(),
                )
            }
            postSideEffect(
                MyApplicationsSideEffect.ShowError(
                    "Обновление заявок доступно только при подключении к интернету",
                ),
            )
            return@intent
        }

        reduce {
            state.copy(
                isRefreshing = true,
                isInternetAvailable = true,
                shouldShowInternetWarning = false,
            )
        }

        try {
            sessionInteractor.syncAfterAuthorizationIfNeeded(isInternetAvailable = true)
        } finally {
            reduce { state.copy(isRefreshing = false) }
        }
    }

    fun onQueryChange(query: String) = intent {
        reduce {
            withPresentedApplications(
                baseState = state.copy(query = query),
            )
        }
    }

    fun onStatusFilterSelected(status: ApplicationStatus?) = intent {
        reduce {
            withPresentedApplications(
                baseState = state.copy(selectedStatus = status),
            )
        }
    }

    fun onTypeFilterSelected(type: ApplicationType?) = intent {
        reduce {
            withPresentedApplications(
                baseState = state.copy(selectedType = type),
            )
        }
    }

    fun onSortOptionSelected(sortOption: ApplicationsSortOption) = intent {
        reduce {
            withPresentedApplications(
                baseState = state.copy(sortOption = sortOption),
            )
        }
    }

    fun onResetFilters() = intent {
        reduce {
            withPresentedApplications(
                baseState = state.copy(
                    query = "",
                    selectedStatus = null,
                    selectedType = null,
                    sortOption = ApplicationsSortOption.SMART_DEFAULT,
                ),
            )
        }
    }

    private fun withPresentedApplications(baseState: MyApplicationsState): MyApplicationsState {
        val presented = buildPresentedApplicationsUseCase.invoke(
            allApplications = allApplications,
            query = baseState.query,
            selectedStatus = baseState.selectedStatus,
            selectedType = baseState.selectedType,
            sortOption = baseState.sortOption,
        )
        return baseState.copy(applications = presented)
    }

    fun onCreateApplicationClick() = intent {
        postSideEffect(MyApplicationsSideEffect.NavigateToCreateApplication)
    }

    fun onUserApplicationClick(application: ApplicationSummary) = intent {
        postSideEffect(
            MyApplicationsSideEffect.NavigateToUserApplication(
                applicationId = application.id,
                applicationType = application.type,
                status = application.status,
            ),
        )
    }

    fun onImportFromFile(bytes: ByteArray, format: ImportFormat) = intent {
        if (state.isFileOperationInProgress) return@intent
        reduce {
            state.copy(
                isFileOperationInProgress = true,
                fileOperationMessage = "Импорт ${format.name}…",
            )
        }

        when (val result = fileInteractor.importApplications(bytes, format)) {
            is ImportApplicationsResult.Success -> {
                reduce { state.copy(isFileOperationInProgress = false, fileOperationMessage = null) }
                postSideEffect(MyApplicationsSideEffect.ShowMessage(result.message))
            }

            is ImportApplicationsResult.Error -> {
                reduce { state.copy(isFileOperationInProgress = false, fileOperationMessage = null) }
                postSideEffect(MyApplicationsSideEffect.ShowError(result.message))
            }
        }
    }

    fun onExportApplicationClick(application: ApplicationSummary, format: ExportFormat) = intent {
        if (state.isFileOperationInProgress) return@intent
        reduce {
            state.copy(
                isFileOperationInProgress = true,
                fileOperationMessage = "Экспорт ${format.name}…",
            )
        }

        when (val result = fileInteractor.exportApplication(application.id, format)) {
            is ExportApplicationResult.Success -> {
                reduce { state.copy(isFileOperationInProgress = false, fileOperationMessage = null) }
                postSideEffect(
                    MyApplicationsSideEffect.SaveExportFile(
                        bytes = result.bytes,
                        format = result.format,
                        suggestedFileName = result.suggestedFileName,
                    ),
                )
            }

            is ExportApplicationResult.Error -> {
                reduce { state.copy(isFileOperationInProgress = false, fileOperationMessage = null) }
                postSideEffect(MyApplicationsSideEffect.ShowError(result.message))
            }
        }
    }

    fun onDeleteApplicationClick(application: ApplicationSummary) = intent {
        if (state.isFileOperationInProgress) return@intent
        if (!connectivityObserver.isConnectedNow()) {
            reduce {
                state.copy(
                    isInternetAvailable = false,
                    shouldShowInternetWarning = !sessionInteractor.hasAuthToken(),
                )
            }
            postSideEffect(
                MyApplicationsSideEffect.ShowError("Удаление заявки доступно только при подключении к интернету"),
            )
            return@intent
        }

        reduce {
            state.copy(
                isFileOperationInProgress = true,
                fileOperationMessage = "Удаление заявки…",
            )
        }

        when (val result = fileInteractor.deleteApplication(application.id)) {
            DeleteApplicationResult.Success -> {
                reduce { state.copy(isFileOperationInProgress = false, fileOperationMessage = null) }
                postSideEffect(MyApplicationsSideEffect.ShowMessage("Заявка удалена"))
            }

            is DeleteApplicationResult.Error -> {
                reduce { state.copy(isFileOperationInProgress = false, fileOperationMessage = null) }
                postSideEffect(MyApplicationsSideEffect.ShowError(result.message))
            }
        }
    }

    private companion object {
        const val MIN_GUEST_AUTH_PROGRESS_MS = 900L
    }
}
