# Catatan Environment Proyek (Pertemuan 11)

Dokumen ini mencatat spesifikasi lingkungan pengembangan (*development environment*), konfigurasi build, serta dependensi yang digunakan pada proyek **Student Profile Manager** untuk **Pertemuan 11: Device Location Challenge**.

---

## Informasi Umum Proyek

| Parameter | Nilai |
| :--- | :--- |
| **Nama Proyek** | `0112523013_FachriReyhan_P1` |
| **Application ID / Package** | `com.example.a0112523013_fachrireyhan_p1` |
| **Versi Aplikasi** | `4.1` (`versionCode = 4`, `versionName = "4.1"`) |
| **Fokus Pertemuan 11** | `LocationRepository` (`FusedLocationProviderClient`), `LocationViewModel` (`StateFlow`), `LocationScreen` (Stateless Compose UI), Runtime Permission (`ACCESS_COARSE_LOCATION`), Nested `LocationNavHost` |
| **Mata Kuliah** | Mobile Programming (Semester 7) |
| **Bahasa Pemrograman** | Kotlin `2.2.10` |
| **UI Framework** | Jetpack Compose (Declarative UI) |
| **Arsitektur Aplikasi** | MVVM + Unidirectional Data Flow (UDF) + Repository Pattern |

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

---

## Pustaka & Dependencies Utama (`app/build.gradle.kts`)

### Device Location
* **Google Play Services Location**: `21.2.0` (`com.google.android.gms:play-services-location:21.2.0`)
* **FusedLocationProviderClient**: API utama untuk mengambil lokasi perangkat
* **getCurrentLocation()**: One-shot location request dengan `Priority.PRIORITY_BALANCED_POWER_ACCURACY`
* **Permission Manifest**: `<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />` (hanya coarse, tanpa `ACCESS_FINE_LOCATION` dan `ACCESS_BACKGROUND_LOCATION`)

### UI & Jetpack Compose
* **Compose BOM**: `2026.02.01`
* **Material 3**: `androidx.compose.material3` (dikelola BOM)
* **Material Icons Core & Extended**: Untuk ikon `MyLocation`, `GpsFixed`, `LocationOn`, `ErrorOutline`, `Info`, dan `Refresh`
* **Activity Compose**: `1.9.3` (`androidx.activity:activity-compose`)
* **UI Tooling & Preview**: `androidx.compose.ui:ui-tooling-preview` (dikelola BOM)

### Navigation & Lifecycle
* **Navigation Compose**: `2.10.2` (`androidx.navigation:navigation-compose:2.10.2`)
* **Lifecycle ViewModel Compose**: `2.11.1` (`androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1`)
* **Lifecycle Runtime Compose**: `2.11.1` (`androidx.lifecycle:lifecycle-runtime-compose:2.11.1`)
* **Kotlinx Serialization JSON**: `1.9.0` (`org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0`)

### Testing Frameworks
* **JUnit**: `4.13.2`
* **AndroidX Test JUnit**: `1.1.5`
* **Espresso Core**: `3.5.1`
* **Compose Test JUnit4**: Dikelola oleh Compose BOM

---

## Konfigurasi Location Layer

### LocationRepository (`data/location/LocationRepository.kt`)
1. **Constructor**: Menerima `Context` untuk akses `FusedLocationProviderClient` dan pengecekan izin.
2. **Lazy Client**: `FusedLocationProviderClient` diinisialisasi via `LocationServices.getFusedLocationProviderClient(context)`.
3. **Permission Check**: `hasCoarseLocationPermission()` menggunakan `ContextCompat.checkSelfPermission`.
4. **Main Function**: `suspend fun getCurrentLocation(): Result<LocationData>`
   - Cek izin `ACCESS_COARSE_LOCATION`; jika belum diberikan -> return `Result.failure(SecurityException)`.
   - Memanggil `fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)`.
   - Menggunakan `Tasks.await(task)` di `Dispatchers.IO` untuk menunggu hasil lokasi.
   - Jika lokasi `null` -> `Result.failure(LocationUnavailableException)`.
   - Jika sukses -> membungkus ke `LocationData(latitude, longitude, accuracy, timestamp)`.

### LocationViewModel (`viewmodel/LocationViewModel.kt`)
1. **State (`LocationUiState`)**:
   - `Idle`: State awal sebelum permintaan lokasi.
   - `Loading`: Sedang mengambil lokasi.
   - `Success(data: LocationData)`: Lokasi berhasil didapatkan.
   - `Denied`: Izin `ACCESS_COARSE_LOCATION` ditolak.
   - `Error(message: String)`: Layanan lokasi mati, lokasi `null`, atau error layanan Google Play.
