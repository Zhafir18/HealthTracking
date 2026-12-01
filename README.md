# Gerak – Health Tracking Olahraga (Android)

Aplikasi Android untuk mencatat semua jenis olahraga: lari, gym, renang, futsal, yoga, sepeda, dan lainnya.
Dibangun dengan **Kotlin + Jetpack Compose**, tema dark energik dengan aksen hijau neon.

## Fitur (MVP)
- **Catat workout**: pilih jenis olahraga, durasi, intensitas, dan catatan; kalori diperkirakan otomatis.
- **Riwayat & statistik**: daftar sesi dengan filter, grafik durasi mingguan, streak, olahraga favorit.
- **Target & pengingat**: target sesi mingguan dan pengingat harian lewat notifikasi.

Semua data disimpan lokal di perangkat (Room + DataStore), tanpa akun dan tanpa internet.

## Teknologi
- Kotlin, Jetpack Compose, Material 3
- Room (database), DataStore (pengaturan), WorkManager (pengingat)
- Navigation Compose, arsitektur MVVM sederhana

## Menginstal di HP
Setiap push ke branch `main` membangun APK otomatis lewat GitHub Actions.

1. Buka tab **Releases** di repo ini, lalu pilih rilis **latest**.
2. Unduh `Gerak-debug.apk` di HP.
3. Izinkan "Instal aplikasi tidak dikenal" untuk browser yang dipakai, lalu buka file APK.

## Membangun sendiri
Butuh Android Studio (Koala atau lebih baru) dan JDK 17. Buka folder ini di Android Studio, tunggu sinkronisasi Gradle, lalu jalankan modul `app`.

## Struktur
```
app/src/main/java/com/zhafir/gerak/
  data/      Room entity, DAO, database, DataStore
  domain/    daftar olahraga, estimasi kalori, perhitungan streak
  reminder/  WorkManager untuk notifikasi pengingat
  ui/        tema, komponen, navigasi, dan layar
```
