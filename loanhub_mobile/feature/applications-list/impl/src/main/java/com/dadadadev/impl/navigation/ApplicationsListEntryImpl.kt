// feature/application-form/impl/src/main/kotlin/com/loanhub/feature/application/form/impl/ApplicationsListEntryImpl.kt
package com.dadadadev.impl.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.dadadadev.api.navigation.ApplicationFormRoute
import com.dadadadev.api.navigation.ApplicationsListRoute
import com.dadadadev.impl.presentation.ui.ApplicationsListScreen
import com.dadadadev.navigation.FeatureEntry
import com.dadadadev.navigation.navigateWithLifecycle

class ApplicationsListEntryImpl : FeatureEntry {

    override fun registerGraph(
        navGraphBuilder: NavGraphBuilder,
        navController: NavHostController
    ) {
        navGraphBuilder.composable<ApplicationsListRoute> {
            ApplicationsListScreen(
                onNavigateBack = { navController.navigateWithLifecycle { it.popBackStack() } },
                onNavigateToApplicationForm = { applicationType ->
                    navController.navigate(
                        ApplicationFormRoute(applicationType)
                    )
                }
            )
        }
    }
}
