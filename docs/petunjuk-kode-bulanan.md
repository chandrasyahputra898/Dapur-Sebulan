# Petunjuk kode aktivasi bulanan (tugas 114: BY-8, BY-12, BY-13)

Setiap bulan punya satu kode aktivasi. Pembeli menerima kode bulan berjalan dari lynk.id setelah
membayar, lalu menempelnya di **Beli dan aktivasi**. Aplikasi hanya menyimpan *sidik* kode (hash),
bukan kodenya, jadi kode asli tidak pernah ada di APK atau di repositori.

## Di mana daftar kodenya

- Daftar kode asli 36 bulan (Desember 2026 sampai November 2029):
  `C:\Users\<pengguna>\DapurSebulan-rahasia\kode-aktivasi\kode-aktivasi-2026-12-2029-11.csv`
  Kolomnya `bulan,kode,berlaku_dari,berlaku_sampai`. **Rahasia.** Jangan dikirim ke siapa pun selain
  pembeli, jangan ditaruh di repositori, dan jangan dibagikan di grup.
- Sidiknya (boleh publik) ada di repositori: `konten/sidik-kode.csv`. Sidik ini ikut dibangun ke
  dalam aplikasi.
- Simpan salinan kedua folder `DapurSebulan-rahasia` di tempat lain (misalnya flashdisk yang disimpan
  di rumah), bersama kunci rilis. Kalau folder ini hilang, kode bulan-bulan berikutnya tidak bisa
  diketahui lagi dan harus dibuat ulang lewat rilis baru.

Kode sebuah bulan berlaku dari tanggal 1 bulan itu sampai akhir bulan berikutnya. Jadi pembeli yang
membayar tanggal 31 masih punya waktu sebulan lebih untuk menempelkan kodenya.

## 1. Setiap tanggal 1: ganti kode di lynk.id

1. Buka berkas kode di atas dengan Excel atau Notepad.
2. Cari baris bulan ini, misalnya `2027-03`, lalu salin isi kolom `kode` (bentuknya `XXXX-XXXX-XXXX`).
3. Buka produk Dapur Sebulan di lynk.id, bagian pesan atau berkas yang dikirim setelah pembayaran.
4. Ganti kode bulan lalu dengan kode bulan ini, lalu simpan.
5. Coba sekali: tempel kode itu di aplikasi pada HP uji (atau periksa ulang hurufnya satu per satu).

Kalau lupa mengganti pada tanggal 1, pembeli tetap bisa memakai kode bulan lalu sampai akhir bulan
ini, karena masa berlakunya dua bulan. Tetap ganti secepatnya.

## 2. Pembeli ganti HP (BY-13)

1. Minta pembeli mengirim bukti beli (tangkapan layar pembayaran atau email dari lynk.id).
2. Cocokkan dengan daftar penjualan di lynk.id.
3. Kirim **kode bulan berjalan** dari berkas kode, bukan kode bulan saat ia dulu membeli (kode lama
   mungkin sudah tidak berlaku).
4. Pembeli memasang aplikasi di HP baru, membuka **Beli dan aktivasi**, lalu menempel kode itu.

## 3. Sebelum setiap rilis: pastikan kodenya cukup 36 bulan

Pemeriksaan rilis (T-KN-1) menolak membangun APK kalau sidik kode tidak mencakup 36 bulan sejak
bulan rilis. Daftar sekarang cukup untuk rilis paling lambat Desember 2026. Untuk rilis sesudahnya,
tambah bulannya dulu:

```powershell
.\gradlew :alatkode:run --args="--mulai 2026-12 --bulan 48 --kode C:/Users/<pengguna>/DapurSebulan-rahasia/kode-aktivasi"
```

- `--mulai` tetap bulan pertama daftar (2026-12); `--bulan` adalah jumlah bulan sampai bulan terakhir
  yang dibutuhkan. Bulan yang sudah ada **tidak** dibuat ulang, jadi kode lama tetap sama.
- Alat menulis berkas kode baru untuk bulan-bulan tambahan saja, misalnya
  `kode-aktivasi-2029-12-2030-11.csv`, di folder rahasia. Berkas lama tidak diubah.
- Alat juga menambah sidiknya di `konten/sidik-kode.csv`. Simpan perubahan berkas itu ke repositori
  (commit), lalu bangun APK rilis seperti biasa.
- Alat menolak menulis kode ke folder yang tidak diabaikan git, supaya kode tidak ikut ke repositori.

Kode bulan baru hanya bisa dipakai di aplikasi yang sudah memuat sidiknya. Karena itu bulan-bulan
tambahan harus dibuat **sebelum** rilis, bukan sesudahnya.

## Daftar periksa bulanan

- [ ] Tanggal 1: kode bulan ini sudah dipasang di lynk.id.
- [ ] Salinan kedua folder rahasia masih ada dan bisa dibuka.
- [ ] Sisa bulan di daftar kode lebih dari 6 bulan; kalau tidak, rencanakan rilis dengan bulan
      tambahan.
