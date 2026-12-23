# Petunjuk membangun Dapur Sebulan dari komputer kosong (tugas 117, PRD 12)

Petunjuk ini untuk Windows 10/11. Ikuti dari atas ke bawah di komputer (atau akun Windows) yang
belum pernah dipakai untuk proyek ini. Waktu total sekitar 1 jam, sebagian besar untuk mengunduh.

## 1. Pasang alat

| Alat | Dari mana | Catatan |
|---|---|---|
| Git for Windows | git-scm.com | Pilihan bawaan saat memasang sudah cukup. |
| Android Studio (versi stabil terbaru) | developer.android.com/studio | Sudah membawa JDK (JBR 21). Proyek butuh JDK 17 atau lebih baru. |
| Android SDK Platform 36 | Android Studio > Settings > Languages & Frameworks > Android SDK | Centang **Android 16 (API 36)** di tab SDK Platforms, dan **Android SDK Build-Tools** terbaru di tab SDK Tools. |
| GitHub CLI (pilihan) | cli.github.com | Hanya untuk menjalankan CI dari komputer. |

Gradle tidak perlu dipasang: repositori membawa Gradle Wrapper (`gradlew`) yang mengunduh Gradle
9.4.1 sendiri. Semua pustaka diunduh otomatis dari Google Maven dan Maven Central saat build pertama.

## 2. Ambil kode

```powershell
cd $HOME\AndroidStudioProjects
git clone https://github.com/chandrasyahputra898/Dapur-Sebulan.git
cd Dapur-Sebulan
```

Repositori ini memuat seluruh riwayat sejak hari pertama (`git log --reverse` menampilkan commit awal).

## 3. Beri tahu Gradle letak JDK dan SDK

