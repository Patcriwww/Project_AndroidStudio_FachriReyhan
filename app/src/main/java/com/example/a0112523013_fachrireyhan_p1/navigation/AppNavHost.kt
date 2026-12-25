package com.example.a0112523013_fachrireyhan_p1.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.a0112523013_fachrireyhan_p1.data.auth.AuthRepository
import com.example.a0112523013_fachrireyhan_p1.data.auth.AuthState
import com.example.a0112523013_fachrireyhan_p1.data.location.LocationRepository
import com.example.a0112523013_fachrireyhan_p1.ui.auth.AuthNavHost
import com.example.a0112523013_fachrireyhan_p1.ui.auth.AuthRoute
import com.example.a0112523013_fachrireyhan_p1.ui.auth.navigateToAuthScreen
import com.example.a0112523013_fachrireyhan_p1.ui.auth.navigateToMainGraph
import com.example.a0112523013_fachrireyhan_p1.ui.location.LocationNavHost
import com.example.a0112523013_fachrireyhan_p1.ui.location.LocationRoute
import com.example.a0112523013_fachrireyhan_p1.ui.route.RemoteUserDetailRouteContent
import com.example.a0112523013_fachrireyhan_p1.ui.route.RemoteUserListRouteContent
import com.example.a0112523013_fachrireyhan_p1.ui.route.StudentDetailRouteContent
import com.example.a0112523013_fachrireyhan_p1.ui.route.StudentFormRouteContent
import com.example.a0112523013_fachrireyhan_p1.ui.route.StudentListRouteContent
import com.example.a0112523013_fachrireyhan_p1.ui.route.StudentSettingsRouteContent
import com.example.a0112523013_fachrireyhan_p1.viewmodel.AuthViewModel
import com.example.a0112523013_fachrireyhan_p1.viewmodel.AuthViewModelFactory
import com.example.a0112523013_fachrireyhan_p1.viewmodel.StudentViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    studentViewModel: StudentViewModel,
    authRepository: AuthRepository,
    locationRepository: LocationRepository,
    onFeedback: (String) -> Unit
) {
    val authViewModelFactory = androidx.compose.runtime.remember { AuthViewModelFactory(authRepository) }
    val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)

    // Observe AuthState untuk AuthGate
    val authState by authViewModel.authState.collectAsStateWithLifecycle()

    // Current nav graph untuk cek redirect
    val currentBackStack = navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack.value?.destination?.route

    NavHost(navController, startDestination = RootRoute.AuthGraph) {
        // AuthGraph - SignedOut state
        composable<RootRoute.AuthGraph> {
            if (authState is AuthState.SignedIn) {
                // Redirect ke MainGraph jika sudah login
                androidx.compose.runtime.LaunchedEffect(authState) {
                    navController.navigate(RootRoute.MainGraph) {
                        popUpTo<RootRoute.AuthGraph> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            val authNavController = rememberNavController()
            AuthNavHost(authNavController, authRepository)
        }

        // MainGraph - SignedIn state (Protected)
        composable<RootRoute.MainGraph> {
            if (authState is AuthState.SignedOut || authState is AuthState.Error) {
                // Redirect ke AuthGraph jika session expired/error
                androidx.compose.runtime.LaunchedEffect(authState) {
                    navController.navigate(RootRoute.AuthGraph) {
                        popUpTo<RootRoute.MainGraph> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            val mainNavController = rememberNavController()
            MainNavHost(mainNavController, studentViewModel, authViewModel, locationRepository, onFeedback)
        }
    }
}

@Composable
fun MainNavHost(
    navController: NavHostController,
    studentViewModel: StudentViewModel,
    authViewModel: AuthViewModel,
    locationRepository: LocationRepository,
    onFeedback: (String) -> Unit
) {
    NavHost(navController, startDestination = MainRoute.StudentListRoute) {
        composable<MainRoute.StudentListRoute> {
            StudentListRouteContent(
                model = studentViewModel,
                onStudentClick = { id -> navController.navigate(MainRoute.StudentDetailRoute(id)) },
                onAddClick = { navController.navigate(MainRoute.StudentFormRoute()) },
                onSettingsClick = { navController.navigate(MainRoute.StudentSettingsRoute) },
                onRemoteUsersClick = { navController.navigate(MainRoute.RemoteUserListRoute) },
                onLocationClick = { navController.navigate(MainRoute.LocationScreenRoute) },
                onLogout = { authViewModel.signOut() }
            )
        }
        composable<MainRoute.StudentDetailRoute> { entry ->
            val studentId = entry.toRoute<MainRoute.StudentDetailRoute>().studentId
            StudentDetailRouteContent(
                model = studentViewModel,
                studentId = studentId,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(MainRoute.StudentFormRoute(studentId)) },
                onDeleted = { message ->
                    navController.popBackStack()
                    onFeedback(message)
                },
                onMessage = onFeedback
            )
        }
        composable<MainRoute.StudentFormRoute> { entry ->
            val studentId = entry.toRoute<MainRoute.StudentFormRoute>().studentId
            StudentFormRouteContent(
                model = studentViewModel,
                sessionKey = entry.id,
                editingId = studentId,
                onBack = { navController.popBackStack() },
                onSaved = { message ->
                    navController.popBackStack()
                    onFeedback(message)
                },
                onMessage = onFeedback
            )
        }
        composable<MainRoute.StudentSettingsRoute> {
            StudentSettingsRouteContent(
                model = studentViewModel,
                onRemoteUsersClick = { navController.navigate(MainRoute.RemoteUserListRoute) },
                onLocationClick = { navController.navigate(MainRoute.LocationScreenRoute) },
                onBack = { navController.popBackStack() }
            )
        }
        composable<MainRoute.RemoteUserListRoute> {
            RemoteUserListRouteContent(
                onUserClick = { id -> navController.navigate(MainRoute.RemoteUserDetailRoute(id)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable<MainRoute.RemoteUserDetailRoute> { entry ->
            val userId = entry.toRoute<MainRoute.RemoteUserDetailRoute>().userId
            RemoteUserDetailRouteContent(
                userId = userId,
                onBack = { navController.popBackStack() }
            )
        }
        composable<MainRoute.LocationScreenRoute> {
            val locationNavController = rememberNavController()
            LocationNavHost(
                navController = locationNavController,
                locationRepository = locationRepository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}