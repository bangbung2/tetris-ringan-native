# Tetris Ringan — Native Android

Game susun balok super ringan, offline, tanpa iklan dan tanpa WebView. Ditulis menggunakan Java, Android Canvas dan widget bawaan; tanpa library game eksternal.

## Fitur

- Papan 10 × 20, tujuh tetromino dengan 7-bag randomizer.
- Next piece, hold sekali per balok, ghost piece.
- Skor, level, penghitung garis/waktu dan rekor lokal.
- Kontrol sentuh: kiri, kanan, putar, turun, hard drop.
- Gestur: ketuk untuk putar, usap mendatar untuk pindah, usap atas untuk hard drop.
- Jeda otomatis saat aplikasi masuk latar belakang.
- Android 7.0 (API 24) atau lebih baru. Tidak meminta permission jaringan.

## Unduh APK

Buka tab **Releases**, pilih versi terbaru, lalu unduh **Tetris-Ringan.apk**.
Repo private membutuhkan login akun yang berhak mengaksesnya, termasuk untuk mengunduh APK.

APK memakai **kunci debug/pengujian yang tetap**, bukan kunci distribusi produksi Play Store. Ukuran file bisa berubah sesuai build. Jika kunci sama, update dapat dipasang di atas APK versi native sebelumnya. Rekor versi web lama tidak dimigrasikan.

## Build lokal

Kebutuhan: Java 11 atau 17, Android SDK platform 34. Workflow menggunakan Java 17 untuk kompatibilitas alat SDK terbaru.

```bash
export ANDROID_HOME=/path/to/android-sdk
chmod +x gradlew
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.
Jangan commit `local.properties`, keystore atau token.

## Uji aturan permainan

```bash
bash tests/run.sh
```

Menguji awal permainan, gerakan, tabrakan, hold, pause, empat baris, skor dan 100 simulasi permainan. Ini bukan uji tampilan pada HP fisik. Layar hitam versi WebView sebelumnya menjadi alasan penulisan ulang native; hasil pada HP pengguna masih perlu dikonfirmasi.

## Build otomatis & Release

Workflow `.github/workflows/android.yml`:

- Push ke `main` atau **Run workflow**: uji, build, verifikasi tanda tangan, unggah artifact `tetris-ringan-apk`.
- Push tag `v*`: langkah yang sama, dilanjutkan publikasi **GitHub Release** berisi APK dan checksum SHA-256.
- Secret `ANDROID_DEBUG_KEYSTORE_BASE64` menyimpan keystore pengujian agar tanda tangan antar-build tetap sama. Keystore tidak ada di repo.

Untuk versi berikutnya:

1. Naikkan `versionCode` dan `versionName` di `app/build.gradle` dan sesuaikan judul versi di `MainActivity.java`.
2. Commit dan push perubahan.
3. Buat tag yang sesuai versi, misalnya:

```bash
git tag v1.4.2
git push origin v1.4.2
```

Jangan memakai ulang tag versi yang sudah terbit.

## Kompatibilitas tools Termux pengguna

Workflow mendukung `workflow_dispatch` (menu build manual), dan setiap build mengunggah satu artifact yang berisi APK. Untuk menghindari salah run saat menggunakan skrip Git Manager lama, jangan jalankan beberapa build bersamaan. Skrip Termux dan kredensial pengguna sengaja tidak dimasukkan ke repo ini.
