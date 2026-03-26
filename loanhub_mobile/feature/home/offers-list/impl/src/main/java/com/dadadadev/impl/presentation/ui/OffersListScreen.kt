package com.dadadadev.impl.presentation.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.dadadadev.api.NavBarScrollProvider
import com.dadadadev.api.domain.model.PartnerProduct
import com.dadadadev.designsystem.components.CreditAssistantConfirmDialog
import com.dadadadev.designsystem.components.CreditAssistantProgressBanner
import com.dadadadev.designsystem.components.CreditAssistantSectionTopBar
import com.dadadadev.designsystem.theme.HeaderGradientEnd
import com.dadadadev.designsystem.theme.HeaderGradientStart
import com.dadadadev.impl.presentation.ui.components.EmptyOffersCard
import com.dadadadev.impl.presentation.ui.components.OfferCard
import com.dadadadev.impl.presentation.ui.components.OffersErrorCard
import com.dadadadev.impl.presentation.ui.components.OffersSearchHeader
import com.dadadadev.impl.presentation.ui.components.toCreditAmountRub
import com.dadadadev.impl.presentation.viewmodel.OffersListSideEffect
import com.dadadadev.impl.presentation.viewmodel.OffersListViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OffersListScreen(
    scrollProvider: (NavBarScrollProvider) -> Unit = {},
    onTakeInCreditClick: (Long) -> Unit = {},
    viewModel: OffersListViewModel = koinViewModel(),
) {
    val state by viewModel.collectAsState()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var offerForCreditConfirmation by remember { mutableStateOf<PartnerProduct?>(null) }
    val topBarState = rememberTopAppBarState()
    val topBarScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topBarState)
    val topBarDescriptionVisible by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }
    val navBarScrollProvider = remember(listState) {
        object : NavBarScrollProvider {
            override val scrollState = listState
        }
    }

    LaunchedEffect(navBarScrollProvider) {
        scrollProvider(navBarScrollProvider)
    }

    viewModel.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is OffersListSideEffect.ShowError -> {
                scope.launch { snackbarHostState.showSnackbar(sideEffect.message) }
            }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(topBarScrollBehavior.nestedScrollConnection),
        topBar = {
            CreditAssistantSectionTopBar(
                title = "Магазины партнёров",
                description = "Подбор товаров с оформлением кредита в несколько шагов",
                isDescriptionVisible = topBarDescriptionVisible,
                scrollBehavior = topBarScrollBehavior,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(HeaderGradientStart, HeaderGradientEnd),
                    ),
                )
                .padding(innerPadding),
        ) {
            androidx.compose.foundation.lazy.LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 16.dp,
                    start = 20.dp,
                    end = 20.dp,
                    bottom = 176.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    OffersSearchHeader(
                        query = state.query,
                        isLoading = state.isLoading,
                        onQueryChange = viewModel::onQueryChange,
                        onSearchClick = viewModel::onSearchClick,
                    )
                }

                if (!state.isLoading && state.errorMessage != null) {
                    val errorMessage = state.errorMessage
                    item {
                        OffersErrorCard(
                            message = errorMessage ?: "Не удалось загрузить предложения",
                            onRetryClick = viewModel::onRetryClick,
                        )
                    }
                }

                if (!state.isLoading && state.errorMessage == null && state.offers.isEmpty()) {
                    item {
                        EmptyOffersCard()
                    }
                }

                items(
                    items = state.offers,
                    key = { it.id },
                ) { offer ->
                    OfferCard(
                        offer = offer,
                        onTakeInCreditClick = {
                            offerForCreditConfirmation = offer
                        },
                    )
                }
            }

            AnimatedVisibility(
                visible = state.isLoading,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 160.dp),
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
            ) {
                CreditAssistantProgressBanner(
                    message = "Обновляем предложения…",
                )
            }
        }

        offerForCreditConfirmation?.let { offer ->
            val amountRub = offer.toCreditAmountRub()
            CreditAssistantConfirmDialog(
                title = "Оформление кредита",
                message = "Сейчас вас перенаправит на оформление потребительского кредита для товара «${offer.name}». Продолжить?",
                confirmText = "Продолжить",
                dismissText = "Отмена",
                confirmEnabled = amountRub != null,
                onConfirm = {
                    amountRub?.let(onTakeInCreditClick)
                },
                onDismiss = { },
            )
        }
    }
}
