# Catatan Environment Proyek (Environment Documentation)

Dokumen ini mencatat spesifikasi lingkungan pengembangan (*development environment*), konfigurasi build, serta pustaka (*dependencies*) yang digunakan pada proyek **Student Profile Manager** untuk **Pertemuan 7-11**:

- **Pertemuan 7**: Room Database + DataStore + Navigation + CRUD Mahasiswa
- **Pertemuan 8**: REST API + Retrofit + JSONPlaceholder + Repository Pattern
- **Pertemuan 9**: Reactive Data Pipeline (Kotlin Flow, flatMapLatest, combine, debounce, distinctUntilChanged, catch)
- **Pertemuan 10**: Secure Session Challenge (AuthState, AuthRepository, AuthViewModel, Navigation Guard, Logout)
- **Pertemuan 11**: Device Location Challenge (FusedLocationProviderClient, Runtime Permission, Repository + ViewModel + StateFlow)

---

## Informasi Umum Proyek

| Parameter | Nilai |
| :--- | :--- |
| **Nama Proyek** | `0112523013_FachriReyhan_P1` |
| **Application ID / Package** | `com.example.a0112523013_fachrireyhan_p1` |
| **Versi Aplikasi** | `4.1` (`versionCode = 4`, `versionName = "4.1"`) |
| **Fitur Terbaru (P11)** | LocationRepository (FusedLocationProviderClient), LocationViewModel (StateFlow), LocationScreen (Stateless), Runtime Permission (ACCESS_COARSE_LOCATION), Protected Route |
| **Mata Kuliah** | Mobile Programming (Semester 7) |
| **Bahasa Pemrograman** | Kotlin `2.2.10` |
| **UI Framework** | Jetpack Compose (Declarative UI) |
| **Arsitektur Aplikasi** | MVVM + Unidirectional Data Flow (UDF) + Repository (Remote & Local) |

---

## Konfigurasi SDK & Build System

| Komponen | Versi / Konfigurasi | Deskripsi |
| :--- | :--- | :--- |
| **Compile SDK** | `API 37` | Versi SDK Android untuk kompilasi |
| **Target SDK** | `API 37` | Versi SDK Android target pengujian |
| **Min SDK** | `API 24` | Minimal Android 7.0 (Nougat) |
| **Java Compatibility** | `Java 11` (`JavaVersion.VERSION_11`) | Target kompatibilitas bytecode Java |
| **Gradle Version** | `9.8.0` | Versi Gradle Wrapper (`gradle/wrapper/gradle-wrapper.properties`) |
| **Android Gradle Plugin (AGP)** | `9.4.1` | Versi AGP (`gradle/libs.versions.toml`) |
| **Kotlin & Compose Plugin** | `2.2.10` | Versi Kotlin dan plugin Compose Compiler |
| **Kotlin Serialization Plugin** | `2.2.10` | Plugin untuk type-safe navigation routes |
| **KSP Plugin** | `2.1.20-1.0.31` | Pemrosesan anotasi Room (`libs.plugins.ksp`) |

---

## Pustaka & Dependencies Utama (`app/build.gradle.kts`)

### Reactive Pipeline (Pertemuan 9)
* **Kotlinx Coroutines Core**: `1.9.0` (bawaan Compose BOM, untuk Flow, Channel, StateFlow)
* **Kotlinx Coroutines Android**: `1.9.0` (bawaan Compose BOM, untuk viewModelScope)

### UI & Jetpack Compose
* **Compose BOM**: `2026.02.01`
* **Material 3**: `androidx.compose.material3` (dikelola BOM)
* **Material Icons Core**: `androidx.compose.material:material-icons-core`
* **Material Icons Extended**: `androidx.compose.material:material-icons-extended` (untuk icon Refresh, Search, Close, MyLocation, GpsFixed)
* **Activity Compose**: `1.9.3` (`androidx.activity:activity-compose`)
* **UI Tooling & Preview**: `androidx.compose.ui:ui-tooling-preview` (dikelola BOM)

### Navigation & Architecture
* **Navigation Compose**: `2.10.2` (`androidx.navigation:navigation-compose:2.10.2`)
* **Lifecycle ViewModel Compose**: `2.11.1` (`androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1`)
* **Lifecycle Runtime Compose**: `2.11.1` (`androidx.lifecycle:lifecycle-runtime-compose:2.11.1`)
* **Kotlinx Serialization JSON**: `1.9.0` (`org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0`)

### Local Persistence (Fondasi Pertemuan 7)
* **Room Runtime & KTX**: `2.8.5` (`androidx.room:room-runtime:2.8.5`, `androidx.room:room-ktx:2.8.5`)
* **Room Compiler (KSP)**: `2.8.5` (`androidx.room:room-compiler:2.8.5`)
* **Preferences DataStore**: `1.3.0` (`androidx.datastore:datastore-preferences:1.3.0`)

