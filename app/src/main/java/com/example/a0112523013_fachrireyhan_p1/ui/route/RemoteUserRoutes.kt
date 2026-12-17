package com.example.a0112523013_fachrireyhan_p1.ui.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0112523013_fachrireyhan_p1.ui.RemoteUserDetailScreen
import com.example.a0112523013_fachrireyhan_p1.ui.RemoteUserListScreen
import com.example.a0112523013_fachrireyhan_p1.viewmodel.RemoteUserViewModel
import com.example.a0112523013_fachrireyhan_p1.viewmodel.RemoteUserViewModelFactory

@Composable
fun RemoteUserListRouteContent(
    onUserClick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val factory = androidx.compose.runtime.remember { RemoteUserViewModelFactory() }
    val model: RemoteUserViewModel = viewModel(factory = factory)

    // collectAsStateWithLifecycle() - lifecycle-aware collection (Pertemuan 6)
    val listState by model.listState.collectAsStateWithLifecycle()
    val searchQuery by model.searchQuery.collectAsStateWithLifecycle()

    RemoteUserListScreen(
        state = listState,
        onRetry = { model.refresh() },  // Trigger manual refresh via channel
        onUserClick = onUserClick,
        onBack = onBack,
        searchQuery = searchQuery,
        onSearchChange = model::onSearchQueryChange
    )
}

@Composable
fun RemoteUserDetailRouteContent(
    userId: Int,
    onBack: () -> Unit
) {
    val factory = androidx.compose.runtime.remember { RemoteUserViewModelFactory() }
    val model: RemoteUserViewModel = viewModel(factory = factory)
    val state by model.detailState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(userId) {
        model.loadUserDetail(userId)
    }

    RemoteUserDetailScreen(
        state = state,
        onRetry = { model.loadUserDetail(userId) },
        onBack = onBack
    )
}