2. **Exposure**: `_uiState = MutableStateFlow<LocationUiState>(LocationUiState.Idle)` diekspos sebagai `StateFlow<LocationUiState>` read-only melalui `asStateFlow()`.
3. **requestLocation()**: Guard jika sudah `Loading`, set `Loading`, jalankan `repository.getCurrentLocation()`, lalu petakan `Result` ke `Success`, `Denied`, atau `Error`.
4. **reset()**: Mengembalikan `_uiState.value` ke `LocationUiState.Idle`.
5. **Factory**: `LocationViewModelFactory` untuk injeksi dependensi `LocationRepository`.

### LocationScreen & Navigation (`ui/location/LocationScreen.kt`, `ui/location/LocationRoutes.kt`, `navigation/AppNavHost.kt`)
1. **Stateless UI**: Menerima `state: LocationUiState` serta callback `onRequestLocation`, `onRetry`, dan `onBack`.
2. **Nested NavHost**: `LocationNavHost` menggunakan `rememberNavController()` tersendiri di dalam `MainNavHost` pada `MainRoute.LocationScreenRoute` dan meneruskan `onBack = { navController.popBackStack() }`.
3. **Entry Points**:
   - `StudentListScreen`: Ikon `MyLocation` di TopAppBar memanggil `onLocationClick`.
   - `StudentSettingsScreen`: Tombol **"Buka Lokasi Saya"** memanggil `onLocationClick`.

---

## Prasyarat Lingkungan Pengembangan

1. **Android Studio**: Android Studio yang mendukung AGP `9.4.1` dan Gradle `9.8.0`.
2. **JDK**: JDK 11 atau lebih tinggi (termasuk JetBrains Runtime bawaan Android Studio).
3. **Android Emulator / Perangkat Fisik**: Minimal Android 7.0 (API Level 24).
   - Untuk pengujian lokasi pada emulator, aktifkan layanan lokasi dan berikan mock location melalui **Extended Controls -> Location** atau `adb emu geo fix`.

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

## Struktur File Terkait Pertemuan 11

```text
app/src/main/
├── AndroidManifest.xml                                    # Deklarasi ACCESS_COARSE_LOCATION
└── java/com/example/a0112523013_fachrireyhan_p1/
    ├── data/location/
    │   └── LocationRepository.kt                          # FusedLocationProviderClient, getCurrentLocation()
    ├── viewmodel/
    │   └── LocationViewModel.kt                           # StateFlow<LocationUiState>, requestLocation()
    ├── ui/location/
    │   ├── LocationScreen.kt                              # Stateless Compose UI (Idle/Loading/Success/Denied/Error)
    │   └── LocationRoutes.kt                              # LocationNavHost, LocationRoute
    ├── navigation/
    │   ├── AppRoutes.kt                                   # MainRoute.LocationScreenRoute
    │   └── AppNavHost.kt                                  # Integrasi LocationNavHost dengan rememberNavController()
    ├── ui/
    │   ├── StudentListScreen.kt                           # Entry point ikon MyLocation di TopAppBar
    │   └── StudentSettingsScreen.kt                       # Entry point tombol Buka Lokasi Saya
    ├── ui/route/
    │   └── StudentRoutes.kt                               # Passthrough callback onLocationClick
    └── MainActivity.kt                                    # Inisialisasi LocationRepository
```

---

## Catatan Keamanan & Best Practice

| Aspek | Implementasi |
| :--- | :--- |
| **Permission Minimal** | Hanya menggunakan `ACCESS_COARSE_LOCATION`. Tidak meminta `ACCESS_FINE_LOCATION` maupun `ACCESS_BACKGROUND_LOCATION`. |
| **User-Initiated** | Pengambilan lokasi hanya dipicu saat pengguna menekan tombol **"Dapatkan Lokasi Sekarang"**. |
| **One-Shot Only** | Memanggil `getCurrentLocation()` satu kali per permintaan, bukan `requestLocationUpdates` kontinu. |
| **No Server Upload** | Koordinat hanya ditampilkan secara lokal pada UI dan tidak dikirim ke server eksternal. |
| **Error Handling** | Kondisi permission ditolak, GPS mati, lokasi `null`, dan error Play Services ditangani melalui `Result` dan `LocationUiState`. |
| **Lifecycle Aware** | `StateFlow` dan `collectAsStateWithLifecycle()` menjaga state tetap konsisten saat rotasi layar. |

---

## Referensi

- [Android Location Documentation](https://developer.android.com/training/location)
- [FusedLocationProviderClient](https://developers.google.com/android/reference/com/google/android/gms/location/FusedLocationProviderClient)
- [getCurrentLocation() Guide](https://developer.android.com/training/location/get-location#get-location-once)
- [Runtime Permissions](https://developer.android.com/training/permissions/requesting)
- [Play Services Location Release Notes](https://developers.google.com/android/guides/releases#play-services-location)
