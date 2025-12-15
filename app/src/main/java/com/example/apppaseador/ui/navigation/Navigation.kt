package com.example.apppaseador.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Profile : Screen("profile")
    object Walks : Screen("walks")
    object WalkDetail : Screen("walk_detail/{walkId}") {
        fun createRoute(walkId: Int) = "walk_detail/$walkId"
    }
    object Reviews : Screen("reviews")
    object ReviewDetail : Screen("review_detail/{reviewId}") {
        fun createRoute(reviewId: Int) = "review_detail/$reviewId"
    }
}

