// MainActivity.kt

package com.example.finmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.finmate.navigation.AppNavigation
import com.example.finmate.ui.theme.FinMateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        // installSplashScreen() MUST be called before super.onCreate()
        // This shows the native Android 12+ splash screen briefly
        // then hands off control to our Compose SplashScreen
        installSplashScreen()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FinMateTheme {
                AppNavigation()
            }
        }
    }
}