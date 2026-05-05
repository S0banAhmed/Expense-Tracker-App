package com.example.expensetracker.navigation

sealed class Screen(val route: String) {
    object Login  : Screen("login")
    object Signup : Screen("signup")
    object Dashboard : Screen("dashboard")
    object AddTransaction : Screen("add_transaction")
    object History : Screen("history")
    object Legal : Screen("legal")
}
