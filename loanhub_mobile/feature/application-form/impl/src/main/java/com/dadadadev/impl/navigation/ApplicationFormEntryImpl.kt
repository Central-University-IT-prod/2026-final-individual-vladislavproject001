package com.dadadadev.impl.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.dadadadev.api.navigation.ApplicationFormRoute
import com.dadadadev.api.navigation.MyApplicationsRoute
import com.dadadadev.impl.presentation.ui.ApplicationFormScreen
import com.dadadadev.navigation.FeatureEntry
import com.dadadadev.navigation.navigateWithLifecycle

class ApplicationFormEntryImpl : FeatureEntry {

    override fun registerGraph(
        navGraphBuilder: NavGraphBuilder,
        navController: NavHostController
    ) {
        navGraphBuilder.composable<ApplicationFormRoute> { backStackEntry ->
            val route: ApplicationFormRoute = backStackEntry.toRoute()

            ApplicationFormScreen(
                route = route,
                onNavigateBack = { navController.navigateWithLifecycle { it.popBackStack() } },
                onFinished = {
                    navController.navigateWithLifecycle { controller ->
                        val returnedToMain = controller.popBackStack(
                            route = MyApplicationsRoute,
                            inclusive = false,
                        )
                        if (!returnedToMain) {
                            controller.navigate(MyApplicationsRoute)
                        }
                    }
                },
            )
        }
    }
}
