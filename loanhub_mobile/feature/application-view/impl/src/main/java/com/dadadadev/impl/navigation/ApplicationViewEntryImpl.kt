package com.dadadadev.impl.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.dadadadev.api.navigation.ApplicationViewRoute
import com.dadadadev.impl.presentation.ui.ApplicationViewScreen
import com.dadadadev.navigation.FeatureEntry
import com.dadadadev.navigation.navigateWithLifecycle

class ApplicationViewEntryImpl : FeatureEntry {

    override fun registerGraph(
        navGraphBuilder: NavGraphBuilder,
        navController: NavHostController
    ) {
        navGraphBuilder.composable<ApplicationViewRoute> { backStackEntry ->
            val route: ApplicationViewRoute = backStackEntry.toRoute()

            ApplicationViewScreen(
                rawApplicationId = route.rawApplicationId,
                onNavigateBack = { navController.navigateWithLifecycle { it.popBackStack() } },
            )
        }
    }
}
