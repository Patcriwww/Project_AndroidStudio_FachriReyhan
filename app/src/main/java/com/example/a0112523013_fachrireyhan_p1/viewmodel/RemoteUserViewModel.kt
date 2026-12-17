package com.example.a0112523013_fachrireyhan_p1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0112523013_fachrireyhan_p1.data.remote.NetworkModule
import com.example.a0112523013_fachrireyhan_p1.data.remote.RemoteUserDto
import com.example.a0112523013_fachrireyhan_p1.data.remote.RemoteUserRepository
import com.example.a0112523013_fachrireyhan_p1.state.RemoteUserDetailUiState
import com.example.a0112523013_fachrireyhan_p1.state.RemoteUserListUiState
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

/** ViewModel untuk mengelola state daftar dan detail user dari REST API.
 *  Pertemuan 9: Reactive Data Pipeline dengan Flow operators.
 *  - Repository: 1 suspend function + 1 Flow (getUsersFlow)
 *  - ViewModel: viewModelScope, ekspor StateFlow read-only
 *  - Flow operators: flatMapLatest, combine, debounce, distinctUntilChanged, catch (min 3, termasuk combine/debounce)
 *  - UI: collectAsStateWithLifecycle(), pencarian reaktif tanpa tombol Submit
 */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class RemoteUserViewModel(
    private val repository: RemoteUserRepository
) : ViewModel() {

    // ==================== REFRESH TRIGGER ====================
    // Channel untuk trigger manual refresh (pull-to-refresh, refresh button)
    private val _refreshTrigger = Channel<Unit>(capacity = 1)
    /** Dipanggil UI untuk memicu manual refresh */
    fun refresh() = viewModelScope.launch { _refreshTrigger.send(Unit) }

    // ==================== SEARCH QUERY STATE ====================
    // Input pencarian reaktif (MutableStateFlow untuk write dari UI)
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    /** Dipanggil UI saat user mengetik di TextField (tanpa tombol Submit) */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    init {
        // Trigger initial load saat ViewModel dibuat
        _refreshTrigger.trySend(Unit)
    }

    // ==================== REACTIVE PIPELINE (Requirement Pertemuan 9) ====================
    /**
     * Pipeline reaktif:
     * 1. _refreshTrigger.receiveAsFlow() - Flow trigger manual refresh
     * 2. flatMapLatest { repository.getUsersFlow() } - operator flatMapLatest: switch ke network call terbaru
     * 3. searchQuery.debounce(300) - operator debounce: tunggu 300ms setelah user berhenti ketik
     * 4. distinctUntilChanged - operator: abaikan query yang sama berulang
     * 5. combine(usersFlow, searchQuery) - operator combine: gabungkan data + query
     * 6. map { users, query -> filtered } - operator map: filter lokal
     * 7. map { filtered -> RemoteUserListUiState.from(filtered) } - map ke sealed UI state
     * 8. catch { ... } - operator catch: handle error network -> Error state
     * 9. stateIn(viewModelScope, SharingStarted.WhileSubscribed(), Loading) - hot StateFlow read-only
     */
    val listState: StateFlow<RemoteUserListUiState> =
        _refreshTrigger
            .receiveAsFlow()                                              // Flow dari channel trigger
            .flatMapLatest<Unit, List<RemoteUserDto>> { repository.getUsersFlow() }  // 🔁 Operator: flatMapLatest
            .combine(
                searchQuery
                    .debounce(300)                                        // 🔁 Operator 1: debounce
                    .distinctUntilChanged()                               // 🔁 Operator 2: distinctUntilChanged
            ) { users: List<RemoteUserDto>, query: String ->             // 🔁 Operator 3: combine
                // 🔁 Operator 4: map (implicit di combine lambda) - filter berdasarkan query
                val filtered = if (query.isBlank()) {
                    users
                } else {
                    val lower = query.lowercase()
                    users.filter { user ->
                        user.name.lowercase().contains(lower) ||
                        user.username.lowercase().contains(lower) ||
                        user.email.lowercase().contains(lower)
                    }
                }
                // Convert ke UI State
                RemoteUserListUiState.from(filtered)
            }
            .catch { e: Throwable ->                                     // 🔁 Operator 5: catch
                emit(RemoteUserListUiState.Error(formatErrorMessage(e)))
            }
            .stateIn(                                                     // Hot StateFlow read-only, lifecycle-aware
                scope = viewModelScope,
                started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(),
                initialValue = RemoteUserListUiState.Loading
            )

    // ==================== DETAIL STATE (tetap manual load by ID) ====================
    private val _detailState = MutableStateFlow<RemoteUserDetailUiState>(RemoteUserDetailUiState.Loading)
    val detailState: StateFlow<RemoteUserDetailUiState> = _detailState.asStateFlow()

    fun loadUserDetail(userId: Int) {
        viewModelScope.launch {
            _detailState.value = RemoteUserDetailUiState.Loading
            _detailState.value = try {
                val user = repository.getUserById(userId)
                RemoteUserDetailUiState.Success(user)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                RemoteUserDetailUiState.Error(formatErrorMessage(e))
            }
        }
    }

    // ==================== ERROR FORMATTING ====================
    private fun formatErrorMessage(e: Throwable): String = when (e) {
        is IOException -> "Tidak ada koneksi internet atau server tidak terjangkau (${e.localizedMessage ?: "Network error"})."
        is HttpException -> "Gagal mengambil data dari server (HTTP ${e.code()})."
        else -> e.localizedMessage ?: "Terjadi kesalahan saat memuat data."
    }
}

// ==================== FACTORY ====================
class RemoteUserViewModelFactory(
    private val repository: RemoteUserRepository = RemoteUserRepository(NetworkModule.api)
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RemoteUserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RemoteUserViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}