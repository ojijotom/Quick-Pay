package com.ojijo.quickpay.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ojijo.quickpay.ui.screens.payment.PaymentScreen
import com.ojijo.quickpay.ui.screens.processing.ProcessingScreen
import com.ojijo.quickpay.ui.screens.result.ResultScreen
import com.ojijo.quickpay.ui.screens.splash.SplashScreen
import com.ojijo.quickpay.ui.screens.payment.TransactionViewModel

// ------------------- Screens Enum -------------------
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Payment : Screen("payment")
    object Processing : Screen("processing")
    object Result : Screen("result/{status}") {
        fun createRoute(status: String) = "result/$status"
    }
}

// ------------------- AppNavHost -------------------
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val transactionViewModel: TransactionViewModel = viewModel()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen {
                navController.navigate(Screen.Payment.route)
            }
        }

        // Payment Screen
        composable(Screen.Payment.route) {
            PaymentScreen(
                viewModel = transactionViewModel,
                onPaymentProcessed = { success ->
                    navController.navigate(
                        Screen.Result.createRoute(if (success) "success" else "failed")
                    ) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Processing Screen (optional)
        composable(Screen.Processing.route) {
            ProcessingScreen(
                onResult = { success ->
                    navController.navigate(
                        Screen.Result.createRoute(if (success) "success" else "failed")
                    ) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Result Screen with dynamic status
        composable(
            route = Screen.Result.route,
            arguments = listOf(navArgument("status") { type = NavType.StringType })
        ) { backStackEntry ->
            val status = backStackEntry.arguments?.getString("status") ?: "failed"
            ResultScreen(status = status) {
                navController.navigate(Screen.Payment.route) {
                    popUpTo(Screen.Payment.route) { inclusive = true }
                }
            }
        }
    }
}
