package com.ojijo.quickpay.navigation

// Define screens
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Payment : Screen("payment")
    object Processing : Screen("processing")
    object Result : Screen("result/{status}") {
        fun createRoute(status: String) = "result/$status"
    }
}
