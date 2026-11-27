# Student Profile Manager - Mobile Programming

[![Android](https://img.shields.io/badge/Platform-Android-green.svg?style=flat&logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin_2.2.10-purple.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=flat&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-757575.svg?style=flat&logo=materialdesign)](https://m3.material.io)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM_--_UDF_--_Clean-blue.svg?style=flat)](https://developer.android.com/topic/architecture)

Repository ini berisi proyek **Student Profile Manager** untuk mata kuliah **Mobile Programming (Semester 7)**. Pada **Tugas Pertemuan 8: Remote Data Challenge**, aplikasi dikembangkan untuk mengambil data dari **REST API** menggunakan **Retrofit** dan **Gson Converter**, melengkapi penyimpanan lokal **Room Database** dan **Preferences DataStore** dari pertemuan sebelumnya.

---

## Identitas Mahasiswa

* **Nama**: Fachri Reyhan
* **NIM**: 0112523013
* **Program Studi**: Informatika - Universitas Al Azhar Indonesia
* **Mata Kuliah**: Mobile Programming (Semester 7)

---

## Fitur Utama Pertemuan 8 (REST API & Retrofit)

Selain fitur CRUD lokal (Room) dan pengaturan tema/urutan (DataStore) dari Pertemuan 7, fokus Pertemuan 8 mencakup pengambilan data jarak jauh dari REST API publik **JSONPlaceholder** (`https://jsonplaceholder.typicode.com/`):

1. **Daftar Data Remote (`LazyColumn`)**:
   - Mengambil minimal 10 data dari endpoint `GET /users` (mengembalikan 10 data user).
   - Menampilkan daftar item menggunakan `LazyColumn` dengan `key` unik per ID.
2. **Manajemen State UI (`UiState`)**:
   - **Loading**: Menampilkan indikator progres saat permintaan jaringan berlangsung.
   - **Success**: Menampilkan daftar data dari API.
   - **Empty**: Menampilkan informasi ketika respons API kosong.
   - **Error**: Menampilkan pesan kesalahan yang jelas tanpa membuat aplikasi berhenti paksa (*crash*) saat koneksi gagal atau endpoint salah.
   - **Retry**: Menyediakan tombol muat ulang untuk mencoba permintaan ulang saat koneksi kembali tersedia.
3. **Layar Detail Berdasarkan ID**:
   - Mengambil detail user berdasarkan ID melalui endpoint `GET /users/{id}`.
   - Menampilkan informasi lengkap (nama, username, email, telepon, website, alamat, dan perusahaan) serta mendukung state Loading, Error, dan Retry.

---

## Arsitektur Data Layer

```text
Compose UI (LazyColumn, Detail Screen, Loading/Empty/Error/Retry)
   |  event / ^ state (collectAsStateWithLifecycle)
ViewModel (StateFlow<UiState>)
   |
Repository
   ├── Remote Data Source (Retrofit + Gson Converter) -> JSONPlaceholder REST API
   └── Local Data Source (Room Database + Preferences DataStore)
```

1. **DTO & Retrofit Service**: DTO memetakan struktur JSON ke Kotlin data class; interface Retrofit mendeklarasikan endpoint `@GET("users")` dan `@GET("users/{id}")` menggunakan `suspend fun`.
2. **Network Client**: Instance Retrofit dikonfigurasi dengan `BASE_URL` berakhiran `/` dan `GsonConverterFactory`.
3. **Repository**: Menjadi satu-satunya entry point data layer agar ViewModel tidak bergantung langsung pada detail HTTP atau Retrofit builder.
4. **ViewModel & StateFlow**: Menjalankan pemanggilan `Repository` di dalam `viewModelScope` dengan blok `try-catch` untuk memetakan hasil ke `Loading`, `Success`, `Empty`, atau `Error`.

---

## Tech Stack & Spesifikasi

| Komponen | Versi / Spesifikasi |
| :--- | :--- |
| **Bahasa Pemrograman** | Kotlin `2.2.10` |
| **UI Framework** | Jetpack Compose (BOM `2026.02.01`) |
| **Design System** | Material Design 3 (`androidx.compose.material3`) |
| **Arsitektur Aplikasi** | MVVM + UDF + Repository |
| **Networking (P8)** | Retrofit `3.0.0`, Converter Gson `3.0.0` |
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

## Cara Menjalankan & Skenario Pengujian (Pertemuan 8)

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
   - **Normal**: Buka layar data remote dengan koneksi internet aktif; pastikan minimal 10 data tampil dan detail per ID dapat dibuka.
   - **Tanpa Internet (Offline)**: Nonaktifkan Wi-Fi dan data seluler (atau aktifkan Airplane Mode), lalu muat ulang data; pastikan aplikasi tidak crash dan menampilkan state Error.
   - **Endpoint Salah**: Uji dengan path endpoint yang tidak valid; pastikan aplikasi menangani HTTP error dengan menampilkan state Error.
   - **Retry**: Aktifkan kembali koneksi internet, tekan tombol Retry, dan pastikan data termuat kembali.
   - **Rotasi Layar**: Ubah orientasi layar dan pastikan state UI tetap dipertahankan oleh ViewModel.

---

## Catatan Tambahan

Detail konfigurasi build, daftar dependency, dan perintah CLI Gradle tersedia pada **[ENVIRONMENT.md](ENVIRONMENT.md)**.
