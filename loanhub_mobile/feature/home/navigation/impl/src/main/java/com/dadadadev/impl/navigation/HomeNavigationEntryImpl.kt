package com.dadadadev.impl.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.lazy.LazyListState
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.dadadadev.api.HomeTab
import com.dadadadev.api.NavBarScrollProvider
import com.dadadadev.api.navigation.MyApplicationsRoute
import com.dadadadev.api.navigation.MyApplicationsScreenContract
import com.dadadadev.api.navigation.OffersListScreenContract
import com.dadadadev.api.navigation.ApplicationFormRoute
import com.dadadadev.api.navigation.ApplicationViewRoute
import com.dadadadev.api.navigation.ApplicationsListRoute
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.FloatingAssistantNavigation
import com.dadadadev.impl.ObserveScrollAwareNav
import com.dadadadev.navigation.FeatureEntry

class HomeNavigationEntryImpl(
    private val myApplicationsScreenContract: MyApplicationsScreenContract,
    private val offersListScreenContract: OffersListScreenContract,
) : FeatureEntry {
    override fun registerGraph(
        navGraphBuilder: NavGraphBuilder,
        navController: NavHostController,
    ) {
        navGraphBuilder.composable<MyApplicationsRoute> {
            HomeNavigationScreen(
                myApplicationsScreenContract = myApplicationsScreenContract,
                offersListScreenContract = offersListScreenContract,
                onNavigateToCreateApplication = {
                    navController.navigate(ApplicationsListRoute)
                },
                onNavigateToConsumerCreditForm = { amountRub ->
                    navController.navigate(
                        ApplicationFormRoute(
                            applicationType = ApplicationType.CONSUMER_CREDIT,
                            prefillConsumerAmountRub = amountRub,
                        ),
                    )
                },
                onNavigateToUserApplication = { applicationId, applicationType, status ->
                    if (status == ApplicationStatus.DRAFT) {
                        navController.navigate(
                            ApplicationFormRoute(
                                applicationType = applicationType,
                                rawDraftId = applicationId.raw,
                            ),
                        )
                    } else {
                        navController.navigate(ApplicationViewRoute(applicationId.raw))
                    }
                },
            )
        }
    }
}

@Composable
private fun HomeNavigationScreen(
    myApplicationsScreenContract: MyApplicationsScreenContract,
    offersListScreenContract: OffersListScreenContract,
    onNavigateToCreateApplication: () -> Unit,
    onNavigateToConsumerCreditForm: (Long) -> Unit,
    onNavigateToUserApplication: (
        applicationId: ApplicationId,
        applicationType: ApplicationType,
        status: ApplicationStatus,
    ) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Credits) }
    var navVisible by rememberSaveable { mutableStateOf(true) }
    var activeScrollState by remember { mutableStateOf<LazyListState?>(null) }
    val enterVisibilityState = remember {
        MutableTransitionState(false).apply { targetState = true }
    }

    LaunchedEffect(selectedTab) {
        navVisible = true
        activeScrollState = null
    }

    activeScrollState?.let { listState ->
        ObserveScrollAwareNav(
            listState = listState,
            onVisibilityChange = { navVisible = it },
        )
    }

    val onScrollProviderUpdated: (NavBarScrollProvider) -> Unit = { provider ->
        if (activeScrollState !== provider.scrollState) {
            activeScrollState = provider.scrollState
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visibleState = enterVisibilityState,
            enter = fadeIn(animationSpec = tween(durationMillis = 260)) +
                slideInVertically(
                    initialOffsetY = { it / 30 },
                    animationSpec = tween(durationMillis = 260),
                ),
            exit = fadeOut(animationSpec = tween(durationMillis = 140)),
        ) {
            AnimatedContent(
                targetState = selectedTab,
                label = "home_tab_content_switch",
                transitionSpec = {
                    (fadeIn(animationSpec = tween(durationMillis = 220)) +
                        slideInVertically(
                            initialOffsetY = { it / 40 },
                            animationSpec = tween(durationMillis = 220),
                        )) togetherWith
                        (fadeOut(animationSpec = tween(durationMillis = 140)) +
                            slideOutVertically(
                                targetOffsetY = { -it / 40 },
                                animationSpec = tween(durationMillis = 140),
                            ))
                },
            ) { tab ->
                when (tab) {
                    HomeTab.Credits -> myApplicationsScreenContract.Screen(
                        scrollProvider = onScrollProviderUpdated,
                        onNavigateToCreateApplication = onNavigateToCreateApplication,
                        onNavigateToUserApplication = onNavigateToUserApplication,
                    )

                    HomeTab.Offers -> offersListScreenContract.Screen(
                        scrollProvider = onScrollProviderUpdated,
                        onTakeInCreditClick = onNavigateToConsumerCreditForm,
                    )
                }
            }
        }

        FloatingAssistantNavigation(
            selectedTab = selectedTab,
            navVisible = navVisible,
            onTabSelected = { selectedTab = it },
            onAddCreditClick = {
                selectedTab = HomeTab.Credits
                onNavigateToCreateApplication()
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
