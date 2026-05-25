package com.anlarsinsoftware.deliverytrackingapp.feature.auth.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.anlarsinsoftware.deliverytrackingapp.feature.auth.presentation.AuthRoute
import com.anlarsinsoftware.deliverytrackingapp.feature.auth.presentation.RegisterRoute

const val AUTH_ROUTE = "auth"
const val REGISTER_ROUTE = "register"

fun NavGraphBuilder.authScreen(
    navController: NavHostController
) {
    composable(route = AUTH_ROUTE) {
        AuthRoute(
            onNavigateRegister = {
                navController.navigate(REGISTER_ROUTE)
            }
        )
    }
    composable(route = REGISTER_ROUTE) {
        RegisterRoute()
    }
}
