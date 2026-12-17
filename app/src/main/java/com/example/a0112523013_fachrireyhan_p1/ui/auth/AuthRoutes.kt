package com.example.a0112523013_fachrireyhan_p1.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import com.example.a0112523013_fachrireyhan_p1.data.auth.AuthRepository
import com.example.a0112523013_fachrireyhan_p1.ui.auth.AuthScreen
import com.example.a0112523013_fachrireyhan_p1.viewmodel.AuthViewModel
import com.example.a0112523013_fachrireyhan_p1.viewmodel.AuthViewModelFactory

/** AuthGraph routes */
sealed interface AuthRoute {
    @Serializable
    data object AuthScreen : AuthRoute
}

/** AuthGraph NavHost */
@Composable
fun AuthNavHost(
    navController: NavHostController,
    authRepository: AuthRepository
) {
    val factory = androidx.compose.runtime.remember { AuthViewModelFactory(authRepository) }
    val authViewModel: AuthViewModel = viewModel(factory = factory)

    NavHost(navController, startDestination = AuthRoute.AuthScreen) {
        composable<AuthRoute.AuthScreen> {
            val authState by authViewModel.authState.collectAsStateWithLifecycle()

            AuthScreen(
                state = authState,
                onSignIn = { email, password -> authViewModel.signIn(email, password) },
                onForgotPassword = { /* TODO: implement forgot password */ }
            )
        }
    }
}

/** Extension untuk navigate ke AuthGraph */
fun NavHostController.navigateToAuthScreen() {
    navigate(AuthRoute.AuthScreen) {
        popUpTo(AuthRoute.AuthScreen) { inclusive = true }
        launchSingleTop = true
    }
}

/** Extension untuk navigate ke MainGraph (protected) */
fun NavHostController.navigateToMainGraph() {
    navigate("main/student_list") {
        popUpTo("main/student_list") { inclusive = true }
        launchSingleTop = true
    }
}