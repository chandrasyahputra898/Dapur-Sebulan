# Dapur Sebulan

Aplikasi Android yang tiap sore memberi tiga pilihan masak untuk besok, sesuai uang belanja dan jumlah anggota keluarga. Bekerja tanpa internet.

## Susunan proyek

| Modul | Isi |
| --- | --- |
| `:inti` | Aturan hitung murni Kotlin/JVM, tanpa Android (PRD 9, AT-3) |
| `:data` | Basis data `konten.db` dan `pengguna.db` (PRD 7) |
| `:app` | Tampilan Jetpack Compose, satu Activity |
| `:alatkonten` | Lembar kerja `.xlsx` menjadi `konten.db`, dengan pemeriksaan PRD 8 (hanya di komputer) |
| `:alatkode` | Pembuat kode aktivasi bulanan dan sidiknya (hanya di komputer) |
| `:alatrilis` | Pemeriksaan APK rilis: izin, pustaka, kode bocor, isian rilis, dan kunci (hanya di komputer) |
| `:ukurkinerja` | Macrobenchmark buka dingin (MT-2) |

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

Petunjuk lengkap dari komputer kosong sampai APK rilis: [docs/petunjuk-membangun.md](docs/petunjuk-membangun.md).

## Petunjuk untuk pemilik

| Dokumen | Isi |
| --- | --- |
| [petunjuk-membangun.md](docs/petunjuk-membangun.md) | Memasang alat, membangun, APK rilis, pustaka dan lisensinya |
| [petunjuk-menambah-resep.md](docs/petunjuk-menambah-resep.md) | Menambah resep dan harga lewat lembar kerja, tanpa mengubah kode |
| [petunjuk-kode-bulanan.md](docs/petunjuk-kode-bulanan.md) | Mengganti kode aktivasi setiap bulan dan melayani pembeli yang ganti HP |
| [panduan-kunci-rilis.md](docs/panduan-kunci-rilis.md) | Membuat dan menyimpan kunci penanda tangan |
| [rilis/daftar-periksa-rilis.md](docs/rilis/daftar-periksa-rilis.md) | Daftar periksa otomatis dan manual setiap rilis |
| [rilis/laporan-tes.md](docs/rilis/laporan-tes.md) | Hasil tes per rilis |
| [rilis/masalah-diketahui.md](docs/rilis/masalah-diketahui.md) | Masalah yang diketahui |
| [panduan-ukur-kinerja.md](docs/panduan-ukur-kinerja.md) | Mengukur buka dingin di HP |
| [panduan-uji-manual-104.md](docs/panduan-uji-manual-104.md) | Mode pesawat, Accessibility Scanner, dan TalkBack |
| [panduan-pasang/](docs/panduan-pasang/draf-panduan-pasang.md) | Draf panduan pasang untuk empat merek HP |

## Rahasia

Repositori ini publik. Daftar kode aktivasi, kunci penanda tangan (`*.jks`, `*.keystore`), dan sandinya tidak boleh pernah di-commit. Lihat `.gitignore`.
