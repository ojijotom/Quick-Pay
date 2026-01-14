package com.ojijo.quickpay.ui.screens.splash

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun SplashScreen(onContinue: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Text(
            text = "Welcome to QuickPay",
            style = MaterialTheme.typography.headlineMedium
        )
    }

    // Automatically navigate after 2 seconds
    androidx.compose.runtime.LaunchedEffect(true) {
        kotlinx.coroutines.delay(2000)
        onContinue()
    }
}