Buka PowerShell di folder proyek, lalu jalankan (sesuaikan kalau Android Studio dipasang di tempat lain):

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
Set-Content local.properties "sdk.dir=$($env:LOCALAPPDATA -replace '\\','/')/Android/Sdk"
```

`local.properties` diabaikan git. Cara lain: buka folder proyek sekali di Android Studio, yang
membuat berkas itu sendiri.

## 4. Bangun dan jalankan seluruh tes

```powershell
.\gradlew check
```

Build pertama makan 10–20 menit. Lulus kalau berakhir dengan `BUILD SUCCESSFUL` dan mencetak:

- `APK rilis lulus T-AT-1, AT-3, AT-4, dan PS-4.`
- `app-release-unsigned.apk: … MB (batas 25 MB)`
- baris `T-BY-14: … Lulus.` Kalau folder rahasia (langkah 5) sudah ada, baris ini menyebut 36 kode
  asli yang dicari; tanpa folder itu hanya nama berkas daftar kode yang diperiksa, seperti di CI.

APK uji untuk dicoba di HP ada di `app\build\outputs\apk\debug\app-debug.apk` setelah
`.\gradlew assembleDebug`.

## 5. Siapkan folder rahasia (hanya untuk APK rilis)

APK rilis butuh tiga hal yang **tidak** ada di repositori publik. Salin dari salinan kedua (flashdisk
atau tempat simpan lain, lihat tugas 112) ke `C:\Users\<pengguna>\DapurSebulan-rahasia\`:

- `dapur-sebulan-rilis.jks` dan `keystore.properties`: kunci rilis dan sandinya
  (`docs/panduan-kunci-rilis.md`). **Selalu kunci yang sama**; dengan kunci lain, APK baru tidak bisa
  memperbarui aplikasi di HP pembeli.
- `kode-aktivasi\kode-aktivasi-*.csv`: daftar kode aktivasi (`docs/petunjuk-kode-bulanan.md`).
- Lembar kerja konten asli (`.xlsx`, diunduh dari Google Sheets lewat File > Download > Microsoft
  Excel) dan folder foto WebP-nya. Repositori hanya membawa data uji di `konten/data-uji.xlsx`.

## 6. Bangun APK rilis

Sebelum rilis pertama, isi kontak bantuan dan halaman produk lynk.id yang asli di
`app/src/main/kotlin/io/github/chandrasyahputra898/dapur/InfoRilis.kt` (`KONTAK_BANTUAN` dan
`TAUTAN_BELI`), lalu commit. `apkRilis` menolak menyusun APK selama keduanya masih contoh (BY-6).

```powershell
.\gradlew :app:apkRilis -Plembar=C:/Users/<pengguna>/DapurSebulan-rahasia/konten/konten.xlsx -Pfoto=C:/Users/<pengguna>/DapurSebulan-rahasia/konten/foto -PtanggalRilis=2027-03-01
```

- `-PtanggalRilis` adalah hari APK dibagikan. Harga di lembar kerja tidak boleh lebih dari 30 hari
  sebelum tanggal ini (T-KN-10), dan kode aktivasi harus cukup untuk 36 bulan sejak bulan ini.
- Sebelum menyusun APK, tugas ini memeriksa konten, izin, pustaka, ukuran, dan bahwa tidak ada kode
  asli yang bocor. Kalau ada yang gagal, pesannya menyebut tab dan baris lembar kerja yang salah.
- Hasilnya: `app\build\rilis\dapur-sebulan-<versi>.apk`. Tugas ini juga memeriksa bahwa sidik
  sertifikatnya sama dengan rilis sebelumnya (T-PS-3).
- Sesudah APK dibagikan, simpan catatan rilis ke repositori supaya rilis berikutnya bisa
  dibandingkan: salin `app\build\rilis\rilis.properties` ke `konten\rilis-sebelumnya.properties`, dan
  `alatkonten\build\konten\id-rilis.txt` ke `konten\id-rilis.txt`, lalu commit.
- Rilis berikutnya: naikkan `versionCode` (dan `versionName`) di `app/build.gradle.kts`.

## Pustaka di dalam APK dan lisensinya

Semua pustaka di APK berlisensi terbuka yang boleh dipakai di aplikasi berbayar. Daftarnya bisa
dibuat ulang dengan `.\gradlew :app:dependencies --configuration releaseRuntimeClasspath`.

| Pustaka | Dipakai untuk | Lisensi |
|---|---|---|
| AndroidX: Activity, Core, Lifecycle, SavedState, Navigation Event, Window, Startup, Tracing, ProfileInstaller, Emoji2, dan pustaka kecil yang dibawanya | dasar aplikasi Android | Apache 2.0 |
| AndroidX Jetpack Compose (UI, Foundation, Animation, Runtime, Material 3) | tampilan | Apache 2.0 |
| AndroidX Room dan SQLite | basis data `konten.db` dan `pengguna.db` | Apache 2.0 |
| AndroidX WorkManager | pengingat sore | Apache 2.0 |
| Kotlin Standard Library, kotlinx-coroutines | bahasa Kotlin | Apache 2.0 |
| JetBrains annotations, JSpecify | anotasi null | Apache 2.0 |
| Guava ListenableFuture | dibawa WorkManager | Apache 2.0 |
| desugar_jdk_libs | `java.time` di Android 7 | GPL 2.0 dengan Classpath Exception |
| Huruf Barlow | teks aplikasi | SIL Open Font License 1.1 (`app/src/main/assets/lisensi/OFL-Barlow.txt`) |

Tidak ada SDK iklan, analitik, atau pelacak; pemeriksaan AT-4 di `check` menolak build kalau ada.

Alat yang hanya berjalan di komputer dan **tidak** masuk APK:

| Pustaka | Dipakai oleh | Lisensi |
|---|---|---|
| fastexcel-reader (dengan aalto-xml dan commons-compress) | `:alatkonten`, membaca `.xlsx` | Apache 2.0 |
| sqlite-jdbc | `:alatkonten`, menulis `konten.db` | Apache 2.0 |
| apksig | `:alatrilis`, memeriksa tanda tangan APK | Apache 2.0 |
| JUnit 4, Robolectric, Compose UI Test, AndroidX Test, Benchmark, UiAutomator | tes | EPL 1.0 (JUnit), MIT (Robolectric), Apache 2.0 (lainnya) |

## Kalau ada masalah

| Pesan | Artinya |
|---|---|
| `SDK location not found` | `local.properties` belum ada; ulangi langkah 3. |
| `Unsupported class file major version` atau `JAVA_HOME is not set` | `JAVA_HOME` belum menunjuk JDK 17+; ulangi langkah 3 di jendela PowerShell yang sama. |
| `Kunci rilis belum ada di …` | Folder rahasia belum disalin; lihat langkah 5. |
| `[T-KN-10] harga … lebih dari 30 hari sebelum rilis` | Perbarui harga di lembar kerja, unduh ulang `.xlsx`. |
| Tes Robolectric sesekali gagal karena waktu habis | Jalankan ulang `.\gradlew check`. Kalau gagal lagi di tes yang sama, itu masalah sungguhan. |
| Tes layar baru gagal dengan `CalledFromWrongThreadException` | Pakai `aturanCompose()` atau `aturanComposeDengan<...>()` dari `BantuTes.kt`, bukan `createEmptyComposeRule()` bawaan; `UtasKomposisiTest` menolak aturan bawaan. |

## Tugas 117 selesai kalau

Pemilik berhasil menjalankan langkah 1–4 (dan 5–6 untuk rilis) di komputer atau akun Windows yang
masih kosong hanya dengan petunjuk ini. Catat setiap langkah yang membingungkan supaya petunjuk ini
diperbaiki.
