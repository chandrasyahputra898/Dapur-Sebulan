# Dapur Sebulan

Aplikasi Android yang tiap sore memberi tiga pilihan masak untuk besok, sesuai uang belanja dan jumlah anggota keluarga. Bekerja tanpa internet.

## Susunan proyek

| Modul | Isi |
| --- | --- |
| `:inti` | Aturan hitung murni Kotlin/JVM, tanpa Android (PRD 9, AT-3) |
| `:data` | Basis data `konten.db` dan `pengguna.db` (PRD 7) |
| `:app` | Tampilan Jetpack Compose, satu Activity |

Semua kode ditulis dalam Kotlin, termasuk skrip build (`*.gradle.kts`).

- `applicationId`: `io.github.chandrasyahputra898.dapur` (final, tidak boleh diubah)
- `minSdk` 24 (Android 7), `targetSdk` 36
- Tanpa izin `INTERNET`
- Core library desugaring untuk `java.time` di Android 7

## Membangun

Butuh JDK 17 atau lebih baru (JBR bawaan Android Studio cukup) dan Android SDK 36.

```
./gradlew test assembleDebug
```

## Rahasia

Repositori ini publik. Daftar kode aktivasi, kunci penanda tangan (`*.jks`, `*.keystore`), dan sandinya tidak boleh pernah di-commit. Lihat `.gitignore`.
