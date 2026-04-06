// navigation/AppNavigation.kt
// UPDATED version — now includes Splash and Onboarding flow
// Flow: Splash → Onboarding (first time only) → Main App

package com.example.finmate.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.finmate.ui.screens.home.HomeScreen
import com.example.finmate.ui.screens.insights.InsightsScreen
import com.example.finmate.ui.screens.goals.GoalsScreen
import com.example.finmate.ui.screens.onboarding.OnboardingScreen
import com.example.finmate.ui.screens.splash.SplashScreen
import com.example.finmate.ui.screens.transactions.AddEditTransactionScreen
import com.example.finmate.ui.screens.transactions.TransactionScreen
import com.example.finmate.utils.PreferencesManager
import com.example.finmate.viewmodel.GoalViewModel
import com.example.finmate.viewmodel.TransactionViewModel
import kotlinx.coroutines.launch

// All possible screens (routes) in the app
object AppRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val TRANSACTIONS = "transactions"
    const val GOALS = "goals"
    const val INSIGHTS = "insights"
    const val ADD_TRANSACTION = "add_transaction"
    const val EDIT_TRANSACTION = "edit_transaction/{transactionId}"

    // Helper to build edit route with actual ID
    fun editTransaction(id: Int) = "edit_transaction/$id"
}

// Bottom nav items
sealed class BottomNavScreen(val route: String, val label: String, val icon: ImageVector) {
    object Home : BottomNavScreen(AppRoutes.HOME, "Home", Icons.Default.Home)
    object Transactions : BottomNavScreen(AppRoutes.TRANSACTIONS, "Transactions", Icons.Default.List)
    object Goals : BottomNavScreen(AppRoutes.GOALS, "Goals", Icons.Default.Star)
    object Insights : BottomNavScreen(AppRoutes.INSIGHTS, "Insights", Icons.Default.BarChart)
}

// Screens that should NOT show the bottom navigation bar
val screensWithoutBottomBar = listOf(
    AppRoutes.SPLASH,
    AppRoutes.ONBOARDING,
    AppRoutes.ADD_TRANSACTION,
    AppRoutes.EDIT_TRANSACTION
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val preferencesManager = remember { PreferencesManager(context) }
    val coroutineScope = rememberCoroutineScope()

    // Check if user has completed onboarding before
    val isOnboardingDone by preferencesManager.isOnboardingCompleted
        .collectAsStateWithLifecycle(initialValue = false)

    // Shared ViewModels — one instance used by all screens
    val transactionViewModel: TransactionViewModel = viewModel()
    val goalViewModel: GoalViewModel = viewModel()

    val bottomNavItems = listOf(
        BottomNavScreen.Home,
        BottomNavScreen.Transactions,
        BottomNavScreen.Goals,
        BottomNavScreen.Insights
    )

    // Track current route to decide whether to show bottom bar
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute !in screensWithoutBottomBar

    Scaffold(
        bottomBar = {
            // Only show bottom bar on main screens
            if (showBottomBar) {
                NavigationBar {
                    val currentDestination = navBackStackEntry?.destination
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.label) },
                            label = { Text(screen.label) },
                            selected = currentDestination?.hierarchy
                                ?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = AppRoutes.SPLASH, // Always start with splash
            modifier = Modifier.padding(innerPadding)
        ) {

            // ── Splash Screen ─────────────────────────────────
            composable(AppRoutes.SPLASH) {
                SplashScreen(
                    onSplashFinished = {
                        // After splash, go to onboarding OR home
                        val destination = if (isOnboardingDone) AppRoutes.HOME else AppRoutes.ONBOARDING
                        navController.navigate(destination) {
                            // Remove splash from back stack so back button doesn't return to it
                            popUpTo(AppRoutes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            // ── Onboarding Screen ─────────────────────────────
            composable(AppRoutes.ONBOARDING) {
                OnboardingScreen(
                    onFinished = {
                        // Save that onboarding is done
                        coroutineScope.launch {
                            preferencesManager.setOnboardingCompleted()
                        }
                        // Go to home, remove onboarding from back stack
                        navController.navigate(AppRoutes.HOME) {
                            popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            // ── Main Screens ──────────────────────────────────
            composable(AppRoutes.HOME) {
                HomeScreen(
                    transactionViewModel = transactionViewModel,
                    goalViewModel = goalViewModel,
                    onAddTransaction = { navController.navigate(AppRoutes.ADD_TRANSACTION) }
                )
            }

            composable(AppRoutes.TRANSACTIONS) {
                TransactionScreen(
                    viewModel = transactionViewModel,
                    onAddTransaction = { navController.navigate(AppRoutes.ADD_TRANSACTION) },
                    onEditTransaction = { id ->
                        navController.navigate(AppRoutes.editTransaction(id))
                    }
                )
            }

            composable(AppRoutes.GOALS) {
                GoalsScreen(viewModel = goalViewModel)
            }

            composable(AppRoutes.INSIGHTS) {
                InsightsScreen(viewModel = transactionViewModel)
            }

            // ── Add Transaction ───────────────────────────────
            composable(AppRoutes.ADD_TRANSACTION) {
                AddEditTransactionScreen(
                    viewModel = transactionViewModel,
                    transactionId = null,
                    onDone = { navController.popBackStack() }
                )
            }

            // ── Edit Transaction ──────────────────────────────
            composable(AppRoutes.EDIT_TRANSACTION) { backStackEntry ->
                val transactionId = backStackEntry.arguments
                    ?.getString("transactionId")?.toIntOrNull()
                AddEditTransactionScreen(
                    viewModel = transactionViewModel,
                    transactionId = transactionId,
                    onDone = { navController.popBackStack() }
                )
            }
        }
    }
}