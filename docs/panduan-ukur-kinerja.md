# Panduan ukur kinerja (tugas 102: MT-2, MT-3, MT-4)

Tiga ukuran kinerja Dapur Sebulan dan siapa yang menjalankannya:

| Ukuran | Batas | Cara | Jalan otomatis? |
|---|---|---|---|
| MT-4 ukuran APK | di bawah 25 MB | tugas Gradle `periksaUkuranApk` | Ya, di setiap `check` dan CI |
| MT-3 menyusun pilihan, 90 resep | paling lama 500 ms | `KecepatanSusunPilihanTest` (JVM) dan `KecepatanPilihanTest` (HP) | JVM di setiap `check`; HP di emulator CI |
| MT-2 pembukaan dingin | nilai tengah paling lama 3 detik | Macrobenchmark `:ukurkinerja`, atau skrip `skrip/ukur-buka-dingin.ps1` | Tidak: dijalankan pemilik di HP RAM 2 GB |

Konten 90 resep untuk MT-3 adalah konten buatan (45 lauk, 25 sayur, 20 pelengkap dari 40 bahan) di
`inti/src/testFixtures`, karena resep dan foto asli belum masuk (tugas 99 sampai 101). Setelah konten
asli masuk, ukuran MT-2 sebaiknya diulang.

Pembukaan dingin diukur sampai isi layar pertama siap: kartu Hari Ini, menu yang sudah dipilih,
Gratis Habis, atau Pertanyaan Awal. Aplikasi melaporkannya ke Android (laporan *Fully drawn*).

## Hasil di emulator (bukan HP sungguhan)

Diukur 23 Desember 2026 di emulator `DapurSebulan_Uji` (x86_64, di komputer pengembang):

- MT-3, build debug: panggilan pertama 200 sampai 290 ms, nilai tengah sekitar 31 ms.
- MT-2, build benchmark (sama dengan rilis): sampai Hari Ini, nilai tengah 930 ms dari 5 kali buka.
- MT-4: APK rilis sekitar 2,3 MB.

HP RAM 2 GB jauh lebih lambat dari emulator ini, terutama panggilan pertama MT-3. Karena itu ukuran
di HP sungguhan tetap wajib.

## Hasil di HP pemilik (bukan HP RAM 2 GB)

Diukur 23 Desember 2026 di HP pemilik: Xiaomi 2409BRN2CY, Android 16, RAM 8 GB, lewat kabel USB.

- MT-2 dengan `skrip/ukur-buka-dingin.ps1`, APK varian `benchmark` (diperkecil R8 seperti rilis),
  10 kali sampai Hari Ini tampil: 682–844 ms, nilai tengah **745 ms** (batas 3000 ms).
- APK debug yang belum dioptimalkan, pembukaan pertama sesudah dipasang: 3,3 detik. Angka APK debug
  tidak dipakai untuk MT-2.
- MT-3 di HP belum bisa dijalankan dari komputer: HP Xiaomi meminta persetujuan di layar HP untuk
  memasang APK tes (`INSTALL_FAILED_USER_RESTRICTED`). Pemilik bisa menyetujuinya di HP saat menjalankan
  langkah 1 di bawah.

HP RAM 2 GB tetap perlu diukur karena jauh lebih lambat dari HP ini.

## Yang dikerjakan pemilik di HP RAM 2 GB

Siapkan HP: aktifkan **Opsi pengembang** dan **Debugging USB**, sambungkan ke komputer, lalu lihat
serialnya:

```powershell
adb devices
```

Semua perintah di bawah memakai `ANDROID_SERIAL` supaya hanya HP itu yang dipakai. Ganti
`SERIAL_HP` dengan serial dari `adb devices`.

### 1. MT-3: menyusun pilihan di HP

```powershell
$env:ANDROID_SERIAL = "SERIAL_HP"; .\gradlew :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=io.github.chandrasyahputra898.dapur.KecepatanPilihanTest"
```

Lulus kalau tesnya hijau. Angkanya tercatat di logcat dengan tanda `DapurKinerja`:

```powershell
adb -s SERIAL_HP logcat -d -s DapurKinerja
```

Perintah di atas juga memasang build debug di HP. Pasang lagi APK yang biasa dipakai setelahnya.

### 2. MT-2: pembukaan dingin dengan Macrobenchmark

```powershell
$env:ANDROID_SERIAL = "SERIAL_HP"; .\gradlew :ukurkinerja:connectedBenchmarkAndroidTest
```

Tes membuka aplikasi 10 kali dari keadaan mati. Kalau Pertanyaan Awal masih tampil, tes menjawabnya
sekali dengan pilihan bawaan, supaya yang diukur adalah pembukaan sehari-hari ke Hari Ini. Lihat
`timeToFullDisplayMs` bagian `median` di hasilnya
(`ukurkinerja/build/outputs/connected_android_test_additional_output/`). Lulus kalau median paling
lama 3.000 ms.

### 3. MT-2 cara cadangan, tanpa Macrobenchmark

Macrobenchmark kadang gagal membaca jejak di sebagian HP atau emulator (pesan *No RT frame slice*).
Kalau itu terjadi, pasang APK benchmark lalu jalankan skrip:

```powershell
.\gradlew :app:assembleBenchmark
```

```powershell
adb -s SERIAL_HP install -r app\build\outputs\apk\benchmark\app-benchmark.apk
```

```powershell
.\skrip\ukur-buka-dingin.ps1 -Serial SERIAL_HP
```

Buka aplikasi sekali dan jawab Pertanyaan Awal sebelum menjalankan skrip. Skrip membuka aplikasi
10 kali, mencetak waktu tiap pembukaan dan nilai tengahnya, lalu menulis `MT-2 lulus.` atau
`MT-2 GAGAL.`

APK benchmark ditandatangani kunci debug. Jangan dibagikan ke pembeli, dan hapus dari HP setelah
selesai mengukur, sebelum memasang APK rilis.

## Catat hasilnya

Tulis di lembar Tugas, baris tugas 102: merek dan tipe HP, versi Android, RAM, nilai tengah MT-2,
dan angka MT-3 (pertama, nilai tengah, paling lama).
