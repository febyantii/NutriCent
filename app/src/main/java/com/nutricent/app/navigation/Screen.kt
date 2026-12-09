
package com.nutricent.app.navigation

import android.net.Uri

sealed class Screen(val route: String) {

    // ==========================================
    // AUTHENTICATION
    // ==========================================

    data object Login : Screen("login")

    data object Register : Screen("register?email={email}&google={google}") {
        const val ARG_EMAIL = "email"

        const val ARG_GOOGLE = "google"

        fun createRoute(email: String = "", googleSignUp: Boolean = false): String {
            return "register?email=${Uri.encode(email)}&google=$googleSignUp"
        }
    }

    // ==========================================
    // MAIN NAVIGATION
    // ==========================================

    data object Home : Screen("home")

    data object Journal : Screen("journal")

    data object Analytics : Screen("analytics")

    data object Profile : Screen("profile")

    // ==========================================
    // OTHER SCREENS
    // ==========================================

    data object WeightHistory : Screen("weight-history")

    data object Notifications : Screen("notifications")

    data object Scanner : Screen("scanner")

    data object Detail : Screen("detail/{foodId}") {
        const val ARG_FOOD_ID = "foodId"

        fun createRoute(foodId: Int): String {
            return "detail/$foodId"
        }
    }
}
