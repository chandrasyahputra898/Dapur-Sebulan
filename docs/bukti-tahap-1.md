# Bukti tahap 1: aturan inti

Lembar ini untuk tugas 48. Isinya bukti bahwa setiap tes wajib tahap 1 lulus dan pernah terlihat gagal dulu (PRD 11 dan 12).

## Cara memeriksa

1. Buka tab **Actions** di GitHub, lalu pilih run CI [50967708210](https://github.com/chandrasyahputra898/Dapur-Sebulan/actions/runs/50967708210). Run ini untuk commit `cd026d9` dan hasilnya hijau. CI berjalan dengan `--warning-mode=fail`, Kotlin `allWarningsAsErrors`, dan lint `warningsAsErrors`, jadi peringatan baru juga membuat CI merah.
2. Buka tab **Commits**. Setiap langkah punya dua commit:
   - Commit berakhiran "(merah)" berisi tes yang gagal karena aturannya belum ada.
   - Commit berakhiran "(hijau)" berisi aturannya.
3. Cocokkan dengan tabel di bawah.

## Tes wajib PRD 4.6

| Tes | Commit merah | Commit hijau | Catatan |
| --- | --- | --- | --- |
| T-HI-A sampai T-HI-E | `42088c0` | `acca2eb` | |
| T-HI-F, T-HI-G | `07f9207` | `4be8f90` | |
| T-HI-1 | `24d4006` | `ce250ea` | Pertama terlihat merah di tugas 39, lalu diberi `@Ignore` di `a338a3c`. Tanda itu dicabut di `24d4006`. |
| T-HI-2, T-HI-3, T-HI-7 | `24d4006` | `ce250ea` | |
| T-HI-4, T-HI-6 | lihat catatan | `d1b6b12` | Lulus sejak ditulis, karena jalur SEBAGIAN sudah dibuat untuk T-HI-10. Bukti merah ada di bagian berikut. |
| T-HI-5 | `d1b6b12` | `b42a7fa` | |
| T-HI-8, T-HI-10, T-HI-11 | `8251332` | `34be72c` | |
| T-HI-9 | lihat catatan | `8251332` | Lulus sejak ditulis, karena tanpa masa jeda hasilnya sama dengan T-HI-1. Bukti merah ada di bagian berikut. |
| T-HI-12 | `05a39b4` | `a5af028` | |
| T-HI-P1 | `57a9ad9` | `cd026d9` | Gagal betulan. Lihat "Keputusan selama tahap 1". |
| T-HI-P2, P3, P4 | lihat catatan | `57a9ad9` | Lulus sejak ditulis, karena aturannya sudah benar. Bukti merah ada di bagian berikut. |

Tes buatan sendiri untuk HI-7 sampai HI-18 juga punya pasangan merah dan hijau: `05a39b4`/`a5af028`, `b3cdcb6`/`1fe6d92`, `24d4006`/`ce250ea`, `8251332`/`34be72c`, dan `768ac4c`/`cd026d9`.

## Bukti merah untuk tes yang lulus sejak ditulis

Tes ini lulus saat ditulis karena aturan yang diujinya sudah ada lebih dulu. Untuk membuktikan bahwa tes itu bisa gagal, saya menjalankannya pada kode yang salah atau belum lengkap. Semuanya dijalankan pada 22 Desember 2026.

| Tes | Cara membuat kodenya salah | Hasil |
| --- | --- | --- |
| T-HI-4, T-HI-6 | Tes yang sekarang dijalankan pada kode commit `ce250ea`, yaitu sebelum jalur SEBAGIAN ada | Keduanya gagal: `NotImplementedError: Status SEBAGIAN dan KURANG belum ada` |
| T-HI-9 | Masa jeda dibuat salah hitung satu hari (`<` diganti `<=`) | Gagal. Tes lain di `SusunPilihanTest` tetap lulus |
| T-HI-P2 | Bahan tidak doyan tidak disaring | Gagal |
| T-HI-P3 | Lauk yang sudah terpilih tidak dikecualikan | Gagal |
| T-HI-P4 | Masa jeda memakai catatan riwayat terakhir, bukan tanggal terbaru | Gagal, karena hasilnya berubah kalau urutan riwayat dibalik |

Setelah setiap percobaan, kodenya dikembalikan. Tidak ada perubahan yang masuk ke repositori.

## Keputusan selama tahap 1

- **Batas atas dibandingkan setelah dibulatkan.** Uji sifat T-HI-P1 menemukan kasus yang tidak tertangkap tes contoh. Harga dari ibu bisa bukan kelipatan Rp500. Akibatnya, batas atas asli Rp81.154 dianggap cukup untuk uang Rp81.366, padahal layar menulis Rp81.500. Sekarang HI-8 (pasangan) dan HI-17 (pelengkap) membandingkan batas atas yang sudah dibulatkan untuk tampil. Dengan begitu, angka di kartu tidak pernah melebihi uang belanja. Hasil semua skenario lampiran tidak berubah.
- **Riwayat yang hanya menyebut lauk.** Skenario T-HI-8 sampai T-HI-10 hanya menyebut lauk yang dimasak, padahal catatan riwayat selalu punya sayur. Di tes, sayurnya diisi masakan di luar konten (`S9`), supaya tidak ada sayur lampiran yang ikut dijeda.
- **Pustaka uji sifat.** Pustaka yang dipakai adalah kotest-property 6.3.0. Pustaka ini dibangun dengan Kotlin 2.2, bisa dipakai dari tes JUnit 4 yang ada, menyusutkan contoh yang gagal, dan mencetak seed supaya kegagalan bisa diulang.

## Yang perlu diputuskan pemilik

Tugas 48 selesai kalau pemilik setuju dengan bukti di atas, termasuk cara pembuktian lima tes yang lulus sejak ditulis.
