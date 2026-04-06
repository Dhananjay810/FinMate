// ui/screens/splash/SplashScreen.kt
// The first screen shown when app launches
// Shows logo + app name with a simple animation, then auto-navigates to Home

package com.example.finmate.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finmate.ui.theme.PrimaryGreen
import com.example.finmate.ui.theme.PrimaryGreenDark
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Brush

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {

    // ── Animation States ──────────────────────────────────────────
    // animateFloatAsState smoothly transitions a float value
    var startAnimation by remember { mutableStateOf(false) }

    // Logo scale: starts at 0.5f (small), grows to 1f (normal size)
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.5f,
        animationSpec = tween(
            durationMillis = 700,
            easing = FastOutSlowInEasing // Starts fast, slows at end — feels natural
        ),
        label = "scale"
    )

    // Opacity: starts invisible (0f), becomes fully visible (1f)
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "alpha"
    )

    // LaunchedEffect runs once when the composable first appears
    LaunchedEffect(key1 = true) {
        startAnimation = true        // Trigger the animation
        delay(2000)                  // Wait 2 seconds total on splash screen
        onSplashFinished()           // Then navigate to main app
    }

    // ── Full Screen Background ────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(PrimaryGreen, PrimaryGreenDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(scale)   // Apply scale animation
                .alpha(alpha)   // Apply fade animation
        ) {
            // App logo (emoji as placeholder — replace with actual logo if needed)
            Text(
                text = "💰",
                fontSize = 72.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // App name
            Text(
                text = "FinMate",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tagline
            Text(
                text = "Your personal finance companion",
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }

        // Version text at bottom
        Text(
            text = "v1.0",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.5f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
    }
}