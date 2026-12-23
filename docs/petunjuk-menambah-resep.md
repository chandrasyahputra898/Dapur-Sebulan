# Petunjuk menambah atau mengubah resep dan harga tanpa mengubah kode (tugas 118)

Semua resep, bahan, dan harga ada di **lembar kerja konten** (Google Sheets). Aplikasi tidak membaca
lembar kerja itu langsung. Saat APK dibangun, alat konten (`:alatkonten`) membaca berkas `.xlsx`-nya,
memeriksa isinya (PRD 8, T-KN-1 sampai T-KN-10), lalu menulis `konten.db` yang ikut masuk APK.
Kalau ada yang salah, build berhenti dan menyebut **tab dan nomor baris** yang harus dibetulkan.

Contoh bentuk setiap tab ada di `konten/data-uji.xlsx` (data uji, bukan konten asli).

## Aturan paling penting: id tidak boleh diubah atau dipakai ulang

- Setiap masakan dan bahan punya `id` (misalnya `L001`, `tongkol`). HP ibu menyimpan id ini untuk
  simpanan, "tidak doyan", harga dari ibu, dan riwayat masak.
- **Jangan pernah mengganti id** masakan atau bahan yang sudah pernah dirilis, walaupun namanya
  diganti. Ganti kolom `nama` saja.
- **Jangan menghapus** baris masakan atau bahan yang sudah dirilis. Pemeriksaan T-KN-1 membandingkan
  dengan id rilis sebelumnya (`konten/id-rilis.txt`) dan menolak build kalau ada yang hilang.
- **Jangan memakai ulang** id lama untuk masakan lain. Masakan baru selalu mendapat id baru: lauk
  `L`, sayur `S`, pelengkap `P`, diikuti nomor berikutnya yang belum pernah dipakai.

## Menambah satu masakan

Isi lima tab di bawah. Kolom bertanda * wajib.

### 1. Tab `masakan`: satu baris

| Kolom | Isi | Contoh |
|---|---|---|
| id* | id baru, lihat aturan di atas | `L051` |
| nama* | nama yang tampil di aplikasi; tidak boleh sama dengan masakan lain | `Pepes tahu` |
| jenis* | `lauk`, `sayur`, atau `pelengkap` | `lauk` |
| waktu_menit* | lama memasak, angka bulat | `40` |
| pedas* | `0` tidak pedas sampai `3` sangat pedas | `1` |
| asal_daerah | boleh kosong | `Jawa Barat` |
| foto | nama berkas foto, lihat langkah 5 | `L051.webp` |
| alergen | `telur`, `kacang`, `udang`, dan/atau `susu`, dipisah koma; kosong kalau tidak ada | `telur` |
| sumber_foto | kolomnya harus ada, isinya kosong untuk foto atau gambar sendiri; untuk foto orang lain: pembuat, lisensi, dan asalnya. Tampil di Detail Resep sebagai "Foto: …" | `Gunawan Kartapranata, CC BY-SA 4.0, Wikimedia Commons` |

### 2. Tab `langkah`: minimal 2 baris

| masakan_id | urutan | teks |
|---|---|---|
| `L051` | `1` | `Haluskan tahu, campur dengan telur dan bumbu.` |
| `L051` | `2` | `Bungkus dengan daun pisang, kukus 30 menit.` |

Urutan 1, 2, 3, dan seterusnya; nomor urutan tidak boleh dobel untuk masakan yang sama. Tulis dengan
kata-kata sendiri, jangan menyalin dari situs atau buku resep.

### 3. Tab `bahan`: hanya kalau bahannya belum ada

Cari dulu di tab `bahan`; kalau bahannya sudah ada, pakai id-nya. Kalau belum:

| Kolom | Isi | Contoh |
|---|---|---|
| id* | huruf kecil dan garis bawah, tanpa spasi | `daun_pisang` |
| nama* | nama di daftar belanja; tidak boleh sama dengan bahan lain | `Daun pisang` |
| kelompok* | kelompok di daftar belanja dan Ada Bahan Apa | `Sayur` |
| satuan_dasar* | `gram`, `ml`, atau `butir` | `gram` |
| satuan_pasar* | cara beli di pasar, tanpa angka 1 di depan. Boleh pecahan: `1/4 kg`, `1/8 kg`, `1/2 ons` | `ikat` |
| isi_per_satuan* | berapa satuan dasar dalam satu satuan pasar, lebih dari 0 | `100` |
| bumbu_dapur | centang kalau biasanya sudah ada di dapur (garam, gula, minyak); bumbu dapur tidak perlu harga | |
| alergen | `telur`, `kacang`, `udang`, atau `susu` kalau bahan ini mengandungnya | |