### Networking & REST API (Fondasi Pertemuan 8)
* **Retrofit**: `3.0.0` (`com.squareup.retrofit2:retrofit:3.0.0`)
* **Gson Converter**: `3.0.0` (`com.squareup.retrofit2:converter-gson:3.0.0`)
* **Permission Manifest**: `<uses-permission android:name="android.permission.INTERNET" />` pada `AndroidManifest.xml`
* **Base URL Latihan**: `https://jsonplaceholder.typicode.com/` (endpoint `users` dan `users/{id}`)

### Security & Authentication (Pertemuan 10)
* **EncryptedSharedPreferences**: `1.1.0-alpha06` (`androidx.security:security-crypto:1.1.0-alpha06`)
* **Key Management**: `MasterKeys.AES256_GCM_SPEC` untuk enkripsi token/session
* **Storage**: EncryptedSharedPreferences dengan AES256-SIV (key) + AES256-GCM (value)

### Device Location (Pertemuan 11)
* **Google Play Services Location**: `21.2.0` (`com.google.android.gms:play-services-location:21.2.0`)
* **FusedLocationProviderClient**: API utama untuk mendapatkan lokasi device
* **getCurrentLocation()**: One-shot location request (bukan continuous tracking)
* **Priority**: `PRIORITY_BALANCED_POWER_ACCURACY` (~100-500m akurasi, hemat baterai)
* **Permission Manifest**: `<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />` — **hanya coarse, tidak fine, tidak background**
* **Runtime Permission**: Diminta **hanya saat user menekan tombol** (bukan di startup)

### Testing Frameworks
* **JUnit**: `4.13.2`
* **AndroidX Test JUnit**: `1.1.5`
* **Espresso Core**: `3.5.1`
* **Compose Test JUnit4**: Dikelola oleh Compose BOM

---

## Konfigurasi Remote Data Layer (Pertemuan 9 - Reactive Pipeline)

### Repository Flow
1. **Method `getUsersFlow(): Flow<List<RemoteUserDto>>`**: Mengembalikan cold Flow yang setiap kali dikoleksi melakukan fetch ke network.
2. **Operator `flowOn(Dispatchers.IO)`**: Memindahkan eksekusi network call ke IO thread.
3. **Operator `catch`**: Menangani error network (IOException, HttpException) dan emit empty list agar UI bisa handle Empty state.

### ViewModel Pipeline
1. **Channel `_refreshTrigger`**: Trigger manual refresh (pull-to-refresh, refresh button) via `Channel<Unit>`.
2. **`MutableStateFlow<String>` searchQuery**: Input pencarian reaktif dari UI, diekspos sebagai `StateFlow` read-only.
3. **Pipeline Flow**:
   ```
   _refreshTrigger.receiveAsFlow()
       .flatMapLatest { repository.getUsersFlow() }
       .combine(
           searchQuery.debounce(300).distinctUntilChanged()
       ) { users, query -> filter users by query }
       .catch { emit(RemoteUserListUiState.Error(...)) }
       .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), Loading)
   ```
4. **Flow Operators**:
   - `flatMapLatest`: Switch ke network call terbaru, cancel yang lama.
   - `combine`: Gabungkan stream data users dengan stream search query.
   - `debounce(300)`: Tunggu 300ms setelah user berhenti ketik.
   - `distinctUntilChanged`: Abaikan query yang sama berulang.
   - `catch`: Handle error upstream, emit Error state.
5. **Ekspor `StateFlow` read-only**: Via `stateIn` dengan `WhileSubscribed` untuk lifecycle-aware.

### UI SearchBar
1. **`OutlinedTextField`**: Input pencarian dengan `onValueChange` memanggil `onSearchQueryChange`.
2. **Clear Button**: Icon X kondisional muncul saat query tidak kosong.
3. **Tanpa Tombol Submit**: Filter terjadi real-time saat user mengetik.

### Lifecycle Collection
1. **Route menggunakan `collectAsStateWithLifecycle()`** untuk `listState` dan `searchQuery`.
2. State terjaga saat rotasi, background, dan navigasi.

---

## Konfigurasi Location Layer (Pertemuan 11 - Device Location)

### LocationRepository (`data/location/LocationRepository.kt`)
1. **Constructor**: Menerima `Context` untuk akses `FusedLocationProviderClient` dan permission check.
2. **Lazy Client**: `FusedLocationProviderClient` diinisialisasi via `LocationServices.getFusedLocationProviderClient(context)`.
3. **Permission Check**: `hasCoarseLocationPermission()` menggunakan `ContextCompat.checkSelfPermission`.
4. **Main Function**: `suspend fun getCurrentLocation(): Result<LocationData>`
   - Cek permission dulu; jika tidak granted → return `Result.failure(SecurityException)`.
   - Call `fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)`.
   - `Tasks.await(task)` untuk suspend hingga location tersedia.
   - Handle null location → `Result.failure(LocationUnavailableException)`.
   - Handle SecurityException (permission revoked saat request) → `Result.failure(SecurityException)`.
   - Handle Exception umum → `Result.failure(LocationUnavailableException)`.
   - Success → wrap ke `LocationData(latitude, longitude, accuracy, timestamp)`.
