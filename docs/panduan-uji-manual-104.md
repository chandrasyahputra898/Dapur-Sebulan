# Uji manual tugas 104: mode pesawat, Accessibility Scanner, dan TalkBack

## Yang sudah diperiksa otomatis

| Kebutuhan | Pemeriksaan otomatis | Di mana |
|---|---|---|
| MT-5 tanpa internet | APK rilis tidak punya izin INTERNET, jadi aplikasi memang tidak bisa memakai jaringan | `:app:periksaRilis` (T-AT-1), setiap `check` |
| MT-7 teks minimal 16sp, langkah 20sp | semua gaya teks tema, dan setiap teks yang tampil di semua layar | `TemaDapurTest`, `AksesibilitasSemuaLayarTest` |
| MT-7 area sentuh minimal 48dp | setiap yang bisa diketuk di semua layar | `AksesibilitasSemuaLayarTest` |
| MT-7 kontras teks isi minimal 4,5:1 | setiap pasangan warna teks dan latar, terang dan gelap; tombol tetap merah logo #D94A1E sesuai keputusan pemilik | `TemaDapurTest` |
| MT-8 TalkBack | setiap tombol, centang, dan kolom isian di semua layar punya nama yang dibacakan | `AksesibilitasSemuaLayarTest` |
| MT-6 huruf 200% | tidak ada tulisan terpotong di layar 320dp | `TampilanBesarTest` |

"Semua layar" di tes: Pertanyaan Awal, Hari Ini, Detail Menu, Daftar Belanja, Menu Sudah Dipilih,
Ada Bahan Apa, Ubah uang, Resep, Detail Resep, Simpanan, Pengaturan, Selera Keluarga, Harga Bahan,
Beli dan aktivasi, kode salah, Hapus semua data, Kebijakan privasi, baris harga lama, Simpan resep
dari menu bagikan, dan Gratis Habis.

Tes otomatis tidak bisa mendengar TalkBack atau melihat warna di layar HP sungguhan. Tiga
pemeriksaan di bawah tetap dilakukan pemilik di HP.

## 1. Mode pesawat (MT-5)

1. Nyalakan mode pesawat dan matikan Wi-Fi.
2. Pasang APK rilis baru (hapus dulu versi lama kalau ada), lalu buka.
3. Jalani semua alur: Pertanyaan Awal, Hari Ini, Ganti pilihan, Ada bahan apa, Detail Menu, Masak
   ini, centang Daftar Belanja, Kirim daftar (pilih aplikasi apa saja, cukup sampai layar kirim),
   Resep dan cari, Simpanan, Selera keluarga, Harga bahan, Pengingat, dan masukkan kode aktivasi.
4. Catat setiap layar yang menunggu lama, kosong, atau menampilkan pesan salah.

Lulus kalau semua alur jalan. Yang boleh tidak jalan hanya membuka tautan (lynk.id, tautan resep di
Simpanan), karena itu dibuka di peramban.

## 2. Accessibility Scanner (MT-7)

1. Pasang **Accessibility Scanner** dari Google Play dan nyalakan di Setelan > Aksesibilitas.
2. Buka setiap layar di daftar di atas, ketuk tombol Scanner, lalu pilih **Snapshot**.
3. Catat setiap saran per layar. Saran kontras pada tombol merah logo #D94A1E boleh diabaikan
   (keputusan pemilik). Saran lain dicatat untuk diperbaiki.

## 3. TalkBack (MT-8)

1. Nyalakan TalkBack di Setelan > Aksesibilitas.
2. Di setiap layar, geser ke kanan satu per satu dari atas sampai bawah.
3. Lulus kalau setiap tombol, gambar bermakna (logo, foto masakan), centang, dan kolom isian
   dibacakan dengan nama yang jelas, dan urutannya masuk akal.
4. Catat yang dibacakan "Tombol" saja, "Tanpa label", atau dilewati.

## Catat hasilnya

Tulis di lembar Tugas, baris tugas 104: merek dan tipe HP, versi Android, lalu temuan per layar.
Kalau tidak ada temuan, tulis "tidak ada temuan".
