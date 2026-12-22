# Bukti tahap 3: fitur pendukung

Lembar ini untuk tugas 84. Isinya bukti bahwa setiap skenario uji di PRD bagian 5 dan 7 sudah lulus, dan pernah terlihat gagal lebih dulu (PRD 11 dan 12).

## Cara memeriksa

1. Buka tab **Actions** di GitHub, lalu pilih run CI [51135537641](https://github.com/chandrasyahputra898/Dapur-Sebulan/actions/runs/51135537641). Run ini menguji commit `f4e2dd5` dan hasilnya hijau, baik tes, lint, dan pemeriksaan maupun alur penuh di emulator. CI memakai `--warning-mode=fail`, Kotlin `allWarningsAsErrors`, dan lint `warningsAsErrors`, jadi peringatan baru pun membuat CI merah. Tidak ada tes yang dilewati: kode tidak memuat `@Ignore`.
2. Buka tab **Commits**. Setiap langkah punya commit berakhiran "(merah)" berisi tes yang gagal, lalu commit berakhiran "(hijau)" berisi fiturnya.
3. Cocokkan dengan tabel di bawah. Kolom "Tes" menyebut berkas di `app/src/test`, `data/src/test`, `inti/src/test`, atau `alatrilis/src/test`.

## Bagian 5: kebutuhan per fitur

| Skenario | Tes | Commit merah | Commit hijau | Catatan |
| --- | --- | --- | --- | --- |
| T-AW-1 sampai T-AW-4 | `PertanyaanAwalTest` | `0c2aabb` | `b6a7263` | |
| T-HI-13, T-HI-16 | `HariIniTest` | `e708c35` | `9d14447` | |
| T-HI-14, T-HI-17 | `UbahDanGantiTest`, `GantiPilihanTest` | `3b9d522` | `d70ab2e` | |
| T-HI-15 | `DetailMenuTest` | `fc10d05` | `15c26e0` | |
| T-BA-1 | `BahanDiRumahTest` | `64579d0` | `cf219a0` | |
| T-BA-2, T-BA-3 | `BahanTersediaTest` | `9457580` | `c3aa3a4` | |
| T-SK-1 | `SeleraKeluargaTest` | `8f0deda` | `b885a2c` | Konten uji belum punya masakan berisi udang, jadi tes memakai kecap. Diulang dengan udang setelah konten lengkap (menunggu pemilik). |
| T-SK-2 | `TidakDoyanKartuTest`, `SumberPenggunaTest` | `e477629` | `b875f59` | |
| T-SK-3, T-RS-1, T-RS-3 | `ResepTest`, `CariResepTest` | `edde271` | `6324c88` | |
| T-DB-1, T-DB-2, T-DB-3, T-DB-5 | `DaftarBelanjaTest`, `DaftarBelanjaKeadaanTest` | `fe788da` | `24c0284` | |
| T-DB-4, T-DB-6 | `DaftarBelanjaLayarTest` | `fbad795` | `0e93096` | |
| T-HG-1 sampai T-HG-3 | `HargaIbuTest`, `TampilBiayaTest` | `9573aa7` | `13235f8` | |
| T-RS-2 | `TakaranResepTest`, `DetailResepTest` | `8078384`, `d0a0bad` | `5ee3a19`, `c1cec1d` | Aturan takaran di inti dulu, lalu layarnya. |
| T-SM-1 | `TautanSimpananTest` | `4a6cf55` | `e3a0378` | |
| T-SM-2 sampai T-SM-4 | `SimpanTautanTest`, `SumberPenggunaTest` | `4d8c1c6`, `1605215` | `2948a94`, `20c758a` | Penyimpanan dulu, lalu menu bagikan Android. |
| T-PG-1, T-PG-4 | `PengingatTest`, `PengingatSoreTest` | `e9bb3ae`, `58a0306` | `5dd2e98`, `5569156` | T-PG-4 (masa gratis habis) diuji ulang setelah tahap 4. |
| T-PG-2 | `PengingatSoreTest`, `PengingatAplikasiTest` | `58a0306` | `5569156` | |
| T-PG-3 | `TawaranPengingatTest` | `628adfe` | `375e888` | |
| T-AT-1 | `PeriksaRilisTest`, `UtamaTest`, tugas Gradle `periksaRilis` | `f082a77` | `04cdabf` | Berjalan di setiap `check`. Izin tambahan seperti INTERNET membuat build gagal. |
| T-AT-2 | `HapusDataTest`, `HapusDataKeadaanTest` | `5ffcdc6` | `bc6db14` | |

## Bagian 7: data

| Skenario | Tes | Commit merah | Commit hijau | Catatan |
| --- | --- | --- | --- | --- |
| T-DT-1 | `MigrasiPenggunaTest` | `7f27197` | `0adfc5c` | |
| T-DT-2 | `KontenDihapusTest` | lihat catatan | `57bdaa8` | Lulus sejak ditulis, karena penyaringan masakan yang hilang dari konten sudah ada sebelumnya. |
| T-DT-3 | `AturanCadanganTest` | `0ef196c` | `011062d` | Dicoba di emulator dengan transport cadangan lokal (`docs/percobaan-cadangan.md`). Uji wajibnya dengan dua HP dan APK dari browser ada di tahap 5. |

## Mode gelap (GL, Sebaiknya)

| Skenario | Tes | Commit merah | Commit hijau |
| --- | --- | --- | --- |
| Warna dan kontras mode gelap | `TemaDapurTest`, `ModeGelapTest` | `b612b29` | `c44ef09` |
| Tulisan nama aplikasi di latar gelap | `ModeGelapTest` | temuan tinjauan | `f4e2dd5` |

## Yang menunggu pemilik

- Mencoba semua fitur tahap 3 di HP sendiri: Ada Bahan Apa, Selera Keluarga, Harga, Resep, Simpanan, Pengingat sore, Pengaturan, Hapus semua data, dan mode gelap.
- T-SK-1 diulang dengan udang setelah konten lengkap.
