package com.nutricent.app.navigation

import android.app.Application

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nutricent.app.data.repositories.AuthRepository
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.first
import com.nutricent.app.ui.screens.Analystics.AnalyticsScreen
import com.nutricent.app.ui.screens.detail.DetailScreen
import com.nutricent.app.ui.screens.detail.ScanResultDetailScreen
import com.nutricent.app.ui.screens.home.HomeScreen
import com.nutricent.app.ui.screens.journal.JournalScreen
import com.nutricent.app.ui.screens.login.LoginScreen
import com.nutricent.app.ui.screens.notification.NotificationScreen
import com.nutricent.app.ui.screens.profile.ProfileScreen
import com.nutricent.app.ui.screens.profile.WeightHistoryScreen
import com.nutricent.app.ui.screens.register.RegisterScreen
import com.nutricent.app.ui.screens.scanner.ScannerScreen
import com.nutricent.app.viewmodel.AnalyticsViewModel
import com.nutricent.app.viewmodel.FoodLogViewModel
import com.nutricent.app.viewmodel.HomeViewModel
import com.nutricent.app.viewmodel.NotificationViewModel
import com.nutricent.app.viewmodel.ProfileViewModel
import com.nutricent.app.viewmodel.ScannerViewModel
import com.nutricent.app.viewmodel.SyncStatusViewModel
import com.nutricent.app.viewmodel.WeightHistoryViewModel

private object NavigationConfig {
    const val SCAN_RESULT_FOOD_ID = -2
    const val INVALID_FOOD_ID = -1
    const val EMPTY_EMAIL = ""
}

fun NavController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(Screen.Home.route) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavController.navigateToHomeClearingAuth(popUpRoute: String) {
    navigate(Screen.Home.route) {
        popUpTo(popUpRoute) {
            inclusive = true
        }
        launchSingleTop = true
    }
}

