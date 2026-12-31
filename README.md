# 0228_KoperasiKu (Android)

Aplikasi mobile Android **KoperasiKu** (Kotlin, Jetpack Compose, Retrofit, `kotlinx.serialization`, DataStore, MVVM) yang dipasangkan dengan backend REST API **0228_API_Koperasiku** (Express.js + MySQL).

## Cakupan README
- **Fase 1 (Konfigurasi & Jaringan):** `network_security_config.xml`, `AndroidManifest.xml`, dependensi Gradle, `TokenStore`, `KoperasiApp`, `ApiConfig`, `AuthInterceptor`, `TokenAuthenticator`, dan `NetworkModule`.
- **Fase 2 (DTO & API Service):** `AuthDto`, `MasterDto`, `SimpananDto`, `PinjamanDto`, `ApiResult`, dan `KoperasiApiService`.
- **Fase 3 (Repository, DI, ViewModel & UI):** `AppContainer`, repository (`Auth`, `Simpanan`, `Pinjaman`, `Angsuran`), ViewModel, navigasi berbasis role (`isPengurus` vs Anggota), serta layar Login, Register, Dashboard, Simpanan, Jenis Simpanan, Pinjaman, Angsuran, dan Anggota.
- **Fase 4 (Sinkronisasi Integrasi API):** Penyesuaian DTO login/user, payload `POST /pinjaman`, dan validasi koneksi MySQL di sisi backend.
- **Fase 5 (Penyelarasan SRS & Utilitas Berkas):**
  - Penegakan RBAC (`isPengurus`) serta pencarian data pada alur Simpanan & Pinjaman.
  - Ekspor rekap transaksi simpanan ke CSV (`REQ-SMP-7`) menggunakan `FileProvider` (`res/xml/file_paths.xml`) dan chooser `Intent.ACTION_SEND`.
  - File picker dokumen pinjaman (`REQ-PJM-7`, `REQ-PJM-8`) untuk PDF/gambar dengan validasi ukuran maksimum 5 MB dan penyalinan ke `filesDir/docs/`.

## Pasangan Repositori
- **Android Repo:** `setyarestu/0228_KoperasiKu` (`D:\Semester 5\PROJEK ANDROID STUDIO`)
- **Backend Repo:** `0228_API_Koperasiku` (`D:\Semester 5\0228_API_Koperasiku BACKEND`)

## Konfigurasi Base URL & Jaringan
Atur alamat server di `ApiConfig.kt`:
- **Emulator Android Studio:** `http://10.0.2.2:3000/`
- **HP fisik (1 jaringan Wi-Fi):** `http://<IP_LAPTOP>:3000/`

Pastikan domain/IP lokal terdaftar di `app/src/main/res/xml/network_security_config.xml`, izin `INTERNET` aktif di `AndroidManifest.xml`, dan `<provider>` `FileProvider` mengarah ke `@xml/file_paths`.

## Catatan Integrasi & Payload Penting
- **Login (`POST /auth/login`):** Respons `user` pada backend bisa tidak menyertakan `email`, sehingga DTO sisi Android memakai nilai default/nullable agar tidak gagal saat parsing.
- **Pengajuan Pinjaman (`POST /pinjaman`):** Backend mewajibkan `jumlah` (`> 0`), `tenor_bulan` (bilangan bulat `> 0`), `tujuan`, dan `dokumen_path` (mengembalikan `201` dengan `id` dan `message`).
- **Database Backend:** Pastikan service MySQL aktif di port `3306` sebelum menjalankan pengujian API agar tidak terjadi `ECONNREFUSED`.

## Cara Menjalankan & Verifikasi
1. Nyalakan MySQL (port `3306`) dan jalankan server `0228_API_Koperasiku`.
2. Buka proyek di Android Studio, sinkronkan Gradle, lalu jalankan ke emulator (`Pixel 3a XL / API 30`) atau perangkat fisik:
   ```powershell
   .\gradlew.bat installDebug --console=plain
<img width="1917" height="1198" alt="image" src="https://github.com/user-attachments/assets/65344847-4213-445e-8023-0b6c102d3aa2" />
<img width="841" height="537" alt="image" src="https://github.com/user-attachments/assets/7fa3fb96-20c1-4c68-a079-9050f005171a" />


Buka proyek di Android Studio, sinkronkan Gradle, lalu jalankan ke emulator (Pixel 3a XL / API 30) atau perangkat fisik.

Uji alur end-to-end:

Login -> Dashboard -> Simpanan -> Pinjaman (Ajukan Pinjaman) -> Angsuran

Verifikasi RBAC (Anggota vs Pengurus), pencarian, Ekspor CSV (share sheet FileProvider), dan validasi lampiran > 5 MB pada form pinjaman.
<img width="1024" height="639" alt="image" src="https://github.com/user-attachments/assets/691db312-affe-4209-970c-751984f7665e" />
<img width="1024" height="639" alt="image" src="https://github.com/user-attachments/assets/c47d673d-97ce-487f-9776-01c997491730" />
<img width="1024" height="639" alt="image" src="https://github.com/user-attachments/assets/1fb68f1d-3c9c-444c-b371-b4f45d676dbf" />
<img width="1024" height="639" alt="image" src="https://github.com/user-attachments/assets/e13c3a5b-5c10-4819-adbb-b7e0cd2ba8f0" />




app/src/main/
├── AndroidManifest.xml
├── res/
│   └── xml/
│       ├── file_paths.xml
│       └── network_security_config.xml
└── java/com/example/a0228_koperasiku/
    ├── KoperasiApp.kt
    ├── MainActivity.kt
    ├── data/
    │   ├── local/
    │   │   └── TokenStore.kt
    │   ├── remote/
    │   │   ├── ApiConfig.kt
    │   │   ├── ApiResult.kt
    │   │   ├── AuthInterceptor.kt
    │   │   ├── KoperasiApiService.kt
    │   │   ├── NetworkModule.kt
    │   │   ├── TokenAuthenticator.kt
    │   │   └── dto/
    │   │       ├── AuthDto.kt
    │   │       ├── MasterDto.kt
    │   │       ├── PinjamanDto.kt
    │   │       └── SimpananDto.kt
    │   └── repository/
    │       ├── AngsuranRepository.kt
    │       ├── AuthRepository.kt
    │       ├── PinjamanRepository.kt
    │       └── SimpananRepository.kt
    ├── di/
    │   └── AppContainer.kt
    ├── ui/
    │   ├── components/
    │   │   └── StatusComponents.kt
    │   ├── navigation/
    │   │   ├── AppRoutes.kt
    │   │   └── KoperasiNavGraph.kt
    │   ├── screens/
    │   │   ├── anggota/
    │   │   ├── auth/
    │   │   ├── dashboard/
    │   │   ├── pinjaman/
    │   │   └── simpanan/
    │   └── theme/
    ├── util/
    │   └── Formatters.kt
    └── viewmodel/
        ├── AnggotaViewModel.kt
        ├── AngsuranViewModel.kt
        ├── AuthViewModel.kt
        ├── DashboardViewModel.kt
        ├── PinjamanViewModel.kt
        └── SimpananViewModel.kt
