package com.dadadadev.impl.presentation.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.dadadadev.designsystem.components.CreditAssistantBackTopBar
import com.dadadadev.designsystem.components.CreditAssistantProgressBanner
import com.dadadadev.designsystem.theme.HeaderGradientEnd
import com.dadadadev.designsystem.theme.HeaderGradientStart
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.presentation.ui.components.ApplicationsListContent
import com.dadadadev.impl.presentation.viewmodel.ApplicationsListSideEffect
import com.dadadadev.impl.presentation.viewmodel.ApplicationsListViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationsListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToApplicationForm: (applicationType: ApplicationType) -> Unit,
    viewModel: ApplicationsListViewModel = koinViewModel(),
) {
    val state by viewModel.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    viewModel.collectSideEffect { effect ->
        when (effect) {
            is ApplicationsListSideEffect.NavigateToApplicationForm -> {
                onNavigateToApplicationForm(effect.applicationType)
            }

            is ApplicationsListSideEffect.ShowError -> {
                scope.launch { snackbarHostState.showSnackbar(effect.message) }
            }
        }
    }

    Scaffold(
        topBar = {
            CreditAssistantBackTopBar(
                title = "Создать кредит",
                onBackClick = onNavigateBack,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(HeaderGradientStart, HeaderGradientEnd),
                    ),
                )
                .padding(padding),
        ) {
            ApplicationsListContent(
                applications = state.applicationsList,
                isLoading = state.isLoading,
                onReloadClick = viewModel::loadProducts,
                onProductClick = viewModel::onProductClick,
            )

            AnimatedVisibility(
                visible = state.isLoading,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
            ) {
                CreditAssistantProgressBanner(
                    message = "Подгружаем продукты...",
                    indicatorColor = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
