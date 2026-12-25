
Jumat, 25 Desember 2026
# 0228_KoperasiKu (Android)

Aplikasi mobile Android **KoperasiKu** (Kotlin, Jetpack Compose, Retrofit, `kotlinx.serialization`, DataStore) yang dipasangkan dengan backend REST API **0228_API_Koperasiku**.

## Cakupan README (Fase 1 & Fase 2)
- **Fase 1 (Commit 1–6):** Konfigurasi `network_security_config.xml`, `AndroidManifest.xml`, dependensi Gradle, `TokenStore`, `KoperasiApp`, `ApiConfig`, `AuthInterceptor`, dan `NetworkModule`.
- **Fase 2 (Commit 7–11):** DTO (`AuthDto`, `MasterDto`, `SimpananDto`, `PinjamanDto`) dan definisi endpoint `KoperasiApiService`.

## Pasangan Repositori
- **Android Repo:** `setyarestu/0228_KoperasiKu` (lokasi lokal terpisah dari folder backend)
- **Backend Repo:** `0228_API_Koperasiku`

## Konfigurasi Base URL & Jaringan
Atur alamat server di `ApiConfig.kt`:
- **Emulator Android Studio:** `http://10.0.2.2:3000/`
- **HP fisik (1 jaringan Wi-Fi):** `http://<IP_LAPTOP>:3000/`

Pastikan domain/IP lokal terdaftar di `app/src/main/res/xml/network_security_config.xml` dan izin `INTERNET` aktif di `AndroidManifest.xml`.

## Struktur Folder Utama
```text
app/src/main/java/<package>/
├── KoperasiApp.kt
├── MainActivity.kt
└── data/
    ├── local/
    │   └── TokenStore.kt
    └── remote/
        ├── ApiConfig.kt
        ├── AuthInterceptor.kt
        ├── KoperasiApiService.kt
        ├── NetworkModule.kt
        └── dto/
            ├── AuthDto.kt
            ├── MasterDto.kt
            ├── PinjamanDto.kt
            └── SimpananDto.kt
            
