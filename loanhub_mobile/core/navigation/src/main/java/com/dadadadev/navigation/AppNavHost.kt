package com.dadadadev.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Any,
    featureEntries: List<FeatureEntry>,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        featureEntries.forEach { entry ->
            entry.registerGraph(this, navController)
        }
    }
}
