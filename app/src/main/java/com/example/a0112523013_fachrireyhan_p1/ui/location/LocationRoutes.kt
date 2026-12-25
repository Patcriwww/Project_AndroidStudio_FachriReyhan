package com.example.a0112523013_fachrireyhan_p1.ui.location

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import com.example.a0112523013_fachrireyhan_p1.data.location.LocationRepository
import com.example.a0112523013_fachrireyhan_p1.ui.location.LocationScreen
import com.example.a0112523013_fachrireyhan_p1.viewmodel.LocationViewModel
import com.example.a0112523013_fachrireyhan_p1.viewmodel.LocationViewModelFactory

sealed interface LocationRoute {
    @Serializable
    data object LocationScreen : LocationRoute
}

@Composable
fun LocationNavHost(
    navController: NavHostController,
    locationRepository: LocationRepository,
    onBack: () -> Unit = { navController.popBackStack() }
) {
    val factory = androidx.compose.runtime.remember { LocationViewModelFactory(locationRepository) }
    val locationViewModel: LocationViewModel = viewModel(factory = factory)

    NavHost(navController, startDestination = LocationRoute.LocationScreen) {
        composable<LocationRoute.LocationScreen> {
            val uiState by locationViewModel.uiState.collectAsStateWithLifecycle()

            LocationScreen(
                state = uiState,
                onRequestLocation = { locationViewModel.requestLocation() },
                onRetry = { locationViewModel.requestLocation() },
                onBack = onBack
            )
        }
    }
}

fun NavHostController.navigateToLocationScreen() {
    navigate(LocationRoute.LocationScreen) {
        popUpTo(LocationRoute.LocationScreen) { inclusive = false }
        launchSingleTop = true
    }
}