# Catatan Environment Proyek (Environment Documentation)

Dokumen ini mencatat spesifikasi lingkungan pengembangan (*development environment*), konfigurasi build, serta pustaka (*dependencies*) yang digunakan pada proyek **Student Profile Manager** untuk **Pertemuan 9: Reactive Data Pipeline Challenge (Kotlin Flow, Reactive Search, Lifecycle-Aware State)**.

---

## Informasi Umum Proyek

| Parameter | Nilai |
| :--- | :--- |
| **Nama Proyek** | `0112523013_FachriReyhan_P1` |
| **Application ID / Package** | `com.example.a0112523013_fachrireyhan_p1` |
| **Versi Aplikasi** | `4.0` (`versionCode = 4`, `versionName = "4.0"`) |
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
* **Material Icons Extended**: `androidx.compose.material:material-icons-extended` (untuk icon Refresh, Search, Close)
* **Activity Compose**: `1.8.0` (`androidx.activity:activity-compose`)
* **UI Tooling & Preview**: `androidx.compose.ui:ui-tooling-preview` (dikelola BOM)

### Navigation & Architecture
* **Navigation Compose**: `2.9.8` (`androidx.navigation:navigation-compose:2.9.8`)
* **Lifecycle ViewModel Compose**: `2.9.4` (`androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4`)
* **Lifecycle Runtime Compose**: `2.9.4` (`androidx.lifecycle:lifecycle-runtime-compose:2.9.4`)
* **Kotlinx Serialization JSON**: `1.9.0` (`org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0`)

### Local Persistence (Fondasi Pertemuan 7)
* **Room Runtime & KTX**: `2.8.5` (`androidx.room:room-runtime:2.8.5`, `androidx.room:room-ktx:2.8.5`)
* **Room Compiler (KSP)**: `2.8.5` (`androidx.room:room-compiler:2.8.5`)
* **Preferences DataStore**: `1.2.1` (`androidx.datastore:datastore-preferences:1.2.1`)

### Networking & REST API (Fondasi Pertemuan 8)
* **Retrofit**: `3.0.0` (`com.squareup.retrofit2:retrofit:3.0.0`)
* **Gson Converter**: `3.0.0` (`com.squareup.retrofit2:converter-gson:3.0.0`)
* **Permission Manifest**: `<uses-permission android:name="android.permission.INTERNET" />` pada `AndroidManifest.xml`
* **Base URL Latihan**: `https://jsonplaceholder.typicode.com/` (endpoint `users` dan `users/{id}`)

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

## Prasyarat Lingkungan Pengembangan

1. **Android Studio**: Android Studio Quail 4 (`2026.1.4 Patch 1`) atau versi kompatibel yang mendukung AGP `9.4.1` dan Gradle `9.8.0`.
2. **JDK**: JDK 11 atau lebih tinggi (termasuk JetBrains Runtime bawaan Android Studio).
3. **Android Emulator / Perangkat Fisik**: Minimal Android 7.0 (API Level 24), dengan akses internet aktif untuk pengujian REST API.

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

---

## Checklist Verifikasi Pengujian (Pertemuan 9)

1. **Reactive Search**: Ketik di search bar; pastikan list filter real-time tanpa tekan enter.
2. **Debounce Verification**: Ketik cepat "a" -> "ab" -> "abc"; pastikan hanya query final yang memicu filter (delay ~300ms).
3. **Distinct Until Changed**: Ketik "test" -> hapus -> ketik "test" lagi; pastikan tidak ada filter berulang.
4. **Clear Search**: Klik tombol X pada search bar; pastikan query kosong dan list kembali penuh.
5. **Manual Refresh**: Klik icon refresh di TopAppBar; pastikan loading -> success (re-fetch via flatMapLatest).
6. **Offline Error via Catch**: Matikan internet, klik refresh; pastikan Error state dari catch operator.
7. **Recovery**: Nyalakan internet, klik Coba Lagi; pastikan Success state.
8. **Rotation Survival**: Putar layar di setiap state (Loading, Success, Error, Search); pastikan state terjaga via stateIn(WhileSubscribed).
9. **Detail Navigation**: Buka detail user, kembali; pastikan search query dan posisi scroll terjaga.
10. **Empty Search Result**: Ketik query tidak cocok; pastikan Empty state tampil dengan tombol Muat Ulang.