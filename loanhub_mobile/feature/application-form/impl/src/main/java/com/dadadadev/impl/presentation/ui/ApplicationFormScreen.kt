package com.dadadadev.impl.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.dadadadev.api.navigation.ApplicationFormRoute
import com.dadadadev.api.ui.PreviewScaffold
import com.dadadadev.designsystem.components.CreditAssistantBackTopBar
import com.dadadadev.designsystem.theme.HeaderGradientEnd
import com.dadadadev.designsystem.theme.HeaderGradientStart
import com.dadadadev.impl.presentation.ui.components.FormBottomActions
import com.dadadadev.impl.presentation.ui.components.FormWizardContent
import com.dadadadev.impl.presentation.viewmodel.ApplicationFormSideEffect
import com.dadadadev.impl.presentation.viewmodel.ApplicationFormViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationFormScreen(
    route: ApplicationFormRoute,
    onNavigateBack: () -> Unit,
    onFinished: (String) -> Unit,
    viewModel: ApplicationFormViewModel = koinViewModel(),
) {
    LaunchedEffect(route) {
        viewModel.init(
            applicationType = route.applicationType,
            rawDraftId = route.rawDraftId,
            prefillConsumerAmountRub = route.prefillConsumerAmountRub,
        )
    }

    val state by viewModel.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    viewModel.collectSideEffect { effect ->
        when (effect) {
            is ApplicationFormSideEffect.ShowSnackbar -> {
                coroutineScope.launch { snackbarHostState.showSnackbar(effect.message) }
            }

            ApplicationFormSideEffect.NavigateBack -> onNavigateBack()
            is ApplicationFormSideEffect.NavigateSuccess -> onFinished(effect.applicationId)
        }
    }

    Scaffold(
        topBar = {
            CreditAssistantBackTopBar(
                title = if (state.isPreviewPage) "Предпросмотр" else state.applicationType.title,
                onBackClick = onNavigateBack,
            )
        },
        bottomBar = {
            FormBottomActions(
                canGoNext = state.canGoNext && !state.isLoading,
                canSubmit = !state.isLoading,
                isPreviewPage = state.isPreviewPage,
                onBack = viewModel::onBack,
                onNext = viewModel::onNext,
                onSubmit = viewModel::onSubmit,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(HeaderGradientStart, HeaderGradientEnd),
                    ),
                )
                .padding(padding),
        ) {
            when {
                state.pages.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                state.isPreviewPage -> {
                    PreviewScaffold(
                        pages = state.previewPages,
                        contentPadding = PaddingValues(
                            top = 8.dp,
                            bottom = 16.dp,
                            start = 16.dp,
                            end = 16.dp,
                        ),
                    )
                }

                else -> {
                    FormWizardContent(
                        pages = state.pages,
                        pageIndex = state.pageIndex,
                        values = state.values,
                        moneyCurrencies = state.moneyCurrencies,
                        errors = state.errors,
                        suggestions = state.suggestions,
                        savedProfilePresets = state.savedProfilePresets,
                        selectedProfilePresetSignature = state.selectedProfilePresetSignature,
                        onValueChange = viewModel::onValueChange,
                        onMoneyCurrencyChange = viewModel::onMoneyCurrencyChange,
                        onSuggestionSelected = viewModel::onSuggestionSelected,
                        onProfilePresetSelected = viewModel::onProfilePresetSelected,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}
