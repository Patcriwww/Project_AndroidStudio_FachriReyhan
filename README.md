# Student Profile Manager - Mobile Programming

[![Android](https://img.shields.io/badge/Platform-Android-green.svg?style=flat&logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin_2.2.10-purple.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=flat&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-757575.svg?style=flat&logo=materialdesign)](https://m3.material.io)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM_--_UDF_--_Clean-blue.svg?style=flat)](https://developer.android.com/topic/architecture)

Repository ini berisi proyek **Student Profile Manager** untuk mata kuliah **Mobile Programming (Semester 7)**. Pada **Tugas Pertemuan 9: Reactive Data Pipeline Challenge**, arsitektur data layer dari Pertemuan 8 diperluas dengan **Kotlin Flow** untuk pipeline reaktif, pencarian real-time tanpa tombol submit, dan manajemen state lifecycle-aware.

---

## Identitas Mahasiswa

* **Nama**: Fachri Reyhan
* **Program Studi**: Informatika - Universitas Al Azhar Indonesia
* **Mata Kuliah**: Mobile Programming (Semester 7)

---

## Fitur Utama Pertemuan 9 (Reactive Data Pipeline)

Refactor pada project Pertemuan 8 (tidak membuat project baru) dengan penambahan:

1. **Repository dengan Flow**:
   - Minimal 1 suspend function (`getUsers()`) dan 1 Flow (`getUsersFlow()`).
   - Operator `catch` pada Flow untuk menangani error jaringan tanpa crash.
2. **ViewModel Reactive Pipeline**:
   - Menggunakan `viewModelScope` dan mengekspor `StateFlow` read-only.
   - Pipeline Flow dengan minimal 3 operator: `flatMapLatest`, `combine`, `debounce(300ms)`, `distinctUntilChanged`, `catch`.
   - Trigger manual refresh via Channel.
   - `stateIn(SharingStarted.WhileSubscribed())` untuk hot StateFlow lifecycle-aware.
3. **Pencarian Reaktif (Reactive Search)**:
   - `TextField` (`OutlinedTextField`) update real-time tanpa tombol Submit.
   - Debounce 300ms dan distinctUntilChanged untuk menghindari filter berulang.
   - Clear button (X) muncul saat ada teks.
4. **UI Lifecycle-Aware**:
   - `collectAsStateWithLifecycle()` di Composable Route.
   - Tetap menangani Loading, Error, Retry, Empty state.

---

## Arsitektur Data Layer (Pertemuan 9)

```text
Compose UI (LazyColumn, Detail Screen, SearchBar, Loading/Empty/Error/Retry)
    |  event / ^ state (collectAsStateWithLifecycle)
ViewModel (StateFlow<UiState>, StateFlow<String> searchQuery, Channel<Unit> refresh)
    |  flatMapLatest + combine + debounce + distinctUntilChanged + catch
Repository (getUsersFlow: Flow<List<RemoteUserDto>>)
    |  flowOn(Dispatchers.IO) + catch
Remote Data Source (Retrofit + Gson Converter) -> JSONPlaceholder REST API
    |
Local Data Source (Room Database + Preferences DataStore)
```

1. **DTO & Retrofit Service**: DTO memetakan struktur JSON ke Kotlin data class; interface Retrofit mendeklarasikan endpoint `@GET("users")` dan `@GET("users/{id}")` menggunakan `suspend fun`.
2. **Network Client**: Instance Retrofit dikonfigurasi dengan `BASE_URL` berakhiran `/` dan `GsonConverterFactory`.
3. **Repository**: Menjadi satu-satunya entry point data layer agar ViewModel tidak bergantung langsung pada detail HTTP atau Retrofit builder. Menyediakan suspend function dan Flow.
4. **ViewModel & StateFlow**: Menjalankan pemanggilan `Repository` di dalam `viewModelScope`. Pipeline reaktif menggunakan operator Flow untuk filter, debounce, combine, dan error handling. State diekspos sebagai `StateFlow` read-only via `stateIn`.

---

## Tech Stack & Spesifikasi

| Komponen | Versi / Spesifikasi |
| :--- | :--- |
| **Bahasa Pemrograman** | Kotlin `2.2.10` |
| **UI Framework** | Jetpack Compose (BOM `2026.02.01`) |
| **Design System** | Material Design 3 (`androidx.compose.material3`) |
| **Arsitektur Aplikasi** | MVVM + UDF + Repository (Remote & Local) |
| **Networking (P8)** | Retrofit `3.0.0`, Converter Gson `3.0.0` |
| **Reactive Pipeline (P9)** | Kotlinx Coroutines Flow (`flatMapLatest`, `combine`, `debounce`, `distinctUntilChanged`, `catch`) |
| **Endpoint Latihan** | JSONPlaceholder (`https://jsonplaceholder.typicode.com/`) |
| **Navigasi** | Navigation Compose `2.9.8` Type-Safe (`AppRoutes.kt`, `AppNavHost.kt`) |
| **State Management** | ViewModel, StateFlow, `collectAsStateWithLifecycle()` |
| **Database Lokal** | Room `2.8.5` + KSP `2.1.20-1.0.31` |
| **Preferensi Pengguna** | Preferences DataStore `1.2.1` |
| **Testing** | JUnit `4.13.2` dan Android Instrumented Test |
| **Compile / Target SDK** | API Level 37 |
| **Minimum SDK** | API Level 24 (Android 7.0 Nougat) |
| **Gradle / AGP** | Gradle `9.8.0` / AGP `9.4.1` |

---

## Cara Menjalankan & Skenario Pengujian (Pertemuan 9)

1. **Clone dan Buka Proyek**:
   ```bash
   git clone https://github.com/Patcriwww/Project_AndroidStudio_FachriReyhan_0112523013.git 0112523013_FachriReyhan_Project1
   cd 0112523013_FachriReyhan_Project1
   ```
   Buka di Android Studio dan jalankan **Sync Project with Gradle Files**.

2. **Jalankan Aplikasi & Unit Test**:
   ```bash
   ./gradlew test
   ./gradlew assembleDebug
   ```

3. **Skenario Pengujian Wajib (Emulator / Perangkat)**:

   **Pertemuan 9 (Reactive Pipeline)**:
   - **Reactive Search**: Ketik di search bar; pastikan list filter real-time tanpa tekan enter (debounce 300ms).
   - **Clear Search**: Ketik teks lalu klik tombol X; pastikan list kembali ke seluruh data.
   - **Rapid Typing**: Ketik cepat lalu hapus; pastikan hanya query final yang diproses (distinctUntilChanged).
   - **Manual Refresh**: Klik icon refresh di TopAppBar; pastikan re-fetch network via flatMapLatest.
   - **Offline Error Handling**: Matikan internet, klik refresh; pastikan Error state via catch operator.
   - **Recovery**: Nyalakan internet, klik Coba Lagi; pastikan Success state.
   - **Rotation State Survival**: Putar layar saat Loading / Success / Error / Search; pastikan state terjaga.
   - **Navigate Detail & Back**: Buka detail user, kembali ke list; pastikan search query dan posisi scroll terjaga.

---

## Catatan Tambahan

Detail konfigurasi build, daftar dependency, dan perintah CLI Gradle tersedia pada **[ENVIRONMENT.md](ENVIRONMENT.md)**.