private fun FoodLogViewModel.refreshSelectedJournal() {
    onUserAuthenticated()
    selectDate(selectedDate)
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    val authRepository = remember { AuthRepository() }
    var isCheckingInitialSession by remember { mutableStateOf(true) }

    // Check only the session restored during app startup. Later auth events
    // (especially Google sign-up) must keep their normal registration flow.
    LaunchedEffect(authRepository) {
        try {
            val initialStatus = authRepository.sessionStatus.first { status ->
                status !is SessionStatus.Initializing
            }
            if (initialStatus is SessionStatus.Authenticated &&
                authRepository.hasActiveSession() &&
                !authRepository.currentUserId().isNullOrBlank()
            ) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } finally {
            isCheckingInitialSession = false
        }
    }

    val foodLogViewModel: FoodLogViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val weightHistoryViewModel: WeightHistoryViewModel = viewModel()
    val application = LocalContext.current.applicationContext as Application
    val scannerViewModel: ScannerViewModel = viewModel(
        factory = ScannerViewModel.Factory(application)
    )
    val notificationViewModel: NotificationViewModel = viewModel()
    val notifications by notificationViewModel.notifications.collectAsState()
    val hasUnreadNotifications = notifications.any { !it.isRead }
    LaunchedEffect(notificationViewModel) { notificationViewModel.startObserving() }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onNavigateToRegister = { email ->
                        navController.navigate(
                            Screen.Register.createRoute(email)
                        )
                    },
                    onAuthSuccess = {
                        foodLogViewModel.onUserAuthenticated()
                        navController.navigateToHomeClearingAuth(Screen.Login.route)
                    },
                    onGoogleAuthResult = { email, profileComplete ->
                        if (profileComplete) {
                            foodLogViewModel.onUserAuthenticated()
                            navController.navigateToHomeClearingAuth(Screen.Login.route)
                        } else {
                            navController.navigate(
                                Screen.Register.createRoute(
                                    email = email,
                                    googleSignUp = true
                                )
                            )
                        }
                    }
                )
            }

            composable(
                route = Screen.Register.route,
                arguments = listOf(
                    navArgument(Screen.Register.ARG_EMAIL) {
                        type = NavType.StringType
                        defaultValue = NavigationConfig.EMPTY_EMAIL
                    },
                    navArgument(Screen.Register.ARG_GOOGLE) {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val initialEmail = backStackEntry.arguments
                    ?.getString(Screen.Register.ARG_EMAIL)
                    .orEmpty()
                val googleSignUp = backStackEntry.arguments
                    ?.getBoolean(Screen.Register.ARG_GOOGLE) ?: false

                RegisterScreen(
                    initialEmail = initialEmail,
                    googleSignUp = googleSignUp,
                    onBack = {
                        navController.popBackStack()
                    },
                    onRegistrationSuccess = {
                        foodLogViewModel.onUserAuthenticated()
                        navController.navigateToHomeClearingAuth(Screen.Login.route)
                    }
                )
            }

            composable(Screen.Home.route) {
                val homeViewModel: HomeViewModel = viewModel()
                val syncStatusViewModel: SyncStatusViewModel = viewModel()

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
                    },
                    onNavigateToAnalytics = {
                        navController.navigateTopLevel(Screen.Analytics.route)
                    },
                    onNavigateToNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    },
                    hasUnreadNotifications = hasUnreadNotifications,
                    syncStatusViewModel = syncStatusViewModel
                )
            }

            composable(Screen.Journal.route) {
                LaunchedEffect(foodLogViewModel) {
                    foodLogViewModel.refreshSelectedJournal()
                }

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
                    },
                    onNavigateToAnalytics = {
                        navController.navigateTopLevel(Screen.Analytics.route)
                    },
                    onNavigateToNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    },
                    hasUnreadNotifications = hasUnreadNotifications
                )
            }

            composable(Screen.Analytics.route) {
                val analyticsViewModel: AnalyticsViewModel = viewModel()

                AnalyticsScreen(
                    analyticsViewModel = analyticsViewModel,
                    onNavigateToHome = {
                        navController.navigateTopLevel(Screen.Home.route)
                    },
                    onNavigateToJournal = {
                        navController.navigateTopLevel(Screen.Journal.route)
                    },
                    onNavigateToScanner = {
                        navController.navigate(Screen.Scanner.route)
                    },
                    onNavigateToProfile = {
                        navController.navigateTopLevel(Screen.Profile.route)
                    },
                    onNavigateToNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    },
                    hasUnreadNotifications = hasUnreadNotifications
                )
            }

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
                    onNavigateToAnalytics = {
                        navController.navigateTopLevel(Screen.Analytics.route)
                    },
                    onNavigateToNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    },
                    hasUnreadNotifications = hasUnreadNotifications,
                    onLogoutSuccess = {
                        val startDestinationId = navController.graph.startDestinationId
                        navController.navigate(Screen.Login.route) {
                            if (startDestinationId != 0) {
                                popUpTo(startDestinationId) {
                                    inclusive = true
                                }
                            } else {
                                popUpTo(Screen.Home.route) {
                                    inclusive = true
                                }
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.Notifications.route) {
                NotificationScreen(
                    viewModel = notificationViewModel,
                    onBack = { navController.popBackStack() }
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
                    scannerViewModel = scannerViewModel,
                    onBack = {
                        scannerViewModel.resetState()
                        navController.popBackStack()
                    },
                    onScanFinished = {
                        navController.navigate(
                            Screen.Detail.createRoute(NavigationConfig.SCAN_RESULT_FOOD_ID)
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
                val foodId = backStackEntry.arguments?.getInt(Screen.Detail.ARG_FOOD_ID)
                    ?: NavigationConfig.INVALID_FOOD_ID

                if (foodId == NavigationConfig.SCAN_RESULT_FOOD_ID) {
                    ScanResultDetailScreen(
                        scannerViewModel = scannerViewModel,
                        onBack = {
                            scannerViewModel.resetState()
                            navController.popBackStack()
                        },
                        onSavedSuccess = {
                            foodLogViewModel.refreshSelectedJournal()
                            // Hapus halaman hasil scan dari back stack agar tombol Home
                            // tidak mengembalikan pengguna ke form scan yang sudah disimpan.
                            navController.navigate(Screen.Journal.route) {
                                popUpTo(Screen.Home.route) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                                restoreState = false
                            }
                        }
                    )
                } else {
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

        if (isCheckingInitialSession) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
