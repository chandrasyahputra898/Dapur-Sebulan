# Bukti tahap 4: aktivasi

Lembar ini untuk tugas 97 dan 98. Isinya bukti bahwa setiap skenario uji `T-BY` dan `T-PS` tahap 4 di PRD
bagian 6 dan 8 sudah lulus dan pernah terlihat gagal lebih dulu (PRD 11 dan 12), lalu daftar yang masih
harus dicoba pemilik di HP sungguhan.

## Cara memeriksa

1. Buka tab **Actions** di GitHub, lalu pilih run CI terakhir untuk commit `f6b1912` atau sesudahnya
   (run [51169063904](https://github.com/chandrasyahputra898/Dapur-Sebulan/actions/runs/51169063904)).
   CI memakai `--warning-mode=fail`, Kotlin `allWarningsAsErrors`, dan lint `warningsAsErrors`, jadi
   peringatan baru pun membuat CI merah. Tidak ada tes yang dilewati: kode tidak memuat `@Ignore`.
2. Buka tab **Commits**. Setiap langkah punya commit berakhiran "(merah)" berisi tes yang gagal, lalu
   commit berakhiran "(hijau)" berisi fiturnya.
3. Cocokkan dengan tabel di bawah. Kolom "Tes" menyebut berkas di `app/src/test`, `data/src/test`,
   `inti/src/test`, `alatkode/src/test`, `alatkonten/src/test`, atau `alatrilis/src/test`.

## Bagian 6: beli dan aktivasi

| Skenario | Tes | Commit merah | Commit hijau | Catatan |
| --- | --- | --- | --- | --- |
| T-BY-1 | `HakPakaiTest`, `GudangMasaGratisTest` | `b400748`, `b9ffe15` | `1eb6bda`, `076fb7a` | Mulai 1 Februari: aktif 21 Februari, habis 22 Februari. |
| T-BY-2 | `HakPakaiTest`, `GudangMasaGratisTest` | `b400748` | `1eb6bda` | Tanggal terakhir dibuka hanya maju. |
| T-BY-3 | `GudangAktivasiTest`, `BeliAktivasiLayarTest` | `d1c84cd`, `d4ff727` | `7117895`, `cb89f55` | |
| T-BY-4 | `KodeAktivasiTest`, `PesanKodeTest` | `9f09c91` | `ffdb475` | Kode berlaku dari tanggal 1 sampai akhir bulan berikutnya. |
| T-BY-5, T-BY-6 | `KodeAktivasiTest` | `bc3950f` | `9a761d6` | Ketikan kecil, tanpa tanda hubung, dan seluruh pesan yang ditempel. |
| T-BY-7 | `GudangAktivasiTest`, `PesanKodeTest` | `9f09c91`, `d1c84cd` | `ffdb475`, `7117895` | Masa gratis tidak berubah. |
| T-BY-8 | `GudangAktivasiTest`, `MigrasiPenggunaTest` | `d1c84cd` | `7117895` | Setelah pembaruan aplikasi juga dicoba di HP sungguhan (tugas 97). |
| T-BY-9 | `GudangAktivasiTest` | `d1c84cd` | `7117895` | APK tidak punya izin INTERNET sama sekali; diperiksa di setiap build. |
| T-BY-10 | `BeliLynkTest` | `a1abbbc` | `da36a70` | |
| T-BY-11, T-BY-12 | `HakPakaiTest`, `MasaGratisLayarTest` | `b9ffe15` | `076fb7a`, `007ae0a` | |
| T-BY-13 | `KodeAktivasiTest`, `PesanKodeTest`, `GudangAktivasiTest` | `9f09c91` | `ffdb475` | |
| T-BY-14 | `PeriksaKodeBocorTest`, tugas Gradle `periksaKodeBocor` | `7a4eff3` | `abb0981` | Berjalan di setiap `check`. Di komputer pemilik kode asli dicari di APK, berkas repositori, dan seluruh riwayat git; di CI (tanpa daftar kode) yang diperiksa nama berkasnya. |
| Layar 53 sampai 57 dan alur penuh | `BeliAktivasiLayarTest` | `d4ff727` | `cb89f55` | Masa gratis habis, pesan ditempel, aktif, lalu Hari Ini, Resep, dan Pengaturan terbuka. |
| BY-10, BY-12: alat dan daftar kode | `BuatKodeTest`, `UtamaTest` (alatkode), `SidikKontenTest`, `PeriksaKontenTest` | `d68528d`, `7a4eff3` | `7338080`, `abb0981` | Kode 36 bulan; kode yang masih berlaku tidak boleh hilang di rilis berikutnya. |

## Bagian 8: pasang dan pembaruan

| Skenario | Tes | Commit merah | Commit hijau | Catatan |
| --- | --- | --- | --- | --- |
| T-PS-2 | Dicoba pemilik di HP sungguhan (tugas 97) | | | Didukung `MigrasiPenggunaTest` (T-DT-1) dan T-BY-8. |
| T-PS-3 | `PeriksaPembaruanTest`, tugas Gradle `apkRilis` | `f76db21` | `f76db21` | Tes dilihat gagal sebelum fiturnya ditulis, tetapi tidak di-commit terpisah. Dicoba dengan kunci uji sekali pakai: APK bertanda tangan terpasang dan menampilkan menu di emulator. |
| T-PS-4 | `HargaLamaTest`, `HargaLamaLayarTest` | `82f4625` | `f6b1912` | |
| PS-4 | `UtamaTest` (alatrilis), tugas Gradle `periksaRilis` | `f76db21` | `f76db21` | Izin SMS, layanan aksesibilitas, dan pembaca notifikasi membuat build gagal. |

## Untuk pemilik: uji pasang 1.1 di atas 1.0 (tugas 97, T-PS-2)

Dikerjakan setelah kunci rilis dibuat (tugas 94, `docs/panduan-kunci-rilis.md`).

1. Jalankan `./gradlew :app:apkRilis`, lalu pasang `app/build/rilis/dapur-sebulan-<versi>.apk` di HP uji.
   Ini versi "1.0".
2. Pakai seperti biasa: jawab dua pertanyaan, tandai satu masakan atau bahan tidak doyan, betulkan satu
   harga bahan, simpan satu tautan resep, dan pilih satu menu.
3. Minta Claude menaikkan nomor versi (misalnya ke 1.1), lalu jalankan `./gradlew :app:apkRilis` lagi
   dengan kunci yang sama dan pasang APK baru itu di atas yang lama, tanpa menghapus aplikasi.
4. Periksa: selera keluarga, harga yang dibetulkan, simpanan, dan sisa masa gratis tetap sama.
5. Ulangi langkah 1 sampai 4 setelah aplikasi diaktifkan dengan kode: tetap aktif setelah pembaruan.

Tugas 97 selesai kalau kedua putaran (masih gratis, dan sudah aktif) tidak kehilangan data apa pun.

## Untuk pemilik: periksa tahap 4 selesai (tugas 98)

- [ ] Run CI terakhir hijau, dan tabel di atas cocok dengan commit-nya.
- [ ] Kunci rilis dibuat dan disimpan di dua tempat (tugas 94).
- [ ] APK rilis bertanda tangan kunci pemilik terpasang di HP uji (tugas 95).
- [ ] Uji pasang 1.1 di atas 1.0 lulus (tugas 97).
- [ ] Di HP sungguhan sudah dicoba: masa gratis habis, menempel pesan berisi kode, kode salah, kode lewat
      masa, tanggal HP salah, Beli membuka lynk.id, baris sisa gratis, resep terkunci, dan baris harga lama
      (bisa dicoba dengan memajukan tanggal HP).
- [ ] Tautan lynk.id dan kontak bantuan asli sudah diisi di `InfoRilis` sebelum rilis 1.0 (tugas 111).
