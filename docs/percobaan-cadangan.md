# Percobaan cadangan dan pemulihan (tugas 82, T-DT-3)

Percobaan ini untuk tugas 82. Tujuannya memastikan Auto Backup membawa `pengguna.db` dan tidak membawa yang lain (DT-4, DT-5). Ini **bukan** uji wajib T-DT-3 dengan APK dari browser. Uji wajib itu diulang di tahap 5 dengan dua HP sungguhan dan akun Google (PRD 7.2).

## Yang dipakai

- Emulator `DapurSebulan_Uji`: Android 15 (API 35), image Google Play x86_64. Emulator ini khusus proyek ini.
- APK debug dari commit `011062d`, dengan aturan `aturan_cadangan.xml` dan `aturan_cadangan_lama.xml`.
- Transport cadangan lokal Android (`com.android.localtransport/.LocalTransport`) sebagai pengganti akun Google. Jadi yang dicoba adalah cadangan awan (bagian `cloud-backup`), bukan pindah HP langsung (`device-transfer`).

## Langkah

1. Pasang APK, buka aplikasi sekali, lalu isi `pengguna.db` dengan data uji:
   - pengaturan Rp35.000 untuk 5 orang, dengan pengingat jam 16.00;
   - masa gratis mulai 2026-12-14;
   - tidak doyan: masakan `L2` dan bahan `tongkol`;
   - harga ibu: telur Rp31.000;
   - satu simpanan;
   - aktivasi;
   - resep `L1` pernah dibuka.
2. Buka aplikasi lagi, lalu kembali ke layar utama HP. Jangan memakai `am force-stop`: aplikasi yang dihentikan paksa dilewati Auto Backup.
3. Jalankan cadangan:

   ```
   adb shell bmgr enable true
   adb shell bmgr transport com.android.localtransport/.LocalTransport
   adb shell bmgr fullbackup io.github.chandrasyahputra898.dapur
   ```

4. Hapus aplikasi, pasang lagi APK yang sama, lalu jalankan:

   ```
   adb shell bmgr restore 1 io.github.chandrasyahputra898.dapur
   ```

## Hasil

- Log cadangan hanya memuat `apps/io.github.chandrasyahputra898.dapur/db/pengguna.db`. Berkas-berkas ini tidak ikut:
  - `konten-*.db`;
  - jadwal WorkManager (`no_backup/androidx.work.workdb`);
  - `files/`.
- Setelah dipasang ulang, `pengguna.db` sudah kembali saat pemasangan, sebelum `bmgr restore` dijalankan. Isinya sama persis dengan data uji: pengaturan, masa gratis (tanggal mulai 2026-12-14), tidak doyan, harga ibu, simpanan, aktivasi, dan resep yang pernah dibuka.
- Aplikasi langsung membuka Hari Ini dengan Rp35.000 untuk 5 orang, tanpa Pertanyaan Awal. Konten disalin ulang dari APK, dan jadwal pengingat dibuat lagi.

## Diulang dengan build seperti rilis (tugas 109, 23 Desember 2026)

- APK varian `benchmark` (diperkecil R8 seperti rilis, ditandatangani kunci debug), emulator yang sama,
  dengan Pertanyaan Awal sudah dijawab.
- `bmgr backupnow` saat aplikasi dihentikan paksa: "Backup is not allowed". Sesudah aplikasi dibuka lalu
  ditinggal ke layar utama HP: berhasil, sekitar 103 KB (hanya `pengguna.db`).
- Hapus aplikasi lalu pasang lagi: log menulis "Sig + version match; taking data" saat pemasangan, dan
  aplikasi langsung membuka Hari Ini tanpa Pertanyaan Awal.
- Pembanding: `pm clear` (data dihapus tanpa pemulihan) membuka Pertanyaan Awal.
- Catatan: `bmgr wipe` pada transport lokal tidak menghapus set pemulihan yang dipakai saat pemasangan,
  jadi tidak bisa dipakai sebagai pembanding.

## Yang belum dicoba

- Pindah langsung antar-HP (`device-transfer`).
- Aturan untuk Android 11 ke bawah (`fullBackupContent`). Isinya dijaga oleh `AturanCadanganTest`.
- Cadangan ke akun Google sungguhan. Menurut dokumentasi Android, cadangan ini berjalan paling cepat sekali sehari, saat HP diam dan memakai Wi-Fi.

Ketiganya termasuk T-DT-3 tahap 5: dua HP, APK dari browser, dan akun Google ibu.