### 4. Tab `masakan_bahan`: satu baris per bahan

| masakan_id | bahan_id | jumlah | pengganti |
|---|---|---|---|
| `L051` | `tahu` | `300` | |
| `L051` | `telur` | `2` | |
| `L051` | `daun_pisang` | `100` | `aluminium foil` |

`jumlah` dalam satuan dasar bahan itu, untuk **4 orang**, lebih dari 0. `pengganti` boleh kosong.

Kalau masakan memakai bahan beralergen (di contoh: telur), kolom `alergen` di tab `masakan` wajib
menyebutnya. Pemeriksaan T-KN-7 menolak build kalau lupa.

### 5. Foto

- Format **WebP**, paling besar **80 KB**, sisi terpanjang paling besar **800 piksel** (T-KN-6).
- Nama berkas sama dengan kolom `foto`, misalnya `L051.webp`, disimpan di folder foto konten.
- Pakai foto sendiri atau foto yang boleh dipakai untuk dijual. Jangan mengambil foto dari Cookpad
  atau situs lain.
- Foto dari Wikimedia Commons boleh dipakai kalau lisensinya CC0, domain publik, CC BY, atau CC BY-SA.
  Tulis pembuat, lisensi, dan asalnya di kolom `sumber_foto`. Lisensi NC (bukan untuk dijual) dan ND
  (tidak boleh diubah) tidak boleh dipakai; pemeriksaan konten menolak kolom `sumber_foto` yang tidak
  menyebut lisensi yang boleh dijual.
- Untuk mengubah foto ke WebP dan mengecilkannya, pakai aplikasi pengolah gambar apa saja yang bisa
  menyimpan WebP (misalnya Squoosh di peramban): atur lebar 800 piksel dan kualitas sekitar 70.

## Mengubah harga

Setiap bahan yang bukan bumbu dapur wajib punya harga, di **salah satu** tab ini (tidak boleh di
keduanya):

- `harga_awal`: harga per satuan pasar. `bawah` dan `atas` dalam rupiah (bawah tidak boleh lebih
  besar dari atas), `sumber`, dan `tanggal` (format `2027-03-01`).
- `harga_kg`: harga per kilogram dari data pasar. `terendah_per_kg`, `tertinggi_per_kg`,
  `gram_per_satuan` (berat satu satuan pasar), `sumber`, dan `tanggal`.

Saat membangun APK rilis, tanggal harga tidak boleh lebih dari **30 hari** sebelum tanggal rilis
(T-KN-10). Perbarui `tanggal` setiap kali harga dicek ulang.

Selain itu, dengan uang Rp30.000 untuk 4 orang harus ada minimal 10 lauk yang cukup (T-KN-8). Kalau
harga naik dan pemeriksaan ini gagal, tambah lauk murah atau periksa takaran.

## Memeriksa tanpa membangun APK

1. Di Google Sheets: **File > Download > Microsoft Excel (.xlsx)**. Simpan di folder rahasia,
   misalnya `C:\Users\<pengguna>\DapurSebulan-rahasia\konten\konten.xlsx`.
2. Di PowerShell, di folder proyek (lihat `docs/petunjuk-membangun.md` untuk menyiapkannya):

   ```powershell
   .\gradlew :alatkonten:periksaKonten -Plembar=C:/Users/<pengguna>/DapurSebulan-rahasia/konten/konten.xlsx -Pfoto=C:/Users/<pengguna>/DapurSebulan-rahasia/konten/foto
   ```

3. Lulus kalau berakhir dengan `BUILD SUCCESSFUL`. Kalau gagal, setiap baris pesan menyebut tab,
   nomor baris di Google Sheets, kode pemeriksaan (misalnya `[T-KN-7]`), dan apa yang salah. Betulkan
   di Google Sheets, unduh ulang, lalu jalankan lagi.
4. Untuk memeriksa juga umur harga terhadap tanggal rilis, ganti `periksaKonten` dengan
   `periksaKontenRilis` dan tambahkan `-PtanggalRilis=2027-03-01`.

Konten baru sampai ke HP ibu lewat APK rilis berikutnya (`docs/petunjuk-membangun.md` langkah 6).
Tidak ada kode yang perlu diubah.

## Tugas 118 selesai kalau

Pemilik menambah satu resep percobaan mengikuti petunjuk ini (di salinan lembar kerja, supaya resep
percobaan tidak ikut dirilis), lalu `periksaKonten` lulus tanpa menyentuh kode.
