# Daftar periksa setiap rilis (tugas 119, PRD 11 dan 12)

Salin daftar ini ke bagian bawah `docs/rilis/laporan-tes.md` untuk setiap rilis, lalu centang.
Rilis hanya dibagikan kalau semua kotak tercentang, atau alasan yang tidak dicentang ditulis di
`docs/rilis/masalah-diketahui.md`.

Versi: ______  Tanggal rilis: ______  Diperiksa oleh: ______

## A. Otomatis (di komputer)

- [ ] `versionCode` naik dan `versionName` diganti di `app/build.gradle.kts`.
- [ ] Harga di lembar kerja konten diperbarui; tidak ada yang lebih dari 30 hari sebelum tanggal rilis.
- [ ] Kode aktivasi cukup 36 bulan sejak bulan rilis (`docs/petunjuk-kode-bulanan.md` bagian 3).
- [ ] `.\gradlew check` lulus.
- [ ] CI terakhir di GitHub hijau untuk commit yang dirilis (dua pekerjaan: tes dan alur penuh di emulator).
- [ ] `.\gradlew :app:apkRilis -Plembar=… -Pfoto=… -PtanggalRilis=…` lulus. Ini menjalankan sekaligus
      T-KN-1 sampai T-KN-10, T-AT-1, AT-3, AT-4, PS-4, T-BY-14, BY-6 (kontak dan tautan asli), dan
      T-PS-3 (kunci sama, nomor versi naik).
- [ ] Ukuran APK di bawah 25 MB (dicetak `check`).
- [ ] Hasil tes ditulis ke `docs/rilis/laporan-tes.md`.

## B. Manual (di HP)

- [ ] **Beli di lynk.id**: dari HP yang belum pernah dipakai uji, unduh APK dari halaman lynk.id,
      pasang, bayar, tempel kode yang diterima. Aplikasi aktif dan baris sisa gratis hilang.
- [ ] **Pasang di empat merek** (Samsung, Xiaomi, OPPO, vivo) dari Chrome dan dari WhatsApp, dengan
      Play Protect menyala (T-PS-1). Potret peringatan yang baru atau berubah untuk panduan pasang.
- [ ] **HP murah** (RAM 2 GB, Android lama): buka dingin sampai Hari Ini paling lama 3 detik
      (`docs/panduan-ukur-kinerja.md`, MT-2), ganti pilihan terasa langsung (MT-3), tidak ada macet.
- [ ] **TalkBack**: jalani alur utama (Pertanyaan Awal, Hari Ini, Detail Menu, Daftar Belanja,
      Beli dan aktivasi) dengan TalkBack menyala; semua tombol dibacakan dengan nama yang jelas
      (`docs/panduan-uji-manual-104.md` bagian 3).
- [ ] **Mode pesawat**: semua alur jalan tanpa internet (MT-5).
- [ ] **Ganti HP**: pasang di HP kedua dengan akun Google yang sama, pulihkan dari cadangan; selera,
      harga, simpanan, aktivasi, dan tanggal mulai gratis kembali (T-DT-3). Kalau tidak sempat
      menunggu cadangan 24 jam, tulis "tidak diuji" dan alasannya.
- [ ] **Memperbarui**: pasang APK baru di atas versi sebelumnya; data lama tetap ada.

## C. Sesudah dibagikan

- [ ] `app\build\rilis\rilis.properties` disalin ke `konten\rilis-sebelumnya.properties`.
- [ ] `alatkonten\build\konten\id-rilis.txt` disalin ke `konten\id-rilis.txt`.
- [ ] Keduanya di-commit dan didorong ke GitHub.
- [ ] APK rilis dan lembar kerja `.xlsx` yang dipakai disimpan di folder rahasia beserta salinan keduanya.
