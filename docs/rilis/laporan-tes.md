# Laporan tes (tugas 119, PRD 11)

Setiap rilis menambah satu bagian di atas bagian sebelumnya: versi, commit, hasil tes otomatis, dan
daftar periksa manual (`docs/rilis/daftar-periksa-rilis.md`) yang sudah dicentang. Rilis 1.0 belum
dibangun; bagian pertama di bawah adalah hasil terakhir sebelum rilis, sebagai pembanding.

Cara mengumpulkan angka tes setelah `.\gradlew check`: buka laporan HTML setiap modul di
`<modul>\build\reports\tests\` atau jumlahkan `tests` dan `failures` di
`<modul>\build\test-results\`.

## Sebelum rilis: commit 88a236a, 23 Desember 2026

Belum dirilis (konten asli, foto, harga, kontak bantuan, dan halaman lynk.id belum ada).

### Tes otomatis

| Bagian | Tes | Gagal | Di mana |
|---|---:|---:|---|
| `:inti` aturan hitung (Hari Ini, belanja, gratis, kode) | 148 | 0 | JVM, Windows dan CI Linux |
| `:data` basis data dan migrasi | 44 | 0 | Robolectric |
| `:app` layar dan alur (Robolectric) | 169 | 0 | Robolectric, grafik asli |
| `:alatkonten` pemeriksaan konten T-KN-1 sampai T-KN-10 | 41 | 0 | JVM |
| `:alatkode` pembuat kode aktivasi | 9 | 0 | JVM |
| `:alatrilis` izin, pustaka, kode bocor, BY-6, T-PS-3 | 27 | 0 | JVM |
| `:app` alur penuh dan MT-3 di emulator | 2 | 0 | CI, emulator Android 14 |
| **Jumlah** | **440** | **0** | |

Pemeriksaan build (`.\gradlew check`): APK rilis lulus T-AT-1, AT-3, AT-4, dan PS-4; ukuran
2,28 MB (batas 25 MB); T-BY-14 lulus (36 kode asli tidak ada di APK, berkas, maupun riwayat git);
konten data uji lulus T-KN-1 sampai T-KN-8. CI GitHub run 51187618899 (commit 215dc2d) hijau di
kedua pekerjaan.

### Kebutuhan mutu yang diperiksa otomatis

| Kebutuhan | Hasil | Tes |
|---|---|---|
| MT-3 pilihan tersusun ≤ 500 ms | median sekitar 31 ms, panggilan pertama 200–290 ms di emulator | `KecepatanPilihanTest` (CI), `KecepatanSusunPilihanTest` |
| MT-2 buka dingin ≤ 3 detik | sekitar 0,93 detik sampai Hari Ini di emulator | `skrip/ukur-buka-dingin.ps1`, `docs/panduan-ukur-kinerja.md` |
| MT-5 tanpa internet | tanpa izin INTERNET | `periksaRilis` (T-AT-1) |
| MT-6 huruf 200% | tidak ada teks terpotong di 20 layar, lebar 320dp | `TampilanBesarTest` |
| MT-7 ukuran dan kontras | teks ≥ 16sp, sentuh ≥ 48dp, kontras ≥ 4,5:1 terang dan gelap | `AksesibilitasSemuaLayarTest`, `TemaDapurTest` |
| MT-8 TalkBack | semua tombol, centang, dan kolom punya nama | `AksesibilitasSemuaLayarTest` |
| MT-10 data tidak hilang | putar layar dan ditutup sistem di 7 layar isian | `DataTidakHilangTest` |
| DT-4, DT-5 cadangan | hanya `pengguna.db` dicadangkan | `AturanCadanganTest`; percobaan emulator di `docs/percobaan-cadangan.md` |

### Uji manual

Belum dijalankan untuk rilis; lihat `docs/rilis/daftar-periksa-rilis.md` bagian B dan tugas 104–110
di lembar Tugas.
