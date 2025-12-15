package com.example.apppaseador.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.apppaseador.ui.screens.*
import com.example.apppaseador.ui.viewmodel.*

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    walkerViewModel: WalkerViewModel,
    walkViewModel: WalkViewModel,
    reviewViewModel: ReviewViewModel
) {
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (isAuthenticated) Screen.Home.route else Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                walkerViewModel = walkerViewModel,
                walkViewModel = walkViewModel,
                onNavigateToWalks = {
                    navController.navigate(Screen.Walks.route)
                },
                onNavigateToReviews = {
                    navController.navigate(Screen.Reviews.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Walks.route) {
            WalksScreen(
                walkViewModel = walkViewModel,
                onNavigateToDetail = { walkId ->
                    navController.navigate(Screen.WalkDetail.createRoute(walkId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.WalkDetail.route,
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkDetailScreen(
                walkId = walkId,
                walkViewModel = walkViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Reviews.route) {
            ReviewsScreen(
                reviewViewModel = reviewViewModel,
                onNavigateToDetail = { reviewId ->
                    navController.navigate(Screen.ReviewDetail.createRoute(reviewId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.ReviewDetail.route,
            arguments = listOf(navArgument("reviewId") { type = NavType.IntType })
        ) { backStackEntry ->
            val reviewId = backStackEntry.arguments?.getInt("reviewId") ?: 0
            ReviewDetailScreen(
                reviewId = reviewId,
                reviewViewModel = reviewViewModel,
                walkViewModel = walkViewModel,
                onNavigateToWalk = { walkId ->
                    navController.navigate(Screen.WalkDetail.createRoute(walkId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

