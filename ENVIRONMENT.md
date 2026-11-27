# Catatan Environment Proyek (Environment Documentation)

Dokumen ini mencatat spesifikasi lingkungan pengembangan (*development environment*), konfigurasi build, serta pustaka (*dependencies*) yang digunakan pada proyek **Student Profile Manager** untuk **Pertemuan 8: Remote Data Challenge (REST API, JSON, dan Retrofit)**.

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

### Networking & REST API (Pertemuan 8)
* **Retrofit**: `3.0.0` (`com.squareup.retrofit2:retrofit:3.0.0`)
* **Gson Converter**: `3.0.0` (`com.squareup.retrofit2:converter-gson:3.0.0`)
* **Permission Manifest**: `<uses-permission android:name="android.permission.INTERNET" />` pada `AndroidManifest.xml`
* **Base URL Latihan**: `https://jsonplaceholder.typicode.com/` (endpoint `users` dan `users/{id}`)

### UI & Jetpack Compose
* **Compose BOM**: `2026.02.01`
* **Material 3**: `androidx.compose.material3` (dikelola BOM)
* **Material Icons Core**: `androidx.compose.material:material-icons-core`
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

### Testing Frameworks
* **JUnit**: `4.13.2`
* **AndroidX Test JUnit**: `1.1.5`
* **Espresso Core**: `3.5.1`
* **Compose Test JUnit4**: Dikelola oleh Compose BOM

---

## Konfigurasi Remote Data Layer (Pertemuan 8)

1. **DTO**: Data class Kotlin yang memetakan field JSON dari respons server (seperti `id`, `name`, `username`, `email`, `phone`, `website`).
2. **Retrofit API Service**: Interface dengan anotasi `@GET("users")` dan `@GET("users/{id}")` bertipe `suspend fun`.
3. **Network Module**: Builder Retrofit tunggal dengan `.baseUrl(...)` berakhiran `/` dan `.addConverterFactory(GsonConverterFactory.create())`.
4. **Repository**: Membungkus pemanggilan `ApiService` agar ViewModel tidak berinteraksi langsung dengan Retrofit.
5. **UiState & ViewModel**: Menggunakan `sealed interface` (`Loading`, `Success`, `Empty`, `Error`) yang diekspos melalui `StateFlow`, serta `try-catch` pada coroutine `viewModelScope` untuk menangani `IOException` dan `HttpException`.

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

## Checklist Verifikasi Pengujian Network (Pertemuan 8)

1. **Kondisi Normal**: Pastikan `INTERNET` permission terpasang dan 10 data user beserta halaman detail berdasarkan ID tampil.
2. **Kondisi Offline**: Matikan koneksi internet pada emulator/perangkat, muat ulang data, dan pastikan state `Error` tampil tanpa crash.
3. **Endpoint Salah**: Uji dengan path URL yang salah untuk memastikan error HTTP tertangani oleh state `Error`.
4. **Retry**: Pulihkan koneksi, tekan tombol Retry, dan pastikan data berhasil dimuat kembali.
5. **Rotasi Layar**: Putar orientasi perangkat dan pastikan state terakhir tetap dipertahankan oleh ViewModel.
