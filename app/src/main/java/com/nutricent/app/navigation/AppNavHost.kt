package com.nutricent.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nutricent.app.data.DummyData
import com.nutricent.app.ui.screens.detail.DetailScreen
import com.nutricent.app.ui.screens.home.HomeScreen
import com.nutricent.app.ui.screens.journal.JournalScreen
import com.nutricent.app.ui.screens.login.LoginScreen
import com.nutricent.app.ui.screens.profile.ProfileScreen
import com.nutricent.app.ui.screens.register.RegisterScreen
import com.nutricent.app.ui.screens.scanner.ScannerScreen
import com.nutricent.app.ui.screens.weight.WeightHistoryScreen
import com.nutricent.app.viewmodel.FoodLogViewModel
import com.nutricent.app.viewmodel.HomeViewModel
import com.nutricent.app.viewmodel.ProfileViewModel
import com.nutricent.app.viewmodel.WeightHistoryViewModel

/** Pindah antar tab utama tanpa menumpuk back stack. */
fun NavController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(Screen.Home.route)
        launchSingleTop = true
    }
}

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {

    // Shared ViewModel untuk Home, Journal, dan Detail.
    val foodLogViewModel: FoodLogViewModel = viewModel()

    // ViewModel khusus halaman Profile.
    val profileViewModel: ProfileViewModel = viewModel()

    // ViewModel khusus riwayat berat badan.
    val weightHistoryViewModel: WeightHistoryViewModel = viewModel()

    NavHost(navController = navController, startDestination = Screen.Login.route) {

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = { email ->
                    navController.navigate(Screen.Register.createRoute(email))
                },
                onAuthSuccess = {
                    foodLogViewModel.onUserAuthenticated()

                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Screen.Register.route,
            arguments = listOf(
                navArgument(Screen.Register.ARG_EMAIL) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val initialEmail = backStackEntry.arguments
                ?.getString(Screen.Register.ARG_EMAIL)
                .orEmpty()

            RegisterScreen(
                initialEmail = initialEmail,
                onBack = {
                    navController.popBackStack()
                },
                onRegistrationSuccess = {
                    foodLogViewModel.onUserAuthenticated()

                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            val homeViewModel: HomeViewModel = viewModel()
            HomeScreen(
                homeViewModel = homeViewModel,
                onNavigateToJournal = {
                    navController.navigateTopLevel(Screen.Journal.route)
                },
                onNavigateToScanner = {
                    navController.navigate(Screen.Scanner.route)
                },
                onNavigateToDetail = { foodId ->
                    navController.navigate(Screen.Detail.createRoute(foodId))
                },
                onNavigateToProfile = {
                    navController.navigateTopLevel(Screen.Profile.route)
                }
            )
        }

        composable(Screen.Journal.route) {
            JournalScreen(
                foodLogViewModel = foodLogViewModel,
                onNavigateToHome = {
                    navController.navigateTopLevel(Screen.Home.route)
                },
                onNavigateToScanner = {
                    navController.navigate(Screen.Scanner.route)
                },
                onNavigateToDetail = { foodId ->
                    navController.navigate(Screen.Detail.createRoute(foodId))
                },
                onNavigateToProfile = {
                    navController.navigateTopLevel(Screen.Profile.route)
                }
            )
        }

        // Halaman Profile. ProfileViewModel mengambil userId dari sesi Auth aktif.
        composable(Screen.Profile.route) {
            ProfileScreen(
                profileViewModel = profileViewModel,
                onNavigateToHome = {
                    navController.navigateTopLevel(Screen.Home.route)
                },
                onNavigateToJournal = {
                    navController.navigateTopLevel(Screen.Journal.route)
                },
                onNavigateToScanner = {
                    navController.navigate(Screen.Scanner.route)
                },
                onNavigateToWeightHistory = {
                    navController.navigate(Screen.WeightHistory.route)
                },
                onLogoutSuccess = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.WeightHistory.route) {
            WeightHistoryScreen(
                weightHistoryViewModel = weightHistoryViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Scanner.route) {
            ScannerScreen(
                onBack = {
                    navController.popBackStack()
                },
                onScanFinished = {
                    navController.navigate(
                        Screen.Detail.createRoute(DummyData.SCANNED_FOOD_ID)
                    ) {
                        popUpTo(Screen.Scanner.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument(Screen.Detail.ARG_FOOD_ID) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val foodId = backStackEntry.arguments
                ?.getInt(Screen.Detail.ARG_FOOD_ID) ?: -1

            DetailScreen(
                foodId = foodId,
                foodLogViewModel = foodLogViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
