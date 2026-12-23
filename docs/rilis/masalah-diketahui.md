# Masalah yang diketahui (tugas 119)

Perbarui daftar ini setiap rilis. Hapus yang sudah selesai dan sebutkan versi yang menyelesaikannya.

## Menghalangi rilis 1.0 (harus selesai dulu)

| Masalah | Yang perlu dilakukan | Tugas |
|---|---|---|
| Konten asli belum masuk: 45 lauk, 25 sayur, dan 20 pelengkap beserta fotonya | Pemilik menyediakan foto sendiri, lalu memasukkan resep lewat lembar kerja (`docs/petunjuk-menambah-resep.md`) | 99, 100 |
| 10 masalah label alergen di draf 100 masakan | Betulkan kolom `alergen` di lembar kerja; `periksaKonten` (T-KN-7) menunjukkan barisnya | 99, 100 |
| Harga acuan Jabodetabek belum diisi | Isi dari sumber resmi, paling lama 30 hari sebelum rilis (T-KN-10) | 101 |
| Kontak bantuan masih alamat contoh, tautan beli masih halaman depan lynk.id | Isi `InfoRilis.kt`; `apkRilis` menolak selama masih contoh (BY-6) | 25, 111, 115 |
| Kunci rilis belum dibuat | `docs/panduan-kunci-rilis.md` | 94 |

## Tidak menghalangi, tetapi perlu diketahui

| Masalah | Dampak | Penanganan |
|---|---|---|
| Macrobenchmark `:ukurkinerja` gagal di emulator ("No RT frame slice … reportFullyDrawn") | Angka buka dingin tidak bisa diambil dengan Macrobenchmark di emulator | Pakai `skrip/ukur-buka-dingin.ps1`, atau jalankan Macrobenchmark di HP sungguhan (`docs/panduan-ukur-kinerja.md`) |
| Waktu pilihan pertama (MT-3) di HP 2 GB belum diukur | Di emulator 200–290 ms untuk panggilan pertama (batas 500 ms); HP lambat bisa mendekati batas | Ukur di HP murah (tugas 108/110). Kalau lewat batas, tambahkan Baseline Profile |
| Tes Robolectric sesekali gagal karena waktu habis | CI merah tanpa ada yang rusak | Jalankan ulang yang gagal (`gh run rerun --failed`). Kalau tes yang sama gagal dua kali berturut-turut, selidiki. `CalledFromWrongThreadException` sudah diperbaiki 23 Des 2026: tes layar memakai `aturanCompose()` di `BantuTes.kt` |
| Bagian layar yang dimuat belakangan bisa mendorong tombol di bawahnya | Tes yang menggulir lalu mengetuk sebelum layar selesai dimuat bisa meleset (contoh: tombol Hapus semua data di bawah bagian pengingat) | Tunggu bagian terakhir yang dimuat tampil sebelum menggulir, seperti `HapusDataTest` menunggu baris Jam pengingat |
| Auto Backup tidak berjalan untuk aplikasi yang dihentikan paksa, dan paling cepat sekali sehari saat HP diam, mengisi daya, dan memakai Wi-Fi | Data ibu yang baru saja pindah HP bisa belum ikut | Jangan menjanjikan data selalu pindah (DT-5). Uji sungguhan di tugas 109 |
| Huruf dan lebar teks berbeda sedikit antara Windows dan Linux | Tes MT-6 bisa lulus di komputer tetapi gagal di CI | Biarkan CI menjadi penentu; teks berdampingan memakai FlowRow supaya bisa turun baris |
| Tombol utama merah logo #D94A1E dengan teks putih | Lulus kontras teks besar; Accessibility Scanner mungkin tetap memberi saran | Keputusan pemilik: warna logo tetap. Abaikan saran untuk tombol itu saja |
