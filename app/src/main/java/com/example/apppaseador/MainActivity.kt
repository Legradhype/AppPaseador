package com.example.apppaseador

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import com.example.apppaseador.data.repository.AuthRepository
import com.example.apppaseador.ui.navigation.AppNavigation
import com.example.apppaseador.ui.theme.AppPaseadorTheme
import com.example.apppaseador.ui.viewmodel.AuthViewModel
import com.example.apppaseador.ui.viewmodel.ReviewViewModel
import com.example.apppaseador.ui.viewmodel.WalkViewModel
import com.example.apppaseador.ui.viewmodel.WalkerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppPaseadorTheme {
                val navController = rememberNavController()
                val authRepository = remember { AuthRepository(applicationContext) }
                val authViewModel = remember { AuthViewModel(authRepository) }
                val walkerViewModel = remember { WalkerViewModel(authRepository) }
                val walkViewModel = remember { WalkViewModel() }
                val reviewViewModel = remember { ReviewViewModel() }

                AppNavigation(
                    navController = navController,
                    authViewModel = authViewModel,
                    walkerViewModel = walkerViewModel,
                    walkViewModel = walkViewModel,
                    reviewViewModel = reviewViewModel
                )
            }
        }
    }
}