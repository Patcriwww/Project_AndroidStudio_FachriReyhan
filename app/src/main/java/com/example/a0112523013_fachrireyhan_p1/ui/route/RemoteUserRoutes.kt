package com.example.a0112523013_fachrireyhan_p1.ui.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
    val factory = remember { RemoteUserViewModelFactory() }
    val model: RemoteUserViewModel = viewModel(factory = factory)
    val state by model.listState.collectAsStateWithLifecycle()

    RemoteUserListScreen(
        state = state,
        onRetry = model::loadUsers,
        onUserClick = onUserClick,
        onBack = onBack
    )
}

@Composable
fun RemoteUserDetailRouteContent(
    userId: Int,
    onBack: () -> Unit
) {
    val factory = remember { RemoteUserViewModelFactory() }
    val model: RemoteUserViewModel = viewModel(factory = factory)
    val state by model.detailState.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        model.loadUserDetail(userId)
    }

    RemoteUserDetailScreen(
        state = state,
        onRetry = { model.loadUserDetail(userId) },
        onBack = onBack
    )
}
