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

### Uji di HP pemilik (23 Desember 2026)

Xiaomi 2409BRN2CY, Android 16, RAM 8 GB, lewat kabel USB. APK debug lalu APK `benchmark` (diperkecil
R8 seperti rilis) dipasang sebagai pembaruan; data pemilik tetap ada.

| Pemeriksaan | Hasil |
|---|---|
| Semua layar dibuka: Hari Ini, Detail Menu, Ubah uang, Ada bahan apa, Resep dan cari, Detail Resep, Simpanan, Pengaturan, Selera keluarga, Harga bahan, Beli dan aktivasi, Kebijakan privasi, konfirmasi Hapus semua data | tidak ada crash atau ANR, di APK debug maupun APK diperkecil R8 |
| Area sentuh dan nama TalkBack dari layar sungguhan (uiautomator) | semua elemen yang bisa diketuk ≥ 48dp dan bernama; temuan hanya elemen yang terpotong tepi layar saat digulir |
| Mode pesawat (MT-5): buka, Detail Menu, cari resep, masukkan kode salah | semua jalan; kode salah ditolak dengan pesan "Kodenya belum cocok" tanpa internet |
| Proses aplikasi dimatikan sistem (MT-10): ketik kode, ke layar utama HP, `am kill`, buka lagi | layar Beli dan aktivasi dan isian kode kembali, dengan proses baru |
| Buka dingin (MT-2), 10 kali | nilai tengah 745 ms |
| Temuan | dua masakan bernama "Tempe orek" di daftar Resep (data uji); diperbaiki: alat konten kini menolak nama masakan atau bahan yang sama, data uji L2 menjadi "Tempe orek kecap" (commit 00bf2bd..fc92e1f) |

Tidak diuji di HP ini: TalkBack yang dinyalakan, Accessibility Scanner, dan huruf 200% (mengubah
setelan HP pemilik); MT-3 di HP (butuh persetujuan pemasangan APK tes di layar HP).

### Uji manual untuk rilis

Belum dijalankan untuk rilis; lihat `docs/rilis/daftar-periksa-rilis.md` bagian B dan tugas 104–110
di lembar Tugas.
