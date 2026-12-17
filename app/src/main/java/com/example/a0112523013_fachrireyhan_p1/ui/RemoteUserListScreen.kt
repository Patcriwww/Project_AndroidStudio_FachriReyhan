package com.example.a0112523013_fachrireyhan_p1.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0112523013_fachrireyhan_p1.data.remote.RemoteUserDto
import com.example.a0112523013_fachrireyhan_p1.state.RemoteUserListUiState

/** Stateless UI untuk menampilkan daftar user dari REST API (Loading, Success, Empty, Error, Retry).
 *  Pertemuan 9: Tambah pencarian reaktif (TextField) tanpa tombol Submit.
 *  UI collect state via collectAsStateWithLifecycle() di Route. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteUserListScreen(
    state: RemoteUserListUiState,
    onRetry: () -> Unit,
    onUserClick: (Int) -> Unit,
    onBack: () -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("User dari REST API") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("‹ Kembali") }
                },
                actions = {
                    // Refresh button di TopAppBar
                    IconButton(onClick = onRetry) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // 🔍 Search Bar - Reactive, tanpa tombol Submit
            SearchBar(
                query = searchQuery,
                onQueryChange = onSearchChange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Content berdasarkan state
            Box(Modifier.fillMaxSize()) {
                when (state) {
                    RemoteUserListUiState.Loading -> {
                        LoadingContent(message = "Memuat profil mahasiswa dari server...")
                    }

                    RemoteUserListUiState.Empty -> {
                        EmptyContent(
                            title = "Data Kosong",
                            message = "Belum ada data user yang dikembalikan server.",
                            onRetry = onRetry
                        )
                    }

                    is RemoteUserListUiState.Error -> {
                        ErrorContent(
                            message = state.message,
                            onRetry = onRetry
                        )
                    }

                    is RemoteUserListUiState.Success -> {
                        SuccessContent(
                            users = state.users,
                            onUserClick = onUserClick,
                            searchQuery = searchQuery
                        )
                    }
                }
            }
        }
    }
}

/** Search Bar komponen terpisah untuk reusability */
@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(query) }
    val hasText = text.isNotBlank()

    OutlinedTextField(
        value = text,
        onValueChange = { newText ->
            text = newText
            onQueryChange(newText)  // Langsung update ViewModel (reactive, no submit button)
        },
        label = { Text("Cari nama, username, atau email...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
        trailingIcon = {
            if (hasText) {
                IconButton(onClick = { text = ""; onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear")
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions.Default,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
    )
}

/** Loading indicator */
@Composable
private fun LoadingContent(message: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(12.dp))
        Text(message)
    }
}

/** Empty state */
@Composable
private fun EmptyContent(
    title: String,
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(message, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onRetry) {
            Text("Muat Ulang")
        }
    }
}

/** Error state */
@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Gagal Memuat Data",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Coba Lagi (Retry)")
        }
    }
}

/** Success state dengan LazyColumn */
@Composable
private fun SuccessContent(
    users: List<RemoteUserDto>,
    onUserClick: (Int) -> Unit,
    searchQuery: String
) {
    Column(Modifier.fillMaxSize()) {
        // Info bar: jumlah hasil + query info
        if (searchQuery.isNotBlank()) {
            Text(
                "${users.size} hasil untuk \"$searchQuery\"",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        } else {
            Text(
                "${users.size} profil • Data REST API",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(users, key = { it.id }) { user ->
                RemoteUserItem(user = user, onClick = { onUserClick(user.id) })
            }
        }
    }
}

@Composable
private fun RemoteUserItem(user: RemoteUserDto, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StudentAvatar(name = user.name, showFachriPhoto = false, size = 48.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    user.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "@${user.username}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(user.email, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                "›",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}