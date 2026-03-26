package com.dadadadev.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController

fun NavController.navigateWithLifecycle(
    action: (NavController) -> Unit,
) {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        action(this)
    }
}
