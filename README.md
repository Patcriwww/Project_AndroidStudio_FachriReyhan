# Student Profile Manager - Pertemuan 11 (Device Location Challenge)

[![Android](https://img.shields.io/badge/Platform-Android-green.svg?style=flat&logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin_2.2.10-purple.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=flat&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-757575.svg?style=flat&logo=materialdesign)](https://m3.material.io)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM_--_UDF_--_Repository-blue.svg?style=flat)](https://developer.android.com/topic/architecture)

Repository ini berisi implementasi **Pertemuan 11: Device Location Challenge** pada aplikasi **Student Profile Manager** untuk mata kuliah **Mobile Programming (Semester 7)**.

---

## Identitas Mahasiswa

* **Nama**: Fachri Reyhan
* **NIM**: 0112523013
* **Kelas**: IF23H
* **Program Studi**: Informatika - Universitas Al Azhar Indonesia
* **Mata Kuliah**: Mobile Programming (Semester 7)

---

## Fitur Utama Pertemuan 11 (Device Location Challenge)

Implementasi layar **"Lokasi Saya"** dengan konteks NIM `0112523013` (digit terakhir **3** -> *"Area Akademik / Kampus"*):

1. **Permission Runtime (`ACCESS_COARSE_LOCATION`)**:
   - Dideklarasikan di `AndroidManifest.xml` hanya dengan `ACCESS_COARSE_LOCATION` (tanpa `ACCESS_FINE_LOCATION` dan tanpa `ACCESS_BACKGROUND_LOCATION`).
   - Permintaan izin hanya dilakukan saat pengguna menekan tombol **"Dapatkan Lokasi Sekarang"**, bukan pada saat aplikasi pertama kali dibuka.
   - Menangani 3 kondisi utama: izin diberikan (**Granted**), izin ditolak (**Denied**), dan layanan lokasi mati / lokasi tidak tersedia (**Settings OFF / Null Location**).

2. **LocationRepository (`data/location/LocationRepository.kt`)**:
   - Menggunakan `FusedLocationProviderClient` dari Google Play Services Location `21.2.0`.
   - Memanggil `getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)` secara **one-shot** (bukan tracking kontinu).
   - Mengembalikan `Result<LocationData>` agar error maupun kondisi permission tidak membocorkan exception ke lapisan UI.
   - `LocationData` menyimpan `latitude`, `longitude`, `accuracy` (meter), dan `timestamp` (epoch millis).

3. **LocationViewModel (`viewmodel/LocationViewModel.kt`)**:
   - Mengekspos `StateFlow<LocationUiState>` read-only melalui `asStateFlow()`.
   - Sealed interface `LocationUiState` dengan 5 state: `Idle`, `Loading`, `Success(data: LocationData)`, `Denied`, dan `Error(message: String)`.
   - `requestLocation()` menjaga guard agar tidak menjalankan request ganda saat state sudah `Loading`.
   - `reset()` mengembalikan state ke `Idle`.

4. **LocationScreen (`ui/location/LocationScreen.kt`)**:
   - Composable stateless yang menerima `LocationUiState` dan callback (`onRequestLocation`, `onRetry`, `onBack`).
   - Menampilkan header **"Lokasi Saya"** beserta informasi `NIM: 0112523013 • Konteks: Area Akademik / Kampus`.
   - **Idle**: Kartu penjelasan estimasi lokasi kasar dan tombol **"Dapatkan Lokasi Sekarang"**.
   - **Loading**: `CircularProgressIndicator` dan teks **"Mengambil lokasi..."**.
   - **Success**: Kartu hasil berisi `Latitude`, `Longitude`, `Akurasi: ±meter`, `Waktu` (format `HH:mm:ss dd/MM/yyyy`), serta tombol **"Ambil Ulang Lokasi"**.
   - **Denied**: Kartu errorContainer berisi panduan membuka *Pengaturan > Aplikasi > Izin > Lokasi* serta tombol **"Minta Izin Lagi"**.
   - **Error**: Kartu errorContainer berisi pesan error spesifik serta tombol **"Coba Lagi"**.
   - Tombol **"Kembali"** untuk kembali ke layar sebelumnya.

5. **Integrasi Navigasi (`LocationRoutes.kt` & `AppNavHost.kt`)**:
   - Route `MainRoute.LocationScreenRoute` berada di dalam `MainGraph`.
   - `LocationNavHost` menggunakan `rememberNavController()` tersendiri dan meneruskan callback `onBack` ke `MainNavHost`.
   - Entry point tersedia melalui ikon **Lokasi Saya** di TopAppBar `StudentListScreen` dan tombol **"Buka Lokasi Saya"** di `StudentSettingsScreen`.

---

## Arsitektur Location Layer

```text
LocationScreen (Stateless Compose UI: Idle / Loading / Success / Denied / Error)
    |  event / ^ state (collectAsStateWithLifecycle)
LocationViewModel (StateFlow<LocationUiState>)
    |  requestLocation() / Result<LocationData>
LocationRepository (hasCoarseLocationPermission, getCurrentLocation)
    |  Tasks.await()
FusedLocationProviderClient (Priority.PRIORITY_BALANCED_POWER_ACCURACY)
```

---

## Tech Stack & Spesifikasi

| Komponen | Versi / Spesifikasi |
| :--- | :--- |
| **Bahasa Pemrograman** | Kotlin `2.2.10` |
| **UI Framework** | Jetpack Compose (BOM `2026.02.01`) |
| **Design System** | Material Design 3 (`androidx.compose.material3`) |
| **Arsitektur Aplikasi** | MVVM + Unidirectional Data Flow (UDF) + Repository Pattern |
| **Device Location** | Google Play Services Location `21.2.0` (`FusedLocationProviderClient`) |
| **Navigasi** | Navigation Compose `2.10.2` Type-Safe |
| **Lifecycle & State** | ViewModel, `StateFlow`, `collectAsStateWithLifecycle()` |
| **Compile / Target SDK** | API Level 37 |
| **Minimum SDK** | API Level 24 (Android 7.0 Nougat) |
| **Gradle / AGP** | Gradle `9.8.0` / AGP `9.4.1` |

---

## Cara Menjalankan & Skenario Pengujian

1. **Clone dan Buka Proyek**:
   ```bash
   git clone https://github.com/Patcriwww/Project_AndroidStudio_FachriReyhan_0112523013.git 0112523013_FachriReyhan_Project1
   cd 0112523013_FachriReyhan_Project1
   ```
   Buka proyek di Android Studio lalu jalankan **Sync Project with Gradle Files**.

2. **Build & Unit Test**:
   ```bash
   ./gradlew test
   ./gradlew assembleDebug
   ```

3. **Skenario Pengujian pada Emulator / Perangkat**:
   - **Grant**: Berikan izin lokasi -> tekan **"Dapatkan Lokasi Sekarang"** -> tampil koordinat, akurasi, dan waktu.
   - **Denied**: Tolak izin lokasi -> tampil state **Denied** dengan panduan pengaturan dan tombol **"Minta Izin Lagi"**.
   - **GPS Off**: Matikan layanan lokasi perangkat -> tampil state **Error** *"Lokasi tidak tersedia. Periksa GPS/Location Settings."*
   - **Recovery**: Aktifkan kembali lokasi/izin -> tekan **"Coba Lagi"** -> kembali ke state **Success**.
   - **Rotasi Layar**: Ubah orientasi ke landscape/portrait -> state tetap terjaga melalui `StateFlow` pada `LocationViewModel`.
   - **Navigasi Kembali**: Tekan **"Kembali"** -> kembali ke layar asal tanpa crash.