5. **LocationData**: Data class minimal (lat, long, accuracy meter, timestamp epoch millis).
6. **Custom Exception**: `LocationUnavailableException` untuk error spesifik lokasi.

### LocationViewModel (`viewmodel/LocationViewModel.kt`)
1. **State**: Sealed interface `LocationUiState` dengan 5 variant:
   - `Idle` (awal, belum request)
   - `Loading` (sedang getCurrentLocation)
   - `Success(data: LocationData)` (lokasi ditemukan)
   - `Denied` (permission ditolak user)
   - `Error(message: String)` (GPS off, timeout, Play Services error, dll)
2. **Exposure**: `_uiState = MutableStateFlow(Idle)` → `uiState: StateFlow<LocationUiState>` read-only via `asStateFlow()`.
3. **requestLocation()**: 
   - Guard: jika sudah Loading → return early.
   - Set `Loading`, launch `viewModelScope`.
   - Call `repository.getCurrentLocation()`.
   - Map Result ke UiState: Success → `Success(data)`, SecurityException → `Denied`, else → `Error(msg)`.
4. **reset()**: Set `_uiState.value = Idle` (untuk retry).
5. **Factory**: `LocationViewModelFactory` untuk DI via `viewModel(factory = ...)`.

### LocationScreen (`ui/location/LocationScreen.kt`)
1. **Stateless Composable**: Menerima `state: LocationUiState` + callbacks (`onRequestLocation`, `onRetry`, `onBack`).
2. **Scaffold** dengan header NIM + Konteks "Area Akademik / Kampus" (digit NIM 3).
3. **State Handling**:
   - **Idle**: Card info (coarse location, one-shot, estimasi 100-500m) + Button "Dapatkan Lokasi Sekarang" (icon GpsFixed).
   - **Loading**: CircularProgressIndicator + text "Mengambil lokasi...".
   - **Success**: Card surfaceContainerLow dengan lat/long (monospace), akurasi ±meter, waktu formatted (HH:mm:ss dd/MM/yyyy) + Button "Ambil Ulang Lokasi".
   - **Denied**: Card errorContainer dengan icon ErrorOutline, panduan buka Settings > Izin > Lokasi + Button "Minta Izin Lagi".
   - **Error**: Card errorContainer dengan icon Info, pesan error spesifik + Button "Coba Lagi".
   - **Back Button**: OutlinedButton "Kembali" → popBackStack.
4. **Material 3**: Card, Button, Icon, Typography, ColorScheme.

### Navigation Integration
1. **Route**: `MainRoute.LocationScreenRoute` (serializable, no args).
2. **LocationNavHost** (`ui/location/LocationRoutes.kt`):
   - Nested `NavHost` dengan startDestination `LocationRoute.LocationScreen`.
   - `LocationViewModel` dibuat via `viewModel(factory = LocationViewModelFactory(locationRepository))`.
   - Composable `LocationRoute.LocationScreen` mengamati `uiState` via `collectAsStateWithLifecycle()`.
   - Callback navigate ke `LocationNavHost` internal.
3. **MainNavHost Integration** (`navigation/AppNavHost.kt`):
   - Parameter `locationRepository: LocationRepository` ditambahkan.
   - `composable<MainRoute.LocationScreenRoute> { LocationNavHost(navController, locationRepository) }`.
4. **Entry Points**:
   - `StudentListScreen`: TopAppBar Icon `MyLocation` → `onLocationClick` → navigate ke `MainRoute.LocationScreenRoute`.
   - `StudentSettingsScreen`: Button "Buka Lokasi Saya" → `onLocationClick` → navigate ke `MainRoute.LocationScreenRoute`.
5. **Protected**: Route berada di dalam `MainGraph` (SignedIn required). AuthGate di `AppNavHost` handle redirect ke AuthGraph jika SignedOut/Error.

### Manifest & Permission Flow
1. **AndroidManifest.xml**: `<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />`.
2. **Runtime Request**: Tidak di-startup. Hanya saat user klik "Dapatkan Lokasi Sekarang" → `ActivityCompat.requestPermissions` (di-handling oleh Compose `rememberLauncherForActivityResult` di ViewModel level atau via `Accompanist Permissions` — di sini manual via Repository check + user action).
3. **Flow**: User klik tombol → `LocationViewModel.requestLocation()` → Repository cek permission → jika granted → getCurrentLocation → result → UiState update. Jika denied → UiState = Denied → UI tampil card Denied → user klik "Minta Izin Lagi" → requestLocation() ulang.

