
package com.nutricent.app.navigation

import android.net.Uri

sealed class Screen(val route: String) {

    // ==========================================
    // AUTHENTICATION
    // ==========================================

    data object Login : Screen("login")

    data object Register : Screen("register?email={email}") {
        const val ARG_EMAIL = "email"

        fun createRoute(email: String = ""): String {
            return "register?email=${Uri.encode(email)}"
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

    data object Scanner : Screen("scanner")

    data object Detail : Screen("detail/{foodId}") {
        const val ARG_FOOD_ID = "foodId"

        fun createRoute(foodId: Int): String {
            return "detail/$foodId"
        }
    }
}