---

## Prasyarat Lingkungan Pengembangan

1. **Android Studio**: Android Studio Quail 4 (`2026.1.4 Patch 1`) atau versi kompatibel yang mendukung AGP `9.4.1` dan Gradle `9.8.0`.
2. **JDK**: JDK 11 atau lebih tinggi (termasuk JetBrains Runtime bawaan Android Studio).
3. **Android Emulator / Perangkat Fisik**: Minimal Android 7.0 (API Level 24), dengan akses internet aktif untuk pengujian REST API.
   - **Untuk Location Testing**: Emulator harus memiliki **Extended Controls → Location** dengan mock location (misal: campus coordinate), atau perangkat fisik dengan GPS aktif.

---

## Perintah Dasar Gradle (Command Line)

Jalankan melalui *Gradle Wrapper* (`./gradlew` di macOS/Linux atau `.\gradlew.bat` di Windows) dari root direktori proyek:

* **Cek versi Gradle:**
  ```bash
  ./gradlew -v
  ```
* **Build Debug APK:**
  ```bash
  ./gradlew assembleDebug
  ```
* **Clean Build:**
  ```bash
  ./gradlew clean
  ```
* **Jalankan Unit Test:**
  ```bash
  ./gradlew test
  ```
* **Jalankan Instrumented Test:**
  ```bash
  ./gradlew connectedAndroidTest
  ```


## Struktur File Terkait (Pertemuan 11)

```
app/src/main/
├── AndroidManifest.xml                                    # + ACCESS_COARSE_LOCATION
├── java/com/example/a0112523013_fachrireyhan_p1/
│   ├── data/location/
│   │   └── LocationRepository.kt                          # FusedLocationProviderClient, getCurrentLocation()
│   ├── viewmodel/
│   │   └── LocationViewModel.kt                           # StateFlow<LocationUiState>, requestLocation()
│   ├── ui/location/
│   │   ├── LocationScreen.kt                              # Stateless Compose UI (Idle/Loading/Success/Denied/Error)
│   │   └── LocationRoutes.kt                              # LocationNavHost, LocationRoute, navigateToLocationScreen
│   ├── navigation/
│   │   ├── AppRoutes.kt                                   # + MainRoute.LocationScreenRoute
│   │   └── AppNavHost.kt                                  # + locationRepository param, LocationNavHost composable
│   ├── ui/
│   │   ├── StudentListScreen.kt                           # + onLocationClick callback, MyLocation icon
│   │   └── StudentSettingsScreen.kt                       # + onLocationClick callback, "Buka Lokasi Saya" button
│   ├── ui/route/
│   │   └── StudentRoutes.kt                               # + onLocationClick passthrough
│   └── MainActivity.kt                                    # + locationRepository, pass ke AppNavHost
├── gradle/libs.versions.toml                              # + playServicesLocation = 21.2.0
└── build.gradle.kts                                       # + implementation(libs.google.play.services.location)
```

---

## Catatan Keamanan & Best Practice (Pertemuan 11)

| Aspek | Implementasi |
| :--- | :--- |
| **Permission Minimal** | Hanya `ACCESS_COARSE_LOCATION` (estimasi ~100-500m). Tidak meminta `ACCESS_FINE_LOCATION` (GPS presisi) atau `BACKGROUND_LOCATION`. |
| **User-Initiated** | Permission request **hanya** setelah user menekan tombol eksplisit. Tidak di-startup, tidak di-background. |
| **One-Shot Only** | `getCurrentLocation()` dipanggil sekali per request. Bukan `LocationCallback` / `requestLocationUpdates` (continuous tracking). |
| **No Server Upload** | Koordinat **hanya ditampilkan di UI lokal**. Tidak ada network call ke server dengan data lokasi. |
| **Error Handling** | Null location, GPS off, permission revoked, Play Services error → semua ditangani via `Result` + `LocationUiState.Error/Denied`. |
| **Lifecycle Aware** | `StateFlow` + `collectAsStateWithLifecycle()` → state survive rotation, background, process death (ViewModel retained). |
| **Protected Route** | LocationScreen berada di `MainGraph` (SignedIn required). AuthGate redirect ke `AuthGraph` jika session invalid. |

---

## Referensi

- [Android Location Documentation](https://developer.android.com/training/location)
- [FusedLocationProviderClient](https://developers.google.com/android/reference/com/google/android/gms/location/FusedLocationProviderClient)
- [getCurrentLocation() Guide](https://developer.android.com/training/location/get-location#get-location-once)
- [Runtime Permissions](https://developer.android.com/training/permissions/requesting)
- [Play Services Location Release Notes](https://developers.google.com/android/guides/releases#play-services-location)